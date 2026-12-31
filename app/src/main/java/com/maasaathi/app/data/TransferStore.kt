package com.maasaathi.app.data

import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import androidx.room.withTransaction
import kotlinx.coroutines.flow.first
import java.io.File
import java.time.ZoneId

/**
 * Android/Room glue for backup, .apt transfer and CSV export.
 * All parsing/validation/planning is pure (BackupJson / AptTransfer /
 * CsvExport / planImport); this object only reads/writes storage:
 *
 *  - [snapshot] reads EVERY table through the no-LIMIT export queries.
 *  - [importBackup] / [importApt] validate fully first, write an
 *    automatic pre-import backup file, then apply the merge plan in ONE
 *    Room transaction (profile via DataStore after the transaction).
 *    Bump photo files are staged to a temp folder and swapped in only
 *    after the transaction commits, so a failure leaves live data and
 *    photos exactly as they were.
 *  - [shareCsvFiles] / [shareAptFile] stage files under filesDir/export
 *    and share them through the FileProvider (only that folder is
 *    exposed; see res/xml/file_paths.xml).
 */
object TransferStore {

    data class ImportResult(
        val plan: ImportPlan,
        val bumpPhotosWritten: Int,
        val preImportBackup: File?
    )

    private fun db(context: Context): MaaDatabase = MaaDatabase.get(context)

    fun bumpDir(context: Context): File = File(context.filesDir, "bump")
    fun exportDir(context: Context): File = File(context.filesDir, "export")
    private fun preImportDir(context: Context): File =
        File(context.filesDir, "pre-import-backups")

    suspend fun snapshot(context: Context): BloomSnapshot {
        val db = db(context)
        val dao = db.dao()
        val profile = ProfileStore(context).profile.first()
        val sessions = dao.exportContractionSessions()
        val sessionStartById = sessions.associate { it.id to it.startEpochMs }
        val events = dao.exportContractionEvents().mapNotNull { e ->
            sessionStartById[e.sessionId]?.let { start ->
                ContractionEventDto(start, e.startEpochMs, e.endEpochMs)
            }
        }
        return BloomSnapshot(
            profile = profile,
            visits = dao.exportVisits(),
            checklist = dao.exportChecklist(),
            supplements = dao.exportSupplements(),
            movement = dao.exportMovement(),
            contractionSessions = sessions,
            contractionEvents = events,
            health = dao.exportHealth(),
            symptoms = dao.exportSymptoms(),
            contacts = dao.exportContacts(),
            savedTopics = dao.exportSavedTopics(),
            questions = dao.exportQuestions(),
            planFields = dao.exportPlanFields(),
            listItems = db.listsDao().exportAll(),
            ultrasounds = db.ultrasoundDao().exportAll(),
            journal = db.journalDao().exportAll(),
            kegelTrainings = db.kegelDao().exportTrainings(),
            kegelStatistics = db.kegelDao().exportStatistics(),
            bumpPhotos = db.bumpDao().exportAll(),
            appointments = db.appointmentDao().exportAll(),
            birthPlanSelections = db.birthPlanDao().exportAll(),
            hospitalBagItems = db.hospitalBagDao().exportAll()
        )
    }

    suspend fun exportBackupJson(context: Context): String =
        BackupJson.write(snapshot(context), System.currentTimeMillis())

    /** Validate, back up current data, then merge. Throws
     *  [TransferException] before touching live data on any problem. */
    suspend fun importBackup(context: Context, text: String): ImportResult {
        val current = snapshot(context)
        val incoming = BackupJson.read(text, current.profile)
        // JSON carries the bump index but not photo bytes: only keep
        // index rows whose photo file already exists on this device.
        val existingSlots = bumpDir(context).listFiles()
            ?.map { it.name.removeSuffix(".jpg") }?.toSet() ?: emptySet()
        val filtered = incoming.copy(
            bumpPhotos = incoming.bumpPhotos.filter { it.slot in existingSlots }
        )
        val plan = planImport(current, filtered)
        val backup = writePreImportBackup(context, current)
        applyPlan(context, plan, bumpBytes = emptyMap())
        return ImportResult(plan, bumpPhotosWritten = 0, preImportBackup = backup)
    }

    suspend fun importApt(context: Context, bytes: ByteArray): ImportResult {
        val current = snapshot(context)
        val contents = AptTransfer.readApt(
            bytes, current.profile, ZoneId.systemDefault()
        )
        // Bump index rows in the plan must reflect the files being written
        // (fresh timestamps), not the parser's placeholder.
        val now = System.currentTimeMillis()
        val incoming = contents.snapshot.copy(
            bumpPhotos = contents.bumpPhotos.entries.map { (slot, data) ->
                BumpPhoto(slot, updatedEpochMs = now, byteSize = data.size.toLong())
            }
        )
        val plan = planImport(current, incoming)
        val backup = writePreImportBackup(context, current)
        // Photo bytes are written even when the index row already matched
        // (same slot, possibly newer photo): slot replace semantics.
        applyPlan(context, plan, bumpBytes = contents.bumpPhotos)
        return ImportResult(
            plan, bumpPhotosWritten = contents.bumpPhotos.size,
            preImportBackup = backup
        )
    }

    suspend fun exportApt(context: Context): ByteArray {
        val snap = snapshot(context)
        val photos = HashMap<String, ByteArray>()
        val dir = bumpDir(context)
        for (slot in BumpSlots.ALL) {
            val file = File(dir, "$slot.jpg")
            if (file.isFile) photos[slot] = file.readBytes()
        }
        return AptTransfer.writeApt(snap, photos, ZoneId.systemDefault())
    }

    /** Stage the five CSVs and return a share intent for them. */
    suspend fun csvShareIntent(context: Context): Intent {
        val files = CsvExport.all(snapshot(context), ZoneId.systemDefault())
        val dir = exportDir(context).apply { mkdirs() }
        val uris = ArrayList<android.net.Uri>()
        for (csv in files) {
            val file = File(dir, csv.fileName)
            file.writeText(csv.content, Charsets.UTF_8)
            uris.add(fileProviderUri(context, file))
        }
        return Intent(Intent.ACTION_SEND_MULTIPLE).apply {
            type = "text/csv"
            putParcelableArrayListExtra(Intent.EXTRA_STREAM, uris)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
    }

    /** Stage pregnancy_data.apt and return a share intent for it. */
    suspend fun aptShareIntent(context: Context): Intent {
        val dir = exportDir(context).apply { mkdirs() }
        val file = File(dir, "pregnancy_data.apt")
        file.writeBytes(exportApt(context))
        return Intent(Intent.ACTION_SEND).apply {
            type = "application/octet-stream"
            putExtra(Intent.EXTRA_STREAM, fileProviderUri(context, file))
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
    }

    private fun fileProviderUri(context: Context, file: File): android.net.Uri =
        FileProvider.getUriForFile(
            context, "${context.packageName}.fileprovider", file
        )

    /** Automatic safety copy of pre-import state (keeps the latest 3). */
    private fun writePreImportBackup(
        context: Context, current: BloomSnapshot
    ): File? = try {
        val dir = preImportDir(context).apply { mkdirs() }
        val file = File(dir, "bloom-before-import-${System.currentTimeMillis()}.json")
        file.writeText(
            BackupJson.write(current, System.currentTimeMillis()),
            Charsets.UTF_8
        )
        dir.listFiles()?.sortedByDescending { it.lastModified() }
            ?.drop(3)?.forEach { it.delete() }
        file
    } catch (_: Exception) {
        null // A failed safety copy must not block a valid import.
    }

    /** Delete bump photo files + staged exports (delete-all-data). */
    fun clearBumpAndExportFiles(context: Context) {
        bumpDir(context).deleteRecursively()
        exportDir(context).deleteRecursively()
        preImportDir(context).deleteRecursively()
    }

    private suspend fun applyPlan(
        context: Context,
        plan: ImportPlan,
        bumpBytes: Map<String, ByteArray>
    ) {
        val db = db(context)
        val dao = db.dao()
        // Stage bump photos first; swap into place after commit.
        val staging = File(context.cacheDir, "bump-import-staging")
        if (bumpBytes.isNotEmpty()) {
            staging.deleteRecursively()
            staging.mkdirs()
            for ((slot, bytes) in bumpBytes) {
                File(staging, "$slot.jpg").writeBytes(bytes)
            }
        }
        try {
            db.withTransaction {
                for (v in plan.visitsToInsert) dao.insertVisit(v.copy(id = 0))
                for (c in plan.checklistUpserts) dao.upsertChecklist(c)
                for (s in plan.supplementUpserts) dao.upsertSupplement(s)
                for (m in plan.movementToInsert) dao.insertMovement(m.copy(id = 0))
                // Contraction sessions first so events can reference ids.
                val sessionIdByStart = HashMap<Long, Long>()
                for (s in dao.exportContractionSessions()) {
                    sessionIdByStart[s.startEpochMs] = s.id
                    val newEnd = plan.contractionSessionEndUpdates[s.startEpochMs]
                    if (plan.contractionSessionEndUpdates.containsKey(s.startEpochMs)) {
                        dao.updateContractionSession(s.copy(endEpochMs = newEnd))
                    }
                }
                for (s in plan.contractionSessionsToInsert) {
                    val id = dao.insertContractionSession(s.copy(id = 0))
                    sessionIdByStart[s.startEpochMs] = id
                }
                for (e in plan.contractionEventsToInsert) {
                    val sessionId = sessionIdByStart[e.sessionStartEpochMs]
                        ?: continue
                    dao.insertContractionEvent(
                        ContractionEvent(
                            sessionId = sessionId,
                            startEpochMs = e.startEpochMs,
                            endEpochMs = e.endEpochMs
                        )
                    )
                }
                for (h in plan.healthToInsert) dao.insertHealthLog(h.copy(id = 0))
                for (s in plan.symptomsToInsert) dao.insertSymptomLog(s.copy(id = 0))
                for (c in plan.contactUpserts) dao.upsertContact(c)
                for (t in plan.savedTopicUpserts) dao.saveTopic(t)
                for (q in plan.questionsToInsert) dao.insertQuestion(q.copy(id = 0))
                for (f in plan.planFieldUpserts) dao.upsertPlanField(f)
                for (item in plan.listItemsToInsert) {
                    db.listsDao().insert(item.copy(id = 0))
                }
                for (r in plan.ultrasoundsToInsert) {
                    db.ultrasoundDao().insert(r.copy(id = 0))
                }
                for (j in plan.journalToInsert) db.journalDao().insert(j.copy(id = 0))
                for (t in plan.kegelTrainingsToInsert) {
                    db.kegelDao().insertTraining(t.copy(id = 0))
                }
                for (s in plan.kegelStatUpserts) db.kegelDao().upsertStatistic(s)
                for (b in plan.bumpIndexUpserts) db.bumpDao().upsert(b)
                for (a in plan.appointmentsToInsert) {
                    db.appointmentDao().insert(a.copy(id = 0))
                }
                for (b in plan.birthPlanUpserts) {
                    db.birthPlanDao().upsert(b)
                }
                for (item in plan.hospitalBagToInsert) {
                    db.hospitalBagDao().insert(item.copy(id = 0))
                }
                // Index rows for photos written from .apt even when the
                // plan considered them unchanged.
                val now = System.currentTimeMillis()
                for ((slot, bytes) in bumpBytes) {
                    db.bumpDao().upsert(
                        BumpPhoto(slot, updatedEpochMs = now, byteSize = bytes.size.toLong())
                    )
                }
            }
        } catch (e: Exception) {
            staging.deleteRecursively()
            throw e
        }
        // Transaction committed: swap staged photos into place.
        if (bumpBytes.isNotEmpty()) {
            val dir = bumpDir(context).apply { mkdirs() }
            for (slot in bumpBytes.keys) {
                val staged = File(staging, "$slot.jpg")
                val target = File(dir, "$slot.jpg")
                if (!staged.renameTo(target)) {
                    staged.copyTo(target, overwrite = true)
                    staged.delete()
                }
            }
            staging.deleteRecursively()
        }
        // Profile last: if anything above failed, profile stays untouched.
        if (plan.profileChanged) {
            val store = ProfileStore(context)
            val current = store.profile.first()
            // Preserve device-local notification state across restores.
            val merged = plan.profile.copy(
                lastAnniversaryEpochDay = current.lastAnniversaryEpochDay,
                firstSeenEpochDay = current.firstSeenEpochDay
            )
            store.update({ merged }, current)
        }
    }
}

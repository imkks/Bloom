package com.maasaathi.app

import com.maasaathi.app.data.AptTransfer
import com.maasaathi.app.data.BackupJson
import com.maasaathi.app.data.BloomSnapshot
import com.maasaathi.app.data.BumpPhoto
import com.maasaathi.app.data.ChecklistState
import com.maasaathi.app.data.Contact
import com.maasaathi.app.data.ContractionEventDto
import com.maasaathi.app.data.ContractionSession
import com.maasaathi.app.data.CsvExport
import com.maasaathi.app.data.HealthLog
import com.maasaathi.app.data.JournalEntry
import com.maasaathi.app.data.KegelStatRecord
import com.maasaathi.app.data.KegelTrainingRecord
import com.maasaathi.app.data.MovementSession
import com.maasaathi.app.data.PlanField
import com.maasaathi.app.data.Profile
import com.maasaathi.app.data.Question
import com.maasaathi.app.data.SavedTopic
import com.maasaathi.app.data.SupplementLog
import com.maasaathi.app.data.SymptomLog
import com.maasaathi.app.data.TransferException
import com.maasaathi.app.data.UltrasoundRecord
import com.maasaathi.app.data.UserListItem
import com.maasaathi.app.data.VisitRecord
import com.maasaathi.app.data.applyPlan
import com.maasaathi.app.data.planImport
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test
import java.time.ZoneId

class TransferTest {

    private val utc: ZoneId = ZoneId.of("UTC")

    private fun fullSnapshot(): BloomSnapshot = BloomSnapshot(
        profile = Profile(
            onboarded = true, language = "hi", name = "Test",
            dueDateEpochDay = 21000, dateMethod = "lmp", bloodGroup = "O+",
            facilityName = "Clinic", discreetNotifications = false,
            remindersEnabled = true, anniversaryEnabled = true,
            textScale = 1.2f, weightUnit = "lb", lengthUnit = "in",
            country = "IN", emergencyNumber = "108",
            momPreWeightKg = 60.5, momHeightM = 1.62,
            kegelLevel = 3, kegelDay = 2
        ),
        visits = listOf(
            VisitRecord(dateEpochDay = 20800, place = "Clinic", weightKg = 62.0,
                bpSystolic = 110, bpDiastolic = 70, haemoglobin = 11.5,
                notes = "ok, \"fine\"\nnext", nextDateEpochDay = 20828)
        ),
        checklist = listOf(ChecklistState("item1", true, 12345)),
        supplements = listOf(SupplementLog(20800, true, 999)),
        movement = listOf(
            MovementSession(startEpochMs = 1_700_000_000_000,
                endEpochMs = 1_700_000_600_000, count = 10)
        ),
        contractionSessions = listOf(
            ContractionSession(startEpochMs = 1_700_100_000_000,
                endEpochMs = 1_700_103_600_000)
        ),
        contractionEvents = listOf(
            ContractionEventDto(1_700_100_000_000, 1_700_100_000_000, 1_700_100_060_000),
            ContractionEventDto(1_700_100_000_000, 1_700_100_300_000, null)
        ),
        health = listOf(
            HealthLog(dateEpochDay = 20800, kind = "weight", value1 = 62.0),
            HealthLog(dateEpochDay = 20801, kind = "bp", value1 = 110.0, value2 = 70.0)
        ),
        symptoms = listOf(SymptomLog(dateEpochDay = 20800, symptom = "nausea",
            mood = "calm", sleep = "good", note = "=2+2 not a formula")),
        contacts = listOf(Contact("asha", "Asha", "123")),
        savedTopics = listOf(SavedTopic("topic1", 555)),
        questions = listOf(Question(text = "When?", asked = false, createdEpochMs = 777)),
        planFields = listOf(PlanField("hospital", "City Hospital")),
        listItems = listOf(
            UserListItem(kind = "todo", templateKey = "bag", title = "",
                done = true, createdEpochMs = 111, sortOrder = 1),
            UserListItem(kind = "shop", templateKey = null, title = "Cotton",
                done = false, createdEpochMs = 112, sortOrder = 0)
        ),
        ultrasounds = listOf(
            UltrasoundRecord(dateEpochDay = 20700, scanKind = "anomaly",
                place = "Scan centre", gestationalWeeks = 20, gestationalDays = 3,
                measurements = "BPD 48mm", notes = "", nextDateEpochDay = null,
                createdEpochMs = 333)
        ),
        journal = listOf(
            JournalEntry(dateEpochDay = 20800, timeMinutes = 600,
                name = "Check-up", details = "Bring reports",
                type = "APPOINTMENT", subtype = "NONE"),
            JournalEntry(dateEpochDay = 20801, details = "Felt kicks",
                type = "NOTE", subtype = "NONE")
        ),
        kegelTrainings = listOf(
            KegelTrainingRecord(level = 3, day = 2, dateEpochDay = 20800),
            // Legitimate duplicate: same training finished twice.
            KegelTrainingRecord(level = 3, day = 2, dateEpochDay = 20800)
        ),
        kegelStatistics = listOf(KegelStatRecord(20800, 420)),
        bumpPhotos = listOf(BumpPhoto("week20", 444, 123456))
    )

    @Test
    fun backupRoundTripPreservesEveryTable() {
        val original = fullSnapshot()
        val json = BackupJson.write(original, exportedAtEpochMs = 42)
        val restored = BackupJson.read(json, Profile())
        assertEquals(original.profile, restored.profile)
        assertEquals(original.visits, restored.visits)
        assertEquals(original.checklist, restored.checklist)
        assertEquals(original.supplements, restored.supplements)
        assertEquals(original.movement, restored.movement)
        assertEquals(original.contractionSessions, restored.contractionSessions)
        assertEquals(original.contractionEvents, restored.contractionEvents)
        assertEquals(original.health, restored.health)
        assertEquals(original.symptoms, restored.symptoms)
        assertEquals(original.contacts, restored.contacts)
        assertEquals(original.savedTopics, restored.savedTopics)
        assertEquals(original.questions, restored.questions)
        assertEquals(original.planFields, restored.planFields)
        assertEquals(original.listItems, restored.listItems)
        assertEquals(original.ultrasounds, restored.ultrasounds)
        assertEquals(original.journal, restored.journal)
        assertEquals(original.kegelTrainings, restored.kegelTrainings)
        assertEquals(original.kegelStatistics, restored.kegelStatistics)
        assertEquals(original.bumpPhotos, restored.bumpPhotos)
        assertEquals(original.birthPlanSelections, restored.birthPlanSelections)
        assertEquals(original.hospitalBagItems, restored.hospitalBagItems)
        assertTrue(json.contains("\"version\": 5"))
        assertTrue(json.contains("\"manifest\""))
    }

    @Test
    fun importIsIdempotent() {
        val incoming = fullSnapshot()
        val first = planImport(BloomSnapshot(), incoming)
        assertTrue(first.addedRows > 0)
        val afterFirst = applyPlan(BloomSnapshot(), first)
        val second = planImport(afterFirst, incoming)
        assertEquals(0, second.addedRows)
        assertTrue(!second.profileChanged)
        // Duplicates in the file are preserved once, not collapsed.
        assertEquals(2, afterFirst.kegelTrainings.size)
        // Third import still identical state.
        val afterSecond = applyPlan(afterFirst, second)
        assertEquals(afterFirst.totalRows, afterSecond.totalRows)
    }

    @Test
    fun mergeKeepsExistingAndAddsOnlyNew() {
        val existing = fullSnapshot()
        val incoming = existing.copy(
            visits = existing.visits + VisitRecord(dateEpochDay = 20900, place = "New"),
            checklist = listOf(ChecklistState("item1", false, 99999))
        )
        val plan = planImport(existing, incoming)
        assertEquals(1, plan.visitsToInsert.size)
        assertEquals(1, plan.checklistUpserts.size)
        assertEquals(false, plan.checklistUpserts[0].done)
    }

    @Test
    fun legacyV3BackupStillImports() {
        val v3 = """
            {"app":"bloom","version":3,
             "profile":{"language":"en","name":"A","dueDateEpochDay":21000,
               "dateMethod":"due","discreetNotifications":true,
               "remindersEnabled":true,"textScale":1.0,"weightUnit":"kg",
               "lengthUnit":"cm"},
             "visits":[{"date":20800,"place":"Clinic","weightKg":62.0,
               "bpSys":110,"bpDia":70,"hb":11.0,"notes":""}],
             "checklist":[{"id":"x","done":true}],
             "supplements":[{"date":20800,"taken":true}],
             "contacts":[],"plan":[],
             "questions":[{"text":"Q?","asked":false}],
             "savedTopics":["topic9"],
             "listItems":[],"ultrasounds":[]}
        """.trimIndent()
        val snap = BackupJson.read(v3, Profile())
        assertEquals(1, snap.visits.size)
        assertEquals(21000L, snap.profile.dueDateEpochDay)
        assertEquals(listOf(SavedTopic("topic9", 0)), snap.savedTopics)
        assertTrue(snap.movement.isEmpty())
        assertTrue(snap.journal.isEmpty())
    }

    @Test
    fun validationRejectsBadFiles() {
        val good = BackupJson.write(fullSnapshot(), 42)
        val cases = listOf(
            "not json at all",
            """{"app":"other","version":4}""",
            """{"app":"bloom","version":99}""",
            """{"app":"bloom","version":2}""",
            // Wrong type for a row field.
            good.replace("\"count\": 10", "\"count\": \"ten\""),
            // Out-of-range value.
            good.replace("\"bpSys\": 110", "\"bpSys\": 9999"),
            // Manifest mismatch.
            good.replace("\"visits\": 1", "\"visits\": 7"),
            // Unknown bump slot.
            good.replace("\"week20\"", "\"../../etc/passwd\""),
            // String too long.
            good.replace("\"Test\"", "\"" + "x".repeat(600) + "\"")
        )
        for ((i, bad) in cases.withIndex()) {
            try {
                BackupJson.read(bad, Profile())
                fail("case $i should have been rejected")
            } catch (expected: TransferException) {
                // expected
            }
        }
    }

    @Test
    fun aptRoundTrip() {
        val original = fullSnapshot()
        val jpeg = byteArrayOf(0xFF.toByte(), 0xD8.toByte(), 0xFF.toByte(), 1, 2, 3)
        val apt = AptTransfer.writeApt(original, mapOf("week20" to jpeg), utc)
        val parsed = AptTransfer.readApt(apt, Profile(), utc)
        val snap = parsed.snapshot
        // LMP = due - 280 round-trips back to the same due date.
        assertEquals(21000L, snap.profile.dueDateEpochDay)
        assertEquals(60.5, snap.profile.momPreWeightKg!!, 0.001)
        assertEquals(1.62, snap.profile.momHeightM!!, 0.001)
        assertEquals(3, snap.profile.kegelLevel)
        assertEquals(2, snap.profile.kegelDay)
        assertEquals(1, snap.movement.size)
        assertEquals(10, snap.movement[0].count)
        assertEquals(1, snap.contractionSessions.size)
        assertEquals(2, snap.contractionEvents.size)
        assertTrue(snap.health.any { it.kind == "weight" && it.value1 == 62.0 })
        assertEquals(2, snap.journal.size)
        assertEquals("APPOINTMENT", snap.journal[0].type)
        assertEquals(2, snap.kegelTrainings.size)
        assertEquals(listOf(KegelStatRecord(20800, 420)), snap.kegelStatistics)
        assertTrue(parsed.bumpPhotos["week20"]!!.contentEquals(jpeg))
        // Re-importing the same .apt into the post-import state is a no-op
        // for record tables.
        val first = planImport(BloomSnapshot(), snap)
        val after = applyPlan(BloomSnapshot(), first)
        val second = planImport(after, snap)
        assertEquals(0, second.addedRows)
    }

    @Test
    fun aptParseFixturesAndFallbacks() {
        // Synthetic legacy baby.json: null lists, unknown enums, literal
        // "null" contraction end, notes list, baby fields present.
        val babyJson = """
            {"version":1,"kickSessionInProgress":false,
             "currentContractionsSessionId":0,
             "lastMenstruationDate":"2026-01-01",
             "babyBirthday":"2026-10-08 10:30:00","babyGender":"GIRL",
             "babyWeight":3.4,"babyHeight":0.51,
             "momWeightBeforePregnancy":65.0,"momHeight":1.65,
             "kegelLevel":5,"kegelDay":3,
             "journalEntries":[
               {"date":"2026-03-01","time":"09:00:00","name":"Scan",
                "details":"Anomaly scan","type":"APPOINTMENT","subtype":"NONE"},
               {"date":"2026-03-02","name":"","details":"Odd",
                "type":"WHATEVER","subtype":"NOPE"}],
             "notes":[{"date":"2026-03-03","text":"A note"}],
             "kicks":[{"fromDate":"2026-08-01 08:00:00",
                       "toDate":"2026-08-01 08:20:00","kickAmount":10}],
             "weights":[{"date":"2026-03-01","weight":66.5}],
             "contractions":[
               {"fromDate":"2026-10-07 22:00:00","toDate":"2026-10-07 22:01:00","sessionId":7},
               {"fromDate":"2026-10-07 22:05:00","toDate":"null","sessionId":7}],
             "kegelTrainings":[{"level":5,"day":3,"date":"2026-03-01"}],
             "kegelStatistics":[{"date":"2026-03-01","timeSeconds":300}]}
        """.trimIndent()
        val snap = AptTransfer.parseBabyJson(babyJson, Profile(), utc)
        assertEquals("GIRL", snap.profile.babyGender)
        assertEquals(3.4, snap.profile.babyWeightKg!!, 0.001)
        assertTrue(snap.profile.babyBirthdayEpochMs != null)
        assertEquals(5, snap.profile.kegelLevel)
        assertEquals(3, snap.journal.size) // 2 journal + 1 note
        assertEquals("NOTE", snap.journal[1].type) // unknown -> NOTE
        assertEquals("NONE", snap.journal[1].subtype) // unknown -> NONE
        assertEquals("A note", snap.journal[2].details)
        assertEquals(1, snap.contractionSessions.size)
        assertEquals(null, snap.contractionSessions[0].endEpochMs) // open
        assertEquals(2, snap.contractionEvents.size)
        assertEquals(66.5, snap.health[0].value1, 0.001)

        // Null / missing lists are safe (legacy crashed after wiping).
        val sparse = AptTransfer.parseBabyJson(
            """{"version":1,"kicks":null,"journalEntries":null}""",
            Profile(), utc
        )
        assertTrue(sparse.movement.isEmpty())
        assertTrue(sparse.journal.isEmpty())

        // Version > 1 rejected.
        try {
            AptTransfer.parseBabyJson("""{"version":2}""", Profile(), utc)
            fail("version 2 .apt should be rejected")
        } catch (expected: TransferException) { }
    }

    @Test
    fun aptZipHardening() {
        val jpeg = byteArrayOf(0xFF.toByte(), 0xD8.toByte(), 0xFF.toByte(), 9)
        fun zipOf(entries: Map<String, ByteArray>): ByteArray {
            val out = java.io.ByteArrayOutputStream()
            java.util.zip.ZipOutputStream(out).use { zip ->
                for ((name, data) in entries) {
                    zip.putNextEntry(java.util.zip.ZipEntry(name))
                    zip.write(data)
                    zip.closeEntry()
                }
            }
            return out.toByteArray()
        }
        val baby = """{"version":1}""".toByteArray()
        // Missing baby.json.
        assertAptRejected(zipOf(mapOf("bump/week20.jpg" to jpeg)))
        // Bump slot outside allowlist (path traversal attempt).
        assertAptRejected(zipOf(mapOf(
            "baby.json" to baby, "bump/../../evil.jpg" to jpeg)))
        // Non-JPEG bump bytes.
        assertAptRejected(zipOf(mapOf(
            "baby.json" to baby, "bump/week20.jpg" to "not a jpeg".toByteArray())))
        // Not a zip at all.
        assertAptRejected("hello".toByteArray())
        // Valid minimal file passes.
        val ok = AptTransfer.readApt(
            zipOf(mapOf("baby.json" to baby, "bump/baby_born.jpg" to jpeg)),
            Profile(), utc
        )
        assertEquals(setOf("baby_born"), ok.bumpPhotos.keys)
    }

    private fun assertAptRejected(bytes: ByteArray) {
        try {
            AptTransfer.readApt(bytes, Profile(), utc)
            fail("hostile .apt should have been rejected")
        } catch (expected: TransferException) { }
    }

    @Test
    fun csvFilesAreCorrectAndSafe() {
        val snap = fullSnapshot().copy(
            journal = listOf(
                JournalEntry(dateEpochDay = 20800, timeMinutes = 600,
                    name = "=HYPERLINK(\"x\")", details = "Bring, \"reports\"",
                    type = "APPOINTMENT", subtype = "NONE"),
                JournalEntry(dateEpochDay = 20801, details = "+SUM(A1:A9)",
                    type = "NOTE", subtype = "NONE"),
                JournalEntry(dateEpochDay = 20802, details = "@mention",
                    type = "MOOD", subtype = "HAPPY")
            )
        )
        val files = CsvExport.all(snap, utc)
        assertEquals(
            listOf("Notes.csv", "Weight Tracker.csv", "Kick Counter.csv",
                "Kegel Exercise Trainer.csv", "Contraction Counter.csv"),
            files.map { it.fileName }
        )
        val notes = files[0].content
        // Appointment name/details present (legacy dropped them).
        assertTrue(notes.contains("Bring, \"\"reports\"\""))
        // Formula injection neutralized.
        assertTrue(notes.contains("'=HYPERLINK"))
        assertTrue(notes.contains("'+SUM"))
        assertTrue(notes.contains("'@mention"))
        assertTrue(!notes.contains(",=HYPERLINK"))
        // ISO dates.
        assertTrue(notes.contains("2026-"))
        val weights = files[1].content
        assertTrue(weights.startsWith("Date,Weight,Unit"))
        assertTrue(weights.contains(",62,kg") || weights.contains(",62.0,kg"))
        val kegel = files[3].content
        assertTrue(!kegel.contains("}")) // stray-brace bug fixed
        assertTrue(kegel.contains("07:00,420"))
        val contractions = files[4].content
        assertTrue(contractions.contains("Duration (seconds)"))
        assertTrue(contractions.contains(",60"))
        // Escaping unit checks.
        assertEquals("'=1+1", CsvExport.escape("=1+1"))
        assertEquals("\"a,\"\"b\"\"\"", CsvExport.escape("a,\"b\""))
        assertEquals("plain", CsvExport.escape("plain"))
    }
}

package com.maasaathi.app.data

import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream

/**
 * Legacy `.apt` transfer (Pregnancy app migration), hardened.
 *
 * File shape (map §7.4): a plain ZIP named `pregnancy_data.apt` holding
 * `baby.json` (Gson `PregnancyTree`, version 1) plus `bump/<slot>.jpg`
 * photos for slots week5..week40 / baby_born. Bloom reads that shape and
 * also writes it, so data can move in both directions.
 *
 * Hardening vs the legacy importer (which wiped tables before validating
 * and wrote bump bytes unvalidated): entry/size caps, bump slot
 * allowlist, JPEG magic sniffing, full validation before live data is
 * touched, null/missing lists are safe, unknown enums fall back to
 * NOTE/NONE (legacy crashed), and the merge itself is the same
 * idempotent natural-key plan as Bloom backup restore — re-importing
 * the same .apt changes nothing the second time. Unlike the legacy app,
 * Bloom does NOT wipe unrelated Bloom data (visits, lists, …) that the
 * .apt format cannot represent.
 *
 * Field mapping:
 *  - lastMenstruationDate -> profile due date (LMP + 280)
 *  - babyBirthday/babyGender/babyWeight/babyHeight -> profile baby fields
 *    (only applied when babyBirthday is present, mirroring legacy export)
 *  - momWeightBeforePregnancy/momHeight -> profile mom fields
 *  - kegelLevel/kegelDay -> profile (only when present in the file)
 *  - kicks -> movement sessions; contractions -> contraction
 *    sessions+events (grouped by legacy sessionId); weights -> health
 *    weight logs; journalEntries + notes -> journal entries;
 *    kegelTrainings/kegelStatistics -> kegel tables; bump photos -> bump
 *    photo files + index.
 * Legacy datetimes are local wall-clock strings with no time zone, so
 * conversion uses the device zone ([zone] parameter; tests pin UTC).
 */
object AptTransfer {
    const val MAX_ZIP_BYTES = 60 * 1024 * 1024
    const val MAX_ENTRIES = 64
    const val MAX_BABY_JSON_BYTES = 10 * 1024 * 1024
    const val MAX_BUMP_BYTES = 15 * 1024 * 1024
    const val MAX_TOTAL_UNCOMPRESSED = 80 * 1024 * 1024
    const val MAX_ROWS_PER_LIST = 20_000

    private val DATE_FMT: DateTimeFormatter = DateTimeFormatter.ISO_LOCAL_DATE
    private val DATETIME_FMT: DateTimeFormatter =
        DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")
    private val TIME_FMT: DateTimeFormatter = DateTimeFormatter.ofPattern("HH:mm:ss")

    data class AptContents(
        val snapshot: BloomSnapshot,
        /** slot -> JPEG bytes (validated). */
        val bumpPhotos: Map<String, ByteArray>
    )

    // ------------------------------------------------------------------
    // Reading
    // ------------------------------------------------------------------

    /** Read + validate a whole .apt file. Throws [TransferException]. */
    fun readApt(
        bytes: ByteArray, currentProfile: Profile, zone: ZoneId
    ): AptContents {
        if (bytes.size > MAX_ZIP_BYTES) {
            throw TransferException("Transfer file is too large")
        }
        var babyJson: String? = null
        val bump = LinkedHashMap<String, ByteArray>()
        var entries = 0
        var totalUncompressed = 0L
        try {
            ZipInputStream(ByteArrayInputStream(bytes)).use { zip ->
                while (true) {
                    val entry = zip.nextEntry ?: break
                    entries++
                    if (entries > MAX_ENTRIES) {
                        throw TransferException("Transfer file has too many entries")
                    }
                    if (entry.isDirectory) continue
                    val name = entry.name.replace('\\', '/')
                    val base = name.substringAfterLast('/')
                    when {
                        base == "baby.json" -> {
                            val data = readCapped(zip, MAX_BABY_JSON_BYTES, "baby.json")
                            totalUncompressed += data.size
                            babyJson = data.toString(Charsets.UTF_8)
                        }
                        name.startsWith("bump/") || name.contains("/bump/") -> {
                            val slot = base.removeSuffix(".jpg").removeSuffix(".jpeg")
                            if (!BumpSlots.isAllowed(slot)) {
                                throw TransferException("Unknown bump photo slot in transfer file")
                            }
                            val data = readCapped(zip, MAX_BUMP_BYTES, "bump photo")
                            totalUncompressed += data.size
                            if (!isJpeg(data)) {
                                throw TransferException("Bump photo $slot is not a JPEG image")
                            }
                            bump[slot] = data
                        }
                        else -> {
                            // Unknown entries are ignored but still counted
                            // against the uncompressed-size cap.
                            val data = readCapped(zip, MAX_BUMP_BYTES, "entry")
                            totalUncompressed += data.size
                        }
                    }
                    if (totalUncompressed > MAX_TOTAL_UNCOMPRESSED) {
                        throw TransferException("Transfer file expands to too much data")
                    }
                }
            }
        } catch (e: TransferException) {
            throw e
        } catch (e: Exception) {
            throw TransferException("Could not read this transfer file")
        }
        val json = babyJson
            ?: throw TransferException("Transfer file is missing baby.json")
        val snapshot = parseBabyJson(json, currentProfile, zone, bump)
        return AptContents(snapshot, bump)
    }

    private fun readCapped(zip: ZipInputStream, cap: Int, what: String): ByteArray {
        val out = ByteArrayOutputStream()
        val buffer = ByteArray(64 * 1024)
        var total = 0
        while (true) {
            val n = zip.read(buffer)
            if (n < 0) break
            total += n
            if (total > cap) throw TransferException("$what in transfer file is too large")
            out.write(buffer, 0, n)
        }
        return out.toByteArray()
    }

    fun isJpeg(bytes: ByteArray): Boolean =
        bytes.size >= 3 &&
            bytes[0] == 0xFF.toByte() && bytes[1] == 0xD8.toByte() &&
            bytes[2] == 0xFF.toByte()

    /** Parse + validate baby.json into a Bloom snapshot (pure). */
    fun parseBabyJson(
        text: String,
        currentProfile: Profile,
        zone: ZoneId,
        bumpPhotos: Map<String, ByteArray> = emptyMap()
    ): BloomSnapshot {
        val root = try {
            JsonMini.parse(text)
        } catch (e: JsonParseException) {
            throw TransferException("Transfer file data is damaged (${e.message})")
        }
        val obj = root as? JsonValue.Obj
            ?: throw TransferException("Transfer file data is damaged")
        val version = (obj["version"] as? JsonValue.Num)?.asInt() ?: 0
        if (version > 1) {
            throw TransferException(
                "This transfer file is version $version; Bloom reads version 1"
            )
        }

        // Profile patch (absent fields keep current values).
        var profile = currentProfile.copy(onboarded = true)
        optDate(obj, "lastMenstruationDate")?.let { lmp ->
            profile = profile.copy(
                dueDateEpochDay = PregnancyMath.dueDateFromLmp(lmp).toEpochDay(),
                dateMethod = "lmp"
            )
        }
        val birthday = optDateTime(obj, "babyBirthday", zone)
        if (birthday != null) {
            profile = profile.copy(
                babyBirthdayEpochMs = birthday,
                babyGender = optString(obj, "babyGender", 10).let {
                    if (it in setOf("BOY", "GIRL")) it ?: "" else ""
                },
                babyWeightKg = optDouble(obj, "babyWeight", 0.2..8.0),
                babyHeightM = optDouble(obj, "babyHeight", 0.2..0.8)
            )
        }
        optDouble(obj, "momWeightBeforePregnancy", 20.0..400.0)?.let {
            profile = profile.copy(momPreWeightKg = it)
        }
        optDouble(obj, "momHeight", 0.5..2.5)?.let {
            profile = profile.copy(momHeightM = it)
        }
        if (obj["kegelLevel"] != null) {
            profile = profile.copy(kegelLevel = reqInt(obj, "kegelLevel", 1..20))
        }
        if (obj["kegelDay"] != null) {
            profile = profile.copy(kegelDay = reqInt(obj, "kegelDay", 1..12))
        }

        val movement = rows(obj, "kicks") { o ->
            val start = reqDateTime(o, "fromDate", zone)
            val end = optDateTime(o, "toDate", zone) ?: start
            if (end < start) fail("kick session ends before it starts")
            MovementSession(
                startEpochMs = start, endEpochMs = end,
                count = reqInt(o, "kickAmount", 0..100_000)
            )
        }
        val health = rows(obj, "weights") { o ->
            HealthLog(
                dateEpochDay = reqDate(o, "date").toEpochDay(),
                kind = "weight",
                value1 = reqDouble(o, "weight", 20.0..400.0)
            )
        }

        // Contractions: group by legacy sessionId; session start is the
        // earliest contraction start in the group.
        data class RawContraction(val sessionId: Int, val start: Long, val end: Long?)
        val rawContractions = rows(obj, "contractions") { o ->
            val start = reqDateTime(o, "fromDate", zone)
            val end = optDateTime(o, "toDate", zone)
            if (end != null && end < start) fail("contraction ends before it starts")
            RawContraction(reqInt(o, "sessionId", 0..1_000_000), start, end)
        }
        val sessions = ArrayList<ContractionSession>()
        val events = ArrayList<ContractionEventDto>()
        for ((_, group) in rawContractions.groupBy { it.sessionId }) {
            val sessionStart = group.minOf { it.start }
            val sessionEnd = group.mapNotNull { it.end }.maxOrNull()
                ?.takeIf { group.all { g -> g.end != null } }
            sessions.add(ContractionSession(startEpochMs = sessionStart, endEpochMs = sessionEnd))
            for (c in group.sortedBy { it.start }) {
                events.add(ContractionEventDto(sessionStart, c.start, c.end))
            }
        }

        val journal = ArrayList<JournalEntry>()
        journal += rows(obj, "journalEntries") { o ->
            JournalEntry(
                dateEpochDay = reqDate(o, "date").toEpochDay(),
                timeMinutes = optTime(o, "time")?.div(60),
                name = optString(o, "name", 2_000) ?: "",
                details = optString(o, "details", 20_000) ?: "",
                type = optString(o, "type", 50).let {
                    if (it in BackupJson.JOURNAL_TYPES) it!! else "NOTE"
                },
                subtype = optString(o, "subtype", 50).let {
                    if (it in BackupJson.JOURNAL_SUBTYPES) it!! else "NONE"
                }
            )
        }
        // Legacy notes become NOTE journal entries (as in legacy import).
        journal += rows(obj, "notes") { o ->
            JournalEntry(
                dateEpochDay = reqDate(o, "date").toEpochDay(),
                details = optString(o, "text", 20_000) ?: "",
                type = "NOTE", subtype = "NONE"
            )
        }
        val kegelTrainings = rows(obj, "kegelTrainings") { o ->
            KegelTrainingRecord(
                level = reqInt(o, "level", 1..20),
                day = reqInt(o, "day", 1..12),
                dateEpochDay = reqDate(o, "date").toEpochDay()
            )
        }
        val kegelStats = rows(obj, "kegelStatistics") { o ->
            // Kotlin property is timeSeconds; accept the DB column name too.
            val seconds = when {
                o["timeSeconds"] != null -> reqLong(o, "timeSeconds", 0L..86_400L * 366)
                o["time"] != null -> reqLong(o, "time", 0L..86_400L * 366)
                else -> fail("kegel statistics entry is missing its duration")
            }
            KegelStatRecord(reqDate(o, "date").toEpochDay(), seconds)
        }

        return BloomSnapshot(
            profile = profile,
            movement = movement,
            contractionSessions = sessions,
            contractionEvents = events,
            health = health,
            journal = journal,
            kegelTrainings = kegelTrainings,
            kegelStatistics = kegelStats,
            bumpPhotos = bumpPhotos.entries.sortedBy { it.key }.map { (slot, bytes) ->
                BumpPhoto(slot, updatedEpochMs = 0, byteSize = bytes.size.toLong())
            }
        )
    }

    // ------------------------------------------------------------------
    // Writing (.apt-compatible export)
    // ------------------------------------------------------------------

    /** Build a v1-shaped .apt (baby.json + bump/<slot>.jpg). */
    fun writeApt(
        snapshot: BloomSnapshot,
        bumpPhotos: Map<String, ByteArray>,
        zone: ZoneId
    ): ByteArray {
        val out = ByteArrayOutputStream()
        ZipOutputStream(out).use { zip ->
            zip.putNextEntry(ZipEntry("baby.json"))
            zip.write(buildBabyJson(snapshot, zone).toByteArray(Charsets.UTF_8))
            zip.closeEntry()
            for ((slot, bytes) in bumpPhotos.entries.sortedBy { it.key }) {
                require(BumpSlots.isAllowed(slot)) { "Unknown bump slot $slot" }
                zip.putNextEntry(ZipEntry("bump/$slot.jpg"))
                zip.write(bytes)
                zip.closeEntry()
            }
        }
        return out.toByteArray()
    }

    fun buildBabyJson(snapshot: BloomSnapshot, zone: ZoneId): String {
        val p = snapshot.profile
        val lmp = p.dueDateEpochDay?.let {
            PregnancyMath.lmpFromDueDate(LocalDate.ofEpochDay(it))
        }
        // Weights: health weight logs win per date; visit weights fill gaps
        // (legacy weight table is one record per date).
        val weightsByDate = sortedMapOf<Long, Double>()
        for (v in snapshot.visits) v.weightKg?.let { weightsByDate[v.dateEpochDay] = it }
        for (h in snapshot.health) {
            if (h.kind == "weight") weightsByDate[h.dateEpochDay] = h.value1
        }
        val sessionIds = snapshot.contractionSessions
            .sortedBy { it.startEpochMs }
            .mapIndexed { index, s -> s.startEpochMs to index + 1 }
            .toMap()
        val root = jObj(
            "version" to jNum(1),
            "kickSessionInProgress" to jBool(false),
            "currentContractionsSessionId" to jNum(0),
            "lastMenstruationDate" to lmp?.let { jStr(it.format(DATE_FMT)) },
            // Baby fields only when a birth is recorded (legacy rule).
            "babyBirthday" to p.babyBirthdayEpochMs?.let {
                jStr(formatDateTime(it, zone))
            },
            "babyGender" to if (p.babyBirthdayEpochMs != null && p.babyGender in setOf("BOY", "GIRL"))
                jStr(p.babyGender) else null,
            "babyWeight" to if (p.babyBirthdayEpochMs != null)
                p.babyWeightKg?.let { jNum(it) } else null,
            "babyHeight" to if (p.babyBirthdayEpochMs != null)
                p.babyHeightM?.let { jNum(it) } else null,
            "momWeightBeforePregnancy" to p.momPreWeightKg?.let { jNum(it) },
            "momHeight" to p.momHeightM?.let { jNum(it) },
            "kegelLevel" to jNum(p.kegelLevel),
            "kegelDay" to jNum(p.kegelDay),
            "journalEntries" to jArr(snapshot.journal.map { j ->
                jObj(
                    "date" to jStr(LocalDate.ofEpochDay(j.dateEpochDay).format(DATE_FMT)),
                    "time" to j.timeMinutes?.let {
                        jStr(LocalTime.ofSecondOfDay(it.toLong() * 60).format(TIME_FMT))
                    },
                    "name" to jStr(j.name),
                    "details" to jStr(j.details),
                    "type" to jStr(j.type),
                    "subtype" to jStr(j.subtype)
                )
            }),
            "notes" to jArr(emptyList()),
            "kicks" to jArr(snapshot.movement.map { m ->
                jObj(
                    "fromDate" to jStr(formatDateTime(m.startEpochMs, zone)),
                    "toDate" to jStr(formatDateTime(m.endEpochMs ?: m.startEpochMs, zone)),
                    "kickAmount" to jNum(m.count)
                )
            }),
            "weights" to jArr(weightsByDate.entries.map { (day, kg) ->
                jObj(
                    "date" to jStr(LocalDate.ofEpochDay(day).format(DATE_FMT)),
                    "weight" to jNum(kg)
                )
            }),
            "contractions" to jArr(snapshot.contractionEvents.map { e ->
                jObj(
                    "fromDate" to jStr(formatDateTime(e.startEpochMs, zone)),
                    "toDate" to e.endEpochMs?.let { jStr(formatDateTime(it, zone)) },
                    "sessionId" to jNum(sessionIds[e.sessionStartEpochMs] ?: 1)
                )
            }),
            "kegelTrainings" to jArr(snapshot.kegelTrainings.map { t ->
                jObj(
                    "level" to jNum(t.level), "day" to jNum(t.day),
                    "date" to jStr(LocalDate.ofEpochDay(t.dateEpochDay).format(DATE_FMT))
                )
            }),
            "kegelStatistics" to jArr(snapshot.kegelStatistics.map { s ->
                jObj(
                    "date" to jStr(LocalDate.ofEpochDay(s.dateEpochDay).format(DATE_FMT)),
                    "timeSeconds" to jNum(s.seconds),
                    // Legacy DB column name, for readers that expect it;
                    // Gson ignores the unknown field on the original app.
                    "time" to jNum(s.seconds)
                )
            })
        )
        return JsonMini.stringify(root)
    }

    private fun formatDateTime(epochMs: Long, zone: ZoneId): String =
        LocalDateTime.ofInstant(Instant.ofEpochMilli(epochMs), zone).format(DATETIME_FMT)

    // ------------------------------------------------------------------
    // Typed field access (strict types, generous ranges)
    // ------------------------------------------------------------------

    private fun fail(msg: String): Nothing = throw TransferException(msg)

    private fun <T> rows(
        obj: JsonValue.Obj, key: String, map: (JsonValue.Obj) -> T
    ): List<T> {
        val v = obj[key] ?: return emptyList()
        if (v is JsonValue.Null) return emptyList()
        val arr = v as? JsonValue.Arr ?: fail("$key must be a list")
        if (arr.items.size > MAX_ROWS_PER_LIST) fail("Too many $key records")
        return arr.items.map { item ->
            map(item as? JsonValue.Obj ?: fail("$key entry is damaged"))
        }
    }

    private fun optString(obj: JsonValue.Obj, key: String, maxLen: Int): String? {
        val v = obj[key] ?: return null
        if (v is JsonValue.Null) return null
        val s = (v as? JsonValue.Str)?.value ?: fail("$key must be text")
        if (s.length > maxLen) fail("$key is too long")
        return s
    }

    private fun optDouble(
        obj: JsonValue.Obj, key: String, range: ClosedFloatingPointRange<Double>
    ): Double? {
        val v = obj[key] ?: return null
        if (v is JsonValue.Null) return null
        val n = (v as? JsonValue.Num)?.asDouble() ?: fail("$key must be a number")
        if (n !in range) fail("$key is out of range")
        return n
    }

    private fun reqDouble(
        obj: JsonValue.Obj, key: String, range: ClosedFloatingPointRange<Double>
    ): Double = optDouble(obj, key, range) ?: fail("$key is missing")

    private fun reqLong(obj: JsonValue.Obj, key: String, range: LongRange): Long {
        val v = obj[key] ?: fail("$key is missing")
        val n = (v as? JsonValue.Num)?.asLong() ?: fail("$key must be a whole number")
        if (n !in range) fail("$key is out of range")
        return n
    }

    private fun reqInt(obj: JsonValue.Obj, key: String, range: IntRange): Int =
        reqLong(obj, key, range.first.toLong()..range.last.toLong()).toInt()

    private fun parseDate(raw: String, key: String): LocalDate = try {
        LocalDate.parse(raw.trim(), DATE_FMT)
    } catch (e: Exception) {
        fail("$key is not a valid date")
    }

    private fun optDate(obj: JsonValue.Obj, key: String): LocalDate? {
        val raw = optString(obj, key, 30) ?: return null
        if (raw == "null" || raw.isBlank()) return null
        return parseDate(raw, key)
    }

    private fun reqDate(obj: JsonValue.Obj, key: String): LocalDate =
        optDate(obj, key) ?: fail("$key is missing")

    private fun optDateTime(obj: JsonValue.Obj, key: String, zone: ZoneId): Long? {
        val raw = optString(obj, key, 40)?.trim() ?: return null
        if (raw == "null" || raw.isBlank()) return null
        val normalized = raw.replace('T', ' ')
        val parsed = try {
            LocalDateTime.parse(normalized, DATETIME_FMT)
        } catch (e: Exception) {
            try {
                LocalDateTime.parse(normalized, DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"))
            } catch (e2: Exception) {
                fail("$key is not a valid date and time")
            }
        }
        return parsed.atZone(zone).toInstant().toEpochMilli()
    }

    private fun reqDateTime(obj: JsonValue.Obj, key: String, zone: ZoneId): Long =
        optDateTime(obj, key, zone) ?: fail("$key is missing")

    private fun optTime(obj: JsonValue.Obj, key: String): Int? {
        val raw = optString(obj, key, 20)?.trim() ?: return null
        if (raw == "null" || raw.isBlank()) return null
        val parsed = try {
            LocalTime.parse(raw, TIME_FMT)
        } catch (e: Exception) {
            try {
                LocalTime.parse(raw, DateTimeFormatter.ofPattern("HH:mm"))
            } catch (e2: Exception) {
                fail("$key is not a valid time")
            }
        }
        return parsed.toSecondOfDay()
    }
}

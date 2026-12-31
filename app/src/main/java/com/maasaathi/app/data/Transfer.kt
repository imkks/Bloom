package com.maasaathi.app.data

/**
 * Complete backup / restore — pure layer (no Android, JVM-testable).
 *
 * Format v4 (current): one JSON object with a manifest of per-table row
 * counts and EVERY Bloom table: profile, visits, checklist, supplements,
 * movement (kicks), contraction sessions+events, health, symptoms,
 * contacts, saved topics, questions, plan fields, list items,
 * ultrasounds, journal, kegel trainings+statistics, and the bump-photo
 * index. Bump photo *bytes* travel in the .apt transfer file, not JSON
 * (a JSON backup stays small and shareable; the index rows still export
 * so counts are honest). Legacy v3 backups (the previous Settings
 * export, which omitted movement/contraction/health/symptom/journal/
 * kegel tables) still import.
 *
 * Import safety contract:
 *  - The whole file is parsed and validated (version, types, ranges,
 *    string/row caps, manifest counts) BEFORE any live data is touched.
 *    Any failure throws [TransferException] and nothing changes.
 *  - Applying is a merge with natural-key dedupe, planned purely by
 *    [planImport] and executed by TransferStore in one Room transaction
 *    after writing an automatic pre-import backup. Re-importing the
 *    same file therefore yields identical state (idempotent) instead of
 *    the old duplicate-everything behaviour. Legitimate duplicate rows
 *    (e.g. two identical kegel trainings) are preserved via multiset
 *    dedupe: only the excess over what already exists is inserted.
 *  - Keyed tables (checklist, supplements, contacts, plan, saved
 *    topics) replace by key; kegel daily seconds keep the larger value
 *    (the legacy table accumulates per day).
 */

class TransferException(message: String) : Exception(message)

/** Contraction event with its session identified by start time (stable
 *  across devices, unlike the local autoincrement id). */
data class ContractionEventDto(
    val sessionStartEpochMs: Long,
    val startEpochMs: Long,
    val endEpochMs: Long? = null
)

/** Everything Bloom stores, in transfer shape. Ids are local-only and
 *  ignored by export/import (natural keys are used instead). */
data class BloomSnapshot(
    val profile: Profile = Profile(),
    val visits: List<VisitRecord> = emptyList(),
    val checklist: List<ChecklistState> = emptyList(),
    val supplements: List<SupplementLog> = emptyList(),
    val movement: List<MovementSession> = emptyList(),
    val contractionSessions: List<ContractionSession> = emptyList(),
    val contractionEvents: List<ContractionEventDto> = emptyList(),
    val health: List<HealthLog> = emptyList(),
    val symptoms: List<SymptomLog> = emptyList(),
    val contacts: List<Contact> = emptyList(),
    val savedTopics: List<SavedTopic> = emptyList(),
    val questions: List<Question> = emptyList(),
    val planFields: List<PlanField> = emptyList(),
    val listItems: List<UserListItem> = emptyList(),
    val ultrasounds: List<UltrasoundRecord> = emptyList(),
    val journal: List<JournalEntry> = emptyList(),
    val kegelTrainings: List<KegelTrainingRecord> = emptyList(),
    val kegelStatistics: List<KegelStatRecord> = emptyList(),
    val bumpPhotos: List<BumpPhoto> = emptyList(),
    val appointments: List<UserAppointment> = emptyList(),
    val birthPlanSelections: List<BirthPlanSelection> = emptyList(),
    val hospitalBagItems: List<HospitalBagItem> = emptyList()
) {
    fun counts(): Map<String, Int> = linkedMapOf(
        "visits" to visits.size,
        "checklist" to checklist.size,
        "supplements" to supplements.size,
        "movement" to movement.size,
        "contractionSessions" to contractionSessions.size,
        "contractionEvents" to contractionEvents.size,
        "health" to health.size,
        "symptoms" to symptoms.size,
        "contacts" to contacts.size,
        "savedTopics" to savedTopics.size,
        "questions" to questions.size,
        "planFields" to planFields.size,
        "listItems" to listItems.size,
        "ultrasounds" to ultrasounds.size,
        "journal" to journal.size,
        "kegelTrainings" to kegelTrainings.size,
        "kegelStatistics" to kegelStatistics.size,
        "bumpPhotos" to bumpPhotos.size,
        "appointments" to appointments.size,
        "birthPlanSelections" to birthPlanSelections.size,
        "hospitalBagItems" to hospitalBagItems.size
    )
    val totalRows: Int get() = counts().values.sum()
}

/** What an import will change. Empty plan = already up to date. */
data class ImportPlan(
    val profile: Profile,
    val profileChanged: Boolean,
    val visitsToInsert: List<VisitRecord> = emptyList(),
    val checklistUpserts: List<ChecklistState> = emptyList(),
    val supplementUpserts: List<SupplementLog> = emptyList(),
    val movementToInsert: List<MovementSession> = emptyList(),
    val contractionSessionsToInsert: List<ContractionSession> = emptyList(),
    /** session start -> new end (matched session whose end differs). */
    val contractionSessionEndUpdates: Map<Long, Long?> = emptyMap(),
    val contractionEventsToInsert: List<ContractionEventDto> = emptyList(),
    val healthToInsert: List<HealthLog> = emptyList(),
    val symptomsToInsert: List<SymptomLog> = emptyList(),
    val contactUpserts: List<Contact> = emptyList(),
    val savedTopicUpserts: List<SavedTopic> = emptyList(),
    val questionsToInsert: List<Question> = emptyList(),
    val planFieldUpserts: List<PlanField> = emptyList(),
    val listItemsToInsert: List<UserListItem> = emptyList(),
    val ultrasoundsToInsert: List<UltrasoundRecord> = emptyList(),
    val journalToInsert: List<JournalEntry> = emptyList(),
    val kegelTrainingsToInsert: List<KegelTrainingRecord> = emptyList(),
    val kegelStatUpserts: List<KegelStatRecord> = emptyList(),
    val bumpIndexUpserts: List<BumpPhoto> = emptyList(),
    val appointmentsToInsert: List<UserAppointment> = emptyList(),
    val birthPlanUpserts: List<BirthPlanSelection> = emptyList(),
    val hospitalBagToInsert: List<HospitalBagItem> = emptyList(),
    /** Rows in the file that already existed (skipped as duplicates). */
    val skippedDuplicates: Int = 0
) {
    val addedRows: Int get() =
        visitsToInsert.size + checklistUpserts.size + supplementUpserts.size +
            movementToInsert.size + contractionSessionsToInsert.size +
            contractionSessionEndUpdates.size + contractionEventsToInsert.size +
            healthToInsert.size + symptomsToInsert.size + contactUpserts.size +
            savedTopicUpserts.size + questionsToInsert.size + planFieldUpserts.size +
            listItemsToInsert.size + ultrasoundsToInsert.size + journalToInsert.size +
            kegelTrainingsToInsert.size + kegelStatUpserts.size + bumpIndexUpserts.size +
            appointmentsToInsert.size + birthPlanUpserts.size + hospitalBagToInsert.size

    /** Per-table added counts for the result summary UI. */
    fun addedCounts(): Map<String, Int> = linkedMapOf(
        "visits" to visitsToInsert.size,
        "checklist" to checklistUpserts.size,
        "supplements" to supplementUpserts.size,
        "movement" to movementToInsert.size,
        "contractionSessions" to contractionSessionsToInsert.size,
        "contractionEvents" to contractionEventsToInsert.size,
        "health" to healthToInsert.size,
        "symptoms" to symptomsToInsert.size,
        "contacts" to contactUpserts.size,
        "savedTopics" to savedTopicUpserts.size,
        "questions" to questionsToInsert.size,
        "planFields" to planFieldUpserts.size,
        "listItems" to listItemsToInsert.size,
        "ultrasounds" to ultrasoundsToInsert.size,
        "journal" to journalToInsert.size,
        "kegelTrainings" to kegelTrainingsToInsert.size,
        "kegelStatistics" to kegelStatUpserts.size,
        "bumpPhotos" to bumpIndexUpserts.size,
        "appointments" to appointmentsToInsert.size,
        "birthPlanSelections" to birthPlanUpserts.size,
        "hospitalBagItems" to hospitalBagToInsert.size
    ).filterValues { it > 0 }
}

/** Multiset difference: incoming rows beyond the multiplicity already in
 *  [existing], preserving legitimate duplicates and file order. */
internal fun <T, K> excessRows(
    existing: List<T>, incoming: List<T>, key: (T) -> K
): Pair<List<T>, Int> {
    val available = HashMap<K, Int>()
    for (row in existing) available.merge(key(row), 1, Int::plus)
    val toInsert = ArrayList<T>()
    var skipped = 0
    for (row in incoming) {
        val k = key(row)
        val left = available[k] ?: 0
        if (left > 0) {
            available[k] = left - 1
            skipped++
        } else {
            toInsert.add(row)
        }
    }
    return toInsert to skipped
}

/** Keyed upserts that would actually change something. */
internal fun <T, K> changedUpserts(
    existing: List<T>, incoming: List<T>, key: (T) -> K
): Pair<List<T>, Int> {
    val byKey = existing.associateBy(key)
    // Last row wins within the file for a repeated key.
    val deduped = LinkedHashMap<K, T>()
    for (row in incoming) deduped[key(row)] = row
    val upserts = deduped.values.filter { byKey[key(it)] != it }
    return upserts to (incoming.size - upserts.size)
}

/**
 * Plan a merge of [incoming] into [existing]. Pure: the same inputs
 * always produce the same plan, and planning the same file against the
 * post-import state produces an empty plan (idempotency).
 */
fun planImport(existing: BloomSnapshot, incoming: BloomSnapshot): ImportPlan {
    var skipped = 0
    fun <T, K> excess(e: List<T>, i: List<T>, key: (T) -> K): List<T> {
        val (rows, skip) = excessRows(e, i, key); skipped += skip; return rows
    }
    fun <T, K> upserts(e: List<T>, i: List<T>, key: (T) -> K): List<T> {
        val (rows, skip) = changedUpserts(e, i, key); skipped += skip; return rows
    }

    val visits = excess(existing.visits, incoming.visits) {
        listOf(it.dateEpochDay, it.place, it.weightKg, it.bpSystolic,
            it.bpDiastolic, it.haemoglobin, it.notes, it.nextDateEpochDay,
            it.babyHeartRateBpm)
    }
    val movement = excess(existing.movement, incoming.movement) {
        Triple(it.startEpochMs, it.endEpochMs, it.count)
    }
    val health = excess(existing.health, incoming.health) {
        listOf(it.dateEpochDay, it.kind, it.value1, it.value2, it.note)
    }
    val symptoms = excess(existing.symptoms, incoming.symptoms) {
        listOf(it.dateEpochDay, it.symptom, it.mood, it.sleep, it.note)
    }
    val questions = excess(existing.questions, incoming.questions) {
        listOf(it.text, it.asked, it.createdEpochMs, it.category, it.templateKey, it.answer)
    }
    val listItems = excess(existing.listItems, incoming.listItems) {
        listOf(it.kind, it.templateKey, it.title, it.done, it.createdEpochMs, it.sortOrder)
    }
    val ultrasounds = excess(existing.ultrasounds, incoming.ultrasounds) {
        listOf(it.dateEpochDay, it.scanKind, it.place, it.gestationalWeeks,
            it.gestationalDays, it.measurements, it.notes, it.nextDateEpochDay,
            it.createdEpochMs)
    }
    val journal = excess(existing.journal, incoming.journal) {
        listOf(it.dateEpochDay, it.timeMinutes, it.name, it.details, it.type, it.subtype)
    }
    val kegelTrainings = excess(existing.kegelTrainings, incoming.kegelTrainings) {
        Triple(it.level, it.day, it.dateEpochDay)
    }
    val appointments = excess(existing.appointments, incoming.appointments) {
        listOf(it.title, it.dateEpochDay, it.timeMinutes, it.place, it.notes,
            it.reminderMinutesBefore, it.done, it.createdEpochMs)
    }
    val hospitalBag = excess(existing.hospitalBagItems, incoming.hospitalBagItems) {
        listOf(it.bag, it.templateKey, it.label, it.packed, it.optional,
            it.sortOrder, it.createdEpochMs)
    }

    // Contraction sessions are identified by start; a matched session
    // adopts the file's end time (replace semantics for that field).
    val existingSessions = existing.contractionSessions.associateBy { it.startEpochMs }
    val sessionsToInsert = ArrayList<ContractionSession>()
    val sessionEndUpdates = LinkedHashMap<Long, Long?>()
    val seenSessionStarts = HashSet<Long>()
    for (s in incoming.contractionSessions) {
        if (!seenSessionStarts.add(s.startEpochMs)) { skipped++; continue }
        val match = existingSessions[s.startEpochMs]
        when {
            match == null -> sessionsToInsert.add(s)
            match.endEpochMs != s.endEpochMs -> sessionEndUpdates[s.startEpochMs] = s.endEpochMs
            else -> skipped++
        }
    }
    val events = excess(existing.contractionEvents, incoming.contractionEvents) {
        Triple(it.sessionStartEpochMs, it.startEpochMs, it.endEpochMs)
    }

    // Kegel daily seconds accumulate in the legacy app: keep the larger
    // value so merging two devices never loses training time, and
    // re-importing the same file changes nothing.
    val existingStats = existing.kegelStatistics.associateBy { it.dateEpochDay }
    val statUpserts = ArrayList<KegelStatRecord>()
    val incomingStats = LinkedHashMap<Long, Long>()
    for (s in incoming.kegelStatistics) {
        incomingStats.merge(s.dateEpochDay, s.seconds, ::maxOf)
    }
    for ((day, seconds) in incomingStats) {
        val current = existingStats[day]?.seconds
        if (current == null || seconds > current) {
            statUpserts.add(KegelStatRecord(day, seconds))
        }
    }
    skipped += incoming.kegelStatistics.size - statUpserts.size

    return ImportPlan(
        profile = incoming.profile,
        profileChanged = incoming.profile != existing.profile,
        visitsToInsert = visits,
        checklistUpserts = upserts(existing.checklist, incoming.checklist) { it.itemId },
        supplementUpserts = upserts(existing.supplements, incoming.supplements) { it.dateEpochDay },
        movementToInsert = movement,
        contractionSessionsToInsert = sessionsToInsert,
        contractionSessionEndUpdates = sessionEndUpdates,
        contractionEventsToInsert = events,
        healthToInsert = health,
        symptomsToInsert = symptoms,
        contactUpserts = upserts(existing.contacts, incoming.contacts) { it.role },
        savedTopicUpserts = upserts(existing.savedTopics, incoming.savedTopics) { it.topicId },
        questionsToInsert = questions,
        planFieldUpserts = upserts(existing.planFields, incoming.planFields) { it.key },
        listItemsToInsert = listItems,
        ultrasoundsToInsert = ultrasounds,
        journalToInsert = journal,
        kegelTrainingsToInsert = kegelTrainings,
        kegelStatUpserts = statUpserts,
        bumpIndexUpserts = upserts(existing.bumpPhotos, incoming.bumpPhotos) { it.slot },
        appointmentsToInsert = appointments,
        birthPlanUpserts = upserts(existing.birthPlanSelections, incoming.birthPlanSelections) { it.itemKey },
        hospitalBagToInsert = hospitalBag,
        skippedDuplicates = skipped
    )
}

/** Apply a plan to a snapshot in memory (tests + summary previews). */
fun applyPlan(existing: BloomSnapshot, plan: ImportPlan): BloomSnapshot {
    fun <T, K> mergeKeyed(e: List<T>, u: List<T>, key: (T) -> K): List<T> {
        val map = LinkedHashMap<K, T>()
        for (row in e) map[key(row)] = row
        for (row in u) map[key(row)] = row
        return map.values.toList()
    }
    val sessions = existing.contractionSessions.map { s ->
        if (plan.contractionSessionEndUpdates.containsKey(s.startEpochMs)) {
            s.copy(endEpochMs = plan.contractionSessionEndUpdates[s.startEpochMs])
        } else s
    } + plan.contractionSessionsToInsert
    return existing.copy(
        profile = plan.profile,
        visits = existing.visits + plan.visitsToInsert,
        checklist = mergeKeyed(existing.checklist, plan.checklistUpserts) { it.itemId },
        supplements = mergeKeyed(existing.supplements, plan.supplementUpserts) { it.dateEpochDay },
        movement = existing.movement + plan.movementToInsert,
        contractionSessions = sessions,
        contractionEvents = existing.contractionEvents + plan.contractionEventsToInsert,
        health = existing.health + plan.healthToInsert,
        symptoms = existing.symptoms + plan.symptomsToInsert,
        contacts = mergeKeyed(existing.contacts, plan.contactUpserts) { it.role },
        savedTopics = mergeKeyed(existing.savedTopics, plan.savedTopicUpserts) { it.topicId },
        questions = existing.questions + plan.questionsToInsert,
        planFields = mergeKeyed(existing.planFields, plan.planFieldUpserts) { it.key },
        listItems = existing.listItems + plan.listItemsToInsert,
        ultrasounds = existing.ultrasounds + plan.ultrasoundsToInsert,
        journal = existing.journal + plan.journalToInsert,
        kegelTrainings = existing.kegelTrainings + plan.kegelTrainingsToInsert,
        kegelStatistics = mergeKeyed(existing.kegelStatistics, plan.kegelStatUpserts) { it.dateEpochDay },
        bumpPhotos = mergeKeyed(existing.bumpPhotos, plan.bumpIndexUpserts) { it.slot },
        appointments = existing.appointments + plan.appointmentsToInsert,
        birthPlanSelections = mergeKeyed(existing.birthPlanSelections, plan.birthPlanUpserts) { it.itemKey },
        hospitalBagItems = existing.hospitalBagItems + plan.hospitalBagToInsert
    )
}

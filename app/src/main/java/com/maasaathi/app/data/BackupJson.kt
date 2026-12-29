package com.maasaathi.app.data

/**
 * Bloom backup JSON: v4 writer + v3/v4 validating reader (pure Kotlin).
 * See Transfer.kt for the import-safety contract. Validation is strict
 * about types and ranges and runs completely before any live data is
 * touched; unknown extra keys are ignored for forward compatibility,
 * but a newer format version is rejected rather than half-read.
 */
object BackupJson {
    const val CURRENT_VERSION = 5
    const val MAX_FILE_BYTES = 25 * 1024 * 1024
    const val MAX_ROWS_PER_TABLE = 20_000
    const val MAX_TOTAL_ROWS = 100_000

    // Plausible-value bounds (generous; they exist to reject corruption
    // and abuse, not to judge real records).
    private val EPOCH_DAY_RANGE = -25_567L..47_846L // 1900-01-01..2100-12-31
    private val EPOCH_MS_RANGE = 0L..4_102_444_800_000L // 1970..2100

    fun write(snapshot: BloomSnapshot, exportedAtEpochMs: Long): String {
        val p = snapshot.profile
        val counts = snapshot.counts()
        val eventsBySession = snapshot.contractionEvents.groupBy { it.sessionStartEpochMs }
        val root = jObj(
            "app" to jStr("bloom"),
            "format" to jStr("bloom-backup"),
            "version" to jNum(CURRENT_VERSION),
            "exportedAtEpochMs" to jNum(exportedAtEpochMs),
            "manifest" to jObj(
                "totalRows" to jNum(snapshot.totalRows),
                "counts" to JsonValue.Obj(
                    counts.mapValues { jNum(it.value) }
                )
            ),
            "profile" to jObj(
                "onboarded" to jBool(p.onboarded),
                "language" to jStr(p.language),
                "name" to jStr(p.name),
                "dueDateEpochDay" to jNumOrNull(p.dueDateEpochDay),
                "dateMethod" to jStr(p.dateMethod),
                "bloodGroup" to jStr(p.bloodGroup),
                "facilityName" to jStr(p.facilityName),
                "discreetNotifications" to jBool(p.discreetNotifications),
                "remindersEnabled" to jBool(p.remindersEnabled),
                "anniversaryEnabled" to jBool(p.anniversaryEnabled),
                "textScale" to jNum(p.textScale.toDouble()),
                "localHealthDay" to jStr(p.localHealthDay),
                "weightUnit" to jStr(p.weightUnit),
                "lengthUnit" to jStr(p.lengthUnit),
                "country" to jStr(p.country),
                "emergencyNumber" to jStr(p.emergencyNumber),
                "reducedMotion" to jBool(p.reducedMotion),
                "babyBirthdayEpochMs" to jNumOrNull(p.babyBirthdayEpochMs),
                "babyGender" to jStr(p.babyGender),
                "babyWeightKg" to jNumOrNull(p.babyWeightKg),
                "babyHeightM" to jNumOrNull(p.babyHeightM),
                "momPreWeightKg" to jNumOrNull(p.momPreWeightKg),
                "momHeightM" to jNumOrNull(p.momHeightM),
                "kegelLevel" to jNum(p.kegelLevel),
                "kegelDay" to jNum(p.kegelDay),
                "themeMode" to jStr(p.themeMode),
                "consentAcceptedEpochMs" to jNum(p.consentAcceptedEpochMs),
                "lifecycle" to jStr(p.lifecycle),
                "babyName" to jStr(p.babyName),
                "pausedReason" to jStr(p.pausedReason),
                "pausedEpochDay" to jNumOrNull(p.pausedEpochDay),
                "cycleLengthDays" to jNum(p.cycleLengthDays),
                "sizeGuideLens" to jStr(p.sizeGuideLens),
                "heroSkinTone" to jNum(p.heroSkinTone)
                // lastAnniversary/firstSeen and appLock PIN are device-local
                // and deliberately not backed up.
            ),
            "visits" to jArr(snapshot.visits.map { v ->
                jObj(
                    "date" to jNum(v.dateEpochDay), "place" to jStr(v.place),
                    "weightKg" to jNumOrNull(v.weightKg),
                    "bpSys" to jNumOrNull(v.bpSystolic),
                    "bpDia" to jNumOrNull(v.bpDiastolic),
                    "hb" to jNumOrNull(v.haemoglobin),
                    "notes" to jStr(v.notes),
                    "nextDate" to jNumOrNull(v.nextDateEpochDay),
                    "babyHeartRateBpm" to jNumOrNull(v.babyHeartRateBpm)
                )
            }),
            "checklist" to jArr(snapshot.checklist.map { c ->
                jObj("id" to jStr(c.itemId), "done" to jBool(c.done),
                    "updatedEpochMs" to jNum(c.updatedEpochMs))
            }),
            "supplements" to jArr(snapshot.supplements.map { s ->
                jObj("date" to jNum(s.dateEpochDay), "taken" to jBool(s.taken),
                    "updatedEpochMs" to jNum(s.updatedEpochMs))
            }),
            "movement" to jArr(snapshot.movement.map { m ->
                jObj("startEpochMs" to jNum(m.startEpochMs),
                    "endEpochMs" to jNumOrNull(m.endEpochMs),
                    "count" to jNum(m.count))
            }),
            "contractionSessions" to jArr(snapshot.contractionSessions.map { s ->
                jObj(
                    "startEpochMs" to jNum(s.startEpochMs),
                    "endEpochMs" to jNumOrNull(s.endEpochMs),
                    "events" to jArr(
                        (eventsBySession[s.startEpochMs] ?: emptyList()).map { e ->
                            jObj("startEpochMs" to jNum(e.startEpochMs),
                                "endEpochMs" to jNumOrNull(e.endEpochMs))
                        }
                    )
                )
            }),
            "health" to jArr(snapshot.health.map { h ->
                jObj("date" to jNum(h.dateEpochDay), "kind" to jStr(h.kind),
                    "value1" to jNum(h.value1), "value2" to jNumOrNull(h.value2),
                    "note" to jStr(h.note))
            }),
            "symptoms" to jArr(snapshot.symptoms.map { s ->
                jObj("date" to jNum(s.dateEpochDay), "symptom" to jStr(s.symptom),
                    "mood" to jStr(s.mood), "sleep" to jStr(s.sleep),
                    "note" to jStr(s.note))
            }),
            "contacts" to jArr(snapshot.contacts.map { c ->
                jObj("role" to jStr(c.role), "name" to jStr(c.name),
                    "phone" to jStr(c.phone))
            }),
            "savedTopics" to jArr(snapshot.savedTopics.map { t ->
                jObj("topicId" to jStr(t.topicId),
                    "savedEpochMs" to jNum(t.savedEpochMs))
            }),
            "questions" to jArr(snapshot.questions.map { q ->
                jObj("text" to jStr(q.text), "asked" to jBool(q.asked),
                    "createdEpochMs" to jNum(q.createdEpochMs),
                    "category" to jStr(q.category),
                    "templateKey" to (q.templateKey?.let { jStr(it) } ?: JsonValue.Null),
                    "answer" to jStr(q.answer))
            }),
            "plan" to jArr(snapshot.planFields.map { f ->
                jObj("key" to jStr(f.key), "value" to jStr(f.value))
            }),
            "listItems" to jArr(snapshot.listItems.map { item ->
                jObj("kind" to jStr(item.kind),
                    "templateKey" to (item.templateKey?.let { jStr(it) }
                        ?: JsonValue.Null),
                    "title" to jStr(item.title), "done" to jBool(item.done),
                    "createdEpochMs" to jNum(item.createdEpochMs),
                    "sortOrder" to jNum(item.sortOrder))
            }),
            "ultrasounds" to jArr(snapshot.ultrasounds.map { r ->
                jObj("date" to jNum(r.dateEpochDay), "scanKind" to jStr(r.scanKind),
                    "place" to jStr(r.place),
                    "gestationalWeeks" to jNumOrNull(r.gestationalWeeks),
                    "gestationalDays" to jNumOrNull(r.gestationalDays),
                    "measurements" to jStr(r.measurements),
                    "notes" to jStr(r.notes),
                    "nextDate" to jNumOrNull(r.nextDateEpochDay),
                    "createdEpochMs" to jNum(r.createdEpochMs))
            }),
            "journal" to jArr(snapshot.journal.map { j ->
                jObj("date" to jNum(j.dateEpochDay),
                    "timeSecondOfDay" to jNumOrNull(j.timeMinutes?.times(60)),
                    "name" to jStr(j.name), "details" to jStr(j.details),
                    "type" to jStr(j.type), "subtype" to jStr(j.subtype))
            }),
            "kegelTrainings" to jArr(snapshot.kegelTrainings.map { t ->
                jObj("level" to jNum(t.level), "day" to jNum(t.day),
                    "date" to jNum(t.dateEpochDay))
            }),
            "kegelStatistics" to jArr(snapshot.kegelStatistics.map { s ->
                jObj("date" to jNum(s.dateEpochDay), "seconds" to jNum(s.seconds))
            }),
            "bumpPhotos" to jArr(snapshot.bumpPhotos.map { b ->
                jObj("slot" to jStr(b.slot),
                    "updatedEpochMs" to jNum(b.updatedEpochMs),
                    "byteSize" to jNum(b.byteSize))
            }),
            "appointments" to jArr(snapshot.appointments.map { a ->
                jObj("title" to jStr(a.title), "date" to jNum(a.dateEpochDay),
                    "timeMinutes" to jNumOrNull(a.timeMinutes),
                    "place" to jStr(a.place), "notes" to jStr(a.notes),
                    "reminderMinutesBefore" to jNumOrNull(a.reminderMinutesBefore),
                    "done" to jBool(a.done),
                    "createdEpochMs" to jNum(a.createdEpochMs))
            }),
            "birthPlanSelections" to jArr(snapshot.birthPlanSelections.map { b ->
                jObj("itemKey" to jStr(b.itemKey), "category" to jStr(b.category),
                    "customText" to jStr(b.customText), "status" to jStr(b.status),
                    "note" to jStr(b.note), "updatedEpochMs" to jNum(b.updatedEpochMs))
            }),
            "hospitalBagItems" to jArr(snapshot.hospitalBagItems.map { item ->
                jObj("bag" to jStr(item.bag),
                    "templateKey" to (item.templateKey?.let { jStr(it) } ?: JsonValue.Null),
                    "label" to jStr(item.label), "packed" to jBool(item.packed),
                    "optional" to jBool(item.optional), "sortOrder" to jNum(item.sortOrder),
                    "createdEpochMs" to jNum(item.createdEpochMs))
            })
        )
        return JsonMini.stringify(root)
    }

    /** Parse + fully validate. Throws [TransferException] on any problem;
     *  the caller's live data is untouched in that case. */
    fun read(text: String, currentProfile: Profile): BloomSnapshot {
        if (text.toByteArray(Charsets.UTF_8).size > MAX_FILE_BYTES) {
            throw TransferException("Backup file is too large")
        }
        val root = try {
            JsonMini.parse(text)
        } catch (e: JsonParseException) {
            throw TransferException("Not a valid backup file (${e.message})")
        }
        val obj = root as? JsonValue.Obj
            ?: throw TransferException("Backup file is not a JSON object")
        val app = (obj["app"] as? JsonValue.Str)?.value
        if (app !in setOf("bloom", "maasaathi")) {
            throw TransferException("Not a Bloom backup file")
        }
        val version = (obj["version"] as? JsonValue.Num)?.asInt()
            ?: throw TransferException("Backup version is missing")
        if (version > CURRENT_VERSION) {
            throw TransferException(
                "This backup was made by a newer Bloom (version $version). " +
                    "Update Bloom, then restore."
            )
        }
        if (version < 3) throw TransferException("Unsupported backup version $version")

        val r = Reader(obj)
        val profile = readProfile(obj["profile"], currentProfile, version)

        val visits = r.rows("visits") { o ->
            VisitRecord(
                dateEpochDay = o.epochDay("date"),
                place = o.str("place", 500),
                weightKg = o.optDouble("weightKg", 20.0..400.0),
                bpSystolic = o.optInt("bpSys", 40..300),
                bpDiastolic = o.optInt("bpDia", 20..200),
                haemoglobin = o.optDouble("hb", 2.0..25.0),
                notes = o.str("notes", 20_000),
                nextDateEpochDay = o.optEpochDay("nextDate"),
                babyHeartRateBpm = o.optInt("babyHeartRateBpm", 40..240)
            )
        }
        val checklist = r.rows("checklist") { o ->
            ChecklistState(o.str("id", 200).nonBlank("checklist id"),
                o.bool("done"), o.optEpochMs("updatedEpochMs") ?: 0)
        }
        val supplements = r.rows("supplements") { o ->
            SupplementLog(o.epochDay("date"), o.bool("taken"),
                o.optEpochMs("updatedEpochMs") ?: 0)
        }
        val movement = if (version >= 4) r.rows("movement") { o ->
            val start = o.epochMs("startEpochMs")
            val end = o.optEpochMs("endEpochMs")
            if (end != null && end < start) fail("movement end before start")
            MovementSession(startEpochMs = start, endEpochMs = end,
                count = o.int("count", 0..100_000))
        } else emptyList()

        val sessions = ArrayList<ContractionSession>()
        val events = ArrayList<ContractionEventDto>()
        if (version >= 4) {
            r.rows("contractionSessions") { o ->
                val start = o.epochMs("startEpochMs")
                val end = o.optEpochMs("endEpochMs")
                if (end != null && end < start) fail("contraction session end before start")
                sessions.add(ContractionSession(startEpochMs = start, endEpochMs = end))
                val evArr = o.raw("events")
                if (evArr != null && evArr !is JsonValue.Null) {
                    val arr = evArr as? JsonValue.Arr
                        ?: fail("contraction events must be a list")
                    if (arr.items.size > MAX_ROWS_PER_TABLE) fail("too many contraction events")
                    for (item in arr.items) {
                        val eo = Row(item, "contraction event")
                        val es = eo.epochMs("startEpochMs")
                        val ee = eo.optEpochMs("endEpochMs")
                        if (ee != null && ee < es) fail("contraction end before start")
                        events.add(ContractionEventDto(start, es, ee))
                    }
                }
                Unit
            }
        }

        val health = if (version >= 4) r.rows("health") { o ->
            HealthLog(
                dateEpochDay = o.epochDay("date"),
                kind = o.str("kind", 50).nonBlank("health kind"),
                value1 = o.double("value1", -10_000.0..10_000.0),
                value2 = o.optDouble("value2", -10_000.0..10_000.0),
                note = o.str("note", 20_000)
            )
        } else emptyList()
        val symptoms = if (version >= 4) r.rows("symptoms") { o ->
            SymptomLog(
                dateEpochDay = o.epochDay("date"),
                symptom = o.str("symptom", 500), mood = o.str("mood", 500),
                sleep = o.str("sleep", 500), note = o.str("note", 20_000)
            )
        } else emptyList()
        val contacts = r.rows("contacts") { o ->
            Contact(o.str("role", 100).nonBlank("contact role"),
                o.str("name", 500), o.str("phone", 50))
        }
        val savedTopics = readSavedTopics(obj["savedTopics"], version)
        val questions = r.rows("questions") { o ->
            Question(
                text = o.str("text", 20_000),
                asked = o.bool("asked"),
                createdEpochMs = o.optEpochMs("createdEpochMs") ?: 0,
                category = o.str("category", 100),
                templateKey = o.optStr("templateKey", 200),
                answer = o.str("answer", 20_000)
            )
        }
        val plan = r.rows("plan") { o ->
            PlanField(o.str("key", 200).nonBlank("plan key"),
                o.str("value", 20_000))
        }
        val listItems = r.rows("listItems") { o ->
            UserListItem(
                kind = o.str("kind", 50).let {
                    if (it in setOf("todo", "shop")) it else fail("unknown list kind")
                },
                templateKey = o.optStr("templateKey", 200),
                title = o.str("title", 2_000),
                done = o.bool("done"),
                createdEpochMs = o.optEpochMs("createdEpochMs") ?: 0,
                sortOrder = o.optInt("sortOrder", -100_000..100_000) ?: 0
            )
        }
        val ultrasounds = r.rows("ultrasounds") { o ->
            UltrasoundRecord(
                dateEpochDay = o.epochDay("date"),
                scanKind = o.str("scanKind", 50).ifBlank { "other" },
                place = o.str("place", 500),
                gestationalWeeks = o.optInt("gestationalWeeks", 0..45),
                gestationalDays = o.optInt("gestationalDays", 0..6),
                measurements = o.str("measurements", 20_000),
                notes = o.str("notes", 20_000),
                nextDateEpochDay = o.optEpochDay("nextDate"),
                createdEpochMs = o.optEpochMs("createdEpochMs") ?: 0
            )
        }
        val journal = if (version >= 4) r.rows("journal") { o ->
            JournalEntry(
                dateEpochDay = o.epochDay("date"),
                timeMinutes = o.optInt("timeSecondOfDay", 0..86_399)?.div(60),
                name = o.str("name", 2_000),
                details = o.str("details", 20_000),
                type = o.str("type", 50).let {
                    if (it in JOURNAL_TYPES) it else "NOTE"
                },
                subtype = o.str("subtype", 50).let {
                    if (it in JOURNAL_SUBTYPES) it else "NONE"
                }
            )
        } else emptyList()
        val kegelTrainings = if (version >= 4) r.rows("kegelTrainings") { o ->
            KegelTrainingRecord(
                level = o.int("level", 1..20), day = o.int("day", 1..12),
                dateEpochDay = o.epochDay("date")
            )
        } else emptyList()
        val kegelStats = if (version >= 4) r.rows("kegelStatistics") { o ->
            KegelStatRecord(o.epochDay("date"),
                o.long("seconds", 0L..86_400L * 366))
        } else emptyList()
        val bump = if (version >= 4) r.rows("bumpPhotos") { o ->
            val slot = o.str("slot", 50)
            if (!BumpSlots.isAllowed(slot)) fail("unknown bump photo slot")
            BumpPhoto(slot, o.optEpochMs("updatedEpochMs") ?: 0,
                o.long("byteSize", 0L..64L * 1024 * 1024))
        } else emptyList()

        val appointments = if (version >= 4) r.rows("appointments") { o ->
            UserAppointment(
                title = o.str("title", 500).nonBlank("appointment title"),
                dateEpochDay = o.epochDay("date"),
                timeMinutes = o.optInt("timeMinutes", 0..1439),
                place = o.str("place", 500),
                notes = o.str("notes", 20_000),
                reminderMinutesBefore = o.optInt("reminderMinutesBefore", 0..10_080),
                done = o.bool("done"),
                createdEpochMs = o.optEpochMs("createdEpochMs") ?: 0
            )
        } else emptyList()

        val birthPlanSelections = if (version >= 5) r.rows("birthPlanSelections") { o ->
            BirthPlanSelection(
                itemKey = o.str("itemKey", 200).nonBlank("birth plan key"),
                category = o.str("category", 100),
                customText = o.str("customText", 2_000),
                status = o.str("status", 30).let {
                    if (it in BirthPlanStatus.ALL) it else BirthPlanStatus.PREFER
                },
                note = o.str("note", 5_000),
                updatedEpochMs = o.optEpochMs("updatedEpochMs") ?: 0
            )
        } else emptyList()

        val hospitalBagItems = if (version >= 5) r.rows("hospitalBagItems") { o ->
            HospitalBagItem(
                bag = o.str("bag", 30).let {
                    if (it in HospitalBagKind.SET) it else HospitalBagKind.MUM
                },
                templateKey = o.optStr("templateKey", 200),
                label = o.str("label", 2_000),
                packed = o.bool("packed"),
                optional = o.bool("optional"),
                sortOrder = o.optInt("sortOrder", -100_000..100_000) ?: 0,
                createdEpochMs = o.optEpochMs("createdEpochMs") ?: 0
            )
        } else emptyList()

        val snapshot = BloomSnapshot(
            profile = profile, visits = visits, checklist = checklist,
            supplements = supplements, movement = movement,
            contractionSessions = sessions, contractionEvents = events,
            health = health, symptoms = symptoms, contacts = contacts,
            savedTopics = savedTopics, questions = questions,
            planFields = plan, listItems = listItems,
            ultrasounds = ultrasounds, journal = journal,
            kegelTrainings = kegelTrainings, kegelStatistics = kegelStats,
            bumpPhotos = bump, appointments = appointments,
            birthPlanSelections = birthPlanSelections,
            hospitalBagItems = hospitalBagItems
        )
        if (snapshot.totalRows > MAX_TOTAL_ROWS) {
            throw TransferException("Backup has too many records")
        }
        verifyManifest(obj["manifest"], snapshot)
        return snapshot
    }

    val JOURNAL_TYPES = setOf("NOTE", "SYMPTOM", "MOOD", "APPOINTMENT")
    val JOURNAL_SUBTYPES = setOf(
        "NONE", "HAPPY", "SAD", "ANXIOUS", "ANGRY", "EXCITED", "TIRED",
        "CALM", "MOOD_SWINGS", "NAUSEA", "VOMITING", "HEARTBURN",
        "BACKACHE", "CONSTIPATION", "HEADACHE", "CRAMPING"
    )

    private fun verifyManifest(manifest: JsonValue?, snapshot: BloomSnapshot) {
        if (manifest == null || manifest is JsonValue.Null) return
        val m = manifest as? JsonValue.Obj
            ?: throw TransferException("Backup manifest is damaged")
        val counts = m["counts"] as? JsonValue.Obj ?: return
        val actual = snapshot.counts()
        for ((table, expected) in actual) {
            val declared = (counts[table] as? JsonValue.Num)?.asInt() ?: continue
            if (declared != expected) {
                throw TransferException(
                    "Backup manifest does not match its contents ($table)"
                )
            }
        }
    }

    private fun readSavedTopics(v: JsonValue?, version: Int): List<SavedTopic> {
        if (v == null || v is JsonValue.Null) return emptyList()
        val arr = v as? JsonValue.Arr
            ?: throw TransferException("savedTopics must be a list")
        if (arr.items.size > MAX_ROWS_PER_TABLE) {
            throw TransferException("Too many saved topics")
        }
        return arr.items.map { item ->
            when (item) {
                // v3 stored bare topic id strings.
                is JsonValue.Str -> SavedTopic(
                    item.value.also {
                        if (it.isBlank() || it.length > 200) {
                            throw TransferException("Bad saved topic id")
                        }
                    }, 0
                )
                is JsonValue.Obj -> {
                    val row = Row(item, "saved topic")
                    SavedTopic(row.str("topicId", 200).nonBlank("topic id"),
                        row.optEpochMs("savedEpochMs") ?: 0)
                }
                else -> throw TransferException("Bad saved topic entry")
            }
        }
    }

    private fun readProfile(
        v: JsonValue?, current: Profile, version: Int
    ): Profile {
        if (v == null || v is JsonValue.Null) return current.copy(onboarded = true)
        val o = Row(v, "profile")
        val language = o.optStr("language", 20) ?: current.language
        if (language !in setOf("en", "hi")) {
            throw TransferException("Unsupported language in backup")
        }
        return current.copy(
            onboarded = true,
            language = language,
            name = o.optStr("name", 500) ?: current.name,
            dueDateEpochDay = if (o.has("dueDateEpochDay")) o.optEpochDay("dueDateEpochDay")
                else current.dueDateEpochDay,
            dateMethod = o.optStr("dateMethod", 50) ?: current.dateMethod,
            bloodGroup = o.optStr("bloodGroup", 20) ?: current.bloodGroup,
            facilityName = o.optStr("facilityName", 500) ?: current.facilityName,
            discreetNotifications = o.optBool("discreetNotifications")
                ?: current.discreetNotifications,
            remindersEnabled = o.optBool("remindersEnabled") ?: current.remindersEnabled,
            anniversaryEnabled = o.optBool("anniversaryEnabled")
                ?: current.anniversaryEnabled,
            textScale = (o.optDouble("textScale", 0.85..1.45)
                ?: current.textScale.toDouble()).toFloat(),
            localHealthDay = o.optStr("localHealthDay", 500) ?: current.localHealthDay,
            weightUnit = (o.optStr("weightUnit", 10) ?: current.weightUnit).let {
                if (it in setOf("kg", "lb")) it
                else throw TransferException("Bad weight unit in backup")
            },
            lengthUnit = (o.optStr("lengthUnit", 10) ?: current.lengthUnit).let {
                if (it in setOf("cm", "in")) it
                else throw TransferException("Bad length unit in backup")
            },
            country = o.optStr("country", 100) ?: current.country,
            emergencyNumber = o.optStr("emergencyNumber", 50)
                ?: current.emergencyNumber,
            reducedMotion = o.optBool("reducedMotion") ?: current.reducedMotion,
            babyBirthdayEpochMs = if (version >= 4 && o.has("babyBirthdayEpochMs"))
                o.optEpochMs("babyBirthdayEpochMs") else current.babyBirthdayEpochMs,
            babyGender = (o.optStr("babyGender", 10) ?: current.babyGender).let {
                if (it in setOf("", "BOY", "GIRL", "prefer_not_to_say")) it else ""
            },
            babyWeightKg = if (o.has("babyWeightKg"))
                o.optDouble("babyWeightKg", 0.2..8.0) else current.babyWeightKg,
            babyHeightM = if (o.has("babyHeightM"))
                o.optDouble("babyHeightM", 0.2..0.8) else current.babyHeightM,
            momPreWeightKg = if (o.has("momPreWeightKg"))
                o.optDouble("momPreWeightKg", 20.0..400.0) else current.momPreWeightKg,
            momHeightM = if (o.has("momHeightM"))
                o.optDouble("momHeightM", 0.5..2.5) else current.momHeightM,
            kegelLevel = o.optInt("kegelLevel", 1..20) ?: current.kegelLevel,
            kegelDay = o.optInt("kegelDay", 1..12) ?: current.kegelDay,
            themeMode = (o.optStr("themeMode", 20) ?: current.themeMode).let {
                if (it in setOf("system", "light", "dark")) it else "system"
            },
            consentAcceptedEpochMs = o.optEpochMs("consentAcceptedEpochMs")
                ?: current.consentAcceptedEpochMs,
            lifecycle = (o.optStr("lifecycle", 20) ?: current.lifecycle).let {
                if (it in setOf("active", "postpartum", "paused")) it else "active"
            },
            babyName = o.optStr("babyName", 200) ?: current.babyName,
            pausedReason = (o.optStr("pausedReason", 20) ?: current.pausedReason).let {
                if (it in setOf("", "loss", "other")) it else ""
            },
            pausedEpochDay = if (o.has("pausedEpochDay"))
                o.optEpochDay("pausedEpochDay") else current.pausedEpochDay,
            cycleLengthDays = o.optInt("cycleLengthDays", 21..35)
                ?: current.cycleLengthDays,
            sizeGuideLens = (o.optStr("sizeGuideLens", 20) ?: current.sizeGuideLens).let {
                if (it in setOf("fruit", "sweet", "animal")) it else "fruit"
            },
            heroSkinTone = o.optInt("heroSkinTone", 0..2) ?: current.heroSkinTone,
            demoMode = false
        )
    }

    internal fun fail(msg: String): Nothing = throw TransferException(msg)

    /** Typed field access over one JSON object row. */
    internal class Row(private val value: JsonValue, private val what: String) {
        private val obj: JsonValue.Obj = value as? JsonValue.Obj
            ?: throw TransferException("$what entry is damaged")

        fun raw(key: String): JsonValue? = obj[key]
        fun has(key: String): Boolean = obj[key] != null

        fun str(key: String, maxLen: Int): String = optStr(key, maxLen) ?: ""
        fun optStr(key: String, maxLen: Int): String? {
            val v = obj[key] ?: return null
            if (v is JsonValue.Null) return null
            val s = (v as? JsonValue.Str)?.value
                ?: throw TransferException("$what.$key must be text")
            if (s.length > maxLen) throw TransferException("$what.$key is too long")
            return s
        }

        fun bool(key: String): Boolean = optBool(key) ?: false
        fun optBool(key: String): Boolean? {
            val v = obj[key] ?: return null
            if (v is JsonValue.Null) return null
            return (v as? JsonValue.Bool)?.value
                ?: throw TransferException("$what.$key must be true or false")
        }

        fun long(key: String, range: LongRange): Long =
            optLong(key, range) ?: throw TransferException("$what.$key is missing")
        fun optLong(key: String, range: LongRange): Long? {
            val v = obj[key] ?: return null
            if (v is JsonValue.Null) return null
            val n = (v as? JsonValue.Num)?.asLong()
                ?: throw TransferException("$what.$key must be a whole number")
            if (n !in range) throw TransferException("$what.$key is out of range")
            return n
        }

        fun int(key: String, range: IntRange): Int =
            optInt(key, range) ?: throw TransferException("$what.$key is missing")
        fun optInt(key: String, range: IntRange): Int? =
            optLong(key, range.first.toLong()..range.last.toLong())?.toInt()

        fun double(key: String, range: ClosedFloatingPointRange<Double>): Double =
            optDouble(key, range) ?: throw TransferException("$what.$key is missing")
        fun optDouble(key: String, range: ClosedFloatingPointRange<Double>): Double? {
            val v = obj[key] ?: return null
            if (v is JsonValue.Null) return null
            val n = (v as? JsonValue.Num)?.asDouble()
                ?: throw TransferException("$what.$key must be a number")
            if (n !in range) throw TransferException("$what.$key is out of range")
            return n
        }

        fun epochDay(key: String): Long = long(key, EPOCH_DAY_RANGE)
        fun optEpochDay(key: String): Long? = optLong(key, EPOCH_DAY_RANGE)
        fun epochMs(key: String): Long = long(key, EPOCH_MS_RANGE)
        fun optEpochMs(key: String): Long? = optLong(key, EPOCH_MS_RANGE)
    }

    private class Reader(private val root: JsonValue.Obj) {
        fun <T> rows(table: String, map: (Row) -> T): List<T> {
            val v = root[table] ?: return emptyList()
            if (v is JsonValue.Null) return emptyList()
            val arr = v as? JsonValue.Arr
                ?: throw TransferException("$table must be a list")
            if (arr.items.size > MAX_ROWS_PER_TABLE) {
                throw TransferException("Too many $table records in backup")
            }
            return arr.items.map { map(Row(it, table)) }
        }
    }
}

internal fun String.nonBlank(what: String): String =
    if (isBlank()) throw TransferException("Missing $what") else this

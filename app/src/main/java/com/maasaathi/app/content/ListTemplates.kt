package com.maasaathi.app.content

/**
 * Bloom — ready-made to-do / shopping list templates. English-first;
 * Hindi optional. Pure Kotlin: no Android or Room types here.
 *
 * DRAFT — clinical and language review required before release.
 * Original wording written for this app. Templates are gentle
 * suggestions, not instructions: families skip whatever does not apply
 * to them, and anything about tests or visits is phrased as "ask /
 * confirm" so the woman's own midwife or doctor stays the authority.
 * The hospital template covers tasks and documents and deliberately
 * complements (rather than repeats) the hospital-bag packing checklist.
 * The shopping template is only a list on the phone — nothing is sold,
 * ordered or linked from the app.
 */

/** Values stored in UserListItem.kind. */
const val LIST_KIND_TODO = "todo"
const val LIST_KIND_SHOP = "shop"

/** One suggested item. [key] is stable forever: it is what gets stored
 *  in the database, so labels can be reworded or re-translated later
 *  without breaking saved lists. Keys are unique across all templates. */
data class ListTemplateItem(
    val key: String,
    val labelHi: String,
    val labelEn: String,
)

data class ListTemplate(
    val key: String,
    val titleHi: String,
    val titleEn: String,
    /** Which list this template adds to: [LIST_KIND_TODO] or [LIST_KIND_SHOP]. */
    val kind: String,
    val items: List<ListTemplateItem>,
)

val listTemplates: List<ListTemplate> = listOf(
    ListTemplate(
        key = "hospital",
        titleHi = "अस्पताल की तैयारी",
        titleEn = "Hospital readiness",
        kind = LIST_KIND_TODO,
        items = listOf(
            ListTemplateItem(
                "hospital_confirm_facility",
                "परिवार के साथ अस्पताल का नाम और पता पक्का करें",
                "Confirm the hospital name and address with your family",
            ),
            ListTemplateItem(
                "hospital_save_phone",
                "अस्पताल का फ़ोन नंबर फ़ोन में सहेजें",
                "Save the hospital phone number in your phone",
            ),
            ListTemplateItem(
                "hospital_notes_folder",
                "गर्भावस्था नोट्स और रिपोर्टें एक फ़ाइल में रखें",
                "Keep pregnancy notes and reports together in one folder",
            ),
            ListTemplateItem(
                "hospital_ask_documents",
                "अस्पताल से पूछें कि कौन से काग़ज़ात साथ लाने हैं",
                "Ask the hospital which documents to bring",
            ),
            ListTemplateItem(
                "hospital_blood_group",
                "अपना रक्त समूह ऐसी जगह लिखें जहाँ परिवार देख सके",
                "Write your blood group where your family can find it",
            ),
            ListTemplateItem(
                "hospital_travel_plan",
                "दिन हो या रात, अस्पताल जाने का साधन तय करें",
                "Plan how you will travel to hospital, day or night",
            ),
            ListTemplateItem(
                "hospital_cash_aside",
                "यात्रा और खाने के लिए कुछ पैसे अलग रखें",
                "Keep some cash aside for travel and food",
            ),
            ListTemplateItem(
                "hospital_companion",
                "तय करें कि अस्पताल में आपके साथ कौन रहेगा",
                "Decide who will stay with you at the hospital",
            ),
            ListTemplateItem(
                "hospital_charge_phone",
                "फ़ोन चार्ज रखें और चार्जर पास रखें",
                "Keep your phone charged and the charger handy",
            ),
            ListTemplateItem(
                "hospital_tell_family",
                "परिवार के किसी सदस्य को अपनी योजना बताएँ",
                "Tell a family member your plan for the birth",
            ),
        ),
    ),
    ListTemplate(
        key = "baby_essentials",
        titleHi = "शिशु के लिए ज़रूरी सामान",
        titleEn = "Baby essentials",
        kind = LIST_KIND_SHOP,
        items = listOf(
            ListTemplateItem(
                "baby_soft_clothes",
                "नरम सूती कपड़े (कुछ जोड़ी)",
                "Soft cotton clothes (a few sets)",
            ),
            ListTemplateItem(
                "baby_wraps",
                "लपेटने के साफ़ कपड़े या कंबल",
                "Clean cloth wraps or blankets",
            ),
            ListTemplateItem(
                "baby_cap_socks",
                "टोपी और मोज़े",
                "Cap and socks",
            ),
            ListTemplateItem(
                "baby_nappies",
                "सूती लंगोट या डायपर",
                "Cotton nappies or diapers",
            ),
            ListTemplateItem(
                "baby_mild_soap",
                "हल्का शिशु साबुन",
                "Mild baby soap",
            ),
            ListTemplateItem(
                "baby_soft_towel",
                "नरम तौलिया",
                "Soft towel",
            ),
            ListTemplateItem(
                "baby_cotton_wool",
                "रुई",
                "Cotton wool",
            ),
            ListTemplateItem(
                "baby_wiping_cloth",
                "पोंछने के लिए साफ़ नरम कपड़ा",
                "Clean soft cloth for wiping",
            ),
            ListTemplateItem(
                "baby_mosquito_net",
                "मच्छरदानी",
                "Mosquito net",
            ),
            ListTemplateItem(
                "baby_small_bag",
                "शिशु का सामान रखने के लिए छोटा बैग",
                "Small bag to carry baby things",
            ),
        ),
    ),
    ListTemplate(
        key = "tests_visits",
        titleHi = "जाँच और मुलाक़ातें",
        titleEn = "Tests and visits",
        kind = LIST_KIND_TODO,
        items = listOf(
            ListTemplateItem(
                "visits_next_date",
                "अगली जाँच की तारीख़ लिखें",
                "Note the date of your next check-up",
            ),
            ListTemplateItem(
                "visits_ask_blood_tests",
                "पूछें कि कौन सी ख़ून जाँच बाकी है",
                "Ask which blood tests are still due",
            ),
            ListTemplateItem(
                "visits_ask_ultrasound",
                "अल्ट्रासाउंड के समय के बारे में पूछें",
                "Ask about the timing of your ultrasound",
            ),
            ListTemplateItem(
                "visits_carry_reports",
                "हर मुलाक़ात में पिछली रिपोर्टें साथ ले जाएँ",
                "Take your previous reports to every visit",
            ),
            ListTemplateItem(
                "visits_write_questions",
                "मुलाक़ात से पहले अपने सवाल लिखें",
                "Write your questions before the visit",
            ),
            ListTemplateItem(
                "visits_note_weight_bp",
                "मुलाक़ात के बाद वज़न और रक्तचाप लिखें",
                "Note your weight and blood pressure after the visit",
            ),
            ListTemplateItem(
                "visits_ask_tablets",
                "आयरन और कैल्शियम की गोलियों के बारे में पूछें",
                "Ask about iron and calcium tablets",
            ),
            ListTemplateItem(
                "visits_vaccination_record",
                "टीकाकरण का रिकॉर्ड सुरक्षित रखें",
                "Keep your vaccination record safe",
            ),
            ListTemplateItem(
                "visits_night_plan",
                "पक्का करें कि रात में तबीयत ख़राब हो तो कहाँ जाना है",
                "Confirm where to go if you feel unwell at night",
            ),
            ListTemplateItem(
                "visits_travel_plan",
                "अगली मुलाक़ात के लिए यात्रा की योजना बनाएँ",
                "Plan your travel for the next visit",
            ),
        ),
    ),
    ListTemplate(
        key = "personal",
        titleHi = "अपने लिए",
        titleEn = "For yourself",
        kind = LIST_KIND_TODO,
        items = listOf(
            ListTemplateItem(
                "personal_rest",
                "जब हो सके आराम करें, छोटी झपकी भी",
                "Rest when you can, even a short nap",
            ),
            ListTemplateItem(
                "personal_water",
                "पानी की बोतल अपने पास रखें",
                "Keep a water bottle near you",
            ),
            ListTemplateItem(
                "personal_small_meals",
                "थोड़ा-थोड़ा करके नियमित खाना खाएँ",
                "Eat small, regular meals",
            ),
            ListTemplateItem(
                "personal_gentle_walk",
                "डॉक्टर की सलाह हो तो हल्की सैर करें",
                "Take a gentle walk if your doctor advises it",
            ),
            ListTemplateItem(
                "personal_tablets",
                "सलाह के अनुसार अपनी गोलियाँ लें",
                "Take your tablets as advised",
            ),
            ListTemplateItem(
                "personal_talk",
                "किसी भरोसेमंद व्यक्ति से मन की बात करें",
                "Talk to someone you trust",
            ),
            ListTemplateItem(
                "personal_numbers_on_paper",
                "ज़रूरी फ़ोन नंबर काग़ज़ पर भी लिखें",
                "Write important phone numbers on paper too",
            ),
            ListTemplateItem(
                "personal_home_help",
                "घर के काम के लिए मदद की व्यवस्था करें",
                "Arrange help with work at home",
            ),
            ListTemplateItem(
                "personal_children_care",
                "दूसरे बच्चों की देखभाल कौन करेगा, योजना बनाएँ (यदि हों तो)",
                "Plan who will care for your other children, if any",
            ),
            ListTemplateItem(
                "personal_comfortable_clothes",
                "आरामदायक कपड़े तैयार रखें",
                "Keep comfortable clothes ready",
            ),
        ),
    ),
)

/** Templates that add to the given list kind, in display order. */
fun templatesForKind(kind: String): List<ListTemplate> =
    listTemplates.filter { it.kind == kind }

fun templateFor(key: String?): ListTemplate? =
    listTemplates.firstOrNull { it.key == key }

/** Display lookup for a stored template item key; null for custom items
 *  and for keys from a template this version no longer ships. */
fun templateItemFor(key: String?): ListTemplateItem? {
    if (key == null) return null
    for (template in listTemplates) {
        for (item in template.items) {
            if (item.key == key) return item
        }
    }
    return null
}

/** Template items not already on the list, so adding a template twice
 *  (or after deleting some items) never creates duplicates. */
fun missingTemplateItems(
    existingKeys: Collection<String>,
    template: ListTemplate,
): List<ListTemplateItem> {
    val existing = existingKeys.toSet()
    return template.items.filter { it.key !in existing }
}

/** Fraction done in 0f..1f; 0f when there is nothing to do yet. */
fun listProgress(done: Int, total: Int): Float {
    if (total <= 0) return 0f
    return (done.coerceIn(0, total).toFloat() / total.toFloat()).coerceIn(0f, 1f)
}

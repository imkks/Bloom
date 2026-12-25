package com.maasaathi.app

import com.maasaathi.app.content.LIST_KIND_SHOP
import com.maasaathi.app.content.LIST_KIND_TODO
import com.maasaathi.app.content.listProgress
import com.maasaathi.app.content.listTemplates
import com.maasaathi.app.content.missingTemplateItems
import com.maasaathi.app.content.templateFor
import com.maasaathi.app.content.templateItemFor
import com.maasaathi.app.content.templatesForKind
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** To-do / shopping list templates: stable unique keys, bilingual
 *  labels, dedupe-on-add and progress maths. Pure logic only — the Room
 *  entity/DAO are exercised on device, not here. */
class ListsTest {

    @Test fun templates_expectedSetAndKinds() {
        assertEquals(
            listOf("hospital", "baby_essentials", "tests_visits", "personal"),
            listTemplates.map { it.key },
        )
        assertEquals(
            listOf("hospital", "tests_visits", "personal"),
            templatesForKind(LIST_KIND_TODO).map { it.key },
        )
        assertEquals(
            listOf("baby_essentials"),
            templatesForKind(LIST_KIND_SHOP).map { it.key },
        )
        listTemplates.forEach { t ->
            assertTrue(t.kind == LIST_KIND_TODO || t.kind == LIST_KIND_SHOP)
        }
    }

    @Test fun templateKeysAndItemKeys_unique() {
        assertEquals(listTemplates.size, listTemplates.map { it.key }.toSet().size)
        val itemKeys = listTemplates.flatMap { t -> t.items.map { it.key } }
        assertEquals(itemKeys.size, itemKeys.toSet().size)
        itemKeys.forEach { assertTrue(it.isNotBlank()) }
    }

    @Test fun templates_bilingualAndSized() {
        listTemplates.forEach { t ->
            assertTrue("${t.key} title blank", t.titleHi.isNotBlank() && t.titleEn.isNotBlank())
            assertTrue("${t.key} item count", t.items.size in 8..12)
            t.items.forEach { item ->
                assertTrue("${item.key} Hindi blank", item.labelHi.isNotBlank())
                assertTrue("${item.key} English blank", item.labelEn.isNotBlank())
            }
        }
    }

    @Test fun templateItemFor_lookup() {
        val first = listTemplates.first().items.first()
        assertEquals(first, templateItemFor(first.key))
        assertNull(templateItemFor(null))
        assertNull(templateItemFor("no_such_item"))
        assertEquals("hospital", templateFor("hospital")?.key)
        assertNull(templateFor(null))
    }

    @Test fun missingTemplateItems_dedupes() {
        val template = listTemplates.first()
        // Nothing on the list yet: everything is missing.
        assertEquals(template.items, missingTemplateItems(emptyList(), template))
        // Everything already there: nothing to add.
        assertTrue(
            missingTemplateItems(template.items.map { it.key }, template).isEmpty()
        )
        // Some present (plus unrelated custom/template keys): only the
        // rest come back, in template order.
        val present = listOf(template.items[0].key, template.items[2].key, "custom")
        assertEquals(
            template.items.drop(1).filterIndexed { i, _ -> i != 1 },
            missingTemplateItems(present, template),
        )
    }

    @Test fun listProgress_fraction() {
        assertEquals(0f, listProgress(0, 0), 0.0001f)
        assertEquals(0f, listProgress(0, 8), 0.0001f)
        assertEquals(0.375f, listProgress(3, 8), 0.0001f)
        assertEquals(1f, listProgress(8, 8), 0.0001f)
        // Out-of-range counts are clamped, never above 1 or below 0.
        assertEquals(1f, listProgress(9, 8), 0.0001f)
        assertEquals(0f, listProgress(-1, 8), 0.0001f)
    }
}

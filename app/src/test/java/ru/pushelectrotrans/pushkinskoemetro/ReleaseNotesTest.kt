package ru.pushelectrotrans.pushkinskoemetro

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test
import ru.pushelectrotrans.pushkinskoemetro.update.ReleaseNotes

class ReleaseNotesTest {

    @Test
    fun removesGithubCompareLink() {
        val raw = """
            ## What's Changed
            * Real route times by @nikita-putilov in [7fad7f1](https://github.com/nikita-putilov/PushkinskoeMetro2/commit/7fad7f1)
            **Full Changelog**: https://github.com/nikita-putilov/PushkinskoeMetro2/compare/v1.3...v1.4
        """.trimIndent()

        val result = ReleaseNotes.format(raw)

        assertEquals(
            "• Real route times by @nikita-putilov in 7fad7f1",
            result
        )
        assertFalse(result.contains("github.com"))
        assertFalse(result.contains("Full Changelog"))
    }

    @Test
    fun keepsPlainChangelogText() {
        val raw = "• Время в пути: ≈ 5 мин.\n\n• Кнопка ↔ между станциями."

        assertEquals(
            "• Время в пути: ≈ 5 мин.\n• Кнопка ↔ между станциями.",
            ReleaseNotes.format(raw)
        )
    }
}

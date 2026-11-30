package ru.pushelectrotrans.pushkinskoemetro.update

/**
 * Converts GitHub's auto-generated release body into a short readable changelog.
 *
 * Auto-generated notes contain a "Full Changelog" line with a compare URL and
 * markdown formatting. Neither belongs in the in-app update dialog.
 */
object ReleaseNotes {

    fun format(raw: String): String {
        val withoutCompareLines = raw.lines()
            .filterNot { line ->
                line.contains("Full Changelog", ignoreCase = true) ||
                    line.contains("What's Changed", ignoreCase = true) ||
                    (line.contains("github.com/", ignoreCase = true) && line.contains("/compare/"))
            }
            .joinToString("\n")

        val withoutLinks = withoutCompareLines.replace(
            Regex("\\[([^]]+)]\\([^)]+\\)"),
            "$1"
        )
        val withoutUrls = withoutLinks.replace(Regex("https?://\\S+"), "")
        val withoutMarkdown = withoutUrls
            .replace(Regex("(?m)^\\s{0,3}#{1,6}\\s*"), "")
            .replace(Regex("\\*\\*|__|`"), "")

        val formatted = withoutMarkdown.replace(Regex("(?m)^\\s*[-*]\\s+"), "• ")

        return formatted.lines()
            .map { it.trim() }
            .filter { it.isNotBlank() }
            .joinToString("\n")
            .ifBlank { "-" }
    }
}

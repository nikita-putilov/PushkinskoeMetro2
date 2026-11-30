package ru.pushelectrotrans.pushkinskoemetro.data

object Version {

    /**
     * Compares dotted versions such as 1.0, v1.1 or 1.2-beta.
     * Missing parts are treated as zeroes: 1.1 == 1.1.0.
     */
    fun isNewer(latest: String, current: String): Boolean {
        val a = parse(latest)
        val b = parse(current)
        val size = maxOf(a.size, b.size)

        for (index in 0 until size) {
            val left = a.getOrElse(index) { 0 }
            val right = b.getOrElse(index) { 0 }
            when {
                left > right -> return true
                left < right -> return false
            }
        }
        return false
    }

    private fun parse(value: String): List<Int> =
        value.trim()
            .removePrefix("v")
            .removePrefix("V")
            .split('.')
            .map { part ->
                part.takeWhile { it.isDigit() }
                    .toIntOrNull()
                    ?: 0
            }
}

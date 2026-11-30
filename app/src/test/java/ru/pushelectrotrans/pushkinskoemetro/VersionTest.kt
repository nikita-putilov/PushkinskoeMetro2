package ru.pushelectrotrans.pushkinskoemetro

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import ru.pushelectrotrans.pushkinskoemetro.data.Version

class VersionTest {

    @Test
    fun patchVersionIsNewer() {
        assertTrue(Version.isNewer("1.1", "1.0"))
        assertTrue(Version.isNewer("1.10", "1.9"))
    }

    @Test
    fun equalVersionsAreNotNewer() {
        assertFalse(Version.isNewer("1.0", "1.0"))
        assertFalse(Version.isNewer("v1.1", "1.1.0"))
    }

    @Test
    fun olderVersionIsNotNewer() {
        assertFalse(Version.isNewer("0.9", "1.0"))
        assertFalse(Version.isNewer("1.0", "1.1"))
    }

    @Test
    fun tagPrefixAndSuffixAreIgnored() {
        assertTrue(Version.isNewer("v1.2-beta", "1.1"))
        assertFalse(Version.isNewer("v1.0-release", "1.0"))
    }
}

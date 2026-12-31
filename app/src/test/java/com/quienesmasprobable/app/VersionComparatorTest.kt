package com.quienesmasprobable.app

import com.quienesmasprobable.app.update.VersionComparator
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class VersionComparatorTest {

    @Test
    fun detectsNewerMajorMinorAndPatchVersions() {
        assertTrue(VersionComparator.isNewer("1.0.0", "1.0.1"))
        assertTrue(VersionComparator.isNewer("1.0.0", "v1.1.0"))
        assertTrue(VersionComparator.isNewer("v1.2.9", "v2.0.0"))
        assertTrue(VersionComparator.isNewer("1.0", "1.0.1"))
    }

    @Test
    fun ignoresSameOrOlderVersions() {
        assertFalse(VersionComparator.isNewer("1.0.0", "1.0.0"))
        assertFalse(VersionComparator.isNewer("v1.2.0", "1.2.0"))
        assertFalse(VersionComparator.isNewer("1.2.0", "1.1.9"))
        assertFalse(VersionComparator.isNewer("2.0.0", "v1.9.9"))
    }
}

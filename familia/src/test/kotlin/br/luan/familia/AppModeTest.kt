package br.luan.familia

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class AppModeTest {
    @Test fun installsStartMinimalAndUpdatesKeepEverything() {
        assertEquals(AppMode.MINIMAL, AppMode.initial(installed = 10, updated = 10))
        assertEquals(AppMode.FULL, AppMode.initial(installed = 10, updated = 20))
    }

    @Test fun readsWhatOlderVersionsStored() {
        assertEquals(AppMode.MINIMAL, AppMode.parse("MINIMAL"))
        assertEquals(AppMode.FULL, AppMode.parse("FULL"))
        assertNull(AppMode.parse(null))
        assertNull(AppMode.parse("OUTRO"))
    }

    @Test fun goesFromTheEssentialToEverything() {
        assertEquals(listOf("Ultra minimalista", "Minimalista", "Avançado"), AppMode.entries.map { it.label })
    }
}

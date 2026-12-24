package br.luan.familia

import org.junit.Assert.assertEquals
import org.junit.Test

class SendToTest {
    private fun targets(own: String, type: String, vararg installed: String) =
        familyTargets(own, type.takeIf { it != "text/plain" }, type == "text/plain") { id, _ -> id in installed }.map { it.app to it.id }

    @Test fun offersOnlyInstalledAppsThatAcceptTheContent() {
        val all = arrayOf("br.luan.coletas", "com.applistas", "com.snowflakes.notes", "br.luan.scancam")
        assertEquals(listOf(FamilyApp.LYST, FamilyApp.TAWK), targets("br.luan.coletas", "text/plain", *all).map { it.first })
        assertEquals(listOf(FamilyApp.KLIP), targets("br.luan.scancam", "image/jpeg", *all).map { it.first })
        assertEquals(emptyList<FamilyApp>(), targets("br.luan.scancam", "application/pdf", *all).map { it.first })
        assertEquals(emptyList<FamilyApp>(), targets("br.luan.coletas", "text/plain").map { it.first })
    }

    /** Um PDF com texto reconhecido: ninguém da família abre PDF, mas o texto serve a três. */
    @Test fun appsThatOnlyTakeTextGetTheText() {
        val found = familyTargets("br.luan.scancam", "application/pdf", hasText = true) { _, _ -> true }
        assertEquals(listOf(FamilyApp.KLIP, FamilyApp.LYST, FamilyApp.TAWK), found.map { it.app })
        assertEquals(listOf(true, true, true), found.map { it.onlyText })
        val image = familyTargets("br.luan.scancam", "image/jpeg", hasText = true) { _, _ -> true }
        assertEquals(listOf(false, true, true), image.map { it.onlyText })
    }

    @Test fun testVersionsTalkToEachOtherFirst() {
        val both = arrayOf("com.applistas", "com.applistas.teste")
        assertEquals(listOf(FamilyApp.LYST to "com.applistas.teste"), targets("br.luan.coletas.teste", "text/plain", *both))
        assertEquals(listOf(FamilyApp.LYST to "com.applistas"), targets("br.luan.coletas", "text/plain", *both))
        assertEquals("a própria versão normal não entra", emptyList<Any>(), targets("com.applistas.teste", "text/plain", *both))
    }
}

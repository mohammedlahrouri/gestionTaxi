package com.moham.taxi.data.service

import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.File
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

class BackupServiceSecurityTest {

    @get:Rule
    val tempFolder = TemporaryFolder()

    private fun buildZip(entries: List<Pair<String, ByteArray?>>): ByteArray {
        val baos = ByteArrayOutputStream()
        ZipOutputStream(baos).use { zos ->
            for ((name, content) in entries) {
                zos.putNextEntry(ZipEntry(name))
                if (content != null) {
                    zos.write(content)
                }
                zos.closeEntry()
            }
        }
        return baos.toByteArray()
    }

    @Test
    fun extractBackupZip_validBlOrBlocalBackup_extractsDataSettingsAndTickets() {
        val filesDir = tempFolder.newFolder("app_files")
        val ticketBytes = byteArrayOf(0xFF.toByte(), 0xD8.toByte(), 0x01, 0x02)
        val zipBytes = buildZip(
            listOf(
                "data.json" to """{"backup_type":"full","rides":[]}""".toByteArray(Charsets.UTF_8),
                "settings.json" to """{"backup_version":2}""".toByteArray(Charsets.UTF_8),
                "tickets/" to null,
                "tickets/ticket_001.jpg" to ticketBytes
            )
        )

        val result = BackupService.extractBackupZip(ByteArrayInputStream(zipBytes), filesDir)

        assertTrue(result.isZip)
        assertEquals("""{"backup_type":"full","rides":[]}""", result.dataContent)
        assertEquals("""{"backup_version":2}""", result.settingsContent)

        val extractedTicket = File(filesDir, "tickets/ticket_001.jpg")
        assertTrue(extractedTicket.exists())
        assertArrayEquals(ticketBytes, extractedTicket.readBytes())
    }

    @Test
    fun extractBackupZip_legacyPlainJsonFile_returnsNotZipForJsonFallback() {
        val filesDir = tempFolder.newFolder("app_files_json")
        val legacyJson = """{"backup_version":1,"backup_type":"full","rides":[]}"""
            .toByteArray(Charsets.UTF_8)

        val result = BackupService.extractBackupZip(ByteArrayInputStream(legacyJson), filesDir)

        assertFalse(result.isZip)
        assertNull(result.dataContent)
        assertNull(result.settingsContent)
    }

    @Test
    fun extractBackupZip_zipSlipTraversal_throwsSecurityExceptionAndDoesNotWriteOutside() {
        val rootDir = tempFolder.newFolder("sandbox_root")
        val filesDir = File(rootDir, "files").apply { mkdirs() }
        val escapedTarget = File(rootDir, "shared_prefs/pwn.xml")

        val maliciousZip = buildZip(
            listOf(
                "data.json" to """{"backup_type":"full"}""".toByteArray(Charsets.UTF_8),
                "tickets/../../shared_prefs/pwn.xml" to "evil".toByteArray(Charsets.UTF_8)
            )
        )

        try {
            BackupService.extractBackupZip(ByteArrayInputStream(maliciousZip), filesDir)
            fail("Debería lanzar SecurityException ante un intento de Zip Slip")
        } catch (_: SecurityException) {
            // Esperado
        }

        assertFalse("No debe escribirse ningún archivo fuera de files/tickets", escapedTarget.exists())
    }

    @Test
    fun resolveSafeTicketFile_siblingPrefixTraversal_throwsSecurityException() {
        val filesDir = tempFolder.newFolder("app_files_sibling")

        try {
            BackupService.resolveSafeTicketFile(filesDir, "tickets/../tickets_evil/pwn.jpg")
            fail("Debería rechazar rutas que escapan a un directorio hermano con prefijo similar")
        } catch (_: SecurityException) {
            // Esperado
        }
    }
}

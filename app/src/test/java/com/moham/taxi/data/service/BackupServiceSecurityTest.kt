package com.moham.taxi.data.service

import org.json.JSONException
import org.json.JSONObject
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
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
    fun extractBackupZip_validBlOrBlocalBackup_stagesTicketsUntilCommitted() {
        val filesDir = tempFolder.newFolder("app_files")
        val ticketBytes = byteArrayOf(0xFF.toByte(), 0xD8.toByte(), 0x01, 0x02)
        val zipBytes = buildZip(
            listOf(
                "data.json" to """{"backup_type":"full","rides":[],"expenses":[]}""".toByteArray(Charsets.UTF_8),
                "settings.json" to """{"backup_version":2}""".toByteArray(Charsets.UTF_8),
                "tickets/" to null,
                "tickets/ticket_001.jpg" to ticketBytes
            )
        )

        val result = BackupService.extractBackupZip(ByteArrayInputStream(zipBytes), filesDir)

        assertTrue(result.isZip)
        assertEquals("""{"backup_type":"full","rides":[],"expenses":[]}""", result.dataContent)
        assertEquals("""{"backup_version":2}""", result.settingsContent)
        assertNotNull(result.stagedTicketsDir)

        // Antes de confirmar la restauración, files/tickets NO se ha tocado
        val finalTicket = File(filesDir, "tickets/ticket_001.jpg")
        assertFalse(finalTicket.exists())

        // Tras confirmar, el ticket pasa a files/tickets y el staging se limpia
        BackupService.commitStagedTickets(result.stagedTicketsDir, filesDir)
        BackupService.cleanupStagingDir(result.stagedTicketsDir)

        assertTrue(finalTicket.exists())
        assertArrayEquals(ticketBytes, finalTicket.readBytes())
        assertFalse(result.stagedTicketsDir!!.exists())
    }

    @Test
    fun extractBackupZip_legacyPlainJsonFile_returnsNotZipForJsonFallback() {
        val filesDir = tempFolder.newFolder("app_files_json")
        val legacyJson = """{"backup_version":1,"backup_type":"full","rides":[],"expenses":[]}"""
            .toByteArray(Charsets.UTF_8)

        val result = BackupService.extractBackupZip(ByteArrayInputStream(legacyJson), filesDir)

        assertFalse(result.isZip)
        assertNull(result.dataContent)
        assertNull(result.settingsContent)
        assertNull(result.stagedTicketsDir)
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
        val leftoverStaging = filesDir.listFiles()?.filter { it.name.startsWith(".tickets_staging_") }.orEmpty()
        assertTrue("El directorio staging debe limpiarse tras un fallo", leftoverStaging.isEmpty())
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

    @Test
    fun parseBackupData_corruptedPayload_throwsBeforeTouchingDatabase() {
        val corruptedJson = JSONObject(
            """{"rides":[{"price":15.0,"date":1700000000000}],"expenses":[]}"""
        )

        try {
            BackupService.parseBackupData(corruptedJson)
            fail("Debería fallar al parsear una carrera sin payment_method")
        } catch (_: JSONException) {
            // Esperado: falla en memoria antes de borrar nada en Room
        }
    }

    @Test
    fun parseBackupData_validPayload_parsesRidesExpensesAndPaymentMethods() {
        val validJson = JSONObject(
            """
            {
              "rides": [
                {
                  "price": 22.5,
                  "date": 1700000000000,
                  "payment_method": "Efectivo",
                  "origin": "Atocha",
                  "destination": "Barajas",
                  "is_synced": true,
                  "firestore_id": "ride-123"
                }
              ],
              "expenses": [
                {
                  "amount": 40.0,
                  "date": 1700000000000,
                  "type": "FUEL",
                  "description": "Gasolina"
                }
              ],
              "payment_methods": [
                { "name": "Efectivo" }
              ]
            }
            """.trimIndent()
        )

        val parsed = BackupService.parseBackupData(validJson)

        assertEquals(1, parsed.rides.size)
        assertEquals(22.5, parsed.rides[0].price, 0.001)
        assertEquals("ride-123", parsed.rides[0].firestoreId)
        assertEquals(1, parsed.expenses.size)
        assertEquals(40.0, parsed.expenses[0].amount, 0.001)
        assertEquals(1, parsed.paymentMethods.size)
        assertEquals("Efectivo", parsed.paymentMethods[0].name)
    }
}

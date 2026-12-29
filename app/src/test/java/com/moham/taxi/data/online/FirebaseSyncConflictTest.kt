package com.moham.taxi.data.online

import com.moham.taxi.data.model.Expense
import com.moham.taxi.data.model.ExpenseType
import com.moham.taxi.data.model.TaxiRide
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Date

class FirebaseSyncConflictTest {

    @Test
    fun isRideUnchangedSinceUpload_identicalContent_returnsTrue() {
        val now = Date(1700000000000L)
        val uploaded = TaxiRide(
            id = 10L,
            origin = "Atocha",
            destination = "Barajas",
            price = 33.0,
            paymentMethod = "Tarjeta",
            date = now,
            realDate = now,
            isSynced = false,
            firestoreId = null
        )
        val current = uploaded.copy(firestoreId = "doc-123")

        assertTrue(FirebaseSyncRepository.isRideUnchangedSinceUpload(uploaded, current))
    }

    @Test
    fun isRideUnchangedSinceUpload_editedPriceOrNotesInFlight_returnsFalse() {
        val now = Date(1700000000000L)
        val uploaded = TaxiRide(
            id = 10L,
            origin = "Atocha",
            destination = "Barajas",
            price = 33.0,
            paymentMethod = "Tarjeta",
            date = now,
            realDate = now,
            isSynced = false
        )
        val editedPrice = uploaded.copy(price = 35.5)
        val editedNotes = uploaded.copy(notes = "Equipaje extra")

        assertFalse(FirebaseSyncRepository.isRideUnchangedSinceUpload(uploaded, editedPrice))
        assertFalse(FirebaseSyncRepository.isRideUnchangedSinceUpload(uploaded, editedNotes))
        assertFalse(FirebaseSyncRepository.isRideUnchangedSinceUpload(uploaded, null))
    }

    @Test
    fun isExpenseUnchangedSinceUpload_identicalContent_returnsTrue() {
        val now = Date(1700000000000L)
        val uploaded = Expense(
            id = 5L,
            type = ExpenseType.FUEL,
            description = "Gasolina",
            amount = 50.0,
            date = now,
            realDate = now,
            isSynced = false,
            firestoreId = null
        )
        val current = uploaded.copy(firestoreId = "exp-999")

        assertTrue(FirebaseSyncRepository.isExpenseUnchangedSinceUpload(uploaded, current))
    }

    @Test
    fun isExpenseUnchangedSinceUpload_editedAmountOrDescriptionInFlight_returnsFalse() {
        val now = Date(1700000000000L)
        val uploaded = Expense(
            id = 5L,
            type = ExpenseType.FUEL,
            description = "Gasolina",
            amount = 50.0,
            date = now,
            realDate = now,
            isSynced = false
        )
        val editedAmount = uploaded.copy(amount = 62.0)
        val editedDescription = uploaded.copy(description = "Diésel")

        assertFalse(FirebaseSyncRepository.isExpenseUnchangedSinceUpload(uploaded, editedAmount))
        assertFalse(FirebaseSyncRepository.isExpenseUnchangedSinceUpload(uploaded, editedDescription))
        assertFalse(FirebaseSyncRepository.isExpenseUnchangedSinceUpload(uploaded, null))
    }

    @Test
    fun shouldRetryTicketUpload_retriesOnlyWhenLocalFileExistsAndUploadFailed() {
        assertTrue(FirebaseSyncRepository.shouldRetryTicketUpload(localFileExists = true, uploadedUrl = null))
        assertTrue(FirebaseSyncRepository.shouldRetryTicketUpload(localFileExists = true, uploadedUrl = ""))
        assertFalse(FirebaseSyncRepository.shouldRetryTicketUpload(localFileExists = true, uploadedUrl = "https://storage.googleapis.com/ticket.webp"))
        assertFalse(FirebaseSyncRepository.shouldRetryTicketUpload(localFileExists = false, uploadedUrl = null))
    }

    @Test
    fun shouldUploadTicketPhoto_onlyUploadsOnAndAfterJan1_2027ForRecordsFromJan1_2027() {
        val tz = java.util.TimeZone.getTimeZone("Europe/Madrid")
        fun dateOf(year: Int, month: Int, day: Int, hour: Int = 0, minute: Int = 0, second: Int = 0): Date {
            return java.util.Calendar.getInstance(tz).apply {
                set(year, month, day, hour, minute, second)
                set(java.util.Calendar.MILLISECOND, 0)
            }.time
        }

        val dec27_2026 = dateOf(2026, java.util.Calendar.DECEMBER, 27, 10, 0, 0)
        val dec31_2026 = dateOf(2026, java.util.Calendar.DECEMBER, 31, 23, 59, 59)
        val jan1_2027 = dateOf(2027, java.util.Calendar.JANUARY, 1, 0, 0, 0)
        val jan5_2027 = dateOf(2027, java.util.Calendar.JANUARY, 5, 14, 30, 0)

        // Antes del 1 de enero de 2027: nunca subir (ni registros de 2026 ni futuros)
        assertFalse(FirebaseSyncRepository.shouldUploadTicketPhoto(dec27_2026, dec27_2026.time, tz))
        assertFalse(FirebaseSyncRepository.shouldUploadTicketPhoto(dec31_2026, dec31_2026.time, tz))
        assertFalse(FirebaseSyncRepository.shouldUploadTicketPhoto(jan1_2027, dec31_2026.time, tz))

        // A partir del 1 de enero de 2027: solo registros del 1 de enero en adelante
        assertFalse(FirebaseSyncRepository.shouldUploadTicketPhoto(dec31_2026, jan1_2027.time, tz))
        assertFalse(FirebaseSyncRepository.shouldUploadTicketPhoto(dec27_2026, jan5_2027.time, tz))
        assertTrue(FirebaseSyncRepository.shouldUploadTicketPhoto(jan1_2027, jan1_2027.time, tz))
        assertTrue(FirebaseSyncRepository.shouldUploadTicketPhoto(jan1_2027, jan5_2027.time, tz))
        assertTrue(FirebaseSyncRepository.shouldUploadTicketPhoto(jan5_2027, jan5_2027.time, tz))
    }
}

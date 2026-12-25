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
}

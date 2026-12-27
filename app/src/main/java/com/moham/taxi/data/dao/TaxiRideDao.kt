package com.moham.taxi.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.moham.taxi.data.model.PaymentSummary
import com.moham.taxi.data.model.ServicePlatformSummary
import com.moham.taxi.data.model.ServicePlatformCountSummary
import com.moham.taxi.data.model.IncomeCountSummary
import com.moham.taxi.data.model.TaxiRide
import com.moham.taxi.data.model.MonthlySummary
import com.moham.taxi.data.model.YearlySummary
import kotlinx.coroutines.flow.Flow
import java.util.Date

data class ServiceTypeTotalsRow(
    val meterTotal: Double,
    val fixedTotal: Double,
    val meterCancelledTotal: Double
)

@Dao
interface TaxiRideDao {
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(taxiRide: TaxiRide): Long

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertAll(taxiRides: List<TaxiRide>): List<Long>

    @Update(onConflict = OnConflictStrategy.ABORT)
    suspend fun update(taxiRide: TaxiRide)

    @Delete
    suspend fun delete(taxiRide: TaxiRide)

    @Query("SELECT * FROM taxi_rides ORDER BY date DESC")
    fun getAllTaxiRides(): Flow<List<TaxiRide>>

    @Query("SELECT * FROM taxi_rides WHERE id = :id")
    suspend fun getTaxiRideById(id: Long): TaxiRide?

    @Query("""
        SELECT EXISTS(
            SELECT 1 FROM taxi_rides
            WHERE date = :date
            AND price = :price
            AND IFNULL(tip, 0) = IFNULL(:tip, 0)
            AND paymentMethod = :paymentMethod
            AND origin = :origin
            AND destination = :destination
            AND IFNULL(serviceType, '') = IFNULL(:serviceType, '')
            AND IFNULL(servicePlatform, '') = IFNULL(:servicePlatform, '')
            AND rideTime = :rideTime
            LIMIT 1
        )
    """)
    suspend fun taxiRideExists(
        date: Date,
        price: Double,
        tip: Double?,
        paymentMethod: String,
        origin: String,
        destination: String,
        serviceType: String?,
        servicePlatform: String?,
        rideTime: String
    ): Boolean

    @Query("SELECT * FROM taxi_rides WHERE date BETWEEN :startDate AND :endDate ORDER BY date DESC")
    fun getTaxiRidesByDateRange(startDate: Date, endDate: Date): Flow<List<TaxiRide>>

    @Query("SELECT * FROM taxi_rides WHERE date BETWEEN :startDate AND :endDate ORDER BY date DESC")
    suspend fun getTaxiRidesByDateRangeSuspend(startDate: Date, endDate: Date): List<TaxiRide>

    @Query("SELECT SUM(COALESCE(netPrice, price)) FROM taxi_rides WHERE date BETWEEN :startDate AND :endDate AND LOWER(paymentMethod) NOT IN ('cancelado', 'rechazado', 'cancelada')")
    suspend fun getTotalIncomeByDateRange(startDate: Date, endDate: Date): Double?

    @Query("SELECT SUM(COALESCE(netPrice, price)) FROM taxi_rides WHERE date BETWEEN :startDate AND :endDate AND LOWER(paymentMethod) NOT IN ('cancelado', 'rechazado', 'cancelada')")
    fun getTotalIncomeByDateRangeFlow(startDate: Date, endDate: Date): Flow<Double?>

    @Query("SELECT paymentMethod, SUM(price) as total FROM taxi_rides WHERE date BETWEEN :startDate AND :endDate AND LOWER(paymentMethod) NOT IN ('cancelado', 'rechazado', 'cancelada') GROUP BY paymentMethod")
    suspend fun getTotalByPaymentMethod(startDate: Date, endDate: Date): List<PaymentSummary>

    @Query("""
        SELECT method AS paymentMethod, SUM(amount) AS total
        FROM (
            SELECT
                TRIM(paymentMethod) AS method,
                CASE
                    WHEN isSplitPayment = 1 AND splitSecondaryMethod IS NOT NULL AND TRIM(splitSecondaryMethod) != '' AND COALESCE(splitSecondaryPrice, 0.0) > 0.0
                    THEN MAX(price - MIN(splitSecondaryPrice, price), 0.0)
                    ELSE price
                END AS amount
            FROM taxi_rides
            WHERE date BETWEEN :startDate AND :endDate
              AND LOWER(TRIM(paymentMethod)) NOT IN ('cancelado', 'rechazado', 'cancelada')
            UNION ALL
            SELECT
                TRIM(splitSecondaryMethod) AS method,
                MIN(splitSecondaryPrice, price) AS amount
            FROM taxi_rides
            WHERE date BETWEEN :startDate AND :endDate
              AND LOWER(TRIM(paymentMethod)) NOT IN ('cancelado', 'rechazado', 'cancelada')
              AND isSplitPayment = 1
              AND splitSecondaryMethod IS NOT NULL
              AND TRIM(splitSecondaryMethod) != ''
              AND COALESCE(splitSecondaryPrice, 0.0) > 0.0
        )
        GROUP BY method
    """)
    suspend fun getIncomeByPaymentMethodSplitAware(startDate: Date, endDate: Date): List<PaymentSummary>

    @Query("""
        SELECT servicePlatform, SUM(amount) AS total, COUNT(*) AS count
        FROM (
            SELECT
                servicePlatform AS servicePlatform,
                CASE
                    WHEN isSplitPayment = 1 AND splitSecondaryMethod IS NOT NULL AND TRIM(splitSecondaryMethod) != '' AND COALESCE(splitSecondaryPrice, 0.0) > 0.0
                    THEN MAX(price - MIN(splitSecondaryPrice, price), 0.0)
                    ELSE price
                END AS amount
            FROM taxi_rides
            WHERE date BETWEEN :startDate AND :endDate
              AND servicePlatform IS NOT NULL AND TRIM(servicePlatform) != ''
              AND LOWER(TRIM(paymentMethod)) NOT IN ('cancelado', 'rechazado', 'cancelada')
              AND REPLACE(LOWER(TRIM(paymentMethod)), ' ', '') = 'viaapp'
              AND (
                  NOT (isSplitPayment = 1 AND splitSecondaryMethod IS NOT NULL AND TRIM(splitSecondaryMethod) != '' AND COALESCE(splitSecondaryPrice, 0.0) > 0.0)
                  OR (price - MIN(splitSecondaryPrice, price)) > 0.0
              )
            UNION ALL
            SELECT
                servicePlatform AS servicePlatform,
                MIN(splitSecondaryPrice, price) AS amount
            FROM taxi_rides
            WHERE date BETWEEN :startDate AND :endDate
              AND servicePlatform IS NOT NULL AND TRIM(servicePlatform) != ''
              AND LOWER(TRIM(paymentMethod)) NOT IN ('cancelado', 'rechazado', 'cancelada')
              AND isSplitPayment = 1
              AND splitSecondaryMethod IS NOT NULL AND TRIM(splitSecondaryMethod) != ''
              AND COALESCE(splitSecondaryPrice, 0.0) > 0.0
              AND REPLACE(LOWER(TRIM(splitSecondaryMethod)), ' ', '') = 'viaapp'
              AND MIN(splitSecondaryPrice, price) > 0.0
        )
        GROUP BY servicePlatform
    """)
    suspend fun getAppIncomeByPlatformSplitAware(startDate: Date, endDate: Date): List<ServicePlatformCountSummary>

    @Query("""
        SELECT
            COALESCE(SUM(CASE
                WHEN serviceType = 'METER' OR (serviceType IS NULL AND tariffId IS NOT NULL)
                THEN price ELSE 0.0 END), 0.0) AS meterTotal,
            COALESCE(SUM(CASE
                WHEN serviceType = 'FIXED'
                     AND LOWER(TRIM(paymentMethod)) NOT IN ('cancelado', 'rechazado', 'cancelada')
                THEN price ELSE 0.0 END), 0.0) AS fixedTotal,
            COALESCE(SUM(CASE
                WHEN (serviceType = 'METER' OR (serviceType IS NULL AND tariffId IS NOT NULL))
                     AND LOWER(TRIM(paymentMethod)) IN ('cancelado', 'rechazado', 'cancelada')
                THEN price ELSE 0.0 END), 0.0) AS meterCancelledTotal
        FROM taxi_rides
        WHERE date BETWEEN :startDate AND :endDate
    """)
    suspend fun getServiceTypeTotals(startDate: Date, endDate: Date): ServiceTypeTotalsRow

    @Query("""
        SELECT servicePlatform as servicePlatform, SUM(price) as total
        FROM taxi_rides
        WHERE date BETWEEN :startDate AND :endDate
        AND paymentMethod = 'Via App'
        AND servicePlatform IS NOT NULL
        GROUP BY servicePlatform
    """)
    suspend fun getAppIncomeByPlatform(startDate: Date, endDate: Date): List<ServicePlatformSummary>

    @Query("""
        SELECT servicePlatform as servicePlatform, SUM(COALESCE(netPrice, price)) as total
        FROM taxi_rides
        WHERE date BETWEEN :startDate AND :endDate
        AND paymentMethod = 'Via App'
        AND servicePlatform IS NOT NULL
        GROUP BY servicePlatform
    """)
    suspend fun getAppNetIncomeByPlatform(startDate: Date, endDate: Date): List<ServicePlatformSummary>

    @Query("""
        SELECT servicePlatform as servicePlatform, SUM(price) as total
        FROM taxi_rides
        WHERE date BETWEEN :startDate AND :endDate
        AND servicePlatform IS NOT NULL
        AND LOWER(paymentMethod) NOT IN ('cancelado', 'rechazado', 'cancelada')
        GROUP BY servicePlatform
    """)
    suspend fun getTotalIncomeByPlatform(startDate: Date, endDate: Date): List<ServicePlatformSummary>

    @Query("""
        SELECT servicePlatform as servicePlatform, SUM(COALESCE(netPrice, price)) as total
        FROM taxi_rides
        WHERE date BETWEEN :startDate AND :endDate
        AND servicePlatform IS NOT NULL
        AND LOWER(paymentMethod) NOT IN ('cancelado', 'rechazado', 'cancelada')
        GROUP BY servicePlatform
    """)
    suspend fun getNetIncomeByPlatform(startDate: Date, endDate: Date): List<ServicePlatformSummary>

    @Query("""
        SELECT servicePlatform as servicePlatform, SUM(price) as total, COUNT(*) as count
        FROM taxi_rides
        WHERE date BETWEEN :startDate AND :endDate
        AND paymentMethod = 'Via App'
        AND servicePlatform IS NOT NULL
        GROUP BY servicePlatform
    """)
    suspend fun getAppIncomeByPlatformWithCount(startDate: Date, endDate: Date): List<ServicePlatformCountSummary>

    @Query("""
        SELECT servicePlatform as servicePlatform, SUM(price) as total, COUNT(*) as count
        FROM taxi_rides
        WHERE date BETWEEN :startDate AND :endDate
        AND servicePlatform IS NOT NULL
        AND LOWER(paymentMethod) NOT IN ('cancelado', 'rechazado', 'cancelada')
        GROUP BY servicePlatform
    """)
    suspend fun getIncomeByPlatformWithCount(startDate: Date, endDate: Date): List<ServicePlatformCountSummary>

    @Query("""
        SELECT COALESCE(SUM(price), 0.0) as total, COUNT(*) as count
        FROM taxi_rides
        WHERE date BETWEEN :startDate AND :endDate
        AND servicePlatform IS NULL
        AND LOWER(paymentMethod) NOT IN ('cancelado', 'rechazado', 'cancelada')
    """)
    suspend fun getIncomeWithoutPlatform(startDate: Date, endDate: Date): IncomeCountSummary

    @Query("""
        SELECT COALESCE(SUM(price), 0.0)
        FROM taxi_rides
        WHERE date BETWEEN :startDate AND :endDate
        AND (serviceType = 'METER' OR tariffId IS NOT NULL)
        AND LOWER(paymentMethod) IN ('cancelado', 'rechazado', 'cancelada')
    """)
    suspend fun getCancelledMeterIncomeByDateRange(startDate: Date, endDate: Date): Double?

    @Query("SELECT COUNT(*) FROM taxi_rides WHERE date BETWEEN :startDate AND :endDate")
    suspend fun getRideCountByDateRange(startDate: Date, endDate: Date): Int?

    @Query("DELETE FROM taxi_rides WHERE date BETWEEN :startDate AND :endDate")
    suspend fun deleteByDateRange(startDate: Date, endDate: Date)
    
    // Pagination queries
    @Query("SELECT * FROM taxi_rides ORDER BY date DESC LIMIT :limit OFFSET :offset")
    suspend fun getTaxiRidesPaginated(limit: Int, offset: Int): List<TaxiRide>
    
    @Query("SELECT * FROM taxi_rides WHERE date BETWEEN :startDate AND :endDate ORDER BY date DESC LIMIT :limit OFFSET :offset")
    suspend fun getTaxiRidesByDateRangePaginated(startDate: Date, endDate: Date, limit: Int, offset: Int): List<TaxiRide>
    
    @Query("SELECT COUNT(*) FROM taxi_rides")
    suspend fun getTotalRideCount(): Int
    
    // Optimized queries for recent data
    @Query("SELECT * FROM taxi_rides WHERE date >= :recentDate ORDER BY date DESC LIMIT :limit")
    suspend fun getRecentTaxiRides(recentDate: Date, limit: Int): List<TaxiRide>
    
    @Query("SELECT * FROM taxi_rides WHERE date >= :recentDate ORDER BY date DESC")
    fun getRecentTaxiRidesFlow(recentDate: Date): Flow<List<TaxiRide>>
    
    // Summary queries for dashboard
    @Query("SELECT SUM(price) FROM taxi_rides WHERE date >= :recentDate AND LOWER(paymentMethod) NOT IN ('cancelado', 'rechazado', 'cancelada')")
    suspend fun getRecentTotalIncome(recentDate: Date): Double?
    
    @Query("SELECT COUNT(*) FROM taxi_rides WHERE date >= :recentDate")
    suspend fun getRecentRideCount(recentDate: Date): Int
    
    // Monthly/yearly aggregations
    @Query("SELECT strftime('%Y-%m', date/1000, 'unixepoch', 'localtime') as month, SUM(price) as total FROM taxi_rides WHERE LOWER(paymentMethod) NOT IN ('cancelado', 'rechazado', 'cancelada') GROUP BY month ORDER BY month DESC LIMIT :limit")
    suspend fun getMonthlyIncomeSummary(limit: Int): List<MonthlySummary>
    
    @Query("SELECT strftime('%Y', date/1000, 'unixepoch', 'localtime') as year, SUM(price) as total FROM taxi_rides WHERE LOWER(paymentMethod) NOT IN ('cancelado', 'rechazado', 'cancelada') GROUP BY year ORDER BY year DESC")
    suspend fun getYearlyIncomeSummary(): List<YearlySummary>

    @Query("SELECT COUNT(*) FROM taxi_rides WHERE ticketPhotoPath = :photoPath")
    suspend fun countByTicketPhotoPath(photoPath: String): Int

    @Query("SELECT SUM(COALESCE(tip, 0)) FROM taxi_rides WHERE date BETWEEN :startDate AND :endDate")
    suspend fun getTotalTipsByDateRange(startDate: Date, endDate: Date): Double?

    @Query(
        """
        SELECT
            CASE
                WHEN lower(paymentMethod) = 'via app' THEN COALESCE(servicePlatform, 'Directo')
                ELSE paymentMethod
            END as paymentMethod,
            SUM(COALESCE(tip, 0)) as total
        FROM taxi_rides
        WHERE date BETWEEN :startDate AND :endDate
          AND COALESCE(tip, 0) > 0
        GROUP BY
            CASE
                WHEN lower(paymentMethod) = 'via app' THEN COALESCE(servicePlatform, 'Directo')
                ELSE paymentMethod
            END
        """
    )
    suspend fun getTipsByMethod(startDate: Date, endDate: Date): List<PaymentSummary>

    @Query("SELECT * FROM taxi_rides WHERE isSynced = 0")
    suspend fun getUnsyncedRides(): List<TaxiRide>

    @Query("SELECT COUNT(*) FROM taxi_rides WHERE isSynced = 0")
    fun getUnsyncedRidesCountFlow(): Flow<Int>

    @Query("UPDATE taxi_rides SET isSynced = :isSynced, firestoreId = :firestoreId WHERE id = :id")
    suspend fun updateSyncStatus(id: Long, isSynced: Boolean, firestoreId: String?)

    @Query("SELECT * FROM taxi_rides WHERE firestoreId = :firestoreId LIMIT 1")
    suspend fun getRideByFirestoreId(firestoreId: String): TaxiRide?

    @Query("UPDATE taxi_rides SET isSynced = 0, firestoreId = NULL")
    suspend fun resetSyncStatus()

    @Query("SELECT * FROM taxi_rides ORDER BY id ASC")
    suspend fun getAllTaxiRidesList(): List<TaxiRide>

    @Query("DELETE FROM taxi_rides WHERE id IN (:ids)")
    suspend fun deleteTaxiRidesByIds(ids: List<Long>): Int

    @Query("DELETE FROM taxi_rides")
    suspend fun deleteAll()

    @Query("""
        SELECT * FROM taxi_rides
        WHERE date BETWEEN :minDate AND :maxDate
        AND abs(price - :price) < 0.01
        AND paymentMethod = :paymentMethod
        AND origin = :origin
        AND destination = :destination
        AND rideTime = :rideTime
        LIMIT 1
    """)
    suspend fun findMatchingRide(
        minDate: Date,
        maxDate: Date,
        price: Double,
        paymentMethod: String,
        origin: String,
        destination: String,
        rideTime: String
    ): TaxiRide?

    @Query("""
        SELECT EXISTS(
            SELECT 1 FROM taxi_rides 
            WHERE firestoreId IS NOT NULL AND firestoreId != ''
            GROUP BY firestoreId 
            HAVING COUNT(*) > 1 
            LIMIT 1
        )
    """)
    suspend fun hasDuplicateRides(): Boolean

    @Transaction
    suspend fun deduplicateRides(): Int {
        if (!hasDuplicateRides()) return 0
        val allRides = getAllTaxiRidesList()
        val seen = mutableMapOf<String, TaxiRide>()
        val idsToDelete = mutableListOf<Long>()

        for (ride in allRides) {
            val fId = ride.firestoreId?.trim()
            if (!fId.isNullOrEmpty()) {
                val existing = seen[fId]
                if (existing == null) {
                    seen[fId] = ride
                } else {
                    idsToDelete.add(ride.id)
                }
            }
        }

        if (idsToDelete.isNotEmpty()) {
            idsToDelete.chunked(500).forEach { chunk ->
                deleteTaxiRidesByIds(chunk)
            }
        }
        return idsToDelete.size
    }
}

package com.moham.taxi.ui.navigation

sealed class AppScreens(val route: String) {
    object Startup : AppScreens("startup")
    object Home : AppScreens("home")
    object OnboardingStep1 : AppScreens("onboarding/step1")
    object OnboardingStep2 : AppScreens("onboarding/step2")
    object OnboardingStep3 : AppScreens("onboarding/step3")
    object OnboardingStep4 : AppScreens("onboarding/step4")
    object OnboardingStep5 : AppScreens("onboarding/step5")
    object TaxiRideForm : AppScreens("taxi_ride_form")
    object ExpenseForm : AppScreens("expense_form")
    object Settings : AppScreens("settings")
    object TaxiRideList : AppScreens("taxi_rides")
    object TaxiRideDetail : AppScreens("taxi_ride_detail") {
        fun createRouteWithId(id: Long): String {
            return "$route/$id"
        }
    }
    object ExpenseDetail : AppScreens("expense_detail") {
        fun createRouteWithId(id: Long): String {
            return "$route/$id"
        }
    }
    object Statistics : AppScreens("statistics")  // Nueva pantalla de estadísticas
    object PaymentMethod : AppScreens("payment_methods") // Pantalla de métodos de pago
    object ServicePlatform : AppScreens("service_platform")
    object Acknowledgment : AppScreens("acknowledgment") // Pantalla de agradecimiento
    object Price : AppScreens("price") // Pantalla de cálculo de precios
    object BillingData : AppScreens("billing_data") // Pantalla de datos de facturación
    object Invoice : AppScreens("invoice") // Pantalla de creación de facturas
    object Other : AppScreens("other") // Pantalla de opciones adicionales
    object ExtraModules : AppScreens("extra_modules") // Pantalla de módulos extras
    object Maintenance : AppScreens("maintenance")
    object Donations : AppScreens("donations")
    object OnlineBackup : AppScreens("online_backup")
    object FleetConnection : AppScreens("fleet_connection") {
        fun createRoute(initialTab: String = "web"): String = "$route?tab=$initialTab"
    }
    object Tariffs : AppScreens("tariffs")
    object Export : AppScreens("export")
    object QuoteForm : AppScreens("quote_form")
    object TariffForm : AppScreens("tariff_form") {
        fun createRouteWithId(id: Long): String {
            return "$route/$id"
        }
    }
    object SurchargeForm : AppScreens("surcharge_form") {
        fun createRouteWithId(id: Long): String {
            return "$route/$id"
        }
    }
    
    fun createRouteWithDate(timestamp: Long): String {
        return "$route/$timestamp"
    }
    
    fun createRouteWithDateAndId(timestamp: Long, id: Long = -1L): String {
        return "$route/$timestamp/$id"
    }
}

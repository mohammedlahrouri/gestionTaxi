package com.moham.taxi.baselineprofile

import androidx.benchmark.macro.junit4.BaselineProfileRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.filters.LargeTest
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.By
import androidx.test.uiautomator.Direction
import androidx.test.uiautomator.UiDevice
import androidx.test.uiautomator.Until
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Generates a Baseline Profile covering cold startup and the core user journeys:
 * HomeScreen, TaxiRideFormScreen, TaxiRideListScreen, and StatisticsScreen.
 *
 * Run with:
 *   ./gradlew :app:generateReleaseBaselineProfile
 */
@RunWith(AndroidJUnit4::class)
@LargeTest
class BaselineProfileGenerator {

    @get:Rule
    val rule = BaselineProfileRule()

    @Test
    fun generateStartupProfile() {
        val packageName = InstrumentationRegistry.getArguments().getString("targetAppId")
            ?: "com.moham.taxi"

        rule.collect(
            packageName = packageName,
            includeInStartupProfile = true
        ) {
            pressHome()
            startActivityAndWait()

            // Complete onboarding quickly if starting on a fresh install
            completeOnboardingIfPresent(device)

            // Stop right after HomeScreen renders its first meaningful content
            device.wait(Until.hasObject(By.textContains("Ingreso")), 5_000)
        }
    }

    @Test
    fun generateBaselineProfile() {
        val packageName = InstrumentationRegistry.getArguments().getString("targetAppId")
            ?: "com.moham.taxi"

        rule.collect(
            packageName = packageName,
            includeInStartupProfile = false
        ) {
            pressHome()
            startActivityAndWait()

            // Complete onboarding quickly if starting on a fresh install
            completeOnboardingIfPresent(device)

            // 1. HomeScreen: wait for content & scroll
            device.wait(Until.hasObject(By.textContains("Ingreso")), 5_000)
            scrollMainContent(device)

            // 2. TaxiRideFormScreen: open and return
            clickIfFound(device, "Ingreso")
            device.wait(Until.hasObject(By.textContains("Precio")), 3_000)
            device.pressBack()
            device.waitForIdle()

            // 3. ExpenseFormScreen: open and return
            clickIfFound(device, "Gasto")
            device.waitForIdle()
            device.pressBack()
            device.waitForIdle()

            // 4. TaxiRideListScreen ("Editar" tab)
            clickIfFound(device, "Editar")
            device.waitForIdle()
            scrollMainContent(device)

            // 5. StatisticsScreen ("Avance" tab)
            clickIfFound(device, "Avance")
            device.waitForIdle()
            scrollMainContent(device)

            // 6. Return to HomeScreen ("Inicio" tab)
            clickIfFound(device, "Inicio")
            device.waitForIdle()
        }
    }

    private fun completeOnboardingIfPresent(device: UiDevice) {
        val scratch = device.wait(Until.findObject(By.textContains("Configurar desde cero")), 2_500)
            ?: return
        scratch.click()
        device.waitForIdle()
        clickIfFound(device, "Continuar")
        repeat(4) {
            device.waitForIdle()
            if (!clickIfFound(device, "Omitir")) {
                if (!clickIfFound(device, "Siguiente")) {
                    clickIfFound(device, "Empezar")
                }
            }
        }
        device.waitForIdle()
    }

    private fun clickIfFound(device: UiDevice, text: String): Boolean {
        val obj = device.wait(Until.findObject(By.text(text)), 2_000) ?: return false
        obj.click()
        device.waitForIdle()
        return true
    }

    private fun scrollMainContent(device: UiDevice) {
        val scrollable = device.findObject(By.scrollable(true)) ?: return
        scrollable.setGestureMargin(device.displayWidth / 5)
        scrollable.fling(Direction.DOWN)
        device.waitForIdle()
        scrollable.fling(Direction.UP)
        device.waitForIdle()
    }
}

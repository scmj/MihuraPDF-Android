package dev.mihura.preview

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.doubleClick
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeLeft
import org.junit.Rule
import org.junit.Test

class ReaderTest {
    @get:Rule val ui = createAndroidComposeRule<MainActivity>()

    private fun waitFor(text: String) {
        ui.waitUntil(10_000) { ui.onAllNodesWithText(text).fetchSemanticsNodes().isNotEmpty() }
    }

    private fun checkGuidePage(number: Int) {
        waitFor("$number / 4")
        ui.onNodeWithText("MihuraPDF").assertIsDisplayed()
        ui.onNodeWithContentDescription("Primeros pasos.pdf, página $number de 4").assertIsDisplayed()
        ui.onNodeWithText("Ver mi diploma").assertDoesNotExist()
        ui.onNodeWithText("Abrir").assertDoesNotExist()
        ui.onNodeWithContentDescription("Silenciar").assertDoesNotExist()
        ui.onNodeWithContentDescription("Activar sonido").assertDoesNotExist()
    }

    @Test fun guideWaitsForTheFourthPage() {
        checkGuidePage(1)
        ui.mainClock.advanceTimeBy(8_000)
        checkGuidePage(1)
        ui.onNodeWithContentDescription("Página anterior").assertIsNotEnabled()
        ui.onNodeWithContentDescription("Primeros pasos.pdf, página 1 de 4").performTouchInput { swipeLeft() }
        checkGuidePage(2)
        ui.onNodeWithContentDescription("Página siguiente").performClick()
        ui.mainClock.advanceTimeBy(8_000)
        checkGuidePage(3)
        ui.onNodeWithContentDescription("Página siguiente").performClick()
        waitFor("Ver mi diploma")
        ui.onNodeWithContentDescription("Ir al lector").performClick()
        checkGuidePage(4)
        ui.onNodeWithContentDescription("Página siguiente").assertIsNotEnabled()
        ui.onNodeWithContentDescription("Página anterior").performClick()
        checkGuidePage(3)
        ui.onNodeWithContentDescription("Primeros pasos.pdf, página 3 de 4").performTouchInput { swipeLeft() }
        waitFor("Repetir")
    }

    @Test fun indexOnlyNavigatesTheGuide() {
        checkGuidePage(1)
        ui.onNodeWithText("Índice").performClick()
        ui.onNodeWithText("Abrir PDF").assertDoesNotExist()
        ui.onNodeWithText("Repetir el estreno").assertDoesNotExist()
        ui.onNodeWithText("Mi diploma").assertDoesNotExist()
        ui.onNodeWithText("La letra pequeña").performClick()
        checkGuidePage(3)
        ui.onNodeWithText("Índice").performClick()
        ui.onNodeWithText("Ahora sí").performClick()
        waitFor("Ver mi diploma")
    }

    @Test fun smallPrintCanBeReadBeforeUsingTheNextArrow() {
        checkGuidePage(1)
        ui.onNodeWithText("Índice").performClick()
        ui.onNodeWithText("La letra pequeña").performClick()
        checkGuidePage(3)
        ui.onNodeWithContentDescription("Primeros pasos.pdf, página 3 de 4").performTouchInput {
            doubleClick(percentOffset(.5f, .72f))
        }
        waitFor("250 %")
        checkGuidePage(3)
        ui.onNodeWithContentDescription("Página siguiente").performClick()
        waitFor("Ver mi diploma")
        ui.onNodeWithContentDescription("Ir al lector").performClick()
        checkGuidePage(4)
        ui.onNodeWithText("100 %").assertIsDisplayed()
    }

    @Test fun doubleTapZoomsAndFitsAgain() {
        checkGuidePage(1)
        val page = ui.onNodeWithContentDescription("Primeros pasos.pdf, página 1 de 4")
        page.performTouchInput { doubleClick() }
        waitFor("250 %")
        page.performTouchInput { doubleClick() }
        waitFor("100 %")
        ui.onNodeWithContentDescription("Ampliar").performClick()
        waitFor("150 %")
        ui.onNodeWithContentDescription("Ajustar página").performClick()
        waitFor("100 %")
        checkGuidePage(1)
    }

    @Test fun collectiveClaimOpensNoticeAndReturnsToDiploma() {
        checkGuidePage(1)
        ui.onNodeWithText("MihuraGate · Reclamar daños").assertDoesNotExist()
        ui.onNodeWithText("Índice").performClick()
        ui.onNodeWithText("Ahora sí").performClick()
        waitFor("Ver mi diploma")
        ui.onNodeWithText("Ver mi diploma").performScrollTo().performClick()
        waitFor("1 / 1")
        ui.onNodeWithText("MihuraGate · Reclamar daños").performClick()
        ui.onNodeWithText("Yo aún le creo").performClick()
        ui.onNodeWithText("MihuraGate · Reclamar daños").performClick()
        ui.onNodeWithText("Adherirme y simular envío").performClick()
        ui.onNodeWithText("Entrega fallida").assertIsDisplayed()
        ui.onNodeWithText("Abrir burofax").performClick()
        waitFor("Burofax MihuraGate.pdf")
        ui.onNodeWithText("Guardar").assertIsDisplayed()
        ui.onNodeWithText("MihuraGate · Reclamar daños").assertDoesNotExist()
        ui.onNodeWithContentDescription("Volver al documento anterior").performClick()
        waitFor("Diploma de inocente.pdf")
        ui.onNodeWithContentDescription("Volver al documento anterior").performClick()
        checkGuidePage(4)
    }

    @Test fun jumpReplayAndReturnFromDiploma() {
        checkGuidePage(1)
        ui.onNodeWithContentDescription("Ir a la página").performClick()
        ui.onNodeWithText("De 1 a 4").performTextInput("4")
        ui.onNodeWithText("Ir").performClick()
        waitFor("Repetir")
        ui.onNodeWithText("28 DE DICIEMBRE").assertIsDisplayed()
        ui.onNodeWithContentDescription("Silenciar").assertDoesNotExist()
        ui.onNodeWithContentDescription("Activar sonido").assertDoesNotExist()
        ui.onNodeWithText("Repetir").performScrollTo().performClick()
        ui.activityRule.scenario.recreate()
        waitFor("Ver mi diploma")
        ui.onNodeWithText("Ver mi diploma").performScrollTo().performClick()
        waitFor("1 / 1")
        ui.onNodeWithText("Guardar").assertIsDisplayed()
        ui.onNodeWithText("Índice").assertDoesNotExist()
        ui.onNodeWithContentDescription("Volver al documento anterior").performClick()
        checkGuidePage(4)
    }
}

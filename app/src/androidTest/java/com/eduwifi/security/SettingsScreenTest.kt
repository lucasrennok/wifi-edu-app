package com.eduwifi.security

import androidx.compose.ui.test.assertDoesNotExist
import androidx.compose.ui.test.assertExists
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.eduwifi.security.ui.screens.SettingsScreen
import com.eduwifi.security.ui.theme.WifiSecTheme
import org.junit.Rule
import org.junit.Test

class SettingsScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun destructiveActionsRequireConfirmation() {
        composeRule.setContent {
            WifiSecTheme {
                SettingsScreen(onBack = {})
            }
        }

        // O botão "Apagar tudo" não deve executar nada antes da confirmação.
        composeRule.onNodeWithText("Apagar tudo").performClick()
        composeRule.onNodeWithText("Confirmar ação").assertExists()

        // Cancelar não deve apagar nada.
        composeRule.onNodeWithText("Cancelar").performClick()
        composeRule.onNodeWithText("Confirmar ação").assertDoesNotExist()
    }

    @Test
    fun backButtonInvokesCallback() {
        var backCalled = false
        composeRule.setContent {
            WifiSecTheme {
                SettingsScreen(onBack = { backCalled = true })
            }
        }
        composeRule.onNodeWithContentDescription("Voltar").performClick()
        assert(backCalled)
    }
}

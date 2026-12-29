package com.prudhviraj.prudhvidionstrike

import com.prudhviraj.prudhvidionstrike.model.GameCatalog
import com.prudhviraj.prudhvidionstrike.model.GameSettings
import com.prudhviraj.prudhvidionstrike.state.GameController
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TutorialAndLabelsTest {

    @Test
    fun defaults_enableTutorialOnEveryStartupAndControlLabels() {
        val settings = GameSettings()
        assertTrue(settings.showTutorialOnStartup)
        assertTrue(settings.showControlLabels)
    }

    @Test
    fun tutorialCatalog_hasFourCompleteLabeledPages() {
        val pages = GameCatalog.tutorialPages
        assertEquals(4, pages.size)
        assertEquals(listOf("lobby", "combat", "scoring", "gear"), pages.map { it.id })

        pages.forEach { page ->
            assertTrue(page.tabLabel.isNotBlank())
            assertTrue(page.title.isNotBlank())
            assertTrue(page.subtitle.isNotBlank())
            assertTrue(page.tip.isNotBlank())
            assertTrue(page.items.isNotEmpty())
            page.items.forEach { item ->
                assertTrue("Badge blank in ${page.id}", item.badge.isNotBlank())
                assertTrue("Name blank in ${page.id}", item.name.isNotBlank())
                assertTrue("Description blank in ${page.id}", item.description.isNotBlank())
            }
        }
    }

    @Test
    fun controller_showsDismissesAndTogglesTutorialOptions() {
        val controller = GameController(persistenceStore = null)
        // Must display on startup by default
        assertTrue(controller.uiState.value.showStartupTutorial)

        // Dismiss closes overlay cleanly
        controller.dismissTutorial()
        assertFalse(controller.uiState.value.showStartupTutorial)

        // User can reopen guide anytime
        controller.openTutorial()
        assertTrue(controller.uiState.value.showStartupTutorial)

        // User can disable / re-enable startup tutorial & control labels options
        controller.setShowTutorialOnStartup(false)
        assertFalse(controller.uiState.value.profile.settings.showTutorialOnStartup)

        controller.setShowControlLabels(false)
        assertFalse(controller.uiState.value.profile.settings.showControlLabels)

        controller.setShowTutorialOnStartup(true)
        controller.setShowControlLabels(true)
        assertTrue(controller.uiState.value.profile.settings.showTutorialOnStartup)
        assertTrue(controller.uiState.value.profile.settings.showControlLabels)
    }
}

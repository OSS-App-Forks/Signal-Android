/*
 * Copyright 2026 Signal Messenger, LLC
 * SPDX-License-Identifier: AGPL-3.0-only
 */

package org.signal.core.ui.compose.theme

import android.app.Application
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.test.junit4.createComposeRule
import assertk.assertThat
import assertk.assertions.isEqualTo
import assertk.assertions.isGreaterThan
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.signal.core.ui.R
import org.signal.core.ui.compose.Dialogs

@RunWith(RobolectricTestRunner::class)
@Config(application = Application::class)
class SignalThemeTest {

  @get:Rule
  val composeTestRule = createComposeRule()

  @Test
  @Config(qualifiers = "night")
  fun `dark mode uses a black canvas and matching raised surfaces in Compose and Views`() {
    composeTestRule.setContent {
      SignalTheme(incognitoKeyboardEnabled = false) {
        val context = LocalContext.current
        val scheme = MaterialTheme.colorScheme
        val colors = SignalTheme.colors
        assertThat(scheme.background).isEqualTo(Color.Black)
        assertThat(scheme.surface).isEqualTo(Color.Black)
        assertThat(colors.colorAppBar).isEqualTo(Color.Black)
        assertThat(Color(context.getColor(R.color.signal_colorBackground))).isEqualTo(scheme.background)
        assertThat(Color(context.getColor(R.color.signal_colorSurface))).isEqualTo(scheme.surface)
        assertThat(Color(context.getColor(R.color.signal_colorAppBar))).isEqualTo(colors.colorAppBar)
        assertThat(Color(context.getColor(R.color.signal_colorSurfaceVariant))).isEqualTo(scheme.surfaceVariant)
        assertThat(Dialogs.Defaults.customDialogColor).isEqualTo(scheme.surfaceContainerHigh)
        assertThat(Dialogs.Defaults.containerColor).isEqualTo(scheme.surfaceContainerHigh)

        val surfaces = listOf(colors.colorSurface1, colors.colorSurface2, colors.colorSurface3, colors.colorSurface4, colors.colorSurface5)
        val resources = listOf(R.color.signal_colorSurface1, R.color.signal_colorSurface2, R.color.signal_colorSurface3, R.color.signal_colorSurface4, R.color.signal_colorSurface5)
        assertThat(resources.map { Color(context.getColor(it)) }).isEqualTo(surfaces)
        (listOf(scheme.surface) + surfaces).zipWithNext { lower, higher -> assertThat(higher.luminance()).isGreaterThan(lower.luminance()) }
        val contrast = (scheme.onSurfaceVariant.luminance() + 0.05f) / (surfaces.last().luminance() + 0.05f)
        assertThat(contrast).isGreaterThan(4.5f)
      }
    }
  }

  @Test
  @Config(qualifiers = "notnight")
  fun `light mode keeps the original surface and app bar`() {
    composeTestRule.setContent {
      SignalTheme(incognitoKeyboardEnabled = false) {
        assertThat(MaterialTheme.colorScheme.surface).isEqualTo(Color(0xFFFBFCFF))
        assertThat(SignalTheme.colors.colorAppBar).isEqualTo(Color(0xFFEDF0F6))
        assertThat(Color(LocalContext.current.getColor(R.color.signal_colorAppBar))).isEqualTo(SignalTheme.colors.colorAppBar)
      }
    }
  }
}

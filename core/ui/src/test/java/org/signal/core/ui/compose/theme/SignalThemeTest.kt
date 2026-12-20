/*
 * Copyright 2026 Signal Messenger, LLC
 * SPDX-License-Identifier: AGPL-3.0-only
 */

package org.signal.core.ui.compose.theme

import android.app.Application
import android.view.ContextThemeWrapper
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.CompositionLocalProvider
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
import org.signal.core.ui.util.ThemeUtil

@RunWith(RobolectricTestRunner::class)
@Config(application = Application::class)
class SignalThemeTest {

  @get:Rule
  val composeTestRule = createComposeRule()

  @Test
  fun `AMOLED shares a black canvas and distinct raised surfaces across Compose and Views`() {
    composeTestRule.setContent {
      val context = ContextThemeWrapper(LocalContext.current, R.style.ThemeOverlay_Signal_Amoled)
      CompositionLocalProvider(LocalContext provides context) {
        SignalTheme(isDarkMode = true, incognitoKeyboardEnabled = false) {
          val scheme = MaterialTheme.colorScheme
          val colors = SignalTheme.colors
          assertThat(scheme.background).isEqualTo(Color.Black)
          assertThat(scheme.surface).isEqualTo(Color.Black)
          assertThat(colors.colorAppBar).isEqualTo(Color.Black)
          assertThat(Color(context.getColor(ThemeUtil.getAppBarColorRes(context)))).isEqualTo(colors.colorAppBar)
          assertThat(Dialogs.Defaults.customDialogColor).isEqualTo(scheme.surfaceContainerHigh)
          assertThat(Dialogs.Defaults.containerColor).isEqualTo(scheme.surfaceContainerHigh)
          assertThat(Color(ThemeUtil.getSurfaceColor(context))).isEqualTo(scheme.surface)
          assertThat(Color(ThemeUtil.getSurfaceVariantColor(context))).isEqualTo(scheme.surfaceVariant)

          val surfaces = listOf(scheme.surface, colors.colorSurface1, colors.colorSurface2, colors.colorSurface3, colors.colorSurface4, colors.colorSurface5)
          surfaces.zipWithNext { lower, higher -> assertThat(higher.luminance()).isGreaterThan(lower.luminance()) }
          val contrast = (scheme.onSurfaceVariant.luminance() + 0.05f) / (surfaces.last().luminance() + 0.05f)
          assertThat(contrast).isGreaterThan(4.5f)
        }
      }
    }
  }

  @Test
  fun `regular dark and explicitly light content retain their original surfaces`() {
    composeTestRule.setContent {
      SignalTheme(isDarkMode = true, incognitoKeyboardEnabled = false) {
        assertThat(MaterialTheme.colorScheme.surface).isEqualTo(Color(0xFF1B1C1F))
        assertThat(SignalTheme.colors.colorAppBar).isEqualTo(Color(0xFF272A31))
      }
      val context = ContextThemeWrapper(LocalContext.current, R.style.ThemeOverlay_Signal_Amoled)
      CompositionLocalProvider(LocalContext provides context) {
        SignalTheme(isDarkMode = false, incognitoKeyboardEnabled = false) {
          assertThat(MaterialTheme.colorScheme.surface).isEqualTo(Color(0xFFFBFCFF))
          assertThat(SignalTheme.colors.colorAppBar).isEqualTo(Color(0xFFEDF0F6))
        }
      }
    }
  }
}

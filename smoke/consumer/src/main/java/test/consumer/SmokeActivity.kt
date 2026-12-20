@file:Suppress("ktlint:standard:function-naming")

package test.consumer

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.github.xiaotong6666.uihelper.adaptive.AdaptiveButton
import io.github.xiaotong6666.uihelper.adaptive.AdaptiveChecklistRow
import io.github.xiaotong6666.uihelper.adaptive.AdaptiveHeroGlyph
import io.github.xiaotong6666.uihelper.adaptive.NativeSettingsChoiceGroup
import io.github.xiaotong6666.uihelper.adaptive.NativeSettingsGroup
import io.github.xiaotong6666.uihelper.common.boundedItem
import io.github.xiaotong6666.uihelper.mode.AdaptiveTheme
import io.github.xiaotong6666.uihelper.mode.FluentConfig
import io.github.xiaotong6666.uihelper.mode.GlasmioConfig
import io.github.xiaotong6666.uihelper.mode.InteractionConfig
import io.github.xiaotong6666.uihelper.mode.MiuixConfig
import io.github.xiaotong6666.uihelper.mode.UiMode

class SmokeActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { ComponentShowcase() }
    }
}

@Composable
private fun ComponentShowcase() {
    var mode by remember { mutableStateOf(UiMode.Glasmio) }
    var quantity by remember { mutableIntStateOf(0) }
    val modes = listOf(UiMode.Glasmio, UiMode.Material, UiMode.Miuix, UiMode.Fluent)
    AdaptiveTheme(uiMode = mode, darkTheme = false) {
        LazyColumn(
            modifier = Modifier.fillMaxSize().safeDrawingPadding(),
            contentPadding = PaddingValues(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            boundedItem(key = "hero", maxWidth = 480.dp) {
                AdaptiveHeroGlyph(
                    icon = Icons.Rounded.Home,
                    containerSize = 64.dp,
                    iconSize = 30.dp,
                    contentDescription = "Workspace",
                )
            }
            boundedItem(key = "checklist", maxWidth = 480.dp) {
                NativeSettingsGroup {
                    AdaptiveChecklistRow(
                        icon = Icons.Rounded.Star,
                        text = "Workspace created",
                        isComplete = true,
                        statusDescription = "Complete",
                        iconSize = 24.dp,
                    )
                    AdaptiveChecklistRow(
                        icon = Icons.Rounded.Home,
                        text = "An optional long description of the next setup step",
                        isComplete = false,
                        showTopSeparator = true,
                        statusDescription = "Pending",
                        trailing = { Text("2") },
                    )
                }
            }
            boundedItem(key = "theme", maxWidth = 480.dp) {
                NativeSettingsChoiceGroup(
                    headline = "Appearance",
                    labels = modes.map { it.name },
                    selectedIndex = modes.indexOf(mode),
                    onSelectedIndexChange = { mode = modes[it] },
                )
            }
            boundedItem(key = "quantity", maxWidth = 480.dp) {
                NativeSettingsChoiceGroup(
                    headline = "Quantity",
                    summary = "Choose a value",
                    labels = listOf("One", "Two", "Three"),
                    selectedIndex = quantity,
                    onSelectedIndexChange = { quantity = it },
                    enabled = false,
                )
            }
        }
    }
}

// Compile-only checks: legacy positional arguments and new named Fluent options coexist.
@Suppress("unused")
@Composable
private fun FluentOverloadCompatibility() {
    AdaptiveTheme(
        UiMode.Fluent,
        false,
        null,
        null,
        null,
        GlasmioConfig(),
        MiuixConfig(),
        InteractionConfig(),
    ) {
        AdaptiveButton(onClick = {}) { Text("Legacy defaults") }
        AdaptiveButton({}, Modifier, true, false, ButtonDefaults.buttonColors()) {
            Text("Legacy button colors")
        }
    }
    AdaptiveTheme(uiMode = UiMode.Fluent, darkTheme = false, fluentConfig = FluentConfig()) {
        AdaptiveButton(onClick = {}, fluentSubtle = false) { Text("Fluent button options") }
    }
}

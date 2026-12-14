/*
 * Copyright (C) 2026 XiaoTong6666
 * Licensed under the Apache License, Version 2.0
 */
package io.github.xiaotong6666.uihelper.dialog

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.github.neoruaa.glasmio.icons.SfIcon
import io.github.neoruaa.glasmio.ui.GlasmioBottomSheet
import io.github.neoruaa.glasmio.ui.GlasmioSheetToolbarButton
import io.github.neoruaa.glasmio.ui.GlasmioSheetTopToolbar
import io.github.neoruaa.glasmio.ui.LocalGlasmioSheetContentPadding
import io.github.neoruaa.glasmio.ui.rememberGlasmioSheetState
import io.github.xiaotong6666.uihelper.glasmio.GlasmioContent
import kotlinx.coroutines.flow.first

/** Native sheet with a fixed action area. Disable outer scrolling for caller-owned scrollers. */
@Composable
fun GlasmioDetailSheet(
    title: String,
    closeLabel: String,
    onDismiss: () -> Unit,
    actions: @Composable ColumnScope.() -> Unit = {},
    modifier: Modifier = Modifier,
    visible: Boolean = true,
    scrollContent: Boolean = true,
    onDismissFinished: () -> Unit = {},
    content: @Composable ColumnScope.() -> Unit,
) {
    GlasmioContent {
        val sheetState = rememberGlasmioSheetState(skipPartiallyExpanded = true)
        var wasVisible by remember { mutableStateOf(visible) }
        val finished by rememberUpdatedState(onDismissFinished)
        LaunchedEffect(visible) {
            if (visible) wasVisible = true
            else if (wasVisible) {
                snapshotFlow { !sheetState.isVisible && !sheetState.isAnimationRunning }.first { it }
                wasVisible = false
                finished()
            }
        }
        GlasmioBottomSheet(
            title = title,
            visible = visible,
            modifier = modifier,
            sheetState = sheetState,
            onDismissRequest = onDismiss,
            topBar = {
                GlasmioSheetTopToolbar(title, actions = {
                    GlasmioSheetToolbarButton(onClick = onDismiss) { SfIcon("xmark", closeLabel) }
                })
            },
        ) {
            val padding = LocalGlasmioSheetContentPadding.current
            Column(
                modifier = Modifier.fillMaxWidth().weight(1f)
                    .padding(top = padding.calculateTopPadding())
                    .then(if (scrollContent) Modifier.verticalScroll(rememberScrollState()) else Modifier)
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                content = content,
            )
            Column(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp)
                    .padding(bottom = padding.calculateBottomPadding()),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                content = actions,
            )
        }
    }
}

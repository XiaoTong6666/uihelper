/*
 * Copyright (C) 2026 XiaoTong6666
 * Licensed under the Apache License, Version 2.0
 */

@file:Suppress("ktlint:standard:function-naming")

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
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import io.github.neoruaa.glasmio.icons.SfIcon
import io.github.neoruaa.glasmio.ui.GlasmioBottomSheet
import io.github.neoruaa.glasmio.ui.GlasmioSheetToolbarButton
import io.github.neoruaa.glasmio.ui.GlasmioSheetTopToolbar
import io.github.neoruaa.glasmio.ui.LocalGlasmioSheetContentPadding
import io.github.neoruaa.glasmio.ui.rememberGlasmioSheetState
import io.github.xiaotong6666.uihelper.glasmio.GlasmioContent
import io.github.xiaotong6666.uihelper.mode.LocalContentSpacingConfig
import io.github.xiaotong6666.uihelper.mode.LocalGlasmioConfig
import kotlinx.coroutines.flow.first

/** Native sheet with a fixed action area. [fitContent] controls the detent independently of [scrollContent]. */
@Composable
fun GlasmioDetailSheet(
    title: String,
    closeLabel: String,
    onDismiss: () -> Unit,
    actions: @Composable ColumnScope.() -> Unit = {},
    modifier: Modifier = Modifier,
    visible: Boolean = true,
    scrollContent: Boolean = true,
    fitContent: Boolean = LocalGlasmioConfig.current.sheetFitContent,
    onDismissFinished: () -> Unit = {},
    content: @Composable ColumnScope.() -> Unit,
) {
    GlasmioContent {
        val sheetState = rememberGlasmioSheetState(skipPartiallyExpanded = true)
        val scrollState = rememberScrollState()
        val spacing = LocalContentSpacingConfig.current
        val blurDistance = with(LocalDensity.current) { 24.dp.toPx().coerceAtLeast(1f) }
        var wasVisible by remember { mutableStateOf(visible) }
        val finished by rememberUpdatedState(onDismissFinished)
        LaunchedEffect(visible) {
            if (visible) {
                wasVisible = true
            } else if (wasVisible) {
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
            fitContent = fitContent,
            topBarBlurProgress = if (scrollContent) (scrollState.value / blurDistance).coerceIn(0f, 1f) else 0f,
            onDismissRequest = onDismiss,
            topBar = {
                GlasmioSheetTopToolbar(title, actions = {
                    GlasmioSheetToolbarButton(onClick = onDismiss) { SfIcon("xmark", closeLabel) }
                })
            },
        ) {
            val padding = LocalGlasmioSheetContentPadding.current
            Column(
                modifier = Modifier.fillMaxWidth().weight(1f, fill = !fitContent)
                    .then(if (scrollContent) Modifier.verticalScroll(scrollState) else Modifier)
                    .padding(top = padding.calculateTopPadding())
                    .padding(horizontal = spacing.sheetHorizontal, vertical = spacing.sheetVertical),
                verticalArrangement = Arrangement.spacedBy(spacing.sheetBodyGap),
                content = content,
            )
            Column(
                modifier = Modifier.fillMaxWidth().padding(horizontal = spacing.sheetHorizontal, vertical = spacing.sheetVertical)
                    .padding(bottom = padding.calculateBottomPadding()),
                verticalArrangement = Arrangement.spacedBy(spacing.sheetActionGap),
                content = actions,
            )
        }
    }
}

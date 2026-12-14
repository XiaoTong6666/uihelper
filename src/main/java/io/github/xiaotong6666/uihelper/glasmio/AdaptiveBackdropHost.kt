/*
 * Copyright (C) 2026 XiaoTong6666
 * Licensed under the Apache License, Version 2.0
 */
package io.github.xiaotong6666.uihelper.glasmio

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import io.github.neoruaa.glasmio.glass.LocalBlurBackdrop
import io.github.neoruaa.glasmio.glass.glassBackdropSource
import io.github.neoruaa.glasmio.glass.trackBackdropPosition
import io.github.neoruaa.glasmio.glass.render.backdrops.rememberLayerBackdrop
import io.github.xiaotong6666.uihelper.mode.LocalUiMode
import io.github.xiaotong6666.uihelper.mode.UiMode

/**
 * A second page recording reserved for separate-window dialogs and sheets.
 * Inline glass controls keep their own source; they must not sample this recording.
 */
@Composable
fun AdaptiveBackdropHost(content: @Composable () -> Unit) {
    val backdrop = if (LocalUiMode.current == UiMode.Glasmio) rememberLayerBackdrop() else null
    val locals = if (backdrop != null) arrayOf(LocalBlurBackdrop provides backdrop) else emptyArray()
    CompositionLocalProvider(*locals) {
        Box(
            modifier = Modifier.fillMaxSize().then(
                if (backdrop != null) Modifier.glassBackdropSource(backdrop).trackBackdropPosition(backdrop)
                else Modifier,
            ),
            propagateMinConstraints = true,
        ) { content() }
    }
}

/*
 * Copyright (C) 2026 XiaoTong6666
 * Licensed under the Apache License, Version 2.0 (the "License").
 */
@file:Suppress("ktlint:standard:function-naming")

package io.github.xiaotong6666.uihelper.fluent

import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.unit.dp
import io.github.composefluent.component.Button
import io.github.composefluent.component.Icon

/** Standard Fluent icon-only button matching the Gallery's graphical button sample. */
@Composable
fun FluentGraphicButton(
    painter: Painter,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    FluentContent {
        Button(onClick = onClick, modifier = modifier.size(48.dp), iconOnly = true) {
            Icon(painter = painter, contentDescription = contentDescription, modifier = Modifier.size(20.dp))
        }
    }
}

/*
 * Copyright (C) 2026 XiaoTong6666
 * Licensed under the Apache License, Version 2.0
 */

package io.github.xiaotong6666.uihelper.miuix.primitive

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.github.xiaotong6666.uihelper.chrome.miuixGlassStyle
import io.github.xiaotong6666.uihelper.miuix.effect.LocalMiuixBlurBackdrop
import io.github.xiaotong6666.uihelper.mode.isMiuixOs4Active
import top.yukonga.miuix.kmp.basic.BasicComponent
import top.yukonga.miuix.kmp.basic.DropdownArrowEndAction
import top.yukonga.miuix.kmp.basic.DropdownEntry
import top.yukonga.miuix.kmp.basic.DropdownItem
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.glass.GlassPopupDefaults
import top.yukonga.miuix.kmp.glass.glassSurface
import top.yukonga.miuix.kmp.overlay.OverlayCascadingListPopup
import top.yukonga.miuix.kmp.theme.MiuixTheme

/** A leaf choice or a parent with one level of secondary choices. */
data class MiuixCascadingSettingsOption(
    val label: String,
    val selected: Boolean = false,
    val enabled: Boolean = true,
    val children: List<MiuixCascadingSettingsOption> = emptyList(),
    val onClick: (() -> Unit)? = null,
)

/** A native MIUIX setting and cascading popup; place inside a MIUIX Scaffold. */
@Composable
fun MiuixCascadingSettingsItem(
    title: String,
    description: String,
    valueLabel: String,
    options: List<MiuixCascadingSettingsOption>,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
) {
    if (options.isEmpty()) return

    var expanded by remember { mutableStateOf(false) }
    val hapticFeedback = LocalHapticFeedback.current
    val entries = remember(options) {
        listOf(DropdownEntry(items = options.map { it.toDropdownItem(includeChildren = true) }))
    }
    val surface = if (isMiuixOs4Active()) {
        glassSurface(
            backdrop = LocalMiuixBlurBackdrop.current,
            visuals = GlassPopupDefaults.visuals(style = miuixGlassStyle()),
        )
    } else {
        null
    }
    Box(modifier = modifier) {
        BasicComponent(
            title = title,
            summary = description,
            startAction = icon?.let {
                {
                    Icon(
                        imageVector = resolveMiuixIcon(it),
                        contentDescription = null,
                        modifier = Modifier.padding(end = 6.dp),
                        tint = MiuixTheme.colorScheme.onBackground,
                    )
                }
            },
            endActions = {
                val secondaryColor = MiuixTheme.colorScheme.onSurfaceVariantActions
                Text(
                    text = valueLabel,
                    modifier = Modifier.padding(end = 8.dp).weight(1f, fill = false),
                    color = secondaryColor,
                    fontSize = MiuixTheme.textStyles.body2.fontSize,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                DropdownArrowEndAction(actionColor = secondaryColor)
            },
            onClick = {
                expanded = !expanded
                if (expanded) hapticFeedback.performHapticFeedback(HapticFeedbackType.ContextClick)
            },
            role = Role.DropdownList,
            holdDownState = expanded,
        )
        OverlayCascadingListPopup(
            show = expanded,
            entries = entries,
            onDismissRequest = { expanded = false },
            surface = surface,
        )
    }
}

private fun MiuixCascadingSettingsOption.toDropdownItem(includeChildren: Boolean): DropdownItem = DropdownItem(
    text = label,
    enabled = enabled,
    selected = selected,
    onClick = onClick,
    children = if (includeChildren) children.map { it.toDropdownItem(includeChildren = false) } else null,
)

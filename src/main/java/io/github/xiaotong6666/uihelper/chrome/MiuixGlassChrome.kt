/*
 * Copyright (C) 2026 XiaoTong6666
 * Licensed under the Apache License, Version 2.0
 */

package io.github.xiaotong6666.uihelper.chrome

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.xiaotong6666.uihelper.miuix.effect.LocalMiuixBlurBackdrop
import io.github.xiaotong6666.uihelper.miuix.effect.LocalMiuixBlurEnabled
import io.github.xiaotong6666.uihelper.miuix.effect.rememberMiuixBlurBackdrop
import io.github.xiaotong6666.uihelper.miuix.primitive.resolveMiuixIcon
import io.github.xiaotong6666.uihelper.mode.LocalUiMode
import io.github.xiaotong6666.uihelper.mode.UiMode
import io.github.xiaotong6666.uihelper.mode.isMiuixOs4Active
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.ScrollBehavior
import top.yukonga.miuix.kmp.blur.LayerBackdrop
import top.yukonga.miuix.kmp.blur.layerBackdrop
import top.yukonga.miuix.kmp.glass.GlassIconButton
import top.yukonga.miuix.kmp.glass.GlassNavigationBar
import top.yukonga.miuix.kmp.glass.GlassNavigationItem
import top.yukonga.miuix.kmp.glass.GlassNavigationRailState
import top.yukonga.miuix.kmp.glass.GlassTopAppBar
import top.yukonga.miuix.kmp.material.GlassDefaults
import top.yukonga.miuix.kmp.material.GlassStyle
import top.yukonga.miuix.kmp.theme.MiuixTheme

@Composable
internal fun miuixGlassStyle(): GlassStyle =
    GlassDefaults.style(MiuixTheme.colorScheme.background.luminance() < 0.5f)

/**
 * Hosts the backdrop recording for a standalone MIUIX page.
 *
 * Apply [content]'s modifier to the page viewport, outside its scrolling content but
 * below the scaffold chrome. Unsupported devices and OS3 without blur use a no-op modifier.
 */
@Composable
fun MiuixGlassBackdropHost(content: @Composable (Modifier) -> Unit) {
    val useOs3Blur = LocalUiMode.current == UiMode.Miuix && LocalMiuixBlurEnabled.current
    val backdrop = rememberMiuixBlurBackdrop(enabled = isMiuixOs4Active() || useOs3Blur)
    CompositionLocalProvider(LocalMiuixBlurBackdrop provides backdrop) {
        content(backdrop?.let { Modifier.layerBackdrop(it) } ?: Modifier)
    }
}

@Composable
internal fun MiuixGlassTopBar(
    title: String,
    largeTitle: String,
    backdrop: LayerBackdrop?,
    scrollBehavior: ScrollBehavior?,
    modifier: Modifier = Modifier,
    contentModifier: Modifier = Modifier,
    titleAlpha: () -> Float = { 1f },
    centerObstructionStart: Dp = Dp.Unspecified,
    navigationIcon: @Composable () -> Unit,
    actions: @Composable RowScope.() -> Unit,
) {
    val contentScrolled by remember(scrollBehavior) {
        derivedStateOf { (scrollBehavior?.state?.contentOffset ?: 0f) < 0f }
    }
    GlassTopAppBar(
        title = title,
        largeTitle = largeTitle,
        isContentScrolled = contentScrolled,
        modifier = modifier,
        contentModifier = contentModifier,
        expandable = scrollBehavior != null,
        progressiveBlur = backdrop != null,
        backdrop = backdrop,
        style = miuixGlassStyle(),
        scrollBehavior = scrollBehavior,
        titleAlpha = titleAlpha,
        centerObstructionStart = centerObstructionStart,
        navigationIcon = navigationIcon,
        actions = actions,
    )
}

@Composable
internal fun MiuixGlassShellTopBar(
    item: NavigationShellItem,
    backdrop: LayerBackdrop?,
    scrollBehavior: ScrollBehavior?,
    railState: GlassNavigationRailState? = null,
) {
    val horizontalInset = if (railState != null) {
        Modifier.padding(miuixGlassRailPadding(PaddingValues(0.dp), railState))
    } else {
        Modifier
    }
    val titleAlpha: () -> Float = remember(railState) { { railState?.progress ?: 1f } }
    val centerObstructionStart = if (railState != null && !railState.expanded && railState.collapsedWidth > 0.dp) {
        railState.collapsedStart
    } else {
        Dp.Unspecified
    }
    MiuixGlassTopBar(
        title = if (scrollBehavior != null) item.compactTopBarTitle else item.topBarTitle,
        largeTitle = item.topBarTitle,
        backdrop = backdrop,
        scrollBehavior = scrollBehavior,
        contentModifier = horizontalInset,
        titleAlpha = titleAlpha,
        centerObstructionStart = centerObstructionStart,
        navigationIcon = { (item.leadingContent ?: item.largeTitleLeadingContent)?.invoke() },
        actions = {
            if (item.trailingContent != null) {
                item.trailingContent.invoke(this)
            } else {
                item.action?.let { action ->
                    GlassIconButton(onClick = action.onClick) {
                        Icon(
                            imageVector = resolveMiuixIcon(action.icon),
                            contentDescription = action.contentDescription,
                            tint = MiuixTheme.colorScheme.onSurface,
                        )
                    }
                }
            }
        },
    )
}

@Composable
internal fun MiuixGlassShellBottomBar(
    items: List<NavigationShellItem>,
    selectedIndex: Int,
    onSelectedIndexChange: (Int) -> Unit,
    backdrop: LayerBackdrop?,
) {
    val glassItems = remember(items) {
        items.map { item ->
            GlassNavigationItem(
                icon = resolveMiuixIcon(item.icon),
                label = item.title,
                contentDescription = item.title,
            )
        }
    }
    GlassNavigationBar(
        items = glassItems,
        selectedIndex = selectedIndex,
        onSelect = onSelectedIndexChange,
        backdrop = backdrop,
        modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp),
        style = miuixGlassStyle(),
    )
}

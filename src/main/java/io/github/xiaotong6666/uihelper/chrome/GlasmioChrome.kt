/*
 * Copyright (C) 2026 XiaoTong6666
 *
 * Licensed under the Apache License, Version 2.0
 */

package io.github.xiaotong6666.uihelper.chrome

import androidx.compose.foundation.gestures.ScrollableState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import io.github.neoruaa.glasmio.icons.SfSymbol
import io.github.neoruaa.glasmio.scaffold.GlasmioScaffold
import io.github.neoruaa.glasmio.scaffold.GlasmioAdaptiveNavigationScaffold
import io.github.neoruaa.glasmio.scaffold.GlasmioNavigationLayout
import io.github.neoruaa.glasmio.scaffold.glasmioAdaptiveContent
import io.github.neoruaa.glasmio.scaffold.rememberGlasmioAdaptiveNavigationState
import io.github.neoruaa.glasmio.scaffold.glasmioNavigationScrollHint
import io.github.neoruaa.glasmio.scaffold.rememberGlasmioNavigationScrollState
import io.github.neoruaa.glasmio.ui.GlasmioIconButton
import io.github.neoruaa.glasmio.ui.GlasmioNavigationBar
import io.github.neoruaa.glasmio.ui.GlasmioTabItem
import io.github.neoruaa.glasmio.ui.GlasmioTopBar
import io.github.neoruaa.glasmio.ui.GlasmioTopBarStyle
import io.github.neoruaa.glasmio.ui.GlasmioSidebarRow
import io.github.neoruaa.glasmio.ui.GlasmioSidebarToggleIcon
import io.github.xiaotong6666.uihelper.R
import io.github.xiaotong6666.uihelper.glasmio.GlasmioContent

internal class GlasmioPageScrollRegistry {
    val states = mutableStateMapOf<Int, ScrollableState>()
}

internal val LocalGlasmioPageScrollRegistry = staticCompositionLocalOf<GlasmioPageScrollRegistry?> { null }
internal val LocalGlasmioPageIndex = staticCompositionLocalOf { -1 }

/** Register the actual page scroller so native navigation can follow it without consuming gestures. */
@Composable
fun BindAdaptivePageScroll(state: ScrollableState) {
    val registry = LocalGlasmioPageScrollRegistry.current ?: return
    val page = LocalGlasmioPageIndex.current
    if (page < 0) return
    DisposableEffect(registry, page, state) {
        registry.states[page] = state
        onDispose {
            if (registry.states[page] === state) registry.states.remove(page)
        }
    }
}

/**
 * Native measured scaffold for pages that expose arbitrary toolbar slots.
 * The full GlasmioNavigationScaffold instead requires structured header actions,
 * so using it here would turn decorative leading content into clickable actions.
 */
@Composable
fun GlasmioPageScaffold(
    modifier: Modifier = Modifier,
    topBar: @Composable () -> Unit = {},
    bottomBar: @Composable () -> Unit = {},
    content: @Composable (PaddingValues) -> Unit,
) {
    GlasmioContent {
        GlasmioScaffold(
            modifier = modifier,
            topBar = topBar,
            bottomBar = bottomBar,
            edgeBlur = true,
            content = content,
        )
    }
}

/** The caller supplies either a decorative leading slot or a genuine back action. */
@Composable
fun GlasmioPageTopBar(
    title: String,
    modifier: Modifier = Modifier,
    navigation: (@Composable () -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {},
    largeTitle: Boolean = false,
) {
    GlasmioContent {
        GlasmioTopBar(
            title = title,
            modifier = modifier.fillMaxWidth().windowInsetsPadding(
                WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal),
            ),
            navigation = navigation,
            actions = actions,
            style = when {
                navigation != null && largeTitle -> GlasmioTopBarStyle.LargeTitle
                navigation != null -> GlasmioTopBarStyle.Default
                largeTitle -> GlasmioTopBarStyle.CompactLargeTitle
                else -> GlasmioTopBarStyle.Default
            },
        )
    }
}

private fun NavigationShellItem.symbol(selected: Boolean): SfSymbol {
    val explicit = if (selected) glasmioSelectedSymbol ?: glasmioSymbol else glasmioSymbol
    SfSymbol.entries.firstOrNull { it.systemName == explicit }?.let { return it }
    val name = icon.name.lowercase()
    return when {
        "home" in name -> if (selected) SfSymbol.HouseFilled else SfSymbol.House
        "settings" in name -> SfSymbol.Gearshape
        "search" in name -> SfSymbol.Search
        "star" in name -> if (selected) SfSymbol.StarFilled else SfSymbol.Star
        "person" in name -> SfSymbol.PersonFilled
        "info" in name -> SfSymbol.InfoCircle
        else -> SfSymbol.SquareStack
    }
}

@Composable
internal fun GlasmioShellChrome(
    items: List<NavigationShellItem>,
    selectedIndex: Int,
    onSelected: (Int) -> Unit,
    hideBottomBar: Boolean,
    observeScroll: Boolean,
    useNavigationRail: Boolean,
    modifier: Modifier = Modifier,
    topBar: ComposableContent? = null,
    content: @Composable (PaddingValues, PageHostHandle) -> Unit,
) {
    val registry = remember { GlasmioPageScrollRegistry() }
    GlasmioContent {
        val adaptive = rememberGlasmioAdaptiveNavigationState(initiallyExpanded = useNavigationRail)
        LaunchedEffect(useNavigationRail) { adaptive.sidebarExpanded = useNavigationRail }
        val showSidebar = useNavigationRail && !hideBottomBar && adaptive.sidebarExpanded
        val showBottom = !hideBottomBar && !showSidebar
        val navigationScroll = rememberGlasmioNavigationScrollState(
            scrollState = registry.states[selectedIndex],
            enabled = observeScroll && showBottom,
        )
        val pageHandle = remember(navigationScroll) {
            PageHostHandle(nestedScrollConnection = navigationScroll.nestedScrollConnection)
        }
        val item = items[selectedIndex]
        val tabs = items.mapIndexed { index, entry ->
            GlasmioTabItem(index, entry.title, entry.symbol(index == selectedIndex))
        }
        GlasmioAdaptiveNavigationScaffold(
            state = adaptive,
            modifier = modifier,
            layout = if (useNavigationRail) GlasmioNavigationLayout.TopTabs else GlasmioNavigationLayout.BottomBar,
            sidebarEnabled = !hideBottomBar,
            sidebar = {
                Column(
                    Modifier.fillMaxWidth()
                        .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Vertical))
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    items.forEachIndexed { index, entry ->
                        GlasmioSidebarRow(
                            title = entry.title,
                            selected = index == selectedIndex,
                            onClick = { onSelected(index) },
                            leading = {
                                Icon(
                                    if (index == selectedIndex) entry.selectedIcon else entry.icon,
                                    contentDescription = null,
                                )
                            },
                        )
                    }
                }
            },
        ) {
            val leading: (@Composable () -> Unit)? = if (useNavigationRail && !hideBottomBar) {
                {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        val label = stringResource(
                            if (showSidebar) R.string.uihelper_collapse_navigation
                            else R.string.uihelper_expand_navigation,
                        )
                        GlasmioIconButton(
                            onClick = adaptive::toggleSidebar,
                            modifier = Modifier.semantics { contentDescription = label },
                        ) { GlasmioSidebarToggleIcon() }
                        item.leadingContent?.invoke()
                    }
                }
            } else item.leadingContent
            GlasmioPageScaffold(
                modifier = Modifier.glasmioAdaptiveContent(),
                topBar = topBar ?: {
                    GlasmioPageTopBar(
                        title = item.topBarTitle,
                        navigation = leading,
                        actions = {
                            if (item.trailingContent != null) item.trailingContent.invoke(this)
                            else item.action?.let { action ->
                                GlasmioIconButton(onClick = action.onClick) {
                                    Icon(action.icon, action.contentDescription)
                                }
                            }
                        },
                    )
                },
                bottomBar = {
                    if (showBottom) {
                        Box(
                            Modifier.fillMaxWidth().navigationBarsPadding().padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            GlasmioNavigationBar(
                                items = tabs,
                                selectedKey = selectedIndex,
                                onSelected = onSelected,
                                onExpand = navigationScroll::expand,
                                compactProgress = navigationScroll.compactProgress,
                                compactSize = 48.dp,
                                modifier = Modifier.widthIn(max = 420.dp).fillMaxWidth(.72f)
                                    .glasmioNavigationScrollHint(navigationScroll.scrollHintProgress),
                            )
                        }
                    }
                },
            ) { padding ->
                CompositionLocalProvider(
                    LocalGlasmioPageScrollRegistry provides registry,
                    LocalPageHostHandle provides pageHandle,
                ) {
                    content(padding, pageHandle)
                }
            }
        }
    }
}

/*
 * Copyright (C) 2026 XiaoTong6666
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

@file:Suppress("ktlint:standard:function-naming")

package io.github.xiaotong6666.uihelper.fluent

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import io.github.composefluent.FluentTheme
import io.github.composefluent.component.MenuFlyout
import io.github.composefluent.component.MenuFlyoutItem
import io.github.composefluent.component.MenuFlyoutSeparator
import io.github.xiaotong6666.uihelper.popup.PopupMenuGroup

@Composable
internal fun FluentPopupMenu(
    expanded: Boolean,
    onDismissRequest: () -> Unit,
    groups: List<PopupMenuGroup>,
) {
    val nonEmpty = groups.filter { it.items.isNotEmpty() }
    if (nonEmpty.isEmpty()) return
    FluentContent {
        MenuFlyout(
            visible = expanded,
            onDismissRequest = onDismissRequest,
        ) {
            nonEmpty.forEachIndexed { groupIndex, group ->
                if (groupIndex > 0) {
                    MenuFlyoutSeparator()
                }
                group.items.forEach { item ->
                    if (item.selected) {
                        MenuFlyoutItem(
                            selected = true,
                            onSelectedChanged = {
                                onDismissRequest()
                                item.onClick()
                            },
                            text = {
                                Text(
                                    text = item.label,
                                    style = FluentTheme.typography.body,
                                    color = FluentTheme.colors.text.text.primary,
                                )
                            },
                        )
                    } else {
                        MenuFlyoutItem(
                            onClick = {
                                onDismissRequest()
                                item.onClick()
                            },
                            text = {
                                Text(
                                    text = item.label,
                                    style = FluentTheme.typography.body,
                                    color = FluentTheme.colors.text.text.primary,
                                )
                            },
                        )
                    }
                }
            }
        }
    }
}

/*
 * Zhihu++ - Free & Ad-Free Zhihu client for all platforms.
 * Copyright (C) 2024-2026, zly2006 <i@zly2006.me>
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Affero General Public License as published by
 * the Free Software Foundation (version 3 only).
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU Affero General Public License for more details.
 *
 * You should have received a copy of the GNU Affero General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/>.
 */

package com.github.zly2006.zhihu.ui

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowCircleUp
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import com.github.zly2006.zhihu.i18n.FeedStrings
import com.github.zly2006.zhihu.navigation.Account
import com.github.zly2006.zhihu.navigation.Navigator
import com.github.zly2006.zhihu.ui.subscreens.SystemUpdateState

/** 事项。 */
internal fun buildHomeTransactions(
    homeState: HomeScreenState,
    showNewUiNotice: Boolean,
    dismissNewUiNotice: () -> Unit,
    updateAnnouncement: SystemUpdateState.UpdateAvailable?,
    navigator: Navigator,
): List<HomeTransaction> {
    var dismissedUpdateVersion by homeState.dismissedUpdateVersion
    return buildList {
        if (showNewUiNotice) {
            add(
                HomeTransaction(
                    key = NEW_UI_NOTICE_TAG,
                    title = FeedStrings.appearanceNotice,
                    content = null,
                    acceptText = FeedStrings.changeAppearance,
                    onAccept = {
                        dismissNewUiNotice()
                        navigator.onNavigate(Account.AppearanceSettings())
                    },
                    dismissText = FeedStrings.gotIt,
                    onDismiss = dismissNewUiNotice,
                ),
            )
        }
        updateAnnouncement?.takeIf { dismissedUpdateVersion != it.version }?.let { update ->
            add(
                HomeTransaction(
                    key = "update:${update.version}",
                    title = FeedStrings.updateAvailable(update.version, if (update.isNightly) " (Nightly)" else ""),
                    content = FeedStrings.updateDescription,
                    icon = Icons.Default.ArrowCircleUp,
                    acceptText = FeedStrings.viewUpdate,
                    onAccept = { navigator.onNavigate(Account.SystemAndUpdateSettings()) },
                    dismissText = FeedStrings.later,
                    onDismiss = { dismissedUpdateVersion = update.version },
                ),
            )
        }
    }
}

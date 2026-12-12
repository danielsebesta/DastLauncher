package dev.sebesta.dastlauncher.feature.home.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.component.ProfileBadge
import dev.sebesta.dastlauncher.core.designsystem.shape.AppIconShape
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.model.ProfileKind
import dev.sebesta.dastlauncher.core.ui.AppIcon
import dev.sebesta.dastlauncher.core.ui.notifications.NotificationAccessCard
import dev.sebesta.dastlauncher.core.ui.notifications.NotificationAccessExplanation
import dev.sebesta.dastlauncher.core.ui.notifications.openAppInfoSettings
import dev.sebesta.dastlauncher.core.ui.notifications.openNotificationAccessSettings
import dev.sebesta.dastlauncher.feature.apppopup.AppPopupScreen
import dev.sebesta.dastlauncher.feature.apppopup.AppPopupUiState
import dev.sebesta.dastlauncher.feature.apppopup.PopupNotice
import dev.sebesta.dastlauncher.feature.apppopup.PopupPage
import dev.sebesta.dastlauncher.feature.home.AppOptions
import dev.sebesta.dastlauncher.feature.home.HomeEvent
import dev.sebesta.dastlauncher.feature.home.OptionsNotice
import dev.sebesta.dastlauncher.feature.home.R
import dev.sebesta.dastlauncher.feature.home.data.PreviewData
import dev.sebesta.dastlauncher.feature.home.data.ThumbSide
import dev.sebesta.dastlauncher.feature.home.toHomeEvent
import dev.sebesta.dastlauncher.feature.home.toSheetContent
import dev.sebesta.dastlauncher.feature.home.toVisibility
import dev.sebesta.dastlauncher.core.designsystem.R as DesignSystemR
import dev.sebesta.dastlauncher.feature.apppopup.ThumbSide as SheetThumbSide

/** The app sheet of `:feature:apppopup`, opened by a long-press on a row, drawing the entry's real icon. */
@Composable
internal fun HomeAppSheet(
    options: AppOptions,
    thumbSide: ThumbSide,
    onEvent: (HomeEvent) -> Unit,
    notificationAccessGranted: Boolean = true,
) {
    val app = options.app
    var explanationShown by rememberSaveable(app.id) { mutableStateOf(false) }
    var cardDismissed by rememberSaveable(app.id) { mutableStateOf(false) }
    val context = LocalContext.current
    val notice = options.notice?.toPopupNotice()
    val state = remember(options.content, thumbSide, notice) {
        AppPopupUiState(PopupPage.App(options.content), thumbSide.toSheetSide(), notice = notice)
    }
    AppPopupScreen(
        state = state,
        onEvent = { event -> event.toHomeEvent(app)?.let(onEvent) },
        notifications = if (notificationAccessGranted || cardDismissed) {
            null
        } else {
            {
                // Until the Row popup lands, the sheet is where an app's notifications are asked for: the user opened
                // it, so the access card never appears on Home by itself (notifications spec rule 2).
                if (explanationShown) {
                    NotificationAccessExplanation(
                        onContinue = { context.openNotificationAccessSettings() },
                        onOpenAccess = { context.openNotificationAccessSettings() },
                        onOpenAppInfo = { context.openAppInfoSettings() },
                        onNotNow = {
                            explanationShown = false
                            cardDismissed = true
                        },
                    )
                } else {
                    NotificationAccessCard(
                        onAllow = { explanationShown = true },
                        onNotNow = { cardDismissed = true },
                        modifier = Modifier.padding(horizontal = HomeTokens.RowEndMargin),
                    )
                }
            }
        },
        appIcon = {
            AppIcon(
                id = app.id,
                label = app.label,
                shape = AppIconShape.Circle,
                badge = if (app.profileKind == ProfileKind.Work) {
                    { ProfileBadge(painter = painterResource(DesignSystemR.drawable.designsystem_ic_work)) }
                } else {
                    null
                },
            )
        },
    )
}

@Composable
private fun OptionsNotice.toPopupNotice(): PopupNotice = when (this) {
    is OptionsNotice.VisibilityChanged -> PopupNotice.VisibilityChanged(level.toVisibility())
    OptionsNotice.ActionFailed -> PopupNotice.Failed(stringResource(R.string.home_options_action_failed))
}

private fun ThumbSide.toSheetSide() = when (this) {
    ThumbSide.Left -> SheetThumbSide.Left
    ThumbSide.Right -> SheetThumbSide.Right
}

@Preview
@Composable
private fun HomeAppSheetPreview() {
    val app = PreviewData.entry("Messages", "M")
    DastLauncherTheme {
        HomeAppSheet(
            options = AppOptions(
                app,
                content = app.toSheetContent(
                    isFavourite = false,
                    isHomeApp = true,
                    shortcuts = emptyList(),
                ),
            ),
            thumbSide = ThumbSide.Right,
            onEvent = {},
        )
    }
}

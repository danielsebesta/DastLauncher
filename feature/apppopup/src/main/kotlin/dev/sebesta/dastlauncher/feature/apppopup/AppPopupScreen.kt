package dev.sebesta.dastlauncher.feature.apppopup

import android.content.res.Configuration
import android.graphics.drawable.Drawable
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.model.ProfileKind
import dev.sebesta.dastlauncher.feature.apppopup.ui.AppSheetHost
import dev.sebesta.dastlauncher.feature.apppopup.ui.FolderSheetHost
import dev.sebesta.dastlauncher.feature.apppopup.ui.SheetEnvironment
import dev.sebesta.dastlauncher.feature.apppopup.ui.ShortcutSheetHost
import dev.sebesta.dastlauncher.feature.apppopup.ui.sampleAppState

@Composable
fun AppPopupScreen(
    state: AppPopupUiState,
    onEvent: (AppPopupEvent) -> Unit,
    modifier: Modifier = Modifier,
    visible: Boolean = true,
    onExit: () -> Unit = {},
    appIcon: (@Composable () -> Unit)? = null,
    shortcutIcon: (@Composable () -> Unit)? = null,
    memberIcon: (@Composable (FolderMember) -> Unit)? = null,
    appPicker: (@Composable (onDone: () -> Unit) -> Unit)? = null,
    memberSwipe: FolderMemberSwipe? = null,
    widget: (@Composable () -> Unit)? = null,
    folderWidget: (@Composable () -> Unit)? = null,
    notifications: (@Composable () -> Unit)? = null,
    loadIconPackPreview: (suspend (String) -> Drawable?)? = null,
    loadShortcutIcon: (suspend (shortcutId: String, sizePx: Int) -> ImageBitmap?)? = null,
) {
    val environment = SheetEnvironment(
        thumbSide = state.thumbSide,
        fold = state.fold,
        notice = state.notice,
        loadShortcutIcon = loadShortcutIcon,
    )
    Box(modifier) {
        SheetPage(
            state = state,
            environment = environment,
            visible = visible,
            onExit = onExit,
            onEvent = onEvent,
            appIcon = appIcon,
            shortcutIcon = shortcutIcon,
            memberIcon = memberIcon,
            appPicker = appPicker,
            memberSwipe = memberSwipe,
            widget = widget,
            folderWidget = folderWidget,
            notifications = notifications,
            loadIconPackPreview = loadIconPackPreview,
        )
    }
}

@Composable
private fun SheetPage(
    state: AppPopupUiState,
    environment: SheetEnvironment,
    visible: Boolean,
    onExit: () -> Unit,
    onEvent: (AppPopupEvent) -> Unit,
    appIcon: (@Composable () -> Unit)?,
    shortcutIcon: (@Composable () -> Unit)?,
    memberIcon: (@Composable (FolderMember) -> Unit)?,
    appPicker: (@Composable (onDone: () -> Unit) -> Unit)?,
    memberSwipe: FolderMemberSwipe?,
    widget: (@Composable () -> Unit)?,
    folderWidget: (@Composable () -> Unit)?,
    notifications: (@Composable () -> Unit)?,
    loadIconPackPreview: (suspend (String) -> Drawable?)?,
) {
    when (val page = state.page) {
        is PopupPage.App -> AppSheetHost(
            content = page.content,
            environment = environment,
            onDismiss = { onEvent(AppPopupEvent.Close) },
            onEvent = onEvent,
            icon = appIcon,
            widget = widget,
            notifications = notifications,
            loadIconPackPreview = loadIconPackPreview,
        )

        is PopupPage.Shortcut -> ShortcutSheetHost(
            content = page.content,
            environment = environment,
            onDismiss = { onEvent(AppPopupEvent.Close) },
            onEvent = onEvent,
            icon = shortcutIcon,
            loadIconPackPreview = loadIconPackPreview,
        )

        is PopupPage.Folder -> FolderStack(
            page = page,
            environment = environment,
            visible = visible,
            onExit = onExit,
            onEvent = onEvent,
            shortcutIcon = shortcutIcon,
            memberIcon = memberIcon,
            appPicker = appPicker,
            memberSwipe = memberSwipe,
            widget = widget,
            folderWidget = folderWidget,
            notifications = notifications,
            loadIconPackPreview = loadIconPackPreview,
        )
    }
}

@Composable
private fun FolderStack(
    page: PopupPage.Folder,
    environment: SheetEnvironment,
    visible: Boolean,
    onExit: () -> Unit,
    onEvent: (AppPopupEvent) -> Unit,
    shortcutIcon: (@Composable () -> Unit)?,
    memberIcon: (@Composable (FolderMember) -> Unit)?,
    appPicker: (@Composable (onDone: () -> Unit) -> Unit)?,
    memberSwipe: FolderMemberSwipe?,
    widget: (@Composable () -> Unit)?,
    folderWidget: (@Composable () -> Unit)?,
    notifications: (@Composable () -> Unit)?,
    loadIconPackPreview: (suspend (String) -> Drawable?)?,
) {
    val child = page.content.child
    FolderSheetHost(
        content = page.content,
        environment = environment.copy(notice = if (child == null) environment.notice else null),
        onDismiss = { onEvent(AppPopupEvent.Close) },
        onEvent = onEvent,
        visible = visible,
        onExit = onExit,
        widget = folderWidget,
        memberIcon = memberIcon,
        appPicker = appPicker,
        memberSwipe = memberSwipe,
    )
    when (child) {
        is MemberSheet.App -> AppSheetHost(
            content = child.content,
            environment = environment,
            onDismiss = { onEvent(AppPopupEvent.BackToFolder) },
            onEvent = onEvent,
            widget = widget,
            notifications = notifications,
            loadIconPackPreview = loadIconPackPreview,
        )

        is MemberSheet.Shortcut -> ShortcutSheetHost(
            content = child.content,
            environment = environment,
            onDismiss = { onEvent(AppPopupEvent.BackToFolder) },
            onEvent = onEvent,
            icon = shortcutIcon,
            loadIconPackPreview = loadIconPackPreview,
        )

        null -> Unit
    }
}

@Preview
@Composable
private fun AppPopupScreenPreview() {
    DastLauncherTheme {
        AppPopupScreen(state = sampleAppState(), onEvent = {})
    }
}

@Preview(name = "Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun AppPopupScreenDarkPreview() {
    DastLauncherTheme(darkTheme = true) {
        AppPopupScreen(state = sampleAppState(), onEvent = {})
    }
}

@Preview(name = "Large text", fontScale = 2f)
@Composable
private fun AppPopupScreenLargeTextPreview() {
    DastLauncherTheme {
        AppPopupScreen(state = sampleAppState(), onEvent = {})
    }
}

@Preview(name = "RTL", locale = "ar")
@Composable
private fun AppPopupScreenRtlPreview() {
    DastLauncherTheme {
        AppPopupScreen(state = sampleAppState(), onEvent = {})
    }
}

@Preview(name = "Shortcut")
@Composable
private fun ShortcutPopupPreview() {
    DastLauncherTheme {
        AppPopupScreen(
            state = AppPopupUiState(
                page = PopupPage.Shortcut(
                    ShortcutSheetContent(
                        shortcutId = "navigate",
                        shownName = "Navigate home",
                        systemLabel = "Navigate",
                        appName = "Maps",
                        appEntryId = "maps",
                        profile = ProfileKind.Work,
                    ),
                ),
            ),
            onEvent = {},
        )
    }
}

@Preview(name = "Folder")
@Composable
private fun FolderPopupPreview() {
    DastLauncherTheme {
        AppPopupScreen(
            state = AppPopupUiState(
                page = PopupPage.Folder(
                    FolderSheetContent(
                        folderId = "travel",
                        name = "Travel",
                        members = listOf(
                            FolderMember(
                                id = "maps",
                                name = "Maps",
                                kind = FolderMember.Kind.App,
                                profile = ProfileKind.Personal,
                                preview = "Leave in 10 minutes",
                            ),
                        ),
                    ),
                ),
            ),
            onEvent = {},
        )
    }
}

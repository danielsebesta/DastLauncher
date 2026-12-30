package dev.sebesta.dastlauncher.feature.apppopup.ui

import android.content.Context
import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.material3.Text
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.click
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipe
import androidx.compose.ui.test.swipeLeft
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.model.NoticeOptions
import dev.sebesta.dastlauncher.core.model.NoticeRule
import dev.sebesta.dastlauncher.core.model.NoticeRuleChange
import dev.sebesta.dastlauncher.core.model.NoticeSnooze
import dev.sebesta.dastlauncher.core.model.NotificationActionKind
import dev.sebesta.dastlauncher.core.model.ProfileKind
import dev.sebesta.dastlauncher.core.model.ThumbSide
import dev.sebesta.dastlauncher.feature.apppopup.AppPopupEvent
import dev.sebesta.dastlauncher.feature.apppopup.AppSheetContent
import dev.sebesta.dastlauncher.feature.apppopup.PopupNotice
import dev.sebesta.dastlauncher.feature.apppopup.PopupShortcut
import dev.sebesta.dastlauncher.feature.apppopup.R
import dev.sebesta.dastlauncher.feature.apppopup.ReplyStatus
import dev.sebesta.dastlauncher.feature.apppopup.RowAnchor
import dev.sebesta.dastlauncher.feature.apppopup.RowNotification
import dev.sebesta.dastlauncher.feature.apppopup.RowNotificationAction
import dev.sebesta.dastlauncher.feature.apppopup.RowNotificationReply
import dev.sebesta.dastlauncher.feature.apppopup.RowPopup
import dev.sebesta.dastlauncher.feature.apppopup.RowPopupUiState
import dev.sebesta.dastlauncher.feature.apppopup.logic.PopupMetrics
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import dev.sebesta.dastlauncher.core.ui.R as UiR

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w700dp-h900dp-mdpi")
class RowPopupTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val events = mutableListOf<AppPopupEvent>()
    private val context: Context = ApplicationProvider.getApplicationContext()

    private fun string(id: Int, vararg args: Any) = context.getString(id, *args)

    private fun card(
        key: String,
        clearable: Boolean = true,
        silent: Boolean = false,
        reply: RowNotificationReply? = null,
    ) = RowNotification(
        key = key,
        title = "Title $key",
        body = "Body $key",
        postedAtMillis = 0,
        clearable = clearable,
        silent = silent,
        actions = listOf(RowNotificationAction("act-$key", "Act $key")),
        reply = reply,
    )

    private fun content(
        profile: ProfileKind = ProfileKind.Personal,
        workPaused: Boolean = false,
        isHome: Boolean = true,
        shortcuts: List<PopupShortcut> = listOf(
            PopupShortcut(id = "navigate", shortLabel = "Navigate", longLabel = "", rank = 0, manifest = true),
        ),
    ) = AppSheetContent(
        entryId = "maps",
        shownName = "Maps",
        systemLabel = "Maps",
        profile = profile,
        workPaused = workPaused,
        isHome = isHome,
        hasWidget = true,
        shortcuts = shortcuts,
    )

    private fun state(
        content: AppSheetContent = content(),
        notifications: List<RowNotification> = listOf(card("a")),
        anchor: RowAnchor = RowAnchor(0, 300, 700, 380),
        thumbSide: ThumbSide = ThumbSide.Right,
    ) = RowPopupUiState(content, anchor, notifications, thumbSide)

    private var shown: MutableState<RowPopupUiState>? = null

    private fun show(state: RowPopupUiState, reducedMotion: Boolean = false) {
        val holder = shown
        if (holder != null) {
            holder.value = state
        } else {
            val created = mutableStateOf(state)
            shown = created
            compose.setContent {
                DastLauncherTheme(reducedMotion = reducedMotion) {
                    Box {
                        RowPopup(
                            state = created.value,
                            onEvent = { events += it },
                            widget = { Text(WIDGET) },
                            nowMillis = { 0 },
                        )
                    }
                }
            }
        }
        compose.waitForIdle()
    }

    private fun draftText() =
        compose.onNode(hasSetTextAction()).fetchSemanticsNode().config[SemanticsProperties.EditableText].text

    private fun top(text: String) = compose.onNodeWithText(text).fetchSemanticsNode().positionInRoot.y

    private fun pane() = compose.onNode(SemanticsMatcher.keyIsDefined(SemanticsProperties.PaneTitle))
        .fetchSemanticsNode().boundsInRoot

    @Test
    fun blocksComeInTheSpecsOrderWithMoreOptionsLast() {
        show(state())

        val order = listOf(
            top("Maps"),
            top(WIDGET),
            top(string(R.string.apppopup_heading_notifications)),
            top("Title a"),
            top(string(R.string.apppopup_heading_shortcuts)),
            top("Navigate"),
            top(string(R.string.apppopup_more_options)),
        )
        assertEquals(order.sorted(), order)
        compose.onNodeWithText(string(R.string.apppopup_heading_actions)).assertDoesNotExist()
    }

    @Test
    fun theAccessPromptOffersAllowAndNotNow() {
        show(state(content = content().copy(notificationAccessOff = true), notifications = emptyList()))

        compose.onNodeWithText(string(R.string.apppopup_notification_access)).assertIsDisplayed()
        compose.onNodeWithText(string(R.string.apppopup_notification_access_allow)).performClick()
        compose.onNodeWithText(string(R.string.apppopup_notification_access_not_now)).performClick()

        assertEquals(listOf(AppPopupEvent.AllowNotificationAccess, AppPopupEvent.DismissNotificationAccess), events)
    }

    @Test
    fun theCardIsAnnouncedAsAPaneNamedAfterTheApp() {
        show(state())

        val title = compose.onNode(SemanticsMatcher.keyIsDefined(SemanticsProperties.PaneTitle))
            .fetchSemanticsNode().config[SemanticsProperties.PaneTitle]
        assertEquals(string(R.string.apppopup_row_popup_title, "Maps"), title)
    }

    @Test
    fun tappingTheHeaderLaunchesTheApp() {
        show(state())

        compose.onNodeWithText("Maps").performClick()

        assertEquals(listOf(AppPopupEvent.LaunchApp("maps")), events)
    }

    @Test
    fun tappingAShortcutStartsIt() {
        show(state())

        compose.onNodeWithText("Navigate").performClick()

        assertEquals(listOf(AppPopupEvent.LaunchShortcut("navigate")), events)
    }

    @Test
    fun moreOptionsReportsItself() {
        show(state())

        compose.onNodeWithText(string(R.string.apppopup_more_options)).performClick()

        assertEquals(listOf(AppPopupEvent.MoreOptions), events)
    }

    @Test
    fun snoozeTargetsOnlyTheSelectedNotification() {
        val options = NoticeOptions("maps", "Maps", "news", "News")
        show(state(notifications = listOf(card("a").copy(options = options))))

        compose.onNodeWithContentDescription(string(UiR.string.ui_rules_title)).performScrollTo().performClick()
        compose.onNodeWithText(string(UiR.string.ui_snooze)).performScrollTo().performClick()
        compose.onNodeWithText(string(UiR.string.ui_snooze_short)).performScrollTo().performClick()

        assertEquals(listOf(AppPopupEvent.Snooze("a", NoticeSnooze.QuarterHour)), events)
    }

    @Test
    fun theMenuCanKeepAnEntireAppInTheShade() {
        val options = NoticeOptions("maps", "Maps", "news", "News", collectionEnabled = true)
        show(state(notifications = listOf(card("a").copy(options = options))))

        compose.onNodeWithContentDescription(string(UiR.string.ui_rules_title)).performScrollTo().performClick()
        compose.onNodeWithText(string(UiR.string.ui_rules_whole_app)).performClick()
        compose.onNodeWithText(string(UiR.string.ui_rules_normal)).performScrollTo().performClick()

        val change = NoticeRuleChange(options, NoticeRule.Normal, wholeApp = true)
        assertEquals(listOf(AppPopupEvent.RuleChanged(change)), events)
    }

    @Test
    fun aCardOpensAndRunsItsOwnAction() {
        show(state())

        compose.onNodeWithText("Title a").performClick()
        compose.onNodeWithText("Act a").performClick()

        assertEquals(
            listOf(
                AppPopupEvent.OpenNotification("a"),
                AppPopupEvent.NotificationAction("a", "act-a"),
            ),
            events,
        )
    }

    @Test
    fun swipingAClearableCardUsesTheSameUndoWindow() {
        show(state())
        compose.mainClock.autoAdvance = false

        compose.onNodeWithTag("notification-a").performTouchInput { swipeLeft() }
        compose.mainClock.advanceTimeByFrame()

        compose.onNodeWithText(string(R.string.apppopup_undo)).assertIsDisplayed()
        assertTrue(events.none { it is AppPopupEvent.DismissNotification })
        compose.onNodeWithText(string(R.string.apppopup_undo)).performTouchInput { click() }
        compose.mainClock.advanceTimeByFrame()
        compose.onNodeWithText("Title a").assertIsDisplayed()
    }

    @Test
    fun aSwipedCardGivesWayToOneUndoRowAndKeepsItsDraft() {
        show(state(notifications = listOf(card("a", reply = RowNotificationReply("reply-a", "Reply")))))
        compose.onNodeWithText(string(R.string.apppopup_reply)).performClick()
        compose.onNode(hasSetTextAction()).performTextInput(SENTINEL_REPLY_TEXT)
        compose.mainClock.autoAdvance = false

        compose.onNodeWithTag("notification-a").performTouchInput { swipeLeft() }
        compose.mainClock.advanceTimeBy(600)

        compose.onNodeWithTag("notification-a").assertDoesNotExist()
        compose.onNodeWithText(string(R.string.apppopup_undo)).performClick()
        compose.mainClock.autoAdvance = true
        compose.waitForIdle()
        assertEquals(SENTINEL_REPLY_TEXT, draftText())
    }

    @Test
    fun swipingANonClearableCardStaysAndExplains() {
        show(state(notifications = listOf(card("a", clearable = false))))
        compose.mainClock.autoAdvance = false

        compose.onNodeWithTag("notification-a").performTouchInput { swipeLeft() }
        compose.mainClock.advanceTimeByFrame()

        compose.onNodeWithText(string(R.string.apppopup_cant_dismiss)).assertIsDisplayed()
        compose.onNodeWithText("Title a").assertIsDisplayed()
        assertTrue(events.isEmpty())

        compose.mainClock.advanceTimeBy(5_000)
        compose.onNodeWithText(string(R.string.apppopup_cant_dismiss)).assertDoesNotExist()
    }

    @Test
    fun aCardWithoutAReplyActionOffersNoReply() {
        show(state())

        compose.onNodeWithText(string(R.string.apppopup_reply)).assertDoesNotExist()
        compose.onNodeWithContentDescription(string(R.string.apppopup_send_reply)).assertDoesNotExist()
    }

    @Test
    fun replyOpensAFieldAndSendReportsTheTypedText() {
        show(state(notifications = listOf(card("a", reply = RowNotificationReply("reply-a", "Reply")))))

        compose.onNodeWithText(string(R.string.apppopup_reply)).performClick()
        compose.onNode(hasSetTextAction()).performTextInput(SENTINEL_REPLY_TEXT)
        compose.onNodeWithContentDescription(string(R.string.apppopup_send_reply)).performClick()

        assertEquals(listOf(AppPopupEvent.ReplyNotification("a", "reply-a", SENTINEL_REPLY_TEXT)), events)
        assertFalse(events.single().toString().contains(SENTINEL_REPLY_TEXT))
    }

    @Test
    fun quickReplyChipsSendTheChoiceAtOnce() {
        show(
            state(
                notifications = listOf(
                    card(
                        "a",
                        reply = RowNotificationReply(
                            "reply-a",
                            "Reply",
                            choices = listOf("On my way", "Be right there"),
                        ),
                    ),
                ),
            ),
        )

        compose.onNodeWithText(string(R.string.apppopup_reply)).assertIsDisplayed()
        compose.onNodeWithText("On my way").performClick()

        assertEquals(listOf(AppPopupEvent.ReplyNotification("a", "reply-a", "On my way")), events)
        assertFalse(events.single().toString().contains("On my way"))
    }

    @Test
    fun aSendingReplyShowsSendingInsteadOfTheField() {
        val base = state(notifications = listOf(card("a", reply = RowNotificationReply("reply-a", "Reply"))))
        show(base.copy(content = base.content.copy(replies = mapOf("a" to ReplyStatus.Sending))))

        compose.onNodeWithText(string(R.string.apppopup_sending_reply)).assertIsDisplayed()
        compose.onNode(hasSetTextAction()).assertDoesNotExist()
        compose.onNodeWithContentDescription(string(R.string.apppopup_send_reply)).assertDoesNotExist()
    }

    @Test
    fun aSentReplySaysSoClearsTheDraftAndClosesTheField() {
        val base = state(notifications = listOf(card("a", reply = RowNotificationReply("reply-a", "Reply"))))
        show(base)
        compose.onNodeWithText(string(R.string.apppopup_reply)).performClick()
        compose.onNode(hasSetTextAction()).performTextInput(SENTINEL_REPLY_TEXT)
        compose.onNodeWithContentDescription(string(R.string.apppopup_send_reply)).performClick()
        assertEquals(1, events.size)

        show(base.copy(content = base.content.copy(replies = mapOf("a" to ReplyStatus.Sending))))
        compose.onNodeWithText(string(R.string.apppopup_sending_reply)).assertIsDisplayed()

        show(base.copy(content = base.content.copy(replies = mapOf("a" to ReplyStatus.Sent))))
        compose.onNodeWithText(string(R.string.apppopup_reply_sent)).assertIsDisplayed()

        show(base)
        compose.onNode(hasSetTextAction()).assertDoesNotExist()
        compose.onNodeWithText(string(R.string.apppopup_reply)).performClick()
        assertEquals("", draftText())
    }

    @Test
    fun aDraftFollowsItsNotificationBeyondTheFiveCardLimit() {
        val reply = RowNotificationReply("reply-fifth", "Reply")
        val cards = (1..4).map { card("n$it") } + card("fifth", reply = reply)
        show(state(notifications = cards))
        compose.onNodeWithText(string(R.string.apppopup_reply)).performSemanticsAction(SemanticsActions.OnClick)
        compose.onNode(hasSetTextAction()).performTextInput(SENTINEL_REPLY_TEXT)

        show(state(notifications = listOf(card("new")) + cards))
        compose.onNodeWithText("Title fifth").assertDoesNotExist()
        compose.onNode(hasSetTextAction()).assertDoesNotExist()
        compose.onNodeWithText(string(R.string.apppopup_show_all, 6)).performSemanticsAction(SemanticsActions.OnClick)

        assertEquals(SENTINEL_REPLY_TEXT, draftText())
        compose.onNodeWithContentDescription(string(R.string.apppopup_send_reply))
            .performSemanticsAction(SemanticsActions.OnClick)
        assertEquals(listOf(AppPopupEvent.ReplyNotification("fifth", "reply-fifth", SENTINEL_REPLY_TEXT)), events)
    }

    @Test
    fun removingANotificationDiscardsItsDraftEvenWhenTheKeyIsReused() {
        val chat = card("chat", reply = RowNotificationReply("reply", "Reply"))
        val other = card("other")
        val both = state(notifications = listOf(chat, other))
        show(both)
        compose.onNodeWithText(string(R.string.apppopup_reply)).performClick()
        compose.onNode(hasSetTextAction()).performTextInput(SENTINEL_REPLY_TEXT)

        show(state(notifications = listOf(other)))
        compose.onNodeWithText("Title chat").assertDoesNotExist()
        show(both)
        compose.onNode(hasSetTextAction()).assertDoesNotExist()
        compose.onNodeWithText(string(R.string.apppopup_reply)).performClick()
        assertEquals("", draftText())
    }

    @Test
    fun theDraftSurvivesANewMessageInTheSameChat() {
        val reply = RowNotificationReply("reply-a", "Reply")
        show(state(notifications = listOf(card("a", reply = reply))))
        compose.onNodeWithText(string(R.string.apppopup_reply)).performClick()
        compose.onNode(hasSetTextAction()).performTextInput(SENTINEL_REPLY_TEXT)

        show(state(notifications = listOf(card("b"), card("a", reply = reply.copy(id = "2")).copy(body = "Newer"))))

        assertEquals(SENTINEL_REPLY_TEXT, draftText())
    }

    @Test
    fun aChoiceTheAppWantsEditedOpensTheFieldInsteadOfSending() {
        val reply = RowNotificationReply("reply-a", "Reply", choices = listOf("On my way"), editChoices = true)
        show(state(notifications = listOf(card("a", reply = reply))))

        compose.onNodeWithText("On my way").performClick()

        assertEquals("On my way", draftText())
        assertTrue(events.isEmpty())
    }

    @Test
    fun aReplyWithoutFreeTextOffersOnlyItsChoices() {
        val reply = RowNotificationReply("reply-a", "React", choices = listOf("👍"), freeForm = false)
        show(state(notifications = listOf(card("a", reply = reply))))

        compose.onNodeWithText(string(R.string.apppopup_reply)).assertDoesNotExist()
        compose.onNodeWithText("👍").performClick()

        assertEquals(listOf(AppPopupEvent.ReplyNotification("a", "reply-a", "👍")), events)
    }

    @Test
    fun anActionShowsItsTickOnlyOnceItRanAndIgnoresTapsUntilThen() {
        val like = RowNotificationAction("0", "Like", NotificationActionKind.ThumbsUp)
        val base = state(notifications = listOf(card("a").copy(actions = listOf(like))))
        show(base)
        compose.onNodeWithText("Like").performClick()
        assertEquals(1, events.size)

        show(base.copy(content = base.content.copy(performed = mapOf("a" to "0"))))
        compose.onNodeWithText("Like").performClick()

        assertEquals(listOf(AppPopupEvent.NotificationAction("a", "0")), events)
    }

    @Test
    fun thePopupClosesWhenItsLastCardLeftAndNothingElseIsInIt() {
        val base = state(notifications = listOf(card("a")))
        val bare = base.copy(content = base.content.copy(shortcuts = emptyList(), hasWidget = false))
        show(bare)

        show(bare.copy(notifications = emptyList(), outOfNotifications = true))
        compose.waitForIdle()

        assertEquals(listOf<AppPopupEvent>(AppPopupEvent.Close), events)
    }

    @Test
    fun thePopupStaysWithItsShortcutsWhenTheLastCardLeft() {
        val base = state(notifications = listOf(card("a")))
        show(base)

        show(base.copy(notifications = emptyList(), outOfNotifications = true))
        compose.waitForIdle()

        assertTrue(events.isEmpty())
    }

    @Test
    fun aSavedDraftKeepsTheQuickRepliesAway() {
        val reply = RowNotificationReply("reply-a", "Reply", choices = listOf("On my way"))
        show(state(notifications = listOf(card("a", reply = reply))))
        compose.onNodeWithText(string(R.string.apppopup_reply)).performClick()
        compose.onNode(hasSetTextAction()).performTextInput(SENTINEL_REPLY_TEXT)
        compose.activityRule.scenario.onActivity { it.onBackPressedDispatcher.onBackPressed() }
        compose.waitForIdle()

        compose.onNode(hasSetTextAction()).assertDoesNotExist()
        compose.onNodeWithText("On my way").assertDoesNotExist()
    }

    @Test
    fun aCardTheAppTookAwayLeavesNoEmptyCardBehind() {
        show(state(notifications = listOf(card("a"), card("b"))))

        show(state(notifications = listOf(card("b"))))

        compose.onNodeWithTag("notification-a").assertDoesNotExist()
        compose.onNodeWithTag("notification-b").assertIsDisplayed()
    }

    @Test
    fun aFailedReplyKeepsTheDraftInTheField() {
        val base = state(notifications = listOf(card("a", reply = RowNotificationReply("reply-a", "Reply"))))
        show(base)
        compose.onNodeWithText(string(R.string.apppopup_reply)).performClick()
        compose.onNode(hasSetTextAction()).performTextInput(SENTINEL_REPLY_TEXT)
        compose.onNodeWithContentDescription(string(R.string.apppopup_send_reply)).performClick()

        show(base.copy(content = base.content.copy(replies = mapOf("a" to ReplyStatus.Sending))))
        val failed = base.content.copy(replies = mapOf("a" to ReplyStatus.Failed))
        show(base.copy(content = failed, notice = PopupNotice.ReplyFailed))

        assertEquals(SENTINEL_REPLY_TEXT, draftText())
    }

    @Test
    fun thePinButtonPinsTheShortcut() {
        show(state())

        compose.onNodeWithContentDescription(string(R.string.apppopup_add_favourite)).performClick()

        assertEquals(listOf(AppPopupEvent.PinShortcut("navigate", pinned = true)), events)
    }

    @Test
    fun longPressingAShortcutRowPinsItToo() {
        show(state())

        compose.onNodeWithText("Navigate").performTouchInput { longClick() }

        assertEquals(listOf(AppPopupEvent.PinShortcut("navigate", pinned = true)), events)
    }

    @Test
    fun sendStaysDisabledWhileTheReplyFieldIsBlank() {
        show(state(notifications = listOf(card("a", reply = RowNotificationReply("reply-a", "")))))

        compose.onNodeWithText(string(R.string.apppopup_reply)).performClick()

        compose.onNodeWithContentDescription(string(R.string.apppopup_send_reply))
            .assertIsNotEnabled()
        assertTrue(events.isEmpty())
    }

    @Test
    fun aClearableCardIsDismissedByItsAccessibilityAction() {
        show(state(notifications = listOf(card("a"))))

        val action = dismissActions("Title a").single()
        compose.runOnIdle { action.action() }
        compose.waitForIdle()
        compose.mainClock.advanceTimeBy(PopupMetrics.DISMISS_UNDO_MILLIS + 1)
        compose.waitForIdle()

        assertEquals(listOf(AppPopupEvent.DismissNotification("a")), events)
    }

    @Test
    fun aNonClearableCardOffersNoDismissAction() {
        show(state(notifications = listOf(card("a", clearable = false))))

        assertTrue(dismissActions("Title a").isEmpty())
    }

    private fun dismissActions(title: String): List<CustomAccessibilityAction> {
        val label = string(R.string.apppopup_dismiss_notification)
        return compose.onNodeWithText(title).fetchSemanticsNode().config
            .getOrNull(SemanticsActions.CustomActions).orEmpty()
            .filter { it.label == label }
    }

    @Test
    fun clearAllClearsOnlyTheClearableCards() {
        show(state(notifications = listOf(card("a"), card("b"), card("c", clearable = false))))

        compose.onNodeWithText(string(R.string.apppopup_clear_all)).performScrollTo().performClick()

        assertEquals(listOf(AppPopupEvent.ClearNotifications(listOf("a", "b"))), events)
    }

    @Test
    fun aSingleClearableCardCanBeClearedWithoutAGesture() {
        show(state(notifications = listOf(card("a"))))

        compose.onNodeWithText(string(R.string.apppopup_clear_all)).performScrollTo().performClick()

        assertEquals(listOf(AppPopupEvent.ClearNotifications(listOf("a"))), events)
    }

    @Test
    fun cardsThatCannotBeClearedOfferNoClearAll() {
        show(state(notifications = listOf(card("a", clearable = false))))

        compose.onNodeWithText(string(R.string.apppopup_clear_all)).assertDoesNotExist()
    }

    @Test
    fun fiveCardsShowAndTheRestWaitBehindShowAll() {
        val cards = (1..7).map { card("n$it") }
        show(state(notifications = cards))

        compose.onNodeWithText("Title n5").assertExists()
        compose.onNodeWithText("Title n6").assertDoesNotExist()

        compose.onNodeWithText(string(R.string.apppopup_show_all, 7)).performScrollTo().performClick()

        compose.onNodeWithText("Title n7").assertExists()
    }

    @Test
    fun silentCardsComeLastUnderTheirOwnHeading() {
        show(state(notifications = listOf(card("quiet", silent = true), card("loud"))))

        assertTrue(top("Title loud") < top(string(R.string.apppopup_heading_silent)))
        assertTrue(top(string(R.string.apppopup_heading_silent)) < top("Title quiet"))
    }

    @Test
    fun noNotificationsLeavesOutTheNotificationsSectionAndItsEmptyLine() {
        show(state(notifications = emptyList()))

        compose.onNodeWithText(string(R.string.apppopup_heading_notifications)).assertDoesNotExist()
        compose.onNodeWithText("Navigate").assertIsDisplayed()
        compose.onNodeWithText(string(R.string.apppopup_nothing_to_show)).assertDoesNotExist()
        assertTrue(top(string(R.string.apppopup_heading_shortcuts)) < top("Navigate"))
    }

    @Test
    fun noShortcutsLeavesOutTheShortcutsHeading() {
        show(state(content = content(shortcuts = emptyList())))

        compose.onNodeWithText(string(R.string.apppopup_heading_shortcuts)).assertDoesNotExist()
        compose.onNodeWithText("Title a").assertIsDisplayed()
        compose.onNodeWithText(string(R.string.apppopup_nothing_to_show)).assertDoesNotExist()
    }

    @Test
    fun anAppWithNeitherKeepsOnlyTheHeaderTheNothingLineAndMoreOptions() {
        show(state(content = content(shortcuts = emptyList()).copy(hasWidget = false), notifications = emptyList()))

        compose.onNodeWithText(string(R.string.apppopup_heading_notifications)).assertDoesNotExist()
        compose.onNodeWithText(string(R.string.apppopup_heading_shortcuts)).assertDoesNotExist()
        compose.onNodeWithText(string(R.string.apppopup_nothing_to_show)).assertIsDisplayed()
        assertTrue(top(string(R.string.apppopup_nothing_to_show)) < top(string(R.string.apppopup_more_options)))
        assertTrue(pane().height < POPUP_COMPACT_HEIGHT_PX)
    }

    @Test
    fun pausedWorkShowsTheStateLineAndHidesTheBlocksItMakesUnavailable() {
        show(state(content = content(workPaused = true)))

        compose.onNodeWithText(string(R.string.apppopup_work_paused)).assertIsDisplayed()
        compose.onNodeWithText("Navigate").assertDoesNotExist()
        compose.onNodeWithText("Title a").assertDoesNotExist()
        compose.onNodeWithText(WIDGET).assertDoesNotExist()
        compose.onNodeWithText(string(R.string.apppopup_nothing_to_show)).assertDoesNotExist()
        compose.onNodeWithText(string(R.string.apppopup_more_options)).assertIsDisplayed()

        compose.onNodeWithText(string(R.string.apppopup_turn_on)).performClick()
        assertEquals(listOf(AppPopupEvent.TurnOnWork), events)
    }

    @Test
    fun withoutTheHomeRoleTheShortcutBlockIsTheHomeRoleLine() {
        show(state(content = content(isHome = false)))

        compose.onNodeWithText("Navigate").assertDoesNotExist()
        compose.onNodeWithText(string(R.string.apppopup_set_as_home)).performClick()
        assertEquals(listOf(AppPopupEvent.SetAsHome), events)
    }

    @Test
    fun aPrivateAppsPopupHasNoWidgetAndNoPinButtons() {
        show(state(content = content(profile = ProfileKind.Private)))

        compose.onNodeWithText(WIDGET).assertDoesNotExist()
        compose.onNodeWithContentDescription(string(R.string.apppopup_add_favourite)).assertDoesNotExist()
        compose.onNodeWithText("Navigate").assertIsDisplayed()
        compose.onNodeWithText("Title a").assertIsDisplayed()
    }

    @Test
    fun aTapOutsideTheCardClosesIt() {
        show(state())

        compose.onRoot().performTouchInput { click(Offset(5f, 5f)) }
        compose.waitForIdle()

        assertEquals(listOf(AppPopupEvent.Close), events)
    }

    @Test
    fun scrollingOutsideTheCardClosesItInsteadOfMovingHome() {
        show(state())

        compose.onRoot().performTouchInput { swipe(start = Offset(20f, 800f), end = Offset(20f, 500f)) }
        compose.waitForIdle()

        assertEquals(listOf(AppPopupEvent.Close), events)
    }

    @Test
    fun backClosesIt() {
        show(state())

        compose.runOnUiThread { compose.activity.onBackPressedDispatcher.onBackPressed() }
        compose.waitForIdle()

        assertEquals(listOf<AppPopupEvent>(AppPopupEvent.Close), events)
    }

    @Test
    fun closingReportsOnlyOnceEvenWhenAskedTwice() {
        show(state())

        compose.onRoot().performTouchInput { click(Offset(5f, 5f)) }
        compose.onRoot().performTouchInput { click(Offset(6f, 6f)) }
        compose.waitForIdle()

        assertEquals(1, events.count { it == AppPopupEvent.Close })
    }

    @Test
    fun withReducedMotionTheCardIsAtItsFinalPlaceAtOnce() {
        show(state(), reducedMotion = true)

        compose.onNodeWithText("Maps").assertIsDisplayed()
        assertEquals(300f, pane().top, 0.5f)
    }

    @Test
    fun theCardGrowsDownFromTheRowCentredAndAtMost360dpWide() {
        show(state(anchor = RowAnchor(0, 300, 700, 380)))

        val bounds = pane()
        assertEquals(300f, bounds.top, 0.5f)
        assertEquals(360f, bounds.width, 0.5f)
        assertEquals(170f, bounds.left, 0.5f)
        assertEquals(170f, 700f - bounds.right, 0.5f)
    }

    @Test
    fun theThumbSideDoesNotPushTheCardToAnEdge() {
        show(state(thumbSide = ThumbSide.Left))

        assertEquals(170f, pane().left, 0.5f)
    }

    @Test
    @Config(qualifiers = "w360dp-h640dp-mdpi")
    fun onAPhoneTheCardKeeps24dpOnBothSidesAndNothingPeeksOut() {
        show(state(anchor = RowAnchor(0, 200, 360, 264)))

        val bounds = pane()
        assertEquals(24f, bounds.left, 0.5f)
        assertEquals(24f, 360f - bounds.right, 0.5f)
        assertEquals(312f, bounds.width, 0.5f)
    }

    @Test
    fun aRowAtTheVeryBottomKeepsTheCardClearOfTheWindowEdge() {
        show(state(anchor = RowAnchor(0, 840, 700, 900)))

        assertTrue(pane().bottom <= 900f - 16f + 0.5f)
    }

    @Test
    fun moreOptionsIsAFooterButtonAtLeast48dpTallBelowTheShortcuts() {
        show(state())

        compose.onNode(hasText(string(R.string.apppopup_more_options)) and hasClickAction())
            .assertIsDisplayed()
            .assertHeightIsAtLeast(48.dp)
        assertTrue(top("Navigate") < top(string(R.string.apppopup_more_options)))
    }

    @Test
    fun aRowNearTheBottomOpensTheCardUpward() {
        show(state(anchor = RowAnchor(0, 800, 700, 880)))

        val bounds = pane()
        assertEquals(880f, bounds.bottom, 0.5f)
        assertTrue(bounds.top < 800f)
    }

    @Test
    fun theCardNeverExceedsSixtyPercentOfTheWindowHeight() {
        show(state(notifications = (1..5).map { card("n$it") }))

        assertTrue(pane().height <= 900f * 0.6f + 0.5f)
    }

    @Test
    @Config(qualifiers = "w640dp-h360dp-mdpi")
    fun onALandscapePhoneTheCardStaysCentredAndUsesTheComfortableHeightInsideTheSafeArea() {
        show(
            state(
                notifications = (1..5).map { card("n$it") },
                anchor = RowAnchor(0, 100, 640, 160),
            ),
        )

        val bounds = pane()
        assertEquals(360f, bounds.width, 0.5f)
        assertEquals(140f, bounds.left, 0.5f)
        assertEquals(140f, 640f - bounds.right, 0.5f)
        assertEquals(280f, bounds.height, 0.5f)
        assertTrue(bounds.bottom <= 360f - 16f + 0.5f)
    }

    private companion object {
        const val WIDGET = "Widget"
        const val POPUP_COMPACT_HEIGHT_PX = 300f
        const val SENTINEL_REPLY_TEXT = "sentinel-reply-text-3b9c"
    }
}

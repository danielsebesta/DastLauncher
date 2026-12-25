package dev.sebesta.dastlauncher.data.backup

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BackupWidgetRestoreTest {
    private val maps = AppReference("com.example.maps", "Main", ProfileKind.PERSONAL)

    private fun widget(provider: String, page: Int, profile: ProfileKind = ProfileKind.PERSONAL) = WidgetPlacement(
        providerPackage = provider,
        providerClass = "$provider.Widget",
        profileKind = profile,
        layout = WidgetLayout(
            surface = WidgetSurface.HOME_INLINE,
            stackId = "stack",
            stackOrder = page,
            heightDp = 144,
            savedLabel = provider,
        ),
    )

    @Test
    fun aWidgetOfAnAppWithoutALauncherIconStaysInItsStack() {
        val widgets = listOf(widget("com.example.maps", page = 0), widget("com.example.screentime", page = 1))

        val plan = requirePlan(plan(document(widgets = widgets), installed(maps)))

        assertEquals(widgets, plan.extras.widgets)
        assertTrue(plan.skipped.isEmpty())
        assertEquals(0, plan.counts.missingApps)
    }

    @Test
    fun aWidgetOfAMissingWorkProfileIsSkippedAndReported() {
        val work = widget("com.example.mail", page = 0, profile = ProfileKind.WORK)

        val plan = requirePlan(plan(document(widgets = listOf(work)), installed(maps)))

        assertEquals(emptyList<WidgetPlacement>(), plan.extras.widgets)
        assertEquals(
            listOf(SkippedItem(BackupSection.WIDGETS, SkipReason.MISSING_WORK_PROFILE, "com.example.mail")),
            plan.skipped,
        )
    }
}

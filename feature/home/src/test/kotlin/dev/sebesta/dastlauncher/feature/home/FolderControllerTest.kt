package dev.sebesta.dastlauncher.feature.home

import dev.sebesta.dastlauncher.core.model.ProfileKind
import dev.sebesta.dastlauncher.data.apps.ResolvedShortcut
import dev.sebesta.dastlauncher.data.library.FolderMember
import dev.sebesta.dastlauncher.data.library.ShortcutKey
import dev.sebesta.dastlauncher.feature.home.data.FakeHomeFolderSource
import dev.sebesta.dastlauncher.feature.home.data.FakeHomeLibrarySource
import dev.sebesta.dastlauncher.feature.home.data.PreviewData
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test
import dev.sebesta.dastlauncher.data.library.ProfileKind as LibraryProfile

@OptIn(ExperimentalCoroutinesApi::class)
class FolderControllerTest {
    private val source = FakeHomeFolderSource(FakeHomeLibrarySource())
    private val maps = PreviewData.apps.first { it.label == "Maps" }
    private val music = PreviewData.apps.first { it.label == "Music" }
    private val key = ShortcutKey("com.example.maps", "home", LibraryProfile.Personal)
    private val shortcut = HomeFolderMember.Shortcut(
        HomeShortcut(
            key = key,
            label = "Navigate home",
            systemLabel = "Navigate home",
            ownerLabel = "Maps",
            ownerEntry = maps,
            profileKind = ProfileKind.Personal,
            isListed = false,
            state = ResolvedShortcut.State.Ready,
        ),
    )

    @Test
    fun anAppAndAShortcutTakeEachOthersPlace() = runTest {
        val controller = FolderController(source, backgroundScope, onGone = {})
        source.createFolder("Travel", maps)
        source.addMember(1L, key)
        source.addMember(1L, music)
        val (first, second, third) = source.stored.value.single().members

        controller.move(1L, HomeFolderMember.App(maps), onto = shortcut)
        runCurrent()
        assertEquals(listOf(second, first, third), source.stored.value.single().members)
        assertEquals(FolderMember.Shortcut(key), second)

        controller.move(1L, shortcut, onto = HomeFolderMember.App(music))
        runCurrent()
        assertEquals(listOf(first, third, second), source.stored.value.single().members)
    }
}

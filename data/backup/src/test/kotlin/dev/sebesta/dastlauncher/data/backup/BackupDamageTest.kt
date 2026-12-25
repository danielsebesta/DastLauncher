package dev.sebesta.dastlauncher.data.backup

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class BackupDamageTest {
    @Test
    fun randomDamageNeverCrashesAndEitherRefusesOrPlans() {
        val original = fixture()
        val random = Random(SEED)
        repeat(ROUNDS) { round ->
            val damaged = damage(original, random)
            val outcome = runCatching { readAndPlan(damaged) }

            assertTrue("round $round threw ${outcome.exceptionOrNull()}", outcome.isSuccess)
        }
    }

    @Test
    fun emptyAndForeignFilesAreRefusedBeforeAnythingIsRead() {
        val foreign = listOf(
            ByteArray(0),
            "   ".encodeToByteArray(),
            byteArrayOf(PNG_FIRST, 'P'.code.toByte(), 'N'.code.toByte(), 'G'.code.toByte(), 0x0D, 0x0A),
            """{"formatName":"another-app","formatVersion":1}""".encodeToByteArray(),
            "[1,2,3]".encodeToByteArray(),
            "null".encodeToByteArray(),
        )
        for (bytes in foreign) {
            assertTrue(bytes.decodeToString(), BackupCodec.parse(bytes) is BackupRefused)
        }
    }

    @Test
    fun aTruncatedFileIsRefusedWhole() {
        val original = fixture()
        for (cut in listOf(1, original.size / 4, original.size / 2, original.size - 2)) {
            assertTrue("cut at $cut", BackupCodec.parse(original.copyOf(cut)) is BackupRefused)
        }
    }

    @Test
    fun deepNestingIsRefusedWithoutOverflowingTheStack() {
        val deep = """{"formatName":"dastlauncher-backup","x":""" + "[".repeat(DEEP) + "]".repeat(DEEP) + "}"

        assertTrue(BackupCodec.parse(deep.encodeToByteArray()) is BackupRefused)
    }

    @Test
    fun hugeNumbersAndStringsFallBackOrAreSkipped() {
        val text = fixture().decodeToString()
            .replace("\"home_dim_percent\": 30", "\"home_dim_percent\": 99999999999999999999")
            .replace(""""label": "Post"""", """"label": "${"x".repeat(HUGE_LABEL)}"""")
            .replace("\"heightDp\": 160", "\"heightDp\": 2147483647")
        val plan = requireReadyPlan(text.encodeToByteArray())

        assertTrue(BackupSection.SETTINGS in plan.invalidSections)
        assertEquals(null, plan.applied.settings)
        assertTrue(checkNotNull(plan.applied.renames).all { it.label.length <= MAX_LABEL })
        assertTrue(checkNotNull(plan.extras.widgets).all { it.layout.heightDp in 0..MAX_WIDGET_HEIGHT })
    }

    @Test
    fun unknownFieldsAndEnumValuesDoNotStopTheRest() {
        val text = fixture().decodeToString()
            .replace(""""theme": "dark"""", """"theme": "sepia", "from_the_future": {"a": [1]}""")
            .replace(""""level": "never"""", """"level": "sometimes"""")
            .replace(""""surface": "home_inline"""", """"surface": "ceiling"""")
        val plan = requireReadyPlan(text.encodeToByteArray())

        assertEquals(SettingKey.THEME_SYSTEM, plan.applied.settings?.choices?.get(SettingKey.THEME))
        val untouched = requireReadyPlan(fixture())
        assertFalse(BackupSection.HIDDEN_APPS in plan.invalidSections)
        assertEquals(checkNotNull(untouched.applied.hiddenApps).size - 1, plan.applied.hiddenApps?.size)
        assertEquals(2, plan.applied.favourites?.size)
    }

    @Test
    fun missingSectionsAndDuplicatesAreHandled() {
        val text = fixture().decodeToString()
            .replace("\"renames\":", "\"renamed_away\":")
            .replace(
                "\"modes\": [",
                """"modes": [{"id": "work", "name": "Again", "favourites": [], "hidden": []},""",
            )
        val plan = requireReadyPlan(text.encodeToByteArray())

        assertEquals(setOf(BackupSection.RENAMES), plan.missingSections)
        assertEquals(null, plan.applied.renames)
        assertEquals(1, plan.applied.modes?.size)
    }

    @Test
    fun aNewerFormatIsReadAsFarAsItGoesAndSaysSo() {
        val text = fixture().decodeToString().replace("\"formatVersion\": 1", "\"formatVersion\": 7")
        val plan = requireReadyPlan(text.encodeToByteArray())

        assertTrue(plan.warnings.contains(BackupCodec.NEWER_VERSION_WARNING))
        assertEquals(SettingKey.THEME_DARK, plan.applied.settings?.choices?.get(SettingKey.THEME))
    }

    private fun readAndPlan(bytes: ByteArray) {
        val read = BackupCodec.parse(bytes)
        if (read is BackupReady) plan(read)
    }

    private fun requireReadyPlan(bytes: ByteArray): ImportPlan {
        val read = BackupCodec.parse(bytes)
        assertTrue("refused: $read", read is BackupReady)
        return requirePlan(plan(read as BackupReady))
    }

    private fun plan(ready: BackupReady): ImportOutcome = BackupCodec.planImport(
        ImportRequest(
            ready = ready,
            device = DeviceSnapshot(true, INSTALLED, setOf("com.example.icons"), workProfilePresent = true),
            currentSettings = BackupSettings(),
            currentWebSearch = ready.document.webSearch,
            currentLayout = BackupLayout(),
            currentUsage = emptyList(),
            selectedSections = BackupSection.entries.toSet(),
        ),
    )

    private fun damage(original: ByteArray, random: Random): ByteArray {
        val bytes = original.copyOf()
        return when (random.nextInt(DAMAGE_KINDS)) {
            0 -> bytes.copyOf(random.nextInt(bytes.size))
            1 -> bytes.also { it[random.nextInt(it.size)] = random.nextInt(BYTE_VALUES).toByte() }
            2 -> splice(bytes, random, ByteArray(0))
            3 -> splice(bytes, random, JUNK.random(random).encodeToByteArray())
            4 -> swapToken(bytes.decodeToString(), random).encodeToByteArray()
            else -> splice(bytes, random, bytes.copyOfRange(0, random.nextInt(bytes.size)))
        }
    }

    private fun splice(bytes: ByteArray, random: Random, insert: ByteArray): ByteArray {
        val start = random.nextInt(bytes.size)
        val end = (start + random.nextInt(SPLICE_LENGTH)).coerceAtMost(bytes.size)
        return bytes.copyOfRange(0, start) + insert + bytes.copyOfRange(end, bytes.size)
    }

    private fun swapToken(text: String, random: Random): String {
        val (from, to) = SWAPS.random(random)
        val positions = Regex(Regex.escape(from)).findAll(text).map { it.range.first }.toList()
        if (positions.isEmpty()) return text
        val at = positions.random(random)
        return text.substring(0, at) + to + text.substring(at + from.length)
    }

    private fun fixture(): ByteArray {
        val name = "releases/dastlauncher-backup-0.1.7.json"
        return checkNotNull(javaClass.classLoader.getResourceAsStream(name)).use { it.readBytes() }
    }

    private companion object {
        const val SEED = 20_261_224L
        const val ROUNDS = 1_500
        const val DAMAGE_KINDS = 6
        const val BYTE_VALUES = 256
        const val SPLICE_LENGTH = 64
        const val DEEP = 100_000
        const val HUGE_LABEL = 100_000
        const val MAX_LABEL = 200
        const val MAX_WIDGET_HEIGHT = 2_000
        const val PNG_FIRST: Byte = -119
        val JUNK = listOf("{", "}", "[", "]", ",", ":", "\"", "null", "1e999", "-0", "\\u0000", "true", "{\"a\":")
        val SWAPS = listOf(
            "true" to "\"true\"",
            "false" to "0",
            """"personal"""" to """"private"""",
            """"personal"""" to """"robot"""",
            ": 0" to ": -2147483649",
            ": [" to ": {",
            "\"compact\"" to "[]",
            """"order": 2""" to """"order": 2.5""",
        )
        val INSTALLED = installed(
            ref("com.example.mail", ".Inbox"),
            ref("com.example.camera"),
            ref("com.example.notes"),
            ref("com.example.work", profileKind = ProfileKind.WORK),
            ref("com.example.games"),
            ref("com.example.shop"),
        )
    }
}

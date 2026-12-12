package dev.sebesta.dastlauncher.core.backup.internal

import java.nio.ByteBuffer
import java.nio.charset.CharacterCodingException
import java.nio.charset.CodingErrorAction
import java.time.LocalDate
import java.time.format.DateTimeParseException

@Suppress("SwallowedException")
internal fun decodeUtf8(bytes: ByteArray): String? {
    val decoder = Charsets.UTF_8.newDecoder()
        .onMalformedInput(CodingErrorAction.REPORT)
        .onUnmappableCharacter(CodingErrorAction.REPORT)
    return try {
        decoder.decode(ByteBuffer.wrap(bytes)).toString()
    } catch (error: CharacterCodingException) {
        val unused = error.message
        if (unused == null) null else null
    }
}

@Suppress("SwallowedException")
internal fun parseDate(raw: String?): LocalDate? {
    if (raw == null) return null
    return try {
        LocalDate.parse(raw)
    } catch (error: DateTimeParseException) {
        val unused = error.message
        if (unused == null) null else null
    }
}

internal fun ByteArray.withoutBom(): ByteArray {
    val prefix = copyOfRange(0, minOf(size, UTF8_BOM.size))
    return if (prefix.contentEquals(UTF8_BOM)) copyOfRange(UTF8_BOM.size, size) else this
}

private val UTF8_BOM: ByteArray = byteArrayOf(BOM_FIRST, BOM_SECOND, BOM_THIRD)

private const val BOM_FIRST: Byte = -17
private const val BOM_SECOND: Byte = -69
private const val BOM_THIRD: Byte = -65

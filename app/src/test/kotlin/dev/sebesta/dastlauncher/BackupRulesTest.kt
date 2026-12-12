package dev.sebesta.dastlauncher

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.w3c.dom.Document
import org.w3c.dom.Element
import java.io.File
import javax.xml.parsers.DocumentBuilderFactory

/** Cloud backup and device transfer stay off and every domain stays excluded (settings rule 63, criterion 27). */
class BackupRulesTest {
    private val application: Element = parse("src/main/AndroidManifest.xml")
        .getElementsByTagName("application")
        .item(0) as Element

    @Test
    fun backupIsDisallowedInTheManifest() {
        assertEquals("false", application.getAttribute("android:allowBackup"))
        assertEquals("@xml/data_extraction_rules", application.getAttribute("android:dataExtractionRules"))
        assertEquals("@xml/backup_rules", application.getAttribute("android:fullBackupContent"))
    }

    @Test
    fun dataExtractionRulesExcludeEveryDomainFromBothModes() {
        val modes = parse("src/main/res/xml/data_extraction_rules.xml").documentElement
            .childElements()
            .associate { it.nodeName to excludedDomains(it) }

        // A section that is missing is not a section that is empty: that mode stays fully enabled.
        assertEquals(
            mapOf("cloud-backup" to everyDomain, "device-transfer" to everyDomain),
            modes,
        )
    }

    @Test
    fun fullBackupContentExcludesEveryDomain() {
        val rules = parse("src/main/res/xml/backup_rules.xml").documentElement

        assertEquals("full-backup-content", rules.nodeName)
        assertEquals(everyDomain, excludedDomains(rules))
    }

    private fun excludedDomains(rules: Element): Set<String> = rules
        .childElements()
        .onEach { assertEquals("exclude", it.nodeName) }
        .onEach { assertEquals("path=\".\" excludes a whole domain", ".", it.getAttribute("path")) }
        .map { it.getAttribute("domain") }
        .toSet()

    private fun Element.childElements(): List<Element> {
        val children = childNodes
        return (0 until children.length).mapNotNull { children.item(it) as? Element }
    }

    private fun parse(path: String): Document {
        val file = File(path)
        assertTrue("missing $path; unit tests run from the module directory", file.isFile)
        return DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(file)
    }

    private companion object {
        val everyDomain = setOf(
            "file",
            "database",
            "sharedpref",
            "external",
            "root",
            "device_file",
            "device_database",
            "device_sharedpref",
            "device_root",
        )
    }
}

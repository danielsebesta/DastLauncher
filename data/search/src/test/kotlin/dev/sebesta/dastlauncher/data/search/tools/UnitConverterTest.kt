package dev.sebesta.dastlauncher.data.search.tools

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.util.Locale

class UnitConverterTest {
    private val en = UnitConverter(Locale.US)
    private val cs = UnitConverter(Locale.forLanguageTag("cs-CZ"))

    private fun lines(converter: UnitConverter, text: String) = converter.convert(text)?.lines?.map { it.text }

    @Test
    fun `the examples of the spec table`() {
        val spellings = listOf("5 km to mi", "5km na míle", "5 km > mi", "5 km → mi", "5 km = mi", "5 km do mi")
        (spellings + "5 km in mi").forEach {
            assertEquals("'$it'", listOf("3.10686 mi"), lines(en, it))
        }
        assertEquals(listOf("68 °F", "293.15 K"), lines(en, "20 c"))
        assertEquals(listOf("953.674 MiB"), lines(en, "1 GB to MiB"))
        assertEquals("3 d = 72 h", "3 d = " + lines(en, "3d")!!.first())
    }

    @Test
    fun `a target gives one line and none gives up to four`() {
        assertEquals(1, en.convert("5 km to m")!!.lines.size)
        assertEquals(4, en.convert("5 km")!!.lines.size)
        assertEquals(3, en.convert("10 kg")!!.lines.size)
    }

    @Test
    fun `the locale's measurement system comes first`() {
        assertEquals(setOf("mi", "ft", "yd", "in"), en.convert("5 km")!!.lines.map { it.unit }.toSet())
        assertEquals("mi", en.convert("5 km")!!.lines.first().unit)
        assertEquals("km", cs.convert("5 mi")!!.lines.first().unit)
    }

    @Test
    fun `temperatures convert through kelvin`() {
        assertEquals(listOf("212 °F"), lines(en, "100 c to f"))
        assertEquals(listOf("0 °C"), lines(en, "32°F to °C"))
        assertEquals(listOf("-40 °F"), lines(en, "-40 c to f"))
        assertEquals(listOf("273.15 K"), lines(en, "0 °C > K"))
        assertEquals(listOf("-273.15 °C"), lines(en, "0 K to c"))
    }

    @Test
    fun `units are found by symbol and by english and czech names`() {
        assertEquals(listOf("1000 m"), lines(en, "1 kilometer to m"))
        assertEquals(listOf("1000 m"), lines(en, "1 kilometr na metr"))
        assertEquals(listOf("5000 m"), lines(en, "5 kilometrů na metry"))
        assertEquals(listOf("1 m"), lines(cs, "100 centimetrů na m"))
        assertEquals(listOf("2.54 cm"), lines(en, "1 inch to cm"))
        assertEquals(listOf("2.54 cm"), lines(en, "1 palec to cm"))
        assertEquals(listOf("2.54 cm"), lines(en, "1 in to cm"))
        assertEquals(listOf("1 m"), lines(en, "1 METR to M"))
        assertEquals(listOf("20 °C"), lines(en, "68 fahrenheit to celsius"))
    }

    @Test
    fun `case and accents are ignored except between bit and byte`() {
        assertEquals(listOf("1 km"), lines(en, "1000 METRU to km"))
        assertEquals(listOf("8 bit"), lines(en, "1 B to b"))
        assertEquals(listOf("1 B"), lines(en, "8 b to B"))
        assertEquals(listOf("1 kB"), lines(en, "1000 B to kB"))
        assertEquals(listOf("1 KiB"), lines(en, "1024 B to KiB"))
        assertEquals(listOf("1 TB"), lines(en, "1000 GB to TB"))
    }

    @Test
    fun `every dimension converts`() {
        assertEquals(listOf("1 m"), lines(en, "100 cm to m"))
        assertEquals(listOf("1000 mg"), lines(en, "1 g to mg"))
        assertEquals(listOf("2.20462 lb"), lines(en, "1 kg to lb"))
        assertEquals(listOf("28.3495 g"), lines(en, "1 oz to g"))
        assertEquals(listOf("1000 l"), lines(en, "1 m³ to l"))
        assertEquals(listOf("3.78541 l"), lines(en, "1 gal to l"))
        assertEquals(listOf("14.7868 ml"), lines(en, "1 tbsp to ml"))
        assertEquals(listOf("4.92892 ml"), lines(en, "1 tsp to ml"))
        assertEquals(listOf("236.588 ml"), lines(en, "1 cup to ml"))
        assertEquals(listOf("29.5735 ml"), lines(en, "1 fl oz to ml"))
        assertEquals(listOf("473.176 ml"), lines(en, "1 pt to ml"))
        assertEquals(listOf("10000 m²"), lines(en, "1 ha to m²"))
        assertEquals(listOf("4046.86 m²"), lines(en, "1 acre to m2"))
        assertEquals(listOf("10.7639 ft²"), lines(en, "1 m² to ft²"))
        assertEquals(listOf("1 km²"), lines(en, "1000000 m² to km²"))
        assertEquals(listOf("27.7778 m/s"), lines(en, "100 km/h to m/s"))
        assertEquals(listOf("62.1371 mph"), lines(en, "100 km/h to mph"))
        assertEquals(listOf("1.852 km/h"), lines(en, "1 kn to km/h"))
        assertEquals(listOf("1.852 km"), lines(en, "1 nmi to km"))
        assertEquals(listOf("1000 ms"), lines(en, "1 s to ms"))
        assertEquals(listOf("90 min"), lines(en, "1.5 h to min"))
        assertEquals(listOf("7 d"), lines(en, "1 wk to d"))
        assertEquals(listOf("3 ft"), lines(en, "1 yd to ft"))
    }

    @Test
    fun `spaces are optional and the number follows the locale`() {
        assertEquals(listOf("1.5 km"), lines(en, "1500m to km"))
        assertEquals(listOf("1,5 km"), lines(cs, "1500 m na km"))
        assertEquals(listOf("1,60934 km"), lines(cs, "1 mi na km"))
        assertEquals(listOf("1.60934 km"), lines(en, "1 mi to km"))
        assertEquals(listOf("2500 m"), lines(en, "2,5 km to m"))
        assertEquals(listOf("2500 m"), lines(cs, "2,5 km na m"))
        assertEquals(listOf("1000 m"), lines(en, "1 000 m to m"))
    }

    @Test
    fun `results show at most six significant digits`() {
        assertEquals(listOf("3.28084 ft"), lines(en, "1 m to ft"))
        assertEquals(listOf("0.00000165344 wk"), lines(en, "1 s to wk"))
        assertEquals(listOf("1.25e-13 TB"), lines(en, "1 bit to TB"))
    }

    @Test
    fun `text that is not a quantity gives nothing`() {
        listOf("5", "km", "5 foo", "5 km to", "5 km to kg", "to km", "", "hello world")
            .forEach { assertNull("'$it'", en.convert(it)) }
    }

    @Test
    fun `the input is echoed with the locale's number and the source symbol`() {
        assertEquals("5 km", en.convert("5 km in mi")!!.quantity)
        assertEquals("5 km", en.convert("5km na míle")!!.quantity)
        assertEquals("1,5 km", cs.convert("1,5 km na mi")!!.quantity)
        assertEquals("1,5 km", cs.convert("1.5 km na míle")!!.quantity)
        assertEquals("2.5 km", en.convert("2,5 km to mi")!!.quantity)
        assertEquals("20 °C", en.convert("20 c")!!.quantity)
        assertEquals("-40 °C", en.convert("-40 c to f")!!.quantity)
        assertEquals("1000 m", en.convert("1 000 m to km")!!.quantity)
        assertEquals("0,5 km", cs.convert(".5 km na mi")!!.quantity)
        assertEquals("123456789012345 m", en.convert("123456789012345 m to km")!!.quantity)
    }

    @Test
    fun `a conversion to the same unit is allowed`() {
        assertEquals(listOf("5 km"), lines(en, "5 km to km"))
    }

    @Test
    fun `impossible quantities convert to nothing`() {
        assertNull(en.convert("9".repeat(400) + " km"))
        assertNull(en.convert("-500 °C"))
        assertNull(en.convert("-1 K"))
        assertEquals(listOf("0 K"), lines(en, "-273.15 °C to K"))
    }

    @Test
    fun `kilobytes are found in any case like the other multiples, kilobits by kbit`() {
        listOf("1 kb to B", "1 kB to B", "1 KB to B").forEach { assertEquals("'$it'", listOf("1000 B"), lines(en, it)) }
        assertEquals(listOf("0.512 MB"), lines(en, "512 KB to MB"))
        assertEquals(listOf("0.512 MB"), lines(en, "512 kb to mb"))
        assertEquals(listOf("125 B"), lines(en, "1 kbit to B"))
    }

    @Test
    fun `the requested examples in both languages`() {
        assertEquals(listOf("9.32057 mi"), lines(en, "15 km to mi"))
        assertEquals(listOf("37.7778 °C"), lines(en, "100 f in c"))
        assertEquals(listOf("0.512 GB"), lines(en, "512 MB to GB"))
        assertEquals(listOf("150 min"), lines(en, "2.5 h to min"))
        assertEquals(listOf("150 min"), lines(cs, "2,5 hodiny na minuty"))
        assertEquals(listOf("9,32057 mi"), lines(cs, "15 kilometrů do mil"))
        assertEquals(listOf("2048 MB"), lines(cs, "2,048 GB na MB"))
    }

    @Test
    fun `whole digits are never rounded away`() {
        assertEquals(listOf("1099511627776 B"), lines(en, "1 TiB to B"))
        assertEquals(listOf("123456789 B"), lines(en, "123456789 B to B"))
        assertEquals(listOf("15000000 mm"), lines(en, "15 km to mm"))
    }

    @Test
    fun `a conversion says whether its target was asked for`() {
        assertEquals(true, en.convert("3 d to h")?.hasTarget)
        assertEquals(false, en.convert("3d")?.hasTarget)
    }

    @Test
    fun `money is never converted`() {
        listOf("10 usd to eur", "10 eur na czk", "100 kč na eur", "5 € to $").forEach {
            assertNull("'$it'", en.convert(it))
            assertNull("'$it'", cs.convert(it))
        }
    }
}

package dev.sebesta.dastlauncher.data.search.tools

import dev.sebesta.dastlauncher.data.search.normalize.TextNormalizer

/** The units of rule 52, found by symbol or name, ignoring case and accents (rule 53). */
internal object UnitCatalog {
    private const val KELVIN_OFFSET = 273.15
    private val WHITESPACE = Regex("\\s+")
    private val normalizer = TextNormalizer()

    private fun linear(
        symbol: String,
        dimension: Dimension,
        system: MeasurementSystem,
        factor: Double,
        names: String,
        listed: Boolean = true,
    ) = UnitDef(
        symbol,
        dimension,
        system,
        listed,
        names.split(',').map { it.trim() },
        toBase = { it * factor },
        fromBase = { it / factor },
    )

    private val metric = MeasurementSystem.Metric
    private val us = MeasurementSystem.UsCustomary
    private val neutral = MeasurementSystem.Neutral

    val all: List<UnitDef> = listOf(
        linear(
            "mm",
            Dimension.Length,
            metric,
            0.001,
            "millimeter,millimeters,millimetre,millimetres,milimetr,milimetry,milimetru,milimetrů",
        ),
        linear(
            "cm",
            Dimension.Length,
            metric,
            0.01,
            "centimeter,centimeters,centimetre,centimetres,centimetr,centimetry,centimetru,centimetrů",
        ),
        linear("m", Dimension.Length, metric, 1.0, "meter,meters,metre,metres,metr,metry,metru,metrů"),
        linear(
            "km",
            Dimension.Length,
            metric,
            1000.0,
            "kilometer,kilometers,kilometre,kilometres,kilometr,kilometry,kilometru,kilometrů",
        ),
        linear("in", Dimension.Length, us, 0.0254, "inch,inches,palec,palce,palců,palcu"),
        linear("ft", Dimension.Length, us, 0.3048, "foot,feet,stopa,stopy,stop"),
        linear("yd", Dimension.Length, us, 0.9144, "yard,yards,yardy,yardů"),
        linear("mi", Dimension.Length, us, 1609.344, "mile,miles,míle,míli,mil"),
        linear(
            "nmi",
            Dimension.Length,
            neutral,
            1852.0,
            "nautical mile,nautical miles,námořní míle,námořní míli,námořních mil",
            listed = false,
        ),
        linear(
            "mg",
            Dimension.Mass,
            metric,
            1e-6,
            "milligram,milligrams,miligram,miligramy,miligramů",
            listed = false,
        ),
        linear("g", Dimension.Mass, metric, 0.001, "gram,grams,gramy,gramů,gramu"),
        linear("kg", Dimension.Mass, metric, 1.0, "kilogram,kilograms,kilogramy,kilogramů,kilo"),
        linear("t", Dimension.Mass, metric, 1000.0, "tonne,tonnes,ton,tuna,tuny,tun", listed = false),
        linear("oz", Dimension.Mass, us, 0.028349523125, "ounce,ounces,unce,uncí,unci"),
        linear("lb", Dimension.Mass, us, 0.45359237, "pound,pounds,lbs,libra,libry,liber,libře"),
        UnitDef(
            "°C",
            Dimension.Temperature,
            metric,
            true,
            listOf(
                "celsius",
                "degree celsius",
                "degrees celsius",
                "stupeň celsia",
                "stupně celsia",
                "stupňů celsia",
            ),
            toBase = { it + KELVIN_OFFSET },
            fromBase = { it - KELVIN_OFFSET },
        ),
        UnitDef(
            "°F",
            Dimension.Temperature,
            us,
            true,
            listOf(
                "fahrenheit",
                "degree fahrenheit",
                "degrees fahrenheit",
                "stupeň fahrenheita",
                "stupně fahrenheita",
            ),
            toBase = { (it - 32) * 5 / 9 + KELVIN_OFFSET },
            fromBase = { (it - KELVIN_OFFSET) * 9 / 5 + 32 },
        ),
        UnitDef(
            "K",
            Dimension.Temperature,
            metric,
            true,
            listOf("kelvin", "kelvins", "kelviny", "kelvinů", "kelvina"),
            toBase = { it },
            fromBase = { it },
        ),
        linear(
            "ml",
            Dimension.Volume,
            metric,
            0.001,
            "milliliter,milliliters,millilitre,millilitres,mililitr,mililitry,mililitru,mililitrů",
        ),
        linear(
            "dl",
            Dimension.Volume,
            metric,
            0.1,
            "deciliter,deciliters,decilitre,decilitres,decilitr,decilitry,decilitru,decilitrů",
            listed = false,
        ),
        linear("l", Dimension.Volume, metric, 1.0, "liter,liters,litre,litres,litr,litry,litru,litrů"),
        linear(
            "m³",
            Dimension.Volume,
            metric,
            1000.0,
            "cubic meter,cubic meters,cubic metre,kubický metr,kubické metry,kubických metrů",
        ),
        linear(
            "tsp",
            Dimension.Volume,
            us,
            0.00492892159375,
            "teaspoon,teaspoons,čajová lžička,čajové lžičky,lžička",
            listed = false,
        ),
        linear(
            "tbsp",
            Dimension.Volume,
            us,
            0.01478676478125,
            "tablespoon,tablespoons,polévková lžíce,polévkové lžíce,lžíce",
            listed = false,
        ),
        linear(
            "fl oz",
            Dimension.Volume,
            us,
            0.0295735295625,
            "floz,fluid ounce,fluid ounces,tekutá unce,tekuté unce",
        ),
        linear("cup", Dimension.Volume, us, 0.2365882365, "cups,hrnek,hrnky,hrnků,šálek,šálky", listed = false),
        linear("pt", Dimension.Volume, us, 0.473176473, "pint,pints,pinta,pinty,pint", listed = false),
        linear("gal", Dimension.Volume, us, 3.785411784, "gallon,gallons,galon,galony,galonů"),
        linear(
            "cm²",
            Dimension.Area,
            metric,
            1e-4,
            "cm2,square centimeter,square centimetre,čtvereční centimetr,centimetr čtvereční",
            listed = false,
        ),
        linear(
            "m²",
            Dimension.Area,
            metric,
            1.0,
            "m2,square meter,square metre,čtvereční metr,metr čtvereční,metry čtvereční",
        ),
        linear(
            "km²",
            Dimension.Area,
            metric,
            1e6,
            "km2,square kilometer,square kilometre,čtvereční kilometr,kilometr čtvereční",
        ),
        linear("ha", Dimension.Area, metric, 1e4, "hectare,hectares,hektar,hektary,hektarů"),
        linear("acre", Dimension.Area, us, 4046.8564224, "acres,akr,akry,akrů"),
        linear("ft²", Dimension.Area, us, 0.09290304, "ft2,square foot,square feet,sq ft,sqft,čtvereční stopa"),
        linear("mi²", Dimension.Area, us, 2589988.110336, "mi2,square mile,square miles,sq mi,čtvereční míle"),
        linear(
            "m/s",
            Dimension.Speed,
            metric,
            1.0,
            "mps,meter per second,meters per second,metr za sekundu,metry za sekundu",
        ),
        linear(
            "km/h",
            Dimension.Speed,
            metric,
            1 / 3.6,
            "kph,kmh,kilometers per hour,kilometres per hour,kilometr za hodinu,kilometry za hodinu",
        ),
        linear("mph", Dimension.Speed, us, 0.44704, "miles per hour,mile per hour,míle za hodinu,mil za hodinu"),
        linear("kn", Dimension.Speed, neutral, 1852.0 / 3600, "knot,knots,kt,uzel,uzly,uzlů", listed = false),
        linear(
            "ms",
            Dimension.Time,
            neutral,
            0.001,
            "millisecond,milliseconds,milisekunda,milisekundy,milisekund",
            listed = false,
        ),
        linear("s", Dimension.Time, neutral, 1.0, "sec,second,seconds,sekunda,sekundy,sekund,sekundu"),
        linear("min", Dimension.Time, neutral, 60.0, "minute,minutes,minuta,minuty,minut,minutu"),
        linear("h", Dimension.Time, neutral, 3600.0, "hr,hour,hours,hodina,hodiny,hodin,hodinu"),
        linear("d", Dimension.Time, neutral, 86_400.0, "day,days,den,dny,dní,dnu"),
        linear("wk", Dimension.Time, neutral, 604_800.0, "w,week,weeks,týden,týdny,týdnů,týdnu"),
        linear("bit", Dimension.Data, neutral, 0.125, "bits"),
        linear("B", Dimension.Data, neutral, 1.0, "byte,bytes,bajt,bajty,bajtů"),
        linear("kbit", Dimension.Data, neutral, 125.0, "kb,kilobit,kilobits", listed = false),
        linear("kB", Dimension.Data, neutral, 1e3, "kilobyte,kilobytes,kilobajt,kilobajty"),
        linear("MB", Dimension.Data, neutral, 1e6, "mb,megabyte,megabytes,megabajt,megabajty"),
        linear("GB", Dimension.Data, neutral, 1e9, "gb,gigabyte,gigabytes,gigabajt,gigabajty"),
        linear("TB", Dimension.Data, neutral, 1e12, "tb,terabyte,terabytes,terabajt,terabajty"),
        linear("KiB", Dimension.Data, neutral, 1024.0, "kib,kibibyte,kibibytes", listed = false),
        linear("MiB", Dimension.Data, neutral, 1024.0 * 1024, "mib,mebibyte,mebibytes", listed = false),
        linear("GiB", Dimension.Data, neutral, 1024.0 * 1024 * 1024, "gib,gibibyte,gibibytes", listed = false),
        linear("TiB", Dimension.Data, neutral, 1024.0 * 1024 * 1024 * 1024, "tib,tebibyte,tebibytes", listed = false),
    )

    private val bySymbol: Map<String, UnitDef> = all.associateBy { it.symbol }

    private val byFoldedName: Map<String, UnitDef> = buildMap {
        for (unit in all) {
            for (name in unit.names + unit.symbol) putIfAbsent(fold(name), unit)
        }
    }

    /** The unit a text names. Data units are the exception to ignoring case: "b" is a bit and "B" a byte. */
    fun find(text: String): UnitDef? {
        val trimmed = text.trim()
        val exact = bySymbol[trimmed] ?: dataUnit(trimmed)
        // An exact symbol wins over the folded names: "kB" is a kilobyte even though "kb" folds alike.
        return exact ?: byFoldedName[fold(trimmed)]
    }

    /** The two symbols the fold would merge: "B" is a byte and "b" a bit, and both fold to "b". */
    private fun dataUnit(trimmed: String): UnitDef? = when (trimmed) {
        "b" -> bySymbol.getValue("bit")
        "B" -> bySymbol.getValue("B")
        else -> null
    }

    private fun fold(text: String): String {
        val folded = normalizer.foldText(text)
        val result = StringBuilder(folded.length)
        for (c in folded) {
            when {
                c == '°' || c == '^' || c == '.' -> Unit
                c == '²' -> result.append('2')
                c == '³' -> result.append('3')
                else -> result.append(c)
            }
        }
        return result.toString().trim().replace(WHITESPACE, " ")
    }
}

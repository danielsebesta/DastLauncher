package dev.sebesta.dastlauncher.data.search.tools

import java.text.Normalizer
import java.time.DateTimeException
import java.time.ZoneId
import java.util.Locale

/**
 * City, country and abbreviation names that resolve to a [ZoneId], plus every region id the runtime already ships
 * (`Europe/Prague`). Nothing is downloaded: [ZoneId.getAvailableZoneIds] is the platform's own table.
 *
 * Abbreviations name a city zone, so summer time follows that city. `CET` is Prague, and in July that is two hours
 * ahead of UTC. Names are matched the way unit names are: case and accents ignored.
 */
internal object ZoneCatalog {
    // Declared before [zones]: that map is built by calling [fold], which reads this pattern.
    private val whitespace = Regex("""\s+""")

    fun resolve(name: String): ZoneId? {
        val folded = fold(name)
        if (folded.isEmpty()) return null
        zones[folded]?.let { return it }
        val region = regions[folded] ?: return null
        return zoneOrNull(region)
    }

    /** Lower case, accents dropped, whitespace collapsed. Slashes in region ids stay. */
    fun fold(text: String): String {
        val decomposed = Normalizer.normalize(text.lowercase(Locale.ROOT), Normalizer.Form.NFD)
        val result = StringBuilder(decomposed.length)
        for (c in decomposed) {
            if (Character.getType(c).toByte() != Character.NON_SPACING_MARK) result.append(c)
        }
        return result.toString().trim().replace(whitespace, " ")
    }

    private fun zoneOrNull(id: String): ZoneId? = try {
        ZoneId.of(id)
    } catch (_: DateTimeException) {
        null
    }

    private val zones: Map<String, ZoneId> = buildMap {
        fun add(id: String, names: String) {
            val zone = zoneOrNull(id) ?: return
            for (name in names.split(',')) {
                val key = fold(name)
                if (key.isNotEmpty()) putIfAbsent(key, zone)
            }
        }
        add("UTC", "utc,gmt")
        add(
            "Europe/Prague",
            "prague,praha,praze,prahy,brno,czechia,czech republic,cesko,ceska republika,cet,cest,sec,selc",
        )
        add("Europe/London", "london,londyn,londyne,londyna,uk,britain,united kingdom,anglie,britanie,bst")
        add("Europe/Paris", "paris,pariz,parizi,parize,france,francie")
        add("Europe/Berlin", "berlin,berline,berlina,germany,nemecko")
        add("Europe/Rome", "rome,rim,rime,italy,italie")
        add("Europe/Madrid", "madrid,spain,spanelsko")
        add("Europe/Vienna", "vienna,viden,vidni,austria,rakousko")
        add("Europe/Warsaw", "warsaw,varsava,poland,polsko")
        add("Europe/Amsterdam", "amsterdam,netherlands,nizozemsko")
        add("Europe/Brussels", "brussels,brusel,bruselu,belgium,belgie")
        add("Europe/Zurich", "zurich,curych,curychu,switzerland,svycarsko")
        add("Europe/Stockholm", "stockholm,sweden,svedsko")
        add("Europe/Oslo", "oslo,norway,norsko")
        add("Europe/Copenhagen", "copenhagen,kodan,denmark,dansko")
        add("Europe/Helsinki", "helsinki,finland,finsko")
        add("Europe/Athens", "athens,ateny,greece,recko")
        add("Europe/Dublin", "dublin,ireland,irsko")
        add("Europe/Lisbon", "lisbon,lisabon,portugal,portugalsko")
        add("Europe/Budapest", "budapest,hungary,madarsko")
        add("Europe/Bucharest", "bucharest,bukurest,romania,rumunsko")
        add("Europe/Bratislava", "bratislava,slovakia,slovensko")
        add("Europe/Istanbul", "istanbul,turkey,turecko")
        add("Europe/Moscow", "moscow,moskva,moskve,russia,rusko")
        add("Europe/Kyiv", "kyiv,kiev,kyjev,ukraine,ukrajina")
        add(
            "America/New_York",
            "new york,new yorku,nyc,est,edt,usa,united states,united states of america,spojene staty",
        )
        add("America/Chicago", "chicago,cst,cdt")
        add("America/Denver", "denver,mst,mdt")
        add("America/Los_Angeles", "los angeles,la,pst,pdt")
        add("America/Toronto", "toronto,canada,kanada")
        add("America/Vancouver", "vancouver")
        add("America/Mexico_City", "mexico city,mexico,mexiko")
        add("America/Sao_Paulo", "sao paulo,brazil,brazilie")
        add("America/Argentina/Buenos_Aires", "buenos aires,argentina")
        add("America/Santiago", "santiago,chile")
        add("America/Lima", "lima,peru")
        add("Pacific/Honolulu", "honolulu,hawaii")
        add("Pacific/Auckland", "auckland,new zealand,novy zeland,nzst")
        add("Asia/Tokyo", "tokyo,tokio,tokiu,tokia,japan,japonsko,jst")
        add("Asia/Shanghai", "shanghai,beijing,peking,china,cina")
        add("Asia/Hong_Kong", "hong kong,hongkong")
        add("Asia/Seoul", "seoul,soul,korea,koreje,kst")
        add("Asia/Kolkata", "delhi,dilli,mumbai,bombaj,india,indie,ist")
        add("Asia/Dubai", "dubai,uae")
        add("Asia/Singapore", "singapore,singapur")
        add("Asia/Bangkok", "bangkok,thailand,thajsko")
        add("Asia/Jakarta", "jakarta,indonesia,indonesie")
        add("Australia/Sydney", "sydney,australia,australie,aest,aedt")
        add("Africa/Cairo", "cairo,kahira,egypt")
        add("Africa/Johannesburg", "johannesburg,south africa")
        add("Africa/Lagos", "lagos,nigeria,nigerie")
        add("Africa/Nairobi", "nairobi,kenya")
        add("Atlantic/Reykjavik", "reykjavik,iceland,island")
    }

    private val regions: Map<String, String> =
        ZoneId.getAvailableZoneIds().associateBy { it.lowercase(Locale.ROOT) }
}

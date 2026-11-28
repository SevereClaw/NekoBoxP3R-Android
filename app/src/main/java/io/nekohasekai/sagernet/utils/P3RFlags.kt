package io.nekohasekai.sagernet.utils

import java.util.Locale

/**
 * NekoBoxP3R: country flag for a server from its name, like the desktop NekoBoxP3R:
 * a flag emoji already in the name, a country or city name in Russian/English, or an ISO code like "DE".
 * Android draws flag emoji itself, so the flag is simply put in front of the name.
 */
object P3RFlags {

    // ISO code -> words (lowercase) that mean this country; longer and more specific words first
    private val COUNTRY_WORDS: List<Pair<String, List<String>>> = listOf(
        "NL" to listOf("netherlands", "нидерланд", "голланд", "holland", "amsterdam", "амстердам", "rotterdam"),
        "DE" to listOf("germany", "герман", "deutschland", "frankfurt", "франкфурт", "berlin", "берлин", "munich", "мюнхен", "nuremberg", "нюрнберг", "falkenstein", "dusseldorf"),
        "FI" to listOf("finland", "финлянд", "helsinki", "хельсинки"),
        "US" to listOf("united states", "america", "америк", "сша", "new york", "нью-йорк", "нью йорк", "los angeles", "лос-анджелес", "chicago", "чикаго", "dallas", "даллас", "miami", "майами", "seattle", "сиэтл", "san francisco", "silicon valley", "ashburn", "virginia", "california", "калифорни"),
        "GB" to listOf("united kingdom", "great britain", "britain", "великобритан", "британ", "англи", "england", "london", "лондон", "manchester"),
        "FR" to listOf("france", "франци", "paris", "париж", "marseille", "марсель", "gravelines", "roubaix"),
        "SE" to listOf("sweden", "швеци", "stockholm", "стокгольм"),
        "NO" to listOf("norway", "норвеги", "oslo", "осло"),
        "DK" to listOf("denmark", "дания", "дании", "copenhagen", "копенгаген"),
        "PL" to listOf("poland", "польш", "warsaw", "варшав"),
        "LV" to listOf("latvia", "латви", "riga", "рига"),
        "LT" to listOf("lithuania", "литва", "литве", "литвы", "vilnius", "вильнюс"),
        "EE" to listOf("estonia", "эстони", "tallinn", "таллин"),
        "TR" to listOf("turkey", "türkiye", "turkiye", "турци", "istanbul", "стамбул", "ankara", "анкар"),
        "KZ" to listOf("kazakhstan", "казахстан", "almaty", "алматы", "astana", "астана"),
        "RU" to listOf("russia", "росси", "moscow", "москва", "moskva", "saint petersburg", "петербург", "спб"),
        "BY" to listOf("belarus", "беларус", "белорус", "minsk", "минск"),
        "UA" to listOf("ukraine", "украин", "kyiv", "kiev", "киев"),
        "MD" to listOf("moldova", "молдов", "chisinau", "кишин"),
        "GE" to listOf("georgia", "грузи", "tbilisi", "тбилиси"),
        "AM" to listOf("armenia", "армени", "yerevan", "ереван"),
        "AZ" to listOf("azerbaijan", "азербайджан", "baku", "баку"),
        "UZ" to listOf("uzbekistan", "узбекистан", "tashkent", "ташкент"),
        "KG" to listOf("kyrgyzstan", "кыргызстан", "киргиз", "bishkek", "бишкек"),
        "JP" to listOf("japan", "япони", "tokyo", "токио", "osaka", "осака"),
        "KR" to listOf("south korea", "korea", "корея", "корее", "кореи", "seoul", "сеул"),
        "SG" to listOf("singapore", "сингапур"),
        "HK" to listOf("hong kong", "hongkong", "гонконг"),
        "TW" to listOf("taiwan", "тайван", "taipei"),
        "CN" to listOf("china", "китай", "beijing", "shanghai", "шанхай", "пекин"),
        "IN" to listOf("india", "индия", "индии", "mumbai", "мумбаи", "bangalore"),
        "AE" to listOf("united arab emirates", "emirates", "эмират", "оаэ", "dubai", "дубай"),
        "IL" to listOf("israel", "израил", "tel aviv", "тель-авив"),
        "CA" to listOf("canada", "канад", "toronto", "торонто", "montreal", "монреаль", "vancouver", "ванкувер"),
        "MX" to listOf("mexico", "мексик"),
        "BR" to listOf("brazil", "бразили", "sao paulo", "сан-паулу"),
        "AR" to listOf("argentina", "аргентин"),
        "CL" to listOf("chile", "чили"),
        "AU" to listOf("australia", "австрали", "sydney", "сидней", "melbourne", "мельбурн"),
        "CH" to listOf("switzerland", "швейцари", "zurich", "цюрих", "geneva", "женев"),
        "AT" to listOf("austria", "австри", "vienna", "вена"),
        "CZ" to listOf("czech", "чехия", "чехии", "чешск", "prague", "прага", "праге"),
        "SK" to listOf("slovakia", "словаки", "bratislava"),
        "SI" to listOf("slovenia", "словени", "ljubljana"),
        "HU" to listOf("hungary", "венгри", "budapest", "будапешт"),
        "RO" to listOf("romania", "румыни", "bucharest", "бухарест"),
        "BG" to listOf("bulgaria", "болгари", "sofia", "софия"),
        "RS" to listOf("serbia", "серби", "belgrade", "белград"),
        "HR" to listOf("croatia", "хорвати", "zagreb"),
        "GR" to listOf("greece", "греци", "athens", "афины"),
        "CY" to listOf("cyprus", "кипр"),
        "IT" to listOf("italy", "итали", "milan", "милан", "rome", "рим"),
        "ES" to listOf("spain", "испани", "madrid", "мадрид", "barcelona", "барселон"),
        "PT" to listOf("portugal", "португал", "lisbon", "лиссабон"),
        "BE" to listOf("belgium", "бельги", "brussels", "брюссел"),
        "LU" to listOf("luxembourg", "люксембург"),
        "IE" to listOf("ireland", "ирланди", "dublin", "дублин"),
        "IS" to listOf("iceland", "исланди", "reykjavik"),
        "ID" to listOf("indonesia", "индонези", "jakarta"),
        "VN" to listOf("vietnam", "вьетнам", "hanoi"),
        "TH" to listOf("thailand", "таиланд", "bangkok", "бангкок"),
        "MY" to listOf("malaysia", "малайзи", "kuala lumpur"),
        "PH" to listOf("philippines", "филиппин", "manila"),
        "EG" to listOf("egypt", "египет"),
        "ZA" to listOf("south africa", "юар", "johannesburg"),
    )

    // codes accepted as a separate upper-case token in the name ("DE-1", "[NL] fast", "US | 2")
    // (codes that are also common English words — AM, BE, IS, IN, NO, ID, MY, AR — are skipped)
    private val ISO_CODES: Set<String> = COUNTRY_WORDS.map { it.first }.toSet() -
            setOf("AM", "BE", "IS", "IN", "NO", "ID", "MY", "AR")

    private val TOKEN = Regex("[A-Za-z]+")

    /** ISO 3166 code of the server's country, or null. */
    fun detectCountry(name: String): String? {
        if (name.isBlank()) return null
        val lower = name.lowercase(Locale.ROOT)
        for ((code, words) in COUNTRY_WORDS) {
            for (word in words) {
                if (matchesWord(lower, word)) return code
            }
        }
        for (match in TOKEN.findAll(name)) {
            val token = match.value
            if (token.length !in 2..3 || token != token.uppercase(Locale.ROOT)) continue
            when (token) {
                "UK" -> return "GB"
                "USA" -> return "US"
                else -> if (token.length == 2 && token in ISO_CODES) return token
            }
        }
        return null
    }

    // short words must stand alone ("спб", "оаэ", "чили"), longer ones may be a word start ("германия", "германии")
    private fun matchesWord(text: String, word: String): Boolean {
        var from = 0
        while (true) {
            val i = text.indexOf(word, from)
            if (i < 0) return false
            val before = if (i == 0) ' ' else text[i - 1]
            val afterIndex = i + word.length
            val after = if (afterIndex >= text.length) ' ' else text[afterIndex]
            val startOk = !before.isLetter()
            val endOk = word.length >= 5 || !after.isLetter()
            if (startOk && endOk) return true
            from = i + 1
        }
    }

    fun hasFlagEmoji(name: String): Boolean {
        var i = 0
        while (i < name.length) {
            val cp = name.codePointAt(i)
            if (cp in 0x1F1E6..0x1F1FF) return true
            i += Character.charCount(cp)
        }
        return false
    }

    fun flagEmoji(code: String): String {
        val upper = code.uppercase(Locale.ROOT)
        if (upper.length != 2 || !upper.all { it in 'A'..'Z' }) return ""
        val first = Character.toChars(0x1F1E6 + (upper[0] - 'A'))
        val second = Character.toChars(0x1F1E6 + (upper[1] - 'A'))
        return String(first) + String(second)
    }

    /** "🇩🇪 Germany 1" for "Germany 1"; names that already have a flag stay as they are. */
    fun withFlag(name: String): String {
        if (hasFlagEmoji(name)) return name
        val code = detectCountry(name) ?: return name
        return flagEmoji(code) + "  " + name
    }
}

package com.tayyab.zikr

/**
 * Surah Ad-Duha (93), Tanzil "Quran Simple" text: the same bundled, checksummed text as SPIRITUAL.
 * Verse 1 begins with the Basmala, as recited.
 */
object Duha {
    val VERSES = listOf(
        "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ وَالضُّحَىٰ",
        "وَاللَّيْلِ إِذَا سَجَىٰ",
        "مَا وَدَّعَكَ رَبُّكَ وَمَا قَلَىٰ",
        "وَلَلْآخِرَةُ خَيْرٌ لَكَ مِنَ الْأُولَىٰ",
        "وَلَسَوْفَ يُعْطِيكَ رَبُّكَ فَتَرْضَىٰ",
        "أَلَمْ يَجِدْكَ يَتِيمًا فَآوَىٰ",
        "وَوَجَدَكَ ضَالًّا فَهَدَىٰ",
        "وَوَجَدَكَ عَائِلًا فَأَغْنَىٰ",
        "فَأَمَّا الْيَتِيمَ فَلَا تَقْهَرْ",
        "وَأَمَّا السَّائِلَ فَلَا تَنْهَرْ",
        "وَأَمَّا بِنِعْمَةِ رَبِّكَ فَحَدِّثْ",
    )
    const val SHA256 = "2036c811bfd756fe409b84ffb5a9ee94b30b5755fa07673afa0edd25026f71cb"
    const val KAAF = 'ك'
    const val YA_KAREEM = "يَا كَرِيمُ"
}

/** One zikr or dua in the app, with its title, purpose and source. */
enum class ZikrItem(
    /** Storage key; empty for the first item so counts from version 1.0 stay. */
    val key: String,
    val defaultTarget: Int,
    val titleUr: String,
    val titleEn: String,
    val purposeUr: String,
    val purposeEn: String,
    val source: String,
) {
    TANJEENA("", 100, "درودِ تنجینا", "Durood-e-Tanjeena", "", "", "Owner's printed booklet; classical core in Intikhab al-‘Awali"),
    DUROOD_SHORT("durood_short", 100, "مختصر درود", "Short Durood", "", "", "A widely recited formula of salawat (not a specific hadith wording)"),
    HASHR("hashr", 3, "سورۃ الحشر کی آخری آیات", "Surah Al-Hashr 22–24", "", "", "Quran 59:22–24"),
    DUHA(
        "duha", 81, "سورۃ الضحیٰ (وظیفہ)", "Surah Ad-Duha (wazifa)",
        "ملازمت کے لیے روایتی وظیفہ (جیسا آپ نے بتایا)",
        "Traditional wazifa for employment, as given by the user",
        "Quran 93. The wazifa method is a traditional practice, not from hadith",
    ),
    YASEEN_MUBEEN(
        "yaseen_mubeen", 8, "یٰسین ۷ مبین (وظیفہ)", "Ya-Sin 7 Mubeen (wazifa)",
        "حاجت کے لیے روایتی وظیفہ: ہر مبین پر رک کر دعا، پھر شروع سے",
        "Traditional wazifa for a need: stop at each Mubeen, make dua, restart",
        "Quran 36. Method: a widely taught practice, described by scholars as permissible but not recorded in hadith",
    ),
    YASEEN("yaseen", 1, "سورۃ یٰسین", "Surah Ya-Sin", "", "", "Quran 36"),
    WAQIAH("waqiah", 1, "سورۃ الواقعہ", "Surah Al-Waqi‘ah", "", "", "Quran 56"),
    MUZZAMMIL("muzzammil", 1, "سورۃ المزمل", "Surah Al-Muzzammil", "", "", "Quran 73"),
    HAMM(
        "hamm", 3, "فکر، غم اور قرض کی دعا", "Dua for worry, grief and debt",
        "فکر، غم، سستی، بزدلی، بخل، قرض کے بوجھ اور لوگوں کے دباؤ سے پناہ کے لیے",
        "Refuge from worry, grief, helplessness, laziness, cowardice, miserliness, debt and people's oppression",
        "Sunan Abi Dawud 1555 (taught to Abu Umamah for worries and debts)",
    ),
    KIFAYAH(
        "kifayah", 3, "قرض کی ادائیگی کی دعا", "Dua for paying off debt",
        "قرض کی ادائیگی اور حلال رزق کے لیے",
        "For paying off debt and lawful sufficiency",
        "Jami at-Tirmidhi 3563 (taught by ‘Ali; graded hasan by at-Tirmidhi)",
    ),
    RIZQ(
        "rizq", 1, "پاکیزہ رزق کی دعا", "Dua for pure provision",
        "نفع مند علم، پاکیزہ رزق اور مقبول عمل کے لیے — فجر کے سلام کے بعد",
        "For beneficial knowledge, pure provision and accepted deeds — after the Fajr salam",
        "Sunan Ibn Majah 925 (hadith of Umm Salamah)",
    ),
    FAQEER(
        "faqeer", 7, "رزق اور بھلائی کی دعا", "Dua for provision and good",
        "رزق اور بھلائی کے لیے — حضرت موسیٰؑ کی دعا",
        "For provision and good — the dua of Prophet Musa",
        "Quran 28:24",
    ),
    PROTECTION(
        "protection", 3, "دشمن کے شر سے حفاظت", "Protection from enemies",
        "لوگوں اور دشمنوں کے شر سے حفاظت کے لیے",
        "For protection from the harm of people and enemies",
        "Sahih Muslim 3005 and Sunan Abi Dawud 1537",
    ),
    ;

    /** Long surahs are read in a scrolling reader instead of on one fitted page. */
    val long: Boolean get() = this == YASEEN || this == YASEEN_MUBEEN || this == WAQIAH || this == MUZZAMMIL
}

object Azkar {
    const val DUROOD_SHORT = "اللَّهُمَّ صَلِّ عَلَى مُحَمَّدٍ وَعَلَى آلِهِ وَبَارِكْ وَسَلِّمْ"
    const val HAMM = "اللَّهُمَّ إِنِّي أَعُوذُ بِكَ مِنَ الْهَمِّ وَالْحَزَنِ وَأَعُوذُ بِكَ مِنَ الْعَجْزِ وَالْكَسَلِ وَأَعُوذُ بِكَ مِنَ الْجُبْنِ وَالْبُخْلِ وَأَعُوذُ بِكَ مِنْ غَلَبَةِ الدَّيْنِ وَقَهْرِ الرِّجَالِ"
    const val KIFAYAH = "اللَّهُمَّ اكْفِنِي بِحَلاَلِكَ عَنْ حَرَامِكَ وَأَغْنِنِي بِفَضْلِكَ عَمَّنْ سِوَاكَ"
    const val RIZQ = "اللَّهُمَّ إِنِّي أَسْأَلُكَ عِلْمًا نَافِعًا، وَرِزْقًا طَيِّبًا، وَعَمَلاً مُتَقَبَّلاً"
    const val FAQEER = "رَبِّ إِنِّي لِمَا أَنْزَلْتَ إِلَيَّ مِنْ خَيْرٍ فَقِيرٌ"
    const val PROTECTION_1 = "اللَّهُمَّ اكْفِنِيهِمْ بِمَا شِئْتَ"
    const val PROTECTION_2 = "اللَّهُمَّ إِنَّا نَجْعَلُكَ فِي نُحُورِهِمْ وَنَعُوذُ بِكَ مِنْ شُرُورِهِمْ"

    /** Plain Arabic of an item (Ad-Duha is drawn with its Ya Kareem markers by the page). */
    fun arabic(z: ZikrItem): String = when (z) {
        ZikrItem.TANJEENA -> Durood.ARABIC
        ZikrItem.DUROOD_SHORT -> DUROOD_SHORT
        ZikrItem.HASHR -> HashrAyat.ARABIC
        ZikrItem.DUHA -> Duha.VERSES.joinToString(" ")
        ZikrItem.HAMM -> HAMM
        ZikrItem.KIFAYAH -> KIFAYAH
        ZikrItem.RIZQ -> RIZQ
        ZikrItem.FAQEER -> FAQEER
        ZikrItem.PROTECTION -> PROTECTION_1 + "\n" + PROTECTION_2
        ZikrItem.YASEEN, ZikrItem.YASEEN_MUBEEN -> Surahs.YASEEN.joinToString(" ")
        ZikrItem.WAQIAH -> Surahs.WAQIAH.joinToString(" ")
        ZikrItem.MUZZAMMIL -> Surahs.MUZZAMMIL.joinToString(" ")
    }

    fun verses(z: ZikrItem): List<String> = when (z) {
        ZikrItem.YASEEN, ZikrItem.YASEEN_MUBEEN -> Surahs.YASEEN
        ZikrItem.WAQIAH -> Surahs.WAQIAH
        ZikrItem.MUZZAMMIL -> Surahs.MUZZAMMIL
        else -> emptyList()
    }
}

/**
 * The Ad-Duha wazifa as given by the user: after Fajr, in the same place, for 9 days; after
 * every word with the letter kaaf (9 in the surah) say «يا كريم» 9 times. If the need is not met,
 * a second 9 days with 18 each, then a third 9 days with 27 each.
 */
object Wazifa {
    const val DAYS = 9
    fun repsFor(round: Int) = 9 * round.coerceIn(1, 3)

    /** Ya Kareem recitations for one complete reading in this round (9 kaaf × reps). */
    fun dailyTarget(round: Int) = 9 * repsFor(round)

    /** Which kaaf (1..9) the count is at, and how many «يا كريم» are done there. */
    fun position(count: Int, round: Int): Pair<Int, Int> {
        val reps = repsFor(round)
        val c = count.coerceIn(0, dailyTarget(round))
        return if (c == dailyTarget(round)) 9 to reps else (c / reps + 1) to (c % reps)
    }

    /** Day number (1..9) in the round that started on [startDay], or 0 if not started or over. */
    fun dayOf(startDay: Long, today: Long): Int {
        if (startDay <= 0) return 0
        val d = (today - startDay + 1).toInt()
        return if (d in 1..DAYS) d else 0
    }
}

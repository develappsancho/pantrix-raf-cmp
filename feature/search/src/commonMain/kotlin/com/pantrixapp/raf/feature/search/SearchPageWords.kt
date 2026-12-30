package com.pantrixapp.raf.feature.search

import com.pantrixapp.raf.core.designsystem.words.Localized
import com.pantrixapp.raf.core.designsystem.words.arabicCount

/** What the search says. What a person looks for are the domain's `SearchWords`. */
internal interface SearchPageWords {
    /** What was looked for on this device, with a button that forgets it. */
    val recents: String

    val clear: String

    /** The shop's shelves, under the last searches. */
    val shelves: String

    /** Under what is offered while one types. [words] is what was typed. */
    fun allResults(words: String): String

    /** Over what was found. */
    fun found(count: Int, number: String): String

    /** While the answer is on its way, and where it takes long. */
    val looking: String

    val stillLooking: String

    /** Nothing was found. [words] is what was looked for. */
    fun none(words: String): String

    val noneWords: String

    val toShelves: String

    /** The server failed. */
    val failed: String

    val failedWords: String

    val retry: String
}

internal val searchWords = Localized<SearchPageWords>(EnSearchPageWords, TrSearchPageWords, ArSearchPageWords)

private object EnSearchPageWords : SearchPageWords {
    override val recents = "Recent searches"
    override val clear = "Clear"
    override val shelves = "Shelves"

    override fun allResults(words: String): String = "All results for “$words”"

    override fun found(count: Int, number: String): String =
        if (count == 1) "$number product found" else "$number products found"

    override val looking = "Looking"
    override val stillLooking = "It is taking a while, we are still looking"

    override fun none(words: String): String = "There is no $words on the shelf"

    override val noneWords =
        "Try another spelling, or look round the shelves. Raf has things for the kitchen and the home."
    override val toShelves = "Look at the shelves"
    override val failed = "Search is not working right now"
    override val failedWords = "The server did not answer. What you looked for is kept; you can try again."
    override val retry = "Try again"
}

private object TrSearchPageWords : SearchPageWords {
    override val recents = "Son aramalar"
    override val clear = "Temizle"
    override val shelves = "Raflar"

    override fun allResults(words: String): String = "“$words” için bütün sonuçlar"

    override fun found(count: Int, number: String): String = "$number ürün bulundu"

    override val looking = "Aranıyor"
    override val stillLooking = "Biraz uzun sürdü, hâlâ arıyoruz"

    override fun none(words: String): String = "Rafta $words yok"

    override val noneWords = "Yazımı değiştirip dene ya da raflara göz at. Raf’ta mutfak ve ev eşyası var."
    override val toShelves = "Raflara bak"
    override val failed = "Arama şu an çalışmıyor"
    override val failedWords = "Sunucu yanıt vermedi. Aradığın kelime duruyor, yeniden deneyebilirsin."
    override val retry = "Yeniden dene"
}

private object ArSearchPageWords : SearchPageWords {
    override val recents = "عمليات البحث الأخيرة"
    override val clear = "مسح"
    override val shelves = "الرفوف"

    override fun allResults(words: String): String = "كل النتائج عن «$words»"

    override fun found(count: Int, number: String): String = arabicCount(
        count,
        zero = "لم يُعثر على منتجات",
        one = "عُثر على منتج واحد",
        two = "عُثر على منتجين",
        few = "عُثر على $number منتجات",
        many = "عُثر على $number منتجًا",
        other = "عُثر على $number منتج"
    )

    override val looking = "جارٍ البحث"
    override val stillLooking = "استغرق الأمر بعض الوقت، ما زلنا نبحث"

    override fun none(words: String): String = "لا يوجد $words على الرف"

    override val noneWords = "جرّب كتابة أخرى أو تصفّح الرفوف. في راف أغراض للمطبخ والمنزل."
    override val toShelves = "تصفّح الرفوف"
    override val failed = "البحث لا يعمل الآن"
    override val failedWords = "لم يستجب الخادم. ما بحثت عنه محفوظ، ويمكنك المحاولة من جديد."
    override val retry = "أعد المحاولة"
}

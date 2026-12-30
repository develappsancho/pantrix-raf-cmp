package com.pantrixapp.raf.feature.discover

import com.pantrixapp.raf.core.designsystem.words.Localized

/** What Discover says. */
internal interface DiscoverWords {
    /** The title of the shop's first page: the products that stand on this week's shelf. */
    val title: String

    /** Opens the list of all the products. */
    val all: String

    val search: String

    val signIn: String

    /** Said by a screen reader while the products are on their way. */
    val loading: String

    val failed: String

    val failedWords: String

    val retry: String

    val crashed: String
}

internal val discoverWords = Localized<DiscoverWords>(EnDiscoverWords, TrDiscoverWords, ArDiscoverWords)

private object EnDiscoverWords : DiscoverWords {
    override val title = "This week's shelf"
    override val all = "See all"
    override val search = "Search"
    override val signIn = "Sign in"
    override val loading = "The shelf is loading"
    override val failed = "We could not fill the shelf"
    override val failedWords = "The server did not answer. It is not you; try again in a moment."
    override val retry = "Try again"
    override val crashed = "Raf closed by itself last time"
}

private object TrDiscoverWords : DiscoverWords {
    override val title = "Bu haftanın rafı"
    override val all = "Tümü"
    override val search = "Ara"
    override val signIn = "Giriş yap"
    override val loading = "Raf yükleniyor"
    override val failed = "Rafı dolduramadık"
    override val failedWords = "Sunucu yanıt vermedi. Sorun sende değil, birazdan yeniden dene."
    override val retry = "Yeniden dene"
    override val crashed = "Raf geçen sefer birden kapandı"
}

private object ArDiscoverWords : DiscoverWords {
    override val title = "رف هذا الأسبوع"
    override val all = "الكل"
    override val search = "بحث"
    override val signIn = "تسجيل الدخول"
    override val loading = "جارٍ تحميل الرف"
    override val failed = "تعذّر ملء الرف"
    override val failedWords = "لم يستجب الخادم. المشكلة ليست منك، حاول بعد قليل."
    override val retry = "أعد المحاولة"
    override val crashed = "أُغلق راف فجأة في المرة الماضية"
}

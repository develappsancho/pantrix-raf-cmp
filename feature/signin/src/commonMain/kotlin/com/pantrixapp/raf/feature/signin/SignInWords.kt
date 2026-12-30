package com.pantrixapp.raf.feature.signin

import com.pantrixapp.raf.core.designsystem.words.Localized
import com.pantrixapp.raf.core.designsystem.words.arabicCount

/** What the page to sign in on says. */
internal interface SignInWords {
    val who: String

    val words: String

    /** The way into the shop with no customer. */
    val guest: String

    /** What is said of a customer, by how they buy. */
    fun frequent(count: Int, number: String): String

    val new: String

    fun newOrders(count: Int, number: String): String

    val leaver: String

    val away: String

    val password: String

    val offline: String

    val offlineWords: String

    val failed: String

    val failedWords: String

    /** [name] is a first name: Emily. */
    fun enter(name: String): String

    /** The button while the server is asked. */
    val entering: String

    val retry: String
}

internal val signInWords = Localized<SignInWords>(EnSignInWords, TrSignInWords, ArSignInWords)

private object EnSignInWords : SignInWords {
    override val who = "Who shall we come in as?"
    override val words =
        "Raf is a sample shop. It does not ask for your name, your e-mail or your phone; " +
            "you come in as one of its ready customers."
    override val guest = "Look round as a guest"

    override fun frequent(count: Int, number: String): String =
        if (count == 1) "Buys often, $number order" else "Buys often, $number orders"

    override val new = "New here, no orders yet"

    override fun newOrders(count: Int, number: String): String =
        if (count == 1) "New here, $number order" else "New here, $number orders"

    override val leaver = "Leaves the cart halfway"
    override val away = "Has not been here for long"
    override val password = "The password comes with the account; you need not write it."
    override val offline = "No connection"
    override val offlineWords = "Signing in needs the internet. As a guest you can look round the shelf you saw last."
    override val failed = "We could not sign you in"
    override val failedWords = "The server is not answering now. Try again in a moment, or look round as a guest."

    override fun enter(name: String): String = "Come in as $name"

    override val entering = "Signing in"
    override val retry = "Try again"
}

private object TrSignInWords : SignInWords {
    override val who = "Kim olarak girelim?"
    override val words =
        "Raf örnek bir mağaza. Adını, e-postanı ya da telefonunu sormaz; hazır müşterilerden biriyle girersin."
    override val guest = "Üye olmadan gez"

    override fun frequent(count: Int, number: String): String = "Sık alışveriş yapan, $number sipariş"

    override val new = "Yeni üye, hiç siparişi yok"

    override fun newOrders(count: Int, number: String): String = "Yeni üye, $number sipariş"

    override val leaver = "Sepetini yarıda bırakan"
    override val away = "Uzun süredir gelmeyen"
    override val password = "Parola hesapla birlikte gelir, yazman gerekmez."
    override val offline = "Bağlantı yok"
    override val offlineWords = "Girmek için internet gerekir. Üye olmadan son gördüğün rafı gezebilirsin."
    override val failed = "Giriş yapılamadı"
    override val failedWords = "Sunucu şu an yanıt vermiyor. Birazdan yeniden dene ya da üye olmadan gez."

    override fun enter(name: String): String = "$name olarak gir"

    override val entering = "Giriliyor"
    override val retry = "Yeniden dene"
}

private object ArSignInWords : SignInWords {
    override val who = "بأي حساب تدخل؟"
    override val words = "راف متجر تجريبي لا يسأل عن اسمك أو بريدك أو هاتفك، بل تدخل بحساب جاهز."
    override val guest = "تصفح دون حساب"

    override fun frequent(count: Int, number: String): String = arabicCount(
        count,
        zero = "تسوّق متكرر، دون طلبات",
        one = "تسوّق متكرر، طلب واحد",
        two = "تسوّق متكرر، طلبان",
        few = "تسوّق متكرر، $number طلبات",
        many = "تسوّق متكرر، $number طلبًا",
        other = "تسوّق متكرر، $number طلب"
    )

    override val new = "عضوية جديدة دون طلبات"

    override fun newOrders(count: Int, number: String): String = arabicCount(
        count,
        zero = "عضوية جديدة دون طلبات",
        one = "عضوية جديدة، طلب واحد",
        two = "عضوية جديدة، طلبان",
        few = "عضوية جديدة، $number طلبات",
        many = "عضوية جديدة، $number طلبًا",
        other = "عضوية جديدة، $number طلب"
    )

    override val leaver = "سلة متروكة قبل الدفع"
    override val away = "غياب منذ مدة"
    override val password = "كلمة المرور مرفقة بالحساب، لا حاجة إلى كتابتها."
    override val offline = "لا يوجد اتصال"
    override val offlineWords = "يحتاج الدخول إلى الإنترنت. يمكنك تصفح آخر رف رأيته دون حساب."
    override val failed = "تعذّر تسجيل الدخول"
    override val failedWords = "الخادم لا يستجيب الآن. حاول بعد قليل أو تصفح دون حساب."

    override fun enter(name: String): String = "الدخول باسم $name"

    override val entering = "جارٍ الدخول"
    override val retry = "أعد المحاولة"
}

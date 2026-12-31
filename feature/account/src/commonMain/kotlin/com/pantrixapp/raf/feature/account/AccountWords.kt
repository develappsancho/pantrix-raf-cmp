package com.pantrixapp.raf.feature.account

import com.pantrixapp.raf.core.designsystem.words.Localized
import com.pantrixapp.raf.core.designsystem.words.arabicCount

/** What the account and the saved cards say. */
internal interface AccountWords {
    /** The page's title. */
    val account: String

    val guest: String

    val guestWords: String

    val signIn: String

    val customerNew: String

    fun customer(count: Int, number: String): String

    /** The switch that lets the app be measured. */
    val consent: String

    val consentOn: String

    val consentOff: String

    /** The question as the app is opened for the first time. */
    val ask: String

    val askWords: String

    val askMeasured: String

    val askMeasuredWords: String

    val askUnmeasured: String

    val askUnmeasuredWords: String

    val askLater: String

    /** Where the switch is. */
    val askLaterWords: String

    val allow: String

    val deny: String

    val cards: String

    val language: String

    val appearance: String

    val signOut: String

    /** [version] is the app's version: 1.0.0. */
    fun about(version: String): String

    val done: String

    /** Closes the list of what is measured. */
    val understood: String

    /** The languages as the one the app speaks calls them. */
    val turkish: String

    val english: String

    val arabic: String

    val asSystem: String

    val asSystemWords: String

    val light: String

    val dark: String

    val signOutAsk: String

    /** [name] is a first name. */
    fun signOutWords(name: String): String

    val stay: String

    val stopAsk: String

    val stopWords: String

    val stop: String

    val leaveOn: String

    /** [month] is a month: 08 / 29. */
    fun cardUntil(month: String): String

    fun cardUntilDeclined(month: String): String

    /** The bin beside a card, for a screen reader. [card] is its last four digits. */
    fun cardDelete(card: String): String

    val cardDeleteAsk: String

    fun cardDeleteWords(card: String): String

    val cardDeleteYes: String

    val cardDeleteNo: String

    val cardAdd: String

    val cardSave: String

    val cardsNone: String

    val cardsNoneWords: String

    val cardsNote: String

    val cardsNoteWords: String

    val cardTest: String

    val cardTestWords: String
}

internal val accountWords = Localized<AccountWords>(EnAccountWords, TrAccountWords, ArAccountWords)

private object EnAccountWords : AccountWords {
    override val account = "Account"
    override val guest = "You are looking round as a guest"
    override val guestWords = "Choose one of the ready customers to place an order."
    override val signIn = "Sign in"
    override val customerNew = "Sample customer, no orders yet"

    override fun customer(count: Int, number: String): String =
        if (count == 1) "Sample customer, $number order" else "Sample customer, $number orders"

    override val consent = "Data consent"
    override val consentOn = "Pages, times and faults"
    override val consentOff = "Off, nothing is measured"
    override val ask = "May we measure how Raf runs?"
    override val askWords =
        "We would like to measure how Raf runs, to make it faster and to find its faults. " +
            "If you don’t allow it, no measuring begins."
    override val askMeasured = "What we measure"
    override val askMeasuredWords = "The pages you open, waiting times, faults"
    override val askUnmeasured = "What we don’t"
    override val askUnmeasuredWords = "Your card number, password and payment page"
    override val askLater = "You can change your mind"
    override val askLaterWords = "Account, Data consent"
    override val allow = "Allow"
    override val deny = "Don’t allow"
    override val cards = "Saved cards"
    override val language = "Language"
    override val appearance = "Appearance"
    override val signOut = "Sign out"

    override fun about(version: String): String = "Raf $version is a sample app, and no real shop"

    override val done = "Done"
    override val understood = "I see"
    override val turkish = "Turkish"
    override val english = "English"
    override val arabic = "Arabic, from right to left"
    override val asSystem = "As the system"
    override val asSystemWords = "Follows the device"
    override val light = "Light"
    override val dark = "Dark"
    override val signOutAsk = "Sign out?"

    override fun signOutWords(name: String): String =
        "Your cart and your orders stay on this device; you see them as you come in as $name again."

    override val stay = "Stay"
    override val stopAsk = "Stop measuring?"
    override val stopWords =
        "Nothing is measured from now on. What was measured before may have been sent. " +
            "You can allow it again whenever you like."
    override val stop = "Stop measuring"
    override val leaveOn = "Leave it on"

    override fun cardUntil(month: String): String = "Good until $month"

    override fun cardUntilDeclined(month: String): String = "Good until $month, turned down"

    override fun cardDelete(card: String): String = "Delete the card $card"

    override val cardDeleteAsk = "Delete the card?"

    override fun cardDeleteWords(card: String): String = "$card goes from this device. Your past orders do not change."

    override val cardDeleteYes = "Delete the card"
    override val cardDeleteNo = "Keep it"
    override val cardAdd = "Add a card"
    override val cardSave = "Save the card"
    override val cardsNone = "No saved cards"
    override val cardsNoneWords = "A card you add here is ready as you pay."
    override val cardsNote = "On this device alone"
    override val cardsNoteWords =
        "These are sample cards. Of a number only the last four digits are kept, and they are not measured."
    override val cardTest = "A test card alone"
    override val cardTestWords = "Raf is a sample shop and takes no real card. A test card is filled in."
}

private object TrAccountWords : AccountWords {
    override val account = "Hesap"
    override val guest = "Üye olmadan geziyorsun"
    override val guestWords = "Sipariş vermek için hazır müşterilerden birini seç."
    override val signIn = "Giriş yap"
    override val customerNew = "Örnek müşteri, siparişi yok"

    override fun customer(count: Int, number: String): String = "Örnek müşteri, $number sipariş"

    override val consent = "Veri izni"
    override val consentOn = "Ekranlar, süreler ve hatalar"
    override val consentOff = "Kapalı, hiçbir şey ölçülmüyor"
    override val ask = "Ölçmemize izin verir misin?"
    override val askWords =
        "Raf’ı hızlandırmak ve hatalarını bulmak için nasıl çalıştığını ölçmek istiyoruz. " +
            "İzin vermezsen ölçüm başlamaz."
    override val askMeasured = "Ölçülen"
    override val askMeasuredWords = "Gezdiğin ekranlar, bekleme süreleri, hatalar"
    override val askUnmeasured = "Ölçülmeyen"
    override val askUnmeasuredWords = "Kart numaran, parolan ve ödeme ekranın"
    override val askLater = "Fikrini değiştirebilirsin"
    override val askLaterWords = "Hesap, Veri izni"
    override val allow = "İzin ver"
    override val deny = "İzin verme"
    override val cards = "Kayıtlı kartlar"
    override val language = "Dil"
    override val appearance = "Görünüm"
    override val signOut = "Çıkış yap"

    override fun about(version: String): String = "Raf $version örnek bir uygulamadır, gerçek bir mağaza değildir"

    override val done = "Tamam"
    override val understood = "Anladım"
    override val turkish = "Türkiye"
    override val english = "İngilizce"
    override val arabic = "Arapça, sağdan sola"
    override val asSystem = "Sistemle aynı"
    override val asSystemWords = "Cihazın ayarını izler"
    override val light = "Açık"
    override val dark = "Koyu"
    override val signOutAsk = "Çıkış yapılsın mı?"

    override fun signOutWords(name: String): String =
        "Sepetin ve siparişlerin bu cihazda kalır, $name olarak yeniden girince görürsün."

    override val stay = "Vazgeç"
    override val stopAsk = "Ölçüm kapansın mı?"
    override val stopWords =
        "Bundan sonra hiçbir şey ölçülmez. Daha önce ölçülenler gönderilmiş olabilir. İstediğin an yeniden açarsın."
    override val stop = "Ölçümü kapat"
    override val leaveOn = "Açık kalsın"

    override fun cardUntil(month: String): String = "Son kullanma $month"

    override fun cardUntilDeclined(month: String): String = "Son kullanma $month, onaylanmadı"

    override fun cardDelete(card: String): String = "$card kartını sil"

    override val cardDeleteAsk = "Kart silinsin mi?"

    override fun cardDeleteWords(card: String): String = "$card bu cihazdan silinir. Geçmiş siparişlerin değişmez."

    override val cardDeleteYes = "Kartı sil"
    override val cardDeleteNo = "Vazgeç"
    override val cardAdd = "Kart ekle"
    override val cardSave = "Kartı kaydet"
    override val cardsNone = "Kayıtlı kart yok"
    override val cardsNoneWords = "Buraya eklediğin kart, öderken hazır olur."
    override val cardsNote = "Yalnızca bu cihazda"
    override val cardsNoteWords = "Bunlar örnek kartlar. Numaranın yalnızca son dört hanesi saklanır ve ölçüme girmez."
    override val cardTest = "Yalnızca test kartı"
    override val cardTestWords = "Raf örnek bir mağaza, gerçek kart kabul etmez. Test kartı hazır geldi."
}

private object ArAccountWords : AccountWords {
    override val account = "الحساب"
    override val guest = "تتصفح دون حساب"
    override val guestWords = "اختر أحد الحسابات الجاهزة لتقديم طلب."
    override val signIn = "تسجيل الدخول"
    override val customerNew = "حساب تجريبي دون طلبات"

    override fun customer(count: Int, number: String): String = arabicCount(
        count,
        zero = "حساب تجريبي دون طلبات",
        one = "حساب تجريبي، طلب واحد",
        two = "حساب تجريبي، طلبان",
        few = "حساب تجريبي، $number طلبات",
        many = "حساب تجريبي، $number طلبًا",
        other = "حساب تجريبي، $number طلب"
    )

    override val consent = "إذن البيانات"
    override val consentOn = "الشاشات والأوقات والأخطاء"
    override val consentOff = "متوقف، لا شيء يُقاس"
    override val ask = "هل تسمح لنا بالقياس؟"
    override val askWords =
        "نريد أن نقيس كيف يعمل رف لنجعله أسرع ونكتشف أخطاءه. إن لم تسمح فلن يبدأ القياس."
    override val askMeasured = "ما نقيسه"
    override val askMeasuredWords = "الشاشات التي تزورها وأوقات الانتظار والأخطاء"
    override val askUnmeasured = "ما لا نقيسه"
    override val askUnmeasuredWords = "رقم بطاقتك وكلمة مرورك وشاشة الدفع"
    override val askLater = "يمكنك تغيير رأيك"
    override val askLaterWords = "الحساب، إذن البيانات"
    override val allow = "أسمح"
    override val deny = "لا أسمح"
    override val cards = "البطاقات المحفوظة"
    override val language = "اللغة"
    override val appearance = "المظهر"
    override val signOut = "تسجيل الخروج"

    override fun about(version: String): String = "راف $version تطبيق تجريبي وليس متجرًا حقيقيًا"

    override val done = "تم"
    override val understood = "فهمت"
    override val turkish = "التركية"
    override val english = "الإنجليزية"
    override val arabic = "العربية، من اليمين إلى اليسار"
    override val asSystem = "مثل النظام"
    override val asSystemWords = "يتبع إعداد الجهاز"
    override val light = "فاتح"
    override val dark = "داكن"
    override val signOutAsk = "تسجيل الخروج؟"

    override fun signOutWords(name: String): String =
        "تبقى سلتك وطلباتك على هذا الجهاز، وتراها عند الدخول باسم $name من جديد."

    override val stay = "إلغاء"
    override val stopAsk = "إيقاف القياس؟"
    override val stopWords = "لن يُقاس شيء بعد الآن. ما قيس من قبل ربما أُرسل. يمكنك السماح به من جديد متى شئت."
    override val stop = "إيقاف القياس"
    override val leaveOn = "اتركه يعمل"

    override fun cardUntil(month: String): String = "تنتهي في $month"

    override fun cardUntilDeclined(month: String): String = "تنتهي في $month، لم تُقبل"

    override fun cardDelete(card: String): String = "حذف البطاقة $card"

    override val cardDeleteAsk = "حذف البطاقة؟"

    override fun cardDeleteWords(card: String): String = "تُحذف $card من هذا الجهاز. طلباتك السابقة لا تتغير."

    override val cardDeleteYes = "حذف البطاقة"
    override val cardDeleteNo = "إلغاء"
    override val cardAdd = "إضافة بطاقة"
    override val cardSave = "حفظ البطاقة"
    override val cardsNone = "لا بطاقات محفوظة"
    override val cardsNoneWords = "البطاقة التي تضيفها هنا تكون جاهزة عند الدفع."
    override val cardsNote = "على هذا الجهاز فقط"
    override val cardsNoteWords = "هذه بطاقات تجريبية. لا يُحفظ من الرقم إلا آخر أربعة أرقام، ولا تدخل في القياس."
    override val cardTest = "بطاقة اختبار فقط"
    override val cardTestWords = "راف متجر تجريبي لا يقبل البطاقات الحقيقية. بطاقة الاختبار جاهزة."
}

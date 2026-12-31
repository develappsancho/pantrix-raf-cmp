package com.pantrixapp.raf.feature.stockroom

import com.pantrixapp.raf.core.designsystem.words.Localized
import com.pantrixapp.raf.core.designsystem.words.arabicCount

/** What the stockroom says. */
internal interface StockroomWords {
    /** The page behind the scenes where a presenter sets what goes wrong. */
    val stockroom: String

    /** The cross, for a screen reader. */
    val close: String

    val measured: String

    val notMeasured: String

    /** At the end of the row that says whether the app is measured. */
    val demoServer: String

    /** Before the customer's name in Pantrix Console: raf-emilys. */
    val lookFor: String

    /** In that name's place. */
    val guest: String

    val copy: String

    /** The scenarios of the network, and the console's page of that name. */
    val network: String

    val faults: String

    val clear: String

    val clearAsk: String

    /** How many scenarios go. [number] is the count, written. */
    fun clearWords(count: Int, number: String): String

    val clearNo: String

    /** Over the names of the events. */
    val sends: String

    val belongsTo: String

    /** Over the pages of Pantrix Console where it is seen. */
    val inConsole: String

    /** The scenarios, and what each does in one line. */
    val slowAnswer: String

    val slowAnswerWords: String

    val serverError: String

    val serverErrorWords: String

    val expired: String

    val expiredWords: String

    val crash: String

    val crashWords: String

    val native: String

    val nativeWords: String

    val freeze: String

    val freezeWords: String

    val declined: String

    val declinedWords: String

    /** The button that sets a scenario and goes where it happens. */
    val playSlowAnswer: String

    val playServerError: String

    val playExpired: String

    val playCrash: String

    val playNative: String

    val playFreeze: String

    val playDeclined: String

    /** The steps of a scenario, and what is said of each. */
    val setIt: String

    val setAmber: String

    val setRed: String

    val setSignIn: String

    val openKitchen: String

    val openKitchenWords: String

    val goToProduct: String

    val goToProductWords: String

    val look: String

    val lookWords: String

    val again: String

    val againWords: String

    val waitMinute: String

    val waitMinuteWords: String

    val openAccount: String

    val openAccountWords: String

    val openOrders: String

    val openOrdersWords: String

    val closes: String

    val closesWords: String

    val closesNativeWords: String

    val reopen: String

    val reopenWords: String

    val openPhoto: String

    val openPhotoWords: String

    val reorder: String

    val reorderWords: String

    val touch: String

    val touchWords: String

    val wait: String

    val waitWords: String

    val pay: String

    val payWords: String

    val otherCard: String

    val otherCardWords: String

    /** The shop's page an event belongs to. */
    val pageKitchen: String

    val pageSearch: String

    val pageAccount: String

    val pageOrders: String

    val pagePhoto: String

    val pageCheckout: String

    /** What to look at on a page of the console. */
    val networkTime: String

    val networkStatus: String

    val networkRenewal: String

    val networkRequest: String

    val networkRequestWords: String

    val sessions: String

    val sessionsRequest: String

    val sessionsCrash: String

    val crashes: String

    val crashesAsHandled: String

    val crashesHandled: String

    val crashesStack: String

    val crashesSignal: String

    val crashesFreeze: String

    val users: String

    /** [id] is the name of who is in the shop in Pantrix Console: raf-emilys. */
    fun usersByName(id: String): String

    val usersByStockroom: String

    val performance: String

    val performanceWords: String

    val funnels: String

    val funnelsWords: String

    /** One's own Pantrix server. */
    val connect: String

    val connectWords: String

    val address: String

    val addressOpen: String

    val addressNone: String

    val key: String

    val keyHint: String

    val keyCi: String

    val keyNone: String

    val keyNote: String

    val keyNoteWords: String

    val toDemo: String

    val toDemoWords: String

    val save: String

    val saved: String

    val savedWords: String

    /** Once a server is saved: the app closes itself, for its events to go there as it is opened again. */
    val closeApp: String

    /** The same where an app cannot close itself: the stockroom alone is closed. */
    val done: String
}

internal val stockroomWords =
    Localized<StockroomWords>(EnStockroomWords, TrStockroomWords, ArStockroomWords)

private object EnStockroomWords : StockroomWords {
    override val stockroom = "Stockroom"
    override val close = "Back to the shop"
    override val measured = "Measuring is on"
    override val notMeasured = "Measuring is off"
    override val demoServer = "the demo's server"
    override val lookFor = "Look for in the console"
    override val guest = "a guest"
    override val copy = "Copy the name"
    override val network = "Network"
    override val faults = "Faults"
    override val clear = "Take all down"
    override val clearAsk = "Take the scenarios down?"

    override fun clearWords(count: Int, number: String): String = if (count == 1) {
        "$number scenario goes, and the shop runs without a fault again. Events that were sent are not deleted."
    } else {
        "$number scenarios go, and the shop runs without a fault again. Events that were sent are not deleted."
    }

    override val clearNo = "Leave them"
    override val sends = "What the SDK sends"
    override val belongsTo = "The page it belongs to"
    override val inConsole = "In the console"
    override val slowAnswer = "Slow answer"
    override val slowAnswerWords = "Holds the kitchen's list for 3 seconds"
    override val serverError = "Server error"
    override val serverErrorWords = "A search returns 500"
    override val expired = "Expired sign-in"
    override val expiredWords = "Returns 401 after a minute"
    override val crash = "Crash"
    override val crashWords = "The app closes as the orders open"
    override val native = "Native crash"
    override val nativeWords = "Enlarging a photo closes the app"
    override val freeze = "Freeze"
    override val freezeWords = "Sorting freezes the app for 6 seconds"
    override val declined = "Declined card"
    override val declinedWords = "A payment returns 402"
    override val playSlowAnswer = "Set it and go to the kitchen"
    override val playServerError = "Set it and go to the search"
    override val playExpired = "Set it and go to the account"
    override val playCrash = "Set it and go to the orders"
    override val playNative = "Set it and go to a product"
    override val playFreeze = "Set it and go to the list"
    override val playDeclined = "Set it and go to the checkout"
    override val setIt = "Set the scenario"
    override val setAmber = "An amber dot is lit on the stockroom's button"
    override val setRed = "A red dot is lit on the stockroom's button"
    override val setSignIn = "The sign-in is given one minute"
    override val openKitchen = "Open the kitchen"
    override val openKitchenWords = "The list comes 3 seconds late"
    override val goToProduct = "Go to a product"
    override val goToProductWords = "The events go within 10 seconds"
    override val look = "Look for something"
    override val lookWords = "The server returns 500"
    override val again = "Try it again"
    override val againWords = "The second request is recorded too"
    override val waitMinute = "Wait a minute"
    override val waitMinuteWords = "The sign-in's key runs out"
    override val openAccount = "Open the account"
    override val openAccountWords = "The server returns 401, and the key is renewed"
    override val openOrders = "Open the orders"
    override val openOrdersWords = "An order with a broken date is read"
    override val closes = "The app closes"
    override val closesWords = "The crash is written to the device at once"
    override val closesNativeWords = "On Android the system's record of it is read"
    override val reopen = "Open Raf again"
    override val reopenWords = "The report that waits is sent"
    override val openPhoto = "Open a product's photo"
    override val openPhotoWords = "C code touches memory that is not its own"
    override val reorder = "Change the order"
    override val reorderWords = "The main thread is held for 6 seconds"
    override val touch = "Touch the screen"
    override val touchWords = "The app does not answer"
    override val wait = "Wait"
    override val waitWords = "The list is ordered, and the event goes"
    override val pay = "Pay"
    override val payWords = "The server returns 402"
    override val otherCard = "Try another card"
    override val otherCardWords = "Or go back to the cart, for the funnel to be left halfway"
    override val pageKitchen = "Kitchen"
    override val pageSearch = "Search"
    override val pageAccount = "Account"
    override val pageOrders = "Orders"
    override val pagePhoto = "Photo"
    override val pageCheckout = "Checkout"
    override val networkTime = "The endpoint's time and its share"
    override val networkStatus = "The status and the share of errors"
    override val networkRenewal = "401, and after it the request that renews"
    override val networkRequest = "Network, a request"
    override val networkRequestWords = "Its keys are masked"
    override val sessions = "Sessions"
    override val sessionsRequest = "Where the request is on the timeline"
    override val sessionsCrash = "The timeline up to the crash, page by page"
    override val crashes = "Crashes"
    override val crashesAsHandled = "As an error that was handled"
    override val crashesHandled = "An error that was handled"
    override val crashesStack = "The stack, the line, the version, who was met by it"
    override val crashesSignal = "The signal, the address and the library"
    override val crashesFreeze = "As a freeze, with the main thread's stack"
    override val users = "Users"

    override fun usersByName(id: String): String = "Look for $id"

    override val usersByStockroom = "By the name in the stockroom"
    override val performance = "Performance"
    override val performanceWords = "That page's times"
    override val funnels = "Funnels"
    override val funnelsWords = "What is lost at the payment"
    override val connect = "Connect to a server"
    override val connectWords = "For the events to go to your own Pantrix, write its address and the project's SDK key."
    override val address = "The server's address"
    override val addressOpen = "The address has to begin with https"
    override val addressNone = "Write the whole address, with https"
    override val key = "SDK key"
    override val keyHint = "It begins with px_"
    override val keyCi = "This is a CI key; an SDK key begins with px_"
    override val keyNone = "An SDK key begins with px_"
    override val keyNote = "The key is kept encrypted on the device"
    override val keyNoteWords = "It can send events to that project alone. Do not write a CI key here."
    override val toDemo = "Back to the demo's server"
    override val toDemoWords = "Raf's own project"
    override val save = "Save"
    override val saved = "Saved"
    override val savedWords = "Once Raf is closed and opened again, its events go to this server."
    override val closeApp = "Close Raf"
    override val done = "Done"
}

private object TrStockroomWords : StockroomWords {
    override val stockroom = "Depo"
    override val close = "Mağazaya dön"
    override val measured = "Ölçüm açık"
    override val notMeasured = "Ölçüm kapalı"
    override val demoServer = "demo sunucusu"
    override val lookFor = "Konsolda ara"
    override val guest = "üye değil"
    override val copy = "Kimliği kopyala"
    override val network = "Ağ"
    override val faults = "Hata"
    override val clear = "Hepsini kaldır"
    override val clearAsk = "Senaryolar kaldırılsın mı?"

    override fun clearWords(count: Int, number: String): String =
        "Kurulu $number senaryo kalkar, mağaza yeniden sorunsuz çalışır. Gönderilen olaylar silinmez."

    override val clearNo = "Vazgeç"
    override val sends = "SDK’nın yolladığı"
    override val belongsTo = "Bağlı olduğu ekran"
    override val inConsole = "Konsolda"
    override val slowAnswer = "Yavaş yanıt"
    override val slowAnswerWords = "Mutfak listesi 3 saniye bekletir"
    override val serverError = "Sunucu hatası"
    override val serverErrorWords = "Arama 500 döner"
    override val expired = "Biten oturum"
    override val expiredWords = "Bir dakika sonra 401 döner"
    override val crash = "Çökme"
    override val crashWords = "Siparişler açılınca uygulama kapanır"
    override val native = "Native çökme"
    override val nativeWords = "Fotoğraf büyütülünce kapanır"
    override val freeze = "Donma"
    override val freezeWords = "Sıralama ekranı 6 saniye kilitler"
    override val declined = "Kart reddi"
    override val declinedWords = "Ödeme 402 döner"
    override val playSlowAnswer = "Kur ve Mutfak’a git"
    override val playServerError = "Kur ve aramaya git"
    override val playExpired = "Kur ve Hesap’a git"
    override val playCrash = "Kur ve Siparişler’e git"
    override val playNative = "Kur ve fotoğrafa git"
    override val playFreeze = "Kur ve sıralamaya git"
    override val playDeclined = "Kur ve ödemeye git"
    override val setIt = "Senaryoyu kur"
    override val setAmber = "Depo düğmesinde sarı nokta yanar"
    override val setRed = "Depo düğmesinde kırmızı nokta yanar"
    override val setSignIn = "Giriş 1 dakikalık açılır"
    override val openKitchen = "Mutfak’ı aç"
    override val openKitchenWords = "Liste 3 saniye geç gelir"
    override val goToProduct = "Bir ürüne geç"
    override val goToProductWords = "Olaylar 10 saniye içinde gider"
    override val look = "Bir şey ara"
    override val lookWords = "Sunucu 500 döner"
    override val again = "Yeniden dene"
    override val againWords = "İkinci istek de kayda geçer"
    override val waitMinute = "Bir dakika bekle"
    override val waitMinuteWords = "Giriş anahtarının süresi dolar"
    override val openAccount = "Hesap’ı aç"
    override val openAccountWords = "Sunucu 401 döner, anahtar yenilenir"
    override val openOrders = "Siparişler’i aç"
    override val openOrdersWords = "Tarihi bozuk bir sipariş okunur"
    override val closes = "Uygulama kapanır"
    override val closesWords = "Çökme o anda cihaza yazılır"
    override val closesNativeWords = "Android’de sistemin dökümü okunur"
    override val reopen = "Raf’ı yeniden aç"
    override val reopenWords = "Bekleyen rapor gönderilir"
    override val openPhoto = "Ürün fotoğrafını büyüt"
    override val openPhotoWords = "C kodu geçersiz belleğe dokunur"
    override val reorder = "Sıralamayı değiştir"
    override val reorderWords = "Ana iş parçacığı 6 saniye kilitlenir"
    override val touch = "Ekrana dokun"
    override val touchWords = "Uygulama yanıt vermez"
    override val wait = "Bekle"
    override val waitWords = "Liste sıralanır, olay gider"
    override val pay = "Öde"
    override val payWords = "Sunucu 402 döner"
    override val otherCard = "Başka kart dene"
    override val otherCardWords = "Ya da sepete dön, huni yarıda kalsın"
    override val pageKitchen = "Mutfak"
    override val pageSearch = "Ara"
    override val pageAccount = "Hesap"
    override val pageOrders = "Siparişler"
    override val pagePhoto = "Fotoğraf"
    override val pageCheckout = "Ödeme"
    override val networkTime = "Uç noktanın süresi ve payı"
    override val networkStatus = "Durum kodu ve hata oranı"
    override val networkRenewal = "401, ardından yenileme isteği"
    override val networkRequest = "Ağ, istek ayrıntısı"
    override val networkRequestWords = "Anahtarlar maskeli"
    override val sessions = "Oturumlar"
    override val sessionsRequest = "İsteğin zaman çizgisindeki yeri"
    override val sessionsCrash = "Çökmeye kadar ekran ekran zaman çizgisi"
    override val crashes = "Çökmeler"
    override val crashesAsHandled = "Ele alınmış hata olarak"
    override val crashesHandled = "Ele alınmış hata"
    override val crashesStack = "Yığın, satır, sürüm, etkilenen kullanıcı"
    override val crashesSignal = "Sinyal, adres ve kitaplık"
    override val crashesFreeze = "Donma olarak, ana iş parçacığının yığınıyla"
    override val users = "Kullanıcılar"

    override fun usersByName(id: String): String = "$id araması"

    override val usersByStockroom = "Depo’da yazan adla"
    override val performance = "Performans"
    override val performanceWords = "O ekranın süreleri"
    override val funnels = "Huniler"
    override val funnelsWords = "Ödeme adımında kayıp"
    override val connect = "Sunucuya bağla"
    override val connectWords =
        "Olaylar kendi Pantrix kurulumuna gitsin istiyorsan adresini ve projenin SDK anahtarını yaz."
    override val address = "Sunucu adresi"
    override val addressOpen = "Adres https ile başlamalı"
    override val addressNone = "Adresi https ile tam yaz"
    override val key = "SDK anahtarı"
    override val keyHint = "px_ ile başlar"
    override val keyCi = "Bu bir CI anahtarı, SDK anahtarı px_ ile başlar"
    override val keyNone = "SDK anahtarı px_ ile başlar"
    override val keyNote = "Anahtar cihazda şifreli durur"
    override val keyNoteWords = "Yalnızca o projeye olay yollayabilir. CI anahtarını buraya yazma."
    override val toDemo = "Demo sunucusuna dön"
    override val toDemoWords = "Raf’ın kendi projesi"
    override val save = "Kaydet"
    override val saved = "Kaydedildi"
    override val savedWords = "Raf’ı kapatıp açınca olaylar bu sunucuya gider."
    override val closeApp = "Raf’ı kapat"
    override val done = "Tamam"
}

private object ArStockroomWords : StockroomWords {
    override val stockroom = "المستودع"
    override val close = "العودة إلى المتجر"
    override val measured = "القياس يعمل"
    override val notMeasured = "القياس متوقف"
    override val demoServer = "خادم العرض"
    override val lookFor = "ابحث عنه في اللوحة"
    override val guest = "زائر"
    override val copy = "نسخ المعرّف"
    override val network = "الشبكة"
    override val faults = "الأخطاء"
    override val clear = "إزالة الكل"
    override val clearAsk = "إزالة السيناريوهات؟"

    override fun clearWords(count: Int, number: String): String = arabicCount(
        count,
        zero = "لا سيناريو لإزالته.",
        one = "يُزال سيناريو واحد ويعمل المتجر من جديد دون أخطاء. الأحداث المرسلة لا تُحذف.",
        two = "يُزال سيناريوهان ويعمل المتجر من جديد دون أخطاء. الأحداث المرسلة لا تُحذف.",
        few = "تُزال $number سيناريوهات ويعمل المتجر من جديد دون أخطاء. الأحداث المرسلة لا تُحذف.",
        many = "يُزال $number سيناريو ويعمل المتجر من جديد دون أخطاء. الأحداث المرسلة لا تُحذف.",
        other = "يُزال $number سيناريو ويعمل المتجر من جديد دون أخطاء. الأحداث المرسلة لا تُحذف."
    )

    override val clearNo = "إلغاء"
    override val sends = "ما ترسله الحزمة"
    override val belongsTo = "الشاشة المرتبطة به"
    override val inConsole = "في اللوحة"
    override val slowAnswer = "استجابة بطيئة"
    override val slowAnswerWords = "تتأخر قائمة المطبخ 3 ثوانٍ"
    override val serverError = "خطأ في الخادم"
    override val serverErrorWords = "يعيد البحث 500"
    override val expired = "جلسة منتهية"
    override val expiredWords = "يعيد 401 بعد دقيقة"
    override val crash = "انهيار"
    override val crashWords = "يُغلق التطبيق عند فتح الطلبات"
    override val native = "انهيار أصلي"
    override val nativeWords = "يُغلق عند تكبير الصورة"
    override val freeze = "تجمّد"
    override val freezeWords = "يجمّد الترتيب الشاشة 6 ثوانٍ"
    override val declined = "رفض البطاقة"
    override val declinedWords = "يعيد الدفع 402"
    override val playSlowAnswer = "فعّله وانتقل إلى المطبخ"
    override val playServerError = "فعّله وانتقل إلى البحث"
    override val playExpired = "فعّله وانتقل إلى الحساب"
    override val playCrash = "فعّله وانتقل إلى الطلبات"
    override val playNative = "فعّله وانتقل إلى الصورة"
    override val playFreeze = "فعّله وانتقل إلى الترتيب"
    override val playDeclined = "فعّله وانتقل إلى الدفع"
    override val setIt = "فعّل السيناريو"
    override val setAmber = "تضيء نقطة صفراء على زر المستودع"
    override val setRed = "تضيء نقطة حمراء على زر المستودع"
    override val setSignIn = "يُفتح الدخول لدقيقة واحدة"
    override val openKitchen = "افتح المطبخ"
    override val openKitchenWords = "تصل القائمة متأخرة 3 ثوانٍ"
    override val goToProduct = "انتقل إلى منتج"
    override val goToProductWords = "تُرسل الأحداث خلال 10 ثوانٍ"
    override val look = "ابحث عن شيء"
    override val lookWords = "يعيد الخادم 500"
    override val again = "أعد المحاولة"
    override val againWords = "يُسجَّل الطلب الثاني أيضًا"
    override val waitMinute = "انتظر دقيقة"
    override val waitMinuteWords = "تنتهي مدة مفتاح الدخول"
    override val openAccount = "افتح الحساب"
    override val openAccountWords = "يعيد الخادم 401 ويُجدَّد المفتاح"
    override val openOrders = "افتح الطلبات"
    override val openOrdersWords = "يُقرأ طلب تاريخه تالف"
    override val closes = "يُغلق التطبيق"
    override val closesWords = "يُكتب الانهيار على الجهاز فورًا"
    override val closesNativeWords = "يُقرأ سجل النظام على أندرويد"
    override val reopen = "افتح راف من جديد"
    override val reopenWords = "يُرسل التقرير المنتظر"
    override val openPhoto = "كبّر صورة المنتج"
    override val openPhotoWords = "تلمس شيفرة C ذاكرة غير صالحة"
    override val reorder = "غيّر الترتيب"
    override val reorderWords = "يتوقف الخيط الرئيسي 6 ثوانٍ"
    override val touch = "المس الشاشة"
    override val touchWords = "لا يستجيب التطبيق"
    override val wait = "انتظر"
    override val waitWords = "تُرتَّب القائمة ويُرسل الحدث"
    override val pay = "ادفع"
    override val payWords = "يعيد الخادم 402"
    override val otherCard = "جرّب بطاقة أخرى"
    override val otherCardWords = "أو عد إلى السلة ليبقى القمع في منتصفه"
    override val pageKitchen = "المطبخ"
    override val pageSearch = "بحث"
    override val pageAccount = "الحساب"
    override val pageOrders = "الطلبات"
    override val pagePhoto = "الصورة"
    override val pageCheckout = "الدفع"
    override val networkTime = "زمن نقطة النهاية ونصيبها"
    override val networkStatus = "رمز الحالة ونسبة الأخطاء"
    override val networkRenewal = "401 ثم طلب التجديد"
    override val networkRequest = "الشبكة، تفاصيل الطلب"
    override val networkRequestWords = "مفاتيحه مخفاة"
    override val sessions = "الجلسات"
    override val sessionsRequest = "موضع الطلب على الخط الزمني"
    override val sessionsCrash = "الخط الزمني حتى الانهيار شاشة بشاشة"
    override val crashes = "الانهيارات"
    override val crashesAsHandled = "كخطأ جرت معالجته"
    override val crashesHandled = "خطأ جرت معالجته"
    override val crashesStack = "المكدس والسطر والإصدار ومن تأثر به"
    override val crashesSignal = "الإشارة والعنوان والمكتبة"
    override val crashesFreeze = "كتجمّد مع مكدس الخيط الرئيسي"
    override val users = "المستخدمون"

    override fun usersByName(id: String): String = "ابحث عن $id"

    override val usersByStockroom = "بالاسم الموجود في المستودع"
    override val performance = "الأداء"
    override val performanceWords = "أزمنة تلك الشاشة"
    override val funnels = "الأقماع"
    override val funnelsWords = "ما يُفقد عند الدفع"
    override val connect = "الاتصال بخادم"
    override val connectWords = "لتذهب الأحداث إلى خادم Pantrix الخاص بك اكتب عنوانه ومفتاح SDK للمشروع."
    override val address = "عنوان الخادم"
    override val addressOpen = "يجب أن يبدأ العنوان بـ https"
    override val addressNone = "اكتب العنوان كاملًا مع https"
    override val key = "مفتاح SDK"
    override val keyHint = "يبدأ بـ px_"
    override val keyCi = "هذا مفتاح CI، ومفتاح SDK يبدأ بـ px_"
    override val keyNone = "يبدأ مفتاح SDK بـ px_"
    override val keyNote = "يُحفظ المفتاح مشفّرًا على الجهاز"
    override val keyNoteWords = "لا يرسل الأحداث إلا إلى ذلك المشروع. لا تكتب مفتاح CI هنا."
    override val toDemo = "العودة إلى خادم العرض"
    override val toDemoWords = "مشروع راف نفسه"
    override val save = "حفظ"
    override val saved = "تم الحفظ"
    override val savedWords = "بعد إغلاق راف وفتحه تذهب الأحداث إلى هذا الخادم."
    override val closeApp = "أغلق راف"
    override val done = "تم"
}

package com.pantrixapp.raf.feature.orders

import com.pantrixapp.raf.core.designsystem.words.Localized
import com.pantrixapp.raf.core.designsystem.words.arabicCount

/** What the orders and one of them say. */
internal interface OrdersWords {
    /** The page's title. */
    val orders: String

    /** Which orders are shown. */
    val all: String

    val onTheWay: String

    val deliveredOnes: String

    /** Orders on their way to the page, for a screen reader. */
    val loading: String

    val none: String

    val noneWords: String

    val toShelf: String

    val failed: String

    val failedWords: String

    val retry: String

    val noneDelivered: String

    val noneOnTheWay: String

    /** The rest is under [all]. */
    val others: String

    val seeAll: String

    /** The title of the page with one order. */
    val order: String

    /** Two things said of one order: its day and how much is in it, its day and the time. */
    fun pair(one: String, other: String): String

    val today: String

    val yesterday: String

    /** A day without its name: [month] is the month's. */
    fun date(day: String, month: String): String

    val delivered: String

    val arrivesToday: String

    val arrivesTomorrow: String

    fun arrivesOn(weekday: String): String

    fun inTheMorning(date: String): String

    val stepReceived: String

    val stepOffTheShelf: String

    val stepOnTheRound: String

    val stepDelivered: String

    val goodsFailed: String

    /** In the place of a product's name, once it has left the shelf. */
    val gone: String

    fun pieces(count: Int, number: String): String

    val shipping: String

    /** [digits] is the last four of a card's number. */
    fun paidCard(digits: String): String

    val paidAtDoor: String

    val toPay: String
}

internal val ordersWords = Localized<OrdersWords>(EnOrdersWords, TrOrdersWords, ArOrdersWords)

private object EnOrdersWords : OrdersWords {
    override val orders = "Orders"
    override val all = "All"
    override val onTheWay = "On the way"
    override val deliveredOnes = "Delivered"
    override val loading = "Your orders are loading"
    override val none = "You have no orders yet"
    override val noneWords = "Place your first one, and follow its way from here."
    override val toShelf = "Look round the shelf"
    override val failed = "Your orders did not come"
    override val failedWords = "We could not read what the products are. Your orders are on your device."
    override val retry = "Try again"
    override val noneDelivered = "Nothing was delivered yet"
    override val noneOnTheWay = "Nothing is on its way"
    override val others = "Your other orders are under All."
    override val seeAll = "See all of them"
    override val order = "Order"

    override fun pair(one: String, other: String): String = "$one, $other"

    override val today = "Today"
    override val yesterday = "Yesterday"

    override fun date(day: String, month: String): String = "$month $day"

    override val delivered = "Delivered"
    override val arrivesToday = "At your door today"
    override val arrivesTomorrow = "At your door tomorrow"

    override fun arrivesOn(weekday: String): String = "At your door on $weekday"

    override fun inTheMorning(date: String): String = "In the morning of $date"

    override val stepReceived = "Order received"
    override val stepOffTheShelf = "Off the shelf"
    override val stepOnTheRound = "Out to be delivered"
    override val stepDelivered = "At your door"
    override val goodsFailed = "We could not read what was in it. The order is on your device."
    override val gone = "No longer on the shelf"

    override fun pieces(count: Int, number: String): String = if (count == 1) "$number piece" else "$number pieces"

    override val shipping = "Shipping"

    override fun paidCard(digits: String): String = "Paid, card •• $digits"

    override val paidAtDoor = "Paid at the door"
    override val toPay = "To pay at the door"
}

private object TrOrdersWords : OrdersWords {
    override val orders = "Siparişler"
    override val all = "Hepsi"
    override val onTheWay = "Yolda"
    override val deliveredOnes = "Teslim edilen"
    override val loading = "Siparişler yükleniyor"
    override val none = "Daha siparişin yok"
    override val noneWords = "İlk siparişini verince yolculuğunu buradan izlersin."
    override val toShelf = "Rafı gez"
    override val failed = "Siparişlerin gelmedi"
    override val failedWords = "Ürünlerin bilgisini okuyamadık. Siparişlerin cihazında duruyor."
    override val retry = "Yeniden dene"
    override val noneDelivered = "Teslim edilen siparişin yok"
    override val noneOnTheWay = "Yolda siparişin yok"
    override val others = "Öteki siparişlerin Hepsi’nde."
    override val seeAll = "Hepsini gör"
    override val order = "Sipariş"

    override fun pair(one: String, other: String): String = "$one, $other"

    override val today = "Bugün"
    override val yesterday = "Dün"

    override fun date(day: String, month: String): String = "$day $month"

    override val delivered = "Teslim edildi"
    override val arrivesToday = "Bugün kapında"
    override val arrivesTomorrow = "Yarın kapında"

    override fun arrivesOn(weekday: String): String = "$weekday kapında"

    override fun inTheMorning(date: String): String = "$date sabahı"

    override val stepReceived = "Sipariş alındı"
    override val stepOffTheShelf = "Raftan çıktı"
    override val stepOnTheRound = "Dağıtımda"
    override val stepDelivered = "Kapında"
    override val goodsFailed = "İçindekileri okuyamadık. Sipariş cihazında duruyor."
    override val gone = "Artık rafta yok"

    override fun pieces(count: Int, number: String): String = "$number adet"

    override val shipping = "Kargo"

    override fun paidCard(digits: String): String = "Ödenen, kart •• $digits"

    override val paidAtDoor = "Kapıda ödenen"
    override val toPay = "Kapıda ödenecek"
}

private object ArOrdersWords : OrdersWords {
    override val orders = "الطلبات"
    override val all = "الكل"
    override val onTheWay = "في الطريق"
    override val deliveredOnes = "المسلَّمة"
    override val loading = "جارٍ تحميل الطلبات"
    override val none = "لا طلبات لديك بعد"
    override val noneWords = "عندما تقدّم أول طلب تتابع رحلته من هنا."
    override val toShelf = "تصفّح الرف"
    override val failed = "لم تصل طلباتك"
    override val failedWords = "تعذّرت قراءة معلومات المنتجات. طلباتك محفوظة على جهازك."
    override val retry = "أعد المحاولة"
    override val noneDelivered = "لم يُسلَّم شيء بعد"
    override val noneOnTheWay = "لا شيء في الطريق"
    override val others = "طلباتك الأخرى ضمن «الكل»."
    override val seeAll = "عرض الكل"
    override val order = "الطلب"

    override fun pair(one: String, other: String): String = "$one، $other"

    override val today = "اليوم"
    override val yesterday = "أمس"

    override fun date(day: String, month: String): String = "$day $month"

    override val delivered = "تم التسليم"
    override val arrivesToday = "يصلك اليوم"
    override val arrivesTomorrow = "يصلك غدًا"

    override fun arrivesOn(weekday: String): String = "يصلك $weekday"

    override fun inTheMorning(date: String): String = "صباح $date"

    override val stepReceived = "تم استلام الطلب"
    override val stepOffTheShelf = "خرج من الرف"
    override val stepOnTheRound = "قيد التوصيل"
    override val stepDelivered = "عند بابك"
    override val goodsFailed = "تعذّرت قراءة محتوياته. الطلب محفوظ على جهازك."
    override val gone = "لم يعد على الرف"

    override fun pieces(count: Int, number: String): String = arabicCount(
        count,
        zero = "لا قطع",
        one = "قطعة واحدة",
        two = "قطعتان",
        few = "$number قطع",
        many = "$number قطعة",
        other = "$number قطعة"
    )

    override val shipping = "الشحن"

    override fun paidCard(digits: String): String = "المدفوع، بطاقة •• $digits"

    override val paidAtDoor = "دُفع عند الاستلام"
    override val toPay = "يُدفع عند الاستلام"
}

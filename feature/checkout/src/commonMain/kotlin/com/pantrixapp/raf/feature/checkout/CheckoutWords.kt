package com.pantrixapp.raf.feature.checkout

import com.pantrixapp.raf.core.designsystem.words.Localized

/** What the checkout says, and the page of an order that was placed. */
internal interface CheckoutWords {
    /** The page's title. */
    val checkout: String

    /** The three steps, over the page. */
    val stepAddress: String

    val stepCard: String

    val stepDone: String

    /**
     * The same for a screen reader. [name] is the step's name, [number] which one it is and [count] how many there
     * are.
     */
    fun step(name: String, number: String, count: String): String

    /** The first step, pressed from the second, for a screen reader. */
    val toAddress: String

    /** Choosing an address. */
    val where: String

    val newAddress: String

    val threeDays: String

    /** [price] is a price, [from] whole dollars. */
    fun shippingCosts(price: String, from: String): String

    /** [from] is whole dollars. */
    fun shippingFree(from: String): String

    val toCard: String

    /** Writing a new address: its fields, what they may look like, and what is wrong with what was written. */
    val addressWarning: String

    val addressName: String

    val addressNameHint: String

    val addressNameFault: String

    val addressStreet: String

    val addressStreetHint: String

    val addressStreetFault: String

    val addressCity: String

    val addressCityHint: String

    val addressCityFault: String

    val addressPostcode: String

    val addressPostcodeFault: String

    val keepAddress: String

    /** Paying with a card. */
    val whichCard: String

    val cardWarning: String

    /** [month] is a month: 08 / 29. */
    fun cardUntil(month: String): String

    fun cardUntilDeclined(month: String): String

    val anotherCard: String

    /** What is not measured, by the SDK that measures the app. */
    val notMeasured: String

    val notMeasuredWords: String

    val shipping: String

    /** [price] is a price. */
    fun pay(price: String): String

    val offline: String

    val offlineWords: String

    /** The bank is asked. */
    val paying: String

    val payingWords: String

    /** The bank said no. */
    val declined: String

    val declinedWords: String

    /** [digits] is the last four digits of a card. */
    fun savedCard(digits: String): String

    val atTheDoor: String

    val atTheDoorWords: String

    val retry: String

    val toCart: String

    /** The bank did not say whether the money was taken. */
    val unanswered: String

    val unansweredWords: String

    val toOrders: String

    /** Asked before a card that was written is forgotten. */
    val leaveTitle: String

    val leaveWords: String

    val stay: String

    val leave: String

    /** The page of an order that was just placed. */
    val ordered: String

    val close: String

    val onItsWay: String

    /** [day] is a day: Wednesday, December 30. */
    fun arrives(day: String): String

    val order: String

    val paid: String

    val card: String

    val toPay: String

    val follow: String

    val toShop: String
}

internal val checkoutWords = Localized<CheckoutWords>(EnCheckoutWords, TrCheckoutWords, ArCheckoutWords)

private object EnCheckoutWords : CheckoutWords {
    override val checkout = "Checkout"
    override val stepAddress = "Address"
    override val stepCard = "Card"
    override val stepDone = "Done"

    override fun step(name: String, number: String, count: String): String = "Step $name, $number of $count"

    override val toAddress = "Back to the address"
    override val where = "Where should it go?"
    override val newAddress = "New address"
    override val threeDays = "At your door in three working days"

    override fun shippingCosts(price: String, from: String): String = "Shipping is $price, and free over \$$from"

    override fun shippingFree(from: String): String = "Shipping is free, as it is over \$$from"

    override val toCard = "On to the card"
    override val addressWarning = "Raf is a sample shop. Do not write your real address."
    override val addressName = "Name of the address"
    override val addressNameHint = "Summer house"
    override val addressNameFault = "Give it a name"
    override val addressStreet = "Street and number"
    override val addressStreetHint = "12 Plane Street, say"
    override val addressStreetFault = "Write the street and the number"
    override val addressCity = "City"
    override val addressCityHint = "Sampleton"
    override val addressCityFault = "Write the city"
    override val addressPostcode = "Postcode"
    override val addressPostcodeFault = "It has five digits"
    override val keepAddress = "Keep it"
    override val whichCard = "Which card?"
    override val cardWarning = "Raf is a sample shop and takes no real card. A test card is filled in."

    override fun cardUntil(month: String): String = "Good until $month"

    override fun cardUntilDeclined(month: String): String = "Good until $month, turned down"

    override val anotherCard = "Another card"
    override val notMeasured = "This page is not measured"
    override val notMeasuredWords = "Your card is not recorded, and it is masked in the payment's request."
    override val shipping = "Shipping"

    override fun pay(price: String): String = "Pay $price"

    override val offline = "No connection"
    override val offlineWords = "The payment was not sent, and nothing was taken."
    override val paying = "Taking your payment"
    override val payingWords = "We are waiting for the bank. Do not close this page."
    override val declined = "The card was not accepted"
    override val declinedWords = "The bank did not allow this payment. Nothing was taken, and your cart is as it was."

    override fun savedCard(digits: String): String = "Saved card •• $digits"

    override val atTheDoor = "Pay at the door"
    override val atTheDoorWords = "By card or in cash, as you take it"
    override val retry = "Try again"
    override val toCart = "Back to the cart"
    override val unanswered = "The bank did not answer in time"
    override val unansweredWords =
        "We do not know whether the money was taken. Look at your orders before " +
            "you try again: if it is there, the payment went through."
    override val toOrders = "Look at your orders"
    override val leaveTitle = "Leave the checkout?"
    override val leaveWords = "Your cart stays, and the card you wrote is forgotten."
    override val stay = "Go on paying"
    override val leave = "Leave"
    override val ordered = "Order received"
    override val close = "Close"
    override val onItsWay = "Off the shelf, on its way"

    override fun arrives(day: String): String = "It will be at your door on $day."

    override val order = "Order"
    override val paid = "Paid"
    override val card = "Card"
    override val toPay = "To pay at the door"
    override val follow = "Follow the order"
    override val toShop = "Back to the shop"
}

private object TrCheckoutWords : CheckoutWords {
    override val checkout = "Ödeme"
    override val stepAddress = "Adres"
    override val stepCard = "Kart"
    override val stepDone = "Onay"

    override fun step(name: String, number: String, count: String): String = "Adım $name, $count adımdan $number."

    override val toAddress = "Adrese dön"
    override val where = "Nereye gelsin?"
    override val newAddress = "Yeni adres"
    override val threeDays = "Üç iş gününde kapında"

    override fun shippingCosts(price: String, from: String): String = "Kargo $price, $from \$ üstü ücretsiz"

    override fun shippingFree(from: String): String = "$from \$ üstü olduğu için kargo ücretsiz"

    override val toCard = "Karta geç"
    override val addressWarning = "Raf örnek bir mağaza. Gerçek adresini yazma."
    override val addressName = "Adres adı"
    override val addressNameHint = "Yazlık"
    override val addressNameFault = "Bir ad ver"
    override val addressStreet = "Sokak ve numara"
    override val addressStreetHint = "Örneğin Çınar Sokak 12"
    override val addressStreetFault = "Sokağı ve numarayı yaz"
    override val addressCity = "Şehir"
    override val addressCityHint = "Örnekşehir"
    override val addressCityFault = "Şehri yaz"
    override val addressPostcode = "Posta kodu"
    override val addressPostcodeFault = "Beş rakam olmalı"
    override val keepAddress = "Kaydet"
    override val whichCard = "Hangi kartla?"
    override val cardWarning = "Raf örnek bir mağaza, gerçek kart kabul etmez. Test kartı hazır geldi."

    override fun cardUntil(month: String): String = "Son kullanma $month"

    override fun cardUntilDeclined(month: String): String = "Son kullanma $month, reddedildi"

    override val anotherCard = "Başka kart"
    override val notMeasured = "Bu ekran ölçülmez"
    override val notMeasuredWords = "Kart bilgilerin kayda girmez, ödeme isteğinde de maskelenir."
    override val shipping = "Kargo"

    override fun pay(price: String): String = "$price öde"

    override val offline = "Bağlantı yok"
    override val offlineWords = "Ödeme gönderilmedi, para çekilmedi."
    override val paying = "Ödemen alınıyor"
    override val payingWords = "Bankanın yanıtını bekliyoruz. Bu ekranı kapatma."
    override val declined = "Kart onaylanmadı"
    override val declinedWords = "Banka bu kartla ödemeye izin vermedi. Para çekilmedi, sepetin olduğu gibi duruyor."

    override fun savedCard(digits: String): String = "Kayıtlı kart •• $digits"

    override val atTheDoor = "Kapıda öde"
    override val atTheDoorWords = "Teslim alırken kartla ya da nakit"
    override val retry = "Tekrar dene"
    override val toCart = "Sepete dön"
    override val unanswered = "Banka zamanında yanıt vermedi"
    override val unansweredWords =
        "Para çekilip çekilmediğini bilmiyoruz. Yeniden denemeden önce Siparişler’e bak; " +
            "orada görünüyorsa ödeme geçmiştir."
    override val toOrders = "Siparişler’e bak"
    override val leaveTitle = "Ödemeden çıkılsın mı?"
    override val leaveWords = "Sepetin durur, ama yazdığın kart bilgisi silinir."
    override val stay = "Ödemeye devam et"
    override val leave = "Çık"
    override val ordered = "Sipariş alındı"
    override val close = "Kapat"
    override val onItsWay = "Raftan çıktı, yolda"

    override fun arrives(day: String): String = "$day günü kapında olacak."

    override val order = "Sipariş"
    override val paid = "Ödenen"
    override val card = "Kart"
    override val toPay = "Kapıda ödenecek"
    override val follow = "Siparişi izle"
    override val toShop = "Alışverişe dön"
}

private object ArCheckoutWords : CheckoutWords {
    override val checkout = "الدفع"
    override val stepAddress = "العنوان"
    override val stepCard = "البطاقة"
    override val stepDone = "التأكيد"

    override fun step(name: String, number: String, count: String): String = "الخطوة $name، $number من $count"

    override val toAddress = "العودة إلى العنوان"
    override val where = "إلى أين نرسله؟"
    override val newAddress = "عنوان جديد"
    override val threeDays = "يصلك خلال ثلاثة أيام عمل"

    override fun shippingCosts(price: String, from: String): String = "الشحن $price، ومجاني لما فوق $from \$"

    override fun shippingFree(from: String): String = "الشحن مجاني لأنه فوق $from \$"

    override val toCard = "إلى البطاقة"
    override val addressWarning = "رف متجر تجريبي. لا تكتب عنوانك الحقيقي."
    override val addressName = "اسم العنوان"
    override val addressNameHint = "بيت الصيف"
    override val addressNameFault = "أعطه اسمًا"
    override val addressStreet = "الشارع والرقم"
    override val addressStreetHint = "مثل شارع الدلب 12"
    override val addressStreetFault = "اكتب الشارع والرقم"
    override val addressCity = "المدينة"
    override val addressCityHint = "مدينة تجريبية"
    override val addressCityFault = "اكتب المدينة"
    override val addressPostcode = "الرمز البريدي"
    override val addressPostcodeFault = "يتكون من خمسة أرقام"
    override val keepAddress = "حفظ"
    override val whichCard = "بأي بطاقة؟"
    override val cardWarning = "رف متجر تجريبي لا يقبل البطاقات الحقيقية. بطاقة الاختبار جاهزة."

    override fun cardUntil(month: String): String = "تنتهي في $month"

    override fun cardUntilDeclined(month: String): String = "تنتهي في $month، مرفوضة"

    override val anotherCard = "بطاقة أخرى"
    override val notMeasured = "هذه الشاشة لا تُقاس"
    override val notMeasuredWords = "لا تُسجَّل بيانات بطاقتك، وتُخفى في طلب الدفع أيضًا."
    override val shipping = "الشحن"

    override fun pay(price: String): String = "ادفع $price"

    override val offline = "لا يوجد اتصال"
    override val offlineWords = "لم تُرسل الدفعة ولم يُخصم أي مبلغ."
    override val paying = "جارٍ استلام دفعتك"
    override val payingWords = "ننتظر رد البنك. لا تغلق هذه الشاشة."
    override val declined = "لم تُقبل البطاقة"
    override val declinedWords = "لم يسمح البنك بالدفع بهذه البطاقة. لم يُخصم أي مبلغ وسلتك كما هي."

    override fun savedCard(digits: String): String = "البطاقة المحفوظة •• $digits"

    override val atTheDoor = "الدفع عند الاستلام"
    override val atTheDoorWords = "بالبطاقة أو نقدًا"
    override val retry = "أعد المحاولة"
    override val toCart = "العودة إلى السلة"
    override val unanswered = "لم يرد البنك في الوقت المناسب"
    override val unansweredWords =
        "لا نعرف إن كان المبلغ قد خُصم. راجع الطلبات قبل أن تحاول مجددًا، فإن ظهر الطلب هناك فقد تم الدفع."
    override val toOrders = "راجع طلباتك"
    override val leaveTitle = "هل تغادر الدفع؟"
    override val leaveWords = "تبقى سلتك، لكن تُحذف بيانات البطاقة التي كتبتها."
    override val stay = "متابعة الدفع"
    override val leave = "مغادرة"
    override val ordered = "استُلم الطلب"
    override val close = "إغلاق"
    override val onItsWay = "خرج من الرف وهو في الطريق"

    override fun arrives(day: String): String = "سيكون عند بابك يوم $day."

    override val order = "الطلب"
    override val paid = "المدفوع"
    override val card = "البطاقة"
    override val toPay = "يُدفع عند الاستلام"
    override val follow = "تتبع الطلب"
    override val toShop = "متابعة التسوق"
}

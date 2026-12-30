package com.pantrixapp.raf.feature.cart

import com.pantrixapp.raf.core.designsystem.words.Localized

/** What the cart says. */
internal interface CartWords {
    /** The page's title. */
    val cart: String

    /** What the products come to, and what bringing them costs. */
    val subtotal: String

    val shipping: String

    val total: String

    val toCheckout: String

    /** The button at the end of a product, for a screen reader. [name] is the product. */
    fun remove(name: String): String

    /** What was just done, with a button that undoes it. [name] is the product. */
    fun removed(name: String): String

    val undo: String

    /** For a screen reader, while the products are on their way. */
    val loading: String

    /** A cart with nothing in it. */
    val empty: String

    val emptyWords: String

    val toShelf: String

    /** The server failed. */
    val failed: String

    val failedWords: String

    val retry: String

    /** The shop has fewer of a product than the cart had. [name] is the product, [left] how many are left. */
    fun fewLeft(name: String, left: String): String

    /** [left] is how many the cart has now, [wanted] how many it had. */
    fun fewLeftWords(left: String, wanted: String): String

    fun soldOut(name: String): String

    val soldOutWords: String

    /** Asked of a guest who goes to the checkout. */
    val signInFirst: String

    val signInWords: String

    val chooseCustomer: String

    val stay: String
}

internal val cartWords = Localized<CartWords>(EnCartWords, TrCartWords, ArCartWords)

private object EnCartWords : CartWords {
    override val cart = "Cart"
    override val subtotal = "Subtotal"
    override val shipping = "Shipping"
    override val total = "Total"
    override val toCheckout = "Go to checkout"

    override fun remove(name: String): String = "Take $name out"

    override fun removed(name: String): String = "$name is out of the cart"

    override val undo = "Undo"
    override val loading = "Your cart is loading"
    override val empty = "Your cart is empty"
    override val emptyWords = "Take what you like off the shelf, and it waits for you here."
    override val toShelf = "Look round the shelf"
    override val failed = "We could not get your cart"
    override val failedWords = "The server did not answer. What you put in it is still there; try again in a moment."
    override val retry = "Try again"

    override fun fewLeft(name: String, left: String): String = "$name: $left left"

    override fun fewLeftWords(left: String, wanted: String): String =
        "Your cart now has $left of it instead of $wanted, and the total changed."

    override fun soldOut(name: String): String = "$name: sold out"

    override val soldOutWords = "We took it out of your cart, and the total changed."

    override val signInFirst = "Sign in before you pay"
    override val signInWords = "We need to know which customer the order is for. Your cart stays as it is."
    override val chooseCustomer = "Choose a customer"
    override val stay = "Back to the cart"
}

private object TrCartWords : CartWords {
    override val cart = "Sepet"
    override val subtotal = "Ara toplam"
    override val shipping = "Kargo"
    override val total = "Toplam"
    override val toCheckout = "Ödemeye geç"

    override fun remove(name: String): String = "$name, sepetten çıkar"

    override fun removed(name: String): String = "$name çıkarıldı"

    override val undo = "Geri al"
    override val loading = "Sepetin yükleniyor"
    override val empty = "Sepetin boş"
    override val emptyWords = "Beğendiğin ürünü raftan al, burada seni beklesin."
    override val toShelf = "Rafı gez"
    override val failed = "Sepetini getiremedik"
    override val failedWords = "Sunucu yanıt vermedi. Sepete koydukların duruyor, birazdan yeniden dene."
    override val retry = "Yeniden dene"

    override fun fewLeft(name: String, left: String): String = "$name: $left tane kaldı"

    override fun fewLeftWords(left: String, wanted: String): String =
        "Sepetindeki adedi $wanted yerine $left oldu, toplam değişti."

    override fun soldOut(name: String): String = "$name tükendi"

    override val soldOutWords = "Sepetinden çıkardık, toplam değişti."

    override val signInFirst = "Ödemeden önce giriş yap"
    override val signInWords =
        "Siparişini hangi müşteri adına vereceğimizi bilmemiz gerekiyor. Sepetin olduğu gibi kalır."
    override val chooseCustomer = "Müşteri seç"
    override val stay = "Sepete dön"
}

private object ArCartWords : CartWords {
    override val cart = "السلة"
    override val subtotal = "المجموع الفرعي"
    override val shipping = "الشحن"
    override val total = "الإجمالي"
    override val toCheckout = "إلى الدفع"

    override fun remove(name: String): String = "إزالة $name من السلة"

    override fun removed(name: String): String = "أُزيل $name"

    override val undo = "تراجع"
    override val loading = "جارٍ تحميل سلتك"
    override val empty = "سلتك فارغة"
    override val emptyWords = "خذ ما يعجبك من الرف وسينتظرك هنا."
    override val toShelf = "تصفّح الرف"
    override val failed = "تعذّر جلب سلتك"
    override val failedWords = "لم يستجب الخادم. ما وضعته في السلة ما زال فيها، حاول بعد قليل."
    override val retry = "أعد المحاولة"

    override fun fewLeft(name: String, left: String): String = "$name: بقي $left"

    override fun fewLeftWords(left: String, wanted: String): String =
        "في سلتك الآن $left بدلًا من $wanted، وتغيّر الإجمالي."

    override fun soldOut(name: String): String = "$name: نفدت الكمية"

    override val soldOutWords = "أزلناه من سلتك وتغيّر الإجمالي."

    override val signInFirst = "سجّل الدخول قبل الدفع"
    override val signInWords = "نحتاج إلى معرفة العميل صاحب الطلب. تبقى سلتك كما هي."
    override val chooseCustomer = "اختر عميلًا"
    override val stay = "العودة إلى السلة"
}

package com.pantrixapp.raf.feature.product

import com.pantrixapp.raf.core.designsystem.words.Localized
import com.pantrixapp.raf.core.designsystem.words.arabicCount

/** What a product's pages say. */
internal interface ProductWords {
    /** The title of a page whose product is not to be had. */
    val product: String

    /** What a press on the picture does, for a screen reader. [name] is the product. */
    fun lookCloser(name: String): String

    /** The shelf a product is from, under its name. */
    val kitchen: String

    val home: String

    val soldOut: String

    /** When the product comes. */
    val delivery: String

    val freeDelivery: String

    /** Opens what was written about the product, and its measures. */
    val reviewsAndMeasures: String

    /** Said by a screen reader while the product is on its way. */
    val loading: String

    val addToCart: String

    /** On the button of a product that is sold out. */
    val tellMe: String

    /** On the same button once it was pressed. */
    val awaited: String

    /** Over what was just put in the cart. */
    val inCart: String

    /** The same where the cart had all the shop has already. */
    val alreadyInCart: String

    val allInCart: String

    /** How many went in and what they cost: 2 for $99.98 */
    fun numberForPrice(number: String, price: String): String

    val keepShopping: String

    val goToCart: String

    /** A product the shop does not have any more. */
    val gone: String

    val goneWords: String

    val toKitchen: String

    val failed: String

    val failedWords: String

    val retry: String

    val close: String

    /** Makes the picture larger, for a screen reader. */
    val closer: String

    /** Makes the picture smaller, for a screen reader. */
    val further: String

    val reviews: String

    /** How many stars someone gave, for a screen reader. */
    fun stars(number: String): String

    /** A day: [day] is the day, [month] the month by its name, [year] the year. */
    fun date(day: String, month: String, year: String): String

    val measures: String

    val width: String

    val height: String

    val depth: String

    val weight: String

    val warranty: String

    /** How long the product may be given back. */
    val returns: String

    fun centimetres(number: String): String

    fun kilograms(number: String): String

    /** No warranty, or no way to give it back. */
    val none: String

    val forLife: String

    /** The way to the cart and what is in it, for a screen reader. */
    fun cart(count: Int, number: String): String

    fun reviewsCount(count: Int, number: String): String

    /** So few are left that their number is said. */
    fun few(count: Int, number: String): String

    fun inTheCart(count: Int, number: String): String

    fun days(count: Int, number: String): String

    fun weeks(count: Int, number: String): String

    fun months(count: Int, number: String): String

    fun years(count: Int, number: String): String
}

internal val productWords = Localized<ProductWords>(EnProductWords, TrProductWords, ArProductWords)

private object EnProductWords : ProductWords {
    override val product = "Product"

    override fun lookCloser(name: String): String = "$name, look closer"

    override val kitchen = "Kitchen, tools"
    override val home = "Home, decoration"
    override val soldOut = "Sold out"
    override val delivery = "At your door in three working days"
    override val freeDelivery = "Free delivery over \$50"
    override val reviewsAndMeasures = "Reviews and measures"
    override val loading = "The product is loading"
    override val addToCart = "Add to cart"
    override val tellMe = "Tell me when it is back"
    override val awaited = "We will tell you"
    override val inCart = "Now in your cart"
    override val alreadyInCart = "Already in your cart"
    override val allInCart = "All the shop has are in your cart already"

    override fun numberForPrice(number: String, price: String): String = "$number for $price"

    override val keepShopping = "Keep shopping"
    override val goToCart = "Go to cart"
    override val gone = "This product has left the shelf"
    override val goneWords = "The link may be an old one. Would you like to see what took its place?"
    override val toKitchen = "Go to the kitchen shelf"
    override val failed = "We could not get the product"
    override val failedWords = "The server did not answer. It is not you; try again in a moment."
    override val retry = "Try again"
    override val close = "Close"
    override val closer = "Closer"
    override val further = "Further away"
    override val reviews = "Reviews"

    override fun stars(number: String): String = "$number out of 5"

    override fun date(day: String, month: String, year: String): String = "$month $day, $year"

    override val measures = "Measures"
    override val width = "Width"
    override val height = "Height"
    override val depth = "Depth"
    override val weight = "Weight"
    override val warranty = "Warranty"
    override val returns = "Returns"

    override fun centimetres(number: String): String = "$number cm"

    override fun kilograms(number: String): String = "$number kg"

    override val none = "None"
    override val forLife = "For life"

    override fun cart(count: Int, number: String): String =
        if (count == 1) "Cart, $number product" else "Cart, $number products"

    override fun reviewsCount(count: Int, number: String): String =
        if (count == 1) "$number review" else "$number reviews"

    override fun few(count: Int, number: String): String = "Last $number left"

    override fun inTheCart(count: Int, number: String): String =
        if (count == 1) "$number product in the cart" else "$number products in the cart"

    override fun days(count: Int, number: String): String =
        if (count == 1) "$number day" else "$number days"

    override fun weeks(count: Int, number: String): String =
        if (count == 1) "$number week" else "$number weeks"

    override fun months(count: Int, number: String): String =
        if (count == 1) "$number month" else "$number months"

    override fun years(count: Int, number: String): String =
        if (count == 1) "$number year" else "$number years"
}

private object TrProductWords : ProductWords {
    override val product = "Ürün"

    override fun lookCloser(name: String): String = "$name, yakından bak"

    override val kitchen = "Mutfak, gereç"
    override val home = "Ev, dekorasyon"
    override val soldOut = "Tükendi"
    override val delivery = "Üç iş gününde kapında"
    override val freeDelivery = "50 \$ üstü kargo ücretsiz"
    override val reviewsAndMeasures = "Yorumlar ve ölçüler"
    override val loading = "Ürün yükleniyor"
    override val addToCart = "Sepete ekle"
    override val tellMe = "Gelince haber ver"
    override val awaited = "Haber vereceğiz"
    override val inCart = "Sepetine kondu"
    override val alreadyInCart = "Zaten sepetinde"
    override val allInCart = "Rafta olanların hepsi zaten sepetinde"

    override fun numberForPrice(number: String, price: String): String = "$number adet, $price"

    override val keepShopping = "Alışverişe dön"
    override val goToCart = "Sepete git"
    override val gone = "Bu ürün raftan kalkmış"
    override val goneWords = "Bağlantı eski olabilir. Yerine gelenlere bakmak ister misin?"
    override val toKitchen = "Mutfak rafına git"
    override val failed = "Ürünü getiremedik"
    override val failedWords = "Sunucu yanıt vermedi. Sorun sende değil, birazdan yeniden dene."
    override val retry = "Yeniden dene"
    override val close = "Kapat"
    override val closer = "Yakınlaş"
    override val further = "Uzaklaş"
    override val reviews = "Yorumlar"

    override fun stars(number: String): String = "5 üzerinden $number"

    override fun date(day: String, month: String, year: String): String = "$day $month $year"

    override val measures = "Ölçüler"
    override val width = "Genişlik"
    override val height = "Yükseklik"
    override val depth = "Derinlik"
    override val weight = "Ağırlık"
    override val warranty = "Garanti"
    override val returns = "İade"

    override fun centimetres(number: String): String = "$number cm"

    override fun kilograms(number: String): String = "$number kg"

    override val none = "Yok"
    override val forLife = "Ömür boyu"

    override fun cart(count: Int, number: String): String = "Sepet, $number ürün"

    override fun reviewsCount(count: Int, number: String): String = "$number yorum"

    override fun few(count: Int, number: String): String = "Son $number adet"

    override fun inTheCart(count: Int, number: String): String = "Sepette $number ürün"

    override fun days(count: Int, number: String): String = "$number gün"

    override fun weeks(count: Int, number: String): String = "$number hafta"

    override fun months(count: Int, number: String): String = "$number ay"

    override fun years(count: Int, number: String): String = "$number yıl"
}

private object ArProductWords : ProductWords {
    override val product = "المنتج"

    override fun lookCloser(name: String): String = "$name، انظر عن قرب"

    override val kitchen = "المطبخ، أدوات"
    override val home = "المنزل، ديكور"
    override val soldOut = "نفدت الكمية"
    override val delivery = "يصلك خلال ثلاثة أيام عمل"
    override val freeDelivery = "الشحن مجاني لما فوق ٥٠ \$"
    override val reviewsAndMeasures = "التعليقات والمقاسات"
    override val loading = "جارٍ تحميل المنتج"
    override val addToCart = "أضف إلى السلة"
    override val tellMe = "أخبرني عند توفره"
    override val awaited = "سنخبرك"
    override val inCart = "أُضيف إلى سلتك"
    override val alreadyInCart = "موجود في سلتك"
    override val allInCart = "كل ما في الرف موجود في سلتك"

    override fun numberForPrice(number: String, price: String): String = "$number قطعة، $price"

    override val keepShopping = "متابعة التسوق"
    override val goToCart = "إلى السلة"
    override val gone = "لم يعد هذا المنتج على الرف"
    override val goneWords = "قد يكون الرابط قديمًا. هل تريد رؤية ما حلّ مكانه؟"
    override val toKitchen = "إلى رف المطبخ"
    override val failed = "تعذّر جلب المنتج"
    override val failedWords = "لم يستجب الخادم. المشكلة ليست منك، حاول بعد قليل."
    override val retry = "أعد المحاولة"
    override val close = "إغلاق"
    override val closer = "أقرب"
    override val further = "أبعد"
    override val reviews = "التعليقات"

    override fun stars(number: String): String = "$number من 5"

    override fun date(day: String, month: String, year: String): String = "$day $month $year"

    override val measures = "المقاسات"
    override val width = "العرض"
    override val height = "الارتفاع"
    override val depth = "العمق"
    override val weight = "الوزن"
    override val warranty = "الضمان"
    override val returns = "الإرجاع"

    override fun centimetres(number: String): String = "$number سم"

    override fun kilograms(number: String): String = "$number كغ"

    override val none = "لا يوجد"
    override val forLife = "مدى الحياة"

    override fun cart(count: Int, number: String): String = arabicCount(
        count,
        zero = "السلة فارغة",
        one = "السلة، منتج واحد",
        two = "السلة، منتجان",
        few = "السلة، $number منتجات",
        many = "السلة، $number منتجًا",
        other = "السلة، $number منتج"
    )

    override fun reviewsCount(count: Int, number: String): String = arabicCount(
        count,
        zero = "لا تعليقات",
        one = "تعليق واحد",
        two = "تعليقان",
        few = "$number تعليقات",
        many = "$number تعليقًا",
        other = "$number تعليق"
    )

    override fun few(count: Int, number: String): String = arabicCount(
        count,
        zero = "نفدت الكمية",
        one = "آخر قطعة",
        two = "آخر قطعتين",
        few = "آخر $number قطع",
        many = "آخر $number قطعة",
        other = "آخر $number قطعة"
    )

    override fun inTheCart(count: Int, number: String): String = arabicCount(
        count,
        zero = "السلة فارغة",
        one = "في السلة منتج واحد",
        two = "في السلة منتجان",
        few = "في السلة $number منتجات",
        many = "في السلة $number منتجًا",
        other = "في السلة $number منتج"
    )

    override fun days(count: Int, number: String): String = arabicCount(
        count,
        zero = "$number يوم",
        one = "يوم واحد",
        two = "يومان",
        few = "$number أيام",
        many = "$number يومًا",
        other = "$number يوم"
    )

    override fun weeks(count: Int, number: String): String = arabicCount(
        count,
        zero = "$number أسبوع",
        one = "أسبوع واحد",
        two = "أسبوعان",
        few = "$number أسابيع",
        many = "$number أسبوعًا",
        other = "$number أسبوع"
    )

    override fun months(count: Int, number: String): String = arabicCount(
        count,
        zero = "$number شهر",
        one = "شهر واحد",
        two = "شهران",
        few = "$number أشهر",
        many = "$number شهرًا",
        other = "$number شهر"
    )

    override fun years(count: Int, number: String): String = arabicCount(
        count,
        zero = "$number سنة",
        one = "سنة واحدة",
        two = "سنتان",
        few = "$number سنوات",
        many = "$number سنة",
        other = "$number سنة"
    )
}

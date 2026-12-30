package com.pantrixapp.raf.feature.catalog

import com.pantrixapp.raf.core.designsystem.words.Localized
import com.pantrixapp.raf.core.designsystem.words.arabicCount

/** What a list of products says, its orders and its filter. */
internal interface CatalogWords {
    /** The title of the list of all the products. */
    val allShelves: String

    /** How many products the list has. */
    fun count(count: Int, number: String): String

    fun countFiltered(count: Int, number: String): String

    /** In the count's place. */
    val loading: String

    /** The sheet with the ways to order the list. */
    val orderBy: String

    val popular: String

    val cheapest: String

    val dearest: String

    val bestRated: String

    val byName: String

    /** What the chip with the order does, for a screen reader. */
    val opensOrder: String

    val apply: String

    /** The sheet with what the list is filtered by, and what opens it. */
    val filter: String

    val price: String

    /** [price] is a price without its cents. */
    fun priceMost(price: String): String

    fun priceUnder(price: String): String

    /** The slider, for a screen reader. */
    val priceLabel: String

    val rating: String

    val ratingAll: String

    /** [rating] is a rating: 4. */
    fun ratingOver(rating: String): String

    val inStock: String

    val inStockOnly: String

    val inStockWords: String

    val clear: String

    /** The button that takes the filter. [number] is how many products it leaves. */
    fun show(count: Int, number: String): String

    val none: String

    val noneWords: String

    val clearFilter: String

    /** The server failed: all shelves, the kitchen's, the home's. */
    val failedAll: String

    val failedKitchen: String

    val failedHome: String

    val failedWords: String

    val retry: String

    /** Under the last product. */
    val end: String

    fun endAll(count: Int, number: String): String

    fun endKitchen(count: Int, number: String): String

    fun endHome(count: Int, number: String): String

    /** On a product a mouse rests on. */
    val addToCart: String

    /** In its place for a moment, once the product was put in. A bay is narrow: it is short in every language. */
    val inCart: String

    /** The same where the cart had all the shop has. */
    val allInCart: String
}

internal val catalogWords = Localized<CatalogWords>(EnCatalogWords, TrCatalogWords, ArCatalogWords)

private object EnCatalogWords : CatalogWords {
    override val allShelves = "All shelves"

    override fun count(count: Int, number: String): String =
        if (count == 1) "$number product" else "$number products"

    override fun countFiltered(count: Int, number: String): String =
        if (count == 1) "$number product, filtered" else "$number products, filtered"

    override val loading = "Loading"
    override val orderBy = "Order by"
    override val popular = "Best selling"
    override val cheapest = "Price, low to high"
    override val dearest = "Price, high to low"
    override val bestRated = "Best rated"
    override val byName = "By name"
    override val opensOrder = "Opens the ways to order the shelf"
    override val apply = "Apply"
    override val filter = "Filter"
    override val price = "Price"

    override fun priceMost(price: String): String = "$price at most"

    override fun priceUnder(price: String): String = "$price and under"

    override val priceLabel = "The highest price"
    override val rating = "Rating"
    override val ratingAll = "All"

    override fun ratingOver(rating: String): String = "$rating and over"

    override val inStock = "In stock"
    override val inStockOnly = "Only what is in stock"
    override val inStockWords = "What is sold out is hidden"
    override val clear = "Clear"

    override fun show(count: Int, number: String): String =
        if (count == 1) "Show $number product" else "Show $number products"

    override val none = "No product fits this filter"
    override val noneWords = "Raise the price or lift the limit on ratings, and the shelf fills again."
    override val clearFilter = "Clear the filter"
    override val failedAll = "The shelves did not come"
    override val failedKitchen = "The kitchen shelf did not come"
    override val failedHome = "The home shelf did not come"
    override val failedWords = "The server did not answer. The order you chose is kept."
    override val retry = "Try again"
    override val end = "You have come to the end of the shelf"

    override fun endAll(count: Int, number: String): String =
        if (count ==
            1
        ) {
            "You have seen the only product of the shop"
        } else {
            "You have seen all $number products of the shop"
        }

    override fun endKitchen(count: Int, number: String): String =
        if (count ==
            1
        ) {
            "You have seen the only product for the kitchen"
        } else {
            "You have seen all $number products for the kitchen"
        }

    override fun endHome(count: Int, number: String): String =
        if (count ==
            1
        ) {
            "You have seen the only product for the home"
        } else {
            "You have seen all $number products for the home"
        }

    override val addToCart = "Add to cart"
    override val inCart = "In your cart"
    override val allInCart = "All in your cart"
}

private object TrCatalogWords : CatalogWords {
    override val allShelves = "Tüm raflar"

    override fun count(count: Int, number: String): String = "$number ürün"

    override fun countFiltered(count: Int, number: String): String = "$number ürün, filtreyle"

    override val loading = "Yükleniyor"
    override val orderBy = "Sırala"
    override val popular = "Çok satan"
    override val cheapest = "Ucuzdan pahalıya"
    override val dearest = "Pahalıdan ucuza"
    override val bestRated = "En yüksek puan"
    override val byName = "Ada göre"
    override val opensOrder = "Rafı sıralama seçeneklerini açar"
    override val apply = "Uygula"
    override val filter = "Filtrele"
    override val price = "Fiyat"

    override fun priceMost(price: String): String = "En çok $price"

    override fun priceUnder(price: String): String = "$price ve altı"

    override val priceLabel = "En yüksek fiyat"
    override val rating = "Puan"
    override val ratingAll = "Hepsi"

    override fun ratingOver(rating: String): String = "$rating ve üstü"

    override val inStock = "Stokta olanlar"
    override val inStockOnly = "Yalnızca stokta olanlar"
    override val inStockWords = "Tükenenler gizlenir"
    override val clear = "Temizle"

    override fun show(count: Int, number: String): String = "$number ürünü göster"

    override val none = "Bu filtreye uyan ürün yok"
    override val noneWords = "Fiyatı yükselt ya da puan sınırını kaldır, raf yeniden dolsun."
    override val clearFilter = "Filtreyi temizle"
    override val failedAll = "Raflar gelmedi"
    override val failedKitchen = "Mutfak rafı gelmedi"
    override val failedHome = "Ev rafı gelmedi"
    override val failedWords = "Sunucu yanıt vermedi. Seçtiğin sıralama duruyor."
    override val retry = "Yeniden dene"
    override val end = "Rafın sonuna geldin"

    override fun endAll(count: Int, number: String): String = "Raflarda $number ürünün hepsini gördün"

    override fun endKitchen(count: Int, number: String): String = "Mutfakta $number ürünün hepsini gördün"

    override fun endHome(count: Int, number: String): String = "Evde $number ürünün hepsini gördün"

    override val addToCart = "Sepete ekle"
    override val inCart = "Sepetinde"
    override val allInCart = "Hepsi sepetinde"
}

private object ArCatalogWords : CatalogWords {
    override val allShelves = "كل الرفوف"

    override fun count(count: Int, number: String): String = arabicCount(
        count,
        zero = "لا منتجات",
        one = "منتج واحد",
        two = "منتجان",
        few = "$number منتجات",
        many = "$number منتجًا",
        other = "$number منتج"
    )

    override fun countFiltered(count: Int, number: String): String = arabicCount(
        count,
        zero = "لا منتجات بعد التصفية",
        one = "منتج واحد بعد التصفية",
        two = "منتجان بعد التصفية",
        few = "$number منتجات بعد التصفية",
        many = "$number منتجًا بعد التصفية",
        other = "$number منتج بعد التصفية"
    )

    override val loading = "جارٍ التحميل"
    override val orderBy = "ترتيب حسب"
    override val popular = "الأكثر مبيعًا"
    override val cheapest = "من الأرخص"
    override val dearest = "من الأغلى"
    override val bestRated = "الأعلى تقييمًا"
    override val byName = "حسب الاسم"
    override val opensOrder = "يفتح طرق ترتيب الرف"
    override val apply = "تطبيق"
    override val filter = "تصفية"
    override val price = "السعر"

    override fun priceMost(price: String): String = "$price كحد أقصى"

    override fun priceUnder(price: String): String = "$price أو أقل"

    override val priceLabel = "أعلى سعر"
    override val rating = "التقييم"
    override val ratingAll = "الكل"

    override fun ratingOver(rating: String): String = "$rating فأكثر"

    override val inStock = "المتوفر"
    override val inStockOnly = "المتوفر فقط"
    override val inStockWords = "يُخفى ما نفد"
    override val clear = "مسح"

    override fun show(count: Int, number: String): String = arabicCount(
        count,
        zero = "لا منتجات للعرض",
        one = "عرض منتج واحد",
        two = "عرض منتجين",
        few = "عرض $number منتجات",
        many = "عرض $number منتجًا",
        other = "عرض $number منتج"
    )

    override val none = "لا منتج يطابق هذه التصفية"
    override val noneWords = "ارفع السعر أو أزل حد التقييم ليمتلئ الرف من جديد."
    override val clearFilter = "مسح التصفية"
    override val failedAll = "لم تصل الرفوف"
    override val failedKitchen = "لم يصل رف المطبخ"
    override val failedHome = "لم يصل رف المنزل"
    override val failedWords = "لم يستجب الخادم. الترتيب الذي اخترته محفوظ."
    override val retry = "أعد المحاولة"
    override val end = "وصلت إلى نهاية الرف"

    override fun endAll(count: Int, number: String): String = arabicCount(
        count,
        zero = "رأيت كل المنتجات في المتجر",
        one = "رأيت المنتج الوحيد في المتجر",
        two = "رأيت المنتجين في المتجر",
        few = "رأيت كل المنتجات الـ$number في المتجر",
        many = "رأيت كل المنتجات الـ$number في المتجر",
        other = "رأيت كل المنتجات الـ$number في المتجر"
    )

    override fun endKitchen(count: Int, number: String): String = arabicCount(
        count,
        zero = "رأيت كل المنتجات للمطبخ",
        one = "رأيت المنتج الوحيد للمطبخ",
        two = "رأيت المنتجين للمطبخ",
        few = "رأيت كل المنتجات الـ$number للمطبخ",
        many = "رأيت كل المنتجات الـ$number للمطبخ",
        other = "رأيت كل المنتجات الـ$number للمطبخ"
    )

    override fun endHome(count: Int, number: String): String = arabicCount(
        count,
        zero = "رأيت كل المنتجات للمنزل",
        one = "رأيت المنتج الوحيد للمنزل",
        two = "رأيت المنتجين للمنزل",
        few = "رأيت كل المنتجات الـ$number للمنزل",
        many = "رأيت كل المنتجات الـ$number للمنزل",
        other = "رأيت كل المنتجات الـ$number للمنزل"
    )

    override val addToCart = "أضف إلى السلة"
    override val inCart = "في سلتك"
    override val allInCart = "كلها في سلتك"
}

package io.nekohasekai.sagernet.utils

/**
 * NekoBoxP3R: finds Russian apps (banks, Gosuslugi, marketplaces, Yandex, VK ...) by package name,
 * for the "Russian apps without VPN" button on the app list.
 * A wrong or outdated name here is harmless: it just never matches an installed app,
 * and the user sees and confirms the list before it is applied.
 */
object P3RRussianApps {

    /** Everything whose package name starts with one of these. */
    private val PREFIXES = listOf(
        "ru.", // Sber, Gosuslugi, Ozon, Alfa, VTB, MTS, MegaFon, Mail.ru, OK, MAX, Kinopoisk, 2GIS, hh ...
        "com.yandex.",
        "com.vk.",
        "com.tinkoff.",
        "com.sberbank.",
        "com.ertelecom.", // Dom.ru
    )

    /** Russian apps with a neutral package name. */
    private val PACKAGES = setOf(
        "com.vkontakte.android",
        "com.uma.musicvk", // VK Music
        "com.perm.kate_new_6", // Kate Mobile
        "com.idamob.tinkoff.android", // T-Bank
        "logo.com.mbanking", // PSB
        "com.wildberries.ru",
        "com.avito.android",
        "com.allgoritm.youla",
        "com.lamoda.lite",
        "com.edadeal.android",
        "com.logistic.sdek", // CDEK
        "com.octopod.russianpost.client.android", // Russian Post
        "com.gnivts.selfemployed", // "My tax"
        "com.apegroup.mcdonaldsrussia", // Vkusno i tochka
        "com.icemobile.lenta.prod",
        "com.deliveryclub",
        "com.gpn.azs", // Gazpromneft
        "com.punicapp.whoosh",
        "com.taxsee.taxsee", // Maxim
        "com.zvooq.openplay", // Zvuk
        "gpm.tnt_premier",
    )

    fun matches(packageName: String): Boolean =
        packageName in PACKAGES || PREFIXES.any { packageName.startsWith(it) }
}

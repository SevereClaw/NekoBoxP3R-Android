package io.nekohasekai.sagernet.database

import io.nekohasekai.sagernet.R
import io.nekohasekai.sagernet.ktx.app

/**
 * NekoBoxP3R: the same routing as the desktop NekoBoxP3R (db/ConfigBuilder.cpp):
 *  1. AI services and the whole Google / YouTube always go through the server
 *     (Gemini, ChatGPT, Claude ... are blocked for Russian IPs, and Google must see one country);
 *  2. Russian sites (.ru .su .рф, Gosuslugi, banks, Yandex, VK, Mail.ru) go directly;
 *  3. Russian IP addresses go directly.
 * Rules are ordinary route rules: they can be switched off or edited on the "Route" screen.
 * Only plain domain suffixes and geoip:ru are used, so nothing depends on optional geosite codes.
 */
object P3RRules {

    val AI_AND_GOOGLE = listOf(
        // AI
        "gemini.google.com", "aistudio.google.com", "ai.google.dev", "generativelanguage.googleapis.com",
        "alkalimakersuite-pa.clients6.google.com", "notebooklm.google.com", "notebooklm.google", "labs.google",
        "bard.google.com", "deepmind.google", "gemini.google", "proactivebackend-pa.googleapis.com",
        "robinfrontend-pa.googleapis.com",
        "openai.com", "chatgpt.com", "oaistatic.com", "oaiusercontent.com",
        "anthropic.com", "claude.ai", "claude.com", "perplexity.ai",
        "copilot.microsoft.com", "grok.com", "x.ai",
        // the whole Google + YouTube (Google must never see the real Russian IP)
        "google.com", "google.ru", "google.com.ru", "googleapis.com", "gstatic.com", "googleusercontent.com",
        "googlevideo.com", "ggpht.com", "gvt1.com", "gvt2.com", "googletagmanager.com", "google-analytics.com",
        "googlesyndication.com", "doubleclick.net", "withgoogle.com", "google.dev", "goo.gl", "g.co",
        "youtube.com", "youtu.be", "ytimg.com", "youtube-nocookie.com", "youtubei.googleapis.com",
    )

    val RUSSIAN_SITES = listOf(
        // national domains: .ru .su .рф .дети .москва .moscow .tatar
        "ru", "su", "xn--p1ai", "xn--d1acj3b", "xn--80adxhks", "moscow", "tatar",
        // big Russian services outside .ru
        "yandex.net", "yandex.com", "yastatic.net", "yandexcloud.net", "ya.cc",
        "vk.com", "vk.me", "vkuser.net", "userapi.com", "vk-cdn.net", "vkuseraudio.net", "vkuservideo.net",
        "mycdn.me", "okcdn.ru", "ok.me",
        "mail.ru", "imgsmail.ru", "mradx.net",
        "gosuslugi.ru", "nalog.gov.ru", "mos.ru",
        "sber.ru", "sberbank.com", "tbank.ru", "tinkoff.ru", "vtb.ru", "alfabank.ru", "gazprombank.ru",
        "wildberries.ru", "wb.ru", "wbbasket.ru", "ozon.ru", "ozone.ru", "avito.ru", "avito.st",
        "kinopoisk.ru", "rutube.ru", "dzen.ru", "max.ru",
    )

    suspend fun createDefaults() {
        ProfileManager.createRule(
            RuleEntity(
                name = app.getString(R.string.p3r_rule_ai),
                domains = AI_AND_GOOGLE.joinToString("\n"),
                outbound = 0,
                enabled = true,
            ), false
        )
        ProfileManager.createRule(
            RuleEntity(
                name = app.getString(R.string.p3r_rule_ru_sites),
                domains = RUSSIAN_SITES.joinToString("\n"),
                outbound = -1,
                enabled = true,
            ), false
        )
        ProfileManager.createRule(
            RuleEntity(
                name = app.getString(R.string.p3r_rule_ru_ip),
                ip = "geoip:ru",
                outbound = -1,
                enabled = true,
            ), false
        )
    }
}

package io.nekohasekai.sagernet.database

import io.nekohasekai.sagernet.ktx.Logs

/**
 * NekoBoxP3R: same fix as on the desktop (P3R_MigrateDirectDns).
 * Upstream uses a Chinese DoH (223.5.5.5 / AliDNS) as "direct DNS". From Russia it is slow or unreachable,
 * and the remote DNS (dns.google) is looked up through it — so after connecting every site times out.
 * Yandex DoH is used instead; old Chinese values are replaced automatically.
 */
object P3RDns {

    const val YANDEX_DOH = "https://common.dot.dns.yandex.net/dns-query"

    private val CHINESE = listOf(
        "doh.pub", "223.5.5.5", "223.6.6.6", "alidns.com", "1.12.12.12", "120.53.53.53",
        "119.29.29.29", "2400:3200::1", "dns.pub", "114.114.114.114",
    )

    /** Returns true if the value was changed. */
    fun migrate(): Boolean {
        return try {
            val dns = DataStore.directDns.trim()
            val isChinese = CHINESE.any { dns.contains(it, ignoreCase = true) }
            if (dns.isEmpty() || isChinese) {
                DataStore.directDns = YANDEX_DOH
                Logs.i("NekoBoxP3R: direct DNS changed from '$dns' to Yandex DoH")
                true
            } else false
        } catch (e: Exception) {
            Logs.w(e)
            false
        }
    }
}

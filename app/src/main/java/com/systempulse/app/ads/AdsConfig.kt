package com.systempulse.app.ads

/** Process-wide ad switch. Only debug builds may turn ads off (for store screenshots). */
object AdsConfig {
    @Volatile
    var enabled: Boolean = true
}

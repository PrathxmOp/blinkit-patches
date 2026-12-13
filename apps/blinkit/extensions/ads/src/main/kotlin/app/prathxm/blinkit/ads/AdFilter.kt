@file:JvmName("AdFilter")

package app.prathxm.blinkit.ads

import app.prathxm.blinkit.settings.AdsSettings
import app.prathxm.blinkit.settings.PrivacySettings
import app.reseam.runtime.Export

@Export
fun filterSnippet(snippet: Any?): Any? {
    val hideAds = AdsSettings.hideAds.value
    val hideUpsells = AdsSettings.hideCartUpsells.value
    val ghost = PrivacySettings.ghostMode.value
    if (snippet == null || (!hideAds && !hideUpsells && !ghost)) return snippet
    return try {
        val cls = snippet.javaClass
        val type = readField(snippet, "type")?.toString()
        val tracking = readField(snippet, "tracking")
        val data = readField(snippet, "data")

        if ((ghost && isGhostHidden(type, data)) || (hideUpsells && isCartUpsell(type, data)) || (hideAds && isAd(type, tracking, data))) {
            val emptyCtor = cls.constructors.firstOrNull { it.parameterTypes.size == 4 }
            emptyCtor?.newInstance(null, null, null, null) ?: snippet
        } else {
            snippet
        }
    } catch (_: Throwable) {
        snippet
    }
}

@Export
fun filterComposeComponent(component: Any?): Any? {
    if (component == null || !AdsSettings.hideAds.value) return component
    return try {
        val cls = component.javaClass
        val type = readField(component, "type")?.toString()
        val tracking = readField(component, "tracking")
        val data = readField(component, "data")

        if (isAd(type, tracking, data)) {
            val emptyCtor = cls.constructors.firstOrNull {
                it.parameterTypes.size == 1 && it.parameterTypes[0] == Int::class.javaPrimitiveType
            }
            emptyCtor?.newInstance(0) ?: component
        } else {
            component
        }
    } catch (_: Throwable) {
        component
    }
}

@Export
fun filterSearchResponse(cwResponse: Any?) {
    val hideAds = AdsSettings.hideAds.value
    val ghost = PrivacySettings.ghostMode.value
    if (cwResponse == null || (!hideAds && !ghost)) return
    try {
        val snippetsField = cwResponse.javaClass.getDeclaredField("snippets").apply { isAccessible = true }
        @Suppress("UNCHECKED_CAST")
        val snippets = snippetsField.get(cwResponse) as? List<Any?> ?: return
        val kept = ArrayList<Any?>(snippets.size)
        for (snippet in snippets) {
            if (snippet == null) continue
            val type = readField(snippet, "type")?.toString()
            val tracking = readField(snippet, "tracking")
            val data = readField(snippet, "data")

            if ((ghost && isGhostHidden(type, data)) || (hideAds && isAd(type, tracking, data))) {
                continue
            }
            kept.add(snippet)
        }
        snippetsField.set(cwResponse, kept)
    } catch (_: Throwable) {
    }
}

private fun isCartUpsell(type: String?, data: Any?): Boolean {
    val tLow = type?.lowercase() ?: ""
    if (
        tLow.contains("feeding_india") ||
        tLow.contains("ambulance_donation") ||
        tLow.contains("donation") ||
        tLow.contains("cart_upsell")
    ) {
        return true
    }
    val dStr = data?.toString()?.lowercase() ?: ""
    return dStr.contains("feeding_india") || dStr.contains("ambulance_donation")
}

private fun isGhostHidden(type: String?, data: Any?): Boolean {
    val tLow = type?.lowercase() ?: ""
    if (
        tLow.contains("order_history") ||
        tLow.contains("past_order") ||
        tLow.contains("your_orders") ||
        tLow.contains("recent_search") ||
        tLow.contains("search_history")
    ) {
        return true
    }
    val dCls = data?.javaClass?.name?.lowercase() ?: ""
    if (dCls.contains("orderhistory")) return true
    val dStr = data?.toString()?.lowercase() ?: ""
    return dStr.contains("recent_searches_pill_container") || dStr.contains("dbidentifierkey=search_history")
}

private fun isAd(type: String?, tracking: Any?, data: Any?): Boolean {
    if (type != null) {
        val low = type.lowercase()
        if (low.contains("monet") || low.contains("masthead")) return true
    }
    if (tracking != null && isAdTracking(tracking)) return true
    if (data != null && hasAdBadge(data)) return true
    return false
}

private fun isAdTracking(tracking: Any): Boolean {
    val maps =
        listOfNotNull(
            readField(tracking, "commonAttributes") as? Map<*, *>,
            readField(tracking, "widgetMeta") as? Map<*, *>,
            readField(tracking, "impressionMap") as? Map<*, *>,
            readField(tracking, "entrySourceMap") as? Map<*, *>,
            readField(tracking, "clickMap") as? Map<*, *>,
        )
    for (map in maps) {
        for ((k, v) in map) {
            val ks = k?.toString()?.lowercase() ?: continue
            val vs = v?.toString()?.lowercase() ?: ""
            if (
                ks == "ads_type" ||
                ks == "ads_campaign_id" ||
                ks == "ad_id" ||
                ks == "is_sponsored" ||
                ks == "sponsored"
            ) {
                if (vs.isNotEmpty() && vs != "false" && vs != "null" && vs != "0") return true
            }
            if (ks == "widget_group_tracking_id" && (vs.contains("masthead") || vs.contains("monet"))) return true
            if (ks == "entry_source_title" && vs.contains("monet")) return true
            if (vs.contains("monet_banner") || vs.contains("monet_product") || vs.contains("monet")) return true
        }
    }
    return false
}

private fun hasAdBadge(data: Any): Boolean {
    val str = data.toString()
    if (
        str.contains("ads_type", ignoreCase = true) ||
        str.contains("ads_campaign_id", ignoreCase = true) ||
        str.contains("monet_product", ignoreCase = true) ||
        str.contains("monet_banner", ignoreCase = true)
    ) {
        return true
    }
    if (!str.contains("Ad", ignoreCase = false) && !str.contains("Sponsored", ignoreCase = true)) {
        return false
    }
    if (
        str.contains("text=Ad,", ignoreCase = false) ||
        str.contains("text=Ad)", ignoreCase = false) ||
        str.contains("text=Sponsored", ignoreCase = true)
    ) {
        return true
    }
    return false
}

private fun readField(obj: Any?, name: String): Any? {
    var cls: Class<*>? = obj?.javaClass
    while (cls != null && cls != Any::class.java) {
        try {
            val field = cls.getDeclaredField(name)
            field.isAccessible = true
            return field.get(obj)
        } catch (_: NoSuchFieldException) {
            cls = cls.superclass
        } catch (_: Throwable) {
            return null
        }
    }
    return null
}

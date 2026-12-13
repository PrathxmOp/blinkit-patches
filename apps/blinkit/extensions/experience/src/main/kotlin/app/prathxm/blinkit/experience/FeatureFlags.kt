@file:JvmName("FeatureFlags")

package app.prathxm.blinkit.experience

import app.prathxm.blinkit.settings.AdsSettings
import app.prathxm.blinkit.settings.ExperienceSettings
import app.reseam.runtime.Export

private val UNIT_REGEX = Regex("""(\d+(?:\.\d+)?)\s*(kg|g|gm|gms|ml|l|ltr)\b""", RegexOption.IGNORE_CASE)
private val PRICE_REGEX = Regex("""(\d+(?:\.\d+)?)""")

@Export
fun overrideBooleanFlag(delegate: Any?, result: Any?): Any? {
    if (delegate == null) return result
    val key =
        runCatching {
            delegate.javaClass.getDeclaredField("d").apply { isAccessible = true }.get(delegate) as? String
        }.getOrNull() ?: return result

    return when (key) {
        "show_app_rating" -> if (ExperienceSettings.disableAppRating.value) false else result
        "address_app_open_refresh_enabled" -> if (ExperienceSettings.keepAddressOnLaunch.value) false else result
        "post-checkout-order-history-search-enabled" -> if (ExperienceSettings.unlockOrderHistorySearch.value) true else result
        "consumer-app-feeding-india-impact-page-rollout-enabled",
        "consumer-app-feeding-india-impact-page-v-2-rollout-enabled",
        "consumer-app-ambulance-donation-impact-page-rollout" -> if (AdsSettings.hideCartUpsells.value) false else result
        else -> result
    }
}

@Export
fun overrideIntFlag(delegate: Any?, result: Any?): Any? {
    if (delegate == null) return result
    val key =
        runCatching {
            delegate.javaClass.getDeclaredField("d").apply { isAccessible = true }.get(delegate) as? String
        }.getOrNull()
            ?: runCatching {
                delegate.javaClass.getDeclaredField("f").apply { isAccessible = true }.get(delegate) as? String
            }.getOrNull()
            ?: return result

    return when (key) {
        "product_card_video_play_limit",
        "video_play_limit_per_viewport",
        "product_card_video_play_limit_in_grid" -> if (ExperienceSettings.disableAutoplayVideos.value) 0 else result
        "min_app_launch_count_for_notification_prompt" -> if (ExperienceSettings.disableNotificationNag.value) 999999 else result
        else -> result
    }
}

@Export
fun overrideVideoAutoplayInt(value: Any?): Any? {
    return if (ExperienceSettings.disableAutoplayVideos.value) Integer.valueOf(0) else value
}

@Export
fun overrideVideoAutoplayBool(value: Any?): Any? {
    return if (ExperienceSettings.disableAutoplayVideos.value) java.lang.Boolean.FALSE else value
}

@Export
fun shouldSkipGpsPrompt(): Boolean {
    if (!ExperienceSettings.keepAddressOnLaunch.value) return false
    val savedAddress =
        runCatching {
            val helper = Class.forName("com.blinkit.commons.ui.utils.address.a")
            helper.getMethod("a").invoke(null)
        }.getOrNull()
    return savedAddress != null
}

@Export
fun shouldSkipHomeLocationFetch(activity: Any?): Boolean {
    if (!ExperienceSettings.keepAddressOnLaunch.value) return false
    val name = activity?.javaClass?.name ?: return false
    return name.contains("HomeActivity")
}

@Export
fun overrideLiveLocationReady(real: Boolean): Boolean {
    val keep = ExperienceSettings.keepAddressOnLaunch.value
    val hasSaved =
        runCatching {
            val helper = Class.forName("com.blinkit.consumerapp.utils.p")
            helper.getMethod("g").invoke(null) as? Boolean
        }.getOrNull() == true
    return if (keep && hasSaved) false else real
}

@Export
fun shouldUseSavedLocationOnLaunch(): Boolean {
    if (!ExperienceSettings.keepAddressOnLaunch.value) return false
    return runCatching {
        val helper = Class.forName("com.blinkit.consumerapp.utils.p")
        helper.getMethod("g").invoke(null) as? Boolean
    }.getOrNull() == true
}

@Export
fun overrideLocationPromptFrequency(real: Int): Int {
    return if (ExperienceSettings.keepAddressOnLaunch.value) 0 else real
}

@Export
fun overrideLocationPromptDays(real: Int): Int {
    return if (ExperienceSettings.keepAddressOnLaunch.value) 99999 else real
}

@Export
fun dismissIfLocationShowcase(fragment: Any?, showcaseData: Any?): Boolean {
    if (!ExperienceSettings.keepAddressOnLaunch.value || fragment == null || showcaseData == null) return false
    val data = showcaseData.toString()
    val isLocationPrompt =
        data.contains("enable_permission", ignoreCase = true) ||
            data.contains("location permission", ignoreCase = true) ||
            data.contains("SOURCE_LOCATION_DENIED", ignoreCase = true)
    if (isLocationPrompt) {
        runCatching {
            val m = fragment.javaClass.getMethod("E3", Boolean::class.javaPrimitiveType, Boolean::class.javaPrimitiveType)
            m.invoke(fragment, false, false)
        }
    }
    return isLocationPrompt
}

@Export
@Suppress("DEPRECATION")
fun shouldSkipLocationDialog(dialogFragment: Any?, tag: Any?): Boolean {
    if (!ExperienceSettings.keepAddressOnLaunch.value) return false
    val tagStr = tag?.toString()
    if (tagStr == "launch_permissions_settings") {
        return true
    }
    if (tagStr != "blinkit_dialog") return false
    return runCatching {
        val args = findBundleField(dialogFragment) ?: return false
        val data = args.getSerializable("bottom_show_case_data")?.toString() ?: return false
        data.contains("enable_permission", ignoreCase = true) ||
            data.contains("location permission", ignoreCase = true) ||
            data.contains("SOURCE_LOCATION_DENIED", ignoreCase = true)
    }.getOrDefault(false)
}

private fun findBundleField(obj: Any?): android.os.Bundle? {
    var cls: Class<*>? = obj?.javaClass
    while (cls != null && cls != Any::class.java) {
        for (field in cls.declaredFields) {
            if (field.type == android.os.Bundle::class.java) {
                field.isAccessible = true
                val value = runCatching { field.get(obj) as? android.os.Bundle }.getOrNull()
                if (value != null && value.containsKey("bottom_show_case_data")) {
                    return value
                }
            }
        }
        cls = cls.superclass
    }
    return null
}

@Export
fun filterOverlayBadges(mapObj: Any?): Any? {
    if (!ExperienceSettings.hideBoughtEarlierBadge.value || mapObj !is Map<*, *>) return mapObj
    var changed = false
    val out = LinkedHashMap<Any?, Any?>(mapObj.size)
    for ((k, v) in mapObj) {
        if (isBoughtEarlierBadge(k, v)) {
            changed = true
        } else {
            out[k] = v
        }
    }
    return if (changed) out else mapObj
}

@Export
fun filterOverlayBadgesInPlace(mapObj: Any?) {
    if (!ExperienceSettings.hideBoughtEarlierBadge.value || mapObj !is MutableMap<*, *>) return
    val it = mapObj.entries.iterator()
    while (it.hasNext()) {
        val entry = it.next()
        if (isBoughtEarlierBadge(entry.key, entry.value)) {
            runCatching { it.remove() }
        }
    }
}

private fun isBoughtEarlierBadge(key: Any?, value: Any?): Boolean {
    val ks = key?.toString()?.lowercase() ?: ""
    if (ks.contains("bought_earlier")) return true
    val vs = value?.toString()?.lowercase() ?: ""
    return vs.contains("bought_earlier") || vs.contains("bought earlier")
}

@Export
fun filterInventoryInfo(result: Any?): Any? {
    return if (ExperienceSettings.hideScarcityBadges.value) null else result
}

@Export
fun overridePrintCompression(real: Boolean): Boolean {
    return if (ExperienceSettings.disablePrintCompression.value) false else real
}

@Export
fun filterSplashDataList(result: Any?): Any? {
    return if (ExperienceSettings.skipPromoSplash.value) null else result
}

@Export
fun computeRealDiscountOffer(card: Any?, pricingInfo: Any?): Any? {
    if (!ExperienceSettings.showRealDiscountPercent.value || card == null || pricingInfo == null) return pricingInfo
    runCatching {
        val promoStr = findFieldValue(card, "promoOffer")?.toString() ?: ""
        val cardOfferStr = findFieldValue(card, "offer")?.toString() ?: ""
        if (promoStr.contains("%") || cardOfferStr.contains("%")) return pricingInfo

        val offerField = pricingInfo.javaClass.getDeclaredField("offer").apply { isAccessible = true }
        val existingOffer = offerField.get(pricingInfo)
        val existingText = existingOffer?.let { findFieldValue(it, "text")?.toString() ?: it.toString() } ?: ""
        if (existingOffer != null && existingText.contains("%")) return pricingInfo

        val mrpTd = findFieldValue(pricingInfo, "mrp") ?: return pricingInfo
        val priceTd = findFieldValue(pricingInfo, "price") ?: return pricingInfo
        val mrpStr = findFieldValue(mrpTd, "text")?.toString() ?: mrpTd.toString()
        val priceStr = findFieldValue(priceTd, "text")?.toString() ?: priceTd.toString()
        val mrp = PRICE_REGEX.find(mrpStr)?.groupValues?.get(1)?.toDoubleOrNull() ?: return pricingInfo
        val price = PRICE_REGEX.find(priceStr)?.groupValues?.get(1)?.toDoubleOrNull() ?: return pricingInfo
        if (mrp <= price || mrp <= 0.0) return pricingInfo

        val pct = kotlin.math.round((mrp - price) * 100.0 / mrp).toInt()
        if (pct <= 0) return pricingInfo
        if (existingOffer != null && pct >= 5) return pricingInfo

        val label = if (pct < 5) "Only $pct% OFF" else "$pct% OFF"
        val td =
            Class.forName("com.zomato.ui.atomiclib.data.text.TextData")
                .getConstructor(String::class.java)
                .newInstance(label)
        offerField.set(pricingInfo, td)
    }
    return pricingInfo
}

@Export
fun computeUnitPrice(card: Any?, existing: Any?): Any? {
    if (!ExperienceSettings.showUnitPrice.value || existing != null || card == null) return existing
    return runCatching {
        val pricingInfo = findFieldValue(card, "pricingInfo") ?: return existing
        val priceTextData = findFieldValue(pricingInfo, "price") ?: return existing
        val priceStr = findFieldValue(priceTextData, "text")?.toString() ?: priceTextData.toString()
        val priceMatch = PRICE_REGEX.find(priceStr) ?: return existing
        val price = priceMatch.groupValues[1].toDoubleOrNull() ?: return existing
        if (price <= 0.0) return existing

        val variantStr =
            listOfNotNull(
                findFieldValue(card, "variantInfo")?.toString(),
                findFieldValue(card, "productInfo")?.toString(),
                findFieldValue(card, "displayName")?.toString(),
            ).joinToString(" ")
        val unitMatch = UNIT_REGEX.find(variantStr) ?: return existing
        val qtyRaw = unitMatch.groupValues[1].toDoubleOrNull() ?: return existing
        val unitRaw = unitMatch.groupValues[2].lowercase()
        val (baseQty, baseLabel) =
            when (unitRaw) {
                "kg" -> qtyRaw * 1000.0 to "100g"
                "g", "gm", "gms" -> qtyRaw to "100g"
                "l", "ltr" -> qtyRaw * 1000.0 to "100ml"
                "ml" -> qtyRaw to "100ml"
                else -> return existing
            }
        if (baseQty <= 0.0) return existing
        val per100 = price * 100.0 / baseQty
        val formatted =
            if (per100 >= 10.0) {
                "₹${per100.toInt()}/$baseLabel"
            } else {
                String.format(java.util.Locale.US, "₹%.1f/%s", per100, baseLabel)
            }
        Class.forName("com.zomato.ui.atomiclib.data.text.TextData")
            .getConstructor(String::class.java)
            .newInstance(formatted)
    }.getOrDefault(existing)
}

private fun findFieldValue(obj: Any?, name: String): Any? {
    var cls: Class<*>? = obj?.javaClass
    while (cls != null && cls != Any::class.java) {
        try {
            val f = cls.getDeclaredField(name)
            f.isAccessible = true
            return f.get(obj)
        } catch (_: NoSuchFieldException) {
            cls = cls.superclass
        } catch (_: Throwable) {
            return null
        }
    }
    return null
}

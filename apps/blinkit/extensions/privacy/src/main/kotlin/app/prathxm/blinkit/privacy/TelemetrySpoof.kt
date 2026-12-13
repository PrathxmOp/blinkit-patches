@file:JvmName("TelemetrySpoof")

package app.prathxm.blinkit.privacy

import app.prathxm.blinkit.settings.PrivacySettings
import app.reseam.runtime.Export
import kotlin.random.Random

private val sessionRandomBattery: Float by lazy {
    Random.nextInt(80, 101).toFloat()
}

@Export
fun batteryLevel(realLevel: Float): Float {
    return when (PrivacySettings.batteryMode.value) {
        "off" -> realLevel
        "fixed" -> PrivacySettings.batteryLevel.value.toFloat()
        else -> sessionRandomBattery
    }
}

@Export
fun sanitizeDeviceMap(mapObj: Any?) {
    if (!PrivacySettings.redactHardware.value) return
    @Suppress("UNCHECKED_CAST")
    val map = mapObj as? MutableMap<Any?, Any?> ?: return
    runCatching {
        map.remove("imei")
        map.remove("serial_number")
        if (map.containsKey("cpu_level")) map["cpu_level"] = "LOW"
        if (map.containsKey("memory_level")) map["memory_level"] = "LOW"
        if (map.containsKey("storage_level")) map["storage_level"] = "LOW"
        if (map.containsKey("battery_level")) map["battery_level"] = "HIGH"
        if (map.containsKey("is_accessibility_enabled")) map["is_accessibility_enabled"] = false
        if (map.containsKey("is_screen_reader_on")) map["is_screen_reader_on"] = false
    }
}

@Export
fun isGhostMode(): Boolean = PrivacySettings.ghostMode.value

@Export
fun unit(): Any = Unit

@Export
fun filterSearchHistory(key: Any?, result: Any?): Any? {
    if (PrivacySettings.ghostMode.value && key?.toString() == "search_history") {
        return emptyList<Any>()
    }
    return result
}

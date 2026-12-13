@file:JvmName("BlinkitSettingsEntry")

package app.prathxm.blinkit.settings

import app.prathxm.blinkit.settings.SecuritySettings
import app.reseam.runtime.Export
import app.reseam.runtime.Reseam

@Export
fun handleDeeplink(url: String?): Boolean {
    if (url == "grofers://reseam/settings") {
        Reseam.openSettings("blinkit-patches")
        return true
    }
    return false
}

@Export
fun withPatchesId(list: List<String>?): List<String> {
    val result = list?.toMutableList() ?: mutableListOf()
    if ("blinkit_patches" !in result) result.add("blinkit_patches")
    if (SecuritySettings.unlockDevOptions.value && "development_options" !in result) {
        result.add("development_options")
    }
    return result
}

@Export
fun bypassMockLocationLogin(listener: Any?) {
    if (!SecuritySettings.unlockDevMockLocation.value || listener == null) return
    runCatching {
        val field = listener.javaClass.getDeclaredField("a")
        field.isAccessible = true
        val mode = field.getByte(listener)
        if (mode.toInt() == 3) {
            field.setByte(listener, 10.toByte())
        }
    }
}

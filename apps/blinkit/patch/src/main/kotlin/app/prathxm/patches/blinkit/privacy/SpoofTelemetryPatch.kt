package app.prathxm.patches.blinkit.privacy

import app.prathxm.blinkit.privacy.bindings.TelemetrySpoof
import app.prathxm.blinkit.settings.BlinkitStrings
import app.prathxm.blinkit.settings.PrivacySettings
import app.prathxm.patches.blinkit.BlinkitPatchStrings
import app.prathxm.patches.blinkit.core.BLINKIT
import app.prathxm.patches.blinkit.core.blinkitSettings
import app.reseam.patch.Type
import app.reseam.patch.after
import app.reseam.patch.alwaysReturn
import app.reseam.patch.before
import app.reseam.patch.dex.AccessFlags
import app.reseam.patch.klass
import app.reseam.patch.method
import app.reseam.patch.patch
import app.reseam.patch.settings.SettingsPage
import app.reseam.patch.settings.Vector
import app.reseam.patch.settings.gate
import app.reseam.patch.settings.section

private val deviceDetailsClass = klass("com.blinkit.devicedetails.b")
private val deviceAnalyticsClass = klass("com.blinkit.analytics.core.models.b")
private val jumboQueueClass = klass("com.blinkit.analytics.core.jumbo.a")
private val searchHistoryHelperClass = klass("com.blinkit.quickdelivery.ui.screens.search.helpers.i")
private val callbacksImplClass = klass("com.blinkit.quickdelivery.init.callbacks.b")

private val getBatteryLevel = method("getBatteryLevel") {
    inClass(deviceDetailsClass)
    flags(AccessFlags.STATIC)
    params()
    returns(Type.Float)
    calls {
        owner("android.os.BatteryManager")
        name("getIntProperty")
    }
}

private val isVpnConnected = method("isVpnConnected") {
    inClass(deviceDetailsClass)
    flags(AccessFlags.STATIC)
    params("android.content.Context")
    returns(Type.Boolean)
    calls {
        owner("android.net.NetworkCapabilities")
        name("hasTransport")
    }
}

private val buildDeviceMap = method("buildDeviceMap") {
    inClass(deviceAnalyticsClass)
    strings("os_version", "battery_level")
    params()
    returns("kotlin.collections.builders.MapBuilder")
}

private val jumboDispatch = method("jumboDispatch") {
    inClass(jumboQueueClass)
    name("a")
    params("kotlin.jvm.functions.Function0")
    returns(Type.Void)
}

private val saveSearchHistory = method("saveSearchHistory") {
    inClass(searchHistoryHelperClass)
    name("a")
    paramCount(2)
    returns("java.lang.Object")
}

private val readSearchHistory = method("readSearchHistory") {
    inClass(callbacksImplClass)
    name("c0")
    params("java.lang.String")
    returns("java.util.List")
}

private val batteryPage =
    SettingsPage(
        "battery",
        BlinkitStrings.pageBattery,
        order = 10,
        summary = BlinkitStrings.pageBatterySummary,
        icon = Vector.lucide("battery-charging"),
    )

val spoofTelemetry = patch(BlinkitPatchStrings.spoofTelemetry) {
    description(BlinkitPatchStrings.spoofTelemetryDescription)
    compatibleWith(BLINKIT)
    settings(
        blinkitSettings,
        section(batteryPage, BlinkitStrings.sectionBatteryMode, PrivacySettings.batteryMode),
        section(batteryPage, BlinkitStrings.sectionBatteryFixed, PrivacySettings.batteryLevel),
        section(
            BlinkitStrings.sectionPrivacy,
            PrivacySettings.ghostMode,
            PrivacySettings.redactHardware,
            PrivacySettings.hideVpn,
        ),
    )

    execute {
        getBatteryLevel.after {
            returnValue(TelemetrySpoof.batteryLevel(result))
        }
        buildDeviceMap.after {
            TelemetrySpoof.sanitizeDeviceMap(result)
        }
        gate(PrivacySettings.hideVpn) {
            isVpnConnected.alwaysReturn(false)
        }
        jumboDispatch.before {
            whenTrue(TelemetrySpoof.isGhostMode()) {
                returnVoid()
            }
        }
        saveSearchHistory.before {
            whenTrue(TelemetrySpoof.isGhostMode()) {
                returnValue(TelemetrySpoof.unit())
            }
        }
        readSearchHistory.after {
            returnValue(TelemetrySpoof.filterSearchHistory(param(0), result).cast("java.util.List"))
        }
    }
}

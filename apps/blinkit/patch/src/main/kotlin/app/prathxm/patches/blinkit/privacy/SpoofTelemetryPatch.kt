package app.prathxm.patches.blinkit.privacy

import app.prathxm.blinkit.privacy.bindings.TelemetrySpoof
import app.prathxm.blinkit.settings.BlinkitStrings
import app.prathxm.blinkit.settings.PrivacySettings
import app.prathxm.patches.blinkit.BlinkitPatchStrings
import app.prathxm.patches.blinkit.core.BLINKIT
import app.prathxm.patches.blinkit.core.blinkitSettings
import app.reseam.patch.after
import app.reseam.patch.alwaysReturn
import app.reseam.patch.before
import app.reseam.patch.patch
import app.reseam.patch.settings.SettingsPage
import app.reseam.patch.settings.Vector
import app.reseam.patch.settings.gate
import app.reseam.patch.settings.section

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

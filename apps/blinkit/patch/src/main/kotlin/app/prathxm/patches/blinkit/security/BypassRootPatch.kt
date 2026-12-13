package app.prathxm.patches.blinkit.security

import app.prathxm.blinkit.settings.BlinkitStrings
import app.prathxm.blinkit.settings.SecuritySettings
import app.prathxm.patches.blinkit.BlinkitPatchStrings
import app.prathxm.patches.blinkit.core.BLINKIT
import app.prathxm.patches.blinkit.core.blinkitSettings
import app.reseam.patch.alwaysReturn
import app.reseam.patch.patch
import app.reseam.patch.settings.gate
import app.reseam.patch.settings.section

val bypassRoot = patch(BlinkitPatchStrings.bypassRoot) {
    description(BlinkitPatchStrings.bypassRootDescription)
    compatibleWith(BLINKIT)
    settings(blinkitSettings, section(BlinkitStrings.sectionSecurity, SecuritySettings.bypassRoot))

    execute {
        gate(SecuritySettings.bypassRoot) {
            isDeviceRooted.alwaysReturn(false)
        }
    }
}

package app.prathxm.patches.blinkit.security

import app.prathxm.blinkit.settings.BlinkitStrings
import app.prathxm.blinkit.settings.SecuritySettings
import app.prathxm.blinkit.settings.bindings.BlinkitSettingsEntry
import app.prathxm.patches.blinkit.BlinkitPatchStrings
import app.prathxm.patches.blinkit.core.BLINKIT
import app.prathxm.patches.blinkit.core.blinkitSettings
import app.reseam.patch.alwaysReturn
import app.reseam.patch.before
import app.reseam.patch.patch
import app.reseam.patch.settings.gate
import app.reseam.patch.settings.section

val disableForceUpdate = patch(BlinkitPatchStrings.disableForceUpdate) {
    description(BlinkitPatchStrings.disableForceUpdateDescription)
    compatibleWith(BLINKIT)
    settings(blinkitSettings, section(BlinkitStrings.sectionSecurity, SecuritySettings.disableForceUpdate))

    execute {
        gate(SecuritySettings.disableForceUpdate) {
            isMandatoryOrBlockingUpdate.alwaysReturn(false)
            shouldPromptOptionalUpdate.alwaysReturn(false)
        }
    }
}

val unlockDevOptions = patch(BlinkitPatchStrings.unlockDevOptions) {
    description(BlinkitPatchStrings.unlockDevOptionsDescription)
    compatibleWith(BLINKIT)
    settings(
        blinkitSettings,
        section(
            BlinkitStrings.sectionSecurity,
            SecuritySettings.unlockDevOptions,
            SecuritySettings.unlockDevMockLocation,
        ),
    )

    execute {
        // Profile entry handled dynamically in BlinkitSettingsEntry.withPatchesId
        devOptionsClickListener.before {
            BlinkitSettingsEntry.bypassMockLocationLogin(thisObject)
        }
    }
}

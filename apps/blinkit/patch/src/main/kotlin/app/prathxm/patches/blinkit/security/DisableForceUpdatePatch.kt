package app.prathxm.patches.blinkit.security

import app.prathxm.blinkit.settings.BlinkitStrings
import app.prathxm.blinkit.settings.SecuritySettings
import app.prathxm.blinkit.settings.bindings.BlinkitSettingsEntry
import app.prathxm.patches.blinkit.BlinkitPatchStrings
import app.prathxm.patches.blinkit.core.BLINKIT
import app.prathxm.patches.blinkit.core.blinkitSettings
import app.reseam.patch.Type
import app.reseam.patch.alwaysReturn
import app.reseam.patch.before
import app.reseam.patch.dex.AccessFlags
import app.reseam.patch.klass
import app.reseam.patch.method
import app.reseam.patch.patch
import app.reseam.patch.settings.gate
import app.reseam.patch.settings.section

private val nonPlayStoreUpdateHelper = klass("com.blinkit.app.update.nonplaystore.e")

private val isMandatoryOrBlockingUpdate = method("isMandatoryOrBlockingUpdate") {
    inClass(nonPlayStoreUpdateHelper)
    flags(AccessFlags.STATIC)
    params(
        "com.blinkit.app.update.core.configuration.OptionalUpdateConfiguration",
        "com.blinkit.app.update.core.configuration.MandatoryUpdateConfiguration",
        "com.blinkit.app.update.core.constants.AppUpdateType",
    )
    returns(Type.Boolean)
}

private val shouldPromptOptionalUpdate = method("shouldPromptOptionalUpdate") {
    inClass(nonPlayStoreUpdateHelper)
    flags(AccessFlags.STATIC)
    strings("last_app_update_ignored_timestamp")
    returns(Type.Boolean)
}

private val devOptionsClickListener = method("devOptionsClickListener") {
    inClass(klass("com.blinkit.consumerapp.devoptions.views.a"))
    name("onClick")
    params("android.view.View")
    returns(Type.Void)
}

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

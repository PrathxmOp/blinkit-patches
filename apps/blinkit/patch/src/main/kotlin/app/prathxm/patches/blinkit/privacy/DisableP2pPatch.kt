package app.prathxm.patches.blinkit.privacy

import app.prathxm.blinkit.settings.BlinkitStrings
import app.prathxm.blinkit.settings.PrivacySettings
import app.prathxm.patches.blinkit.BlinkitPatchStrings
import app.prathxm.patches.blinkit.core.BLINKIT
import app.prathxm.patches.blinkit.core.blinkitSettings
import app.reseam.patch.Type
import app.reseam.patch.alwaysReturn
import app.reseam.patch.klass
import app.reseam.patch.method
import app.reseam.patch.patch
import app.reseam.patch.settings.gate
import app.reseam.patch.settings.section

private val p2pServiceClass = klass("com.blinkit.peer2peer.service.P2pService")

private val p2pOnStartCommand = method("p2pOnStartCommand") {
    inClass(p2pServiceClass)
    params("android.content.Intent", Type.Int, Type.Int)
    returns(Type.Int)
}

val disableP2p = patch(BlinkitPatchStrings.disableP2p) {
    description(BlinkitPatchStrings.disableP2pDescription)
    compatibleWith(BLINKIT)
    settings(blinkitSettings, section(BlinkitStrings.sectionPrivacy, PrivacySettings.disableP2p))

    execute {
        gate(PrivacySettings.disableP2p) {
            p2pOnStartCommand.alwaysReturn(2)
        }
    }
}

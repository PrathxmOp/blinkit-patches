package app.prathxm.patches.blinkit.security

import app.prathxm.blinkit.settings.BlinkitStrings
import app.prathxm.blinkit.settings.SecuritySettings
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

private val paymentUtilsClass = klass("payments.zomato.paymentkit.paymentszomato.utils.b")

private val suBinaryCheck = method("suBinaryCheck") {
    inClass(paymentUtilsClass)
    strings("/system/app/Superuser.apk", "/sbin/su")
    params()
    returns(Type.Boolean)
}

val bypassRoot = patch(BlinkitPatchStrings.bypassRoot) {
    description(BlinkitPatchStrings.bypassRootDescription)
    compatibleWith(BLINKIT)
    settings(blinkitSettings, section(BlinkitStrings.sectionSecurity, SecuritySettings.bypassRoot))

    execute {
        gate(SecuritySettings.bypassRoot) {
            suBinaryCheck.alwaysReturn(false)
        }
    }
}

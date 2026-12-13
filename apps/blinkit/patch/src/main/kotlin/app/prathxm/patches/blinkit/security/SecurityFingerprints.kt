package app.prathxm.patches.blinkit.security

import app.reseam.patch.Type
import app.reseam.patch.dex.AccessFlags
import app.reseam.patch.klass
import app.reseam.patch.method

internal val isDeviceRooted = method("isDeviceRooted") {
    strings("/system/app/Superuser.apk", "/sbin/su")
    params()
    returns(Type.Boolean)
}

internal val isMandatoryOrBlockingUpdate = method("isMandatoryOrBlockingUpdate") {
    flags(AccessFlags.STATIC)
    params(
        "com.blinkit.app.update.core.configuration.OptionalUpdateConfiguration",
        "com.blinkit.app.update.core.configuration.MandatoryUpdateConfiguration",
        "com.blinkit.app.update.core.constants.AppUpdateType",
    )
    returns(Type.Boolean)
}

internal val shouldPromptOptionalUpdate = method("shouldPromptOptionalUpdate") {
    flags(AccessFlags.STATIC)
    strings("last_app_update_ignored_timestamp")
    returns(Type.Boolean)
}

internal val devOptionsClickListener =
    klass("devOptionsClickListener") {
        strings("Login to use mock location")
    }.method("onClick")

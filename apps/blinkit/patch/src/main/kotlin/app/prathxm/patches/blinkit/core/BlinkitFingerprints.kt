package app.prathxm.patches.blinkit.core

import app.reseam.patch.Type
import app.reseam.patch.dex.ref
import app.reseam.patch.fieldTarget
import app.reseam.patch.klass
import app.reseam.patch.method

internal val handleDeeplinkMethod = method("handleDeeplinkMethod") {
    strings("DEEPLINK_HANDLED", "IN_APP_LINK_UNSUPPORTED")
    params("android.content.Context", Type.String)
    returns(Type.Boolean)
}

private val profileTransformerClass =
    klass("profileTransformer") {
        strings("development_options", "blinkit_money_tile")
    }

internal val profileAllowedIdsClinit = profileTransformerClass.method("<clinit>")

internal val profileLoggedInIds =
    fieldTarget("profileLoggedInIds") {
        profileTransformerClass.classDef.staticFields
            .filter { it.fieldType == "Ljava/util/List;" }[0]
            .ref
    }

internal val profileLoggedOutIds =
    fieldTarget("profileLoggedOutIds") {
        profileTransformerClass.classDef.staticFields
            .filter { it.fieldType == "Ljava/util/List;" }[1]
            .ref
    }

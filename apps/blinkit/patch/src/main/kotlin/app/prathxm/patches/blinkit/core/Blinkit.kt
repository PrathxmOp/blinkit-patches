package app.prathxm.patches.blinkit.core

import app.prathxm.blinkit.settings.bindings.BlinkitSettingsEntry
import app.reseam.patch.Type
import app.reseam.patch.after
import app.reseam.patch.before
import app.reseam.patch.dex.AccessFlags
import app.reseam.patch.field
import app.reseam.patch.invoke
import app.reseam.patch.klass
import app.reseam.patch.method
import app.reseam.patch.settings.About
import app.reseam.patch.settings.Brand
import app.reseam.patch.settings.Color
import app.reseam.patch.settings.ColorScheme
import app.reseam.patch.settings.Link
import app.reseam.patch.settings.Logo
import app.reseam.patch.settings.Vector
import app.reseam.patch.settings.Verbatim
import app.reseam.patch.settings.settingsHost

val BLINKIT = "com.grofers.customerapp.lit"("18.43.0")

private val deeplinkRouterClass = klass("com.blinkit.consumerapp.deeplink.a")
private val profileTransformerClass = klass("com.blinkit.quickdelivery.compose.pagetransformer.transformers.profile.d")

private val profileTransformerClinit = profileTransformerClass.method("<clinit>")
private val profileLoggedInIds = profileTransformerClass.field("f")
private val profileLoggedOutIds = profileTransformerClass.field("g")

private val handleDeeplinkMethod = method("handleDeeplink") {
    inClass(deeplinkRouterClass)
    flags(AccessFlags.STATIC)
    paramCount(5)
    param(0, "android.content.Context")
    param(2, Type.String)
    returns(Type.Boolean)
}

val blinkitBrand =
    Brand(
        name = "Prathxm",
        light =
            ColorScheme(
                primary = Color.hex("#0C831F"),
                onPrimary = Color.hex("#FFFFFF"),
                primaryContainer = Color.hex("#F8CB46"),
                onPrimaryContainer = Color.hex("#1A1A1A"),
                secondaryContainer = Color.hex("#E8F5E9"),
                onSecondaryContainer = Color.hex("#1B5E20"),
                surface = Color.hex("#F9F9F9"),
                surfaceContainerLow = Color.hex("#F3F3F3"),
                surfaceContainer = Color.hex("#EEEEEE"),
                surfaceContainerHigh = Color.hex("#E8E8E8"),
                surfaceContainerHighest = Color.hex("#E2E2E2"),
                onSurface = Color.hex("#1B1B1B"),
                onSurfaceVariant = Color.hex("#474747"),
                outline = Color.hex("#777777"),
                outlineVariant = Color.hex("#C6C6C6"),
                error = Color.hex("#B3261E"),
                onError = Color.hex("#FFFFFF"),
                errorContainer = Color.hex("#F9DEDC"),
                onErrorContainer = Color.hex("#410E0B"),
                scrim = Color.hex("#000000"),
            ),
        dark =
            ColorScheme(
                primary = Color.hex("#F8CB46"),
                onPrimary = Color.hex("#000000"),
                primaryContainer = Color.hex("#0C831F"),
                onPrimaryContainer = Color.hex("#FFFFFF"),
                secondaryContainer = Color.hex("#1E3A24"),
                onSecondaryContainer = Color.hex("#C8E6C9"),
                surface = Color.hex("#0A0A0A"),
                surfaceContainerLow = Color.hex("#111111"),
                surfaceContainer = Color.hex("#171717"),
                surfaceContainerHigh = Color.hex("#1F1F1F"),
                surfaceContainerHighest = Color.hex("#262626"),
                onSurface = Color.hex("#EEEEEE"),
                onSurfaceVariant = Color.hex("#A1A1A1"),
                outline = Color.hex("#919191"),
                outlineVariant = Color.hex("#393939"),
                error = Color.hex("#F2B8B5"),
                onError = Color.hex("#601410"),
                errorContainer = Color.hex("#8C1D18"),
                onErrorContainer = Color.hex("#F9DEDC"),
                scrim = Color.hex("#000000"),
            ),
        logo = Logo(light = Vector.lucide("zap"), dark = Vector.lucide("zap")),
    )

private const val PROFILE_ASSET = "assets/profile/cw_page_v2.json"

private fun injectProfileEntry(json: String): String {
    val anchor = "\"id\": \"content_preferences\""
    val anchorIdx = json.indexOf(anchor)
    if (anchorIdx == -1 || json.contains("\"id\": \"blinkit_patches\"")) return json

    // Walk backwards to the opening '{' of "identity", then to the parent component's '{'.
    fun findEnclosingBrace(fromIndex: Int): Int {
        var d = 0
        for (i in fromIndex downTo 0) {
            when (json[i]) {
                '}' -> d++
                '{' -> {
                    if (d == 0) return i
                    d--
                }
            }
        }
        return -1
    }

    val identityStart = findEnclosingBrace(anchorIdx)
    if (identityStart <= 0) return json
    val start = findEnclosingBrace(identityStart - 1)
    if (start == -1) return json

    val cleanRow =
        """
        {
            "type": "header",
            "identity": {
                "id": "blinkit_patches"
            },
            "data": {
                "title": {
                    "text": "Prathxm Menu",
                    "color": "color.text.black",
                    "typography": "tosb300"
                },
                "left_media": {
                    "type": "image",
                    "image": {
                        "url": "https://cdn.grofers.com/layout-engine/v2/blinkit-studio/2026-07/Content-pref-Light/Content-pref-Light_light.png",
                        "width": 20,
                        "height": 20
                    }
                },
                "right_icon": {
                    "code": "icon.code.chevron-right",
                    "color": "color.base.grey.400",
                    "size": "is400"
                }
            },
            "interactions": {
                "click": {
                    "actions": [
                        {
                            "type": "blinkit_deeplink",
                            "data": {
                                "url": "grofers://reseam/settings"
                            }
                        }
                    ]
                }
            },
            "layout_config": {
                "background": [
                    {
                        "spacing": "t:s120;l:s120;r:s120;"
                    },
                    {
                        "spacing": "s120",
                        "color": "color.surface.primary",
                        "corner": "r120"
                    }
                ],
                "indication": "sub_element_alpha"
            }
        }
        """.trimIndent()

    return buildString(json.length + cleanRow.length + 8) {
        append(json, 0, start)
        append(cleanRow)
        append(",\n\t\t\t")
        append(json, start, json.length)
    }
}

val prathxmAbout =
    About(
        links = listOf(
            Link(Verbatim("GitHub"), "https://github.com/PrathxmOp", Vector.lucide("globe")),
            Link(Verbatim("Telegram"), "https://t.me/Prathxm_Op", Vector.lucide("send")),
        ),
        actions = listOf(
            Link(Verbatim("Donate"), "https://github.com/sponsors/PrathxmOp", Vector.lucide("heart")),
        ),
    )

val blinkitSettings = settingsHost("blinkit") {
    compatibleWith(BLINKIT)
    brand(blinkitBrand)
    about(prathxmAbout)

    install {
        val raw = (files.read(PROFILE_ASSET) ?: error("Missing $PROFILE_ASSET")).toString(Charsets.UTF_8)
        val updated = injectProfileEntry(raw)
        if (updated != raw) {
            files.write(PROFILE_ASSET, updated.toByteArray(Charsets.UTF_8))
        }

        profileTransformerClinit.after {
            setStatic(
                profileLoggedInIds,
                BlinkitSettingsEntry.withPatchesId(staticField(profileLoggedInIds)),
            )
            setStatic(
                profileLoggedOutIds,
                BlinkitSettingsEntry.withPatchesId(staticField(profileLoggedOutIds)),
            )
        }

        handleDeeplinkMethod.before {
            whenTrue(BlinkitSettingsEntry.handleDeeplink(param(2))) {
                returnTrue()
            }
        }
    }
}

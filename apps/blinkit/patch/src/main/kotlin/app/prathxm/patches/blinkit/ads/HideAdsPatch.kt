package app.prathxm.patches.blinkit.ads

import app.prathxm.blinkit.ads.bindings.AdFilter
import app.prathxm.blinkit.settings.AdsSettings
import app.prathxm.blinkit.settings.BlinkitStrings
import app.prathxm.patches.blinkit.BlinkitPatchStrings
import app.prathxm.patches.blinkit.core.BLINKIT
import app.prathxm.patches.blinkit.core.blinkitSettings
import app.reseam.patch.after
import app.reseam.patch.before
import app.reseam.patch.dex.AccessFlags
import app.reseam.patch.klass
import app.reseam.patch.method
import app.reseam.patch.patch
import app.reseam.patch.settings.section

private val cwSnippetDeserializerClass = klass("com.blinkit.commonwidgetized.core.models.snippet.deserializer.a")
private val cwComposeDeserializerClass = klass("com.blinkit.commonwidgetized.compose.models.component.deserializer.a")
private val searchListingFragmentClass = klass("com.blinkit.quickdelivery.ui.screens.search.views.SearchListingFragment")

private val deserializeSnippet = method("deserializeSnippet") {
    inClass(cwSnippetDeserializerClass)
    strings("widget_type", "PARSING_ERROR_DEBUG")
    paramCount(3)
}

private val deserializeComposeComponent = method("deserializeComposeComponent") {
    inClass(cwComposeDeserializerClass)
    flags(AccessFlags.STATIC)
    params("com.google.gson.p", "java.lang.String")
    returns("com.blinkit.commonwidgetized.compose.models.component.CwComposeComponentModel")
}

private val searchHandleResponse = method("searchHandleResponse") {
    inClass(searchListingFragmentClass)
    params(
        "com.blinkit.commons.core.loadingoverlays.ApiRequestType",
        "com.blinkit.commonwidgetized.ui.models.response.CwResponse",
    )
}

val hideAds = patch(BlinkitPatchStrings.hideAds) {
    description(BlinkitPatchStrings.hideAdsDescription)
    compatibleWith(BLINKIT)
    settings(blinkitSettings, section(BlinkitStrings.sectionAds, AdsSettings.hideAds, AdsSettings.hideCartUpsells))

    execute {
        deserializeSnippet.after {
            returnValue(AdFilter.filterSnippet(result))
        }
        deserializeComposeComponent.after {
            returnValue(
                AdFilter.filterComposeComponent(result)
                    .cast("com.blinkit.commonwidgetized.compose.models.component.CwComposeComponentModel")
            )
        }
        searchHandleResponse.before {
            AdFilter.filterSearchResponse(param(1))
        }
    }
}

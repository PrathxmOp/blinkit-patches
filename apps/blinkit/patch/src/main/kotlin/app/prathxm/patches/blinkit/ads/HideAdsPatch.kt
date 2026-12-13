package app.prathxm.patches.blinkit.ads

import app.prathxm.blinkit.ads.bindings.AdFilter
import app.prathxm.blinkit.settings.AdsSettings
import app.prathxm.blinkit.settings.BlinkitStrings
import app.prathxm.patches.blinkit.BlinkitPatchStrings
import app.prathxm.patches.blinkit.core.BLINKIT
import app.prathxm.patches.blinkit.core.blinkitSettings
import app.reseam.patch.after
import app.reseam.patch.before
import app.reseam.patch.patch
import app.reseam.patch.settings.section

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

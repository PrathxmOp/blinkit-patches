package app.prathxm.patches.blinkit.experience

import app.prathxm.blinkit.experience.bindings.FeatureFlags
import app.prathxm.blinkit.settings.BlinkitStrings
import app.prathxm.blinkit.settings.ExperienceSettings
import app.prathxm.patches.blinkit.BlinkitPatchStrings
import app.prathxm.patches.blinkit.core.BLINKIT
import app.prathxm.patches.blinkit.core.blinkitSettings
import app.reseam.patch.after
import app.reseam.patch.alwaysReturnNull
import app.reseam.patch.before
import app.reseam.patch.patch
import app.reseam.patch.settings.gate
import app.reseam.patch.settings.section

val experienceTweaks = patch(BlinkitPatchStrings.experienceTweaks) {
    description(BlinkitPatchStrings.experienceTweaksDescription)
    compatibleWith(BLINKIT)
    settings(
        blinkitSettings,
        section(
            BlinkitStrings.sectionExperience,
            ExperienceSettings.disableAutoplayVideos,
            ExperienceSettings.keepAddressOnLaunch,
            ExperienceSettings.hideBoughtEarlierBadge,
            ExperienceSettings.hideScarcityBadges,
            ExperienceSettings.showUnitPrice,
            ExperienceSettings.disableNotificationNag,
            ExperienceSettings.unlockOrderHistorySearch,
            ExperienceSettings.disablePrintCompression,
            ExperienceSettings.showRealDiscountPercent,
            ExperienceSettings.skipPromoSplash,
            ExperienceSettings.disableAppRating,
        ),
    )

    execute {
        getBoolFlag.after {
            returnValue(FeatureFlags.overrideBooleanFlag(thisObject, result))
        }
        getIntFlag.after {
            returnValue(FeatureFlags.overrideIntFlag(thisObject, result))
        }
        getQIntFlag.after {
            returnValue(FeatureFlags.overrideIntFlag(thisObject, result))
        }
        printCompressionEnabled.after {
            returnValue(FeatureFlags.overridePrintCompression(result))
        }
        secondaryConfigSplashList.after {
            returnValue(
                FeatureFlags.filterSplashDataList(result)
                    .cast("java.util.List")
            )
        }
        productCardV2InventoryInfo.after {
            returnValue(
                FeatureFlags.filterInventoryInfo(result)
                    .cast("com.zomato.ui.atomiclib.data.text.TextData")
            )
        }
        productCardV2ProgressBar.after {
            returnValue(
                FeatureFlags.filterInventoryInfo(result)
                    .cast("com.blinkit.commons.ui.base.data.ProgressData")
            )
        }
        productCardV2PricingInfo.after {
            returnValue(
                FeatureFlags.computeRealDiscountOffer(thisObject, result)
                    .cast("com.blinkit.commons.ui.ui.base.productcardv2.models.PricingInfoData")
            )
        }
        productCardV2PricePerUnit.after {
            returnValue(
                FeatureFlags.computeUnitPrice(thisObject, result)
                    .cast("com.zomato.ui.atomiclib.data.text.TextData")
            )
        }
        startGpsFetch.before {
            whenTrue(FeatureFlags.shouldSkipGpsPrompt()) {
                returnVoid()
            }
        }
        requestLocationInActivity.before {
            whenTrue(FeatureFlags.shouldSkipHomeLocationFetch(thisObject)) {
                returnVoid()
            }
        }
        homeLocationDeniedSheet.before {
            whenTrue(FeatureFlags.shouldUseSavedLocationOnLaunch()) {
                returnVoid()
            }
        }
        isLiveLocationReady.after {
            returnValue(FeatureFlags.overrideLiveLocationReady(result))
        }
        showDialogHelper.before {
            whenTrue(FeatureFlags.shouldSkipLocationDialog(param(0), param(3))) {
                returnVoid()
            }
        }
        locationPromptFrequency.after {
            returnValue(FeatureFlags.overrideLocationPromptFrequency(result))
        }
        locationPromptDays.after {
            returnValue(FeatureFlags.overrideLocationPromptDays(result))
        }
        bindShowcaseDialog.before {
            whenTrue(FeatureFlags.dismissIfLocationShowcase(thisObject, param(0))) {
                returnVoid()
            }
        }
        videoConfigAutoplay.after {
            returnValue(FeatureFlags.overrideVideoAutoplayInt(result).cast("java.lang.Integer"))
        }
        composeVideoConfigAutoplay.after {
            returnValue(FeatureFlags.overrideVideoAutoplayBool(result).cast("java.lang.Boolean"))
        }
        productCardV2OverlayBadges.after {
            returnValue(FeatureFlags.filterOverlayBadges(result).cast("java.util.Map"))
        }
        baseOverlayBadgeSetData.before {
            FeatureFlags.filterOverlayBadgesInPlace(param(0))
        }
    }
}

val zeroDefaultTip = patch(BlinkitPatchStrings.zeroDefaultTip) {
    description(BlinkitPatchStrings.zeroDefaultTipDescription)
    compatibleWith(BLINKIT)
    settings(
        blinkitSettings,
        section(BlinkitStrings.sectionExperience, ExperienceSettings.zeroDefaultTip),
    )

    execute {
        gate(ExperienceSettings.zeroDefaultTip) {
            getDefaultTipAmount.alwaysReturnNull()
        }
    }
}

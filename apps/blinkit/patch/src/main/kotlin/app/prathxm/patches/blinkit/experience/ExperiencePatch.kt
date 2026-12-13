package app.prathxm.patches.blinkit.experience

import app.prathxm.blinkit.experience.bindings.FeatureFlags
import app.prathxm.blinkit.settings.BlinkitStrings
import app.prathxm.blinkit.settings.ExperienceSettings
import app.prathxm.patches.blinkit.BlinkitPatchStrings
import app.prathxm.patches.blinkit.core.BLINKIT
import app.prathxm.patches.blinkit.core.blinkitSettings
import app.reseam.patch.Type
import app.reseam.patch.after
import app.reseam.patch.alwaysReturnNull
import app.reseam.patch.before
import app.reseam.patch.klass
import app.reseam.patch.method
import app.reseam.patch.patch
import app.reseam.patch.settings.gate
import app.reseam.patch.settings.section

private val enabledListDelegateClass = klass("com.blinkit.features.enabledlist.a")
private val remoteConfigIntDelegateClass = klass("com.blinkit.features.remoteconfig.k")
private val remoteConfigQDelegateClass = klass("com.blinkit.features.remoteconfig.q")
private val printCompressionConfigClass = klass("com.blinkit.features.consumer.print.models.PrintCompressionConfig")
private val secondaryConfigResponseClass = klass("com.blinkit.quickdelivery.config.response.SecondaryConfigResponse")
private val tipWidgetDataClass = klass("com.blinkit.quickdelivery.ui.widgets.BType121Data")
private val locationManagerClass = klass("com.blinkit.consumerapp.location.e")
private val baseLocationActivityClass = klass("com.blinkit.consumerapp.ui.base.BaseLocationActivity")
private val baseHomeActivityClass = klass("com.blinkit.consumerapp.ui.screens.home.view.BaseHomeActivity")
private val locationPrefsClass = klass("com.blinkit.consumerapp.utils.p")
private val dialogHelperClass = klass("com.bumptech.glide.e")
private val missingLocationPromptClass = klass("com.blinkit.commons.ui.models.MissingLocationPermissionPromptData")
private val blinkitDialogFragmentClass = klass("com.blinkit.commons.ui.ui.popup.BlinkitDialogFragment")
private val videoConfigClass = klass("com.zomato.ui.lib.data.video.VideoConfig")
private val composeVideoConfigClass = klass("com.blinkit.commons.compose.data.elements.VideoConfigData")
private val productCardV2WrapperClass = klass("com.blinkit.quickdelivery.ui.snippets.data.product.BaseProductCardDataV2Wrapper")
private val baseOverlayBadgeViewClass = klass("com.blinkit.commons.ui.ui.customviews.overlayBadges.base.BaseOverlayBadgeView")

private val startGpsFetch = method("startGpsFetch") {
    inClass(locationManagerClass)
    params(
        "android.app.Activity",
        "com.blinkit.commons.ui.models.b",
        "com.blinkit.commons.ui.models.LocationUpdateType",
        "com.blinkit.features.consumer.location.models.LocationFetchConfig",
        Type.Boolean,
    )
    returns(Type.Void)
}

private val getBoolFlag = method("getBoolFlag") {
    inClass(enabledListDelegateClass)
    params("java.lang.Object", "kotlin.reflect.h")
    returns("java.lang.Object")
}

private val getIntFlag = method("getIntFlag") {
    inClass(remoteConfigIntDelegateClass)
    params("java.lang.Object", "kotlin.reflect.h")
    returns("java.lang.Object")
}

private val getQIntFlag = method("getQIntFlag") {
    inClass(remoteConfigQDelegateClass)
    name("a")
    params("java.lang.Object", "kotlin.reflect.h")
    returns("java.lang.Object")
}

private val printCompressionEnabled = method("printCompressionEnabled") {
    inClass(printCompressionConfigClass)
    name("a")
    paramCount(0)
    returns(Type.Boolean)
}

private val secondaryConfigSplashList = method("secondaryConfigSplashList") {
    inClass(secondaryConfigResponseClass)
    name("G")
    paramCount(0)
    returns("java.util.List")
}

private val productCardV2InventoryInfo = method("productCardV2InventoryInfo") {
    inClass(productCardV2WrapperClass)
    name("G")
    paramCount(0)
    returns("com.zomato.ui.atomiclib.data.text.TextData")
}

private val productCardV2ProgressBar = method("productCardV2ProgressBar") {
    inClass(productCardV2WrapperClass)
    name("X")
    paramCount(0)
    returns("com.blinkit.commons.ui.base.data.ProgressData")
}

private val productCardV2PricingInfo = method("productCardV2PricingInfo") {
    inClass(productCardV2WrapperClass)
    name("T")
    paramCount(0)
    returns("com.blinkit.commons.ui.ui.base.productcardv2.models.PricingInfoData")
}

private val productCardV2PricePerUnit = method("productCardV2PricePerUnit") {
    inClass(productCardV2WrapperClass)
    name("S")
    paramCount(0)
    returns("com.zomato.ui.atomiclib.data.text.TextData")
}

private val getDefaultTipAmount = method("getDefaultTipAmount") {
    inClass(tipWidgetDataClass)
    params()
    returns("java.lang.Double")
}

private val requestLocationInActivity = method("requestLocationInActivity") {
    inClass(baseLocationActivityClass)
    name("T0")
    paramCount(3)
    returns(Type.Void)
}

private val homeLocationDeniedSheet = method("homeLocationDeniedSheet") {
    inClass(baseHomeActivityClass)
    name("g2")
    params()
    returns(Type.Void)
}

private val isLiveLocationReady = method("isLiveLocationReady") {
    inClass(locationPrefsClass)
    name("a")
    params()
    returns(Type.Boolean)
}

private val showDialogHelper = method("showDialogHelper") {
    inClass(dialogHelperClass)
    name("x0")
    paramCount(4)
    returns(Type.Void)
}

private val locationPromptFrequency = method("locationPromptFrequency") {
    inClass(missingLocationPromptClass)
    name("a")
    paramCount(0)
    returns(Type.Int)
}

private val locationPromptDays = method("locationPromptDays") {
    inClass(missingLocationPromptClass)
    name("b")
    paramCount(0)
    returns(Type.Int)
}

private val bindShowcaseDialog = method("bindShowcaseDialog") {
    inClass(blinkitDialogFragmentClass)
    name("N3")
    params("com.blinkit.commons.ui.ui.popup.BottomShowcaseData")
    returns(Type.Void)
}

private val videoConfigAutoplay = method("videoConfigAutoplay") {
    inClass(videoConfigClass)
    name("a")
    paramCount(0)
    returns("java.lang.Integer")
}

private val composeVideoConfigAutoplay = method("composeVideoConfigAutoplay") {
    inClass(composeVideoConfigClass)
    name("a")
    paramCount(0)
    returns("java.lang.Boolean")
}

private val productCardV2OverlayBadges = method("productCardV2OverlayBadges") {
    inClass(productCardV2WrapperClass)
    name("R")
    paramCount(0)
    returns("java.util.Map")
}

private val baseOverlayBadgeSetData = method("baseOverlayBadgeSetData") {
    inClass(baseOverlayBadgeViewClass)
    name("setData")
    params("java.util.Map")
    returns(Type.Void)
}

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

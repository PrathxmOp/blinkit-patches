package app.prathxm.patches.blinkit.experience

import app.reseam.patch.Type
import app.reseam.patch.klass
import app.reseam.patch.method

private val enabledListDelegateClass = klass("com.blinkit.features.enabledlist.a")
private val remoteConfigIntDelegateClass = klass("com.blinkit.features.remoteconfig.k")
private val remoteConfigQDelegateClass = klass("com.blinkit.features.remoteconfig.q")
private val printCompressionConfigClass = klass("com.blinkit.features.consumer.print.models.PrintCompressionConfig")
private val secondaryConfigResponseClass = klass("com.blinkit.quickdelivery.config.response.SecondaryConfigResponse")
private val tipWidgetDataClass = klass("com.blinkit.quickdelivery.ui.widgets.BType121Data")
private val baseLocationActivityClass = klass("com.blinkit.consumerapp.ui.base.BaseLocationActivity")
private val baseHomeActivityClass = klass("com.blinkit.consumerapp.ui.screens.home.view.BaseHomeActivity")
private val locationPrefsClass = klass("com.blinkit.consumerapp.utils.p")
private val missingLocationPromptClass = klass("com.blinkit.commons.ui.models.MissingLocationPermissionPromptData")
private val blinkitDialogFragmentClass = klass("com.blinkit.commons.ui.ui.popup.BlinkitDialogFragment")
private val videoConfigClass = klass("com.zomato.ui.lib.data.video.VideoConfig")
private val composeVideoConfigClass = klass("com.blinkit.commons.compose.data.elements.VideoConfigData")
private val productCardV2WrapperClass = klass("com.blinkit.quickdelivery.ui.snippets.data.product.BaseProductCardDataV2Wrapper")
private val baseOverlayBadgeViewClass = klass("com.blinkit.commons.ui.ui.customviews.overlayBadges.base.BaseOverlayBadgeView")

internal val startGpsFetch = method("startGpsFetch") {
    strings("DEVICE_LAST_LOCATION")
    params(
        "android.app.Activity",
        "com.blinkit.commons.ui.models.b",
        "com.blinkit.commons.ui.models.LocationUpdateType",
        "com.blinkit.features.consumer.location.models.LocationFetchConfig",
        Type.Boolean,
    )
    returns(Type.Void)
}

internal val getBoolFlag = method("getBoolFlag") {
    inClass(enabledListDelegateClass)
    params("java.lang.Object", "kotlin.reflect.h")
    returns("java.lang.Object")
}

internal val getIntFlag = method("getIntFlag") {
    inClass(remoteConfigIntDelegateClass)
    params("java.lang.Object", "kotlin.reflect.h")
    returns("java.lang.Object")
}

internal val getQIntFlag = method("getQIntFlag") {
    inClass(remoteConfigQDelegateClass)
    params("java.lang.Object", "kotlin.reflect.h")
    returns("java.lang.Object")
}

internal val printCompressionEnabled = method("printCompressionEnabled") {
    inClass(printCompressionConfigClass)
    params()
    returns(Type.Boolean)
}

internal val secondaryConfigSplashList = method("secondaryConfigSplashList") {
    inClass(secondaryConfigResponseClass)
    name("G")
    params()
    returns("java.util.List")
}

internal val productCardV2InventoryInfo = method("productCardV2InventoryInfo") {
    inClass(productCardV2WrapperClass)
    name("G")
    params()
    returns("com.zomato.ui.atomiclib.data.text.TextData")
}

internal val productCardV2ProgressBar = method("productCardV2ProgressBar") {
    inClass(productCardV2WrapperClass)
    params()
    returns("com.blinkit.commons.ui.base.data.ProgressData")
}

internal val productCardV2PricingInfo = method("productCardV2PricingInfo") {
    inClass(productCardV2WrapperClass)
    params()
    returns("com.blinkit.commons.ui.ui.base.productcardv2.models.PricingInfoData")
}

internal val productCardV2PricePerUnit = method("productCardV2PricePerUnit") {
    inClass(productCardV2WrapperClass)
    name("S")
    params()
    returns("com.zomato.ui.atomiclib.data.text.TextData")
}

internal val getDefaultTipAmount = method("getDefaultTipAmount") {
    inClass(tipWidgetDataClass)
    params()
    returns("java.lang.Double")
}

internal val requestLocationInActivity = method("requestLocationInActivity") {
    inClass(baseLocationActivityClass)
    params(
        "com.blinkit.commons.ui.models.b",
        "com.blinkit.commons.ui.models.LocationUpdateType",
        "com.blinkit.features.consumer.location.models.LocationFetchConfig",
    )
    returns(Type.Void)
}

internal val homeLocationDeniedSheet = method("homeLocationDeniedSheet") {
    inClass(baseHomeActivityClass)
    strings("source_location_denied_onboarding")
    params()
    returns(Type.Void)
}

internal val isLiveLocationReady = method("isLiveLocationReady") {
    inClass(locationPrefsClass)
    name("a")
    params()
    returns(Type.Boolean)
}

internal val showDialogHelper = method("showDialogHelper") {
    inClass(klass("com.bumptech.glide.e"))
    param(0, "androidx.fragment.app.DialogFragment")
    param(1, "android.content.Context")
    param(3, Type.String)
    returns(Type.Void)
}

internal val locationPromptFrequency = method("locationPromptFrequency") {
    inClass(missingLocationPromptClass)
    name("a")
    params()
    returns(Type.Int)
}

internal val locationPromptDays = method("locationPromptDays") {
    inClass(missingLocationPromptClass)
    name("b")
    params()
    returns(Type.Int)
}

internal val bindShowcaseDialog = method("bindShowcaseDialog") {
    inClass(blinkitDialogFragmentClass)
    params("com.blinkit.commons.ui.ui.popup.BottomShowcaseData")
    returns(Type.Void)
}

internal val videoConfigAutoplay = method("videoConfigAutoplay") {
    inClass(videoConfigClass)
    name("a")
    params()
    returns("java.lang.Integer")
}

internal val composeVideoConfigAutoplay = method("composeVideoConfigAutoplay") {
    inClass(composeVideoConfigClass)
    name("a")
    params()
    returns("java.lang.Boolean")
}

internal val productCardV2OverlayBadges = method("productCardV2OverlayBadges") {
    inClass(productCardV2WrapperClass)
    name("R")
    params()
    returns("java.util.Map")
}

internal val baseOverlayBadgeSetData = method("baseOverlayBadgeSetData") {
    inClass(baseOverlayBadgeViewClass)
    name("setData")
    params("java.util.Map")
    returns(Type.Void)
}

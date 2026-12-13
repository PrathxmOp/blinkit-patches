package app.prathxm.blinkit.settings

import app.reseam.patch.settings.Choice
import app.reseam.patch.settings.SettingsGroup
import app.reseam.patch.settings.Slider
import app.reseam.patch.settings.TakesEffect
import app.reseam.patch.settings.Vector
import app.reseam.patch.settings.choice
import app.reseam.patch.settings.number
import app.reseam.patch.settings.toggle

object AdsSettings : SettingsGroup(BlinkitStrings) {
    val hideAds by toggle(default = true, key = "hide_ads", icon = Vector.lucide("shield-off"))
    val hideCartUpsells by toggle(default = true, key = "hide_cart_upsells", icon = Vector.lucide("shopping-bag"))
}

object PrivacySettings : SettingsGroup(BlinkitStrings) {
    val batteryMode by choice(
        default = "random",
        choices = listOf(
            Choice("off", BlinkitStrings.batteryModeOff),
            Choice("random", BlinkitStrings.batteryModeRandom),
            Choice("fixed", BlinkitStrings.batteryModeFixed),
        ),
        takesEffect = TakesEffect.IMMEDIATELY,
        key = "battery_mode",
        icon = Vector.lucide("battery-charging"),
    )
    val batteryLevel by number(
        default = 85.0,
        slider = Slider(5.0, 100.0, 1.0, "%"),
        takesEffect = TakesEffect.IMMEDIATELY,
        key = "battery_level",
        icon = Vector.lucide("gauge"),
    )
    val redactHardware by toggle(default = true, key = "redact_hardware", icon = Vector.lucide("cpu"))
    val hideVpn by toggle(default = true, key = "hide_vpn", icon = Vector.lucide("shield"))
    val disableP2p by toggle(default = true, key = "disable_p2p", icon = Vector.lucide("wifi-off"))
    val ghostMode by toggle(default = false, key = "ghost_mode", icon = Vector.lucide("eye-off"))
}

object ExperienceSettings : SettingsGroup(BlinkitStrings) {
    val disableAutoplayVideos by toggle(default = true, key = "disable_autoplay_videos", icon = Vector.lucide("video-off"))
    val keepAddressOnLaunch by toggle(default = true, key = "keep_address_on_launch", icon = Vector.lucide("map-pin"))
    val hideBoughtEarlierBadge by toggle(default = false, key = "hide_bought_earlier", icon = Vector.lucide("tag"))
    val hideScarcityBadges by toggle(default = true, key = "hide_scarcity_badges", icon = Vector.lucide("zap"))
    val showUnitPrice by toggle(default = true, key = "show_unit_price", icon = Vector.lucide("calculator"))
    val disableNotificationNag by toggle(default = true, key = "disable_notification_nag", icon = Vector.lucide("bell-off"))
    val unlockOrderHistorySearch by toggle(default = true, key = "unlock_order_history_search", icon = Vector.lucide("search"))
    val disablePrintCompression by toggle(default = true, key = "disable_print_compression", icon = Vector.lucide("printer"))
    val showRealDiscountPercent by toggle(default = true, key = "show_real_discount_percent", icon = Vector.lucide("percent"))
    val skipPromoSplash by toggle(default = true, key = "skip_promo_splash", icon = Vector.lucide("zap"))
    val disableAppRating by toggle(default = true, key = "disable_app_rating", icon = Vector.lucide("star-off"))
    val zeroDefaultTip by toggle(default = true, key = "zero_default_tip", icon = Vector.lucide("indian-rupee"))
}

object SecuritySettings : SettingsGroup(BlinkitStrings) {
    val bypassRoot by toggle(default = true, key = "bypass_root", icon = Vector.lucide("lock-open"))
    val disableForceUpdate by toggle(default = true, key = "disable_force_update", icon = Vector.lucide("ban"))
    val unlockDevOptions by toggle(default = true, key = "unlock_dev_options", icon = Vector.lucide("terminal"))
    val unlockDevMockLocation by toggle(default = true, key = "unlock_dev_mock_location", icon = Vector.lucide("map-pin"))
}

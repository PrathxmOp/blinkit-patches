package app.prathxm.patches.blinkit.privacy

import app.reseam.patch.Type
import app.reseam.patch.dex.AccessFlags
import app.reseam.patch.klass
import app.reseam.patch.method

internal val getBatteryLevel = method("getBatteryLevel") {
    flags(AccessFlags.STATIC)
    params()
    returns(Type.Float)
    calls {
        owner("android.os.BatteryManager")
        name("getIntProperty")
    }
}

internal val isVpnConnected = method("isVpnConnected") {
    flags(AccessFlags.STATIC)
    params("android.content.Context")
    returns(Type.Boolean)
    calls {
        owner("android.net.NetworkCapabilities")
        name("hasTransport")
    }
}

internal val buildDeviceMap = method("buildDeviceMap") {
    strings("os_version", "battery_level")
    params()
    returns("kotlin.collections.builders.MapBuilder")
}

private val jumboQueueClass = klass("com.blinkit.analytics.core.jumbo.a")

internal val jumboDispatch = method("jumboDispatch") {
    inClass(jumboQueueClass)
    params("kotlin.jvm.functions.Function0")
    returns(Type.Void)
}

internal val saveSearchHistory = method("saveSearchHistory") {
    strings("search_history")
    params(
        "com.blinkit.commons.ui.base.data.SearchHistoryModel",
        "kotlin.coroutines.jvm.internal.ContinuationImpl",
    )
    returns("java.lang.Object")
}

internal val readSearchHistory = method("readSearchHistory") {
    strings("search_history")
    params("java.lang.String")
    returns("java.util.List")
}

package app.prathxm.patches.blinkit.ads

import app.reseam.patch.Type
import app.reseam.patch.klass
import app.reseam.patch.method

private val searchListingFragmentClass =
    klass("com.blinkit.quickdelivery.ui.screens.search.views.SearchListingFragment")

internal val deserializeSnippet = method("deserializeSnippet") {
    strings("widget_type", "PARSING_ERROR_DEBUG")
}

internal val deserializeComposeComponent = method("deserializeComposeComponent") {
    strings("CwComposeComponentJsonDeserializer: Error parsing sticky_components")
    returns("com.blinkit.commonwidgetized.compose.models.component.CwComposeComponentModel")
}

internal val searchHandleResponse = method("searchHandleResponse") {
    inClass(searchListingFragmentClass)
    params(
        "com.blinkit.commons.core.loadingoverlays.ApiRequestType",
        "com.blinkit.commonwidgetized.ui.models.response.CwResponse",
    )
    returns(Type.Void)
}

package s3664707.shreyareddy.historicmonumentexplorer.searchplaces

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri

/** Opens directions to a monument in Google Maps, falling back to the Maps web URL if needed. */
fun openGoogleMapsDirections(
    context: Context,
    monumentName: String,
    location: String? = null
) {
    val destination = listOf(monumentName, location.orEmpty())
        .filter { it.isNotBlank() }
        .joinToString(", ")
    val mapsUri = Uri.parse(
        "https://www.google.com/maps/dir/?api=1&destination=${Uri.encode(destination)}"
    )

    val googleMapsIntent = Intent(Intent.ACTION_VIEW, mapsUri).apply {
        setPackage("com.google.android.apps.maps")
    }

    try {
        context.startActivity(googleMapsIntent)
    } catch (_: ActivityNotFoundException) {
        context.startActivity(Intent(Intent.ACTION_VIEW, mapsUri))
    }
}

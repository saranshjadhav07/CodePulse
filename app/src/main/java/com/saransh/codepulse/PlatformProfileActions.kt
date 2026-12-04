package com.saransh.codepulse

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast

fun openCodingProfile(
    context: Context,
    profile: CodingProfile
) {
    val url = PlatformCatalog.profileUrl(
        platformName = profile.platform,
        username = profile.username
    )

    if (url.isBlank()) {
        Toast.makeText(
            context,
            "Profile link is not available.",
            Toast.LENGTH_SHORT
        ).show()

        return
    }

    try {
        val intent = Intent(
            Intent.ACTION_VIEW,
            Uri.parse(url)
        )

        context.startActivity(intent)
    } catch (exception: Exception) {
        Toast.makeText(
            context,
            "No browser found on this phone.",
            Toast.LENGTH_SHORT
        ).show()
    }
}
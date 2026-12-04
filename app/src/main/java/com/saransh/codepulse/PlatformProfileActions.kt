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
        ).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }

        context.startActivity(intent)
    } catch (exception: Exception) {
        Toast.makeText(
            context,
            "Could not open browser. Please check if a web browser is installed.",
            Toast.LENGTH_SHORT
        ).show()
    }
}
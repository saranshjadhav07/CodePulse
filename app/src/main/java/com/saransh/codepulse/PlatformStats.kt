package com.saransh.codepulse

data class PlatformStats(
    val platform: String,
    val username: String,
    val profileUrl: String,
    val status: PlatformDataStatus,
    val headline: String,
    val details: List<PlatformDetail> = emptyList()
)

data class PlatformDetail(
    val label: String,
    val value: String
)

enum class PlatformDataStatus {
    LIVE,
    PUBLIC_PROFILE,
    UNAVAILABLE,
    ERROR
}

fun createPlatformStats(
    profile: CodingProfile
): PlatformStats {
    val platform = PlatformCatalog.find(profile.platform)

    return if (platform?.liveAdapter == true) {
        PlatformStats(
            platform = profile.platform,
            username = profile.username,
            profileUrl = PlatformCatalog.profileUrl(
                platformName = profile.platform,
                username = profile.username
            ),
            status = PlatformDataStatus.LIVE,
            headline = "Live data available"
        )
    } else {
        PlatformStats(
            platform = profile.platform,
            username = profile.username,
            profileUrl = PlatformCatalog.profileUrl(
                platformName = profile.platform,
                username = profile.username
            ),
            status = PlatformDataStatus.PUBLIC_PROFILE,
            headline = "Public profile connected",
            details = listOf(
                PlatformDetail(
                    label = "Data mode",
                    value = "Public profile"
                ),
                PlatformDetail(
                    label = "Live stats",
                    value = "Adapter pending"
                )
            )
        )
    }
}
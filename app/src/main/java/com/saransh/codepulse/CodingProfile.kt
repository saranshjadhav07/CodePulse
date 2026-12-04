package com.saransh.codepulse

import java.util.UUID

data class CodingProfile(
    val id: String = UUID.randomUUID().toString(),
    val platform: String,
    val username: String,
    val profileUrl: String = buildProfileUrl(platform, username)
)

fun buildProfileUrl(
    platform: String,
    username: String
): String {
    val cleanUsername = username.trim()

    return when (platform) {
        "GitHub" -> {
            "https://github.com/$cleanUsername"
        }

        "LeetCode" -> {
            "https://leetcode.com/u/$cleanUsername/"
        }

        "HackerRank" -> {
            "https://www.hackerrank.com/profile/$cleanUsername"
        }

        "HackerEarth" -> {
            "https://www.hackerearth.com/@$cleanUsername"
        }

        "Codeforces" -> {
            "https://codeforces.com/profile/$cleanUsername"
        }

        "AtCoder" -> {
            "https://atcoder.jp/users/$cleanUsername"
        }

        "CodeChef" -> {
            "https://www.codechef.com/users/$cleanUsername"
        }

        "GeeksforGeeks" -> {
            "https://www.geeksforgeeks.org/user/$cleanUsername/"
        }

        "Codewars" -> {
            "https://www.codewars.com/users/$cleanUsername"
        }

        "Replit" -> {
            "https://replit.com/@$cleanUsername"
        }

        else -> {
            ""
        }
    }
}

fun supportedPlatforms(): List<String> {
    return listOf(
        "GitHub",
        "LeetCode",
        "HackerRank",
        "HackerEarth",
        "Codeforces",
        "AtCoder",
        "CodeChef",
        "GeeksforGeeks",
        "Codewars",
        "Replit"
    )
}
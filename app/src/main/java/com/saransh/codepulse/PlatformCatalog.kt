package com.saransh.codepulse

data class CodePulsePlatform(
    val name: String,
    val shortName: String,
    val description: String,
    val liveAdapter: Boolean
)

object PlatformCatalog {

    val all: List<CodePulsePlatform> = listOf(
        CodePulsePlatform(
            name = "GitHub",
            shortName = "GH",
            description = "Repositories, followers, languages, stars, and public activity.",
            liveAdapter = true
        ),
        CodePulsePlatform(
            name = "LeetCode",
            shortName = "LC",
            description = "Problem-solving profile and contest information.",
            liveAdapter = true
        ),
        CodePulsePlatform(
            name = "HackerRank",
            shortName = "HR",
            description = "Skills, badges, certificates, and challenge progress.",
            liveAdapter = false
        ),
        CodePulsePlatform(
            name = "HackerEarth",
            shortName = "HE",
            description = "Coding challenges, assessments, and competition activity.",
            liveAdapter = false
        ),
        CodePulsePlatform(
            name = "Codeforces",
            shortName = "CF",
            description = "Rating, rank, contests, and recent submissions.",
            liveAdapter = true
        ),
        CodePulsePlatform(
            name = "AtCoder",
            shortName = "AC",
            description = "Rating, rank, contests, and competitive-programming history.",
            liveAdapter = false
        ),
        CodePulsePlatform(
            name = "CodeChef",
            shortName = "CC",
            description = "Rating, stars, rankings, and contest activity.",
            liveAdapter = true
        ),
        CodePulsePlatform(
            name = "GeeksforGeeks",
            shortName = "GFG",
            description = "Practice problems, articles, and coding activity.",
            liveAdapter = true
        ),
        CodePulsePlatform(
            name = "Codewars",
            shortName = "CW",
            description = "Honor, rank, completed kata, and challenge activity.",
            liveAdapter = true
        ),
        CodePulsePlatform(
            name = "Replit",
            shortName = "RP",
            description = "Public projects, profile information, and collaborations.",
            liveAdapter = false
        )
    )

    fun find(platformName: String): CodePulsePlatform? {
        return all.firstOrNull {
            it.name == platformName
        }
    }

    fun profileUrl(
        platformName: String,
        username: String
    ): String {
        val cleanUsername = username.trim()

        return when (platformName) {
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
}
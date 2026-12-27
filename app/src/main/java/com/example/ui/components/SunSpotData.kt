package com.example.ui.components

import com.example.data.model.SunSpotPromo

/**
 * SunSpot Promotions — 100% locally bundled editorial promotions for CodeSun projects.
 * Zero ad networks, zero analytics, zero tracking SDKs.
 */
object SunSpotData {
    val promotions: List<SunSpotPromo> = listOf(
        SunSpotPromo(
            id = "sunspot_codesun",
            eyebrow = "SUNSPOT · ECOSYSTEM",
            title = "Explore CodeSun",
            description = "Discover minimalist tools, developer experiments, and privacy-first software crafted by Mahedi Hasan Rafsun.",
            ctaLabel = "Visit Website",
            url = "https://codesunorg.vercel.app",
            imageResKey = "codesun"
        ),
        SunSpotPromo(
            id = "sunspot_youtube",
            eyebrow = "SUNSPOT · YOUTUBE",
            title = "Code With Rafsun",
            description = "Tutorials, engineering breakdowns, Android craft, and behind-the-scenes builds on YouTube.",
            ctaLabel = "Watch Channel",
            url = "https://www.youtube.com/@codewithrafsun",
            imageResKey = "youtube"
        ),
        SunSpotPromo(
            id = "sunspot_github",
            eyebrow = "SUNSPOT · OPEN SOURCE",
            title = "Follow on GitHub",
            description = "Browse repositories, architecture notes, and upcoming releases from @codewithrafsun.",
            ctaLabel = "Open GitHub",
            url = "https://github.com/CodeWithRafsun",
            imageResKey = "github"
        ),
        SunSpotPromo(
            id = "sunspot_facebook",
            eyebrow = "SUNSPOT · COMMUNITY",
            title = "Connect on Facebook",
            description = "Stay updated with release announcements, design previews, and CodeSun updates.",
            ctaLabel = "Open Profile",
            url = "https://www.facebook.com/codewithrafsun",
            imageResKey = "facebook"
        )
    )

    const val COOLDOWN_MS: Long = 24L * 60L * 60L * 1000L // 24h cooldown between popup announcements
    const val MAX_AUTO_POPUPS_PER_INSTALL: Int = 6
}

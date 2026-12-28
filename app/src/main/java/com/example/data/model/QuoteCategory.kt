package com.example.data.model

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.R
import com.example.ui.theme.CatFriendshipColor
import com.example.ui.theme.CatLoveColor
import com.example.ui.theme.CatMotivationColor
import com.example.ui.theme.CatPrideColor
import com.example.ui.theme.CatReligiousColor
import com.example.ui.theme.CatSadnessColor
import com.example.ui.theme.CatStatusesColor
import com.example.ui.theme.CatWisdomColor

enum class QuoteCategory(
    val id: String,
    @param:StringRes val titleRes: Int,
    val icon: ImageVector,
    val accentColor: Color,
    val gradientStart: Color,
    val gradientEnd: Color
) {
    LOVE(
        id = "love",
        titleRes = R.string.cat_love,
        icon = Icons.Rounded.Favorite,
        accentColor = CatLoveColor,
        gradientStart = Color(0xFF4A1942),
        gradientEnd = Color(0xFF1F0C2E)
    ),
    SADNESS(
        id = "sadness",
        titleRes = R.string.cat_sadness,
        icon = Icons.Rounded.NightsStay,
        accentColor = CatSadnessColor,
        gradientStart = Color(0xFF23254F),
        gradientEnd = Color(0xFF121024)
    ),
    PRIDE(
        id = "pride",
        titleRes = R.string.cat_pride,
        icon = Icons.Rounded.WorkspacePremium,
        accentColor = CatPrideColor,
        gradientStart = Color(0xFF3E2B19),
        gradientEnd = Color(0xFF1C1324)
    ),
    FRIENDSHIP(
        id = "friendship",
        titleRes = R.string.cat_friendship,
        icon = Icons.Rounded.Groups,
        accentColor = CatFriendshipColor,
        gradientStart = Color(0xFF15324A),
        gradientEnd = Color(0xFF131326)
    ),
    WISDOM(
        id = "wisdom",
        titleRes = R.string.cat_wisdom,
        icon = Icons.Rounded.AutoAwesome,
        accentColor = CatWisdomColor,
        gradientStart = Color(0xFF311B5C),
        gradientEnd = Color(0xFF140D24)
    ),
    RELIGIOUS(
        id = "religious",
        titleRes = R.string.cat_religious,
        icon = Icons.Rounded.MenuBook,
        accentColor = CatReligiousColor,
        gradientStart = Color(0xFF143B36),
        gradientEnd = Color(0xFF101421)
    ),
    STATUSES(
        id = "statuses",
        titleRes = R.string.cat_statuses,
        icon = Icons.Rounded.ChatBubbleOutline,
        accentColor = CatStatusesColor,
        gradientStart = Color(0xFF451A4B),
        gradientEnd = Color(0xFF161022)
    ),
    MOTIVATION(
        id = "motivation",
        titleRes = R.string.cat_motivation,
        icon = Icons.Rounded.Bolt,
        accentColor = CatMotivationColor,
        gradientStart = Color(0xFF4A251B),
        gradientEnd = Color(0xFF1B1024)
    );

    companion object {
        fun fromId(id: String): QuoteCategory =
            entries.firstOrNull { it.id == id } ?: WISDOM
    }
}

package com.example.ui.navigation

object KalimaRoutes {
    const val SPLASH = "splash"
    const val HOME = "home"
    const val CATEGORIES = "categories"
    const val SEARCH = "search"
    const val FAVORITES = "favorites"
    const val SETTINGS = "settings"

    const val QUOTES_LIST_PATTERN = "quotes/{categoryId}"
    const val ARG_CATEGORY_ID = "categoryId"

    const val DESIGNER_PATTERN = "designer/{quoteId}"
    const val ARG_QUOTE_ID = "quoteId"

    const val QUOTE_DETAIL_PATTERN = "quote/{quoteId}"

    fun quotesList(categoryId: String): String = "quotes/$categoryId"
    fun designer(quoteId: Long): String = "designer/$quoteId"
    fun quoteDetail(quoteId: Long): String = "quote/$quoteId"
}

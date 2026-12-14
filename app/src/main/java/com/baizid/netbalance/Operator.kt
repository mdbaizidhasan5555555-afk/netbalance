package com.baizid.netbalance

import androidx.compose.ui.graphics.Color

/**
 * Bangladesh mobile operators supported by the app.
 * ussdBalanceCode: official USSD code to check remaining internet data.
 * There is no official public API from any operator for remaining data,
 * so the app uses manual balance entry + Android usage statistics.
 */
enum class Operator(
    val displayName: String,
    val shortName: String,
    val ussdBalanceCode: String,
    val ussdOfferCode: String,
    val brandColor: Color
) {
    GRAMEENPHONE("Grameenphone", "GP", "*121*1*4#", "*121*3#", Color(0xFF0072BC)),
    ROBI("Robi", "robi", "*8444*88#", "*123#", Color(0xFFE30613)),
    AIRTEL("Airtel", "airtel", "*778*39#", "*123#", Color(0xFFED1C24)),
    BANGLALINK("Banglalink", "banglalink", "*5000*500#", "*121*3#", Color(0xFFF26522)),
    TELETALK("Teletalk", "teletalk", "*152#", "*111#", Color(0xFF006A4E))
}

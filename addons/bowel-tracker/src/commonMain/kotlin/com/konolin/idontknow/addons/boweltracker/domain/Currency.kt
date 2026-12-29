package com.konolin.idontknow.addons.boweltracker.domain

/**
 * What the user can be paid in. Our own list and not the phone's, because those differ, and a file exported on one
 * phone has to be readable on another. The names are ISO 4217 codes, stored and exported: never remove one.
 */
enum class Currency(
    private val sign: String? = null,
    /** Whether [symbol] stands before the number. */
    val symbolFirst: Boolean = false,
    /** How many digits are shown behind the dot. */
    val decimals: Int = 2,
) {
    EUR("€", symbolFirst = true),
    USD("$", symbolFirst = true),
    GBP("£", symbolFirst = true),
    RON("lei"),
    AUD,
    BRL,
    CAD,
    CHF,
    CNY,
    CZK,
    DKK,
    HUF,
    INR,
    MDL,
    MXN,
    NOK,
    NZD,
    PLN,
    RSD,
    SEK,
    SGD,
    TRY,
    UAH,
    ZAR,
    ISK(decimals = 0),
    JPY(decimals = 0),
    KRW(decimals = 0),
    ;

    /** What stands for it: its own sign, or its code (AC-101). */
    val symbol: String get() = sign ?: name
}

package com.konolin.idontknow.addons.boweltracker.domain

/**
 * What the user can be paid in. Our own list and not the phone's, because those differ, and a file exported on one
 * phone has to be readable on another. The names are ISO 4217 codes, stored and exported: never remove one.
 */
enum class Currency {
    EUR,
    USD,
    GBP,
    RON,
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
    ISK,
    JPY,
    KRW,
}

package com.konolin.idontknow.core.addonapi

import kotlin.jvm.JvmInline

private val kebabCase = Regex("[a-z][a-z0-9]*(-[a-z0-9]+)*")

/**
 * An addon's stable id in lowercase kebab-case, such as `bowel-tracker`. It becomes part of file names and export
 * headers, which is why nothing else is allowed. Written by a programmer, so a wrong one fails at once.
 */
@JvmInline
public value class AddonId(
    /** The id as text, the way it is stored. */
    public val value: String,
) {
    init {
        require(kebabCase.matches(value)) { "Addon ids are lowercase kebab-case: $value" }
    }

    override fun toString(): String = value
}

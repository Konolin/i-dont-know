package com.konolin.idontknow.addons.boweltracker.domain

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

/** The duck on every screen that shows one. It is always the Classic one until the user can choose (001 T10). */
class ObserveShownDuckUseCase {
    operator fun invoke(): Flow<Duck> = flowOf(Duck.CLASSIC)
}

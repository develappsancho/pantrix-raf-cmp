package com.pantrixapp.raf.core.common.mvi

/** Everything a screen draws at one moment, as one value: the same state draws the same screen. */
interface MviState

/** Something the person did on a screen, or something the screen asks for: what a view model is told. */
interface MviAction

/** Something that happens once and is not part of what is drawn, as opening another page. */
interface MviEffect

/** The effects of a view model that sends none: there is no value of it. */
sealed interface NoEffect : MviEffect

/** The actions of a view model that is told of none: there is no value of it. */
sealed interface NoAction : MviAction

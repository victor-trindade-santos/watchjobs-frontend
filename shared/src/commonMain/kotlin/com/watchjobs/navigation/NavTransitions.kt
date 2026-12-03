package com.watchjobs.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition

// As trocas de tela acontecem sem animação: só uma tela fica na composição por vez.
val NoTransition: AnimatedContentTransitionScope<*>.() -> ContentTransform = {
    ContentTransform(EnterTransition.None, ExitTransition.None)
}

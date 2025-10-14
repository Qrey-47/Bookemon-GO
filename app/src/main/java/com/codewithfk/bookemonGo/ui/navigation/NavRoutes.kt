package com.codewithfk.bookemonGo.ui.navigation

import kotlinx.serialization.Serializable

@Serializable
object HomeScreen

@Serializable
data class ARScreen(val model: String)

@Serializable
object HuntScreen

@Serializable
object QuizScreen

@Serializable
object LoginScreen

@Serializable
object RegisterScreen
package com.fedar.calculatorapp

import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import com.fedar.calculatorapp.ui.App

fun main() = application {
    Window(
        onCloseRequest = ::exitApplication,
        title = "Compound Interest Calculator"
    ) {
        App()
    }
}

package com.example.mycycle.store

import androidx.compose.runtime.Composable
import androidx.fragment.app.FragmentActivity

/** Сборка для GitHub: без магазинных функций. Реализация для RuStore — в src/rustore. */
object Store {
    fun onActivityStart(activity: FragmentActivity) = Unit

    @Composable
    fun Notice(firstRun: Boolean) = Unit
}

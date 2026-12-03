package com.example.mycycle.store

import android.content.Context
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.fragment.app.FragmentActivity
import com.example.mycycle.R
import com.example.mycycle.ui.theme.PeonyShapes
import ru.rustore.sdk.appupdate.manager.factory.RuStoreAppUpdateManagerFactory
import ru.rustore.sdk.appupdate.model.AppUpdateOptions
import ru.rustore.sdk.appupdate.model.UpdateAvailability
import ru.rustore.sdk.review.RuStoreReviewManagerFactory

/**
 * Сборка для RuStore: обновления из магазина и просьба об оценке.
 * Любая ошибка SDK (нет RuStore на телефоне, нет сети) молча игнорируется — приложение работает как обычно.
 */
object Store {
    private const val PREFS = "rustore"
    private const val REVIEW_AFTER_LAUNCHES = 7
    private var updateChecked = false

    fun onActivityStart(activity: FragmentActivity) {
        checkUpdate(activity)
        maybeAskReview(activity)
    }

    /** Раз за запуск процесса: если в RuStore есть новая версия — системный диалог обновления. */
    private fun checkUpdate(activity: FragmentActivity) {
        if (updateChecked) return
        updateChecked = true
        runCatching {
            val manager = RuStoreAppUpdateManagerFactory.create(activity)
            manager.getAppUpdateInfo()
                .addOnSuccessListener { info ->
                    if (info.updateAvailability == UpdateAvailability.UPDATE_AVAILABLE) {
                        runCatching { manager.startUpdateFlow(info, AppUpdateOptions.Builder().build()) }
                    }
                }
                .addOnFailureListener { }
        }
    }

    /** Один раз, на 7-м запуске: окно оценки RuStore прямо в приложении. */
    private fun maybeAskReview(activity: FragmentActivity) {
        val prefs = activity.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        if (prefs.getBoolean("review_asked", false)) return
        val launches = prefs.getInt("launches", 0) + 1
        prefs.edit().putInt("launches", launches).apply()
        if (launches < REVIEW_AFTER_LAUNCHES) return
        prefs.edit().putBoolean("review_asked", true).apply()
        runCatching {
            val manager = RuStoreReviewManagerFactory.create(activity)
            manager.requestReviewFlow()
                .addOnSuccessListener { info -> runCatching { manager.launchReviewFlow(info) } }
                .addOnFailureListener { }
        }
    }

    /** При первом запуске: как перенести данные из версии с GitHub (это другое приложение для Android). */
    @Composable
    fun Notice(firstRun: Boolean) {
        val ctx = LocalContext.current
        val prefs = remember { ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE) }
        var show by remember { mutableStateOf(firstRun && !prefs.getBoolean("migrate_hint", false)) }
        if (!show) return
        val close = {
            prefs.edit().putBoolean("migrate_hint", true).apply()
            show = false
        }
        AlertDialog(
            onDismissRequest = close,
            shape = PeonyShapes.Card,
            title = { Text(stringResource(R.string.migrate_title)) },
            text = { Text(stringResource(R.string.migrate_text)) },
            confirmButton = { TextButton(onClick = close) { Text(stringResource(R.string.migrate_ok)) } },
        )
    }
}

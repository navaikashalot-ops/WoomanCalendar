package com.example.mycycle.lock

import android.content.Context
import android.os.SystemClock
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricManager.Authenticators.BIOMETRIC_WEAK
import androidx.biometric.BiometricManager.Authenticators.DEVICE_CREDENTIAL
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import com.example.mycycle.R
import com.example.mycycle.data.shouldLock
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/**
 * Защита входа блокировкой телефона: отпечаток, лицо или PIN/графический ключ/пароль экрана.
 * Сам код хранит система — приложение его не видит и не хранит.
 * BIOMETRIC_WEAK | DEVICE_CREDENTIAL — сочетание, которое поддерживается на всех версиях от Android 8.
 */
class AppLock(ctx: Context) {
    private val app = ctx.applicationContext
    private val prefs = app.getSharedPreferences("security", Context.MODE_PRIVATE)

    private val _enabled = MutableStateFlow(prefs.getBoolean("lock", false))
    val enabled: StateFlow<Boolean> = _enabled

    private val _locked = MutableStateFlow(_enabled.value)
    val locked: StateFlow<Boolean> = _locked

    /** Когда приложение свернули (по монотонным часам); null — ещё не сворачивали в этом процессе. */
    private var backgroundSince: Long? = null
    private var prompting = false

    /** На телефоне настроена блокировка экрана или биометрия — иначе включать защиту нельзя. */
    fun available(): Boolean =
        BiometricManager.from(app).canAuthenticate(AUTHENTICATORS) == BiometricManager.BIOMETRIC_SUCCESS

    fun setEnabled(on: Boolean) {
        prefs.edit().putBoolean("lock", on).apply()
        _enabled.value = on
        if (!on) _locked.value = false
    }

    fun onForeground() {
        if (shouldLock(_enabled.value, backgroundSince, SystemClock.elapsedRealtime())) _locked.value = true
        backgroundSince = null
    }

    fun onBackground() {
        // Пока открыто системное окно входа, активность тоже уходит в onStop — это не «свернули».
        if (!prompting) backgroundSince = SystemClock.elapsedRealtime()
    }

    /** Показывает системное окно входа; [onSuccess] — после успешного подтверждения. */
    fun authenticate(activity: FragmentActivity, onSuccess: () -> Unit = {}) {
        if (prompting) return
        prompting = true
        val prompt = BiometricPrompt(
            activity,
            ContextCompat.getMainExecutor(activity),
            object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                    prompting = false
                    _locked.value = false
                    onSuccess()
                }

                override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                    // Отмена или ошибка — остаёмся на экране блокировки, там есть кнопка повтора.
                    prompting = false
                }
            },
        )
        val info = BiometricPrompt.PromptInfo.Builder()
            .setTitle(activity.getString(R.string.lock_prompt_title))
            .setSubtitle(activity.getString(R.string.lock_prompt_subtitle))
            .setAllowedAuthenticators(AUTHENTICATORS)
            .build()
        prompt.authenticate(info)
    }

    private companion object {
        const val AUTHENTICATORS = BIOMETRIC_WEAK or DEVICE_CREDENTIAL
    }
}

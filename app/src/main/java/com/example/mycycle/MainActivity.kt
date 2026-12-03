package com.example.mycycle

import android.os.Bundle
import android.view.WindowManager
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import com.example.mycycle.store.Store
import com.example.mycycle.ui.LockScreen
import com.example.mycycle.ui.MainScreen
import com.example.mycycle.ui.theme.PeonyTheme
import kotlinx.coroutines.launch

// FragmentActivity нужна системному окну входа (BiometricPrompt).
class MainActivity : FragmentActivity() {
    private val vm: MainViewModel by viewModels()
    private val lock get() = (application as CycleApp).lock

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // С включённой защитой календарь не виден в «недавних приложениях» и на скриншотах.
        lifecycleScope.launch {
            lock.enabled.collect { on ->
                if (on) window.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
                else window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
            }
        }
        setContent {
            PeonyTheme {
                Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    val locked by lock.locked.collectAsStateWithLifecycle()
                    if (locked) LockScreen(onUnlock = { lock.authenticate(this) }) else MainScreen(vm)
                }
            }
        }
    }

    override fun onStart() {
        super.onStart()
        lock.onForeground()
        if (lock.locked.value) lock.authenticate(this)
        Store.onActivityStart(this)
    }

    override fun onStop() {
        super.onStop()
        lock.onBackground()
        vm.flushBackup()
    }
}

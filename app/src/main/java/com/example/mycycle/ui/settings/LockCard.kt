package com.example.mycycle.ui.settings

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.sp
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.mycycle.CycleApp
import com.example.mycycle.R

/**
 * «Защита входа». Включение — только после успешного подтверждения: так сразу видно, что вход работает,
 * и никто не включит защиту на чужом телефоне без его кода. Выключение тоже требует подтверждения.
 */
@Composable
fun LockCard() {
    val activity = LocalContext.current as FragmentActivity
    val lock = (activity.application as CycleApp).lock
    val enabled by lock.enabled.collectAsStateWithLifecycle()
    var unavailable by remember { mutableStateOf(false) }

    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
        Text(stringResource(R.string.lock_enable), Modifier.weight(1f))
        Switch(
            checked = enabled,
            onCheckedChange = { on ->
                if (on && !lock.available()) {
                    unavailable = true
                } else {
                    unavailable = false
                    lock.authenticate(activity) { lock.setEnabled(on) }
                }
            },
        )
    }
    Text(stringResource(R.string.lock_desc), fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
    if (unavailable) {
        Text(stringResource(R.string.lock_unavailable), fontSize = 12.sp, color = MaterialTheme.colorScheme.error)
    }
}

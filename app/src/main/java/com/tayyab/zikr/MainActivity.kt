package com.tayyab.zikr

import android.app.Application
import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

class ZikrViewModel(app: Application) : AndroidViewModel(app) {
    private val store = ZikrStore(app)
    val state: StateFlow<ZikrState> = store.state.stateIn(viewModelScope, SharingStarted.Eagerly, ZikrState())

    fun today(): Long = LocalDate.now().toEpochDay()
    fun tap(z: ZikrItem) = viewModelScope.launch { store.count(z, today(), +1) }
    fun undo(z: ZikrItem) = viewModelScope.launch { store.count(z, today(), -1) }
    fun resetSession(z: ZikrItem) = viewModelScope.launch { store.resetSession(z) }
    fun setDuha(round: Int, startDay: Long) = viewModelScope.launch { store.setDuha(round, startDay) }
    fun setTarget(z: ZikrItem, n: Int) = viewModelScope.launch { store.setTarget(z, n) }
    fun update(block: (Settings) -> Settings) = viewModelScope.launch { store.update(block) }
}

class MainActivity : ComponentActivity() {
    private val viewModel: ZikrViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen().setKeepOnScreenCondition { !viewModel.state.value.loaded }
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent {
            val state by viewModel.state.collectAsStateWithLifecycle()
            val dark = Looks.of(state.settings.look).dark
            LaunchedEffect(dark) {
                val style = if (dark) {
                    SystemBarStyle.dark(AndroidColor.TRANSPARENT)
                } else {
                    SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT)
                }
                enableEdgeToEdge(statusBarStyle = style, navigationBarStyle = style)
            }
            ZikrTheme(state.settings.look) {
                ZikrApp(state, viewModel)
            }
        }
    }
}

package lk.prasad.kmd.blogfolio.v3.feature.settings

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

private val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(name = "app_settings")

data class SettingsUiState(
    val isDarkTheme: Boolean = false,
    val isDynamicColor: Boolean = true
)

@HiltViewModel
class SettingsViewModel @Inject constructor(
    @ApplicationContext private val context: Context
) : ViewModel() {

    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    companion object {
        private val KEY_DARK_THEME = booleanPreferencesKey("dark_theme")
        private val KEY_DYNAMIC_COLOR = booleanPreferencesKey("dynamic_color")
    }

    init {
        loadSettings()
    }

    private fun loadSettings() {
        viewModelScope.launch {
            val prefs = context.settingsDataStore.data.first()
            _uiState.value = SettingsUiState(
                isDarkTheme = prefs[KEY_DARK_THEME] ?: false,
                isDynamicColor = prefs[KEY_DYNAMIC_COLOR] ?: true
            )
        }
    }

    fun toggleDarkTheme() {
        viewModelScope.launch {
            val newValue = !_uiState.value.isDarkTheme
            context.settingsDataStore.edit { prefs ->
                prefs[KEY_DARK_THEME] = newValue
            }
            _uiState.value = _uiState.value.copy(isDarkTheme = newValue)
        }
    }

    fun toggleDynamicColor() {
        viewModelScope.launch {
            val newValue = !_uiState.value.isDynamicColor
            context.settingsDataStore.edit { prefs ->
                prefs[KEY_DYNAMIC_COLOR] = newValue
            }
            _uiState.value = _uiState.value.copy(isDynamicColor = newValue)
        }
    }
}

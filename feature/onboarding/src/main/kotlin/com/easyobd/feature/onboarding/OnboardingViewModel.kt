package com.easyobd.feature.onboarding

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.easyobd.core.database.entity.VehicleEntity
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class OnboardingUiState(
    val vehicleName: String = "",
    val vehicleMake: String = "",
    val vehicleModel: String = "",
    val vehicleYear: String = "",
    val vehicleEngine: String = "",
    val isCompleting: Boolean = false
)

@HiltViewModel
class OnboardingViewModel @Inject constructor() : ViewModel() {

    private val _uiState = MutableStateFlow(OnboardingUiState())
    val uiState: StateFlow<OnboardingUiState> = _uiState.asStateFlow()

    fun setName(name: String) = _uiState.update { it.copy(vehicleName = name) }
    fun setMake(make: String) = _uiState.update { it.copy(vehicleMake = make) }
    fun setModel(model: String) = _uiState.update { it.copy(vehicleModel = model) }
    fun setYear(year: String) = _uiState.update { it.copy(vehicleYear = year) }
    fun setEngine(engine: String) = _uiState.update { it.copy(vehicleEngine = engine) }

    fun completeOnboarding(onDone: () -> Unit) {
        viewModelScope.launch {
            _uiState.update { it.copy(isCompleting = true) }
            onDone()
        }
    }
}

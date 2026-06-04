package com.easyobd.feature.garage

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.easyobd.core.database.entity.VehicleEntity
import com.easyobd.core.data.repository.VehicleRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class GarageViewModel @Inject constructor(
    private val vehicleRepository: VehicleRepository
) : ViewModel() {

    data class UiState(
        val vehicles: List<VehicleEntity> = emptyList(),
        val showAddDialog: Boolean = false,
        val selectedVehicleId: Long = 0
    )

    private val _uiState = MutableStateFlow(UiState())
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val vehicles = vehicleRepository.getAll()
            _uiState.update { it.copy(vehicles = vehicles) }
        }
    }

    fun showAddDialog() {
        _uiState.update { it.copy(showAddDialog = true) }
    }

    fun hideAddDialog() {
        _uiState.update { it.copy(showAddDialog = false) }
    }

    fun selectVehicle(vehicleId: Long) {
        _uiState.update { it.copy(selectedVehicleId = vehicleId) }
    }

    fun addVehicle(
        name: String,
        make: String,
        model: String,
        year: Int,
        engineCode: String,
        profileId: String
    ) {
        viewModelScope.launch {
            val vehicle = VehicleEntity(
                name = name,
                make = make,
                model = model,
                year = year,
                engineCode = engineCode,
                profileId = profileId,
                createdAt = System.currentTimeMillis()
            )
            vehicleRepository.insert(vehicle)
            val vehicles = vehicleRepository.getAll()
            _uiState.update { it.copy(vehicles = vehicles, showAddDialog = false) }
        }
    }

    fun deleteVehicle(vehicleId: Long) {
        viewModelScope.launch {
            vehicleRepository.deleteById(vehicleId)
            val vehicles = vehicleRepository.getAll()
            _uiState.update { it.copy(vehicles = vehicles) }
        }
    }
}

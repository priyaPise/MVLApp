package com.mvl.app.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mvl.app.data.model.BookResponse
import com.mvl.app.data.model.LocationInfo
import com.mvl.app.data.repository.LocationRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Calendar
import javax.inject.Inject

data class SharedUiState(
    val locationA: LocationInfo? = null,
    val locationB: LocationInfo? = null,
    val bookingResult: BookResponse? = null,
    val history: List<BookResponse> = emptyList(),
    val currentAqi: Int = 0,
    val isLoading: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class SharedViewModel @Inject constructor(
    private val repository: LocationRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(SharedUiState())
    val uiState: StateFlow<SharedUiState> = _uiState.asStateFlow()

    // ── AQI for current map marker ────────────────────────────────────────────
    fun fetchCurrentAqi(lat: Double, lng: Double) {
        viewModelScope.launch {
            repository.getAqi(lat, lng).onSuccess { aqi ->
                _uiState.update { it.copy(currentAqi = aqi) }
            }
        }
    }

    // ── Set A or B location ───────────────────────────────────────────────────
    fun setLocation(slot: String, lat: Double, lng: Double, onSuccess: (LocationInfo) -> Unit) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            repository.getLocationInfo(lat, lng)
                .onSuccess { info ->
                    _uiState.update { state ->
                        when (slot) {
                            "A" -> state.copy(locationA = info, isLoading = false)
                            "B" -> state.copy(locationB = info, isLoading = false)
                            else -> state.copy(isLoading = false)
                        }
                    }
                    onSuccess(info)
                }
                .onFailure { e ->
                    _uiState.update { it.copy(isLoading = false, error = e.message) }
                }
        }
    }

    // ── Update nickname ───────────────────────────────────────────────────────
    fun setNickname(slot: String, nickname: String) {
        _uiState.update { state ->
            when (slot) {
                "A" -> state.copy(locationA = state.locationA?.copy(nickname = nickname))
                "B" -> state.copy(locationB = state.locationB?.copy(nickname = nickname))
                else -> state
            }
        }
    }

    // ── Book ──────────────────────────────────────────────────────────────────
    fun book() {
        val a = _uiState.value.locationA ?: return
        val b = _uiState.value.locationB ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            repository.postBook(a, b)
                .onSuccess { result ->
                    _uiState.update { it.copy(bookingResult = result, isLoading = false) }
                }
                .onFailure { e ->
                    _uiState.update { it.copy(isLoading = false, error = e.message) }
                }
        }
    }

    // ── History ───────────────────────────────────────────────────────────────
    fun loadHistory() {
        val cal = Calendar.getInstance()
        val year = cal.get(Calendar.YEAR)
        val month = cal.get(Calendar.MONTH) + 1 // Calendar.MONTH is 0-based
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            repository.getBookHistory(year, month)
                .onSuccess { list ->
                    _uiState.update { it.copy(history = list, isLoading = false) }
                }
                .onFailure { e ->
                    _uiState.update { it.copy(isLoading = false, error = e.message) }
                }
        }
    }

    // ── Restore from history item (optional enhancement) ──────────────────────
    fun restoreFromHistory(book: BookResponse) {
        _uiState.update { state ->
            state.copy(
                locationA = LocationInfo(
                    latitude = book.a.latitude,
                    longitude = book.a.longitude,
                    name = book.a.name,
                    aqi = book.a.aqi
                ),
                locationB = LocationInfo(
                    latitude = book.b.latitude,
                    longitude = book.b.longitude,
                    name = book.b.name,
                    aqi = book.b.aqi
                )
            )
        }
    }

    // ── Reset to initial (back from Screen 3) ─────────────────────────────────
    fun resetToInitial() {
        _uiState.update {
            SharedUiState(currentAqi = it.currentAqi) // keep current aqi
        }
    }

    // ── Cached locations ──────────────────────────────────────────────────────
    fun getCachedLocations(): List<LocationInfo> = repository.getCachedLocations()

    fun setLocationFromCache(slot: String, info: LocationInfo) {
        _uiState.update { state ->
            when (slot) {
                "A" -> state.copy(locationA = info)
                "B" -> state.copy(locationB = info)
                else -> state
            }
        }
    }
}

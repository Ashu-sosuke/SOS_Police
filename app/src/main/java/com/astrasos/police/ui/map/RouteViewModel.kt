package com.astrasos.police.ui.map

import android.annotation.SuppressLint
import android.content.Context
import android.os.Looper
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.astrasos.police.BuildConfig
import com.astrasos.police.data.model.Incident
import com.astrasos.police.data.remote.DirectionsApiService
import com.astrasos.police.data.remote.RouteInfo
import com.astrasos.police.data.repository.IncidentRepository
import com.google.android.gms.location.*
import com.google.android.gms.maps.model.LatLng
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class RouteViewModel(
    private val incidentId: String,
    private val repository: IncidentRepository,
    private val context: Context
) : ViewModel() {

    private val _incident = MutableStateFlow<Incident?>(null)
    val incident: StateFlow<Incident?> = _incident

    private val _victimLocation = MutableStateFlow<LatLng?>(null)
    val victimLocation: StateFlow<LatLng?> = _victimLocation

    private val _officerLocation = MutableStateFlow<LatLng?>(null)
    val officerLocation: StateFlow<LatLng?> = _officerLocation

    private val _routePolyline = MutableStateFlow<List<LatLng>>(emptyList())
    val routePolyline: StateFlow<List<LatLng>> = _routePolyline

    private val _routeInfo = MutableStateFlow<RouteInfo?>(null)
    val routeInfo: StateFlow<RouteInfo?> = _routeInfo

    private var fusedLocationClient: FusedLocationProviderClient? = null
    private var locationCallback: LocationCallback? = null

    init {
        // Observe the incident metadata
        viewModelScope.launch {
            repository.observeIncident(incidentId).collect {
                _incident.value = it
                // We use incident location ONLY as a fallback if LiveLocation isn't available
                if (_victimLocation.value == null && it?.latitude != null && it.longitude != null) {
                    _victimLocation.value = LatLng(it.latitude, it.longitude)
                    recalculateRoute()
                }
            }
        }

        // Observe the victim's real-time live location
        viewModelScope.launch {
            repository.observeLiveLocation(incidentId).collect { liveLoc ->
                if (liveLoc != null) {
                    _victimLocation.value = LatLng(liveLoc.latitude, liveLoc.longitude)
                    recalculateRoute()
                }
            }
        }
    }

    @SuppressLint("MissingPermission")
    fun startLocationUpdates() {
        if (fusedLocationClient == null) {
            fusedLocationClient = LocationServices.getFusedLocationProviderClient(context)
        }

        val locationRequest = LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, 5000L).build()

        locationCallback = object : LocationCallback() {
            override fun onLocationResult(locationResult: LocationResult) {
                locationResult.lastLocation?.let { location ->
                    val newLatLng = LatLng(location.latitude, location.longitude)
                    _officerLocation.value = newLatLng
                    recalculateRoute()
                }
            }
        }

        fusedLocationClient?.requestLocationUpdates(
            locationRequest,
            locationCallback!!,
            Looper.getMainLooper()
        )
    }

    fun stopLocationUpdates() {
        locationCallback?.let {
            fusedLocationClient?.removeLocationUpdates(it)
        }
    }

    private val _isCalculating = MutableStateFlow(false)
    val isCalculating: StateFlow<Boolean> = _isCalculating

    fun recalculateRoute() {
        if (_isCalculating.value) return
        val origin = _officerLocation.value ?: return
        val dest = _victimLocation.value ?: return

        viewModelScope.launch {
            _isCalculating.value = true
            val info = DirectionsApiService.getDirections(origin, dest, BuildConfig.GOOGLE_MAPS_KEY)
            if (info != null) {
                _routeInfo.value = info
                _routePolyline.value = info.points
            } else {
                // If API fails (e.g. ocean in between), draw a straight line
                _routePolyline.value = listOf(origin, dest)
                _routeInfo.value = null
            }
            _isCalculating.value = false
        }
    }

    override fun onCleared() {
        super.onCleared()
        stopLocationUpdates()
    }
}

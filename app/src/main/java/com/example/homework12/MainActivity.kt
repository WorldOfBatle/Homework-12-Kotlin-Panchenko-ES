package com.example.homework12

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.example.homework12.databinding.ActivityMainBinding
import com.yandex.mapkit.MapKitFactory
import com.yandex.mapkit.geometry.Point
import com.yandex.mapkit.layers.ObjectEvent
import com.yandex.mapkit.map.CameraPosition
import com.yandex.mapkit.user_location.UserLocationLayer
import com.yandex.mapkit.user_location.UserLocationObjectListener
import com.yandex.mapkit.user_location.UserLocationView

class MainActivity : AppCompatActivity(), UserLocationObjectListener {

    private lateinit var binding: ActivityMainBinding
    private lateinit var userLocationLayer: UserLocationLayer

    private val locationPermissionRequest = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        userLocationLayer.isVisible =
            permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                    permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        MapKitFactory.initialize(this)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val mapWindow = binding.mapView.mapWindow
        val saintPetersburg = Point(59.9390, 30.3158)
        mapWindow.map.move(CameraPosition(saintPetersburg, 14f, 0f, 0f))

        userLocationLayer = MapKitFactory.getInstance().createUserLocationLayer(mapWindow)
        userLocationLayer.setObjectListener(java.lang.ref.WeakReference(this))

        if (hasLocationPermission()) {
            userLocationLayer.isVisible = true
        } else if (savedInstanceState == null) {
            locationPermissionRequest.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }

    private fun hasLocationPermission(): Boolean {
        val fine = ContextCompat.checkSelfPermission(
            this, Manifest.permission.ACCESS_FINE_LOCATION
        )
        val coarse = ContextCompat.checkSelfPermission(
            this, Manifest.permission.ACCESS_COARSE_LOCATION
        )
        return fine == PackageManager.PERMISSION_GRANTED ||
                coarse == PackageManager.PERMISSION_GRANTED
    }

    private var cameraMovedToUser = false

    private fun moveToUserLocation() {
        if (cameraMovedToUser) return

        val position = userLocationLayer.cameraPosition() ?: return
        binding.mapView.mapWindow.map.move(
            CameraPosition(position.target, 16f, 0f, 0f)
        )
        cameraMovedToUser = true
    }

    override fun onObjectAdded(view: UserLocationView) {
        moveToUserLocation()
    }

    override fun onObjectUpdated(view: UserLocationView, event: ObjectEvent) {
        moveToUserLocation()
    }

    override fun onObjectRemoved(view: UserLocationView) {
    }

    override fun onStart() {
        super.onStart()
        MapKitFactory.getInstance().onStart()
        binding.mapView.onStart()
    }

    override fun onStop() {
        binding.mapView.onStop()
        MapKitFactory.getInstance().onStop()
        super.onStop()
    }
}
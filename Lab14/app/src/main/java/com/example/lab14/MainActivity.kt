package com.example.lab14

import android.Manifest
import android.annotation.SuppressLint
import android.content.pm.PackageManager
import android.graphics.Color
import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MarkerOptions
import com.google.android.gms.maps.model.PolylineOptions

class MainActivity : AppCompatActivity(), OnMapReadyCallback {

    private var googleMap: GoogleMap? = null

    // 使用 Activity Result API 取代已棄用的 onRequestPermissionsResult
    private val locationPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { result ->
            // 精確或粗略任一被允許即可顯示目前位置
            if (result.values.any { it }) {
                enableMyLocation()
            } else {
                // 不給權限時仍保留地圖、標記與路線，不直接關閉 App
                Toast.makeText(this, R.string.location_denied, Toast.LENGTH_SHORT).show()
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // 以非同步方式取得地圖，準備好後呼叫 onMapReady
        (supportFragmentManager.findFragmentById(R.id.mapFragment) as SupportMapFragment)
            .getMapAsync(this)
    }

    override fun onMapReady(map: GoogleMap) {
        googleMap = map
        // 標記與路線不需要定位權限，先畫出來
        drawPlacesAndRoute(map)

        if (hasLocationPermission()) {
            enableMyLocation()
        } else {
            // Android 12 以上必須同時請求精確與粗略定位
            locationPermissionLauncher.launch(LOCATION_PERMISSIONS)
        }
    }

    private fun drawPlacesAndRoute(map: GoogleMap) {
        // 每個地點各自建立 MarkerOptions，避免共用物件被覆寫
        PLACES.forEach { (title, position) ->
            map.addMarker(
                MarkerOptions().position(position).title(title).draggable(true)
            )
        }

        map.addPolyline(
            PolylineOptions()
                .add(TAIPEI_101, WAYPOINT, TAIPEI_STATION)
                .color(Color.BLUE)
                .width(10f)
        )

        map.moveCamera(CameraUpdateFactory.newLatLngZoom(CAMERA_CENTER, 13f))
    }

    @SuppressLint("MissingPermission") // 已由 hasLocationPermission() 檢查
    private fun enableMyLocation() {
        if (hasLocationPermission()) {
            // 顯示目前位置與「回到目前位置」按鈕
            googleMap?.isMyLocationEnabled = true
        }
    }

    private fun hasLocationPermission(): Boolean =
        LOCATION_PERMISSIONS.any {
            ContextCompat.checkSelfPermission(this, it) == PackageManager.PERMISSION_GRANTED
        }

    companion object {
        private val LOCATION_PERMISSIONS = arrayOf(
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.ACCESS_COARSE_LOCATION,
        )

        private val TAIPEI_101 = LatLng(25.033611, 121.565000)
        private val WAYPOINT = LatLng(25.032435, 121.534905)
        private val TAIPEI_STATION = LatLng(25.047924, 121.517081)
        private val CAMERA_CENTER = LatLng(25.035, 121.54)

        private val PLACES = listOf(
            "台北101" to TAIPEI_101,
            "台北車站" to TAIPEI_STATION,
        )
    }
}

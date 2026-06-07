package com.example.lab12_maps

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.google.android.gms.location.LocationServices
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.delay

@Composable
fun MapScreen() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val fusedLocationClient = remember { LocationServices.getFusedLocationProviderClient(context) }

    var userLocation by remember { mutableStateOf<LatLng?>(null) }
    var hasLocationPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
        )
    }

    // Ubicacion de Arequipa
    val arequipaLocation = LatLng(-16.4040102, -71.559611)

    // Estado de la camara
    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(arequipaLocation, 12f)
    }

    // Tipo de mapa
    var mapType by remember { mutableStateOf(MapType.NORMAL) }

    // Lista de ubicaciones para multiples marcadores
    val locations = listOf(
        LatLng(-16.433415, -71.5442652),  // JLByR
        LatLng(-16.4205151, -71.4945209), // Paucarpata
        LatLng(-16.3524187, -71.5675994)  // Zamacola
    )

    // Poligonos
    val mallAventuraPolygon = listOf(
        LatLng(-16.432292, -71.509145),
        LatLng(-16.432757, -71.509626),
        LatLng(-16.433013, -71.509310),
        LatLng(-16.432566, -71.508853)
    )

    val parqueLambramaniPolygon = listOf(
        LatLng(-16.422704, -71.530830),
        LatLng(-16.422920, -71.531340),
        LatLng(-16.423264, -71.531110),
        LatLng(-16.423050, -71.530600)
    )

    val plazaDeArmasPolygon = listOf(
        LatLng(-16.398866, -71.536961),
        LatLng(-16.398744, -71.536529),
        LatLng(-16.399178, -71.536289),
        LatLng(-16.399299, -71.536721)
    )

    // Polilinea
    val polilinea = listOf(
        LatLng(-16.398866, -71.536961),
        LatLng(-16.4205151, -71.4945209),
        LatLng(-16.433415, -71.5442652)
    )

    // Permiso de ubicacion
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        hasLocationPermission = isGranted
        if (isGranted) {
            scope.launch {
                try {
                    val location = fusedLocationClient.lastLocation.await()
                    if (location != null) {
                        userLocation = LatLng(location.latitude, location.longitude)
                    }
                } catch (_: Exception) { }
            }
        }
    }

    // Obtener ubicacion al iniciar
    LaunchedEffect(hasLocationPermission) {
        if (hasLocationPermission) {
            try {
                val location = fusedLocationClient.lastLocation.await()
                if (location != null) {
                    userLocation = LatLng(location.latitude, location.longitude)
                }
            } catch (_: Exception) { }
        }
    }

    // Animacion de camara - NUEVA VERSION (funciona sin CameraUpdateFactory)
    LaunchedEffect(Unit) {
        delay(1000)
        val yuraLocation = LatLng(-16.2520984, -71.6836503)
        cameraPositionState.position = CameraPosition.fromLatLngZoom(yuraLocation, 12f)
    }

    fun getCurrentLocation() {
        if (hasLocationPermission) {
            scope.launch {
                try {
                    val location = fusedLocationClient.lastLocation.await()
                    if (location != null) {
                        userLocation = LatLng(location.latitude, location.longitude)
                        cameraPositionState.position = CameraPosition.fromLatLngZoom(
                            LatLng(location.latitude, location.longitude),
                            15f
                        )
                    }
                } catch (_: Exception) { }
            }
        } else {
            permissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // Mapa
        GoogleMap(
            modifier = Modifier.fillMaxSize(),
            cameraPositionState = cameraPositionState,
            properties = MapProperties(mapType = mapType),
            uiSettings = MapUiSettings(myLocationButtonEnabled = true)
        ) {
            // Marcador personalizado en Arequipa (color AZUL)
            Marker(
                state = rememberMarkerState(position = arequipaLocation),
                icon = BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_BLUE),
                title = "Arequipa, Peru",
                snippet = "Ciudad Blanca"
            )

            // Multiples marcadores (rojos)
            locations.forEach { location ->
                Marker(
                    state = rememberMarkerState(position = location),
                    title = "Ubicacion",
                    snippet = "Punto de interes"
                )
            }

            // Poligonos
            Polygon(
                points = plazaDeArmasPolygon,
                strokeColor = Color.Red,
                fillColor = Color.Blue,
                strokeWidth = 5f
            )
            Polygon(
                points = parqueLambramaniPolygon,
                strokeColor = Color.Red,
                fillColor = Color.Blue,
                strokeWidth = 5f
            )
            Polygon(
                points = mallAventuraPolygon,
                strokeColor = Color.Red,
                fillColor = Color.Blue,
                strokeWidth = 5f
            )

            // Polilinea
            Polyline(
                points = polilinea,
                color = Color.Green,
                width = 8f
            )

            // Marcador de ubicacion del usuario (si existe)
            if (userLocation != null) {
                Marker(
                    state = rememberMarkerState(position = userLocation!!),
                    title = "Mi ubicacion",
                    snippet = "Estas aqui",
                    icon = BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_GREEN)
                )
            }
        }

        // Botones para cambiar tipo de mapa
        Column(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(16.dp)
        ) {
            Button(
                onClick = { mapType = MapType.NORMAL },
                modifier = Modifier.padding(4.dp)
            ) {
                Text("Normal")
            }
            Button(
                onClick = { mapType = MapType.SATELLITE },
                modifier = Modifier.padding(4.dp)
            ) {
                Text("Satelite")
            }
            Button(
                onClick = { mapType = MapType.TERRAIN },
                modifier = Modifier.padding(4.dp)
            ) {
                Text("Terreno")
            }
            Button(
                onClick = { mapType = MapType.HYBRID },
                modifier = Modifier.padding(4.dp)
            ) {
                Text("Hibrido")
            }
        }

        // Boton para obtener ubicacion actual
        Button(
            onClick = { getCurrentLocation() },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
        ) {
            Text("Mi ubicacion")
        }
    }
}
package com.heartwolfremain.enakievo

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FormatListBulleted
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Route
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.heartwolfremain.enakievo.data.Point
import com.heartwolfremain.enakievo.data.loadPoints
import com.heartwolfremain.enakievo.ui.APP_VERSION
import com.heartwolfremain.enakievo.ui.Background
import com.heartwolfremain.enakievo.ui.EnakievoTheme
import com.heartwolfremain.enakievo.ui.InfoScreen
import com.heartwolfremain.enakievo.ui.Line
import com.heartwolfremain.enakievo.ui.ListScreen
import com.heartwolfremain.enakievo.ui.MapLayer
import com.heartwolfremain.enakievo.ui.MapScreen
import com.heartwolfremain.enakievo.ui.Muted
import com.heartwolfremain.enakievo.ui.Muted2
import com.heartwolfremain.enakievo.ui.PAGES_URL
import com.heartwolfremain.enakievo.ui.Panel
import com.heartwolfremain.enakievo.ui.PhotosScreen
import com.heartwolfremain.enakievo.ui.TextMain
import com.heartwolfremain.enakievo.util.distanceMeters
import com.heartwolfremain.enakievo.util.formatDistance
import kotlinx.coroutines.launch
import org.osmdroid.config.Configuration
import java.io.File

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val cfg = Configuration.getInstance()
        cfg.userAgentValue = packageName
        val base = File(cacheDir, "osmdroid")
        base.mkdirs()
        cfg.osmdroidBasePath = base
        cfg.osmdroidTileCache = File(base, "tiles")
        setContent {
            EnakievoTheme {
                Root()
            }
        }
    }
}

private enum class Tab(val label: String, val icon: ImageVector) {
    MAP("Карта", Icons.Default.Map),
    LIST("Точки", Icons.Default.FormatListBulleted),
    PHOTOS("Фото", Icons.Default.PhotoLibrary),
    INFO("Инфо", Icons.Default.Info)
}

@Composable
private fun Root() {
    val context = LocalContext.current
    val points = remember { loadPoints(context) }
    val scope = rememberCoroutineScope()
    val snackbar = remember { SnackbarHostState() }

    var tab by rememberSaveable { mutableIntStateOf(0) }
    var query by rememberSaveable { mutableStateOf("") }
    var district by rememberSaveable { mutableStateOf("all") }
    var photoOnly by rememberSaveable { mutableStateOf(false) }
    var sortByDistance by rememberSaveable { mutableStateOf(false) }
    var selectedId by rememberSaveable { mutableStateOf<String?>(null) }
    var layerName by rememberSaveable { mutableStateOf(MapLayer.OSM.name) }
    var userLat by remember { mutableStateOf<Double?>(null) }
    var userLon by remember { mutableStateOf<Double?>(null) }
    var routePoint by remember { mutableStateOf<Point?>(null) }
    var pendingLocate by remember { mutableStateOf(false) }
    var permissionGranted by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED ||
                ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
        )
    }

    val counts = remember(points) {
        val m = mutableMapOf<String, Int>()
        m["all"] = points.size
        m["photos"] = points.count { it.photo != null }
        listOf("center", "vatutino", "filtr", "village", "satellite").forEach { d ->
            m[d] = points.count { it.district == d }
        }
        m
    }

    val filtered = remember(points, query, district, photoOnly, sortByDistance, userLat, userLon) {
        var result = points.filter { p ->
            (district == "all" || p.district == district) &&
                (!photoOnly || p.photo != null) &&
                (query.isBlank() || "${p.name} ${p.address} ${p.settlement}".contains(query.trim(), ignoreCase = true))
        }
        val lat = userLat
        val lon = userLon
        if (sortByDistance && lat != null && lon != null) {
            result = result.sortedBy { distanceMeters(lat, lon, it.lat, it.lon) }
        }
        result
    }
    val selected = points.firstOrNull { it.id == selectedId }

    fun applyLocation(lat: Double, lon: Double) {
        userLat = lat
        userLon = lon
        sortByDistance = true
        val nearest = points.minByOrNull { distanceMeters(lat, lon, it.lat, it.lon) }
        if (nearest != null) {
            selectedId = nearest.id
            tab = 0
            scope.launch {
                snackbar.showSnackbar("Ближайшая: ${nearest.name} · ${formatDistance(distanceMeters(lat, lon, nearest.lat, nearest.lon))}")
            }
        }
    }

    @SuppressLint("MissingPermission")
    fun beginLocate() {
        val lm = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager ?: return
        val providers = listOf(LocationManager.GPS_PROVIDER, LocationManager.NETWORK_PROVIDER)
        val last = providers.mapNotNull {
            runCatching { lm.getLastKnownLocation(it) }.getOrNull()
        }.maxByOrNull { it.time }
        if (last != null) {
            applyLocation(last.latitude, last.longitude)
            return
        }
        val provider = providers.firstOrNull {
            runCatching { lm.isProviderEnabled(it) }.getOrDefault(false)
        } ?: LocationManager.NETWORK_PROVIDER
        scope.launch { snackbar.showSnackbar("Определяю местоположение…") }
        var handled = false
        val handler = Handler(Looper.getMainLooper())
        val timeout = Runnable {
            if (!handled) {
                handled = true
                scope.launch { snackbar.showSnackbar("GPS не ответил. Проверьте геолокацию") }
            }
        }
        handler.postDelayed(timeout, 12000)
        try {
            lm.requestSingleUpdate(provider, object : LocationListener {
                override fun onLocationChanged(location: Location) {
                    if (handled) return
                    handled = true
                    handler.removeCallbacks(timeout)
                    applyLocation(location.latitude, location.longitude)
                }
                override fun onProviderEnabled(provider: String) = Unit
                override fun onProviderDisabled(provider: String) = Unit
                @Deprecated("Deprecated in Java")
                override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) = Unit
            }, Looper.getMainLooper())
        } catch (_: Exception) {
            handled = true
            handler.removeCallbacks(timeout)
            scope.launch { snackbar.showSnackbar("Не удалось определить местоположение") }
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { result ->
        val granted = result[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            result[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        permissionGranted = granted
        if (granted && pendingLocate) {
            pendingLocate = false
            beginLocate()
        } else if (!granted) {
            pendingLocate = false
            scope.launch { snackbar.showSnackbar("Разрешите геолокацию, чтобы видеть расстояния") }
        }
    }

    val locate = {
        if (permissionGranted) {
            beginLocate()
        } else {
            pendingLocate = true
            permissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }

    val openUrl: (String) -> Unit = { url ->
        runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }
    }
    val sharePoint: (Point) -> Unit = { p ->
        val text = "${p.name} — ${p.address}, ${p.settlement}.\nГде зарядить телефон в Енакиево: $PAGES_URL?point=${p.id}"
        val send = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text)
        }
        context.startActivity(Intent.createChooser(send, "Поделиться точкой"))
    }
    val openRoute: (Point) -> Unit = { routePoint = it }

    Box(Modifier.fillMaxSize()) {
        Scaffold(
            containerColor = Background,
            snackbarHost = { SnackbarHost(snackbar) },
            bottomBar = {
                NavigationBar(containerColor = Panel, tonalElevation = 0.dp) {
                    Tab.entries.forEachIndexed { index, item ->
                        NavigationBarItem(
                            selected = tab == index,
                            onClick = { tab = index },
                            icon = { Icon(item.icon, contentDescription = item.label, modifier = Modifier.size(21.dp)) },
                            label = { Text(item.label, fontSize = 10.5.sp) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = Background,
                                selectedTextColor = com.heartwolfremain.enakievo.ui.Amber,
                                indicatorColor = com.heartwolfremain.enakievo.ui.Amber,
                                unselectedIconColor = Muted,
                                unselectedTextColor = Muted
                            )
                        )
                    }
                }
            }
        ) { inner ->
            Box(Modifier.fillMaxSize().padding(inner)) {
                when (Tab.entries[tab]) {
                Tab.MAP -> MapScreen(
                    points = points,
                    visiblePoints = filtered,
                    selected = selected,
                    query = query,
                    onQueryChange = { query = it },
                    district = district,
                    onDistrict = { district = it },
                    photoOnly = photoOnly,
                    onPhotoOnly = { photoOnly = !photoOnly },
                    counts = counts,
                    layer = MapLayer.valueOf(layerName),
                    onLayerChange = { layerName = it.name },
                    locationPermission = permissionGranted,
                    userLat = userLat,
                    userLon = userLon,
                    onLocate = locate,
                    onSelect = { selectedId = it?.id },
                    onUserLocation = { lat, lon -> userLat = lat; userLon = lon },
                    onRoute = openRoute,
                    onShare = sharePoint,
                    modifier = Modifier.fillMaxSize()
                )
                Tab.LIST -> ListScreen(
                    filtered = filtered,
                    total = points.size,
                    query = query,
                    onQueryChange = { query = it },
                    district = district,
                    onDistrict = { district = it },
                    photoOnly = photoOnly,
                    onPhotoOnly = { photoOnly = !photoOnly },
                    counts = counts,
                    sortByDistance = sortByDistance,
                    hasLocation = userLat != null,
                    onSortToggle = {
                        if (userLat == null) locate() else sortByDistance = !sortByDistance
                    },
                    userLat = userLat,
                    userLon = userLon,
                    selectedId = selectedId,
                    onOpen = { selectedId = it.id; tab = 0 },
                    onRoute = openRoute,
                    modifier = Modifier.fillMaxSize()
                )
                Tab.PHOTOS -> PhotosScreen(points = points, modifier = Modifier.fillMaxSize())
                Tab.INFO -> InfoScreen(
                    pointsCount = points.size,
                    photosCount = points.count { it.photo != null },
                    onOpenUrl = openUrl,
                    modifier = Modifier.fillMaxSize()
                )
                }
            }
        }
        Box(
            Modifier
                .fillMaxWidth()
                .height(WindowInsets.statusBars.asPaddingValues().calculateTopPadding())
                .background(Background)
                .align(Alignment.TopCenter)
        )
    }

    routePoint?.let { p ->
        AlertDialog(
            onDismissRequest = { routePoint = null },
            containerColor = Panel,
            title = { Text("Маршрут к точке", fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    Text(p.name, color = TextMain, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    Text("${p.address}, ${p.settlement}", color = Muted, fontSize = 12.sp)
                    Spacer(Modifier.height(12.dp))
                    RouteOption(Icons.Default.Map, "Яндекс.Карты", "открыть маршрут") {
                        openUrl("https://yandex.ru/maps/?rtext=~${p.lat},${p.lon}&rtt=auto")
                        routePoint = null
                    }
                    Spacer(Modifier.height(6.dp))
                    RouteOption(Icons.Default.Public, "Google Maps", "открыть маршрут") {
                        openUrl("https://www.google.com/maps/dir/?api=1&destination=${p.lat},${p.lon}&travelmode=driving")
                        routePoint = null
                    }
                    Spacer(Modifier.height(6.dp))
                    RouteOption(Icons.Default.PhoneAndroid, "Приложение карт", "geo-ссылка") {
                        val label = Uri.encode("${p.name}, ${p.address}")
                        openUrl("geo:${p.lat},${p.lon}?q=${p.lat},${p.lon}($label)")
                        routePoint = null
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { routePoint = null }) { Text("Закрыть", color = Muted) }
            }
        )
    }
}

@Composable
private fun RouteOption(icon: ImageVector, title: String, subtitle: String, onClick: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(13.dp),
        color = androidx.compose.ui.graphics.Color.White.copy(alpha = .045f),
        border = androidx.compose.foundation.BorderStroke(1.dp, Line),
        onClick = onClick
    ) {
        Row(
            Modifier.fillMaxWidth().padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = null, tint = com.heartwolfremain.enakievo.ui.Amber, modifier = Modifier.size(19.dp))
            Spacer(Modifier.width(10.dp))
            Column {
                Text(title, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                Text(subtitle, color = Muted2, fontSize = 10.5.sp)
            }
        }
    }
}

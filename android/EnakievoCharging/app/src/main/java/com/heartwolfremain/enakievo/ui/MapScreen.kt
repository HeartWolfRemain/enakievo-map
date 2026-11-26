package com.heartwolfremain.enakievo.ui

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color as AndroidColor
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Typeface
import android.graphics.drawable.BitmapDrawable
import android.os.Handler
import android.os.Looper
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Route
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Terrain
import androidx.compose.material.icons.filled.ZoomOutMap
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.heartwolfremain.enakievo.data.Point
import com.heartwolfremain.enakievo.util.distanceMeters
import com.heartwolfremain.enakievo.util.formatDistance
import kotlinx.coroutines.delay
import kotlin.math.abs
import org.osmdroid.tileprovider.MapTileProviderBasic
import org.osmdroid.tileprovider.tilesource.OnlineTileSourceBase
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.BoundingBox
import org.osmdroid.util.GeoPoint
import org.osmdroid.util.MapTileIndex
import org.osmdroid.views.CustomZoomButtonsController
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.ScaleBarOverlay
import org.osmdroid.views.overlay.TilesOverlay
import org.osmdroid.views.overlay.mylocation.GpsMyLocationProvider
import org.osmdroid.views.overlay.mylocation.MyLocationNewOverlay

enum class MapLayer(val label: String, val icon: ImageVector) {
    OSM("OSM", Icons.Default.Map),
    HOT("Подробная", Icons.Default.Public),
    TOPO("Рельеф", Icons.Default.Terrain),
    SATELLITE("Спутник", Icons.Default.Public),
    HYBRID("Гибрид", Icons.Default.Layers)
}

private class SimpleTileSource(
    name: String,
    minZoom: Int,
    maxZoom: Int,
    suffix: String,
    baseUrls: Array<String>,
    copyright: String,
    private val zyx: Boolean = false
) : OnlineTileSourceBase(name, minZoom, maxZoom, 256, suffix, baseUrls, copyright) {
    override fun getTileURLString(pMapTileIndex: Long): String {
        val z = MapTileIndex.getZoom(pMapTileIndex)
        val x = MapTileIndex.getX(pMapTileIndex)
        val y = MapTileIndex.getY(pMapTileIndex)
        val path = if (zyx) "$z/$y/$x" else "$z/$x/$y"
        return baseUrl + path + mImageFilenameEnding
    }
}

private val HOT = SimpleTileSource(
    "HOT", 0, 19, ".png",
    arrayOf(
        "https://a.tile.openstreetmap.fr/hot/",
        "https://b.tile.openstreetmap.fr/hot/",
        "https://c.tile.openstreetmap.fr/hot/"
    ),
    "© OpenStreetMap contributors · HOT · OSM France"
)
private val TOPO = SimpleTileSource(
    "OpenTopoMap", 0, 17, ".png",
    arrayOf(
        "https://a.tile.opentopomap.org/",
        "https://b.tile.opentopomap.org/",
        "https://c.tile.opentopomap.org/"
    ),
    "© OpenStreetMap contributors, SRTM · OpenTopoMap (CC-BY-SA)"
)
private val ESRI = SimpleTileSource(
    "Esri Satellite", 0, 19, "",
    arrayOf("https://server.arcgisonline.com/ArcGIS/rest/services/World_Imagery/MapServer/tile/"),
    "Tiles © Esri — Source: Esri, Maxar, Earthstar Geographics",
    zyx = true
)
private val ESRI_LABELS = SimpleTileSource(
    "Esri Labels", 0, 19, "",
    arrayOf("https://server.arcgisonline.com/ArcGIS/rest/services/Reference/World_Boundaries_and_Places/MapServer/tile/"),
    "Labels © Esri",
    zyx = true
)

@Composable
fun MapScreen(
    points: List<Point>,
    visiblePoints: List<Point>,
    selected: Point?,
    query: String,
    onQueryChange: (String) -> Unit,
    district: String,
    onDistrict: (String) -> Unit,
    photoOnly: Boolean,
    onPhotoOnly: () -> Unit,
    counts: Map<String, Int>,
    layer: MapLayer,
    onLayerChange: (MapLayer) -> Unit,
    locationPermission: Boolean,
    userLat: Double?,
    userLon: Double?,
    onLocate: () -> Unit,
    onSelect: (Point?) -> Unit,
    onUserLocation: (Double, Double) -> Unit,
    onRoute: (Point) -> Unit,
    onShare: (Point) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val focusManager = LocalFocusManager.current
    var showLayers by remember { mutableStateOf(false) }
    var labelsOverlay by remember { mutableStateOf<TilesOverlay?>(null) }
    var locationOverlay by remember { mutableStateOf<MyLocationNewOverlay?>(null) }
    var zoomTick by remember { mutableIntStateOf(0) }
    val markerOverlays = remember { mutableListOf<Marker>() }

    val mapView = remember {
        MapView(context).apply {
            setTileSource(TileSourceFactory.MAPNIK)
            setMultiTouchControls(true)
            zoomController.setVisibility(CustomZoomButtonsController.Visibility.NEVER)
            controller.setZoom(11.0)
            controller.setCenter(GeoPoint(48.235, 38.205))
            setBackgroundColor(Background.toArgb())
            overlayManager.tilesOverlay.setLoadingBackgroundColor(Background.toArgb())
            overlayManager.tilesOverlay.setLoadingLineColor(AndroidColor.TRANSPARENT)
        }
    }

    DisposableEffect(lifecycleOwner, mapView) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> { mapView.onResume(); locationOverlay?.enableMyLocation() }
                Lifecycle.Event.ON_PAUSE -> { mapView.onPause(); locationOverlay?.disableMyLocation() }
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        mapView.onResume()
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            locationOverlay?.disableMyLocation()
            labelsOverlay?.let { runCatching { it.onDetach(mapView) } }
            mapView.onDetach()
        }
    }

    LaunchedEffect(Unit) { focusManager.clearFocus(force = true) }

    LaunchedEffect(Unit) {
        var lastZoom = mapView.zoomLevelDouble
        while (true) {
            delay(420)
            val z = mapView.zoomLevelDouble
            if (abs(z - lastZoom) > 0.01) {
                lastZoom = z
                zoomTick++
            }
        }
    }

    // Base tiles + optional hybrid labels.
    LaunchedEffect(layer) {
        labelsOverlay?.let {
            mapView.overlays.remove(it)
            runCatching { it.onDetach(mapView) }
        }
        labelsOverlay = null
        when (layer) {
            MapLayer.OSM -> mapView.setTileSource(TileSourceFactory.MAPNIK)
            MapLayer.HOT -> mapView.setTileSource(HOT)
            MapLayer.TOPO -> mapView.setTileSource(TOPO)
            MapLayer.SATELLITE -> mapView.setTileSource(ESRI)
            MapLayer.HYBRID -> {
                mapView.setTileSource(ESRI)
                val ov = TilesOverlay(MapTileProviderBasic(context, ESRI_LABELS), context)
                ov.setLoadingBackgroundColor(AndroidColor.TRANSPARENT)
                ov.setLoadingLineColor(AndroidColor.TRANSPARENT)
                mapView.overlays.add(0, ov)
                labelsOverlay = ov
            }
        }
        mapView.invalidate()
    }

    LaunchedEffect(selected?.id) {
        selected?.let {
            mapView.controller.animateTo(
                GeoPoint(it.lat, it.lon),
                maxOf(mapView.zoomLevelDouble, 16.0),
                550
            )
        }
    }

    // Markers, with lightweight grid clustering at low zoom.
    LaunchedEffect(visiblePoints, selected?.id, zoomTick) {
        markerOverlays.forEach { mapView.overlays.remove(it) }
        markerOverlays.clear()

        fun addMarker(p: Point) {
            val marker = Marker(mapView).apply {
                position = GeoPoint(p.lat, p.lon)
                setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                icon = markerDrawable(context, p, selected?.id == p.id)
                setInfoWindow(null)
                setOnMarkerClickListener { _, mv ->
                    onSelect(p)
                    mv.controller.animateTo(GeoPoint(p.lat, p.lon), 16.0, 500)
                    true
                }
            }
            mapView.overlays.add(marker)
            markerOverlays.add(marker)
        }

        fun addCluster(group: List<Point>) {
            val lat = group.sumOf { it.lat } / group.size
            val lon = group.sumOf { it.lon } / group.size
            val marker = Marker(mapView).apply {
                position = GeoPoint(lat, lon)
                setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_CENTER)
                icon = clusterDrawable(context, group.size)
                setInfoWindow(null)
                setOnMarkerClickListener { _, mv ->
                    val bb = BoundingBox.fromGeoPoints(group.map { GeoPoint(it.lat, it.lon) })
                    if (bb.diagonalLengthInMeters < 220) {
                        mv.controller.animateTo(bb.center, 17.0, 500)
                    } else {
                        mv.zoomToBoundingBox(bb, true, 120)
                    }
                    true
                }
            }
            mapView.overlays.add(marker)
            markerOverlays.add(marker)
        }

        val z = mapView.zoomLevelDouble
        val cell = when {
            z < 10.8 -> 0.08
            z < 12.2 -> 0.06
            z < 13.2 -> 0.02
            z < 14.0 -> 0.006
            else -> 0.0
        }
        if (cell > 0.0) {
            val groups = LinkedHashMap<Pair<Int, Int>, MutableList<Point>>()
            visiblePoints.forEach { p ->
                val key = Pair((p.lat / cell).toInt(), (p.lon / cell).toInt())
                groups.getOrPut(key) { mutableListOf() }.add(p)
            }
            groups.values.forEach { group ->
                if (group.size == 1) addMarker(group[0]) else addCluster(group)
            }
        } else {
            visiblePoints.forEach { addMarker(it) }
        }
        mapView.invalidate()
    }

    // Location overlay.
    LaunchedEffect(locationPermission) {
        if (locationPermission) {
            if (locationOverlay == null) {
                val ov = MyLocationNewOverlay(GpsMyLocationProvider(context), mapView)
                ov.setDrawAccuracyEnabled(true)
                ov.enableMyLocation()
                ov.runOnFirstFix {
                    val loc = ov.myLocation ?: return@runOnFirstFix
                    Handler(Looper.getMainLooper()).post { onUserLocation(loc.latitude, loc.longitude) }
                }
                mapView.overlays.add(ov)
                locationOverlay = ov
            } else {
                locationOverlay?.enableMyLocation()
            }
        } else {
            locationOverlay?.disableMyLocation()
        }
    }

    // Initial overview.
    LaunchedEffect(Unit) {
        mapView.post {
            mapView.controller.setZoom(11.5)
            mapView.controller.setCenter(GeoPoint(48.235, 38.205))
            val scale = ScaleBarOverlay(mapView)
            scale.setAlignBottom(true)
            scale.setAlignRight(false)
            mapView.overlays.add(scale)
            mapView.invalidate()
        }
    }

    Box(modifier.fillMaxSize()) {
        AndroidView(factory = { mapView }, modifier = Modifier.fillMaxSize())

        Column(
            Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = Panel.copy(alpha = .88f),
                border = BorderStroke(1.dp, Line),
                shadowElevation = 8.dp
            ) {
                Row(
                    Modifier.padding(horizontal = 11.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        Modifier.size(38.dp).clip(CircleShape)
                            .background(androidx.compose.ui.graphics.Brush.linearGradient(listOf(Amber, Amber2))),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Bolt, contentDescription = null, tint = Background, modifier = Modifier.size(20.dp))
                    }
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        Text("Енакиево", fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
                        Text("где зарядить телефон", color = Muted, fontSize = 10.5.sp)
                    }
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Amber
                    ) {
                        Text(
                            "${counts["all"] ?: points.size}",
                            color = Background,
                            fontWeight = FontWeight.Black,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
            }
            SearchField(value = query, onValueChange = onQueryChange)
            FilterRow(
                district = district,
                onDistrict = onDistrict,
                photoOnly = photoOnly,
                onPhotoOnly = onPhotoOnly,
                counts = counts
            )
        }

        Column(
            Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 14.dp, bottom = if (selected != null) 196.dp else 14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalAlignment = Alignment.End
        ) {
            SmallMapButton(Icons.Default.Layers, "Слои") { showLayers = true }
            SmallMapButton(Icons.Default.MyLocation, "Рядом", primary = true, onClick = onLocate)
            SmallMapButton(Icons.Default.ZoomOutMap, "Весь округ") {
                val bb = BoundingBox.fromGeoPoints(points.map { GeoPoint(it.lat, it.lon) })
                mapView.zoomToBoundingBox(bb, true, 72)
            }
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = Panel.copy(alpha = .92f),
                border = BorderStroke(1.dp, Line)
            ) {
                Column {
                    IconButton(onClick = { mapView.controller.zoomIn() }) {
                        Icon(Icons.Default.Add, contentDescription = "Приблизить", tint = TextMain)
                    }
                    Box(Modifier.height(1.dp).width(44.dp).background(Line))
                    IconButton(onClick = { mapView.controller.zoomOut() }) {
                        Icon(Icons.Default.Remove, contentDescription = "Отдалить", tint = TextMain)
                    }
                }
            }
        }

        Text(
            text = attribution(layer),
            color = Muted2.copy(alpha = .82f),
            fontSize = 8.5.sp,
            maxLines = 1,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 8.dp, bottom = 5.dp)
                .background(Background.copy(alpha = .55f), RoundedCornerShape(4.dp))
                .padding(horizontal = 4.dp, vertical = 2.dp)
        )

        AnimatedVisibility(
            visible = selected != null,
            enter = fadeIn() + slideInVertically { it / 2 },
            exit = fadeOut() + slideOutVertically { it / 2 },
            modifier = Modifier.align(Alignment.BottomCenter)
        ) {
            selected?.let { p ->
                SelectedPointCard(
                    point = p,
                    distance = if (userLat != null && userLon != null)
                        formatDistance(distanceMeters(userLat, userLon, p.lat, p.lon)) else null,
                    onClose = { onSelect(null) },
                    onRoute = { onRoute(p) },
                    onShare = { onShare(p) },
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp)
                )
            }
        }
    }

    if (showLayers) {
        LayerDialog(
            current = layer,
            onSelect = { onLayerChange(it); showLayers = false },
            onDismiss = { showLayers = false }
        )
    }
}

@Composable
private fun SmallMapButton(
    icon: ImageVector,
    label: String,
    primary: Boolean = false,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (primary) Amber else Panel.copy(alpha = .92f),
        border = if (primary) null else BorderStroke(1.dp, Line),
        shadowElevation = 6.dp,
        onClick = onClick
    ) {
        Row(
            Modifier.padding(horizontal = 12.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = label, tint = if (primary) Background else TextMain, modifier = Modifier.size(19.dp))
            Spacer(Modifier.width(7.dp))
            Text(label, fontSize = 10.5.sp, fontWeight = FontWeight.Bold, color = if (primary) Background else Muted)
        }
    }
}

@Composable
private fun SelectedPointCard(
    point: Point,
    distance: String?,
    onClose: () -> Unit,
    onRoute: () -> Unit,
    onShare: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = Panel.copy(alpha = .97f)),
        border = BorderStroke(1.dp, Amber.copy(alpha = .28f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 12.dp)
    ) {
        Row(Modifier.padding(10.dp), verticalAlignment = Alignment.Top) {
            AssetPhoto(point.photoAsset, Modifier.size(82.dp).clip(RoundedCornerShape(14.dp)))
            Spacer(Modifier.width(11.dp))
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        point.name,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    Spacer(Modifier.width(6.dp))
                    Box(Modifier.size(8.dp).clip(CircleShape).background(districtColor(point.district)))
                }
                Text(point.address, color = Muted, fontSize = 11.5.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text("${point.settlement} · ${point.districtLabel}", color = Muted2, fontSize = 10.5.sp)
                if (distance != null) {
                    Spacer(Modifier.height(4.dp))
                    Text(distance, color = Amber, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
            IconButton(onClick = onClose, modifier = Modifier.size(30.dp)) {
                Icon(Icons.Default.Close, contentDescription = "Закрыть", tint = Muted, modifier = Modifier.size(16.dp))
            }
        }
        Row(Modifier.padding(start = 10.dp, end = 10.dp, bottom = 11.dp), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
            Button(
                onClick = onRoute,
                modifier = Modifier.weight(1f).height(40.dp),
                shape = RoundedCornerShape(11.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Amber, contentColor = Background)
            ) {
                Icon(Icons.Default.Route, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("Маршрут", fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
            }
            TextButton(
                onClick = onShare,
                modifier = Modifier.height(40.dp),
                shape = RoundedCornerShape(11.dp)
            ) {
                Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp), tint = Muted)
            }
        }
    }
}

@Composable
private fun LayerDialog(current: MapLayer, onSelect: (MapLayer) -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Panel,
        title = { Text("Слои карты", style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                MapLayer.values().forEach { layer ->
                    val active = layer == current
                    Surface(
                        shape = RoundedCornerShape(13.dp),
                        color = if (active) Amber.copy(alpha = .12f) else Color.White.copy(alpha = .035f),
                        border = BorderStroke(1.dp, if (active) Amber.copy(alpha = .45f) else Line),
                        onClick = { onSelect(layer) }
                    ) {
                        Row(
                            Modifier.fillMaxWidth().padding(11.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                Modifier.size(36.dp).clip(RoundedCornerShape(10.dp))
                                    .background(if (active) Amber else Color.White.copy(alpha = .06f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(layer.icon, contentDescription = null, tint = if (active) Background else Amber, modifier = Modifier.size(18.dp))
                            }
                            Spacer(Modifier.width(11.dp))
                            Column {
                                Text(layer.label, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                Text(layerDescription(layer), color = Muted2, fontSize = 10.5.sp)
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Закрыть", color = Muted) }
        }
    )
}

private fun attribution(layer: MapLayer): String = when (layer) {
    MapLayer.OSM -> "© OpenStreetMap contributors"
    MapLayer.HOT -> "© OpenStreetMap · HOT"
    MapLayer.TOPO -> "© OpenStreetMap · OpenTopoMap"
    MapLayer.SATELLITE -> "Tiles © Esri"
    MapLayer.HYBRID -> "Tiles © Esri · labels © Esri"
}

private fun layerDescription(layer: MapLayer): String = when (layer) {
    MapLayer.OSM -> "Классическая карта улиц"
    MapLayer.HOT -> "Подробная гуманитарная карта OSM"
    MapLayer.TOPO -> "Рельеф, высоты и тропы"
    MapLayer.SATELLITE -> "Спутниковые снимки Esri"
    MapLayer.HYBRID -> "Спутник + подписи и границы"
}

private fun clusterDrawable(context: Context, count: Int): BitmapDrawable {
    val density = context.resources.displayMetrics.density
    val size = (46 * density).toInt().coerceAtLeast(96)
    val bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
    val c = Canvas(bmp)
    val center = size / 2f
    c.drawCircle(
        center, center, center - 2f * density,
        Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Amber2.toArgb() }
    )
    c.drawCircle(
        center, center, center - 4.5f * density,
        Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Amber.toArgb() }
    )
    c.drawCircle(
        center, center, center - 2f * density,
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = AndroidColor.WHITE
            style = Paint.Style.STROKE
            strokeWidth = 2.5f * density
        }
    )
    val text = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Background.toArgb()
        textSize = 15f * density
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        textAlign = Paint.Align.CENTER
    }
    val metrics = text.fontMetrics
    c.drawText(count.toString(), center, center - (metrics.ascent + metrics.descent) / 2f, text)
    return BitmapDrawable(context.resources, bmp).apply { setBounds(0, 0, size, size) }
}

private fun markerDrawable(context: Context, p: Point, selected: Boolean): BitmapDrawable {
    val density = context.resources.displayMetrics.density
    val w = (34 * density).toInt().coerceAtLeast(72)
    val h = (46 * density).toInt().coerceAtLeast(96)
    val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
    val c = Canvas(bmp)
    val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = districtColor(p.district).toArgb() }
    val border = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = AndroidColor.WHITE
        style = Paint.Style.STROKE
        strokeWidth = 2.2f * density
    }
    val path = Path().apply {
        moveTo(w / 2f, h.toFloat())
        cubicTo(w * .96f, h * .56f, w * .94f, h * .10f, w / 2f, h * .10f)
        cubicTo(w * .06f, h * .10f, w * .04f, h * .56f, w / 2f, h.toFloat())
        close()
    }
    if (selected) {
        val ring = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Amber.copy(alpha = .45f).toArgb()
            style = Paint.Style.STROKE
            strokeWidth = 4f * density
        }
        c.drawCircle(w / 2f, h * .40f, w * .43f, ring)
    }
    c.drawPath(path, fill)
    c.drawPath(path, border)

    val bolt = Path().apply {
        moveTo(w * .58f, h * .15f)
        lineTo(w * .35f, h * .47f)
        lineTo(w * .49f, h * .47f)
        lineTo(w * .43f, h * .67f)
        lineTo(w * .66f, h * .39f)
        lineTo(w * .52f, h * .39f)
        close()
    }
    c.drawPath(bolt, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Background.toArgb() })

    if (p.photo != null) {
        c.drawCircle(
            w * .78f, h * .19f, w * .105f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Green.toArgb() }
        )
        c.drawCircle(
            w * .78f, h * .19f, w * .105f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = AndroidColor.WHITE
                style = Paint.Style.STROKE
                strokeWidth = 1.5f * density
            }
        )
    }
    return BitmapDrawable(context.resources, bmp).apply { setBounds(0, 0, w, h) }
}



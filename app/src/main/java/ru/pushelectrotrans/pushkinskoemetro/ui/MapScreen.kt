package ru.pushelectrotrans.pushkinskoemetro.ui

import android.content.Intent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import ru.pushelectrotrans.pushkinskoemetro.R
import ru.pushelectrotrans.pushkinskoemetro.data.RouteCalculator
import ru.pushelectrotrans.pushkinskoemetro.model.MetroData
import ru.pushelectrotrans.pushkinskoemetro.model.Station
import ru.pushelectrotrans.pushkinskoemetro.model.stationName
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@Composable
fun MapScreen(
    english: Boolean,
    future: Boolean,
    onFutureChange: (Boolean) -> Unit,
    routeFrom: Station?,
    routeTo: Station?,
    routePath: List<Station>,
    onClearRoute: () -> Unit,
    onSwapRoute: () -> Unit,
    onStationClick: (Station) -> Unit
) {
    val context = LocalContext.current
    val density = LocalDensity.current

    var scale by remember { mutableFloatStateOf(1f) }
    var offsetX by remember { mutableFloatStateOf(0f) }
    var offsetY by remember { mutableFloatStateOf(0f) }
    var showFutureLines by remember { mutableStateOf(false) }

    val routeProgress = remember { Animatable(0f) }

    LaunchedEffect(future, english) {
        scale = 1f
        offsetX = 0f
        offsetY = 0f
    }

    LaunchedEffect(routePath) {
        routeProgress.snapTo(0f)
        if (routePath.size >= 2) {
            routeProgress.animateTo(
                (routePath.size - 1).toFloat(),
                tween(900, easing = FastOutSlowInEasing)
            )
        }
    }

    val imageResource = when {
        future && english -> R.drawable.metro_future_en
        future && !english -> R.drawable.metro_future
        !future && english -> R.drawable.metro_scheme_en
        else -> R.drawable.metro_scheme
    }

    fun shareRoute() {
        val text = buildString {
            append(context.getString(R.string.app_name))
            append("\n")
            if (routeFrom != null) {
                append(context.getString(R.string.map_from, stationName(routeFrom, english)))
            }
            append("\n")
            if (routeTo != null) {
                append(context.getString(R.string.map_to, stationName(routeTo, english)))
                append("\n")
                append(
                    context.getString(
                        R.string.map_travel_time,
                        RouteCalculator.minutes(routePath)
                    )
                )
            }
        }
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text)
        }
        context.startActivity(
            Intent.createChooser(sendIntent, context.getString(R.string.map_share))
        )
    }

    Column(
        Modifier
            .fillMaxSize()
            .padding(12.dp)
    ) {
        Text(
            stringResource(R.string.map_title),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(4.dp)
        )

        if (!future && routeFrom == null && routeTo == null) {
            Text(
                stringResource(R.string.map_hint),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                modifier = Modifier.padding(horizontal = 4.dp)
            )
        }

        Row(
            Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            MapTab(
                title = stringResource(R.string.map_active),
                selected = !future,
                modifier = Modifier.weight(1f),
                onClick = { onFutureChange(false) }
            )

            MapTab(
                title = stringResource(R.string.map_future),
                selected = future,
                modifier = Modifier.weight(1f),
                onClick = { onFutureChange(true) }
            )
        }

        Text(
            stringResource(
                if (future) R.string.map_future_scheme else R.string.map_current_scheme
            ),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(vertical = 6.dp)
        )

        Card(
            Modifier
                .weight(1f)
                .fillMaxWidth(),
            shape = RoundedCornerShape(16.dp)
        ) {
            BoxWithConstraints(
                Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                val imageAspectRatio = 2172f / 2896f
                val imageWidth: Dp = minOf(maxWidth, maxHeight * imageAspectRatio)
                val imageHeight: Dp = imageWidth / imageAspectRatio

                fun clamp(nextScale: Float, x: Float, y: Float): Pair<Float, Float> {
                    if (nextScale <= 1f) return 0f to 0f
                    val maxX = with(density) {
                        imageWidth.toPx() * (nextScale - 1f) / 2f
                    }
                    val maxY = with(density) {
                        imageHeight.toPx() * (nextScale - 1f) / 2f
                    }
                    return x.coerceIn(-maxX, maxX) to y.coerceIn(-maxY, maxY)
                }

                Box(
                    Modifier
                        .fillMaxSize()
                        .pointerInput(future, english, imageWidth, imageHeight) {
                            detectTransformGestures { _, pan, zoom, _ ->
                                val nextScale = (scale * zoom).coerceIn(1f, 5f)
                                val (x, y) = clamp(nextScale, offsetX + pan.x, offsetY + pan.y)
                                scale = nextScale
                                offsetX = x
                                offsetY = y
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        Modifier
                            .width(imageWidth)
                            .height(imageHeight)
                            .graphicsLayer {
                                scaleX = scale
                                scaleY = scale
                                translationX = offsetX
                                translationY = offsetY
                            }
                    ) {
                        Image(
                            painter = painterResource(imageResource),
                            contentDescription = stringResource(
                                if (future) R.string.map_future_scheme
                                else R.string.map_current_scheme
                            ),
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.FillBounds
                        )

                        if (!future && routePath.size >= 2) {
                            Canvas(Modifier.fillMaxSize()) {
                                for (index in 0 until routePath.size - 1) {
                                    val part = (routeProgress.value - index).coerceIn(0f, 1f)
                                    if (part <= 0f) continue

                                    val start = routePath[index]
                                    val end = routePath[index + 1]

                                    val startX = size.width * start.x
                                    val startY = size.height * start.y
                                    val endX = size.width * end.x
                                    val endY = size.height * end.y

                                    val currentX = startX + (endX - startX) * part
                                    val currentY = startY + (endY - startY) * part

                                    drawLine(
                                        color = Color.White,
                                        start = Offset(startX, startY),
                                        end = Offset(currentX, currentY),
                                        strokeWidth = 13f,
                                        cap = StrokeCap.Round
                                    )
                                    drawLine(
                                        color = Color(0xFF1687E8),
                                        start = Offset(startX, startY),
                                        end = Offset(currentX, currentY),
                                        strokeWidth = 7f,
                                        cap = StrokeCap.Round
                                    )
                                }
                            }
                        }

                        if (!future && routeFrom != null) {
                            Box(
                                Modifier
                                    .offset(
                                        x = imageWidth * routeFrom.x - 12.dp,
                                        y = imageHeight * routeFrom.y - 12.dp
                                    )
                                    .size(24.dp)
                                    .background(Color(0xFF2E7D32), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    "A",
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.labelSmall
                                )
                            }
                        }

                        if (!future && routeTo != null) {
                            Box(
                                Modifier
                                    .offset(
                                        x = imageWidth * routeTo.x - 12.dp,
                                        y = imageHeight * routeTo.y - 12.dp
                                    )
                                    .size(24.dp)
                                    .background(Color(0xFFD32F2F), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    "B",
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.labelSmall
                                )
                            }
                        }

                        if (!future) {
                            MetroData.stations.forEach { station ->
                                val label = stationName(station, english)
                                Box(
                                    Modifier
                                        .offset(
                                            x = imageWidth * station.x - 24.dp,
                                            y = imageHeight * station.y - 24.dp
                                        )
                                        .size(48.dp)
                                        .clickable { onStationClick(station) }
                                        .semantics(mergeDescendants = true) {
                                            contentDescription = label
                                            role = Role.Button
                                        }
                                )
                            }
                        }
                    }
                }

                Row(
                    Modifier
                        .align(Alignment.TopEnd)
                        .padding(6.dp),
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    IconButton(onClick = {
                        val next = (scale / 1.25f).coerceAtLeast(1f)
                        val (x, y) = clamp(next, offsetX, offsetY)
                        scale = next
                        offsetX = x
                        offsetY = y
                    }) {
                        Text(
                            text = "−",
                            style = MaterialTheme.typography.titleLarge
                        )
                    }

                    Text(
                        "${(scale * 100).toInt()}%",
                        modifier = Modifier.align(Alignment.CenterVertically),
                        style = MaterialTheme.typography.bodySmall
                    )

                    IconButton(onClick = {
                        val next = (scale * 1.25f).coerceAtMost(5f)
                        val (x, y) = clamp(next, offsetX, offsetY)
                        scale = next
                        offsetX = x
                        offsetY = y
                    }) {
                        Text(
                            text = "+",
                            style = MaterialTheme.typography.titleLarge
                        )
                    }

                    IconButton(onClick = {
                        scale = 1f
                        offsetX = 0f
                        offsetY = 0f
                    }) {
                        Icon(
                            Icons.Default.Refresh,
                            contentDescription = stringResource(R.string.map_reset)
                        )
                    }
                }

                if (future) {
                    TextButton(
                        onClick = { showFutureLines = true },
                        modifier = Modifier.align(Alignment.BottomCenter)
                    ) {
                        Text(stringResource(R.string.map_future_lines))
                    }
                }

                if (routeFrom != null || routeTo != null) {
                    Card(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .padding(8.dp),
                        shape = RoundedCornerShape(16.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
                    ) {
                        Column(
                            Modifier
                                .fillMaxWidth()
                                .heightIn(max = 360.dp)
                                .verticalScroll(rememberScrollState())
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    stringResource(R.string.map_route),
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.titleMedium
                                )
                                IconButton(onClick = onClearRoute) {
                                    Icon(
                                        Icons.Default.Close,
                                        contentDescription = stringResource(R.string.map_close)
                                    )
                                }
                            }

                            Row(
                                Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    if (routeFrom != null) {
                                        Text(
                                            stringResource(R.string.map_from, stationName(routeFrom, english)),
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                    if (routeTo != null) {
                                        Text(
                                            stringResource(R.string.map_to, stationName(routeTo, english)),
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }

                                IconButton(onClick = onSwapRoute) {
                                    Icon(
                                        Icons.Default.SwapVert,
                                        contentDescription = stringResource(R.string.home_swap)
                                    )
                                }
                            }

                            if (routeFrom != null && routeTo != null) {
                                if (routePath.size >= 2) {
                                    val minutes = RouteCalculator.minutes(routePath)
                                    val arrival = remember(minutes) {
                                        val calendar = Calendar.getInstance()
                                        calendar.add(Calendar.MINUTE, minutes)
                                        SimpleDateFormat("HH:mm", Locale.getDefault()).format(calendar.time)
                                    }

                                    HorizontalDivider()

                                    Text(
                                        stringResource(R.string.map_travel_time, minutes),
                                        fontWeight = FontWeight.Bold,
                                        color = Navy
                                    )

                                    Text(
                                        stringResource(R.string.map_arrival, arrival),
                                        style = MaterialTheme.typography.bodySmall
                                    )

                                    Text(
                                        stringResource(R.string.map_no_transfers),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                                    )

                                    Text(
                                        stringResource(R.string.map_route_details),
                                        fontWeight = FontWeight.SemiBold
                                    )

                                    Text(stringResource(R.string.map_step_enter, stationName(routeFrom, english)))
                                    Text(stringResource(R.string.map_step_board))
                                    Text(
                                        stringResource(
                                            R.string.map_step_towards,
                                            stationName(routeTo, english)
                                        )
                                    )
                                    Text(
                                        stringResource(
                                            R.string.map_step_exit,
                                            stationName(routeTo, english)
                                        )
                                    )

                                    routePath.forEachIndexed { index, station ->
                                        Text(
                                            "${index + 1}. ${stationName(station, english)}",
                                            style = MaterialTheme.typography.bodySmall
                                        )
                                    }

                                    TextButton(onClick = { shareRoute() }) {
                                        Icon(Icons.Default.Share, null)
                                        Text(stringResource(R.string.map_share))
                                    }
                                } else {
                                    Text(
                                        stringResource(R.string.map_same_station),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                                    )
                                }
                            } else {
                                Text(
                                    stringResource(R.string.map_select_second),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                                )
                            }

                            TextButton(onClick = onClearRoute) {
                                Text(stringResource(R.string.map_clear))
                            }
                        }
                    }
                }
            }
        }
    }

    if (showFutureLines) {
        AlertDialog(
            onDismissRequest = { showFutureLines = false },
            title = { Text(stringResource(R.string.map_future_lines)) },
            text = {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(MetroData.futureLines) { line ->
                        Card {
                            Row(Modifier.padding(12.dp)) {
                                Box(
                                    Modifier
                                        .size(12.dp)
                                        .background(line.color, CircleShape)
                                )
                                androidx.compose.foundation.layout.Spacer(
                                    Modifier.size(10.dp)
                                )
                                Column {
                                    Text(
                                        if (english) line.nameEn else line.nameRu,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        if (english) line.descriptionEn else line.descriptionRu,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.75f)
                                    )
                                    Text(
                                        if (english) line.stationsEn else line.stationsRu,
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showFutureLines = false }) {
                    Text(stringResource(R.string.map_close))
                }
            }
        )
    }
}

@Composable
private fun MapTab(
    title: String,
    selected: Boolean,
    modifier: Modifier,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier.clickable { onClick() },
        color = if (selected) Navy else MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(12.dp),
        border = if (selected) null else BorderStroke(1.dp, Color.LightGray)
    ) {
        Box(
            Modifier.padding(vertical = 12.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                title,
                color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

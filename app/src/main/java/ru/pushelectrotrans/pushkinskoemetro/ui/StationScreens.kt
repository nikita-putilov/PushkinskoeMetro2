package ru.pushelectrotrans.pushkinskoemetro.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTransformGestures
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Train
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import ru.pushelectrotrans.pushkinskoemetro.R
import ru.pushelectrotrans.pushkinskoemetro.model.MetroData
import ru.pushelectrotrans.pushkinskoemetro.model.Station
import ru.pushelectrotrans.pushkinskoemetro.model.stationName

@Composable
fun StationListScreen(
    english: Boolean,
    favorites: Set<String>,
    visited: Set<String>,
    onSelect: (Station) -> Unit
) {
    var query by remember { mutableStateOf("") }

    val filtered = MetroData.stations.filter { station ->
        val name = stationName(station, english)
        name.contains(query, ignoreCase = true)
    }

    Column(
        Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            stringResource(R.string.stations_title),
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )

        Text(
            stringResource(R.string.stations_subtitle),
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
        )

        Spacer(Modifier.height(12.dp))

        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            label = { Text(stringResource(R.string.stations_search)) },
            leadingIcon = {
                Icon(Icons.Default.Search, contentDescription = null)
            },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(12.dp))

        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            if (filtered.isEmpty()) {
                item {
                    Text(
                        stringResource(R.string.stations_empty),
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                }
            }

            items(filtered) { station ->
                Card(
                    Modifier
                        .fillMaxWidth()
                        .clickable { onSelect(station) },
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Row(
                        Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            Modifier
                                .size(12.dp)
                                .clip(CircleShape)
                                .background(MetroRed)
                        )

                        Spacer(Modifier.width(12.dp))

                        Column(Modifier.weight(1f)) {
                            Text(stationName(station, english), fontWeight = FontWeight.SemiBold)

                            val markers = buildList {
                                if (station.id in favorites) add("★")
                                if (station.id in visited) add("✓")
                            }
                            if (markers.isNotEmpty()) {
                                Text(
                                    markers.joinToString(" "),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                                )
                            }
                        }

                        Icon(
                            Icons.Default.ChevronRight,
                            null,
                            tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun StationDetailsScreen(
    station: Station,
    english: Boolean,
    isFavorite: Boolean,
    isVisited: Boolean,
    onBack: () -> Unit,
    onScheme: () -> Unit,
    onFavoriteToggle: () -> Unit,
    onVisitToggle: () -> Unit
) {
    BackHandler { onBack() }

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        TextButton(onClick = onBack) {
            Icon(Icons.Default.ArrowBack, null)
            Spacer(Modifier.width(6.dp))
            Text(stringResource(R.string.stations_back))
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                stationName(station, english),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f)
            )

            IconButton(onClick = onFavoriteToggle) {
                Icon(
                    Icons.Default.Star,
                    contentDescription = stringResource(
                        if (isFavorite) R.string.stations_favorite_remove
                        else R.string.stations_favorite_add
                    ),
                    tint = if (isFavorite) MetroRed else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                )
            }
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .size(12.dp)
                    .clip(CircleShape)
                    .background(MetroRed)
            )
            Spacer(Modifier.width(8.dp))
            Text(stringResource(R.string.stations_line))
        }

        val transfers = if (english) station.transfersEn else station.transfersRu
        if (transfers.isNotBlank()) {
            Text(
                transfers,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
            )
        }

        val fact = if (english) station.factEn else station.factRu
        if (fact.isNotBlank()) {
            Card(shape = RoundedCornerShape(16.dp)) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        stringResource(R.string.stations_fact),
                        fontWeight = FontWeight.Bold
                    )
                    Text(fact)
                }
            }
        }

        OutlinedButton(
            onClick = onVisitToggle,
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(
                Icons.Default.CheckCircle,
                contentDescription = null
            )
            Spacer(Modifier.width(8.dp))
            Text(
                stringResource(
                    if (isVisited) R.string.stations_visited
                    else R.string.stations_visit
                )
            )
        }

        Card(shape = RoundedCornerShape(16.dp)) {
            Column(
                Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    stringResource(R.string.stations_scheme_title),
                    fontWeight = FontWeight.Bold
                )

                Text(stringResource(R.string.stations_scheme_desc))

                Button(onClick = onScheme, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Default.Map, null)
                    Spacer(Modifier.width(8.dp))
                    Text(stringResource(R.string.stations_open_scheme))
                }
            }
        }
    }
}

@Composable
fun StationInfoDialog(
    station: Station,
    english: Boolean,
    isFavorite: Boolean,
    onDismiss: () -> Unit,
    onFrom: () -> Unit,
    onTo: () -> Unit,
    onScheme: () -> Unit,
    onFavoriteToggle: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(stationName(station, english), fontWeight = FontWeight.Bold)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier
                            .size(12.dp)
                            .clip(CircleShape)
                            .background(MetroRed)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(stringResource(R.string.stations_line))
                }

                val transfers = if (english) station.transfersEn else station.transfersRu
                if (transfers.isNotBlank()) {
                    Text(transfers)
                }

                val fact = if (english) station.factEn else station.factRu
                if (fact.isNotBlank()) {
                    Text(
                        fact,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                }

                HorizontalDivider()

                Text(
                    stringResource(R.string.stations_choose_action),
                    fontWeight = FontWeight.SemiBold
                )

                Button(onClick = onFrom, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Default.Train, null)
                    Spacer(Modifier.width(8.dp))
                    Text(stringResource(R.string.stations_from_here))
                }

                Button(onClick = onTo, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Default.Flag, null)
                    Spacer(Modifier.width(8.dp))
                    Text(stringResource(R.string.stations_to_here))
                }

                OutlinedButton(onClick = onScheme, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Default.Map, null)
                    Spacer(Modifier.width(8.dp))
                    Text(stringResource(R.string.stations_station_scheme))
                }

                TextButton(onClick = onFavoriteToggle) {
                    Icon(Icons.Default.Star, null)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        stringResource(
                            if (isFavorite) R.string.stations_favorite_remove
                            else R.string.stations_favorite_add
                        )
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.map_close))
            }
        }
    )
}

@Composable
fun StationSchemeViewer(
    station: Station,
    english: Boolean,
    darkTheme: Boolean,
    onDismiss: () -> Unit
) {
    var scale by remember { mutableFloatStateOf(1f) }
    var offsetX by remember { mutableFloatStateOf(0f) }
    var offsetY by remember { mutableFloatStateOf(0f) }

    val background = if (darkTheme) NightBackground else MaterialTheme.colorScheme.background

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Column(
            Modifier
                .fillMaxSize()
                .background(background)
        ) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onDismiss) {
                    Icon(
                        Icons.Default.ArrowBack,
                        contentDescription = stringResource(R.string.stations_back_button),
                        tint = if (darkTheme) androidx.compose.ui.graphics.Color.White else Navy
                    )
                }

                Text(
                    stationName(station, english),
                    modifier = Modifier.weight(1f),
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleMedium
                )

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

            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(onClick = {
                    scale = (scale / 1.25f).coerceAtLeast(1f)
                    if (scale == 1f) {
                        offsetX = 0f
                        offsetY = 0f
                    }
                }) {
                    Text("−")
                }

                Text("${(scale * 100).toInt()}%")

                TextButton(onClick = {
                    scale = (scale * 1.25f).coerceAtMost(6f)
                }) {
                    Text("+")
                }
            }

            Box(
                Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .clipToBounds()
                    .pointerInput(Unit) {
                        detectTransformGestures { _, pan, zoom, _ ->
                            val next = (scale * zoom).coerceIn(1f, 6f)
                            scale = next
                            if (next > 1f) {
                                offsetX += pan.x
                                offsetY += pan.y
                            } else {
                                offsetX = 0f
                                offsetY = 0f
                            }
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(station.schemeResource),
                    contentDescription = stringResource(R.string.stations_station_scheme),
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            scaleX = scale
                            scaleY = scale
                            translationX = offsetX
                            translationY = offsetY
                        },
                    contentScale = ContentScale.Fit
                )
            }
        }
    }
}

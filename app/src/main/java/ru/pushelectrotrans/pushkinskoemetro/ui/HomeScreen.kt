package ru.pushelectrotrans.pushkinskoemetro.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Route
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Train
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import ru.pushelectrotrans.pushkinskoemetro.R
import ru.pushelectrotrans.pushkinskoemetro.model.MetroData
import ru.pushelectrotrans.pushkinskoemetro.model.Station
import ru.pushelectrotrans.pushkinskoemetro.model.stationName

@Composable
fun HomeScreen(
    english: Boolean,
    routeFrom: Station?,
    routeTo: Station?,
    favorites: Set<String>,
    visited: Set<String>,
    updateVersion: String?,
    onOpenSettings: () -> Unit,
    onOpenMap: () -> Unit,
    onOpenStations: () -> Unit,
    onOpenFuture: () -> Unit,
    onBuildRoute: (Station?, Station?) -> Unit
) {
    var from by remember(routeFrom) { mutableStateOf(routeFrom) }
    var to by remember(routeTo) { mutableStateOf(routeTo) }

    val favoriteStations = MetroData.stations.filter { it.id in favorites }
    val stationIds = MetroData.stations.map { it.id }
    val visitedCount = visited.count { it in stationIds }
    val progress = if (stationIds.isEmpty()) {
        0f
    } else {
        visitedCount / stationIds.size.toFloat()
    }

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        if (updateVersion != null) {
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = androidx.compose.ui.graphics.Color(0xFFE8F5E9)
                ),
                shape = RoundedCornerShape(16.dp)
            ) {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        stringResource(R.string.home_update_badge, updateVersion),
                        modifier = Modifier.weight(1f),
                        fontWeight = FontWeight.SemiBold,
                        color = androidx.compose.ui.graphics.Color(0xFF1B5E20)
                    )
                    TextButton(onClick = onOpenSettings) {
                        Text(stringResource(R.string.settings_updates))
                    }
                }
            }
        }

        Card(
            colors = CardDefaults.cardColors(containerColor = Navy),
            shape = RoundedCornerShape(22.dp)
        ) {
            Column(
                Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    stringResource(R.string.home_eyebrow),
                    color = androidx.compose.ui.graphics.Color(0xFFBBD3EC),
                    style = MaterialTheme.typography.labelMedium
                )

                Text(
                    stringResource(R.string.home_title),
                    color = androidx.compose.ui.graphics.Color.White,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    stringResource(R.string.home_subtitle, MetroData.stations.size),
                    color = androidx.compose.ui.graphics.Color.White.copy(alpha = .85f)
                )

                Button(
                    onClick = onOpenMap,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = androidx.compose.ui.graphics.Color.White,
                        contentColor = Navy
                    )
                ) {
                    Icon(Icons.Default.Map, null)
                    Spacer(Modifier.width(8.dp))
                    Text(stringResource(R.string.home_open_map))
                }
            }
        }

        Text(
            stringResource(R.string.home_quick_access),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            QuickTile(
                title = stringResource(R.string.home_stations),
                icon = Icons.Default.Train,
                modifier = Modifier.weight(1f),
                onClick = onOpenStations
            )

            QuickTile(
                title = stringResource(R.string.home_metro_map),
                icon = Icons.Default.Route,
                modifier = Modifier.weight(1f),
                onClick = onOpenMap
            )
        }

        Card(shape = RoundedCornerShape(18.dp)) {
            Column(
                Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    stringResource(R.string.home_planner),
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleMedium
                )

                StationPicker(
                    label = stringResource(R.string.home_from),
                    station = from,
                    english = english,
                    onSelect = { from = it }
                )

                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center
                ) {
                    IconButton(
                        onClick = {
                            val previous = from
                            from = to
                            to = previous
                        }
                    ) {
                        Icon(
                            Icons.Default.SwapHoriz,
                            contentDescription = stringResource(R.string.home_swap)
                        )
                    }
                }

                StationPicker(
                    label = stringResource(R.string.home_to),
                    station = to,
                    english = english,
                    onSelect = { to = it }
                )

                Button(
                    onClick = { onBuildRoute(from, to) },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = from != null && to != null && from != to
                ) {
                    Icon(Icons.Default.Route, null)
                    Spacer(Modifier.width(8.dp))
                    Text(stringResource(R.string.home_build_route))
                }
            }
        }

        Card(shape = RoundedCornerShape(18.dp)) {
            Column(
                Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    stringResource(R.string.home_favorites),
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleMedium
                )

                if (favoriteStations.isEmpty()) {
                    Text(
                        stringResource(R.string.home_no_favorites),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                } else {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(favoriteStations) { station ->
                            Button(onClick = onOpenStations) {
                                Icon(
                                    Icons.Default.Star,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(stationName(station, english))
                            }
                        }
                    }
                }
            }
        }

        Card(shape = RoundedCornerShape(18.dp)) {
            Column(
                Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    stringResource(R.string.home_progress),
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleMedium
                )

                Text(
                    stringResource(
                        R.string.home_progress_format,
                        visitedCount,
                        stationIds.size
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )

                LinearProgressIndicator(
                    progress = progress,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        Card(shape = RoundedCornerShape(18.dp)) {
            Column(
                Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(MetroRed)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        stringResource(R.string.stations_line),
                        fontWeight = FontWeight.Bold
                    )
                }

                Text(
                    MetroData.stations.joinToString(" → ") {
                        stationName(it, english)
                    }
                )

                Text(
                    stringResource(R.string.home_line_note),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )
            }
        }

        Card(shape = RoundedCornerShape(18.dp)) {
            Column(
                Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    stringResource(R.string.home_future_card),
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleMedium
                )

                Button(onClick = onOpenFuture, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Default.Map, null)
                    Spacer(Modifier.width(8.dp))
                    Text(stringResource(R.string.home_future_action))
                }
            }
        }
    }
}

@Composable
private fun QuickTile(
    title: String,
    icon: ImageVector,
    modifier: Modifier,
    onClick: () -> Unit
) {
    Card(
        modifier.clickable { onClick() },
        shape = RoundedCornerShape(18.dp)
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(icon, null, tint = MetroRed, modifier = Modifier.size(28.dp))
            Text(title, fontWeight = FontWeight.SemiBold)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun StationPicker(
    label: String,
    station: Station?,
    english: Boolean,
    onSelect: (Station?) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = it }
    ) {
        OutlinedTextField(
            value = station?.let { stationName(it, english) } ?: "",
            onValueChange = {},
            readOnly = true,
            singleLine = true,
            label = { Text(label) },
            trailingIcon = {
                ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded)
            },
            modifier = Modifier
                .menuAnchor()
                .fillMaxWidth()
        )

        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            DropdownMenuItem(
                text = { Text("—") },
                onClick = {
                    onSelect(null)
                    expanded = false
                }
            )
            MetroData.stations.forEach { item ->
                DropdownMenuItem(
                    text = { Text(stationName(item, english)) },
                    onClick = {
                        onSelect(item)
                        expanded = false
                    }
                )
            }
        }
    }
}

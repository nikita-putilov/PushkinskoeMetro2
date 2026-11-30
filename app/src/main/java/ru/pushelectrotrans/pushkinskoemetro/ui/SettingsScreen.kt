package ru.pushelectrotrans.pushkinskoemetro.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import ru.pushelectrotrans.pushkinskoemetro.BuildConfig
import ru.pushelectrotrans.pushkinskoemetro.R
import ru.pushelectrotrans.pushkinskoemetro.model.ThemeMode
import ru.pushelectrotrans.pushkinskoemetro.update.UpdateCheckResult
import ru.pushelectrotrans.pushkinskoemetro.update.UpdateInfo
import ru.pushelectrotrans.pushkinskoemetro.update.UpdateManager

private sealed class UpdateUiState {
    object Idle : UpdateUiState()
    object Checking : UpdateUiState()
    data class Available(val info: UpdateInfo) : UpdateUiState()
    object UpToDate : UpdateUiState()
    data class Downloading(val percent: Int) : UpdateUiState()
    data class Error(val reason: String) : UpdateUiState()
}

@Composable
fun SettingsScreen(
    english: Boolean,
    themeMode: ThemeMode,
    onLanguage: (Boolean) -> Unit,
    onTheme: (ThemeMode) -> Unit
) {
    val context = LocalContext.current
    val manager = remember(context) { UpdateManager(context) }
    val scope = rememberCoroutineScope()

    var updateState by remember { mutableStateOf<UpdateUiState>(UpdateUiState.Idle) }

    fun checkUpdates() {
        updateState = UpdateUiState.Checking
        scope.launch {
            updateState = when (val result = manager.check()) {
                is UpdateCheckResult.Available -> UpdateUiState.Available(result.info)
                UpdateCheckResult.UpToDate -> UpdateUiState.UpToDate
                is UpdateCheckResult.Error -> UpdateUiState.Error(result.reason)
            }
        }
    }

    fun downloadAndInstall(info: UpdateInfo) {
        if (!manager.canInstallApk()) return
        updateState = UpdateUiState.Downloading(0)
        scope.launch {
            val file = manager.download(info.downloadUrl) { percent ->
                updateState = UpdateUiState.Downloading(percent)
            }
            if (file != null) {
                manager.install(file)
            } else {
                updateState = UpdateUiState.Error(UpdateManager.REASON_DOWNLOAD_FAILED)
            }
        }
    }

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            stringResource(R.string.settings_title),
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )

        Card(shape = RoundedCornerShape(16.dp)) {
            Column(
                Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    stringResource(R.string.settings_language),
                    fontWeight = FontWeight.Bold
                )

                Row(
                    Modifier
                        .fillMaxWidth()
                        .selectable(
                            selected = !english,
                            role = Role.RadioButton,
                            onClick = { onLanguage(false) }
                        )
                        .padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(stringResource(R.string.settings_russian))
                        Text(
                            stringResource(R.string.settings_default_language),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                        )
                    }
                    RadioButton(selected = !english, onClick = null)
                }

                HorizontalDivider()

                Row(
                    Modifier
                        .fillMaxWidth()
                        .selectable(
                            selected = english,
                            role = Role.RadioButton,
                            onClick = { onLanguage(true) }
                        )
                        .padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(stringResource(R.string.settings_english), Modifier.weight(1f))
                    RadioButton(selected = english, onClick = null)
                }
            }
        }

        Card(shape = RoundedCornerShape(16.dp)) {
            Column(
                Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    stringResource(R.string.settings_appearance),
                    fontWeight = FontWeight.Bold
                )

                ThemeOption(
                    title = stringResource(R.string.settings_system),
                    description = stringResource(R.string.settings_system_desc),
                    selected = themeMode == ThemeMode.SYSTEM,
                    onClick = { onTheme(ThemeMode.SYSTEM) }
                )
                HorizontalDivider()
                ThemeOption(
                    title = stringResource(R.string.settings_light),
                    description = stringResource(R.string.settings_light_desc),
                    selected = themeMode == ThemeMode.LIGHT,
                    onClick = { onTheme(ThemeMode.LIGHT) }
                )
                HorizontalDivider()
                ThemeOption(
                    title = stringResource(R.string.settings_dark),
                    description = stringResource(R.string.settings_dark_desc),
                    selected = themeMode == ThemeMode.DARK,
                    onClick = { onTheme(ThemeMode.DARK) }
                )
            }
        }

        Card(shape = RoundedCornerShape(16.dp)) {
            Column(
                Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    stringResource(R.string.settings_updates),
                    fontWeight = FontWeight.Bold
                )

                Text(
                    stringResource(
                        R.string.settings_current_version,
                        BuildConfig.VERSION_NAME
                    )
                )

                Button(
                    onClick = { checkUpdates() },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = updateState !is UpdateUiState.Checking &&
                        updateState !is UpdateUiState.Downloading
                ) {
                    Icon(Icons.Default.Refresh, null)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        stringResource(
                            if (updateState is UpdateUiState.Checking) {
                                R.string.settings_checking
                            } else {
                                R.string.settings_check_updates
                            }
                        )
                    )
                }

                when (val state = updateState) {
                    UpdateUiState.Idle -> Unit

                    UpdateUiState.Checking -> Unit

                    UpdateUiState.UpToDate -> {
                        Text(stringResource(R.string.settings_up_to_date))
                    }

                    is UpdateUiState.Available -> {
                        Text(
                            stringResource(R.string.settings_update_available, state.info.versionName),
                            fontWeight = FontWeight.SemiBold,
                            color = MetroRed
                        )
                        Text(
                            stringResource(R.string.settings_notes, state.info.notes.take(300)),
                            style = MaterialTheme.typography.bodySmall
                        )

                        if (!manager.canInstallApk()) {
                            Text(
                                stringResource(R.string.settings_install_permission),
                                style = MaterialTheme.typography.bodySmall
                            )
                            TextButton(onClick = { manager.openInstallSettings() }) {
                                Text(stringResource(R.string.settings_allow_install))
                            }
                        }

                        Button(
                            onClick = { downloadAndInstall(state.info) },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.Download, null)
                            Spacer(Modifier.width(8.dp))
                            Text(stringResource(R.string.settings_download_install))
                        }

                        Text(
                            stringResource(R.string.settings_update_hint),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                        )
                    }

                    is UpdateUiState.Downloading -> {
                        Text(stringResource(R.string.settings_downloading, state.percent))
                        LinearProgressIndicator(
                            progress = state.percent / 100f,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    is UpdateUiState.Error -> {
                        val message = if (state.reason == UpdateManager.REASON_NO_RELEASE) {
                            stringResource(R.string.settings_release_missing)
                        } else {
                            stringResource(R.string.settings_update_error, state.reason)
                        }
                        Text(
                            message,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
        }

        Card(shape = RoundedCornerShape(16.dp)) {
            Column(
                Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Text(
                    stringResource(R.string.settings_about),
                    fontWeight = FontWeight.Bold
                )
                Text(
                    stringResource(
                        R.string.version_format,
                        BuildConfig.VERSION_NAME
                    )
                )
                Text(
                    stringResource(R.string.organization),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )
                Spacer(Modifier.height(2.dp))
            }
        }
    }
}

@Composable
private fun ThemeOption(
    title: String,
    description: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Row(
        Modifier
            .fillMaxWidth()
            .selectable(
                selected = selected,
                role = Role.RadioButton,
                onClick = onClick
            )
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, fontWeight = FontWeight.SemiBold)
            Text(
                description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
            )
        }
        RadioButton(selected = selected, onClick = null)
    }
}

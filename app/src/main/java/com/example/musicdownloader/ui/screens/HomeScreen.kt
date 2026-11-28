package com.example.musicdownloader.ui.screens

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.musicdownloader.R
import com.example.musicdownloader.domain.model.AudioFormat
import com.example.musicdownloader.domain.model.DownloadState
import com.example.musicdownloader.domain.usecase.ValidationResult
import com.example.musicdownloader.ui.theme.CustomColors
import com.example.musicdownloader.viewmodel.HomeViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    modifier: Modifier = Modifier,
    viewModel: HomeViewModel = viewModel(),
) {
    val context = LocalContext.current
    val urlInput = viewModel.urlInput.collectAsStateWithLifecycle()
    val validationResult = viewModel.validationResult.collectAsStateWithLifecycle()
    val downloadState = viewModel.downloadState.collectAsStateWithLifecycle()
    val selectedFormat = viewModel.selectedFormat.collectAsStateWithLifecycle()
    val availableFormats = viewModel.availableFormats.collectAsStateWithLifecycle()
    val videoTitle = viewModel.videoTitle.collectAsStateWithLifecycle()
    val videoThumbnail = viewModel.videoThumbnail.collectAsStateWithLifecycle()
    val isPlatformUrl = viewModel.isPlatformUrl.collectAsStateWithLifecycle()
    val scrollState = rememberScrollState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // Title
        Text(
            text = stringResource(R.string.home_title),
            fontSize = 32.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
        )

        // Subtitle
        Text(
            text = stringResource(R.string.home_subtitle),
            fontSize = 20.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )

        // Instruction
        Text(
            text = stringResource(R.string.home_instruction),
            fontSize = 16.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )

        // URL Input Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                TextField(
                    value = urlInput.value,
                    onValueChange = { newText -> viewModel.onUrlChanged(newText) },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text(stringResource(R.string.home_url_hint)) },
                    placeholder = { Text(stringResource(R.string.home_url_hint)) },
                    singleLine = false,
                    maxLines = 3,
                    enabled = downloadState.value !is DownloadState.Downloading &&
                        downloadState.value !is DownloadState.Resolving &&
                        downloadState.value !is DownloadState.Processing &&
                        downloadState.value !is DownloadState.FetchingMetadata,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Text,
                        imeAction = ImeAction.Done,
                    ),
                    keyboardActions = KeyboardActions(onDone = { viewModel.onStartDownload(context) }),
                    visualTransformation = VisualTransformation.None,
                )

                // Validation message
                validationResult.value?.let { result ->
                    when (result) {
                        is ValidationResult.Valid -> {
                            Text(
                                text = stringResource(R.string.home_validation_valid),
                                color = CustomColors.SuccessGreen,
                                fontSize = 14.sp,
                            )
                        }
                        is ValidationResult.Invalid -> {
                            Text(
                                text = result.message,
                                color = CustomColors.ErrorRed,
                                fontSize = 14.sp,
                            )
                        }
                    }
                }

                // Helper text
                Text(
                    text = stringResource(R.string.home_helper_text),
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                )
            }
        }

        // Video Metadata Card (for platform URLs)
        if (isPlatformUrl.value && videoTitle.value.isNotBlank()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text(
                        text = videoTitle.value,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (videoThumbnail.value != null) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(120.dp)
                                .background(MaterialTheme.colorScheme.surfaceVariant),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = "🎵",
                                fontSize = 48.sp,
                            )
                        }
                    }

                    // Format Selection
                    if (availableFormats.value.isNotEmpty()) {
                        Text(
                            text = stringResource(R.string.home_select_format),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Column(
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            availableFormats.value.forEach { format ->
                                FormatOptionRow(
                                    format = format,
                                    isSelected = selectedFormat.value == format,
                                    onClick = { viewModel.onFormatSelected(format) },
                                )
                            }
                        }
                    }
                }
            }
        }

        // Action Buttons or Download Progress Card
        when (val state = downloadState.value) {
            is DownloadState.Idle -> {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Button(
                        onClick = { viewModel.onStartDownload(context) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp),
                        shape = RoundedCornerShape(16.dp),
                        enabled = urlInput.value.isNotBlank(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary,
                            disabledContainerColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f),
                            disabledContentColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f),
                        ),
                    ) {
                        Text(
                            text = stringResource(R.string.home_action_download),
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Medium,
                        )
                    }

                    OutlinedButton(
                        onClick = { viewModel.onCheckLink() },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        shape = RoundedCornerShape(16.dp),
                    ) {
                        Text(
                            text = stringResource(R.string.home_action_check_link),
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Medium,
                        )
                    }
                }
            }

            is DownloadState.Resolving -> {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        CircularProgressIndicator()
                        Text(
                            text = stringResource(R.string.home_status_resolving),
                            fontSize = 16.sp,
                        )
                        OutlinedButton(onClick = { viewModel.onCancelDownload() }) {
                            Text(stringResource(R.string.home_action_cancel))
                        }
                    }
                }
            }

            is DownloadState.FetchingMetadata -> {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        CircularProgressIndicator()
                        Text(
                            text = stringResource(R.string.home_status_fetching_metadata),
                            fontSize = 16.sp,
                        )
                        OutlinedButton(onClick = { viewModel.onCancelDownload() }) {
                            Text(stringResource(R.string.home_action_cancel))
                        }
                    }
                }
            }

            is DownloadState.MetadataFetched -> {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Text(
                            text = stringResource(R.string.home_metadata_ready),
                            fontSize = 16.sp,
                        )
                    }
                }
            }

            is DownloadState.Downloading -> {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        if (state.totalBytes != null && state.totalBytes > 0) {
                            val progress = state.bytesRead.toFloat() / state.totalBytes.toFloat()
                            LinearProgressIndicator(
                                progress = { progress },
                                modifier = Modifier.fillMaxWidth(),
                            )
                            val percent = (progress * 100).toInt()
                            val progressStr = stringResource(
                                R.string.home_download_progress_known,
                                formatBytes(state.bytesRead),
                                formatBytes(state.totalBytes),
                            )
                            Text(
                                text = "$progressStr ($percent%)",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium,
                            )
                        } else {
                            LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                            Text(
                                text = stringResource(
                                    R.string.home_download_progress_unknown,
                                    formatBytes(state.bytesRead),
                                ),
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium,
                            )
                        }

                        OutlinedButton(onClick = { viewModel.onCancelDownload() }) {
                            Text(stringResource(R.string.home_action_cancel))
                        }
                    }
                }
            }

            is DownloadState.Processing -> {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        CircularProgressIndicator()
                        Text(
                            text = stringResource(R.string.home_status_processing),
                            fontSize = 16.sp,
                        )
                    }
                }
            }

            is DownloadState.Completed -> {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = CustomColors.SuccessGreen.copy(alpha = 0.15f),
                    ),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Text(
                            text = stringResource(R.string.home_status_completed),
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = CustomColors.SuccessGreen,
                            textAlign = TextAlign.Center,
                        )
                        Button(
                            onClick = { viewModel.onResetDownload() },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                        ) {
                            Text(stringResource(R.string.home_action_download_another))
                        }
                    }
                }
            }

            is DownloadState.Failed -> {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = CustomColors.ErrorRed.copy(alpha = 0.15f),
                    ),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Text(
                            text = state.message,
                            fontSize = 14.sp,
                            color = CustomColors.ErrorRed,
                            textAlign = TextAlign.Center,
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            if (state.canRetry) {
                                Button(
                                    onClick = { viewModel.onStartDownload(context) },
                                    modifier = Modifier.weight(1f),
                                ) {
                                    Text(stringResource(R.string.home_action_retry))
                                }
                            }
                            OutlinedButton(
                                onClick = { viewModel.onResetDownload() },
                                modifier = Modifier.weight(1f),
                            ) {
                                Text(stringResource(R.string.home_action_cancel))
                            }
                        }
                    }
                }
            }

            is DownloadState.Cancelled -> {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Text(
                            text = stringResource(R.string.home_status_cancelled),
                            fontSize = 16.sp,
                        )
                        Button(onClick = { viewModel.onResetDownload() }) {
                            Text(stringResource(R.string.home_action_download_another))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FormatOptionRow(
    format: AudioFormat,
    isSelected: Boolean,
    onClick: () -> Unit,
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isSelected) 4.dp else 1.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
            contentColor = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
        ),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            RadioButton(
                selected = isSelected,
                onClick = onClick,
            )
            Spacer(modifier = Modifier.width(16.dp))
            Text(
                text = format.toString(),
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium,
            )
        }
    }
}

private fun formatBytes(bytes: Long): String {
    if (bytes <= 0) return "0 B"
    if (bytes < 1024) return "$bytes B"
    val exp = (Math.log(bytes.toDouble()) / Math.log(1024.0)).toInt()
    val pre = "KMGTPE"[exp - 1]
    return String.format(java.util.Locale.US, "%.1f %cB", bytes / Math.pow(1024.0, exp.toDouble()), pre)
}

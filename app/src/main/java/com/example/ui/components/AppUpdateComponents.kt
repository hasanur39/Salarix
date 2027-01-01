package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.InstallMobile
import androidx.compose.material.icons.rounded.OpenInBrowser
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.SystemUpdateAlt
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.BuildConfig
import com.example.data.update.ApkDownloadError
import com.example.data.update.ApkDownloadState
import com.example.data.update.GitHubReleaseInfo
import com.example.data.update.UpdateCheckStatus
import com.example.data.update.UpdateErrorReason
import com.example.domain.FinanceCalculator
import com.example.ui.strings.AppStrings
import com.example.ui.theme.LocalFinanceColors
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private fun formatLastChecked(lastCheckedMs: Long, strings: AppStrings): String {
    if (lastCheckedMs <= 0L) return strings.lastCheckedNever
    val elapsedMs = System.currentTimeMillis() - lastCheckedMs
    if (elapsedMs in 0L..60_000L) return strings.lastCheckedJustNow
    val locale = if (strings.isBengali) Locale("bn", "BD") else Locale.US
    val formatted = SimpleDateFormat("dd MMM, hh:mm a", locale).format(Date(lastCheckedMs))
    return if (strings.isBengali) FinanceCalculator.toBanglaDigits(formatted) else formatted
}

private fun formatMb(bytes: Long, isBengali: Boolean): String {
    val mb = bytes.toDouble() / (1024.0 * 1024.0)
    val text = String.format(Locale.US, "%.1f", mb)
    return if (isBengali) "${FinanceCalculator.toBanglaDigits(text)} MB" else "$text MB"
}

@Composable
private fun ApkDownloadErrorText(reason: ApkDownloadError, strings: AppStrings): String =
    when (reason) {
        ApkDownloadError.INVALID_APK -> strings.updateInvalidApkMsg
        ApkDownloadError.PACKAGE_MISMATCH -> strings.updatePackageMismatchMsg
        ApkDownloadError.NOT_DIRECT_APK -> strings.updateNotDirectApkMsg
        ApkDownloadError.INSTALLER_ERROR -> strings.updateInstallerErrorMsg
        ApkDownloadError.INVALID_URL,
        ApkDownloadError.TOO_LARGE,
        ApkDownloadError.NETWORK -> strings.updateDownloadFailedMsg
    }

@Composable
private fun UpdateDownloadActionBlock(
    release: GitHubReleaseInfo,
    downloadState: ApkDownloadState,
    strings: AppStrings,
    onStartDownload: (GitHubReleaseInfo) -> Unit,
    onCancelDownload: () -> Unit,
    onInstallReady: () -> Unit,
    onOpenBrowser: (String) -> Unit,
    primaryButtonTag: String
) {
    val ext = LocalFinanceColors.current
    val matchesThisRelease = when (downloadState) {
        is ApkDownloadState.Idle -> false
        is ApkDownloadState.Downloading -> downloadState.tagName == release.tagName
        is ApkDownloadState.ReadyToInstall -> downloadState.tagName == release.tagName
        is ApkDownloadState.NeedsInstallPermission -> downloadState.tagName == release.tagName
        is ApkDownloadState.Failed -> downloadState.tagName == release.tagName
    }
    val effectiveState = if (matchesThisRelease) downloadState else ApkDownloadState.Idle

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        when (effectiveState) {
            is ApkDownloadState.Idle -> {
                SilkGradientButton(
                    text = strings.updateNow,
                    icon = Icons.Rounded.Download,
                    onClick = { onStartDownload(release) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag(primaryButtonTag)
                )
            }

            is ApkDownloadState.Downloading -> {
                val pct = effectiveState.progress?.let { (it * 100f).toInt().coerceIn(0, 100) }
                Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = strings.downloadingUpdate,
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        val sizeText = if (effectiveState.totalBytes > 0L) {
                            "${formatMb(effectiveState.downloadedBytes, strings.isBengali)} / ${formatMb(effectiveState.totalBytes, strings.isBengali)}"
                        } else {
                            formatMb(effectiveState.downloadedBytes, strings.isBengali)
                        }
                        Text(
                            text = if (pct != null) {
                                val pctText = if (strings.isBengali) FinanceCalculator.toBanglaDigits("$pct%") else "$pct%"
                                "$pctText · $sizeText"
                            } else {
                                sizeText
                            },
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                            color = ext.mutedText
                        )
                    }
                    if (effectiveState.progress != null) {
                        LinearProgressIndicator(
                            progress = { effectiveState.progress ?: 0f },
                            color = MaterialTheme.colorScheme.primary,
                            trackColor = ext.border.copy(alpha = 0.6f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(999.dp))
                        )
                    } else {
                        LinearProgressIndicator(
                            color = MaterialTheme.colorScheme.primary,
                            trackColor = ext.border.copy(alpha = 0.6f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(999.dp))
                        )
                    }
                    CompactActionButton(
                        text = strings.cancelDownload,
                        icon = Icons.Rounded.Close,
                        onClick = onCancelDownload,
                        containerColor = ext.glassInputBg,
                        contentColor = ext.negative,
                        borderColor = ext.negative.copy(alpha = 0.35f),
                        visualHeight = 30.dp,
                        fillWidth = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("cancel_update_download_button")
                    )
                }
            }

            is ApkDownloadState.ReadyToInstall -> {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = ext.positive,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = strings.updateReadyToInstallMsg,
                        style = MaterialTheme.typography.bodySmall,
                        color = ext.positive,
                        fontWeight = FontWeight.Medium
                    )
                }
                SilkGradientButton(
                    text = strings.installUpdateNow,
                    icon = Icons.Rounded.InstallMobile,
                    onClick = onInstallReady,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("install_ready_apk_button")
                )
            }

            is ApkDownloadState.NeedsInstallPermission -> {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Security,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = strings.installPermissionHint,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                SilkGradientButton(
                    text = strings.allowInstallPermission,
                    icon = Icons.Rounded.Security,
                    onClick = onInstallReady,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("allow_install_permission_button")
                )
            }

            is ApkDownloadState.Failed -> {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Warning,
                        contentDescription = null,
                        tint = ext.negative,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = ApkDownloadErrorText(effectiveState.reason, strings),
                        style = MaterialTheme.typography.bodySmall,
                        color = ext.negative
                    )
                }
                CompactActionButton(
                    text = strings.retryDownload,
                    icon = Icons.Rounded.Refresh,
                    onClick = { onStartDownload(release) },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    visualHeight = 32.dp,
                    fillWidth = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("retry_update_download_button")
                )
            }
        }

        if (release.releasePageUrl.isNotBlank()) {
            CompactActionButton(
                text = strings.openReleasePage,
                icon = Icons.Rounded.OpenInBrowser,
                onClick = { onOpenBrowser(release.releasePageUrl) },
                containerColor = ext.glassInputBg,
                contentColor = MaterialTheme.colorScheme.primary,
                borderColor = ext.border,
                visualHeight = 30.dp,
                fillWidth = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("open_release_browser_button")
            )
        }
    }
}

@Composable
fun AppUpdateDialog(
    savedRepo: String,
    lastCheckedMs: Long,
    updateStatus: UpdateCheckStatus,
    downloadState: ApkDownloadState,
    strings: AppStrings,
    onSaveAndCheck: (String) -> Unit,
    onStartDownload: (GitHubReleaseInfo) -> Unit,
    onCancelDownload: () -> Unit,
    onInstallReady: () -> Unit,
    onOpenBrowserUrl: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val ext = LocalFinanceColors.current
    var repoInput by remember(savedRepo) { mutableStateOf(savedRepo) }
    val statusBoxShape = RoundedCornerShape(16.dp)
    val repoModified = repoInput.trim() != savedRepo.trim()

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(24.dp),
        containerColor = ext.glassDialogBg,
        tonalElevation = 0.dp,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.SystemUpdateAlt,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(strings.appUpdates)
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = strings.installedVersionLabel(BuildConfig.VERSION_NAME),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = strings.autoCheckScheduleNote(formatLastChecked(lastCheckedMs, strings)),
                        style = MaterialTheme.typography.labelSmall,
                        color = ext.mutedText
                    )
                }

                Text(
                    text = strings.githubRepoLabel,
                    style = MaterialTheme.typography.bodySmall,
                    color = ext.mutedText
                )

                GlassTextField(
                    value = repoInput,
                    onValueChange = { repoInput = it },
                    placeholder = strings.githubRepoHint,
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("github_repo_input")
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .softRoundedShadow(16.dp, ext.glassShadowSpot, 4.dp, if (ext.isDark) 0.20f else 0.06f, 2.dp)
                        .clip(statusBoxShape)
                        .background(softInnerGlassBrush(ext.isDark))
                        .border(0.9.dp, softGlassRimBrush(ext.isDark), statusBoxShape)
                        .padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    when (updateStatus) {
                        is UpdateCheckStatus.Idle,
                        is UpdateCheckStatus.NeedsRepoSetup -> {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.Info,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = strings.needsRepoSetupMsg,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ext.mutedText
                                )
                            }
                        }

                        is UpdateCheckStatus.Checking -> {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    strokeWidth = 2.dp,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = strings.checkingUpdates,
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }

                        is UpdateCheckStatus.UpToDate -> {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = null,
                                    tint = ext.positive,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = strings.upToDateMsg,
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = ext.positive
                                )
                            }
                        }

                        is UpdateCheckStatus.UpdateAvailable -> {
                            Text(
                                text = strings.updateAvailableMsg(
                                    newVer = updateStatus.release.tagName,
                                    curVer = "v${updateStatus.currentVersion}"
                                ),
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            if (updateStatus.release.releaseNotes.isNotBlank()) {
                                Text(
                                    text = updateStatus.release.releaseNotes,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ext.mutedText,
                                    maxLines = 4,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            UpdateDownloadActionBlock(
                                release = updateStatus.release,
                                downloadState = downloadState,
                                strings = strings,
                                onStartDownload = onStartDownload,
                                onCancelDownload = onCancelDownload,
                                onInstallReady = onInstallReady,
                                onOpenBrowser = onOpenBrowserUrl,
                                primaryButtonTag = "dialog_update_now_button"
                            )
                        }

                        is UpdateCheckStatus.Error -> {
                            val errMsg = when (updateStatus.reason) {
                                UpdateErrorReason.INVALID_REPO -> strings.updateInvalidRepoMsg
                                UpdateErrorReason.NOT_FOUND -> strings.updateNotFoundMsg
                                UpdateErrorReason.NETWORK -> strings.updateNetworkErrorMsg
                                UpdateErrorReason.RATE_LIMITED -> strings.updateRateLimitMsg
                                UpdateErrorReason.UNKNOWN -> strings.updateNetworkErrorMsg
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.Warning,
                                    contentDescription = null,
                                    tint = ext.negative,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = errMsg,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ext.negative
                                )
                            }
                        }
                    }
                }

                Text(
                    text = strings.updateKeepDataNote,
                    style = MaterialTheme.typography.bodySmall,
                    color = ext.mutedText
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSaveAndCheck(repoInput.trim()) },
                enabled = updateStatus !is UpdateCheckStatus.Checking && downloadState !is ApkDownloadState.Downloading,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ),
                shape = RoundedCornerShape(999.dp),
                modifier = Modifier.testTag("check_update_button")
            ) {
                Text(if (repoModified) strings.saveAndCheck else strings.checkNow)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(strings.done)
            }
        }
    )
}

@Composable
fun UpdateAvailablePromptDialog(
    currentVersion: String,
    release: GitHubReleaseInfo,
    downloadState: ApkDownloadState,
    strings: AppStrings,
    onStartDownload: (GitHubReleaseInfo) -> Unit,
    onCancelDownload: () -> Unit,
    onInstallReady: () -> Unit,
    onUpdatePageOpen: (String) -> Unit,
    onSkipVersion: () -> Unit,
    onLater: () -> Unit
) {
    val ext = LocalFinanceColors.current
    val noteShape = RoundedCornerShape(12.dp)
    val isDownloading = downloadState is ApkDownloadState.Downloading

    AlertDialog(
        onDismissRequest = { if (!isDownloading) onLater() },
        shape = RoundedCornerShape(24.dp),
        containerColor = ext.glassDialogBg,
        tonalElevation = 0.dp,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(ext.positiveContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SystemUpdateAlt,
                        contentDescription = null,
                        tint = ext.positive,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Text(strings.updateAvailableTitle)
            }
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = strings.updateAvailableMsg(release.tagName, "v$currentVersion"),
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium
                )
                if (release.releaseNotes.isNotBlank()) {
                    Text(
                        text = release.releaseNotes,
                        style = MaterialTheme.typography.bodySmall,
                        color = ext.mutedText,
                        maxLines = 4,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(noteShape)
                            .background(softInnerGlassBrush(ext.isDark))
                            .border(0.8.dp, softGlassRimBrush(ext.isDark), noteShape)
                            .padding(9.dp)
                    )
                }
                UpdateDownloadActionBlock(
                    release = release,
                    downloadState = downloadState,
                    strings = strings,
                    onStartDownload = onStartDownload,
                    onCancelDownload = onCancelDownload,
                    onInstallReady = onInstallReady,
                    onOpenBrowser = onUpdatePageOpen,
                    primaryButtonTag = "update_now_button"
                )
                Text(
                    text = strings.updateKeepDataNote,
                    style = MaterialTheme.typography.bodySmall,
                    color = ext.mutedText
                )
            }
        },
        confirmButton = {
            if (!isDownloading) {
                TextButton(onClick = onLater) {
                    Text(strings.updateLater)
                }
            }
        },
        dismissButton = {
            if (!isDownloading) {
                TextButton(onClick = onSkipVersion) {
                    Text(strings.skipThisVersion)
                }
            }
        }
    )
}

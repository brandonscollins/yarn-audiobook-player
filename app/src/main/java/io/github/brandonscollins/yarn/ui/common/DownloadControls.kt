package io.github.brandonscollins.yarn.ui.common

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.github.brandonscollins.yarn.data.download.DownloadState

/**
 * The one download entry in an overflow menu — Download, Cancel with the live percent, Retry after
 * a failure, or Remove, whichever [state] calls for. Callers close the menu in their own handlers.
 */
@Composable
fun DownloadMenuItem(
    state: DownloadState,
    onDownload: () -> Unit,
    onCancel: () -> Unit,
    onRemove: () -> Unit,
) {
    when {
        state.downloading ->
            DropdownMenuItem(
                text = { Text("Cancel download (${state.percent}%)") },
                onClick = onCancel,
            )
        state.downloaded ->
            DropdownMenuItem(text = { Text("Remove download") }, onClick = onRemove)
        state.error != null ->
            DropdownMenuItem(text = { Text("Retry download") }, onClick = onDownload)
        else ->
            DropdownMenuItem(text = { Text("Download") }, onClick = onDownload)
    }
}

/**
 * Percent ring for a top bar, so a running download is visible without opening the menu.
 * Draws nothing when there's no download in flight.
 */
@Composable
fun DownloadProgress(
    state: DownloadState,
    modifier: Modifier = Modifier,
) {
    if (!state.downloading) return
    CircularProgressIndicator(
        progress = { state.percent / 100f },
        color = MaterialTheme.colorScheme.primary,
        trackColor = MaterialTheme.colorScheme.outlineVariant,
        strokeWidth = 2.dp,
        modifier = modifier.padding(end = 4.dp).size(18.dp),
    )
}

/**
 * The download spelled out: "Downloading 42% · 58% to go", what it's waiting on, or why it
 * stopped, with Retry. Shared by Book detail and the Player. Draws nothing when idle or done.
 */
@Composable
fun DownloadStatus(
    state: DownloadState,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val error = state.error
    when {
        state.downloading ->
            Column(modifier = modifier.fillMaxWidth()) {
                val line =
                    when {
                        state.waiting && state.failedTries > 0 ->
                            "Download hit a problem. Trying again shortly (try ${state.failedTries + 1})…"
                        // Also covers no internet at all: the job won't start until there is some.
                        state.waiting -> "Download starting…"
                        else ->
                            "Downloading ${state.percent}% · ${100 - state.percent}% to go " +
                                "(file ${minOf(state.done + 1, state.total)} of ${state.total})"
                    }
                Text(
                    line,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                LinearProgressIndicator(
                    progress = { state.percent / 100f },
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.outlineVariant,
                    modifier = Modifier.fillMaxWidth().padding(top = 4.dp).height(4.dp),
                )
            }
        error != null ->
            Row(modifier = modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "Download stopped at ${state.percent}%. $error",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.weight(1f),
                )
                TextButton(onClick = onRetry) { Text("Retry") }
            }
    }
}

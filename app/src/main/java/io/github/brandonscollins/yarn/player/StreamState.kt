package io.github.brandonscollins.yarn.player

import androidx.media3.common.PlaybackException
import androidx.media3.datasource.HttpDataSource
import kotlinx.coroutines.flow.MutableStateFlow

/** Reconnect-and-retry rounds after a streaming failure before the Player shows the error. */
const val MAX_STREAM_RECONNECTS = 3

const val COMMAND_RETRY_STREAM = "yarn.RETRY_STREAM"

/** Plex answers 404 for every file when the server PC has lost the drive the books live on. */
const val FILE_MISSING_ON_SERVER_MESSAGE =
    "Plex can't find this book's audio file. The server computer has probably lost its connection to the drive the books are on."

/**
 * What the Player says about a stream that isn't playing. Shared like [AutoAdvanceState]: the
 * service (and `PlayerController` before the queue exists) writes it, the Player screen shows it.
 * [error] is null while things are fine or still being retried.
 */
object StreamState {
    val error = MutableStateFlow<String?>(null)
}

/** A plain-words reason for a playback failure, for the Player's error card. */
fun streamErrorMessage(
    error: PlaybackException,
    isStreaming: Boolean,
): String {
    // ExoPlayer can wrap the HTTP failure more than one level deep.
    val status =
        generateSequence(error.cause) { it.cause }
            .filterIsInstance<HttpDataSource.InvalidResponseCodeException>()
            .firstOrNull()?.responseCode
    return when {
        !isStreaming ->
            "This book's downloaded file is missing or can't be read. Remove the download and download it again."
        status == 404 -> FILE_MISSING_ON_SERVER_MESSAGE
        status == 401 || status == 403 -> "Plex turned down the sign-in (HTTP $status). Try signing in again."
        status != null -> "The Plex server answered with an error (HTTP $status)."
        error.errorCode == PlaybackException.ERROR_CODE_IO_NETWORK_CONNECTION_FAILED ||
            error.errorCode == PlaybackException.ERROR_CODE_IO_NETWORK_CONNECTION_TIMEOUT ->
            "Couldn't reach your Plex server. Check your connection, or the server may be off."
        error.errorCode in PlaybackException.ERROR_CODE_IO_UNSPECIFIED..2999 ->
            "Lost the connection to your Plex server."
        else -> "This book couldn't play. The file may be in a format the phone can't read."
    }
}

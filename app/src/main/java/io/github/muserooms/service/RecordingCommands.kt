package io.github.muserooms.service

import android.content.Context
import android.os.Build
import io.github.muserooms.muse.protocol.Command
import io.github.muserooms.muse.protocol.CommandFailure
import io.github.muserooms.muse.protocol.JsonType
import io.github.muserooms.muse.protocol.Parameter

/** What Muse can do about the recordings of calls, besides asking for one (phone.recording). */
internal object RecordingCommands {
    fun commands(guard: () -> Unit, context: () -> Context?): List<Command> = listOf(
        Command(
            name = "phone.delete_recording",
            description = "Delete recordings of phone calls from the Echo Show, for さっきの録音消して or 録音全部消して. Only when the owner asks. It cannot be undone. Delete the recordings and copies you have, too.",
            optional = mapOf(
                "call" to Parameter(JsonType.INTEGER, "1 for the latest call (default), 2 for the one before, up to 5."),
                "all" to Parameter(JsonType.BOOLEAN, "true deletes every recording."),
            ),
        ) { params ->
            guard()
            CallSummary.delete(ready(context), (params.opt("call") as? Number)?.toInt()?.coerceIn(1, 5) ?: 1, params.optBoolean("all", false))
        },
        Command(
            name = "phone.auto_record",
            description = "Turn the recording of every phone call on the Echo Show on or off, for 自動録音オンにして or オフにして. Only when the owner asks. Turning it on shows a question on the screen, which the owner must press オンにする on; the call waits up to 40 s for it. A yes said to you is not enough.",
            required = mapOf("on" to Parameter(JsonType.BOOLEAN, "true to record every call, false to stop doing so.")),
            timeoutMs = 60_000L,
        ) { params ->
            guard()
            ready(context)
            val on = params.getBoolean("on")
            if (on && Build.VERSION.SDK_INT < Build.VERSION_CODES.R) {
                throw CommandFailure("unavailable", "Call recording needs Android 11 or newer on this device.")
            }
            RecordAsk.set(on, MuseRoomsRuntime.state.value.recordCalls, MuseRoomsRuntime::setRecordCalls)
        },
    )

    private fun ready(context: () -> Context?): Context {
        if (MuseRoomsRuntime.echoPhone == null) throw CommandFailure("unavailable", "This Echo Show is not set up for phone calls.")
        return context() ?: throw CommandFailure("unavailable", "The device is not ready yet. Try again shortly.")
    }
}

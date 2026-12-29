package io.github.muserooms.service

import android.content.Context
import io.github.muserooms.R
import io.github.muserooms.muse.protocol.CommandFailure
import org.json.JSONArray
import org.json.JSONObject

/**
 * What changed in each version, in words for the people who use the app. Written once, in
 * docs/whats-new.md, docs/ja/whats-new.md and docs/zh-rCN/whats-new.md; the build puts them into the app (see build.gradle.kts).
 */
internal object WhatsNew {
    /**
     * [commands]: what Muse does it with, from a comment at the end of the line that people do not see.
     * [inDevelopment]: only on an Echo Show set up to take calls, and only for Muse to know; the whole line is a comment.
     */
    data class Change(val text: String, val commands: List<String> = emptyList(), val inDevelopment: Boolean = false)

    /** [date] as 2026-12-28; empty for what is in this build but not in a released version yet, which has a title for a [name]. */
    data class Version(val name: String, val date: String, val changes: List<Change>) {
        val released: Boolean get() = date.isNotEmpty()
    }

    /** What people see: without what is in development. */
    fun forPeople(versions: List<Version>): List<Version> = versions.without { it.inDevelopment }

    private fun List<Version>.without(drop: (Change) -> Boolean) =
        map { it.copy(changes = it.changes.filterNot(drop)) }.filter { it.changes.isNotEmpty() }

    /** Newest first, in the device's language. */
    fun read(context: Context): List<Version> =
        parse(context.resources.openRawResource(R.raw.whats_new).bufferedReader().use { it.readText() })

    fun parse(text: String): List<Version> {
        val versions = mutableListOf<Pair<Version, MutableList<Change>>>()
        for (line in text.lines()) {
            if (line.startsWith("## ")) {
                val m = VERSION.matchEntire(line)
                val changes = mutableListOf<Change>()
                versions += Version(m?.groupValues?.get(1) ?: line.removePrefix("## "), m?.groupValues?.get(2).orEmpty(), changes) to changes
            } else if (line.startsWith("- ")) {
                versions.lastOrNull()?.second?.add(Change(line.removePrefix("- ").substringBefore("<!--").trim(),
                    names(COMMANDS.find(line)?.groupValues?.get(1))))
            } else {
                val m = IN_DEVELOPMENT.matchEntire(line) ?: continue
                versions.lastOrNull()?.second?.add(Change(m.groupValues[1], names(m.groupValues[2]), inDevelopment = true))
            }
        }
        return versions.map { it.first }.filter { it.changes.isNotEmpty() }
    }

    private fun names(list: String?) = list.orEmpty().split(",").map(String::trim).filter(String::isNotEmpty)

    /**
     * For Muse, on the device at version [current]: everything, only [version], or only what came after [since].
     * What is on the device but not released yet stands by itself, as `next_version`: it also comes with the current
     * version, as the device has both. What is in development is there only on a device that [takesCalls].
     */
    fun json(everything: List<Version>, current: String, version: String = "", since: String = "", takesCalls: Boolean = false): JSONObject {
        val (released, unreleased) = (if (takesCalls) everything else forPeople(everything)).partition { it.released }
        val next = unreleased.firstOrNull()
        fun isNext(name: String) = next != null && (name.lowercase() in NEXT || name == next.name)
        fun known(name: String) = name.removePrefix("v").also { n ->
            if (released.none { it.name == n }) throw CommandFailure("not_found",
                "No version $n. There are: " + (listOfNotNull(next?.let { "next" }) + released.map { it.name }).joinToString())
        }
        val picked = when {
            isNext(version) || isNext(since) -> emptyList()
            version.isNotEmpty() -> known(version).let { n -> released.filter { it.name == n } }
            since.isNotEmpty() -> known(since).let { n -> released.takeWhile { it.name != n } }
            else -> released
        }
        val withNext = version.isEmpty() || isNext(version) || version.removePrefix("v") == current
        return JSONObject().put("current", current).apply {
            if (next != null && withNext) put("next_version", nextJson(next, current))
            put("versions", JSONArray(picked.map { JSONObject().put("version", it.name).put("date", it.date).put("changes", changesJson(it.changes)) }))
        }
    }

    private fun nextJson(next: Version, current: String): JSONObject {
        val (making, done) = next.changes.partition { it.inDevelopment }
        return JSONObject().put("name", next.name)
            .put("about", "This Echo Show has version $current and also all of this, ahead of its release. It works here now.")
            .put("changes", changesJson(done))
            .apply { if (making.isNotEmpty()) put("in_development", changesJson(making)) }
    }

    private fun changesJson(changes: List<Change>) = JSONArray(changes.map { c ->
        JSONObject().put("what", c.text).apply { if (c.commands.isNotEmpty()) put("commands", JSONArray(c.commands)) }
    })

    private val NEXT = setOf("next", "next_version", "unreleased")
    private val VERSION = Regex("""## (\d+\.\d+\.\d+) - (\d{4}-\d{2}-\d{2})""")
    private val IN_DEVELOPMENT = Regex("""<!-- in development: (.+?)(?: \| (.+))? -->""")
    private val COMMANDS = Regex("""<!--\s*(.+?)\s*-->""")
}

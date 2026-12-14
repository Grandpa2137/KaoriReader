package app.kaori.reader.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

/** One glossary entry: "as written in the source -> how it must read in the translation". */
data class GlossaryEntry(
    val from: String,
    val to: String,
    /** Applies to every book (a character name, a title, an honorific). */
    val global: Boolean = false,
)

/**
 * The translator's glossary — names, titles, recurring terms.
 *
 * Why: the model translates a chapter chunk by chunk and may pick a different rendering
 * of the same term every time ("Young Master" -> "young master" / "young lord" /
 * "the young master"). The glossary pins one rendering into the prompt, so a name reads
 * the same in every chapter.
 *
 * File: filesDir/glossary.json  {"global": [...], "books": {"<bookId>": [...]}}
 */
object GlossaryStore {

    private fun file(context: Context) = File(context.filesDir, "glossary.json")

    /** Global entries + this book's entries (the global ones come first — they win). */
    fun load(context: Context, bookId: String): List<GlossaryEntry> {
        val (global, books) = read(context)
        val seen = HashSet<String>()
        val out = ArrayList<GlossaryEntry>(global.size + 8)
        (global + (books[bookId] ?: emptyList())).forEach { e ->
            if (e.from.isBlank() || e.to.isBlank()) return@forEach
            if (seen.add(e.from.trim().lowercase())) out += e
        }
        return out
    }

    /**
     * Saves the whole list as seen in the dialog: entries flagged [GlossaryEntry.global]
     * go to the shared list, the rest stay with the book. The global list becomes exactly
     * what the dialog showed (so deleting a shared term works too).
     */
    fun save(context: Context, bookId: String, entries: List<GlossaryEntry>) {
        val (_, booksOld) = read(context)
        val clean = entries
            .map { it.copy(from = it.from.trim(), to = it.to.trim()) }
            .filter { it.from.isNotBlank() && it.to.isNotBlank() }
        val global = clean.filter { it.global }
        val book = clean.filter { !it.global }
        val books = booksOld + (bookId to book)
        write(context, global, books)
    }

    /** Translation cache key: changing the glossary must invalidate cached translations. */
    fun cacheKey(entries: List<GlossaryEntry>): String {
        val body = entries
            .sortedBy { it.from.lowercase() }
            .joinToString("|") { "${it.from.trim().lowercase()}=>${it.to.trim().lowercase()}" }
        // prompt version — bump when the rules in KaoriEngine.translate change
        return "t2|$body"
    }

    private fun read(context: Context): Pair<List<GlossaryEntry>, Map<String, List<GlossaryEntry>>> =
        AtomicJson.read(file(context)) { text ->
            val o = JSONObject(text)
            val global = parse(o.optJSONArray("global"))
            val booksObj = o.optJSONObject("books") ?: JSONObject()
            val books = booksObj.keys().asSequence()
                .associateWith { k -> parse(booksObj.optJSONArray(k)) }
            global to books
        } ?: (emptyList<GlossaryEntry>() to emptyMap())

    private fun parse(arr: JSONArray?): List<GlossaryEntry> {
        if (arr == null) return emptyList()
        val out = ArrayList<GlossaryEntry>(arr.length())
        for (i in 0 until arr.length()) {
            val o = arr.optJSONObject(i) ?: continue
            val from = o.optString("f").trim()
            val to = o.optString("t").trim()
            if (from.isNotEmpty() && to.isNotEmpty()) out += GlossaryEntry(from, to, o.optBoolean("g"))
        }
        return out
    }

    private fun write(
        context: Context,
        global: List<GlossaryEntry>,
        books: Map<String, List<GlossaryEntry>>,
    ) {
        val arr = JSONArray()
        global.forEach { e ->
            arr.put(JSONObject().put("f", e.from).put("t", e.to).put("g", true))
        }
        val booksObj = JSONObject()
        books.forEach { (id, list) ->
            if (list.isEmpty()) return@forEach
            val a = JSONArray()
            list.forEach { e ->
                a.put(JSONObject().put("f", e.from).put("t", e.to).put("g", false))
            }
            booksObj.put(id, a)
        }
        val root = JSONObject().put("global", arr).put("books", booksObj)
        runCatching { AtomicJson.write(file(context), root.toString()) }
    }
}

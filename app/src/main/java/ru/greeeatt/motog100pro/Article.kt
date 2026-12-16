package ru.greeeatt.motog100pro

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

data class ArticleCommand(
    val label: String,
    val command: String,
    val where: String,
    val rights: String,
    val explanation: String
)

data class ArticleSource(val title: String, val url: String, val note: String)

data class Article(
    val id: String,
    val title: String,
    val category: String,
    val level: String,
    val kind: String,
    val summary: String,
    val technical: String,
    val practical: String,
    val steps: List<String>,
    val commands: List<ArticleCommand>,
    val expected: String,
    val compatibility: String,
    val limitations: String,
    val risks: String,
    val recovery: String,
    val sources: List<ArticleSource>
)

object ArticleRepository {
    @Volatile private var cache: List<Article>? = null

    fun all(context: Context): List<Article> {
        cache?.let { return it }
        synchronized(this) {
            cache?.let { return it }
            val names = context.assets.list("")?.filter {
                it.startsWith("articles_") && it.endsWith(".json")
            }?.sorted().orEmpty()
            val loaded = mutableListOf<Article>()
            for (name in names) {
                val json = context.assets.open(name).bufferedReader(Charsets.UTF_8).use { it.readText() }
                val array = JSONArray(json)
                for (i in 0 until array.length()) loaded += parse(array.getJSONObject(i))
            }
            require(loaded.isNotEmpty()) { "В APK не найдена локальная база статей." }
            require(loaded.map { it.id }.distinct().size == loaded.size) { "В базе повторяются ID статей." }
            cache = loaded
            return loaded
        }
    }

    fun find(context: Context, id: String?): Article? {
        if (id.isNullOrBlank()) return null
        return all(context).firstOrNull { it.id == id }
    }

    private fun parse(o: JSONObject): Article {
        fun str(key: String) = o.optString(key, "")
        val stepsJson = o.optJSONArray("steps") ?: JSONArray()
        val steps = (0 until stepsJson.length()).mapNotNull {
            stepsJson.optString(it).takeIf(String::isNotBlank)
        }
        val commandsJson = o.optJSONArray("commands") ?: JSONArray()
        val commands = (0 until commandsJson.length()).mapNotNull { i ->
            val c = commandsJson.optJSONObject(i) ?: return@mapNotNull null
            ArticleCommand(c.optString("label"), c.optString("command"), c.optString("where"),
                c.optString("rights"), c.optString("explanation"))
        }
        val sourcesJson = o.optJSONArray("sources") ?: JSONArray()
        val sources = (0 until sourcesJson.length()).mapNotNull { i ->
            val s = sourcesJson.optJSONObject(i) ?: return@mapNotNull null
            ArticleSource(s.optString("title"), s.optString("url"), s.optString("note"))
        }
        return Article(
            str("id"), str("title"), str("category"), str("level"), str("kind"),
            str("summary"), str("technical"), str("practical"), steps, commands,
            str("expected"), str("compatibility"), str("limitations"), str("risks"),
            str("recovery"), sources
        )
    }
}

object ArticlePicker {
    private const val PREFS = "article_state"
    private const val DECK = "deck"
    private const val CURSOR = "cursor"
    private const val LAST = "last"
    private const val HISTORY = "history"

    private fun prefs(context: Context) =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun next(context: Context): Article {
        val all = ArticleRepository.all(context)
        val p = prefs(context)
        var deck = p.getString(DECK, "").orEmpty().split("|").filter(String::isNotBlank)
        var cursor = p.getInt(CURSOR, 0)
        if (deck.size != all.size || cursor >= deck.size || deck.toSet().size != all.size) {
            deck = balancedShuffle(all, p.getString(LAST, null)).map { it.id }
            cursor = 0
        }
        val article = all.firstOrNull { it.id == deck[cursor] } ?: all.random()
        val history = getHistory(context).toMutableList()
        history.remove(article.id)
        history.add(0, article.id)
        p.edit().putString(DECK, deck.joinToString("|"))
            .putInt(CURSOR, cursor + 1).putString(LAST, article.id)
            .putString(HISTORY, history.take(100).joinToString("|")).apply()
        return article
    }

    private fun balancedShuffle(source: List<Article>, previousId: String?): List<Article> {
        val result = source.shuffled().toMutableList()
        if (result.size < 2) return result
        if (result.first().id == previousId) {
            val swap = result.indexOfFirst { it.id != previousId }
            if (swap > 0) {
                val temp = result[0]; result[0] = result[swap]; result[swap] = temp
            }
        }
        for (i in 1 until result.size) {
            val prev = result[i - 1]
            if (result[i].category == prev.category || result[i].level == prev.level) {
                val candidate = (i + 1 until minOf(result.size, i + 18)).firstOrNull { j ->
                    result[j].category != prev.category && result[j].level != prev.level
                }
                if (candidate != null) {
                    val temp = result[i]; result[i] = result[candidate]; result[candidate] = temp
                }
            }
        }
        return result
    }

    fun toggleFavorite(context: Context, id: String): Boolean {
        val p = prefs(context)
        val set = p.getStringSet("favorites", emptySet()).orEmpty().toMutableSet()
        val nowFavorite = if (set.contains(id)) { set.remove(id); false } else { set.add(id); true }
        p.edit().putStringSet("favorites", set).apply()
        return nowFavorite
    }

    fun isFavorite(context: Context, id: String): Boolean =
        prefs(context).getStringSet("favorites", emptySet()).orEmpty().contains(id)

    fun favorites(context: Context): List<String> =
        prefs(context).getStringSet("favorites", emptySet()).orEmpty().toList()

    fun getHistory(context: Context): List<String> =
        prefs(context).getString(HISTORY, "").orEmpty().split("|").filter(String::isNotBlank)

    fun recordViewed(context: Context, id: String) {
        val p = prefs(context)
        val history = getHistory(context).toMutableList()
        history.remove(id); history.add(0, id)
        p.edit().putString(HISTORY, history.take(100).joinToString("|")).apply()
    }
}

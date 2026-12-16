package ru.greeeatt.motog100pro

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.HorizontalScrollView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {
    private val bgColor = Color.rgb(11, 16, 24)
    private val panelColor = Color.rgb(20, 29, 41)
    private val accentColor = Color.rgb(101, 214, 178)
    private val foregroundColor = Color.rgb(231, 238, 245)
    private val mutedColor = Color.rgb(151, 165, 181)
    private lateinit var listHost: LinearLayout
    private lateinit var search: EditText
    private var selectedCategory: String? = null
    private var listMode = "all"
    private lateinit var articles: List<Article>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        articles = ArticleRepository.all(this)
        window.statusBarColor = bgColor
        window.navigationBarColor = bgColor
        buildScreen()
    }

    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()
    private fun rounded(color: Int, radius: Int = 16) = GradientDrawable().apply {
        setColor(color); cornerRadius = dp(radius).toFloat()
    }
    private fun label(value: String, size: Float, color: Int = foregroundColor, bold: Boolean = false) =
        TextView(this).apply {
            text = value; textSize = size; setTextColor(color)
            if (bold) setTypeface(typeface, Typeface.BOLD)
            setPadding(0, dp(2), 0, dp(2))
        }
    private fun actionButton(value: String, onClick: () -> Unit, primary: Boolean = false) =
        Button(this).apply {
            text = value; isAllCaps = false; textSize = 13f
            setTextColor(if (primary) bgColor else foregroundColor)
            background = rounded(if (primary) accentColor else panelColor, 14)
            setPadding(dp(10), dp(6), dp(10), dp(6))
            setOnClickListener { onClick() }
        }

    private fun buildScreen() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(bgColor)
            setPadding(dp(18), dp(12), dp(18), dp(12))
        }
        val scroll = ScrollView(this)
        val content = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        scroll.addView(content)
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))

        content.addView(label("MOTOROLA  /  TECHNICAL REFERENCE", 11f, accentColor, true))
        content.addView(label("Motorola Moto G100 Pro", 26f, foregroundColor, true))
        content.addView(label("XT2527-3  •  Android engineering notes", 13f, mutedColor))
        content.addView(space(12))
        val identity = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL; background = rounded(panelColor)
            setPadding(dp(16), dp(14), dp(16), dp(14))
        }
        identity.addView(label("DEVICE PROFILE", 10f, accentColor, true))
        identity.addView(label("Dimensity 7300  ·  6.7” pOLED  ·  120 Hz", 14f, foregroundColor, true))
        identity.addView(label("6720 mAh  ·  30 W wired charging  ·  XT2527-3", 12f, mutedColor))
        identity.addView(label("Аппаратные параметры сверены с карточкой Lenovo; детали прошивки проверяются отдельно.", 11f, mutedColor))
        content.addView(identity)
        content.addView(space(12))

        val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        row.addView(actionButton("Следующая статья", { openNext() }, true),
            LinearLayout.LayoutParams(0, dp(50), 1f))
        row.addView(spaceWidth(8))
        row.addView(actionButton("Плавающий круг", { enableBubble() }),
            LinearLayout.LayoutParams(0, dp(50), 1f))
        content.addView(row)
        content.addView(space(8))

        val actions = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        actions.addView(actionButton("Все статьи", { listMode = "all"; selectedCategory = null; refreshList() }))
        actions.addView(spaceWidth(6))
        actions.addView(actionButton("Избранное", { listMode = "favorites"; selectedCategory = null; refreshList() }))
        actions.addView(spaceWidth(6))
        actions.addView(actionButton("История", { listMode = "history"; selectedCategory = null; refreshList() }))
        content.addView(actions)
        content.addView(space(12))

        search = EditText(this).apply {
            hint = "Поиск: ADB, Camera2, thermal, OTA…"
            textSize = 14f; setTextColor(foregroundColor); setHintTextColor(mutedColor)
            setSingleLine(true); setPadding(dp(14), 0, dp(14), 0)
            background = rounded(panelColor)
            addTextChangedListener(object : TextWatcher {
                override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) { refreshList() }
                override fun afterTextChanged(s: Editable?) = Unit
            })
        }
        content.addView(search, LinearLayout.LayoutParams(-1, dp(48)))
        content.addView(space(12))
        content.addView(label("КАТЕГОРИИ", 11f, accentColor, true))
        val categoryScroll = HorizontalScrollView(this).apply { isHorizontalScrollBarEnabled = false; isHorizontalFadingEdgeEnabled = true }
        val categoryRow = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        val categories = listOf(
            "Все", "Идентификация XT2527-3", "ADB и Package Manager", "Fastboot и прошивки",
            "Внутреннее устройство Android", "Производительность", "Аккумулятор и питание",
            "Камера и мультимедиа", "Сеть и коммуникации", "Безопасность", "Диагностика"
        )
        categories.forEach { category ->
            categoryRow.addView(actionButton(category, {
                selectedCategory = if (category == "Все") null else category
                listMode = "all"; refreshList()
            }), LinearLayout.LayoutParams(-2, dp(42)).apply { rightMargin = dp(6) })
        }
        categoryScroll.addView(categoryRow)
        content.addView(categoryScroll, LinearLayout.LayoutParams(-1, dp(48)))
        content.addView(space(10))
        content.addView(label("ТЕХНИЧЕСКАЯ БАЗА", 11f, accentColor, true))
        content.addView(label("${articles.size} материалов офлайн · без рекламы · без регистрации", 12f, mutedColor))
        listHost = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        content.addView(listHost)

        setContentView(root)
        refreshList()
    }

    private fun space(height: Int) = View(this).apply {
        layoutParams = LinearLayout.LayoutParams(1, dp(height))
    }
    private fun spaceWidth(width: Int) = View(this).apply {
        layoutParams = LinearLayout.LayoutParams(dp(width), 1)
    }

    private fun openNext() {
        val article = ArticlePicker.next(this)
        startActivity(Intent(this, ArticleActivity::class.java).putExtra(ArticleActivity.EXTRA_ID, article.id))
    }

    private fun enableBubble() {
        if (!Settings.canDrawOverlays(this)) {
            Toast.makeText(this, "Разрешите «Поверх других приложений», затем снова нажмите кнопку.", Toast.LENGTH_LONG).show()
            startActivityForResult(
                Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName")), 44
            )
            return
        }
        val serviceIntent = Intent(this, FloatingOverlayService::class.java)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) startForegroundService(serviceIntent)
        else startService(serviceIntent)
        Toast.makeText(this, "Плавающий кружок активирован.", Toast.LENGTH_SHORT).show()
    }

    @Deprecated("Compatibility callback for overlay permission settings")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == 44 && Settings.canDrawOverlays(this)) enableBubble()
    }

    private fun refreshList() {
        if (!::listHost.isInitialized) return
        listHost.removeAllViews()
        val query = if (::search.isInitialized) search.text?.toString()?.trim()?.lowercase().orEmpty() else ""
        val source = when (listMode) {
            "favorites" -> ArticlePicker.favorites(this).mapNotNull { id -> articles.firstOrNull { it.id == id } }
            "history" -> ArticlePicker.getHistory(this).mapNotNull { id -> articles.firstOrNull { it.id == id } }
            else -> articles
        }
        val filtered = source.filter { article ->
            (selectedCategory == null || article.category == selectedCategory ||
                article.category.contains(selectedCategory.orEmpty(), true)) &&
                (query.isBlank() || "${article.title} ${article.summary} ${article.category} ${article.technical}"
                    .lowercase().contains(query))
        }
        if (filtered.isEmpty()) listHost.addView(
            label("Ничего не найдено. Измените запрос или выберите другую категорию.", 13f, mutedColor)
        )
        filtered.take(100).forEach { article ->
            val card = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL; background = rounded(panelColor, 14)
                setPadding(dp(14), dp(12), dp(14), dp(12))
                setOnClickListener {
                    startActivity(Intent(this@MainActivity, ArticleActivity::class.java)
                        .putExtra(ArticleActivity.EXTRA_ID, article.id))
                }
            }
            card.addView(label(article.kind.uppercase(), 9f, accentColor, true))
            card.addView(label(article.title, 16f, foregroundColor, true))
            card.addView(label(article.summary, 12f, mutedColor))
            card.addView(label("${article.category}  ·  ${article.level}", 10f, accentColor))
            listHost.addView(card, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(8) })
        }
        if (filtered.size > 100) listHost.addView(label("Показаны первые 100 результатов. Уточните поиск.", 11f, mutedColor))
    }
}

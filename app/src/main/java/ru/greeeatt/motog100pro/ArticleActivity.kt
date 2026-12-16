package ru.greeeatt.motog100pro

import android.app.Activity
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast

class ArticleActivity : Activity() {
    companion object { const val EXTRA_ID = "article_id" }
    private val bgColor = Color.rgb(11, 16, 24)
    private val panelColor = Color.rgb(20, 29, 41)
    private val codeColor = Color.rgb(7, 12, 19)
    private val accentColor = Color.rgb(101, 214, 178)
    private val foregroundColor = Color.rgb(231, 238, 245)
    private val mutedColor = Color.rgb(151, 165, 181)

    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()
    private fun box(color: Int, radius: Int = 14) = GradientDrawable().apply {
        setColor(color); cornerRadius = dp(radius).toFloat()
    }
    private fun addText(parent: LinearLayout, value: String, size: Float, color: Int = foregroundColor, bold: Boolean = false) {
        parent.addView(TextView(this).apply {
            text = value; textSize = size; setTextColor(color)
            if (bold) setTypeface(typeface, Typeface.BOLD)
            setPadding(0, dp(3), 0, dp(3)); setTextIsSelectable(true)
        })
    }
    private fun heading(parent: LinearLayout, value: String) = addText(parent, value.uppercase(), 10f, accentColor, true)
    private fun paragraph(parent: LinearLayout, value: String) = addText(parent, value, 14f, foregroundColor)
    private fun gap(parent: LinearLayout, height: Int = 12) {
        parent.addView(View(this), LinearLayout.LayoutParams(1, dp(height)))
    }
    private fun actionButton(value: String, onClick: () -> Unit) =
        Button(this).apply {
            text = value; isAllCaps = false; textSize = 13f
            setTextColor(foregroundColor); background = box(panelColor)
            setOnClickListener { onClick() }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = bgColor
        window.navigationBarColor = bgColor
        val article = ArticleRepository.find(this, intent.getStringExtra(EXTRA_ID))
        if (article == null) {
            Toast.makeText(this, "Статья не найдена в локальной базе.", Toast.LENGTH_LONG).show()
            finish()
            return
        }
        ArticlePicker.recordViewed(this, article.id)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL; setBackgroundColor(bgColor)
            setPadding(dp(18), dp(10), dp(18), dp(12))
        }
        val top = LinearLayout(this).apply { gravity = Gravity.CENTER_VERTICAL }
        top.addView(actionButton("← Назад") { finish() })
        top.addView(TextView(this).apply {
            text = "  MOTO G100 PRO  /  TECHNICAL REFERENCE"
            textSize = 10f; setTextColor(accentColor); setTypeface(typeface, Typeface.BOLD)
        })
        root.addView(top)
        val scroll = ScrollView(this)
        val body = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        scroll.addView(body)
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))

        gap(body)
        addText(body, article.kind, 10f, accentColor, true)
        addText(body, article.title, 25f, foregroundColor, true)
        addText(body, "${article.category}  ·  ${article.level.uppercase()}", 11f, mutedColor)
        gap(body)
        val summary = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL; background = box(panelColor)
            setPadding(dp(14), dp(12), dp(14), dp(12))
        }
        addText(summary, article.summary, 14f, foregroundColor, true)
        body.addView(summary)
        gap(body)
        heading(body, "Техническое объяснение"); paragraph(body, article.technical)
        gap(body)
        heading(body, "Практическая ценность"); paragraph(body, article.practical)
        gap(body)
        heading(body, "Порядок действий")
        article.steps.forEachIndexed { index, step -> paragraph(body, "${index + 1}. $step") }

        if (article.commands.isNotEmpty()) {
            gap(body); heading(body, "ADB / Fastboot — команды")
            article.commands.forEach { command ->
                val card = LinearLayout(this).apply {
                    orientation = LinearLayout.VERTICAL; background = box(codeColor)
                    setPadding(dp(12), dp(10), dp(12), dp(10))
                }
                addText(card, command.label, 12f, accentColor, true)
                val code = TextView(this).apply {
                    text = command.command; textSize = 14f; setTextColor(foregroundColor)
                    typeface = Typeface.MONOSPACE; setTextIsSelectable(true)
                }
                card.addView(code)
                gap(card, 6)
                addText(card, "Где выполнять: ${command.where}", 11f, mutedColor)
                addText(card, "Права: ${command.rights}", 11f, mutedColor)
                addText(card, command.explanation, 12f, foregroundColor)
                card.addView(actionButton("Копировать команду") {
                    val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                    clipboard.setPrimaryClip(ClipData.newPlainText("ADB/Fastboot", command.command))
                    Toast.makeText(this, "Команда скопирована.", Toast.LENGTH_SHORT).show()
                })
                body.addView(card); gap(body, 8)
            }
        }

        gap(body); heading(body, "Ожидаемый результат"); paragraph(body, article.expected)
        gap(body); heading(body, "Совместимость с XT2527-3"); paragraph(body, article.compatibility)
        gap(body); heading(body, "Ограничения"); paragraph(body, article.limitations)
        gap(body); heading(body, "Риски")
        val warning = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL; background = box(Color.rgb(54, 35, 26))
            setPadding(dp(12), dp(10), dp(12), dp(10))
        }
        addText(warning, article.risks, 13f, Color.rgb(255, 211, 166))
        body.addView(warning)
        gap(body); heading(body, "Восстановление"); paragraph(body, article.recovery)
        gap(body); heading(body, "Источники")
        article.sources.forEach { source ->
            val link = TextView(this).apply {
                text = "↗ ${source.title}\n${source.url}\n${source.note}"
                textSize = 12f; setTextColor(accentColor)
                setPadding(0, dp(6), 0, dp(6))
                setOnClickListener {
                    try { startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(source.url))) }
                    catch (_: Exception) { Toast.makeText(this@ArticleActivity, "Не удалось открыть ссылку.", Toast.LENGTH_SHORT).show() }
                }
            }
            body.addView(link)
        }
        gap(body, 18)
        addText(body, "Материал хранится локально. Источники открываются только по нажатию.", 10f, mutedColor)
        root.addView(actionButton(if (ArticlePicker.isFavorite(this, article.id)) "★ Убрать из избранного" else "☆ Добавить в избранное") {
            val nowFavorite = ArticlePicker.toggleFavorite(this, article.id)
            Toast.makeText(
                this,
                if (nowFavorite) "Добавлено в избранное." else "Удалено из избранного.",
                Toast.LENGTH_SHORT
            ).show()
            recreate()
        })
        root.addView(actionButton("Открыть следующую случайную статью") {
            val next = ArticlePicker.next(this)
            startActivity(Intent(this, ArticleActivity::class.java).putExtra(EXTRA_ID, next.id))
            finish()
        })
        setContentView(root)
    }
}

package com.mybrows.app

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.Gravity
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import kotlin.random.Random

class MainActivity : AppCompatActivity() {
    private val prefs by lazy { getSharedPreferences("creator_autopilot", MODE_PRIVATE) }
    private lateinit var topicView: TextView
    private lateinit var statusView: TextView

    private val starterTopics = listOf(
        "Octopuses have three hearts — why do they need them?",
        "The human brain can generate enough electricity to power a small LED",
        "A day on Venus is longer than its year",
        "Honey can remain edible for thousands of years when stored properly",
        "Some trees communicate through underground fungal networks",
        "Sharks existed before trees appeared on Earth",
        "The Eiffel Tower can become slightly taller in summer",
        "Water can boil and freeze at the same time under special conditions",
        "A group of flamingos is called a flamboyance",
        "Your fingerprints begin forming before you are born"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        title = "Nitin AI"
        buildDashboard()
    }

    private fun buildDashboard() {
        val scroll = ScrollView(this)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(22), dp(20), dp(28))
            setBackgroundColor(0xFFF7F8FA.toInt())
        }
        scroll.addView(root)
        setContentView(scroll)

        root.addView(label("NITIN AI", 28, true, 0xFF111827.toInt()))
        root.addView(label("YouTube Autopilot • Amazing Facts Shorts", 14, false, 0xFF5B6472.toInt()))
        root.addView(space(20))

        val channelCard = card(root)
        channelCard.addView(label("YOUR CHANNEL", 12, true, 0xFF64748B.toInt()))
        channelCard.addView(label("Shocking Facts Hindi TV", 20, true, 0xFF111827.toInt()))
        channelCard.addView(label("@shockingfactshinditv", 14, false, 0xFF64748B.toInt()))
        channelCard.addView(actionButton("Open YouTube channel") {
            openUrl("https://www.youtube.com/@shockingfactshinditv")
        })

        root.addView(space(14))
        val topicCard = card(root)
        topicCard.addView(label("NEXT SHORT IDEA", 12, true, 0xFF64748B.toInt()))
        topicView = label(
            prefs.getString("last_topic", "Generate a starter idea to begin.") ?: "Generate a starter idea to begin.",
            18, true, 0xFF111827.toInt()
        )
        topicCard.addView(topicView)
        topicCard.addView(actionButton("Generate starter topic") { generateStarterTopic() })

        root.addView(space(14))
        val automationCard = card(root)
        automationCard.addView(label("AUTOPILOT SETTINGS", 12, true, 0xFF64748B.toInt()))
        automationCard.addView(label("Publishing: Fully automatic (requested)", 15, true, 0xFF111827.toInt()))
        automationCard.addView(label("Frequency: AI decides from channel performance", 14, false, 0xFF475569.toInt()))
        automationCard.addView(label("Content: Original Hindi amazing facts Shorts", 14, false, 0xFF475569.toInt()))
        automationCard.addView(label("Copyright, factual and quality checks required", 14, false, 0xFF475569.toInt()))

        root.addView(space(14))
        val integrations = card(root)
        integrations.addView(label("INTEGRATIONS", 12, true, 0xFF64748B.toInt()))
        statusView = label(
            "YouTube API: not connected\nChatGPT: not configured\nGemini: not configured\nVideo pipeline: not configured",
            14, false, 0xFF475569.toInt()
        )
        integrations.addView(statusView)
        integrations.addView(actionButton("Set up YouTube API") {
            openUrl("https://console.cloud.google.com/apis/library/youtube.googleapis.com")
        })
        integrations.addView(actionButton("Open YouTube Studio") {
            openUrl("https://studio.youtube.com")
        })

        root.addView(space(14))
        val note = label(
            "This is the first local dashboard build. Topic suggestions are starter examples, not live AI research. Automatic creation and publishing will only work after secure API credentials, channel authorization and the video-processing backend are configured.",
            13, false, 0xFF64748B.toInt()
        )
        root.addView(note)
    }

    private fun generateStarterTopic() {
        val topic = starterTopics[Random.nextInt(starterTopics.size)]
        topicView.text = topic
        prefs.edit().putString("last_topic", topic).apply()
        Toast.makeText(this, "Starter idea selected", Toast.LENGTH_SHORT).show()
    }

    private fun card(parent: LinearLayout): LinearLayout {
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(16), dp(16), dp(16))
            setBackgroundColor(0xFFFFFFFF.toInt())
        }
        val params = LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
        )
        params.bottomMargin = dp(2)
        parent.addView(box, params)
        return box
    }

    private fun label(text: String, size: Int, bold: Boolean, color: Int): TextView =
        TextView(this).apply {
            this.text = text
            textSize = size.toFloat()
            setTextColor(color)
            if (bold) setTypeface(typeface, android.graphics.Typeface.BOLD)
            setPadding(0, dp(4), 0, dp(7))
        }

    private fun actionButton(text: String, action: () -> Unit): Button =
        Button(this).apply {
            this.text = text
            isAllCaps = false
            setOnClickListener { action() }
        }

    private fun space(height: Int) = android.view.View(this).apply {
        layoutParams = LinearLayout.LayoutParams(1, dp(height))
    }

    private fun openUrl(url: String) {
        try {
            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
        } catch (_: Exception) {
            Toast.makeText(this, "Could not open link", Toast.LENGTH_SHORT).show()
        }
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()
}

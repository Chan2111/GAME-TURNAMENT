package com.gametournament.app

import android.app.Activity
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {
    private val bg = Color.rgb(12, 12, 22)
    private val purple = Color.rgb(133, 85, 255)
    private lateinit var content: LinearLayout
    private val prefs by lazy { getSharedPreferences("player_profile", MODE_PRIVATE) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (prefs.getString("display_name", null).isNullOrBlank()) showWelcome() else showHome()
    }

    private fun base(title: String, subtitle: String) {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(bg)
            setPadding(20, 28, 20, 20)
        }
        val scroll = ScrollView(this)
        content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(0, 0, 0, 24)
        }
        scroll.addView(content)
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))
        val nav = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER }
        listOf("Home", "Tournaments", "Profile").forEach { label ->
            nav.addView(Button(this).apply {
                text = label
                setTextColor(Color.WHITE)
                setBackgroundTintList(android.content.res.ColorStateList.valueOf(purple))
                setOnClickListener {
                    when (label) {
                        "Home" -> showHome()
                        "Tournaments" -> showTournaments()
                        else -> showProfile()
                    }
                }
            }, LinearLayout.LayoutParams(0, -2, 1f))
        }
        root.addView(nav)
        setContentView(root)
        addText(title, 28, Color.WHITE, true)
        addText(subtitle, 14, Color.LTGRAY, false)
        space(20)
    }

    private fun addText(value: String, size: Int, color: Int, bold: Boolean) {
        content.addView(TextView(this).apply {
            text = value
            textSize = size.toFloat()
            setTextColor(color)
            if (bold) setTypeface(typeface, Typeface.BOLD)
            setPadding(0, 5, 0, 5)
        })
    }

    private fun field(hintText: String): EditText {
        return EditText(this).apply {
            hint = hintText
            setHintTextColor(Color.LTGRAY)
            setTextColor(Color.WHITE)
            textSize = 16f
            setSingleLine(true)
            background = GradientDrawable().apply {
                setColor(Color.rgb(29, 27, 47))
                cornerRadius = 14f
                setStroke(1, Color.rgb(75, 62, 120))
            }
            setPadding(14, 12, 14, 12)
        }.also { content.addView(it, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = 12 }) }
    }

    private fun space(height: Int) { content.addView(TextView(this), LinearLayout.LayoutParams(1, height)) }

    private fun card(title: String, details: String, action: String, onClick: () -> Unit) {
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(16, 14, 16, 14)
            background = GradientDrawable().apply {
                setColor(Color.rgb(29, 27, 47))
                cornerRadius = 22f
                setStroke(1, Color.rgb(75, 62, 120))
            }
        }
        box.addView(TextView(this).apply {
            text = title; textSize = 19f; setTextColor(Color.WHITE)
            setTypeface(typeface, Typeface.BOLD)
        })
        box.addView(TextView(this).apply {
            text = details; textSize = 14f; setTextColor(Color.LTGRAY); setPadding(0, 8, 0, 12)
        })
        box.addView(Button(this).apply { text = action; setOnClickListener { onClick() } })
        content.addView(box, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = 14 })
    }

    private fun showWelcome() {
        base("GAME TOURNAMENT", "Create a local player profile to get started.")
        addText("Welcome, Player", 22, Color.WHITE, true)
        addText("No account password or OTP is needed in this preview. Your profile stays on this device.", 14, Color.LTGRAY, false)
        val name = field("Player display name")
        val uid = field("Game UID (optional)")
        Button(this).apply {
            text = "Create profile"
            setOnClickListener {
                val playerName = name.text.toString().trim()
                if (playerName.length < 2) {
                    Toast.makeText(this@MainActivity, "Enter a display name (at least 2 characters).", Toast.LENGTH_SHORT).show()
                } else {
                    prefs.edit().putString("display_name", playerName)
                        .putString("game_uid", uid.text.toString().trim()).apply()
                    showHome()
                }
            }
        }.also { content.addView(it) }
        space(12)
        addText("This is device-only profile setup, not online login yet. Never enter your game password, email password, OTP or UPI PIN here.", 13, Color.rgb(255, 205, 120), false)
    }

    private fun showHome() {
        val player = prefs.getString("display_name", "Player") ?: "Player"
        base("GAME TOURNAMENT", "Play fair. Compete free. Climb the leaderboard.")
        card("Welcome, $player", "Your esports community starts here. Browse free events and build your player profile.", "View tournaments") { showTournaments() }
        card("Featured games", "Free Fire MAX • BGMI • More games coming soon", "Browse games") { showTournaments() }
        addText("How it works", 20, Color.WHITE, true)
        addText("1. Create your player profile\n2. Choose a free tournament\n3. Join when the organiser publishes match details\n4. Results and points appear on the leaderboard", 15, Color.LTGRAY, false)
        space(12)
        addText("All tournaments in this starter app are free to enter. No deposits, paid entry, cash prizes or betting.", 13, Color.rgb(255, 205, 120), false)
    }

    private fun showTournaments() {
        base("Free tournaments", "Choose a game mode to see upcoming community events.")
        card("Free Fire MAX • Solo", "Free entry  |  1 player  |  Schedule to be announced", "View details") { showDetails("Free Fire MAX", "Solo") }
        card("Free Fire MAX • Squad", "Free entry  |  4 players  |  Schedule to be announced", "View details") { showDetails("Free Fire MAX", "Squad") }
        card("BGMI • Solo", "Free entry  |  1 player  |  Schedule to be announced", "View details") { showDetails("BGMI", "Solo") }
        card("BGMI • Squad", "Free entry  |  4 players  |  Schedule to be announced", "View details") { showDetails("BGMI", "Squad") }
    }

    private fun showDetails(game: String, mode: String) {
        base("Tournament details", "$game • $mode")
        addText("This is a preview event. The organiser has not published a date or room details yet.", 16, Color.LTGRAY, false)
        space(12)
        addText("Room ID and password will only be shared with approved participants close to match time. Never share account passwords or OTPs.", 14, Color.LTGRAY, false)
        space(18)
        Button(this).apply { text = "Back to tournaments"; setOnClickListener { showTournaments() } }.also { content.addView(it) }
    }

    private fun showProfile() {
        base("Player profile", "Your player identity")
        val name = prefs.getString("display_name", "Player") ?: "Player"
        val uid = prefs.getString("game_uid", "") ?: ""
        addText("Display name: $name", 18, Color.WHITE, true)
        addText("Game UID: ${if (uid.isBlank()) "Not added" else uid}", 15, Color.LTGRAY, false)
        space(12)
        Button(this).apply { text = "Edit profile"; setOnClickListener { editProfile() } }.also { content.addView(it) }
        Button(this).apply { text = "Reset local profile"; setOnClickListener {
            prefs.edit().clear().apply()
            showWelcome()
        } }.also { content.addView(it) }
        space(12)
        addText("Online login, cloud sync and verified identity are not connected yet. Only use a game UID; never provide game passwords or OTPs.", 13, Color.rgb(255, 205, 120), false)
    }

    private fun editProfile() {
        base("Edit profile", "Update the details saved on this phone.")
        val name = field("Player display name").apply { setText(prefs.getString("display_name", "")) }
        val uid = field("Game UID (optional)").apply { setText(prefs.getString("game_uid", "")) }
        Button(this).apply {
            text = "Save changes"
            setOnClickListener {
                val value = name.text.toString().trim()
                if (value.length < 2) Toast.makeText(this@MainActivity, "Enter a valid display name.", Toast.LENGTH_SHORT).show()
                else {
                    prefs.edit().putString("display_name", value).putString("game_uid", uid.text.toString().trim()).apply()
                    showProfile()
                }
            }
        }.also { content.addView(it) }
    }
}

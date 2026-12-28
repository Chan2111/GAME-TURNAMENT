package com.gametournament.app

import android.animation.ValueAnimator
import android.app.Activity
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.animation.AccelerateDecelerateInterpolator
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {
    private val bg = Color.rgb(8, 8, 18)
    private val panel = Color.rgb(23, 20, 42)
    private val purple = Color.rgb(139, 92, 246)
    private val cyan = Color.rgb(64, 220, 255)
    private lateinit var content: LinearLayout
    private val prefs by lazy { getSharedPreferences("player_profile", MODE_PRIVATE) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        showSplash()
    }

    private fun showSplash() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(28, 32, 28, 32)
            background = GradientDrawable(GradientDrawable.Orientation.TL_BR,
                intArrayOf(Color.rgb(8, 8, 22), Color.rgb(45, 18, 91), Color.rgb(9, 10, 25)))
        }
        val logo = TextView(this).apply {
            text = "✦"
            textSize = 76f
            gravity = Gravity.CENTER
            setTextColor(Color.WHITE)
            setTypeface(typeface, Typeface.BOLD)
        }
        val title = TextView(this).apply {
            text = "GAME\nTOURNAMENT"
            textSize = 30f
            gravity = Gravity.CENTER
            setTextColor(Color.WHITE)
            setTypeface(typeface, Typeface.BOLD)
            letterSpacing = 0.12f
        }
        val sub = TextView(this).apply {
            text = "PLAY FAIR  •  COMPETE FREE"
            textSize = 12f
            gravity = Gravity.CENTER
            setTextColor(cyan)
            letterSpacing = 0.16f
        }
        root.addView(logo)
        root.addView(title)
        root.addView(sub)
        setContentView(root)
        val animator = ValueAnimator.ofFloat(0.55f, 1f, 0.55f).apply {
            duration = 1150
            repeatCount = 2
            interpolator = AccelerateDecelerateInterpolator()
            addUpdateListener { logo.alpha = it.animatedValue as Float }
        }
        animator.start()
        root.postDelayed({
            if (prefs.getBoolean("active_session", false)) showHome() else showAuth()
        }, 1900)
    }

    private fun base(title: String, subtitle: String, showNav: Boolean = true) {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(bg)
            setPadding(18, 18, 18, 14)
        }
        val top = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        top.addView(TextView(this).apply {
            text = "✦  GAME TOURNAMENT"
            textSize = 17f
            setTextColor(Color.WHITE)
            setTypeface(typeface, Typeface.BOLD)
            letterSpacing = 0.04f
        }, LinearLayout.LayoutParams(0, -2, 1f))
        top.addView(Button(this).apply {
            text = "♧"
            isAllCaps = false
            setTextColor(Color.WHITE)
            setBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.rgb(43, 24, 75)))
            setOnClickListener { toast("You're all caught up!") }
        })
        top.addView(Button(this).apply {
            text = "⚙"
            isAllCaps = false
            setTextColor(Color.WHITE)
            setBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.rgb(43, 24, 75)))
            setOnClickListener { showProfile() }
        })
        root.addView(top)
        val scroll = ScrollView(this)
        content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(0, 12, 0, 24)
        }
        scroll.addView(content)
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))
        if (showNav) {
            val nav = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER
                setPadding(4, 8, 4, 4)
                background = rounded(Color.rgb(20, 14, 35), 20, Color.rgb(88, 43, 142))
            }
            listOf("⌂\nHome", "⚔\nEvents", "♜\nRanks", "●\nProfile").forEach { item ->
                nav.addView(Button(this).apply {
                    text = item
                    isAllCaps = false
                    textSize = 11f
                    setTextColor(Color.WHITE)
                    setPadding(2, 3, 2, 3)
                    setBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.rgb(30, 20, 52)))
                    setOnClickListener {
                        when (item.substringAfter("\n")) {
                            "Home" -> showHome()
                            "Events" -> showTournaments()
                            "Ranks" -> showLeaderboard()
                            else -> showProfile()
                        }
                    }
                }, LinearLayout.LayoutParams(0, -2, 1f).apply { setMargins(3, 0, 3, 0) })
            }
            root.addView(nav)
        }
        setContentView(root)
        addText(title, 26, Color.WHITE, true)
        addText(subtitle, 13, Color.LTGRAY, false)
        space(12)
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
            setHintTextColor(Color.rgb(160, 153, 181))
            setTextColor(Color.WHITE)
            textSize = 16f
            setSingleLine(true)
            background = rounded(panel, 16, Color.rgb(77, 61, 122))
            setPadding(16, 13, 16, 13)
        }.also { content.addView(it, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = 12 }) }
    }

    private fun rounded(color: Int, radius: Int, stroke: Int = color) =
        GradientDrawable().apply { setColor(color); cornerRadius = radius.toFloat(); setStroke(1, stroke) }

    private fun space(height: Int) { content.addView(View(this), LinearLayout.LayoutParams(1, height)) }

    private fun actionButton(label: String, onClick: () -> Unit) {
        content.addView(Button(this).apply {
            text = label
            isAllCaps = false
            textSize = 15f
            setTextColor(Color.WHITE)
            setBackgroundTintList(android.content.res.ColorStateList.valueOf(purple))
            setOnClickListener { onClick() }
        }, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = 10 })
    }

    private fun card(title: String, details: String, action: String, onClick: () -> Unit) {
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(17, 16, 17, 15)
            background = rounded(panel, 22, Color.rgb(76, 58, 125))
        }
        box.addView(TextView(this).apply {
            text = title; textSize = 19f; setTextColor(Color.WHITE)
            setTypeface(typeface, Typeface.BOLD)
        })
        box.addView(TextView(this).apply {
            text = details; textSize = 14f; setTextColor(Color.LTGRAY); setPadding(0, 8, 0, 10)
        })
        box.addView(Button(this).apply {
            text = action; isAllCaps = false
            setTextColor(Color.WHITE)
            setBackgroundTintList(android.content.res.ColorStateList.valueOf(purple))
            setOnClickListener { onClick() }
        })
        content.addView(box, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = 14 })
    }

    private fun section(title: String, subtitle: String = "") {
        addText(title.uppercase(), 17, Color.WHITE, true)
        if (subtitle.isNotBlank()) addText(subtitle, 12, Color.LTGRAY, false)
        space(5)
    }

    private fun promoCard(title: String, details: String, action: String, onClick: () -> Unit) {
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(18, 18, 18, 18)
            background = GradientDrawable(GradientDrawable.Orientation.TL_BR,
                intArrayOf(Color.rgb(75, 30, 135), Color.rgb(28, 19, 54))).apply {
                cornerRadius = 24f
                setStroke(2, Color.rgb(116, 72, 190))
            }
        }
        box.addView(TextView(this).apply {
            text = title
            textSize = 21f
            setTextColor(Color.WHITE)
            setTypeface(typeface, Typeface.BOLD)
        })
        box.addView(TextView(this).apply {
            text = details
            textSize = 13f
            setTextColor(Color.rgb(220, 210, 240))
            setPadding(0, 8, 0, 14)
        })
        box.addView(Button(this).apply {
            text = action
            isAllCaps = false
            setTextColor(Color.WHITE)
            setBackgroundTintList(android.content.res.ColorStateList.valueOf(purple))
            setOnClickListener { onClick() }
        })
        content.addView(box, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = 16 })
    }

    private fun showAuth() {
        base("Welcome, Player", "Sign in or create your player profile.", false)
        val hero = TextView(this).apply {
            text = "⚡\nENTER THE ARENA"
            gravity = Gravity.CENTER
            textSize = 25f
            setTextColor(Color.WHITE)
            setTypeface(typeface, Typeface.BOLD)
            background = GradientDrawable(GradientDrawable.Orientation.TL_BR,
                intArrayOf(Color.rgb(70, 35, 130), Color.rgb(24, 35, 75))).apply { cornerRadius = 24f }
            setPadding(12, 34, 12, 34)
        }
        content.addView(hero, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = 18 })
        val glow = ValueAnimator.ofFloat(0f, 1f).apply {
            duration = 1800
            repeatCount = ValueAnimator.INFINITE
            repeatMode = ValueAnimator.REVERSE
            interpolator = AccelerateDecelerateInterpolator()
            addUpdateListener { value ->
                val t = value.animatedValue as Float
                val start = if (t < 0.5f) Color.rgb(70, 35, 130) else Color.rgb(32, 45, 105)
                val end = if (t < 0.5f) Color.rgb(24, 35, 75) else Color.rgb(76, 30, 120)
                hero.background = GradientDrawable(GradientDrawable.Orientation.TL_BR, intArrayOf(start, end)).apply { cornerRadius = 24f }
            }
        }
        glow.start()
        addText("Animated esports welcome effect", 12, cyan, true)
        actionButton("LOGIN") { showLocalLogin() }
        actionButton("CREATE ACCOUNT") { showRegister() }
        addText("Preview mode: sign-in is stored only on this phone. Online accounts and password authentication are not connected yet.", 13, Color.rgb(255, 205, 120), false)
    }

    private fun showRegister() {
        base("Create account", "Choose a player name to set up this phone.")
        val name = field("Player display name")
        actionButton("CREATE PROFILE") {
            val value = name.text.toString().trim()
            if (value.length < 2) toast("Enter a name with at least 2 characters.")
            else {
                prefs.edit().putString("display_name", value).putBoolean("active_session", true).apply()
                showHome()
            }
        }
        actionButton("Back to login") { showAuth() }
        addText("No password, OTP, payment details or game account password is collected in this preview.", 13, Color.rgb(255, 205, 120), false)
    }

    private fun showLocalLogin() {
        base("Login", "Continue with the player profile saved on this device.")
        val name = field("Your saved player name")
        actionButton("CONTINUE") {
            val saved = prefs.getString("display_name", null)
            if (saved.isNullOrBlank()) toast("No local profile found. Please create an account first.")
            else if (name.text.toString().trim().equals(saved, ignoreCase = true)) { prefs.edit().putBoolean("active_session", true).apply(); showHome() }
            else toast("Player name does not match this device's saved profile.")
        }
        actionButton("Create new profile") { showRegister() }
        addText("This is local demo login, not online account authentication.", 13, Color.rgb(255, 205, 120), false)
    }

    private fun showHome() {
        val player = prefs.getString("display_name", "Player") ?: "Player"
        base("WELCOME BACK, $player", "Your esports journey starts here.")

        promoCard(
            "✦  PLAY. COMPETE. RISE.",
            "FREE COMMUNITY MATCHES  •  SOLO / DUO / SQUAD\nDiscover events, build your player profile and climb the community ranks.",
            "EXPLORE EVENTS  →"
        ) { showTournaments() }

        val stats = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        listOf("2\nGAMES", "3\nMODES", "FREE\nENTRY").forEach { stat ->
            stats.addView(TextView(this).apply {
                text = stat
                gravity = Gravity.CENTER
                textSize = 13f
                setTextColor(Color.WHITE)
                setTypeface(typeface, Typeface.BOLD)
                background = rounded(Color.rgb(25, 19, 43), 16, Color.rgb(87, 49, 128))
                setPadding(5, 14, 5, 14)
            }, LinearLayout.LayoutParams(0, -2, 1f).apply { setMargins(4, 0, 4, 0) })
        }
        content.addView(stats, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = 20 })

        section("Featured games", "Choose a game to see available community events.")
        card("🔥  FREE FIRE MAX", "Battle Royale  •  Clash Squad  •  Lone Wolf\nSolo, Duo and Squad community events", "VIEW EVENTS") { showTournaments() }
        card("🎯  BGMI", "Classic  •  TDM  •  Custom Room community events\nSolo, Duo and Squad", "VIEW EVENTS") { showTournaments() }

        section("Your player space")
        card("👤  PLAYER PROFILE", "Manage your display name and preferences. Your Game UID is requested only when joining an event.", "OPEN PROFILE") { showProfile() }

        section("How to play")
        val steps = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = rounded(Color.rgb(21, 16, 37), 18, Color.rgb(76, 45, 115))
            setPadding(14, 12, 14, 12)
        }
        listOf(
            "01   Pick a free tournament",
            "02   Read the event rules",
            "03   Submit your Game UID",
            "04   Wait for organiser confirmation"
        ).forEach { step ->
            steps.addView(TextView(this).apply {
                text = step
                textSize = 14f
                setTextColor(Color.WHITE)
                setPadding(2, 8, 2, 8)
            })
        }
        content.addView(steps)
        space(14)
        addText("FAIR PLAY  •  RESPECT  •  COMMUNITY", 12, cyan, true)
        addText("This app is for free community events only. No paid entry, deposits, betting or cash-prize features.", 12, Color.rgb(255, 205, 120), false)
    }

    private fun showLeaderboard() {
        base("Community ranks", "A fair-play points preview. No cash rewards.")
        val names = listOf("01   NovaPlayer      980 pts", "02   ShadowX          860 pts", "03   FrostByte          790 pts", "04   Your next rank     -- pts")
        names.forEachIndexed { index, name ->
            val tint = if (index == 0) Color.rgb(92, 52, 24) else panel
            content.addView(TextView(this).apply {
                text = name
                textSize = 15f
                setTextColor(Color.WHITE)
                setPadding(16, 18, 16, 18)
                background = rounded(tint, 16, Color.rgb(98, 65, 145))
            }, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = 9 })
        }
        addText("Points and ranks are demo placeholders until a verified tournament backend is connected.", 12, Color.rgb(255, 205, 120), false)
    }

    private fun showTournaments() {
        base("Choose your event", "Free community tournaments.")
        card("FREE FIRE MAX • SOLO", "1 player  •  Free entry", "VIEW EVENT") { showDetails("Free Fire MAX", "Solo") }
        card("FREE FIRE MAX • DUO", "2 players  •  Free entry", "VIEW EVENT") { showDetails("Free Fire MAX", "Duo") }
        card("FREE FIRE MAX • SQUAD", "4 players  •  Free entry", "VIEW EVENT") { showDetails("Free Fire MAX", "Squad") }
        card("BGMI • SOLO", "1 player  •  Free entry", "VIEW EVENT") { showDetails("BGMI", "Solo") }
        card("BGMI • DUO", "2 players  •  Free entry", "VIEW EVENT") { showDetails("BGMI", "Duo") }
        card("BGMI • SQUAD", "4 players  •  Free entry", "VIEW EVENT") { showDetails("BGMI", "Squad") }
        card("COMMUNITY SCRIMS", "Practice matches  •  Free to join  •  Friendly play", "VIEW EVENT") { showDetails("Community Scrims", "Practice") }
    }

    private fun showDetails(game: String, mode: String) {
        base("Tournament details", "$game  •  $mode")
        addText("Free community event preview", 16, cyan, true)
        addText("To request a place, enter your Game UID below. It is required only here and is not shown on the Home screen.", 14, Color.LTGRAY, false)
        space(12)
        val uid = field("Required Game UID / Player ID")
        actionButton("JOIN FREE TOURNAMENT") {
            val value = uid.text.toString().trim()
            if (value.isBlank()) toast("Game UID is required to join this tournament.")
            else {
                prefs.edit().putString("last_game_uid", value).putString("last_game", game).putString("last_mode", mode).apply()
                toast("Join request saved on this phone. Organiser approval is not connected yet.")
            }
        }
        addText("Room ID and password are not available in this preview. Never share your game password, OTP or account login.", 13, Color.rgb(255, 205, 120), false)
    }

    private fun showProfile() {
        base("Player profile", "Your public player name")
        addText(prefs.getString("display_name", "Player") ?: "Player", 21, Color.WHITE, true)
        addText("Game UID is kept off this screen and only requested when joining a tournament.", 14, Color.LTGRAY, false)
        space(10)
        actionButton("EDIT DISPLAY NAME") { editProfile() }
        actionButton("LOG OUT") { prefs.edit().putBoolean("active_session", false).apply(); showAuth() }
        actionButton("RESET LOCAL PROFILE") {
            prefs.edit().clear().apply()
            showAuth()
        }
    }

    private fun editProfile() {
        base("Edit player name", "Change the name shown in your profile.")
        val name = field("New display name").apply { setText(prefs.getString("display_name", "")) }
        actionButton("SAVE CHANGES") {
            val value = name.text.toString().trim()
            if (value.length < 2) toast("Enter a valid display name.")
            else { prefs.edit().putString("display_name", value).apply(); showProfile() }
        }
    }

    private fun toast(message: String) = Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
}

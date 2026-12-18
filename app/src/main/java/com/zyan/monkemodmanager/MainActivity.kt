package com.zyan.monkemodmanager

import android.app.Activity
import android.app.DownloadManager
import android.content.Context
import android.net.Uri
import android.os.Bundle
import android.os.Environment
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import org.json.JSONArray
import java.net.HttpURLConnection
import java.net.URL
import java.util.concurrent.Executors

class MainActivity : Activity() {
    private val worker = Executors.newSingleThreadExecutor()
    private lateinit var content: LinearLayout
    private lateinit var status: TextView
    private lateinit var repoInput: EditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val scroll = ScrollView(this)
        content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(28, 32, 28, 32)
            setBackgroundColor(0xFF171923.toInt())
        }
        scroll.addView(content)
        setContentView(scroll)

        text("MONKE MOD MANAGER", 26, 0xFFFFFFFF.toInt(), true)
        text("Android companion - Quest-friendly download browser", 14, 0xFFB8C0D9.toInt())
        space(18)
        text("GitHub repository", 16, 0xFFFFFFFF.toInt(), true)
        repoInput = EditText(this).apply {
            setSingleLine(true)
            hint = "owner/repository"
            setText("DeadlyKitten/MonkeModManager")
            setTextColor(0xFFFFFFFF.toInt())
            setHintTextColor(0xFF9AA3B8.toInt())
        }
        content.addView(repoInput, match())
        val load = Button(this).apply {
            text = "LOAD RELEASES"
            setOnClickListener { loadReleases() }
        }
        content.addView(load, match())
        status = TextView(this).apply {
            setTextColor(0xFFFFD479.toInt())
            textSize = 14f
        }
        content.addView(status, match())
        space(14)
        text("Important compatibility note", 18, 0xFFFFD479.toInt(), true)
        text(
            "The supplied 2021 Windows Forms manager is for PC/Steam mods, not Quest Android mods. " +
                "Use repositories that explicitly publish Quest/Android-compatible releases.",
            14,
            0xFFE2E5EF.toInt()
        )
        space(18)
        text("Releases", 20, 0xFFFFFFFF.toInt(), true)
    }

    private fun loadReleases() {
        val repo = repoInput.text.toString().trim().trim('/')
        if (!repo.matches(Regex("[A-Za-z0-9_.-]+/[A-Za-z0-9_.-]+"))) {
            status.text = "Enter a repository as owner/name."
            return
        }

        status.text = "Loading releases..."
        worker.execute {
            try {
                val conn = URL("https://api.github.com/repos/$repo/releases?per_page=20")
                    .openConnection() as HttpURLConnection
                conn.setRequestProperty("Accept", "application/vnd.github+json")
                conn.setRequestProperty("User-Agent", "MonkeModManager-Android")
                conn.connectTimeout = 15000
                conn.readTimeout = 20000
                val code = conn.responseCode
                if (code !in 200..299) {
                    throw Exception("GitHub returned HTTP $code. Check the repository name or rate limit.")
                }

                val json = JSONArray(conn.inputStream.bufferedReader().use { it.readText() })
                runOnUiThread {
                    while (content.childCount > 12) {
                        content.removeViewAt(content.childCount - 1)
                    }
                    if (json.length() == 0) {
                        status.text = "No published releases found."
                    } else {
                        status.text = "Found ${json.length()} release(s). Tap an asset to download it."
                    }

                    for (i in 0 until json.length()) {
                        val release = json.getJSONObject(i)
                        val name = release.optString("name").ifBlank { release.optString("tag_name") }
                        val assets = release.optJSONArray("assets") ?: JSONArray()
                        val card = LinearLayout(this).apply {
                            orientation = LinearLayout.VERTICAL
                            setPadding(18, 14, 18, 14)
                            setBackgroundColor(0xFF272C3A.toInt())
                        }
                        card.addView(TextView(this).apply {
                            text = name
                            textSize = 17f
                            setTextColor(0xFFFFFFFF.toInt())
                        }, match())
                        card.addView(TextView(this).apply {
                            text = release.optString("tag_name") +
                                if (release.optBoolean("prerelease")) " - prerelease" else ""
                            textSize = 12f
                            setTextColor(0xFFB8C0D9.toInt())
                        }, match())

                        if (assets.length() == 0) {
                            card.addView(TextView(this).apply {
                                text = "No downloadable assets"
                                setTextColor(0xFFE2E5EF.toInt())
                            }, match())
                        }

                        for (j in 0 until assets.length()) {
                            val asset = assets.getJSONObject(j)
                            val assetName = asset.optString("name")
                            val url = asset.optString("browser_download_url")
                            card.addView(Button(this).apply {
                                text = "DOWNLOAD  $assetName"
                                isEnabled = url.startsWith("https://")
                                setOnClickListener { enqueueDownload(url, assetName) }
                            }, match())
                        }

                        val lp = LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.WRAP_CONTENT
                        )
                        lp.topMargin = 12
                        content.addView(card, lp)
                    }
                }
                conn.disconnect()
            } catch (e: Exception) {
                runOnUiThread { status.text = e.message ?: "Could not load releases." }
            }
        }
    }

    private fun enqueueDownload(url: String, name: String) {
        try {
            val request = DownloadManager.Request(Uri.parse(url))
                .setTitle(name)
                .setDescription("Downloading GitHub release asset")
                .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                .setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, name)
                .setAllowedOverMetered(true)
                .setAllowedOverRoaming(false)
            (getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager).enqueue(request)
            status.text = "Download started: $name"
        } catch (e: Exception) {
            status.text = "Download failed: ${e.message}"
        }
    }

    private fun text(value: String, size: Int, color: Int, bold: Boolean = false) {
        val v = TextView(this).apply {
            text = value
            textSize = size.toFloat()
            setTextColor(color)
            if (bold) {
                setTypeface(null, android.graphics.Typeface.BOLD)
            }
        }
        content.addView(v, match())
    }

    private fun space(height: Int) {
        content.addView(
            android.view.View(this),
            LinearLayout.LayoutParams(1, height)
        )
    }

    private fun match() =
        LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )

    override fun onDestroy() {
        super.onDestroy()
        worker.shutdown()
    }
}

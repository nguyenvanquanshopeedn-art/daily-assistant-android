package com.dailyassistant.app

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.view.Gravity
import android.view.ViewGroup
import android.widget.*
import android.app.AlertDialog
import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

import com.google.android.libraries.ads.mobile.sdk.MobileAds
import com.google.android.libraries.ads.mobile.sdk.initialization.InitializationConfig
import com.google.android.libraries.ads.mobile.sdk.banner.AdView
import com.google.android.libraries.ads.mobile.sdk.banner.AdSize
import com.google.android.libraries.ads.mobile.sdk.banner.BannerAdRequest
import com.google.android.libraries.ads.mobile.sdk.banner.AdLoadCallback
import com.google.android.libraries.ads.mobile.sdk.banner.BannerAd
import com.google.android.libraries.ads.mobile.sdk.common.LoadAdError

class MainActivity : Activity() {

    private lateinit var taskList: LinearLayout
    private lateinit var taskInput: EditText
    private lateinit var adContainer: FrameLayout

    private val tasks = mutableListOf<Pair<String, Boolean>>()

    private val testAppId =
        "ca-app-pub-3940256099942544~3347511713"

    private val testBannerId =
        "ca-app-pub-3940256099942544/9214589741"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        loadTasks()
        createInterface()
        initializeAds()
    }

    private fun createInterface() {

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 28, 24, 12)
            setBackgroundColor(Color.rgb(245, 248, 252))
        }

        val title = TextView(this).apply {
            text = "Daily Assistant"
            textSize = 27f
            setTextColor(Color.rgb(25, 55, 85))
            gravity = Gravity.CENTER
        }

        val subtitle = TextView(this).apply {
            text = "Trợ lý công việc mỗi ngày"
            textSize = 16f
            gravity = Gravity.CENTER
        }

        taskInput = EditText(this).apply {
            hint = "Nhập công việc mới..."
            textSize = 16f
        }

        val addButton = Button(this).apply {
            text = "THÊM CÔNG VIỆC"
            setOnClickListener {
                val value = taskInput.text.toString().trim()

                if (value.isNotEmpty()) {
                    tasks.add(value to false)
                    taskInput.text.clear()
                    saveTasks()
                    showTasks()
                } else {
                    Toast.makeText(
                        this@MainActivity,
                        "Vui lòng nhập công việc",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }

        val scroll = ScrollView(this)

        taskList = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }

        scroll.addView(taskList)

        adContainer = FrameLayout(this)

        root.addView(title)
        root.addView(subtitle)
        root.addView(taskInput)
        root.addView(addButton)

        root.addView(
            scroll,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
        )

        root.addView(
            adContainer,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        )

        setContentView(root)

        showTasks()
    }

    private fun showTasks() {

        taskList.removeAllViews()

        val completed = tasks.count { it.second }

        val summary = TextView(this).apply {
            text = "Tổng: ${tasks.size} | Hoàn thành: $completed"
            textSize = 17f
            setPadding(8, 16, 8, 16)
        }

        taskList.addView(summary)

        tasks.forEachIndexed { index, task ->

            val check = CheckBox(this).apply {
                text = task.first
                isChecked = task.second
                textSize = 16f

                setOnCheckedChangeListener { _, checked ->
                    tasks[index] = task.first to checked
                    saveTasks()
                    showTasks()
                }

                setOnLongClickListener {
                    tasks.removeAt(index)
                    saveTasks()
                    showTasks()
                    true
                }
            }

            taskList.addView(check)
        }
    }

    private fun saveTasks() {

        val array = JSONArray()

        tasks.forEach { task ->
            val item = JSONObject()
            item.put("name", task.first)
            item.put("done", task.second)
            array.put(item)
        }

        getSharedPreferences(
            "daily_assistant",
            Context.MODE_PRIVATE
        ).edit()
            .putString("tasks", array.toString())
            .apply()
    }

    private fun loadTasks() {

        val data = getSharedPreferences(
            "daily_assistant",
            Context.MODE_PRIVATE
        ).getString("tasks", "[]") ?: "[]"

        val array = JSONArray(data)

        for (i in 0 until array.length()) {
            val item = array.getJSONObject(i)

            tasks.add(
                item.getString("name") to
                item.getBoolean("done")
            )
        }
    }

    private fun initializeAds() {

        Thread {
            MobileAds.initialize(
                this,
                InitializationConfig.Builder(testAppId).build()
            ) {
                runOnUiThread {
                    loadBanner()
                }
            }
        }.start()
    }

    private fun loadBanner() {

        val widthDp = (
            resources.displayMetrics.widthPixels /
            resources.displayMetrics.density
        ).toInt()

        val adSize = AdSize.getLargeAnchoredAdaptiveBannerAdSize(
            this,
            widthDp
        )

        val adView = AdView(this)

        val request = BannerAdRequest.Builder(
            testBannerId,
            adSize
        ).build()

        adView.loadAd(
            request,
            object : AdLoadCallback<BannerAd> {

                override fun onAdLoaded(ad: BannerAd) {
                    adContainer.removeAllViews()
                    adContainer.addView(adView)
                }

                override fun onAdFailedToLoad(
                    error: LoadAdError
                ) {
                    Toast.makeText(
                        this@MainActivity,
                        "Chưa tải được quảng cáo thử nghiệm",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        )
    }

    override fun onDestroy() {
        if (::adContainer.isInitialized) {
            val ad = adContainer.getChildAt(0)
            if (ad is AdView) {
                ad.destroy()
            }
        }
        super.onDestroy()
    }
}

package tj.soni.turbomode

import android.app.Service
import android.app.NotificationManager
import android.content.Intent
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.provider.Settings
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.LinearLayout
import android.widget.TextView
import kotlin.math.abs

class FloatingMenuService : Service() {

    private lateinit var windowManager: WindowManager
    private lateinit var params: WindowManager.LayoutParams

    private var floatingView: LinearLayout? = null
    private var handle: TextView? = null
    private var menu: LinearLayout? = null
    private var dndButton: TextView? = null
    private var timerLabel: TextView? = null
    private var timerButton: TextView? = null

    private var menuVisible = false
    private var dragging = false

    private val touchSlop = 10
    private val timerHandler = Handler(Looper.getMainLooper())

    private var timerRunning = false
    private var elapsedBeforeStart = 0L
    private var timerStartedAt = 0L

    private val timerRunnable = object : Runnable {
        override fun run() {
            if (timerRunning) {
                refreshTimer()
                timerHandler.postDelayed(this, 1000)
            }
        }
    }

    private val notificationManager: NotificationManager
        get() = getSystemService(NOTIFICATION_SERVICE) as NotificationManager

    override fun onCreate() {
        super.onCreate()

        if (!Settings.canDrawOverlays(this)) {
            stopSelf()
            return
        }

        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
        createFloatingMenu()
    }

    private fun createFloatingMenu() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(5, 5, 5, 5)
            background = GradientDrawable().apply {
                setColor(Color.rgb(20, 24, 38))
                cornerRadius = 24f
                setStroke(2, Color.rgb(255, 48, 79))
            }
        }

        handle = makeItem("T", 22).apply {
            gravity = Gravity.CENTER
            setPadding(15, 10, 15, 10)
            alpha = 0.72f
        }

        root.addView(handle)

        menu = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            visibility = View.GONE
        }

        menu?.addView(makeItem("TURBOMODE").apply {
            setOnClickListener {
                val intent = packageManager.getLaunchIntentForPackage(packageName)
                intent?.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                if (intent != null) startActivity(intent)
            }
        })

        timerLabel = makeItem("GAME TIME: 00:00:00", 13)
        menu?.addView(timerLabel)

        timerButton = makeItem("START TIMER").apply {
            setTextColor(Color.rgb(80, 230, 150))
            setOnClickListener {
                toggleTimer()
            }
        }
        menu?.addView(timerButton)

        menu?.addView(makeItem("RESET TIMER").apply {
            setOnClickListener {
                resetTimer()
            }
        })

        dndButton = makeItem("DND: CHECKING").apply {
            setOnClickListener {
                toggleDnd()
            }
        }
        menu?.addView(dndButton)

        menu?.addView(makeItem("DND SETTINGS").apply {
            setOnClickListener {
                openDndSettings()
            }
        })

        menu?.addView(makeItem("CLOSE MENU").apply {
            setOnClickListener {
                menuVisible = false
                updateMenu()
                snapToEdge()
            }
        })

        menu?.addView(makeItem("TURN OFF").apply {
            setTextColor(Color.rgb(255, 70, 90))
            setOnClickListener {
                stopSelf()
            }
        })

        root.addView(menu)

        floatingView = root

        params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
            else
                WindowManager.LayoutParams.TYPE_PHONE,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = 20
            y = 300
        }

        handle?.setOnTouchListener { _, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    dragging = false
                    startX = params.x
                    startY = params.y
                    touchX = event.rawX
                    touchY = event.rawY
                    true
                }

                MotionEvent.ACTION_MOVE -> {
                    val dx = (event.rawX - touchX).toInt()
                    val dy = (event.rawY - touchY).toInt()

                    if (abs(dx) > touchSlop || abs(dy) > touchSlop) {
                        dragging = true
                    }

                    if (dragging) {
                        params.x = (startX + dx).coerceAtLeast(0)
                        params.y = (startY + dy).coerceAtLeast(0)
                        updateOverlay()
                    }
                    true
                }

                MotionEvent.ACTION_UP -> {
                    if (dragging) {
                        snapToEdge()
                    } else {
                        menuVisible = !menuVisible
                        updateMenu()
                    }
                    true
                }

                else -> true
            }
        }

        windowManager.addView(root, params)
        refreshDndLabel()
        refreshTimer()
    }

    private var startX = 0
    private var startY = 0
    private var touchX = 0f
    private var touchY = 0f

    private fun makeItem(text: String, size: Int = 13): TextView {
        return TextView(this).apply {
            this.text = text
            textSize = size.toFloat()
            setTextColor(Color.WHITE)
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
            setPadding(14, 12, 14, 12)
        }
    }

    private fun toggleTimer() {
        if (timerRunning) {
            elapsedBeforeStart += System.currentTimeMillis() - timerStartedAt
            timerRunning = false
            timerHandler.removeCallbacks(timerRunnable)
        } else {
            timerStartedAt = System.currentTimeMillis()
            timerRunning = true
            timerHandler.post(timerRunnable)
        }

        refreshTimer()
    }

    private fun resetTimer() {
        timerRunning = false
        timerHandler.removeCallbacks(timerRunnable)
        elapsedBeforeStart = 0L
        timerStartedAt = 0L
        refreshTimer()
    }

    private fun refreshTimer() {
        val elapsed = elapsedBeforeStart +
            if (timerRunning) System.currentTimeMillis() - timerStartedAt else 0L

        val totalSeconds = elapsed / 1000
        val hours = totalSeconds / 3600
        val minutes = (totalSeconds % 3600) / 60
        val seconds = totalSeconds % 60

        timerLabel?.text = String.format(
            java.util.Locale.US,
            "GAME TIME: %02d:%02d:%02d",
            hours, minutes, seconds
        )

        timerButton?.text = if (timerRunning) "PAUSE TIMER" else "START TIMER"
        timerButton?.setTextColor(
            if (timerRunning) Color.rgb(255, 190, 70)
            else Color.rgb(80, 230, 150)
        )
    }

    private fun toggleDnd() {
        if (!notificationManager.isNotificationPolicyAccessGranted) {
            openDndSettings()
            return
        }

        try {
            val current = notificationManager.currentInterruptionFilter
            notificationManager.setInterruptionFilter(
                if (current == NotificationManager.INTERRUPTION_FILTER_ALL) {
                    NotificationManager.INTERRUPTION_FILTER_PRIORITY
                } else {
                    NotificationManager.INTERRUPTION_FILTER_ALL
                }
            )
            refreshDndLabel()
        } catch (_: SecurityException) {
            openDndSettings()
        } catch (_: Exception) {
            dndButton?.text = "DND: ERROR"
        }
    }

    private fun refreshDndLabel() {
        val granted = notificationManager.isNotificationPolicyAccessGranted

        if (!granted) {
            dndButton?.text = "DND: ALLOW ACCESS"
            return
        }

        dndButton?.text =
            if (notificationManager.currentInterruptionFilter ==
                NotificationManager.INTERRUPTION_FILTER_ALL
            ) "DND: OFF — TAP ON"
            else "DND: ON — TAP OFF"
    }

    private fun openDndSettings() {
        val intent = Intent(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS)
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        startActivity(intent)
    }

    private fun updateOverlay() {
        floatingView?.let {
            try {
                windowManager.updateViewLayout(it, params)
            } catch (_: Exception) {
            }
        }
    }

    private fun updateMenu() {
        menu?.visibility = if (menuVisible) View.VISIBLE else View.GONE

        handle?.apply {
            alpha = if (menuVisible) 1f else 0.48f
            textSize = if (menuVisible) 22f else 19f
        }

        if (menuVisible) {
            refreshDndLabel()
            refreshTimer()
        }

        floatingView?.setPadding(
            if (menuVisible) 8 else 3,
            if (menuVisible) 8 else 3,
            if (menuVisible) 8 else 3,
            if (menuVisible) 8 else 3
        )

        updateOverlay()
    }

    private fun snapToEdge() {
        val view = floatingView ?: return
        val screenWidth = resources.displayMetrics.widthPixels
        val viewWidth = view.width.coerceAtLeast(1)

        params.x = if (params.x + viewWidth / 2 < screenWidth / 2) {
            0
        } else {
            screenWidth - viewWidth
        }.coerceAtLeast(0)

        updateOverlay()
    }

    override fun onDestroy() {
        timerHandler.removeCallbacks(timerRunnable)

        floatingView?.let {
            try {
                windowManager.removeView(it)
            } catch (_: Exception) {
            }
        }

        floatingView = null
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}

package io.github.muserooms.ui

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import android.graphics.Matrix
import android.graphics.Outline
import android.graphics.SurfaceTexture
import android.graphics.drawable.GradientDrawable
import android.media.MediaPlayer
import android.view.Surface
import android.view.TextureView
import android.view.View
import android.view.ViewOutlineProvider
import android.widget.FrameLayout
import android.widget.ImageView
import io.github.muserooms.R
import io.github.muserooms.screen.ScreenGeometry
import java.io.File

/**
 * The standby scene, all of it made by Muse: a looping video (or a picture) of Muse in
 * a room, centre-cropped to fill the panel, plus one-shot action clips Muse made that
 * play over it and hand back to the loop. Until Muse has made a scene, the official
 * idle clip plays in a round frame instead. One video decoder is used at a time.
 * The scene is in screen px; the round frame follows the app's scale ([geo]).
 */
class RoomView @JvmOverloads constructor(
    context: Context,
    private val geo: ScreenGeometry = ScreenGeometry.current,
) : FrameLayout(context) {
    private companion object {
        /** Blend when a clip starts or ends: short enough that two poses never show at once. */
        const val CLIP_SWAP_MS = 140L
        /** How often the watchdog checks that the clip is still moving. */
        const val WATCH_MS = 3_000L
        const val TAG = "MuseRoomsRoom"
        /** The round frame's size in design units. */
        const val CIRCLE = 400
        /** The centred circle: 288 units across from y 80, clear of the notice line under it (y 400). */
        private const val CENTRED_SCALE = 0.72f
        private const val CENTRED_TOP = 80
    }

    private var lastPos = -1
    private var stuckTicks = 0
    /** Set once the player has started; a clip still preparing is not "stuck". */
    private var started = false
    private var preparingSince = 0L
    /** Until when an errored clip waits before it is tried again (the error backoff). */
    private var retryAt = 0L
    private var freezeSince = 0L

    // Sometimes the decoder stops handing out frames without an error and Muse stands still.
    // Every few seconds, check that playback moves on; if it has not for two checks, start it again.
    private val watchdog = object : Runnable {
        override fun run() {
            postDelayed(this, WATCH_MS)
            if (!active) { lastPos = -1; stuckTicks = 0; return }
            val now = android.os.SystemClock.uptimeMillis()
            if (freeze.visibility == View.VISIBLE) {
                if (freezeSince == 0L) freezeSince = now
                else if (now - freezeSince > 6_000L && player != null) {
                    android.util.Log.w(TAG, "Held frame stayed up; letting the clip show")
                    releaseFreeze(CLIP_SWAP_MS)
                }
            } else freezeSince = 0L
            val p = player
            if (p == null) {
                if (wantsPlayer() && now >= retryAt) { android.util.Log.w(TAG, "No player while a clip should play; starting it"); refresh() }
                lastPos = -1; stuckTicks = 0; return
            }
            if (!started) {
                // Give a slow prepare (a big clip on this SoC) plenty of time before calling it stuck.
                if (now - preparingSince < 20_000L) return
                android.util.Log.w(TAG, "Clip never started (${playerFile?.name}); trying again")
                stopPlayer(); carryPosMs = -1; refresh(); return
            }
            val pos = runCatching { if (p.isPlaying) p.currentPosition else -2 }.getOrDefault(-2)
            if (pos == -2 || pos == lastPos) stuckTicks++ else stuckTicks = 0
            lastPos = pos
            if (stuckTicks >= 2) {
                android.util.Log.w(TAG, "Clip stopped moving at ${pos}ms (${playerFile?.name}); restarting it")
                stuckTicks = 0; lastPos = -1
                stopPlayer()
                // Start from the top: carrying the frozen position over would stop at the same frame.
                carryPosMs = -1
                refresh()
            }
        }
    }

    private fun wantsPlayer(): Boolean =
        action != null || (scene != null && (stateLoop != null || sceneIsVideo)) || (scene == null && idleClip != null)

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        removeCallbacks(watchdog)
        postDelayed(watchdog, WATCH_MS)
    }

    override fun onDetachedFromWindow() {
        removeCallbacks(watchdog)
        markPulse.cancel()
        super.onDetachedFromWindow()
    }

    /** The default room background; Muse's round frame stands there until a scene is made. */
    private val backdrop = ImageView(context).apply {
        setImageResource(R.drawable.room_empty)
        scaleType = ImageView.ScaleType.MATRIX
    }
    // Not opaque: a scene moved over shows the room's edge colour behind it, not black.
    private val video = TextureView(context).apply { isOpaque = false }
    private val picture = ImageView(context).apply {
        scaleType = ImageView.ScaleType.MATRIX
        visibility = View.GONE
    }
    /** The last frame, held on top while the decoder switches clips, then faded away. */
    private val freeze = ImageView(context).apply {
        scaleType = ImageView.ScaleType.FIT_XY
        visibility = View.GONE
    }
    /** Behind the avatar (its media has a white background). */
    private val circleFilled = GradientDrawable().apply {
        shape = GradientDrawable.OVAL
        setColor(Color.WHITE)
        // A hairline, so the white frame still has an edge against the white wall and the floor.
        setStroke(2, 0x1F1B2338)
    }
    /** While the avatar is still coming: a faint ring on the white room. */
    private val circleWaiting = GradientDrawable().apply {
        shape = GradientDrawable.OVAL
        setColor(0x0A1B2338)
        setStroke(3, 0x261B2338)
    }
    private val circle = FrameLayout(context).apply {
        background = circleFilled
        outlineProvider = object : ViewOutlineProvider() {
            override fun getOutline(view: View, outline: Outline) = outline.setOval(0, 0, view.width, view.height)
        }
        clipToOutline = true
        visibility = View.GONE
    }
    private val circleStill = ImageView(context).apply {
        setImageResource(R.drawable.default_muse_avatar)
        scaleType = ImageView.ScaleType.FIT_CENTER
    }
    private val circleVideo = TextureView(context).apply { isOpaque = false }
    /** Muse's mark, breathing in the ring while the avatar downloads. */
    private val circleMark = ImageView(context).apply {
        setImageResource(R.drawable.ic_wave)
        scaleType = ImageView.ScaleType.FIT_CENTER
        visibility = View.GONE
    }
    private val markPulse = android.animation.ObjectAnimator.ofFloat(circleMark, View.ALPHA, 1f, 0.3f).apply {
        duration = 900L
        repeatMode = android.animation.ValueAnimator.REVERSE
        repeatCount = android.animation.ValueAnimator.INFINITE
    }
    /** Whether there is an avatar (still or clip) to put in the round frame. */
    private var hasAvatar = false
    /** The avatar is being fetched; the round frame shows the waiting ring until it comes. */
    private var loading = false

    private var player: MediaPlayer? = null
    private var playerFile: File? = null
    private var playerTarget: TextureView? = null
    private var active = false
    private var inCall = false

    private var scene: File? = null
    private var sceneIsVideo = false
    private var sceneStamp = 0L
    private var idleClip: File? = null
    private var action: File? = null
    /** A loop Muse made for the current call state (listening, thinking, speaking). */
    private var stateLoop: File? = null

    init {
        setBackgroundColor(0xFF11172E.toInt())
        addView(backdrop, LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT))
        addView(video, LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT))
        addView(picture, LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT))
        addView(freeze, LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT))
        circle.addView(circleStill, LayoutParams(364, 364).apply { leftMargin = 18; topMargin = 36 })
        circle.addView(circleVideo, LayoutParams(364, 364).apply { leftMargin = 18; topMargin = 36 })
        circle.addView(circleMark, LayoutParams(112, 112).apply { gravity = android.view.Gravity.CENTER })
        // Laid out in design units and scaled to the screen from its top left corner.
        addView(circle, LayoutParams(CIRCLE, CIRCLE))
        circle.pivotX = 0f
        circle.pivotY = 0f
        circle.scaleX = geo.scale
        circle.scaleY = geo.scale
        placeCircle()
        val listener = object : TextureView.SurfaceTextureListener {
            override fun onSurfaceTextureAvailable(st: SurfaceTexture, w: Int, h: Int) = refresh()
            override fun onSurfaceTextureSizeChanged(st: SurfaceTexture, w: Int, h: Int) = fitPlaying()
            override fun onSurfaceTextureDestroyed(st: SurfaceTexture): Boolean {
                stopPlayer()
                return true
            }
            override fun onSurfaceTextureUpdated(st: SurfaceTexture) {}
        }
        video.surfaceTextureListener = listener
        circleVideo.surfaceTextureListener = listener
    }

    val hasScene: Boolean get() = scene != null
    /** Changes whenever the room behind changes (another scene, a remade one, or the empty room). */
    val sceneKey: Long get() = scene?.let { it.path.hashCode().toLong() * 31 + sceneStamp } ?: -1L

    /** With no room yet and nothing else on screen, Muse stands in the middle (the notice line says how to get a room). */
    var centred = false
        private set

    fun setCentred(on: Boolean) {
        centred = on
    }

    // Nothing inside reacts to touch: a tap on the scene is the screen's "talk" gesture,
    // and a sideways drag looks around a scene wider than the panel.
    override fun onInterceptTouchEvent(ev: android.view.MotionEvent) = true

    /** Width over height of what fills the panel; scenes are 3:1 panoramas, so they pan. */
    private var contentAspect = 2f
    /** Sideways offset of the scene in px; positive shows more of its left side. */
    private var pan = 0f
    /** Where the scene rests: centred, or moved over to make room for a widget. */
    private var restPan = 0f
    private var panAnim: android.animation.ValueAnimator? = null
    /** Where the scene rests now (see [setRestShift]). */
    val restShift: Float get() = restPan
    private var downX = 0f
    private var downPan = 0f
    private var dragging = false
    private var velocity: android.view.VelocityTracker? = null
    private val slop = android.view.ViewConfiguration.get(context).scaledTouchSlop
    private val backToRest = Runnable { animatePan(restPan, 1400L) }

    private fun panRange(): Float {
        if (height == 0) return 0f
        // The empty room is a 3:1 panorama too, so it slides the same way as Muse's rooms.
        val aspect = if (scene == null) 3f else contentAspect
        return maxOf(0f, (height * aspect - width) / 2f)
    }
    /** Muse can always be moved over to its place; a scene too narrow for that shows its edge colour beyond. */
    private fun panLimit(): Float = maxOf(panRange(), kotlin.math.abs(restPan))

    @android.annotation.SuppressLint("ClickableViewAccessibility")
    override fun onTouchEvent(ev: android.view.MotionEvent): Boolean {
        when (ev.actionMasked) {
            android.view.MotionEvent.ACTION_DOWN -> {
                downX = ev.x; downPan = pan; dragging = false
                panAnim?.cancel()
                removeCallbacks(backToRest)
                velocity?.recycle()
                velocity = android.view.VelocityTracker.obtain().also { it.addMovement(ev) }
            }
            android.view.MotionEvent.ACTION_MOVE -> {
                velocity?.addMovement(ev)
                val dx = ev.x - downX
                if (!dragging && kotlin.math.abs(dx) > slop && (panRange() > 0f || snapStops?.invoke() != null)) {
                    dragging = true
                    onDrag?.invoke(true)
                }
                if (dragging) setPan((downPan + dx).coerceIn(-panLimit(), panLimit()))
            }
            android.view.MotionEvent.ACTION_UP, android.view.MotionEvent.ACTION_CANCEL -> {
                val v = velocity?.let { it.addMovement(ev); it.computeCurrentVelocity(1000); it.xVelocity } ?: 0f
                velocity?.recycle(); velocity = null
                val stops = if (dragging) snapStops?.invoke() else null
                if (dragging && stops != null) {
                    // Like pages: one swipe moves one place over, in the direction of the drag,
                    // once it goes a little way or is flicked; otherwise it springs back.
                    val sorted = stops.sorted()
                    val from = sorted.indices.minByOrNull { kotlin.math.abs(sorted[it] - downPan) } ?: 0
                    val dx = pan - downPan
                    val step = when {
                        dx > width * 0.06f || v > 700f -> 1
                        dx < -width * 0.06f || v < -700f -> -1
                        else -> 0
                    }
                    val to = sorted[(from + step).coerceIn(0, sorted.lastIndex)]
                    animatePan(to, 600L)
                    onSnap?.invoke(to)
                    onDrag?.invoke(false)
                } else if (dragging) {
                    // A flick carries on a little and eases to a stop.
                    animatePan((pan + v * 0.25f).coerceIn(-panLimit(), panLimit()), 700L)
                    postDelayed(backToRest, 25_000L)
                    onDrag?.invoke(false)
                } else if (ev.actionMasked == android.view.MotionEvent.ACTION_UP) {
                    onTap?.invoke(ev.x) ?: performClick()
                }
                dragging = false
            }
        }
        return true
    }

    /** The offsets a drag may come to rest at, or null to look around freely. */
    var snapStops: (() -> List<Float>?)? = null
    /** Called with the offset a drag snapped to. */
    var onSnap: ((Float) -> Unit)? = null
    /** Called when a sideways drag starts (true) and ends (false). */
    var onDrag: ((Boolean) -> Unit)? = null

    /** A tap at x on the panel; without it a tap is a plain click. */
    var onTap: ((Float) -> Unit)? = null

    /** Where Muse is on the panel, left and right edge in px: the middle of the scene, or the round frame. */
    fun characterSpan(): Pair<Float, Float> {
        if (scene == null) {
            val left = circle.left + circle.translationX
            return left to left + circle.width * circle.scaleX
        }
        // Half the width the brief asks Muse to stay within (x 550-890 of a 1440x480 panorama).
        val half = geo.characterHalf
        val mid = width / 2f + pan
        return (mid - half) to (mid + half)
    }

    /** Moves Muse over by [px] (positive: to the right) to make room, e.g. for a widget. */
    fun setRestShift(px: Float) {
        if (restPan == px) return
        restPan = px
        removeCallbacks(backToRest)
        animatePan(px, 1100L)
    }

    private fun animatePan(to: Float, ms: Long) {
        panAnim?.cancel()
        if (pan == to) return
        panAnim = android.animation.ValueAnimator.ofFloat(pan, to).apply {
            duration = ms
            interpolator = android.view.animation.DecelerateInterpolator(1.6f)
            addUpdateListener { setPan(it.animatedValue as Float) }
            start()
        }
    }

    private fun setPan(px: Float) {
        pan = px
        applyTransforms()
    }

    /** Fills what a narrow scene leaves bare, when moved over, with the colour at that edge. */
    private var edgeSide = 0

    private fun matchEdgeColour(px: Float) {
        val side = if (px > 0) 1 else -1
        if (edgeSide == side || player == null || playerTarget !== video || video.visibility != View.VISIBLE) return
        edgeSide = side
        val small = video.getBitmap(96, 48) ?: return
        // The frame is read as shown, already moved: take the colour just inside the scene's edge.
        val edge = if (px > 0) px + 4f else width + px - 4f
        val x = (edge / width.coerceAtLeast(1) * 96f).toInt().coerceIn(0, 95)
        var r = 0; var g = 0; var b = 0
        for (y in 0 until 48) { val c = small.getPixel(x, y); r += Color.red(c); g += Color.green(c); b += Color.blue(c) }
        small.recycle()
        setBackgroundColor(Color.rgb(r / 48, g / 48, b / 48))
    }

    private fun applyTransforms() {
        fitPlaying()
        // In the empty room Muse's frame stands in the middle of the room and moves with it.
        circle.translationX = if (scene == null) pan else 0f
        backdrop.drawable?.let { d ->
            val bw = d.intrinsicWidth.toFloat()
            val bh = d.intrinsicHeight.toFloat()
            if (bw > 0f && bh > 0f && width > 0) {
                val s = maxOf(width / bw, height / bh)
                backdrop.imageMatrix = Matrix().apply {
                    setScale(s, s)
                    postTranslate((width - bw * s) / 2f + pan, (height - bh * s) / 2f)
                }
            }
        }
        val d = picture.drawable ?: return
        val bw = d.intrinsicWidth.toFloat()
        val bh = d.intrinsicHeight.toFloat()
        if (bw <= 0f || bh <= 0f || width == 0) return
        val s = maxOf(width / bw, height / bh)
        picture.imageMatrix = Matrix().apply {
            setScale(s, s)
            postTranslate((width - bw * s) / 2f + pan, (height - bh * s) / 2f)
        }
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        applyTransforms()
    }

    /** The scene Muse made (a picture or a video loop), or null to fall back to the round idle clip. */
    fun setScene(file: File?, isVideo: Boolean) {
        val stamp = file?.lastModified() ?: 0L
        if (file == scene && isVideo == sceneIsVideo && stamp == sceneStamp) return
        holdFrame()
        slowBlend = true
        edgeSide = 0
        scene = file
        stateLoop = null
        sceneIsVideo = isVideo
        sceneStamp = stamp
        action = null
        stopPlayer()
        if (file != null && !isVideo) {
            // Decode off the UI thread (a 1440x480 picture takes tens of ms here); the frozen
            // last frame stays up until the picture is ready.
            if (!decoder.isShutdown) decoder.execute {
                val bitmap = try { BitmapFactory.decodeFile(file.absolutePath) } catch (_: Exception) { null }
                post {
                    if (scene != file || sceneStamp != stamp) return@post
                    picture.setImageBitmap(bitmap)
                    if (bitmap != null) contentAspect = bitmap.width.toFloat() / bitmap.height
                    applyTransforms()
                    refresh()
                    releaseFreeze()
                }
            }
        } else {
            picture.setImageDrawable(null)
        }
        refresh()
    }

    /** Plays [file] in a loop instead of the main scene loop, or returns to the scene when null. */
    private var errorBackoffMs = 1_000L
    /** A new scene blends in slowly; clips swap almost at once. */
    private var slowBlend = false
    private val decoder = java.util.concurrent.Executors.newSingleThreadExecutor()

    fun setStateLoop(file: File?) {
        if (file == stateLoop) return
        if (scene == null) {
            stateLoop = null
            return
        }
        stateLoop = file
        // While a one-shot action plays, the new loop starts when it ends; freezing now would cover it.
        if (action == null) {
            holdFrame()
            stopPlayer()
            refresh()
            if (file == null && !sceneIsVideo) releaseFreeze()
        }
    }

    /** The synced avatar replaces the bundled Jolly image; both are used only until Muse has made a scene. */
    fun setAvatar(still: Bitmap?, clip: File?) {
        if (still == null) circleStill.setImageResource(R.drawable.default_muse_avatar)
        else circleStill.setImageBitmap(still)
        // The bundled image is always available, so a newly paired device need not show an empty ring.
        val has = true
        if (clip == idleClip && has == hasAvatar) return
        idleClip = clip
        hasAvatar = has
        refresh()
    }

    /** While the avatar downloads and none is here yet, the round frame shows a waiting ring. */
    fun setLoading(on: Boolean) {
        if (loading == on) return
        loading = on
        refresh()
    }

    /** True while the waiting ring is up (no avatar yet, one on its way). */
    val waiting: Boolean get() = loading && !hasAvatar && !inCall

    fun setActive(on: Boolean) {
        if (active == on) return
        active = on
        if (!on) {
            action = null
            stopPlayer()
        }
        refresh()
    }

    /** Stops playback and the picture decoder for good, when the activity goes away. */
    fun release() {
        setActive(false)
        decoder.shutdown()
    }

    fun setCall(call: Boolean) {
        if (inCall == call) return
        inCall = call
        refresh()
        // The room slides Muse over beside the captions (setRestShift); the frame itself stays put.
    }

    /** Plays a one-shot action clip Muse made, then returns to the loop. */
    fun playAction(file: File) {
        if (!active || scene == null) return
        holdFrame()
        action = file
        stopPlayer()
        refresh()
    }

    private fun placeCircle() {
        val lp = circle.layoutParams as LayoutParams
        // Always in the middle of the room, 288 units across from y 80; the room's slide moves it.
        circle.scaleX = geo.scale * CENTRED_SCALE
        circle.scaleY = geo.scale * CENTRED_SCALE
        lp.leftMargin = geo.px(((geo.designW - CIRCLE * CENTRED_SCALE) / 2).toInt())
        lp.topMargin = geo.px(CENTRED_TOP)
        circle.layoutParams = lp
    }

    private fun refresh() {
        val sceneShown = scene != null
        // No empty white disc: the frame is there for an avatar, or for the ring while one comes.
        val wait = waiting
        backdrop.visibility = if (sceneShown) View.GONE else View.VISIBLE
        circle.visibility = if (!sceneShown && (hasAvatar || wait)) View.VISIBLE else View.GONE
        val bg = if (wait) circleWaiting else circleFilled
        if (circle.background !== bg) circle.background = bg
        circleMark.visibility = if (wait) View.VISIBLE else View.GONE
        if (wait && !sceneShown) { if (!markPulse.isStarted) markPulse.start() }
        else if (markPulse.isStarted) { markPulse.cancel(); circleMark.alpha = 1f }
        val clip = action != null || stateLoop != null
        picture.visibility = if (sceneShown && !sceneIsVideo && !clip) View.VISIBLE else View.GONE
        video.visibility = if (sceneShown && (sceneIsVideo || clip)) View.VISIBLE else View.INVISIBLE
        if (!active) return
        val loop = action == null
        val file: File?
        val target: TextureView?
        when {
            action != null -> { file = action; target = video }
            sceneShown && stateLoop != null -> { file = stateLoop; target = video }
            sceneShown && sceneIsVideo -> { file = scene; target = video }
            sceneShown -> { file = null; target = null }
            else -> { file = idleClip; target = circleVideo }
        }
        if (file == playerFile && target == playerTarget && player != null) return
        stopPlayer()
        if (file == null || target == null) return
        val texture = target.surfaceTexture ?: return
        val mp = MediaPlayer()
        player = mp
        started = false
        preparingSince = android.os.SystemClock.uptimeMillis()
        playerFile = file
        playerTarget = target
        playerLoops = loop
        // Loop to loop (idle, listening, speaking): the clips share Muse's main pose and timing,
        // so the new one picks up where the old one was instead of starting over from frame one.
        val carry = if (loop && carryPosMs > 0 && android.os.SystemClock.uptimeMillis() - carryAt < 1_000L) carryPosMs else -1
        carryPosMs = -1
        try {
            // Said to be a film, so that it does not pass for the phone's music (MusicSound).
            mp.setAudioAttributes(android.media.AudioAttributes.Builder().setUsage(android.media.AudioAttributes.USAGE_MEDIA)
                .setContentType(android.media.AudioAttributes.CONTENT_TYPE_MOVIE).build())
            mp.setDataSource(file.absolutePath)
            val surface = Surface(texture)
            try { mp.setSurface(surface) } finally { surface.release() }
            mp.setVolume(0f, 0f)
            mp.isLooping = loop
            mp.setOnVideoSizeChangedListener { p, w, h -> if (p === player) fit(target, w, h) }
            mp.setOnInfoListener { p, what, _ ->
                if (p === player && what == MediaPlayer.MEDIA_INFO_VIDEO_RENDERING_START) {
                    // Clips swap almost at once: a long blend shows two poses at the same time
                    // (a bag that is there and not there). A new scene still blends slowly.
                    releaseFreeze(if (slowBlend) 700L else CLIP_SWAP_MS)
                    slowBlend = false
                    errorBackoffMs = 1_000L
                }
                false
            }
            mp.setOnPreparedListener {
                if (it !== player) return@setOnPreparedListener
                val d = it.duration
                if (carry > 0 && d > 0) it.seekTo((carry % d).toLong(), MediaPlayer.SEEK_CLOSEST)
                it.start()
                started = true
            }
            mp.setOnCompletionListener { p ->
                if (p === player && !loop) {
                    holdFrame()
                    action = null
                    stopPlayer()
                    refresh()
                    if (!sceneIsVideo) releaseFreeze(CLIP_SWAP_MS)
                }
            }
            mp.setOnErrorListener { p, what, extra ->
                if (p === player) {
                    android.util.Log.w(TAG, "Clip error $what/$extra (${file.name}); retrying")
                    action = null
                    stopPlayer()
                    releaseFreeze()
                    // A media server restart must not leave the kiosk blank: try again, waiting longer each time.
                    errorBackoffMs = (errorBackoffMs * 2).coerceIn(2_000L, 60_000L)
                    retryAt = android.os.SystemClock.uptimeMillis() + errorBackoffMs
                    postDelayed({ if (player == null) refresh() }, errorBackoffMs)
                }
                true
            }
            mp.prepareAsync()
        } catch (_: Exception) {
            stopPlayer()
            releaseFreeze()
        }
    }

    /**
     * Average brightness of the scene, 0..1, inside a rectangle of the screen given in a
     * [spaceW]x[spaceH] space (the app's design units): by default behind the clock, the top
     * left 380x180. Null when the scene has no sampleable image, such as an HTML scene.
     */
    fun cornerLuma(left: Int = 0, top: Int = 0, right: Int = 380, bottom: Int = 180, spaceW: Int = 960, spaceH: Int = 480): Float? {
        if (width == 0 || height == 0) return null
        val small = when {
            scene == null && backdrop.visibility == View.VISIBLE ->
                Bitmap.createBitmap(96, 48, Bitmap.Config.ARGB_8888).also {
                    val c = android.graphics.Canvas(it)
                    c.scale(96f / width, 48f / height)
                    backdrop.draw(c)
                }
            scene == null -> null
            player != null && playerTarget === video -> video.getBitmap(96, 48)
            picture.visibility == View.VISIBLE && picture.drawable != null ->
                Bitmap.createBitmap(96, 48, Bitmap.Config.ARGB_8888).also {
                    val c = android.graphics.Canvas(it)
                    c.scale(96f / width, 48f / height)
                    picture.draw(c)
                }
            else -> null
        } ?: return null
        val x0 = (96 * left / spaceW).coerceIn(0, 95)
        val y0 = (48 * top / spaceH).coerceIn(0, 47)
        val x1 = (96 * right / spaceW).coerceIn(x0 + 1, 96)
        val y1 = (48 * bottom / spaceH).coerceIn(y0 + 1, 48)
        val w = x1 - x0
        val h = y1 - y0
        var sum = 0f
        for (y in y0 until y1) for (x in x0 until x1) {
            val p = small.getPixel(x, y)
            sum += 0.2126f * Color.red(p) + 0.7152f * Color.green(p) + 0.0722f * Color.blue(p)
        }
        small.recycle()
        return sum / (w * h * 255f)
    }

    /** The scene as shown, shrunk to [w]x[h] (for a frosted backdrop), or null without a scene frame. */
    /** Changes whenever a snapshot of the scene could look different; a still picture holds it. */
    val lookKey: Any?
        get() = if (player != null && playerTarget === video) null else Pair(picture.drawable, pan)

    fun snapshot(w: Int, h: Int): Bitmap? = when {
        player != null && playerTarget === video && width > 0 -> video.getBitmap(w, h)?.let { raw ->
            // getBitmap ignores the view's transform; apply it (scale and pan) at this size.
            val sx = w.toFloat() / width
            val sy = h.toFloat() / height
            val m = Matrix().apply {
                setScale(1f / sx, 1f / sy)
                postConcat(video.getTransform(null))
                postScale(sx, sy)
            }
            Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888).also {
                val c = android.graphics.Canvas(it)
                (background as? android.graphics.drawable.ColorDrawable)?.let { bg -> c.drawColor(bg.color) }
                c.drawBitmap(raw, m, android.graphics.Paint(android.graphics.Paint.FILTER_BITMAP_FLAG))
                raw.recycle()
            }
        }
        picture.visibility == View.VISIBLE && picture.drawable != null && width > 0 ->
            Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888).also {
                val c = android.graphics.Canvas(it)
                c.scale(w.toFloat() / width, h.toFloat() / height)
                picture.draw(c)
            }
        else -> null
    }

    /** Puts the current frame on top so a clip switch never flashes. */
    private fun holdFrame() {
        val frame = when {
            // getBitmap() ignores the view's transform (the crop and pan), so draw it with that
            // matrix; otherwise the held frame shows the whole panorama squeezed for a moment.
            player != null && playerTarget === video -> video.bitmap?.let { raw ->
                Bitmap.createBitmap(width.coerceAtLeast(1), height.coerceAtLeast(1), Bitmap.Config.ARGB_8888).also {
                    android.graphics.Canvas(it).drawBitmap(raw, video.getTransform(null), android.graphics.Paint(android.graphics.Paint.FILTER_BITMAP_FLAG))
                    raw.recycle()
                }
            }
            picture.visibility == View.VISIBLE -> picture.drawable?.let { d ->
                Bitmap.createBitmap(width.coerceAtLeast(1), height.coerceAtLeast(1), Bitmap.Config.ARGB_8888).also {
                    picture.draw(android.graphics.Canvas(it))
                }
            }
            else -> null
        } ?: return
        freeze.animate().cancel()
        freeze.setImageBitmap(frame)
        freeze.alpha = 1f
        freeze.visibility = View.VISIBLE
    }

    private fun releaseFreeze(ms: Long = 700L) {
        if (freeze.visibility != View.VISIBLE) return
        freeze.animate().alpha(0f).setDuration(ms).setInterpolator(android.view.animation.AccelerateDecelerateInterpolator()).withEndAction {
            freeze.visibility = View.GONE
            freeze.setImageDrawable(null)
        }.start()
    }

    /** Where the last loop was when it stopped, so the next loop carries on from there. */
    private var carryPosMs = -1
    private var carryAt = 0L
    private var playerLoops = false

    private fun stopPlayer() {
        val p = player
        if (p != null && playerLoops) {
            carryPosMs = runCatching { if (p.isPlaying) p.currentPosition else -1 }.getOrDefault(-1)
            carryAt = android.os.SystemClock.uptimeMillis()
        } else if (p != null) carryPosMs = -1
        player = null
        playerFile = null
        playerTarget = null
        p?.release()
    }

    private fun fitPlaying() {
        val p = player ?: return
        val t = playerTarget ?: return
        fit(t, p.videoWidth, p.videoHeight)
    }

    /**
     * The scene fills the panel by height and can be panned sideways when wider than it;
     * the round idle clip fits inside its frame.
     */
    private fun fit(view: TextureView, videoW: Int, videoH: Int) {
        val vw = view.width.toFloat()
        val vh = view.height.toFloat()
        if (vw <= 0f || vh <= 0f || videoW <= 0 || videoH <= 0) return
        val va = videoW.toFloat() / videoH
        val wa = vw / vh
        val m = Matrix()
        val crop = view === video
        val wider = va > wa
        when {
            crop && wider -> {
                contentAspect = va
                val limit = panLimit()
                if (kotlin.math.abs(pan) > limit) pan = pan.coerceIn(-limit, limit)
                m.setScale(va / wa, 1f, vw / 2f, vh / 2f)
                m.postTranslate(pan, 0f)
                if (kotlin.math.abs(pan) > panRange() + 1f) post { matchEdgeColour(pan) }
            }
            crop -> {
                contentAspect = wa
                m.setScale(1f, wa / va, vw / 2f, vh / 2f)
                m.postTranslate(pan, 0f)
                if (kotlin.math.abs(pan) > 1f) post { matchEdgeColour(pan) }
            }
            wider -> m.setScale(1f, wa / va, vw / 2f, vh / 2f)
            else -> m.setScale(va / wa, 1f, vw / 2f, vh / 2f)
        }
        view.setTransform(m)
    }
}

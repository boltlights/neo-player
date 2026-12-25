package com.example.ui.screens

import android.content.Context
import android.content.res.Resources
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ColorMatrixColorFilter
import android.graphics.Paint
import android.graphics.drawable.BitmapDrawable
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.annotation.DrawableRes
import androidx.annotation.FontRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.GraphicsLayerScope
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathOperation
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.imageLoader
import coil.request.ImageRequest
import com.example.MusicViewModel
import com.example.R
import com.example.RetroColor
import com.example.TrackPropertiesDialog
import com.example.data.TrackEntity
import com.example.ui.components.SleepTimerDialog
import com.example.util.LrcParser
import java.io.File
import java.lang.ref.SoftReference
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sqrt
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import android.graphics.Canvas as AndroidCanvas
import android.graphics.Rect as AndroidRect

/*
 * A cream tape recorder with the cassette lying on its side behind a scratched clear lid.
 *
 * Everything is placed in "units" of a 390 x 844 drawing and scaled to the screen by [RetroGrid].
 * The materials (plastic, metal, paper, scratches) are pictures; whatever changes with the song
 * (label colours, handwritten title, tape on the reels, screen text) is drawn between them.
 */

private fun solid(rgb: Int) = Color(0xFF000000 or rgb.toLong())

private val LcdInk = Color(0xFF232C17)
private val LcdSegment = Color(0xFF2A341C)
private val LcdGhost = Color(0x33232C17)
private val PaperCream = Color(0xFFF6EFDC)
private val PenBlue = Color(0xFF1F2F63)
private val CardPaper = Color(0xFFF3E8CF)
private val CardInk = Color(0xFF2B2A26)
private val CardRed = Color(0xFFB8310F)

private val Handwriting = FontFamily(Font(R.font.reenie_beanie))
private val LcdFont = FontFamily(Font(R.font.vt323))

/** One way of writing a title on the label. Sizes differ because the fonts do. */
private class Pen(@FontRes font: Int, val size: Float, val ink: Color, val stroke: Float = 0f) {
    val family = FontFamily(Font(font))
}

private val PenBlack = Color(0xFF26231F)
private val Pens = listOf(
    Pen(R.font.reenie_beanie, 34f, PenBlue, stroke = .5f),
    Pen(R.font.permanent_marker, 22f, Color(0xFF1D1B1A)),
    Pen(R.font.rock_salt, 17f, PenBlue),
    Pen(R.font.homemade_apple, 19f, PenBlack, stroke = .3f),
    Pen(R.font.covered_by_your_grace, 30f, Color(0xFF8E1F1A)),
    Pen(R.font.nothing_you_could_do, 24f, PenBlue, stroke = .4f),
    Pen(R.font.gloria_hallelujah, 21f, PenBlack),
    Pen(R.font.shadows_into_light, 28f, PenBlue, stroke = .4f),
    Pen(R.font.special_elite, 20f, PenBlack)
)

/** Every song keeps the same pen, chosen from its permanent id. */
private fun penFor(track: TrackEntity): Pen {
    // These fonts only know Latin letters; other scripts use the phone's font at a steady size.
    if (track.title.any { it.isLetter() && it.code > 0x24F }) return OtherScriptPen
    val hash = track.uid.ifEmpty { track.title }.hashCode()
    return Pens[(hash xor (hash ushr 15)).mod(Pens.size)]
}

private val OtherScriptPen = Pen(R.font.reenie_beanie, 24f, PenBlue)

private const val DESIGN_WIDTH = 390f

/** The part of the drawing that must stay clear of the status and navigation bars. */
private const val CONTENT_TOP = 32f
private const val CONTENT_BOTTOM = 828f

/** The body picture is larger than the drawing on every side, so other screen shapes are filled. */
private const val BLEED_X = 70f
private const val BLEED_Y = 60f

/** The cassette is a 340 x 216 drawing, enlarged by this and turned on its side. */
private const val TAPE_SCALE = 264f / 216f
private const val REEL_X = 124.7f
private const val TAKE_UP_Y = 119.8f
private const val SUPPLY_Y = 295.8f

/** Turns drawing units into pixels. */
private class RetroGrid(val px: Float, val ox: Float = 0f, val oy: Float = 0f) {
    val local get() = RetroGrid(px)
}

private fun Modifier.at(g: RetroGrid, x: Float, y: Float, w: Float, h: Float) = layout { measurable, _ ->
    val placeable = measurable.measure(Constraints.fixed((w * g.px).roundToInt(), (h * g.px).roundToInt()))
    layout(placeable.width, placeable.height) {
        placeable.place((g.ox + x * g.px).roundToInt(), (g.oy + y * g.px).roundToInt())
    }
}

private fun DrawScope.art(image: ImageBitmap, px: Float, x: Float, y: Float, w: Float, h: Float) {
    val left = (x * px).roundToInt()
    val top = (y * px).roundToInt()
    drawImage(
        image,
        dstOffset = IntOffset(left, top),
        dstSize = IntSize(((x + w) * px).roundToInt() - left, ((y + h) * px).roundToInt() - top)
    )
}

private val unscaled = BitmapFactory.Options().apply { inScaled = false }

private fun Bitmap.ready(): ImageBitmap = also { it.prepareToDraw() }.asImageBitmap()

private fun decode(res: Resources, @DrawableRes id: Int): Bitmap = BitmapFactory.decodeResource(res, id, unscaled)

private fun channel(rgb: Int, i: Int) = (rgb shr (16 - 8 * i)) and 0xFF

/** Multiplies each colour channel, so everything of colour [from] becomes [to], shading included. */
private fun recolor(from: Int, to: Int): ColorMatrixColorFilter {
    val (r, g, b) = List(3) { channel(to, it).toFloat() / channel(from, it) }
    return ColorMatrixColorFilter(floatArrayOf(r, 0f, 0f, 0f, 0f, 0f, g, 0f, 0f, 0f, 0f, 0f, b, 0f, 0f, 0f, 0f, 0f, 1f, 0f))
}

/** For the red badge: its red channel holds all the shading. */
private fun recolorRed(to: Int): ColorMatrixColorFilter {
    val (r, g, b) = List(3) { channel(to, it) / 184f }
    return ColorMatrixColorFilter(floatArrayOf(r, 0f, 0f, 0f, 0f, g, 0f, 0f, 0f, 0f, b, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 1f, 0f))
}

private fun Bitmap.tinted(filter: ColorMatrixColorFilter): Bitmap {
    val out = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
    AndroidCanvas(out).drawBitmap(this, 0f, 0f, Paint().apply { colorFilter = filter })
    recycle()
    return out
}

/** Recolours the rubber of a key but leaves the light print on it as it is. */
private fun Bitmap.rubber(to: Int): Bitmap {
    val pixels = IntArray(width * height)
    getPixels(pixels, 0, width, 0, 0, width, height)
    val ratio = FloatArray(3) { channel(to, it).toFloat() / channel(RetroColor.SOURCE_KEYS, it) }
    for (i in pixels.indices) {
        val p = pixels[i]
        val print = ((channel(p, 1) - 135) / 50f).coerceIn(0f, 1f)
        var rgb = p ushr 24
        for (c in 0..2) {
            val v = channel(p, c)
            rgb = (rgb shl 8) or (v * (ratio[c] + (1f - ratio[c]) * print)).toInt().coerceAtMost(255)
        }
        pixels[i] = rgb
    }
    val out = Bitmap.createBitmap(pixels, width, height, Bitmap.Config.ARGB_8888)
    recycle()
    return out
}

/** Pictures that look the same in every colour set. */
private class SharedArt(res: Resources) {
    val paper = decode(res, R.drawable.retro_paper).ready()
    val lid = decode(res, R.drawable.retro_case).ready()
    val hub = decode(res, R.drawable.retro_hub).ready()
    val spindle = decode(res, R.drawable.retro_spindle).ready()
    val tapeShadow = decode(res, R.drawable.retro_tape_shadow).ready()
    val glare = decode(res, R.drawable.retro_reel_glare).ready()
    val rewind = decode(res, R.drawable.retro_metal_prev).ready()
    val play = decode(res, R.drawable.retro_metal_play).ready()
    val forward = decode(res, R.drawable.retro_metal_next).ready()
}

private class RetroArt(res: Resources, val color: RetroColor, val shared: SharedArt) {
    private val plastic = if (color == RetroColor.CREAM) null else recolor(RetroColor.SOURCE_BODY, color.body)

    val body = body(res).ready()
    val shell = decode(res, R.drawable.retro_shell)
        .let { if (color.cassette != null) it.tinted(recolor(RetroColor.SOURCE_CASSETTE, color.cassette)) else it }.ready()
    val knob = decode(res, R.drawable.retro_side_knob).let { if (plastic != null) it.tinted(plastic) else it }.ready()
    val lyrics = key(res, R.drawable.retro_side_lyrics)
    val queue = key(res, R.drawable.retro_side_list)
    val sound = key(res, R.drawable.retro_side_tune)
    val timer = key(res, R.drawable.retro_side_timer)
    val info = key(res, R.drawable.retro_side_info)

    private fun key(res: Resources, @DrawableRes id: Int) =
        decode(res, id).let { if (color.keys != null) it.rubber(color.keys) else it }.ready()

    /** The whole body in the new colour, then everything that is not plastic put back on top. */
    private fun body(res: Resources): Bitmap {
        val cream = decode(res, R.drawable.retro_body)
        if (plastic == null) return cream
        val out = Bitmap.createBitmap(cream.width, cream.height, Bitmap.Config.ARGB_8888)
        val canvas = AndroidCanvas(out)
        val tint = Paint().apply { colorFilter = plastic }
        canvas.drawBitmap(cream, 0f, 0f, tint)
        val parts = decode(res, R.drawable.retro_features)
        canvas.drawBitmap(parts, 0f, 0f, null)
        val unit = cream.width / (DESIGN_WIDTH + 2 * BLEED_X)
        fun area(x: Float, y: Float, w: Float, h: Float) = AndroidRect(
            ((x + BLEED_X) * unit).toInt(), ((y + BLEED_Y) * unit).toInt(),
            ((x + w + BLEED_X) * unit).toInt(), ((y + h + BLEED_Y) * unit).toInt()
        )
        color.screen?.let {
            val area = area(21f, 585f, 348f, 104f)
            canvas.drawBitmap(parts, area, area, Paint().apply { colorFilter = recolor(RetroColor.SOURCE_SCREEN, it) })
        }
        color.badge?.let {
            val area = area(74f, 38f, 70f, 48f)
            canvas.drawBitmap(cream, area, area, tint)
            canvas.drawBitmap(parts, area, area, Paint().apply { colorFilter = recolorRed(it) })
        }
        parts.recycle()
        cream.recycle()
        return out
    }

    companion object {
        // Kept between openings of the player, but given up when the phone needs the memory.
        private var cache = SoftReference<RetroArt>(null)

        fun cached(color: RetroColor): RetroArt? = cache.get()?.takeIf { it.color == color }

        @Synchronized
        fun get(res: Resources, color: RetroColor): RetroArt = cached(color)
            ?: RetroArt(res, color, cache.get()?.shared ?: SharedArt(res)).also { cache = SoftReference(it) }
    }
}

@Composable
fun NeoRetroCassettePlayerScreen(
    viewModel: MusicViewModel,
    track: TrackEntity,
    onShowTrackProperties: ((TrackEntity) -> Unit)? = null
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val controller = viewModel.playbackController

    val isPlaying by controller.isPlaying.collectAsStateWithLifecycle()
    val positionMs by controller.currentPosition.collectAsStateWithLifecycle()
    val durationMs by controller.duration.collectAsStateWithLifecycle()
    val isShuffle by controller.isShuffle.collectAsStateWithLifecycle()
    val isRepeat by controller.isRepeat.collectAsStateWithLifecycle()
    val sleepTimerRemaining by controller.sleepTimerRemainingSeconds.collectAsStateWithLifecycle()
    val stripes by viewModel.coverStripes.collectAsStateWithLifecycle()

    var showQueue by remember { mutableStateOf(false) }
    var showLyrics by remember { mutableStateOf(false) }
    var showColors by remember { mutableStateOf(false) }
    var showSleepTimerDialog by remember { mutableStateOf(false) }
    var trackForProperties by remember { mutableStateOf<TrackEntity?>(null) }
    var scrubMs by remember(track.id) { mutableStateOf<Int?>(null) }

    val coverLabel by viewModel.retroCoverLabel.collectAsStateWithLifecycle()
    val retroColor by viewModel.retroColor.collectAsStateWithLifecycle()
    // The old colour stays up until the new one is ready.
    val art by produceState(RetroArt.cached(retroColor), retroColor) {
        if (value?.color != retroColor) {
            value = withContext(Dispatchers.Default) { RetroArt.get(context.resources, retroColor) }
        }
    }

    LaunchedEffect(track.id, track.isMetadataPending) { viewModel.fetchLyrics(track) }

    if (showSleepTimerDialog) {
        SleepTimerDialog(
            onDismiss = { showSleepTimerDialog = false },
            onSetTimer = { controller.startSleepTimer(it) },
            onSetEndOfTrack = { controller.startSleepTimerEndOfTrack() },
            onCancelTimer = { controller.cancelSleepTimer() },
            accentColor = Color(0xFFC7D3C0)
        )
    }
    trackForProperties?.let {
        TrackPropertiesDialog(
            track = it,
            accentColor = Color(0xFFD4AF37),
            surfaceColor = Color(0xFF222325),
            onBgColor = Color.White,
            onDismiss = { trackForProperties = null }
        )
    }

    Box(Modifier.fillMaxSize().background(solid(retroColor.body))) {
        art?.let { pictures ->
            BoxWithConstraints(Modifier.fillMaxSize()) {
                val bars = WindowInsets.systemBars.union(WindowInsets.displayCutout)
                val density = LocalDensity.current
                val top = bars.getTop(density)
                val free = constraints.maxHeight - top - bars.getBottom(density)
                val span = CONTENT_BOTTOM - CONTENT_TOP
                val px = min(constraints.maxWidth / DESIGN_WIDTH, free / span)
                val grid = RetroGrid(
                    px = px,
                    ox = (constraints.maxWidth - DESIGN_WIDTH * px) / 2f,
                    oy = top + (free - span * px) / 2f - CONTENT_TOP * px
                )
                val shownMs = scrubMs ?: positionMs
                val progress = if (durationMs > 0) (shownMs.toFloat() / durationMs).coerceIn(0f, 1f) else 0f
                fun press(action: () -> Unit): () -> Unit = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    action()
                }

                RecorderBody(grid, pictures)
                PlayLamp(grid, isPlaying)
                ArtKey(grid, pictures.knob, 17f, 36f, 48f, 51f, 12f, "Close player") {
                    viewModel.setPlayerExpanded(false)
                }

                // Tapping the Neo badge offers other colours.
                Box(
                    Modifier
                        .at(grid, 72f, 34f, 72f, 54f)
                        .semantics { contentDescription = "Change player look" }
                        .clickable(remember { MutableInteractionSource() }, indication = null, role = Role.Button) { showColors = !showColors }
                )

                CassetteBay(grid, pictures, track, stripes, coverLabel, isPlaying, progress)

                val sideKeys = listOf<Triple<ImageBitmap, String, () -> Unit>>(
                    Triple(pictures.lyrics, "Lyrics") { showLyrics = true },
                    Triple(pictures.queue, "Queue") { showQueue = true },
                    Triple(pictures.sound, "Equalizer") { openSystemEqualizer(context, viewModel) },
                    Triple(pictures.timer, "Sleep timer") { showSleepTimerDialog = true },
                    Triple(pictures.info, "Song info") {
                        if (onShowTrackProperties != null) onShowTrackProperties(track) else trackForProperties = track
                    }
                )
                sideKeys.forEachIndexed { i, (picture, label, action) ->
                    ArtKey(
                        grid, picture, 326f, 97f + i * 94f, 46f, 87f, 8f, label,
                        lit = i == 3 && sleepTimerRemaining != null,
                        onClick = action
                    )
                }

                LcdScreen(
                    g = grid,
                    track = track,
                    positionMs = shownMs,
                    durationMs = durationMs,
                    isShuffle = isShuffle,
                    isRepeat = isRepeat,
                    onShuffle = { controller.toggleShuffle() },
                    onRepeat = { controller.toggleRepeat() },
                    onScrub = { scrubMs = it },
                    onSeek = {
                        controller.seekTo(it)
                        scrubMs = null
                    }
                )

                // Rew, Play and F.Fwd stand in their own dark well; Play stays down while music plays.
                Box(Modifier.at(grid, 18f, 712f, 354f, 112f).clip(RoundedCornerShape((10f * px).toDp()))) {
                    val well = grid.local
                    ArtKey(well, pictures.shared.rewind, 8f, 7f, 109f, 101f, 12f, "Previous song", travel = 7f, onClick = press { controller.playPrevious() })
                    ArtKey(
                        well, pictures.shared.play, 122.5f, 7f, 109f, 101f, 12f,
                        label = if (isPlaying) "Pause" else "Play",
                        travel = 7f,
                        latched = isPlaying,
                        onClick = press { controller.togglePlayPause() }
                    )
                    ArtKey(well, pictures.shared.forward, 237f, 7f, 109f, 101f, 12f, "Next song", travel = 7f, onClick = press { controller.playNext() })
                    Canvas(Modifier.fillMaxSize()) {
                        drawRect(Brush.verticalGradient(listOf(Color.Black.copy(alpha = .62f), Color.Transparent), endY = 9f * px))
                        drawRect(Brush.horizontalGradient(listOf(Color.Black.copy(alpha = .4f), Color.Transparent), endX = 7f * px))
                    }
                }
            }
        }

        BackHandler(enabled = showQueue || showLyrics || showColors) {
            showColors = false
            showQueue = false
            showLyrics = false
        }
        if (showColors) {
            Box(Modifier.fillMaxSize().clickable(remember { MutableInteractionSource() }, indication = null) { showColors = false })
        }
        AnimatedVisibility(
            visible = showColors,
            modifier = Modifier.align(Alignment.BottomCenter),
            enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
            exit = slideOutVertically(targetOffsetY = { it }) + fadeOut()
        ) {
            Surface(color = CardPaper, contentColor = CardInk, shadowElevation = 12.dp, shape = RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp)) {
                Column(
                    Modifier
                        .fillMaxWidth()
                        .windowInsetsPadding(WindowInsets.navigationBars)
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    Text("Player look", fontFamily = Handwriting, fontSize = 34.sp, color = PenBlue)
                    Spacer(Modifier.height(8.dp))
                    RetroLookOptions(viewModel, ink = CardInk)
                }
            }
        }
        AnimatedVisibility(
            visible = showQueue,
            enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
            exit = slideOutVertically(targetOffsetY = { it }) + fadeOut()
        ) {
            QueueCard(viewModel, track, onClose = { showQueue = false })
        }
        AnimatedVisibility(
            visible = showLyrics,
            enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
            exit = slideOutVertically(targetOffsetY = { it }) + fadeOut()
        ) {
            LyricsCard(viewModel, track, onClose = { showLyrics = false })
        }
    }
}

@Composable
private fun Float.toDp() = with(LocalDensity.current) { this@toDp.toDp() }

/** A text size in drawing units: it follows the picture, not the phone's font size. */
@Composable
private fun RetroGrid.text(units: Float): TextUnit = with(LocalDensity.current) { (units * px).toSp() }

@Composable
private fun RecorderBody(g: RetroGrid, art: RetroArt) {
    Canvas(Modifier.fillMaxSize()) {
        val left = (g.ox - BLEED_X * g.px).roundToInt()
        val top = (g.oy - BLEED_Y * g.px).roundToInt()
        val width = ((DESIGN_WIDTH + 2 * BLEED_X) * g.px).roundToInt()
        val height = ((844f + 2 * BLEED_Y) * g.px).roundToInt()
        // Very wide screens: carry the outermost column of plastic on to the edge.
        if (left > 0) {
            val column = IntSize(1, art.body.height)
            drawImage(art.body, IntOffset.Zero, column, IntOffset(0, top), IntSize(left + 1, height))
            drawImage(
                art.body, IntOffset(art.body.width - 1, 0), column,
                IntOffset(left + width - 1, top), IntSize(size.width.toInt() - left - width + 2, height)
            )
        }
        drawImage(art.body, dstOffset = IntOffset(left, top), dstSize = IntSize(width, height))
    }
}

@Composable
private fun PlayLamp(g: RetroGrid, isPlaying: Boolean) {
    val glow by animateFloatAsState(if (isPlaying) 1f else 0f, tween(250), label = "lamp")
    Canvas(Modifier.at(g, 332f, 35f, 50f, 50f)) {
        val red = Color(0xFFFF5A36)
        drawCircle(Brush.radialGradient(listOf(red.copy(alpha = .55f * glow), Color.Transparent)), blendMode = BlendMode.Screen)
        val lens = 6.2f * g.px
        drawCircle(
            Brush.radialGradient(
                0f to Color(0xFFFFE0C8).copy(alpha = glow),
                .45f to red.copy(alpha = .95f * glow),
                1f to red.copy(alpha = .55f * glow),
                radius = lens
            ),
            radius = lens
        )
    }
}

/** A key made from a picture that already includes its own shadow, [pad] units wide on each side. */
@Composable
private fun ArtKey(
    g: RetroGrid,
    picture: ImageBitmap,
    x: Float,
    y: Float,
    w: Float,
    h: Float,
    pad: Float,
    label: String,
    travel: Float = 2.5f,
    latched: Boolean = false,
    lit: Boolean = false,
    onClick: () -> Unit
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val depth = when {
        pressed && latched -> travel * 1.25f
        pressed || latched -> travel
        else -> 0f
    }
    val down by animateFloatAsState(depth, tween(90), label = "key")
    Box(
        Modifier
            .at(g, x, y, w, h)
            .semantics {
                contentDescription = label
                if (lit) stateDescription = "On"
            }
            .clickable(interaction, indication = null, role = Role.Button, onClick = onClick)
            .drawBehind {
                translate(top = down * g.px) {
                    art(picture, g.px, -pad, -pad, w + 2 * pad, h + 2 * pad)
                    if (lit) {
                        val amber = Color(0xFFFFB52E)
                        val center = Offset((w - 9f) * g.px, 10f * g.px)
                        drawCircle(Brush.radialGradient(listOf(amber.copy(alpha = .6f), Color.Transparent), center, 8f * g.px), 8f * g.px, center)
                        drawCircle(amber, 2.4f * g.px, center)
                    }
                }
            }
    )
}

/**
 * The recess with the cassette and, in front of it, the scratched lid.
 *
 * On a song change the drive spindles sink away, the old cassette leaves and the new one drops in.
 * Then the spindles come up from below, turn until they catch the reels' teeth, and only then does
 * the tape start to run.
 */
@Composable
private fun CassetteBay(
    g: RetroGrid,
    art: RetroArt,
    track: TrackEntity,
    stripes: List<Int>,
    coverLabel: Boolean,
    isPlaying: Boolean,
    progress: Float
) {
    val context = LocalContext.current
    val slide = remember { Animatable(0f) }
    val rise = remember { Animatable(1f) }
    val mesh = remember { Animatable(0f) }
    var engaged by remember { mutableStateOf(true) }

    // What the cassette in the recess shows: until it has left, still the previous song.
    var inserted by remember { mutableStateOf(track) }
    val held = remember { HeldLook(stripes, progress) }
    val current = inserted.id == track.id
    if (current) {
        held.stripes = stripes
        held.progress = progress
    }
    val shownTrack = if (current) track else inserted
    val shownStripes = held.stripes
    val shownProgress = held.progress

    LaunchedEffect(track.id) {
        if (inserted.id == track.id && slide.value == 0f && rise.value == 1f && engaged) return@LaunchedEffect
        engaged = false
        if (inserted.id != track.id) {
            if (coverLabel) launch { loadCover(context, track.artPath) } // ready by the time it drops in
            rise.animateTo(0f, tween(130))
            slide.animateTo(OUT, tween(240, easing = FastOutLinearInEasing))
            inserted = track
        }
        if (slide.value != 0f) {
            slide.animateTo(0f, keyframes {
                durationMillis = 600
                5f at 460 using FastOutSlowInEasing
                0f at 600
            })
            delay(80)
        }
        mesh.snapTo(-80f)
        launch {
            rise.animateTo(1f, keyframes {
                durationMillis = 420
                1.06f at 340
                1f at 420
            })
        }
        mesh.animateTo(0f, tween(480, delayMillis = 200))
        engaged = true
    }

    val cover by produceState<LabelCover?>(null, shownTrack.artPath, coverLabel) {
        value = if (coverLabel) loadCover(context, shownTrack.artPath) else null
    }

    val supplyAngle = remember { mutableFloatStateOf(0f) }
    val takeUpAngle = remember { mutableFloatStateOf(0f) }
    val motor = remember { Motor() }
    val currentProgress by rememberUpdatedState(shownProgress)
    val running = isPlaying && engaged
    LaunchedEffect(running) {
        var last = withFrameNanos { it }
        // The motor needs a moment to get up to speed, and to run out.
        while (running || motor.speed > .01f) {
            withFrameNanos { now ->
                val seconds = ((now - last) / 1_000_000_000f).coerceAtMost(.1f)
                last = now
                motor.speed += ((if (running) 1f else 0f) - motor.speed) * min(1f, seconds * 6f)
                // The tape runs at one speed, so the fuller reel turns more slowly.
                val run = seconds * 4600f * motor.speed
                supplyAngle.floatValue = (supplyAngle.floatValue - run / woundRadius(1f - currentProgress)) % 360f
                takeUpAngle.floatValue = (takeUpAngle.floatValue - run / woundRadius(currentProgress)) % 360f
            }
        }
        motor.speed = 0f
    }

    Box(Modifier.at(g, 18f, 100f, 298f, 460f).clip(RoundedCornerShape((11f * g.px).toDp()))) {
        val bay = g.local
        Box(
            Modifier
                .at(bay, 17f, 22f, 264f, 416f)
                .graphicsLayer { translationY = slide.value * g.px }
                .drawBehind { art(art.shared.tapeShadow, g.px, -20f, -20f, 304f, 456f) }
        ) {
            Canvas(Modifier.fillMaxSize()) { windings(g.px, art, shownProgress) }
            for ((y, angle) in listOf(TAKE_UP_Y to takeUpAngle, SUPPLY_Y to supplyAngle)) {
                Hub(bay, art.shared.hub, y) { rotationZ = angle.floatValue }
                Hub(bay, art.shared.spindle, y) {
                    // Small and dark while it is deep down, full size once it is up between the teeth.
                    val up = rise.value
                    rotationZ = angle.floatValue + mesh.value
                    scaleX = .6f + .4f * up
                    scaleY = scaleX
                    alpha = up.coerceIn(0f, 1f)
                }
            }
            CassetteFront(bay, art, shownTrack, shownStripes, cover?.takeIf { it.path == shownTrack.artPath })
        }
        Canvas(Modifier.fillMaxSize()) { art(art.shared.lid, g.px, 0f, 0f, 298f, 460f) }
    }
}

/** How far up the cassette goes to be out of sight. */
private const val OUT = -450f

private class HeldLook(var stripes: List<Int>, var progress: Float)

private class Motor(var speed: Float = 0f)

/** A cover for the label, and whether a dark pen reads better on it than a white one. */
private class LabelCover(val path: String, val image: ImageBitmap, val darkPen: Boolean)

private suspend fun loadCover(context: Context, path: String?): LabelCover? {
    if (path.isNullOrBlank()) return null
    return withContext(Dispatchers.IO) {
        val uri = if ("://" in path) Uri.parse(path) else Uri.fromFile(File(path))
        val request = ImageRequest.Builder(context)
            .data(uri)
            .size(1024)
            .allowHardware(false)
            .memoryCacheKey("retro_label_$path")
            .diskCacheKey("retro_label_$path")
            .build()
        val bitmap = (context.imageLoader.execute(request).drawable as? BitmapDrawable)?.bitmap ?: return@withContext null
        val (_, top, _, height) = labelCrop(bitmap.width, bitmap.height)
        // Average brightness where the title is written: the upper third of the label.
        var light = 0.0
        for (iy in 0 until 8) for (ix in 0 until 24) {
            val p = bitmap.getPixel(bitmap.width * (2 * ix + 1) / 48, (top + height * .33f * (iy + .5f) / 8).toInt().coerceIn(0, bitmap.height - 1))
            light += .299 * channel(p, 0) + .587 * channel(p, 1) + .114 * channel(p, 2)
        }
        LabelCover(path, bitmap.asImageBitmap(), darkPen = light / (8 * 24) > 150)
    }
}

/** Left, top, width and height of the part of a cover that fills the wide label. */
private fun labelCrop(width: Int, height: Int): List<Int> {
    val wanted = 296f / 142f
    return if (width / height.toFloat() > wanted) {
        val w = (height * wanted).toInt()
        listOf((width - w) / 2, 0, w, height)
    } else {
        // Faces usually sit a little above the middle.
        val h = (width / wanted).toInt()
        listOf(0, ((height - h) * .42f).toInt(), width, h)
    }
}

/** Radius of the tape on a reel holding [share] of it, in cassette units. */
private fun woundRadius(share: Float): Float = sqrt(76f * 76f * share + 26f * 26f * (1f - share))

private fun DrawScope.windings(px: Float, art: RetroArt, progress: Float) {
    val window = Path().apply {
        addRoundRect(RoundRect(Rect(Offset(96f * px, 91f * px), Size(58f * px, 234f * px)), CornerRadius(28f * px)))
    }
    clipPath(window) {
        drawRect(Color(0xFF120C08))
        for ((y, share) in listOf(TAKE_UP_Y to progress, SUPPLY_Y to 1f - progress)) {
            val center = Offset(REEL_X * px, y * px)
            val radius = woundRadius(share) * TAPE_SCALE * px
            drawCircle(
                Brush.radialGradient(
                    0f to Color(0xFF2A160C), .72f to Color(0xFF4A2918), .93f to Color(0xFF5D3520), 1f to Color(0xFF1B0D06),
                    center = center, radius = radius
                ),
                radius, center
            )
            drawCircle(
                Brush.radialGradient(
                    0f to Color.Black.copy(alpha = .22f), .5f to Color.White.copy(alpha = .05f), 1f to Color.Black.copy(alpha = .22f),
                    center = center, radius = 1.8f * px, tileMode = TileMode.Repeated
                ),
                radius, center
            )
            val shade = center + Offset(0f, 2f * px)
            drawCircle(Brush.radialGradient(.8f to Color.Black.copy(alpha = .55f), 1f to Color.Transparent, center = shade, radius = 27f * px), 27f * px, shade)
        }
        art(art.shared.glare, px, 0f, 0f, 264f, 416f)
    }
}

@Composable
private fun Hub(g: RetroGrid, picture: ImageBitmap, y: Float, motion: GraphicsLayerScope.() -> Unit) {
    Canvas(Modifier.at(g, REEL_X - 23.5f, y - 23.5f, 47f, 47f).graphicsLayer(motion)) {
        art(picture, g.px, 0f, 0f, 47f, 47f)
    }
}

/** The shell, and on it the paper label: the cover's colours or the cover itself, and the title in pen. */
@Composable
private fun CassetteFront(g: RetroGrid, art: RetroArt, track: TrackEntity, stripes: List<Int>, cover: LabelCover?) {
    val colors = List(4) { i ->
        animateColorAsState(Color(stripes.getOrElse(i) { stripes.last() }), tween(500), label = "stripe$i")
    }
    val shapes = remember { LabelShapes() }
    val measurer = rememberTextMeasurer()
    val k = TAPE_SCALE * g.px

    // The pen writes at full size, smaller for long titles, and cuts off only very long ones.
    val pen = remember(track.uid, track.title) { penFor(track) }
    val textLeft = if (cover != null) 36f else 64f
    val room = (302f - textLeft) * k
    val fullSize = g.text(pen.size * TAPE_SCALE)
    val ink = when {
        cover == null -> pen.ink
        cover.darkPen -> Color(0xFF1D1B1A)
        else -> Color(0xFFFBF7EC)
    }
    val halo = if (cover == null) null
        else Shadow((if (cover.darkPen) Color.White else Color.Black).copy(alpha = .75f), Offset.Zero, 4f * k)
    val written = remember(track.title, pen, ink, room, fullSize) {
        val style = TextStyle(fontFamily = pen.family, color = ink, fontSize = fullSize, shadow = halo)
        val full = measurer.measure(track.title, style, maxLines = 1, softWrap = false)
        // Slightly under the exact fit: letter widths are rounded, and a hair too wide would cut the title off.
        val fit = (room * .97f / full.size.width.coerceAtLeast(1)).coerceIn(.55f, 1f)
        measurer.measure(
            track.title, style.copy(fontSize = fullSize * fit), overflow = TextOverflow.Ellipsis, maxLines = 1,
            constraints = Constraints(maxWidth = room.roundToInt())
        )
    }
    val smallSize = g.text(10.5f * TAPE_SCALE)
    val sideSize = g.text(18f * TAPE_SCALE)
    val minutes = remember(k, smallSize) {
        measurer.measure("90 min", TextStyle(fontFamily = ManropeFontFamily, fontWeight = FontWeight.Bold, color = Color(0xFF4D4A42), fontSize = smallSize))
    }
    val side = remember(k, sideSize) {
        measurer.measure("A", TextStyle(fontFamily = ManropeFontFamily, fontWeight = FontWeight.Bold, fontSize = sideSize))
    }

    Canvas(Modifier.fillMaxSize()) {
        art(art.shell, g.px, 0f, 0f, 264f, 416f)
        // From here on the cassette is upright: x runs along its length.
        withTransform({
            translate(0f, 340f * k)
            rotate(-90f, Offset.Zero)
        }) {
            withTransform({ scale(k, k, Offset.Zero) }) {
                drawPath(shapes.label, PaperCream)
                if (cover == null) {
                    shapes.stripes.forEachIndexed { i, path -> drawPath(path, colors[i].value) }
                    drawLine(Color(0xFF9FB0C4), Offset(36f, 60f), Offset(304f, 60f), .9f)
                    drawRoundRect(colors[3].value, Offset(30f, 26f), Size(24f, 24f), CornerRadius(3f))
                } else clipPath(shapes.label) {
                    val (left, top, width, height) = labelCrop(cover.image.width, cover.image.height)
                    drawImage(
                        cover.image, IntOffset(left, top), IntSize(width, height),
                        IntOffset(22, 18), IntSize(296, 142), filterQuality = FilterQuality.Medium
                    )
                    // A light veil under the title keeps it readable on busy covers.
                    val veil = if (cover.darkPen) Color.White else Color.Black
                    drawRect(
                        Brush.verticalGradient(listOf(veil.copy(alpha = .55f), Color.Transparent), 30f, 76f),
                        Offset(22f, 18f), Size(296f, 58f)
                    )
                }
            }
            if (cover == null) {
                val letter = if (colors[3].value.luminance() > .4f) CardInk else PaperCream
                drawText(side, letter, Offset(42f * k - side.size.width / 2f, 38f * k - side.size.height / 2f))
                drawText(minutes, topLeft = Offset(306f * k - minutes.size.width, 156f * k - minutes.firstBaseline))
            }
            val at = Offset(textLeft * k, 53.5f * k - written.firstBaseline)
            // Both passes share one paint, so each has to say how it draws or it inherits the other's outline.
            drawText(written, topLeft = at, shadow = halo ?: Shadow.None, drawStyle = Fill)
            if (pen.stroke > 0f) drawText(written, topLeft = at, shadow = Shadow.None, drawStyle = Stroke(pen.stroke * k)) // a slightly thicker pen
        }
        art(art.shared.paper, g.px, 0f, 0f, 264f, 416f)
    }
}

private class LabelShapes {
    private val window = Path().apply { addRoundRect(RoundRect(Rect(76f, 80f, 264f, 124f), CornerRadius(22f))) }
    val label = Path().apply { addRoundRect(RoundRect(Rect(22f, 18f, 318f, 160f), CornerRadius(7f))) }.minusWindow()
    val stripes = List(4) { i ->
        val top = 72f + i * 18f
        Path().apply { addRect(Rect(22f, top, 318f, top + if (i < 3) 18.3f else 18f)) }.minusWindow()
    }

    private fun Path.minusWindow() = Path.combine(PathOperation.Difference, this, window)
}

@Composable
private fun LcdScreen(
    g: RetroGrid,
    track: TrackEntity,
    positionMs: Int,
    durationMs: Int,
    isShuffle: Boolean,
    isRepeat: Boolean,
    onShuffle: () -> Unit,
    onRepeat: () -> Unit,
    onScrub: (Int) -> Unit,
    onSeek: (Int) -> Unit
) {
    // Liquid crystal floats above its backing, so the text throws a faint shadow on it.
    val ink = TextStyle(
        fontFamily = LcdFont,
        color = LcdInk,
        shadow = Shadow(LcdGhost, Offset(1.5f * g.px, 2f * g.px), 0.1f)
    )
    val large = ink.copy(fontSize = g.text(30f), lineHeight = g.text(30f))
    val small = ink.copy(fontSize = g.text(22f), lineHeight = g.text(24f))

    Row(Modifier.at(g, 32f, 590f, 326f, 31f), verticalAlignment = Alignment.CenterVertically) {
        Text(track.title, Modifier.weight(1f).basicMarquee(iterations = 3), style = large, maxLines = 1, softWrap = false)
        Spacer(Modifier.width((12f * g.px).toDp()))
        Text(clock(positionMs), style = large, maxLines = 1, softWrap = false)
    }
    Row(Modifier.at(g, 32f, 620f, 183f, 25f), verticalAlignment = Alignment.CenterVertically) {
        Text(track.artist, style = small, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
    LcdToggle(g, 215f, Icons.Default.Shuffle, "Shuffle", isShuffle, onShuffle)
    LcdToggle(g, 260f, Icons.Default.Repeat, "Repeat", isRepeat, onRepeat)
    Row(
        Modifier.at(g, 298f, 620f, 60f, 25f),
        horizontalArrangement = Arrangement.End,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text("-" + clock((durationMs - positionMs).coerceAtLeast(0)), style = small, maxLines = 1, softWrap = false)
    }

    LcdSeekBar(g, positionMs, durationMs, onScrub, onSeek)

    // Shade under the frame's upper edge and a soft reflection on the glass.
    Canvas(Modifier.at(g, 21f, 585f, 348f, 104f).clip(RoundedCornerShape((5f * g.px).toDp()))) {
        drawRect(Brush.verticalGradient(listOf(Color(0x8C0F1405), Color.Transparent), endY = 9f * g.px))
        drawRect(Brush.horizontalGradient(listOf(Color(0x590F1405), Color.Transparent), endX = 6f * g.px))
        drawRect(
            Brush.linearGradient(
                0f to Color.White.copy(alpha = .20f), .26f to Color.White.copy(alpha = .05f), .38f to Color.Transparent,
                .7f to Color.Transparent, 1f to Color.White.copy(alpha = .07f),
                start = Offset.Zero, end = Offset(size.width, size.height)
            )
        )
    }
}

@Composable
private fun LcdToggle(
    g: RetroGrid,
    x: Float,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    on: Boolean,
    onClick: () -> Unit
) {
    Box(
        Modifier
            .at(g, x, 611f, 44f, 42f)
            .semantics { stateDescription = if (on) "On" else "Off" }
            .clickable(remember { MutableInteractionSource() }, indication = null, role = Role.Switch, onClick = onClick)
    ) {
        Icon(icon, label, Modifier.at(g.local, 11.5f, 10.5f, 21f, 21f), tint = LcdInk.copy(alpha = if (on) 1f else .28f))
    }
}

@Composable
private fun LcdSeekBar(g: RetroGrid, positionMs: Int, durationMs: Int, onScrub: (Int) -> Unit, onSeek: (Int) -> Unit) {
    val scrub by rememberUpdatedState(onScrub)
    val seek by rememberUpdatedState(onSeek)
    val progress = if (durationMs > 0) (positionMs.toFloat() / durationMs).coerceIn(0f, 1f) else 0f
    Canvas(
        Modifier
            .at(g, 32f, 648f, 326f, 36f)
            .semantics {
                contentDescription = "Position in song"
                stateDescription = clock(positionMs)
                progressBarRangeInfo = ProgressBarRangeInfo(progress, 0f..1f)
                setProgress { target ->
                    seek((target.coerceIn(0f, 1f) * durationMs).toInt())
                    true
                }
            }
            .pointerInput(durationMs, g.px) {
                if (durationMs <= 0) return@pointerInput
                val inset = 6f * g.px
                fun time(x: Float) = (((x - inset) / (size.width - 2 * inset)).coerceIn(0f, 1f) * durationMs).toInt()
                awaitEachGesture {
                    val down = awaitFirstDown()
                    down.consume()
                    var target = time(down.position.x)
                    scrub(target)
                    while (true) {
                        val change = awaitPointerEvent().changes.firstOrNull { it.id == down.id } ?: break
                        change.consume()
                        if (!change.pressed) break
                        target = time(change.position.x)
                        scrub(target)
                    }
                    seek(target)
                }
            }
    ) {
        val u = g.px
        val y = size.height / 2f - 1f * u
        val bar = Size(size.width, 12f * u)
        fun marks(color: Color, shift: Offset) {
            val topLeft = Offset(0f, y - 6f * u) + shift
            drawRect(color, topLeft, Size(bar.width, 2f * u))
            drawRect(color, topLeft + Offset(0f, 10f * u), Size(bar.width, 2f * u))
            drawRect(color, topLeft + Offset(bar.width - 2f * u, 2f * u), Size(2f * u, 8f * u))
            var x = 0f
            while (x < bar.width - 2f * u) {
                drawRect(color, topLeft + Offset(x, 2f * u), Size(min(6f * u, bar.width - 2f * u - x), 8f * u))
                x += 9f * u
            }
            drawRect(color, Offset(progress * (bar.width - 12f * u), y - 13f * u) + shift, Size(12f * u, 26f * u))
        }
        marks(LcdGhost, Offset(1.5f * u, 2f * u))
        marks(LcdSegment, Offset.Zero)
    }
}

private fun clock(ms: Int): String {
    val seconds = ms.coerceAtLeast(0) / 1000
    val tail = (seconds % 60).toString().padStart(2, '0')
    val hours = seconds / 3600
    return if (hours > 0) "$hours:${(seconds / 60 % 60).toString().padStart(2, '0')}:$tail" else "${seconds / 60}:$tail"
}

/** Everything about the retro player's look that can be chosen. */
@Composable
internal fun RetroLookOptions(viewModel: MusicViewModel, ink: Color) {
    val color by viewModel.retroColor.collectAsStateWithLifecycle()
    val coverLabel by viewModel.retroCoverLabel.collectAsStateWithLifecycle()
    Column {
        RetroColorPicker(color, ink, onPick = { viewModel.setRetroColor(it) })
        Row(
            Modifier
                .fillMaxWidth()
                .toggleable(coverLabel, role = Role.Switch, onValueChange = { viewModel.setRetroCoverLabel(it) })
                .padding(vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Album cover on the cassette label", Modifier.weight(1f), color = ink, fontSize = 16.sp)
            Spacer(Modifier.width(12.dp))
            Switch(
                checked = coverLabel,
                onCheckedChange = null,
                colors = SwitchDefaults.colors(checkedTrackColor = CardRed, checkedThumbColor = Color.White)
            )
        }
    }
}

/** One round sample per colour set: the body, with a dot in the colour of its keys. */
@Composable
internal fun RetroColorPicker(current: RetroColor, ink: Color, onPick: (RetroColor) -> Unit) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        RetroColor.entries.forEach { color ->
            val isCurrent = color == current
            Column(
                Modifier
                    .weight(1f)
                    .semantics { selected = isCurrent }
                    .clickable(remember { MutableInteractionSource() }, indication = null, role = Role.RadioButton) { onPick(color) }
                    .padding(vertical = 4.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Canvas(Modifier.size(44.dp)) {
                    val radius = size.minDimension / 2f
                    if (isCurrent) drawCircle(ink, radius - 1.dp.toPx(), style = Stroke(2.dp.toPx()))
                    drawCircle(solid(color.body), radius - 5.dp.toPx())
                    drawCircle(ink.copy(alpha = .25f), radius - 5.dp.toPx(), style = Stroke(1.dp.toPx()))
                    drawCircle(solid(color.keys ?: RetroColor.SOURCE_KEYS), radius * .3f)
                }
                Text(
                    color.displayName, color = ink, fontSize = 12.sp, maxLines = 1, softWrap = false,
                    fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Normal
                )
            }
        }
    }
}

/** The paper card from a cassette box, used for the queue and the lyrics. */
@Composable
private fun InlayCard(title: String, note: String, closeLabel: String, onClose: () -> Unit, content: @Composable ColumnScope.() -> Unit) {
    Surface(Modifier.fillMaxSize(), color = CardPaper, contentColor = CardInk) {
        Column(
            Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.systemBars.union(WindowInsets.displayCutout))
                .padding(horizontal = 20.dp)
        ) {
            Row(Modifier.fillMaxWidth().padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(title, fontFamily = Handwriting, fontSize = 40.sp, color = PenBlue)
                Spacer(Modifier.width(12.dp))
                Text(note, Modifier.weight(1f), fontFamily = LcdFont, fontSize = 20.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                IconButton(onClick = onClose) { Icon(Icons.Default.KeyboardArrowDown, closeLabel, tint = CardInk) }
            }
            Spacer(Modifier.fillMaxWidth().height(2.dp).background(CardRed))
            content()
        }
    }
}

@Composable
private fun QueueCard(viewModel: MusicViewModel, currentTrack: TrackEntity, onClose: () -> Unit) {
    val queue by viewModel.playbackController.currentPlaybackList.collectAsStateWithLifecycle()
    val current = queue.indexOfFirst { it.id == currentTrack.id }
    val listState = rememberLazyListState((current - 2).coerceAtLeast(0))
    InlayCard("Queue", if (current >= 0) "${current + 1} of ${queue.size}" else "${queue.size} songs", "Close queue", onClose) {
        LazyColumn(Modifier.fillMaxSize(), listState) {
            items(queue.size) { index ->
                val item = queue[index]
                val isCurrent = index == current
                Row(
                    Modifier
                        .fillMaxWidth()
                        .clickable {
                            viewModel.playbackController.playTrack(item)
                            onClose()
                        }
                        .drawBehind {
                            drawLine(Color(0xFFB9C3CC), Offset(0f, size.height), Offset(size.width, size.height), 1.dp.toPx())
                        }
                        .padding(vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val tint = if (isCurrent) CardRed else CardInk
                    Text("${index + 1}", Modifier.width(52.dp), fontFamily = LcdFont, fontSize = 20.sp, color = tint)
                    Column(Modifier.weight(1f)) {
                        Text(
                            item.title, color = tint, fontSize = 16.sp,
                            fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Normal,
                            maxLines = 1, overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            item.artist, color = CardInk.copy(alpha = .72f), fontSize = 13.sp,
                            maxLines = 1, overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LyricsCard(viewModel: MusicViewModel, track: TrackEntity, onClose: () -> Unit) {
    val lyrics = remember(track.lyrics) { LrcParser.parse(track.lyrics) }
    val progress by viewModel.playbackController.playbackProgress.collectAsStateWithLifecycle()
    val activeLine = if (lyrics.isSynchronized) {
        LrcParser.findActiveLineIndex(lyrics.lines, progress.position.toLong())
    } else -1
    val listState = rememberLazyListState()
    LaunchedEffect(activeLine) {
        if (activeLine >= 0 && !listState.isScrollInProgress) {
            listState.animateScrollToItem((activeLine - 4).coerceAtLeast(0))
        }
    }

    InlayCard("Lyrics", track.title, "Close lyrics", onClose) {
        LazyColumn(Modifier.fillMaxSize(), listState) {
            if (lyrics.isSynchronized) {
                items(lyrics.lines.size) { i ->
                    val line = lyrics.lines[i]
                    Text(
                        text = line.text,
                        color = if (i == activeLine) CardRed else CardInk.copy(alpha = .72f),
                        fontSize = 18.sp,
                        fontWeight = if (i == activeLine) FontWeight.Bold else FontWeight.Normal,
                        lineHeight = 26.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { viewModel.playbackController.seekTo(line.timeMs.toInt()) }
                            .padding(vertical = 8.dp)
                    )
                }
            } else item {
                Text(
                    text = lyrics.rawText.ifBlank { "No lyrics for this song." },
                    fontSize = 18.sp,
                    lineHeight = 28.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp)
                )
            }
        }
    }
}

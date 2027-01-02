package com.xanderai.lumaplayer.ui.screens

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.graphics.drawable.ColorDrawable
import android.os.Build
import android.view.ViewGroup
import android.view.WindowManager
import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.mandatorySystemGestures
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.QueueMusic
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.VideoLibrary
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.lerp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.DialogWindowProvider
import androidx.compose.ui.zIndex
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import coil.compose.AsyncImage
import coil.request.CachePolicy
import coil.request.ImageRequest
import coil.size.Scale
import com.xanderai.lumaplayer.data.model.CustomBackgroundType
import com.xanderai.lumaplayer.data.model.PresetBackgroundCategory
import com.xanderai.lumaplayer.data.model.PresetBackgroundItem
import com.xanderai.lumaplayer.data.model.PresetBackgrounds
import com.xanderai.lumaplayer.ui.components.LoopingMutedVideoBackground
import com.xanderai.lumaplayer.ui.components.LumaHapticsController
import com.xanderai.lumaplayer.ui.components.rememberLumaHaptics
import com.xanderai.lumaplayer.ui.theme.AureoPalette
import com.xanderai.lumaplayer.ui.theme.LocalLumaEffects
import com.xanderai.lumaplayer.ui.theme.LocalLumaPalette
import kotlin.math.abs
import kotlinx.coroutines.launch

private enum class BackgroundFilterTab(val label: String) {
    ALL("Todos"),
    STATIC("Estáticos"),
    ANIMATED("Animados")
}

private tailrec fun Context.findHostActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findHostActivity()
    else -> null
}

/**
 * Ensures full-screen Compose Dialog windows behave identically to the edge-to-edge Activity
 * window across Android 8.0–15 (display cutouts, transparent system bars, light/dark bar icons,
 * and full MATCH_PARENT layout) so top/bottom controls are never clipped or overlapped.
 */
@Composable
internal fun ConfigureEdgeToEdgeDialogWindow(isDark: Boolean) {
    val view = LocalView.current
    SideEffect {
        val window = (view.parent as? DialogWindowProvider)?.window ?: return@SideEffect
        WindowCompat.setDecorFitsSystemWindows(window, false)
        window.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
        window.setBackgroundDrawable(ColorDrawable(android.graphics.Color.TRANSPARENT))
        window.clearFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND)
        @Suppress("DEPRECATION")
        window.statusBarColor = android.graphics.Color.TRANSPARENT
        @Suppress("DEPRECATION")
        window.navigationBarColor = android.graphics.Color.TRANSPARENT
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            val attrs = window.attributes
            attrs.layoutInDisplayCutoutMode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_ALWAYS
            } else {
                WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
            }
            window.attributes = attrs
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            window.isStatusBarContrastEnforced = false
            window.isNavigationBarContrastEnforced = false
        }
        WindowCompat.getInsetsController(window, view).apply {
            isAppearanceLightStatusBars = !isDark
            isAppearanceLightNavigationBars = !isDark
        }
    }
}

/**
 * Computes safe-area padding for full-screen Dialogs by taking the per-edge maximum between
 * the Dialog's own `WindowInsets.safeDrawing` and the host Activity window's root systemBars +
 * displayCutout insets. Taking `maxOf` prevents BOTH double-applied padding and zero-inset
 * clipping bugs observed inside separate Dialog windows on Android 8–14 / OEM ROMs.
 */
@Composable
internal fun rememberGallerySafePadding(): PaddingValues {
    val context = LocalContext.current
    val view = LocalView.current
    val density = LocalDensity.current
    val layoutDirection = LocalLayoutDirection.current
    val dialogInsets = WindowInsets.safeDrawing
        .union(WindowInsets.systemBars)
        .union(WindowInsets.navigationBars)
        .union(WindowInsets.mandatorySystemGestures)
        .union(WindowInsets.displayCutout)
        .asPaddingValues()

    val hostDecorView = remember(context) { context.findHostActivity()?.window?.decorView }
    var insetTick by remember(hostDecorView, view) { mutableIntStateOf(0) }

    DisposableEffect(view, hostDecorView) {
        val layoutListener = android.view.View.OnLayoutChangeListener { _, _, _, _, _, _, _, _, _ ->
            insetTick++
        }
        val attachListener = object : android.view.View.OnAttachStateChangeListener {
            override fun onViewAttachedToWindow(v: android.view.View) {
                ViewCompat.requestApplyInsets(v)
                insetTick++
            }
            override fun onViewDetachedFromWindow(v: android.view.View) = Unit
        }
        view.addOnAttachStateChangeListener(attachListener)
        view.addOnLayoutChangeListener(layoutListener)
        hostDecorView?.addOnLayoutChangeListener(layoutListener)
        view.post { insetTick++ }
        onDispose {
            view.removeOnAttachStateChangeListener(attachListener)
            view.removeOnLayoutChangeListener(layoutListener)
            hostDecorView?.removeOnLayoutChangeListener(layoutListener)
        }
    }

    val insetMask = WindowInsetsCompat.Type.systemBars() or
        WindowInsetsCompat.Type.displayCutout() or
        WindowInsetsCompat.Type.mandatorySystemGestures()

    val dialogCompatInsets = remember(view, insetTick) {
        ViewCompat.getRootWindowInsets(view)?.getInsets(insetMask)
    }
    val hostInsets = remember(hostDecorView, insetTick) {
        hostDecorView?.let { ViewCompat.getRootWindowInsets(it)?.getInsets(insetMask) }
    }

    val maxLeftPx = maxOf(dialogCompatInsets?.left ?: 0, hostInsets?.left ?: 0)
    val maxTopPx = maxOf(dialogCompatInsets?.top ?: 0, hostInsets?.top ?: 0)
    val maxRightPx = maxOf(dialogCompatInsets?.right ?: 0, hostInsets?.right ?: 0)
    val maxBottomPx = maxOf(dialogCompatInsets?.bottom ?: 0, hostInsets?.bottom ?: 0)

    val hostLeftDp = with(density) { maxLeftPx.toDp() }
    val hostTopDp = with(density) { maxTopPx.toDp() }
    val hostRightDp = with(density) { maxRightPx.toDp() }
    val hostBottomDp = with(density) { maxBottomPx.toDp() }

    val hostStartDp = if (layoutDirection == LayoutDirection.Rtl) hostRightDp else hostLeftDp
    val hostEndDp = if (layoutDirection == LayoutDirection.Rtl) hostLeftDp else hostRightDp

    return PaddingValues(
        start = maxOf(dialogInsets.calculateStartPadding(layoutDirection), hostStartDp),
        top = maxOf(dialogInsets.calculateTopPadding(), hostTopDp),
        end = maxOf(dialogInsets.calculateEndPadding(layoutDirection), hostEndDp),
        bottom = maxOf(dialogInsets.calculateBottomPadding(), hostBottomDp)
    )
}

/**
 * Shared top action bar for both Background Gallery and Now Playing Gallery carousels.
 * Keeps "Volver", the current item title, and "Aplicar" permanently anchored inside the
 * safe area at the top of the screen so navigation bars or compact heights never clip them.
 */
@Composable
internal fun GalleryTopActionBar(
    title: String,
    subtitle: String,
    applyLabel: String,
    appliedLabel: String,
    isApplied: Boolean,
    settingsAccent: Color,
    haptics: LumaHapticsController,
    onBack: () -> Unit,
    onApply: () -> Unit
) {
    val palette = LocalLumaPalette.current
    val surfaceBg = if (palette.isDark) Color.White.copy(alpha = 0.08f) else palette.glassSurface
    val surfaceBorder = if (palette.isDark) Color.White.copy(alpha = 0.16f) else palette.glassSubtleBorder
    val applyBg by animateColorAsState(
        targetValue = if (isApplied) surfaceBg else settingsAccent,
        animationSpec = tween(durationMillis = 200),
        label = "gallery_apply_bg"
    )
    val applyContentColor = if (isApplied) palette.textPrimary else Color(0xFF0B0A07)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        // Explicit "Volver" pill button with minimum 42dp touch target
        Row(
            modifier = Modifier
                .heightIn(min = 42.dp)
                .clip(CircleShape)
                .background(surfaceBg)
                .border(1.dp, surfaceBorder, CircleShape)
                .clickable {
                    haptics.tick()
                    onBack()
                }
                .padding(start = 8.dp, end = 10.dp, top = 8.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = "Volver",
                tint = palette.textPrimary,
                modifier = Modifier.size(17.dp)
            )
            Text(
                text = "Volver",
                color = palette.textPrimary,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                softWrap = false
            )
        }

        // Centered/weighted active item title
        Column(
            modifier = Modifier.weight(1f),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = title,
                color = palette.textPrimary,
                fontSize = 14.sp,
                lineHeight = 16.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
            Text(
                text = subtitle,
                color = palette.textSecondary,
                fontSize = 10.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
        }

        // Always-visible "Aplicar" / "Aplicar diseño" / "Aplicado" button
        Row(
            modifier = Modifier
                .heightIn(min = 42.dp)
                .clip(CircleShape)
                .background(applyBg)
                .border(
                    width = 1.dp,
                    color = if (isApplied) settingsAccent.copy(alpha = 0.55f) else Color.Transparent,
                    shape = CircleShape
                )
                .clickable(enabled = !isApplied) {
                    haptics.impact()
                    onApply()
                }
                .padding(horizontal = 11.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            if (isApplied) {
                Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = null,
                    tint = settingsAccent,
                    modifier = Modifier.size(14.dp)
                )
            }
            Text(
                text = if (isApplied) appliedLabel else applyLabel,
                color = applyContentColor,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                softWrap = false
            )
        }
    }
}

@Composable
internal fun BackgroundGalleryDialog(
    activePresetId: String,
    hasCustomFileBackground: Boolean,
    backgroundBlur: Float,
    backgroundDim: Float,
    backgroundBrightness: Float,
    initialPreviewId: String? = null,
    onApplyPreset: (String) -> Unit,
    onResetToDefault: () -> Unit,
    onDismiss: () -> Unit
) {
    val palette = LocalLumaPalette.current
    val effects = LocalLumaEffects.current
    val haptics = rememberLumaHaptics()
    val scope = rememberCoroutineScope()
    val settingsAccent = if (palette.isDark) AureoPalette.GoldLight else palette.accentPrimary

    val allItems = remember { PresetBackgrounds.all }
    var selectedFilter by remember { mutableStateOf(BackgroundFilterTab.ALL) }
    var showInterfaceMock by remember { mutableStateOf(true) }

    val filteredItems = remember(selectedFilter, allItems) {
        when (selectedFilter) {
            BackgroundFilterTab.ALL -> allItems
            BackgroundFilterTab.STATIC -> PresetBackgrounds.staticItems
            BackgroundFilterTab.ANIMATED -> PresetBackgrounds.animatedItems
        }
    }

    val startItemId = initialPreviewId ?: activePresetId
    val initialIndex = remember(startItemId, allItems) {
        allItems.indexOfFirst { it.id == startItemId }.coerceAtLeast(0)
    }

    val pagerState = rememberPagerState(
        initialPage = initialIndex,
        pageCount = { filteredItems.size.coerceAtLeast(1) }
    )

    // Keep pager index inside bounds and focus the active background when switching filter tabs,
    // without overriding initialPreviewId on the very first launch.
    var isFirstFilterSync by remember { mutableStateOf(true) }
    var pendingTargetId by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(selectedFilter, filteredItems) {
        if (isFirstFilterSync) {
            isFirstFilterSync = false
            return@LaunchedEffect
        }
        val targetId = pendingTargetId ?: activePresetId
        val targetIndex = filteredItems.indexOfFirst { it.id == targetId }.coerceAtLeast(0)
        pendingTargetId = null
        if (pagerState.currentPage != targetIndex) {
            pagerState.scrollToPage(targetIndex)
        }
    }

    val currentIndex = pagerState.currentPage.coerceIn(0, (filteredItems.size - 1).coerceAtLeast(0))
    val currentItem = filteredItems[currentIndex]
    val isCurrentlyApplied = !hasCustomFileBackground && activePresetId == currentItem.id
    val isDefaultActive = !hasCustomFileBackground && activePresetId == PresetBackgrounds.DEFAULT_ID

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        ConfigureEdgeToEdgeDialogWindow(isDark = palette.isDark)
        BackHandler(onBack = onDismiss)

        val safePadding = rememberGallerySafePadding()

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            palette.backgroundTop,
                            palette.backgroundMid,
                            palette.backgroundBottom
                        )
                    )
                )
        ) {
            // Subtle warm obsidian-gold ambient tint behind the spatial carousel
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                AureoPalette.GoldAmbient.copy(alpha = if (palette.isDark) 0.22f else 0.10f),
                                AureoPalette.GoldRich.copy(alpha = if (palette.isDark) 0.08f else 0.05f),
                                Color.Transparent
                            ),
                            radius = 960f
                        )
                    )
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(safePadding)
            ) {
                // Always-visible top bar: Volver | Background Name & Category | Aplicar
                GalleryTopActionBar(
                    title = currentItem.title,
                    subtitle = buildString {
                        append(currentItem.category.label)
                        if (currentItem.isDefault) append(" · Original")
                        if (isCurrentlyApplied) append(" · Activo")
                    },
                    applyLabel = "Aplicar",
                    appliedLabel = "Aplicado",
                    isApplied = isCurrentlyApplied,
                    settingsAccent = settingsAccent,
                    haptics = haptics,
                    onBack = onDismiss,
                    onApply = { onApplyPreset(currentItem.id) }
                )

                // Compact filter strip + discreet "Ver fondo" toggle
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    BackgroundFilterPillBar(
                        selectedTab = selectedFilter,
                        settingsAccent = settingsAccent,
                        haptics = haptics,
                        modifier = Modifier.weight(1f),
                        onSelectTab = { nextTab ->
                            if (nextTab != selectedFilter) {
                                pendingTargetId = currentItem.id
                                selectedFilter = nextTab
                            }
                        }
                    )

                    Row(
                        modifier = Modifier
                            .heightIn(min = 34.dp)
                            .clip(CircleShape)
                            .background(
                                if (palette.isDark) Color.White.copy(alpha = 0.08f)
                                else Color.White.copy(alpha = 0.65f)
                            )
                            .border(
                                1.dp,
                                if (palette.isDark) Color.White.copy(alpha = 0.15f) else palette.glassSubtleBorder,
                                CircleShape
                            )
                            .clickable {
                                haptics.tick()
                                showInterfaceMock = !showInterfaceMock
                            }
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = if (showInterfaceMock) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                            contentDescription = if (showInterfaceMock) "Ocultar interfaz" else "Mostrar interfaz",
                            tint = palette.textPrimary,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = if (showInterfaceMock) "Fondo" else "UI",
                            color = palette.textPrimary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }

                if (hasCustomFileBackground) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 3.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(settingsAccent.copy(alpha = 0.12f))
                            .border(1.dp, settingsAccent.copy(alpha = 0.28f), RoundedCornerShape(12.dp))
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Info,
                            contentDescription = null,
                            tint = settingsAccent,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "Tienes un fondo propio activo. Pulsar «Aplicar» lo reemplazará.",
                            color = palette.textPrimary,
                            fontSize = 11.sp,
                            lineHeight = 14.sp,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                // Protagonist Horizontal Carousel + responsive compact-screen fallback
                BoxWithConstraints(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) {
                    val availableWidth = maxWidth
                    val availableHeight = maxHeight
                    val isCompactHeight = availableHeight < 420.dp
                    val cardWidth = (availableWidth * 0.65f).coerceIn(198.dp, 320.dp)
                    val horizontalContentPadding = ((availableWidth - cardWidth) / 2f).coerceAtLeast(28.dp)

                    val carouselBlock: @Composable (Modifier) -> Unit = { blockModifier ->
                        HorizontalPager(
                            state = pagerState,
                            contentPadding = PaddingValues(horizontal = horizontalContentPadding),
                            pageSpacing = (-6).dp,
                            beyondViewportPageCount = 2,
                            key = { idx -> filteredItems[idx].id },
                            modifier = blockModifier
                        ) { page ->
                            val item = filteredItems[page]
                            val isItemApplied = !hasCustomFileBackground && activePresetId == item.id
                            val isSettledCurrent = page == pagerState.settledPage &&
                                page == pagerState.currentPage &&
                                !pagerState.isScrollInProgress
                            val signedOffset = (pagerState.currentPage - page) + pagerState.currentPageOffsetFraction
                            val absOffset = abs(signedOffset).coerceIn(0f, 1.5f)
                            val clampedOffset = absOffset.coerceAtMost(1f)
                            val allowMotion = effects.effectiveAnimations && !effects.reducedMotion

                            val cardScale = if (allowMotion) {
                                lerp(1f, 0.77f, clampedOffset)
                            } else {
                                if (page == currentIndex) 1f else 0.88f
                            }
                            val cardAlpha = if (allowMotion) {
                                lerp(1f, 0.58f, clampedOffset)
                            } else {
                                if (page == currentIndex) 1f else 0.70f
                            }
                            val cardRotationY = if (allowMotion) {
                                (signedOffset * -24f).coerceIn(-28f, 28f)
                            } else {
                                0f
                            }

                            BackgroundCarouselCard(
                                item = item,
                                isActive = isItemApplied,
                                isSettledCurrent = isSettledCurrent,
                                showInterfaceMock = showInterfaceMock,
                                compact = isCompactHeight,
                                backgroundBlur = backgroundBlur,
                                backgroundDim = backgroundDim,
                                backgroundBrightness = backgroundBrightness,
                                settingsAccent = settingsAccent,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .zIndex(2f - absOffset * 0.65f)
                                    .graphicsLayer {
                                        cameraDistance = 16f * density
                                        rotationY = cardRotationY
                                        scaleX = cardScale
                                        scaleY = cardScale
                                        translationX = if (allowMotion) {
                                            signedOffset * -26.dp.toPx()
                                        } else {
                                            0f
                                        }
                                        alpha = cardAlpha
                                    }
                                    .clickable(enabled = page != currentIndex) {
                                        haptics.tick()
                                        scope.launch { pagerState.animateScrollToPage(page) }
                                    }
                            )
                        }
                    }

                    if (isCompactHeight) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.Center
                        ) {
                            carouselBlock(
                                Modifier
                                    .fillMaxWidth()
                                    .height(maxOf(availableHeight - 16.dp, 260.dp))
                                    .padding(vertical = 6.dp)
                            )
                        }
                    } else {
                        carouselBlock(
                            Modifier
                                .fillMaxSize()
                                .padding(top = 10.dp, bottom = 10.dp)
                        )
                    }
                }

                // Bottom metadata, position indicator, and optional "Original" restore chip
                BackgroundCarouselFooter(
                    item = currentItem,
                    currentIndex = currentIndex,
                    totalCount = filteredItems.size,
                    isApplied = isCurrentlyApplied,
                    canResetToDefault = !isDefaultActive,
                    isAnimatedPausedForBattery = currentItem.category == PresetBackgroundCategory.ANIMATED &&
                        effects.batterySaverMode,
                    settingsAccent = settingsAccent,
                    haptics = haptics,
                    onPrevious = {
                        if (currentIndex > 0) {
                            haptics.tick()
                            scope.launch { pagerState.animateScrollToPage(currentIndex - 1) }
                        }
                    },
                    onNext = {
                        if (currentIndex < filteredItems.lastIndex) {
                            haptics.tick()
                            scope.launch { pagerState.animateScrollToPage(currentIndex + 1) }
                        }
                    },
                    onResetToDefault = {
                        haptics.impact()
                        onResetToDefault()
                        val defaultIndex = filteredItems.indexOfFirst { it.id == PresetBackgrounds.DEFAULT_ID }
                        if (defaultIndex >= 0) {
                            scope.launch { pagerState.animateScrollToPage(defaultIndex) }
                        } else {
                            pendingTargetId = PresetBackgrounds.DEFAULT_ID
                            selectedFilter = BackgroundFilterTab.ALL
                        }
                    }
                )
            }
        }
    }
}

@Composable
private fun BackgroundFilterPillBar(
    selectedTab: BackgroundFilterTab,
    settingsAccent: Color,
    haptics: LumaHapticsController,
    modifier: Modifier = Modifier,
    onSelectTab: (BackgroundFilterTab) -> Unit
) {
    val palette = LocalLumaPalette.current
    val pillBg = if (palette.isDark) Color.White.copy(alpha = 0.06f) else Color.White.copy(alpha = 0.56f)
    val pillBorder = if (palette.isDark) Color.White.copy(alpha = 0.14f) else palette.glassSubtleBorder

    Row(
        modifier = modifier
            .clip(CircleShape)
            .background(pillBg)
            .border(1.dp, pillBorder, CircleShape)
            .padding(3.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        val options = remember {
            listOf(
                BackgroundFilterTab.ALL to "Todos (${PresetBackgrounds.all.size})",
                BackgroundFilterTab.STATIC to "Estáticos",
                BackgroundFilterTab.ANIMATED to "Animados"
            )
        }
        options.forEach { (tab, label) ->
            val selected = selectedTab == tab
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(CircleShape)
                    .background(
                        if (selected) {
                            if (palette.isDark) AureoPalette.ActivePillDark.copy(alpha = 0.94f)
                            else AureoPalette.GoldRich.copy(alpha = 0.16f)
                        } else {
                            Color.Transparent
                        }
                    )
                    .then(
                        if (selected) Modifier.border(1.dp, settingsAccent.copy(alpha = 0.80f), CircleShape)
                        else Modifier
                    )
                    .clickable {
                        haptics.tick()
                        onSelectTab(tab)
                    }
                    .padding(horizontal = 6.dp, vertical = 6.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = label,
                    color = if (selected) palette.textPrimary else palette.textSecondary,
                    fontSize = 11.sp,
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    softWrap = false
                )
            }
        }
    }
}

@Composable
private fun BackgroundCarouselCard(
    item: PresetBackgroundItem,
    isActive: Boolean,
    isSettledCurrent: Boolean,
    showInterfaceMock: Boolean,
    compact: Boolean,
    backgroundBlur: Float,
    backgroundDim: Float,
    backgroundBrightness: Float,
    settingsAccent: Color,
    modifier: Modifier = Modifier
) {
    val palette = LocalLumaPalette.current
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val effects = LocalLumaEffects.current
    val shape = RoundedCornerShape(26.dp)

    val brightnessFilter = remember(backgroundBrightness) {
        ColorFilter.colorMatrix(
            ColorMatrix().apply {
                setToScale(backgroundBrightness, backgroundBrightness, backgroundBrightness, 1f)
            }
        )
    }

    val previewBlurModifier = if (
        showInterfaceMock &&
        backgroundBlur > 0.02f &&
        !effects.batterySaverMode &&
        isSettledCurrent
    ) {
        Modifier.blur((backgroundBlur * 26f).dp)
    } else {
        Modifier
    }
    val dimAlpha = if (showInterfaceMock) backgroundDim.coerceIn(0.08f, 0.82f) else 0f

    val thumbRequest = remember(context, item.thumbnailResId) {
        ImageRequest.Builder(context)
            .data(item.thumbnailResId)
            .scale(Scale.FILL)
            .allowRgb565(true)
            .memoryCachePolicy(CachePolicy.ENABLED)
            .crossfade(false)
            .build()
    }

    val shouldPlayLiveVideo = item.mediaType == CustomBackgroundType.VIDEO &&
        item.videoResId != null &&
        isSettledCurrent &&
        !effects.batterySaverMode

    Box(
        modifier = modifier
            .clip(shape)
            .background(AureoPalette.Obsidian)
            .border(
                width = if (isActive) 2.dp else 1.dp,
                color = if (isActive) settingsAccent else Color.White.copy(alpha = if (palette.isDark) 0.18f else 0.30f),
                shape = shape
            )
    ) {
        // Cached thumbnail underneath guarantees instant visual fill with zero black flash
        AsyncImage(
            model = thumbRequest,
            contentDescription = item.title,
            contentScale = ContentScale.Crop,
            colorFilter = brightnessFilter,
            modifier = Modifier
                .fillMaxSize()
                .then(previewBlurModifier)
        )

        // Full-res image for the centered static background
        if (item.mediaType != CustomBackgroundType.VIDEO && item.imageResId != null && isSettledCurrent) {
            val fullResRequest = remember(context, item.imageResId) {
                ImageRequest.Builder(context)
                    .data(item.imageResId)
                    .memoryCachePolicy(CachePolicy.ENABLED)
                    .crossfade(true)
                    .build()
            }
            AsyncImage(
                model = fullResRequest,
                contentDescription = item.title,
                contentScale = ContentScale.Crop,
                colorFilter = brightnessFilter,
                modifier = Modifier
                    .fillMaxSize()
                    .then(previewBlurModifier)
            )
        }

        // Live muted looping video ONLY on the centered settled page (auto-released on page change / exit)
        if (shouldPlayLiveVideo && item.videoResId != null) {
            val rawUri = remember(context.packageName, item.videoResId) {
                PresetBackgrounds.buildRawResourceUri(context.packageName, item.videoResId)
            }
            LoopingMutedVideoBackground(
                videoUri = rawUri,
                shouldPlay = true,
                brightness = backgroundBrightness,
                lifecycleOwner = lifecycleOwner,
                modifier = Modifier
                    .fillMaxSize()
                    .then(previewBlurModifier)
            )
        }

        if (dimAlpha > 0f) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = dimAlpha))
            )
        }

        // Top badges (category + active check)
        Row(
            modifier = Modifier
                .align(Alignment.TopStart)
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.58f))
                    .border(1.dp, Color.White.copy(alpha = 0.16f), CircleShape)
                    .padding(horizontal = 9.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                if (item.category == PresetBackgroundCategory.ANIMATED) {
                    Icon(
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = null,
                        tint = settingsAccent,
                        modifier = Modifier.size(12.dp)
                    )
                }
                Text(
                    text = when {
                        item.category == PresetBackgroundCategory.ANIMATED -> "ANIMADO"
                        item.isDefault -> "ORIGINAL"
                        else -> "ESTÁTICO"
                    },
                    color = Color.White,
                    fontSize = 9.5.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.5.sp,
                    maxLines = 1
                )
            }

            if (isActive) {
                Row(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(settingsAccent)
                        .padding(horizontal = 9.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = "Fondo activo",
                        tint = Color(0xFF0B0A07),
                        modifier = Modifier.size(12.dp)
                    )
                    Text(
                        text = "EN USO",
                        color = Color(0xFF0B0A07),
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.4.sp,
                        maxLines = 1
                    )
                }
            }
        }

        // Optional Liquid Glass UI preview mock inside the card
        if (showInterfaceMock) {
            PreviewInterfaceMock(
                settingsAccent = settingsAccent,
                compact = compact,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(
                        start = 16.dp,
                        end = 16.dp,
                        top = if (compact) 46.dp else 56.dp,
                        bottom = if (compact) 14.dp else 18.dp
                    )
            )
        }
    }
}

@Composable
private fun BackgroundCarouselFooter(
    item: PresetBackgroundItem,
    currentIndex: Int,
    totalCount: Int,
    isApplied: Boolean,
    canResetToDefault: Boolean,
    isAnimatedPausedForBattery: Boolean,
    settingsAccent: Color,
    haptics: LumaHapticsController,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onResetToDefault: () -> Unit
) {
    val palette = LocalLumaPalette.current
    val navBg = if (palette.isDark) Color.White.copy(alpha = 0.08f) else palette.glassSurface
    val navBorder = if (palette.isDark) Color.White.copy(alpha = 0.14f) else palette.glassSubtleBorder

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = when {
                isAnimatedPausedForBattery -> "${item.subtitle} · Ahorro de batería: pausa de vista previa"
                isApplied -> "En uso actualmente · ${item.subtitle}"
                else -> item.subtitle
            },
            color = if (isApplied) settingsAccent else palette.textSecondary,
            fontSize = 12.sp,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )

        // Row 1: Dot indicator with compact prev/next chevrons
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .clip(CircleShape)
                    .background(navBg)
                    .border(1.dp, navBorder, CircleShape)
                    .clickable(enabled = currentIndex > 0, onClick = onPrevious),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.ChevronLeft,
                    contentDescription = "Anterior",
                    tint = if (currentIndex > 0) palette.textPrimary else palette.textMuted.copy(alpha = 0.4f),
                    modifier = Modifier.size(18.dp)
                )
            }

            CarouselDotIndicator(
                currentIndex = currentIndex,
                totalCount = totalCount,
                accentColor = settingsAccent,
                inactiveColor = if (palette.isDark) Color.White.copy(alpha = 0.24f) else palette.textMuted.copy(alpha = 0.30f)
            )

            Box(
                modifier = Modifier
                    .size(30.dp)
                    .clip(CircleShape)
                    .background(navBg)
                    .border(1.dp, navBorder, CircleShape)
                    .clickable(enabled = currentIndex < totalCount - 1, onClick = onNext),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.ChevronRight,
                    contentDescription = "Siguiente",
                    tint = if (currentIndex < totalCount - 1) palette.textPrimary else palette.textMuted.copy(alpha = 0.4f),
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        // Row 2: Position counter + optional "Original" restore button
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "${currentIndex + 1} / $totalCount",
                color = palette.textPrimary,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier
                    .clip(CircleShape)
                    .background(navBg)
                    .border(1.dp, navBorder, CircleShape)
                    .padding(horizontal = 11.dp, vertical = 5.dp)
            )

            if (canResetToDefault) {
                Row(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(navBg)
                        .border(1.dp, navBorder, CircleShape)
                        .clickable { onResetToDefault() }
                        .padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Restore,
                        contentDescription = "Restaurar original",
                        tint = settingsAccent,
                        modifier = Modifier.size(13.dp)
                    )
                    Text(
                        text = "Original",
                        color = palette.textPrimary,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
        }
    }
}

@Composable
internal fun CarouselDotIndicator(
    currentIndex: Int,
    totalCount: Int,
    accentColor: Color,
    inactiveColor: Color,
    modifier: Modifier = Modifier
) {
    val visibleMax = 9
    val startIdx = if (totalCount <= visibleMax) {
        0
    } else {
        (currentIndex - visibleMax / 2).coerceIn(0, totalCount - visibleMax)
    }
    val endIdx = (startIdx + visibleMax).coerceAtMost(totalCount)

    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        for (i in startIdx until endIdx) {
            val isSelected = i == currentIndex
            val dotWidth by animateDpAsState(
                targetValue = if (isSelected) 18.dp else 6.dp,
                animationSpec = tween(durationMillis = 180),
                label = "carousel_dot_w"
            )
            val dotColor by animateColorAsState(
                targetValue = if (isSelected) accentColor else inactiveColor,
                animationSpec = tween(durationMillis = 180),
                label = "carousel_dot_c"
            )
            Box(
                modifier = Modifier
                    .height(6.dp)
                    .width(dotWidth)
                    .clip(CircleShape)
                    .background(dotColor)
            )
        }
    }
}

@Composable
private fun PreviewInterfaceMock(
    settingsAccent: Color,
    compact: Boolean = false,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(
            modifier = Modifier.widthIn(max = 520.dp),
            verticalArrangement = Arrangement.spacedBy(if (compact) 8.dp else 10.dp)
        ) {
            if (!compact) {
                Text(
                    text = "Aureo Player",
                    color = Color.White.copy(alpha = 0.94f),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            // Sample Liquid Glass card showing contrast & translucency
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(Color(0xFF141519).copy(alpha = 0.56f))
                    .border(1.dp, Color.White.copy(alpha = 0.22f), RoundedCornerShape(18.dp))
                    .padding(if (compact) 9.dp else 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(if (compact) 36.dp else 42.dp)
                        .clip(RoundedCornerShape(11.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(settingsAccent.copy(alpha = 0.80f), AureoPalette.GoldRich.copy(alpha = 0.72f))
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.GraphicEq,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(if (compact) 17.dp else 20.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Reproducción actual",
                        color = settingsAccent,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1
                    )
                    Text(
                        text = "Vista previa Liquid Glass",
                        color = Color.White,
                        fontSize = if (compact) 12.sp else 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "Aureo Player",
                        color = Color.White.copy(alpha = 0.74f),
                        fontSize = 10.5.sp,
                        maxLines = 1
                    )
                }
                Box(
                    modifier = Modifier
                        .size(if (compact) 28.dp else 32.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(if (compact) 16.dp else 18.dp)
                    )
                }
            }
        }

        // Bottom mini-player + navigation bar silhouette
        Column(
            modifier = Modifier.widthIn(max = 520.dp),
            verticalArrangement = Arrangement.spacedBy(if (compact) 6.dp else 8.dp)
        ) {
            if (!compact) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0xFF141519).copy(alpha = 0.56f))
                        .border(1.dp, Color.White.copy(alpha = 0.18f), RoundedCornerShape(16.dp))
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(9.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(settingsAccent.copy(alpha = 0.30f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.LibraryMusic,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Tu biblioteca",
                            color = Color.White,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1
                        )
                        Text(
                            text = "Cristal y legibilidad en vivo",
                            color = Color.White.copy(alpha = 0.70f),
                            fontSize = 10.sp,
                            maxLines = 1
                        )
                    }
                    Icon(
                        imageVector = Icons.Rounded.SkipNext,
                        contentDescription = null,
                        tint = Color.White.copy(alpha = 0.85f),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(CircleShape)
                    .background(Color(0xFF0A0B0E).copy(alpha = 0.68f))
                    .border(1.dp, Color.White.copy(alpha = 0.14f), CircleShape)
                    .padding(vertical = if (compact) 5.dp else 7.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Rounded.Home, contentDescription = null, tint = settingsAccent, modifier = Modifier.size(16.dp))
                Icon(Icons.Rounded.LibraryMusic, contentDescription = null, tint = Color.White.copy(alpha = 0.58f), modifier = Modifier.size(16.dp))
                Icon(Icons.Rounded.VideoLibrary, contentDescription = null, tint = Color.White.copy(alpha = 0.58f), modifier = Modifier.size(16.dp))
                Icon(Icons.Rounded.QueueMusic, contentDescription = null, tint = Color.White.copy(alpha = 0.58f), modifier = Modifier.size(16.dp))
                Icon(Icons.Rounded.Settings, contentDescription = null, tint = Color.White.copy(alpha = 0.58f), modifier = Modifier.size(16.dp))
            }
        }
    }
}

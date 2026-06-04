package com.easyobd.core.designsystem.theme

import androidx.compose.ui.graphics.Color

// ═══════════════════════════════════════════
//  Instrument Cluster Skin — Color Tokens
//  CSS → Compose: screens/styles.css
// ═══════════════════════════════════════════

// ── Tone-based surfaces (cool graphite, machined-panel depth) ──
val Surface0 = Color(0xFF0B0E12)      // screen base / lowest
val Surface1 = Color(0xFF11161C)
val Surface2 = Color(0xFF161D25)
val Surface3 = Color(0xFF1D2530)
val Surface4 = Color(0xFF26303C)      // raised
val LineColor = Color(0x14D6E2EE)     // rgba(214,226,238,.08)
val LineColor2 = Color(0x24D6E2EE)    // rgba(214,226,238,.14)
val HighlightInset = Color(0x0DFFFFFF) // top inner highlight = machined edge

// ── Text ──
val Text1 = Color(0xFFE9EEF3)
val Text2 = Color(0xFF9AA7B4)
val Text3 = Color(0xFF64717E)

// ── Brand / interactive (signal amber) ──
val Amber = Color(0xFFF6A31F)
val Amber2 = Color(0xFFFFBB47)
val AmberDim = Color(0x26F6A31F)      // rgba(246,163,31,.15)
val AmberLine = Color(0x66F6A31F)     // rgba(246,163,31,.4)
val OnAmber = Color(0xFF1A1304)

// ── Semantic status (the health vocabulary) ──
val StatusOk = Color(0xFF2FD396)
val StatusOkDim = Color(0x242FD396)
val StatusWarn = Color(0xFFF6A31F)    // same as amber — intentional
val StatusWarnDim = Color(0x26F6A31F)
val StatusAlarm = Color(0xFFFF4D54)
val StatusAlarmDim = Color(0x24FF4D54)

// ── Chart series (cool, distinct from status palette) ──
val ChartRpm = Color(0xFF4CB9FF)
val ChartThr = Color(0xFFB58CFF)
val ChartClt = Color(0xFF43E0C4)
val ChartMaf = Color(0xFFFF944D)
val ChartSpd = Color(0xFF7FE06B)

// ── Chart threshold bands (desaturated, behind trace) ──
val BandOk = Color(0x172FD396)        // rgba(47,211,150,.09)
val BandWarn = Color(0x1CF6A31F)      // rgba(246,163,31,.11)
val BandAlarm = Color(0x1FFF4D54)     // rgba(255,77,84,.12)

// ── Legacy aliases (backward compat during migration) ──
// Previous design system colors, mapped to nearest new equivalents
@Deprecated("Use Surface0", ReplaceWith("Surface0"))
val SurfaceDim = Surface0
@Deprecated("Use Surface2", ReplaceWith("Surface2"))
val SurfaceBase = Surface2
@Deprecated("Use Text1", ReplaceWith("Text1"))
val Steel80 = Text1
@Deprecated("Use Text2", ReplaceWith("Text2"))
val Steel60 = Text2
@Deprecated("Use Text3", ReplaceWith("Text3"))
val Steel40 = Text3
@Deprecated("Use Surface4", ReplaceWith("Surface4"))
val Steel20 = Surface4
@Deprecated("Use Amber", ReplaceWith("Amber"))
val Amber40 = Amber
@Deprecated("Use StatusOk", ReplaceWith("StatusOk"))
val StatusHealthy = StatusOk
@Deprecated("Use StatusWarn", ReplaceWith("StatusWarn"))
val StatusCaution = StatusWarn

package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// OpenDesign Precision Dark Cinema Palette (Linear × Raycast × Runway)
val IvoryCanvas = Color(0xFF08090A)          // Obsidian void canvas (never flat #000000)
val IvorySubtle = Color(0xFF0F1012)          // Docked chrome, panels & subtle surface layer
val PaperElevated = Color(0xFF15161A)        // Elevated cards, sheets & dialogs
val CreamSurface = Color(0xFF1C1E24)         // Chips, keycaps, input fills & inactive pills
val WarmSand = Color(0xFF23252D)             // Hairline 0.75dp borders & dividers
val WarmHairline = Color(0xFF323540)         // Outlined borders & active dividers

val EspressoInk = Color(0xFFF7F8F8)          // Warm-crisp primary text (prevents halation)
val EspressoDeep = Color(0xFFFFFFFF)         // Peak highlight white
val EspressoMuted = Color(0xFFA0A5B2)        // Cool slate secondary text
val EspressoSoft = Color(0xFF6B707D)         // Muted hints, timestamps & disabled labels

val BurntOrange = Color(0xFF5E6AD2)          // Linear Indigo primary CTA fill
val BurntOrangeBright = Color(0xFF7170FF)    // Luminous violet-indigo accent (icons, progress, active)
val BurntOrangeDeep = Color(0xFF4D58B8)      // Pressed indigo state
val BurntOrangeContainer = Color(0xFF1B1F3A) // Deep tinted indigo container
val BurntOrangeSoft = Color(0xFF39407A)      // Subtle indigo border

// Restrained semantic & secondary accents
val SageOlive = Color(0xFF10B981)            // Emerald ready / hardware-active indicator
val SageContainer = Color(0xFF102820)
val OchreGold = Color(0xFFF59E0B)            // Warm amber highlight
val OchreContainer = Color(0xFF2A2010)
val SlateInk = Color(0xFF828FFF)             // Soft periwinkle for playlists & EQ
val SlateContainer = Color(0xFF191D33)
val TerracottaRose = Color(0xFFFF6363)       // Raycast Red — destructive actions & errors only
val TerracottaContainer = Color(0xFF2E1417)

// Media Player Viewport & Frosted Glass Surfaces
val CinemaCharcoal = Color(0xFF050507)
val CinemaElevated = Color(0xFF101115)
val FrostedEspresso = Color(0xDB111217)      // Frosted obsidian glass over media
val FrostedEspressoStrong = Color(0xF00E0F12) // Docked translucent bar surface
val FrostedEspressoBorder = Color(0x1EFFFFFF) // Subtle 12% white hairline
val FrostedIvory = Color(0xF00F1012)
val FrostedIvoryBorder = Color(0x14FFFFFF)   // Moonlight wireframe border (8% white)
val OnPosterPrimary = Color(0xFFF7F8F8)
val OnPosterMuted = Color(0xFFB4B9C4)

// Curated cinema poster fallback gradients (obsidian / slate / indigo)
val PosterPaletteA = Pair(Color(0xFF1B1E2B), Color(0xFF0C0D12))
val PosterPaletteB = Pair(Color(0xFF181C26), Color(0xFF0A0B10))
val PosterPaletteC = Pair(Color(0xFF201D2E), Color(0xFF0D0C14))
val PosterPaletteD = Pair(Color(0xFF182226), Color(0xFF0B0E11))
val PosterPaletteE = Pair(Color(0xFF1D2028), Color(0xFF0B0C10))
val PosterPaletteF = Pair(Color(0xFF211F29), Color(0xFF0C0B10))

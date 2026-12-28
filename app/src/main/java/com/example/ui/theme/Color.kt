package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// Pure OLED Black Cinema Palette (True Black #000000 × Subtle Graphite × Pure White)
val IvoryCanvas = Color(0xFF000000)          // Pure OLED black background
val IvorySubtle = Color(0xFF0A0A0C)          // Subtle dark layer
val CreamSurface = Color(0xFF1A1A1E)         // Chip, input & inactive pill fill
val PaperElevated = Color(0xFF111113)        // Elevated dark card & sheet surface
val WarmSand = Color(0xFF222226)             // Refined dark hairline divider
val WarmHairline = Color(0xFF303036)         // Outlined borders

val EspressoInk = Color(0xFFFFFFFF)          // Pure white primary text/icons
val EspressoDeep = Color(0xFFFFFFFF)         // Pure white highlight
val EspressoMuted = Color(0xFF9A9AA6)        // Secondary cool graphite label
val EspressoSoft = Color(0xFF6B6B76)         // Subtle hint / placeholder

val BurntOrange = Color(0xFFFFFFFF)          // Pure White primary accent
val BurntOrangeBright = Color(0xFFFFFFFF)    // Pure White highlight
val BurntOrangeDeep = Color(0xFFDADAE0)      // Soft platinum pressed state
val BurntOrangeContainer = Color(0xFF1F1F24) // Subtle elevated zinc container
val BurntOrangeSoft = Color(0xFF383840)      // Soft monochrome border

// Clean monochrome secondary accents (keeping subtle red only for delete actions)
val SageOlive = Color(0xFFFFFFFF)            // Crisp white status icon
val SageContainer = Color(0xFF24242B)
val OchreGold = Color(0xFFE5E5EC)            // Silver-white highlight
val OchreContainer = Color(0xFF24242B)
val SlateInk = Color(0xFFE5E5EC)             // Soft white for playlists/EQ icons
val SlateContainer = Color(0xFF24242B)
val TerracottaRose = Color(0xFFFF6B6B)       // Subtle red only for destructive actions
val TerracottaContainer = Color(0xFF33181A)

// Media Player Viewport & Frosted Floating Surfaces
val CinemaCharcoal = Color(0xFF000000)
val CinemaElevated = Color(0xFF0D0D10)
val FrostedEspresso = Color(0xCC141418)      // Frosted dark glass over media
val FrostedEspressoStrong = Color(0xF0101014)
val FrostedEspressoBorder = Color(0x2EFFFFFF)
val FrostedIvory = Color(0xEB1C1C22)         // Elevated frosted floating dock
val FrostedIvoryBorder = Color(0x2EFFFFFF)
val OnPosterPrimary = Color(0xFFFFFFFF)
val OnPosterMuted = Color(0xFFB4B4BE)

// Curated moody monochrome / neutral cinema poster gradients
val PosterPaletteA = Pair(Color(0xFF28282E), Color(0xFF0D0D10))
val PosterPaletteB = Pair(Color(0xFF1F2329), Color(0xFF0A0C10))
val PosterPaletteC = Pair(Color(0xFF26232C), Color(0xFF0C0B0F))
val PosterPaletteD = Pair(Color(0xFF292622), Color(0xFF0E0C0A))
val PosterPaletteE = Pair(Color(0xFF222429), Color(0xFF0B0C0E))
val PosterPaletteF = Pair(Color(0xFF27272A), Color(0xFF0C0C0E))

package com.example.ui.wallpapers

import androidx.compose.ui.graphics.Color

enum class WallpaperCategory(val label: String) {
    ALL("All 100"),
    SKY_COSMOS("Sky & Cosmos"),
    BOTANICAL("Botanical"),
    OCEAN("Ocean & Rain"),
    SILK_MINIMAL("Silk & Paper"),
    GEOMETRIC("Geometric"),
    NEON_CYBER("Neon & Cyber"),
    PASTEL_DREAM("Pastel Dream"),
    VINTAGE("Vintage Journal"),
    ABSTRACT_PAINT("Abstract Paint"),
    SEASONS_COZY("Seasons & Cozy"),
}

enum class WallpaperPattern {
    AURORA_RIBBONS,
    STARFIELD,
    BOTANICAL_LEAVES,
    OCEAN_WAVES,
    ART_DECO,
    CYBER_GRID,
    BOKEH_ORBS,
    WATERCOLOR_BLOBS,
    RAIN_STREAKS,
    TERRAZZO,
    ORIGAMI_FACETS,
    MARBLE_VEINS,
    HONEYCOMB,
    SUNBURST,
    MOUNTAIN_LAYERS,
    CHERRY_PETALS,
}

data class DiaryWallpaper(
    val id: Int,
    val name: String,
    val category: WallpaperCategory,
    val colors: List<Color>,
    val pattern: WallpaperPattern,
    val isDark: Boolean,
    val seed: Int = id * 137 + 19,
)

object WallpaperCatalog {

    private data class Spec(
        val name: String,
        val c1: Long,
        val c2: Long,
        val c3: Long,
        val pattern: WallpaperPattern,
        val isDark: Boolean,
    )

    val allWallpapers: List<DiaryWallpaper> by lazy {
        val entries = buildList {
            // 1..10: Sky & Cosmos
            addAll(
                listOf(
                    Spec("Aurora Borealis", 0xFF0A192F, 0xFF155E63, 0xFF76E5B1, WallpaperPattern.AURORA_RIBBONS, true),
                    Spec("Midnight Nebula", 0xFF120C29, 0xFF3E1E68, 0xFFE467A6, WallpaperPattern.STARFIELD, true),
                    Spec("Crescent Dusk", 0xFF1C1B3A, 0xFF4B3D78, 0xFFF3B492, WallpaperPattern.MOUNTAIN_LAYERS, true),
                    Spec("Shooting Stars", 0xFF0B1021, 0xFF1E2B58, 0xFFFCE38A, WallpaperPattern.STARFIELD, true),
                    Spec("Solar Flare", 0xFF2D0A1A, 0xFF9B2948, 0xFFFFB26B, WallpaperPattern.SUNBURST, true),
                    Spec("Milky Way Mist", 0xFF0F172A, 0xFF312E81, 0xFFA5B4FC, WallpaperPattern.BOKEH_ORBS, true),
                    Spec("Golden Eclipse", 0xFF141115, 0xFF3C2A21, 0xFFE6B87D, WallpaperPattern.ART_DECO, true),
                    Spec("Lavender Twilight", 0xFF2B2246, 0xFF6B4C9A, 0xFFF4C4F3, WallpaperPattern.AURORA_RIBBONS, true),
                    Spec("Starlight Frost", 0xFF102542, 0xFF28587B, 0xFFB8E1FF, WallpaperPattern.STARFIELD, true),
                    Spec("Comet Trail", 0xFF1A1033, 0xFF5B2C6F, 0xFF56CFE1, WallpaperPattern.AURORA_RIBBONS, true),
                ).mapIndexed { idx, s -> toWallpaper(idx + 1, WallpaperCategory.SKY_COSMOS, s) }
            )
            // 11..20: Botanical
            addAll(
                listOf(
                    Spec("Pressed Petals", 0xFFFBF3EE, 0xFFF3D5D2, 0xFFD98A82, WallpaperPattern.CHERRY_PETALS, false),
                    Spec("Sage Linen", 0xFFEFF5EE, 0xFFD2E2D0, 0xFF6E8E72, WallpaperPattern.BOTANICAL_LEAVES, false),
                    Spec("Kyoto Sakura", 0xFFFFF0F5, 0xFFFFC9DC, 0xFFE06D94, WallpaperPattern.CHERRY_PETALS, false),
                    Spec("Bamboo Mist", 0xFFE6F0EA, 0xFFB4D0BE, 0xFF3D6B52, WallpaperPattern.BOTANICAL_LEAVES, false),
                    Spec("Autumn Maple", 0xFFFDF2E9, 0xFFF4C7A1, 0xFFC05621, WallpaperPattern.BOTANICAL_LEAVES, false),
                    Spec("Mossy Forest", 0xFF12231A, 0xFF264D38, 0xFF81B29A, WallpaperPattern.BOTANICAL_LEAVES, true),
                    Spec("Lotus Pond", 0xFFE8F6F3, 0xFFB5E2DA, 0xFFE58AA4, WallpaperPattern.BOKEH_ORBS, false),
                    Spec("Lavender Field", 0xFFF4F0FA, 0xFFD9CCEE, 0xFF7F5FA8, WallpaperPattern.BOTANICAL_LEAVES, false),
                    Spec("Sunlit Meadow", 0xFFF9FBE7, 0xFFE6EE9C, 0xFF7CB342, WallpaperPattern.SUNBURST, false),
                    Spec("Ivy Trellis", 0xFF1B2E22, 0xFF355E43, 0xFFA3C9A8, WallpaperPattern.ART_DECO, true),
                ).mapIndexed { idx, s -> toWallpaper(idx + 11, WallpaperCategory.BOTANICAL, s) }
            )
            // 21..30: Ocean & Rain
            addAll(
                listOf(
                    Spec("Deep Abyss", 0xFF061A2B, 0xFF0E4266, 0xFF38BDF8, WallpaperPattern.OCEAN_WAVES, true),
                    Spec("Coral Reef", 0xFFE0F7FA, 0xFF80DEEA, 0xFFFF8A80, WallpaperPattern.OCEAN_WAVES, false),
                    Spec("Seafoam Tide", 0xFFECFDF5, 0xFFA7F3D0, 0xFF0D9488, WallpaperPattern.OCEAN_WAVES, false),
                    Spec("Raindrop Glass", 0xFF1E293B, 0xFF475569, 0xFF94A3B8, WallpaperPattern.RAIN_STREAKS, true),
                    Spec("Glacial Ice", 0xFFF0F9FF, 0xFFBAE6FD, 0xFF0284C7, WallpaperPattern.ORIGAMI_FACETS, false),
                    Spec("Sunset Cove", 0xFF2E1F47, 0xFFC06C84, 0xFFF8B195, WallpaperPattern.OCEAN_WAVES, true),
                    Spec("Bioluminescent Bay", 0xFF071324, 0xFF0F3554, 0xFF2DD4BF, WallpaperPattern.BOKEH_ORBS, true),
                    Spec("Misty Fjord", 0xFFE2ECEF, 0xFFAECCD6, 0xFF486D7A, WallpaperPattern.MOUNTAIN_LAYERS, false),
                    Spec("Monsoon Window", 0xFF1A242F, 0xFF34495E, 0xFF7FB3D5, WallpaperPattern.RAIN_STREAKS, true),
                    Spec("Pearl Lagoon", 0xFFF0FDFB, 0xFFC4F1EB, 0xFF2B908F, WallpaperPattern.MARBLE_VEINS, false),
                ).mapIndexed { idx, s -> toWallpaper(idx + 21, WallpaperCategory.OCEAN, s) }
            )
            // 31..40: Silk & Paper
            addAll(
                listOf(
                    Spec("Warm Parchment", 0xFFFAF6F0, 0xFFEFE4D4, 0xFFC4A784, WallpaperPattern.MARBLE_VEINS, false),
                    Spec("Blush Velvet", 0xFFFFF1F2, 0xFFFED7DF, 0xFFD9778F, WallpaperPattern.WATERCOLOR_BLOBS, false),
                    Spec("Espresso Cream", 0xFF2B211E, 0xFF4E3B34, 0xFFD7B9A5, WallpaperPattern.MARBLE_VEINS, true),
                    Spec("Slate Silk", 0xFF1E2229, 0xFF373E4B, 0xFF8C97A8, WallpaperPattern.AURORA_RIBBONS, true),
                    Spec("Champagne Satin", 0xFFFDF8EE, 0xFFF4E4C8, 0xFFC59B5F, WallpaperPattern.AURORA_RIBBONS, false),
                    Spec("Terracotta Clay", 0xFFFAF0EB, 0xFFECC6B5, 0xFFB85C38, WallpaperPattern.WATERCOLOR_BLOBS, false),
                    Spec("Cloud Nine", 0xFFF8FAFC, 0xFFE2E8F0, 0xFF94A3B8, WallpaperPattern.BOKEH_ORBS, false),
                    Spec("Matte Eucalyptus", 0xFFEDF4F0, 0xFFCDE0D5, 0xFF5B826D, WallpaperPattern.WATERCOLOR_BLOBS, false),
                    Spec("Charcoal Grain", 0xFF17171A, 0xFF2B2B31, 0xFF757582, WallpaperPattern.STARFIELD, true),
                    Spec("Ivory Letterpress", 0xFFFFFDF8, 0xFFF3EAD8, 0xFFAA8E65, WallpaperPattern.ART_DECO, false),
                ).mapIndexed { idx, s -> toWallpaper(idx + 31, WallpaperCategory.SILK_MINIMAL, s) }
            )
            // 41..50: Geometric
            addAll(
                listOf(
                    Spec("Art Deco Gold", 0xFF17151C, 0xFF2E2738, 0xFFE8C170, WallpaperPattern.ART_DECO, true),
                    Spec("Bauhaus Warm", 0xFFFDF6EC, 0xFFF3C677, 0xFFD1495B, WallpaperPattern.ORIGAMI_FACETS, false),
                    Spec("Prism Facets", 0xFF1D1B38, 0xFF4338CA, 0xFFF472B6, WallpaperPattern.ORIGAMI_FACETS, true),
                    Spec("Honeycomb Amber", 0xFFFFF8E6, 0xFFFDE098, 0xFFD97706, WallpaperPattern.HONEYCOMB, false),
                    Spec("Terrazzo Speckle", 0xFFFAF7F2, 0xFFE8DFD1, 0xFFC96D5D, WallpaperPattern.TERRAZZO, false),
                    Spec("Emerald Honey", 0xFF0D2620, 0xFF184D40, 0xFF5EEAD4, WallpaperPattern.HONEYCOMB, true),
                    Spec("Retro Sunburst", 0xFFFEF3C7, 0xFFFBBF24, 0xFFEA580C, WallpaperPattern.SUNBURST, false),
                    Spec("Diamond Lattice", 0xFF1E1B2E, 0xFF3F3766, 0xFFC084FC, WallpaperPattern.ART_DECO, true),
                    Spec("Paper Origami", 0xFFF1F5F9, 0xFFCBD5E1, 0xFF6366F1, WallpaperPattern.ORIGAMI_FACETS, false),
                    Spec("Midnight Hive", 0xFF111827, 0xFF1F2937, 0xFFFBBF24, WallpaperPattern.HONEYCOMB, true),
                ).mapIndexed { idx, s -> toWallpaper(idx + 41, WallpaperCategory.GEOMETRIC, s) }
            )
            // 51..60: Neon & Cyber
            addAll(
                listOf(
                    Spec("Cyber Synthwave", 0xFF140B29, 0xFF6D1B7B, 0xFF00F5D4, WallpaperPattern.CYBER_GRID, true),
                    Spec("Electric Orchid", 0xFF1A092B, 0xFF8E24AA, 0xFFFF6EC7, WallpaperPattern.AURORA_RIBBONS, true),
                    Spec("Laser Grid", 0xFF080E1C, 0xFF0F294A, 0xFF38BDF8, WallpaperPattern.CYBER_GRID, true),
                    Spec("Holographic Foil", 0xFF1D1633, 0xFF58439E, 0xFF67E8F9, WallpaperPattern.ORIGAMI_FACETS, true),
                    Spec("Emerald Matrix", 0xFF051A10, 0xFF0B3B24, 0xFF34D399, WallpaperPattern.RAIN_STREAKS, true),
                    Spec("Vaporwave Dusk", 0xFF281140, 0xFFC84B93, 0xFF5CE1E6, WallpaperPattern.SUNBURST, true),
                    Spec("Neon Tokyo Rain", 0xFF0F1020, 0xFF2A1B4E, 0xFFFF3E8A, WallpaperPattern.RAIN_STREAKS, true),
                    Spec("Plasma Arc", 0xFF120D26, 0xFF4C1D95, 0xFFA78BFA, WallpaperPattern.CYBER_GRID, true),
                    Spec("Ultraviolet Pulse", 0xFF1C0C30, 0xFF6B21A8, 0xFFF0ABFC, WallpaperPattern.BOKEH_ORBS, true),
                    Spec("Arcade Glow", 0xFF0B132B, 0xFF1C2541, 0xFFFDE047, WallpaperPattern.CYBER_GRID, true),
                ).mapIndexed { idx, s -> toWallpaper(idx + 51, WallpaperCategory.NEON_CYBER, s) }
            )
            // 61..70: Pastel Dream
            addAll(
                listOf(
                    Spec("Cotton Candy", 0xFFFFF0F7, 0xFFFFCFE8, 0xFF93C5FD, WallpaperPattern.WATERCOLOR_BLOBS, false),
                    Spec("Peach Sorbet", 0xFFFFF5EB, 0xFFFFD8B8, 0xFFFF8C69, WallpaperPattern.BOKEH_ORBS, false),
                    Spec("Matcha Latte", 0xFFF3F8EE, 0xFFD4E6C3, 0xFF6B9E5B, WallpaperPattern.WATERCOLOR_BLOBS, false),
                    Spec("Blueberry Milk", 0xFFF0F4FF, 0xFFC7D7FE, 0xFF6B7FD7, WallpaperPattern.BOKEH_ORBS, false),
                    Spec("Unicorn Haze", 0xFFFDF2FF, 0xFFE9D5FF, 0xFF7DD3FC, WallpaperPattern.AURORA_RIBBONS, false),
                    Spec("Strawberry Cloud", 0xFFFFEEF2, 0xFFFFC2D1, 0xFFFB7185, WallpaperPattern.CHERRY_PETALS, false),
                    Spec("Mint Macaron", 0xFFECFDF7, 0xFFBAF2DF, 0xFF34B395, WallpaperPattern.TERRAZZO, false),
                    Spec("Lemon Chiffon", 0xFFFFFCEB, 0xFFFEF0A8, 0xFFEAB308, WallpaperPattern.SUNBURST, false),
                    Spec("Lilac Dream", 0xFFF6F0FF, 0xFFE2CCFF, 0xFF9D6CE6, WallpaperPattern.STARFIELD, false),
                    Spec("Sherbet Swirl", 0xFFFFF4F0, 0xFFFFD1C1, 0xFFF4A261, WallpaperPattern.OCEAN_WAVES, false),
                ).mapIndexed { idx, s -> toWallpaper(idx + 61, WallpaperCategory.PASTEL_DREAM, s) }
            )
            // 71..80: Vintage Journal
            addAll(
                listOf(
                    Spec("Antique Map", 0xFFF5ECD8, 0xFFDEC8A4, 0xFF8C6239, WallpaperPattern.MARBLE_VEINS, false),
                    Spec("Wax Seal Crimson", 0xFF2B1016, 0xFF5E1B28, 0xFFD99B66, WallpaperPattern.ART_DECO, true),
                    Spec("Typewriter Sepia", 0xFFF3EBDF, 0xFFD8C6AE, 0xFF6B5340, WallpaperPattern.RAIN_STREAKS, false),
                    Spec("Pressed Ledger", 0xFFF7F4EC, 0xFFE3DCCB, 0xFF7D7463, WallpaperPattern.CYBER_GRID, false),
                    Spec("Victorian Damask", 0xFF221A24, 0xFF453147, 0xFFC8A97E, WallpaperPattern.ART_DECO, true),
                    Spec("Library Mahogany", 0xFF261512, 0xFF522D25, 0xFFD4A373, WallpaperPattern.HONEYCOMB, true),
                    Spec("Old Postcard", 0xFFFBF5E8, 0xFFE9D8B9, 0xFF9C6644, WallpaperPattern.TERRAZZO, false),
                    Spec("Ink Wash Scroll", 0xFFF4F3EF, 0xFFD2D0C8, 0xFF3B3B38, WallpaperPattern.MOUNTAIN_LAYERS, false),
                    Spec("Brass Compass", 0xFF182026, 0xFF2D3E4A, 0xFFD4AF37, WallpaperPattern.SUNBURST, true),
                    Spec("Polaroid Dusk", 0xFFF8F1EB, 0xFFE5C9BC, 0xFF8D5B65, WallpaperPattern.BOKEH_ORBS, false),
                ).mapIndexed { idx, s -> toWallpaper(idx + 71, WallpaperCategory.VINTAGE, s) }
            )
            // 81..90: Abstract Paint
            addAll(
                listOf(
                    Spec("Watercolor Bloom", 0xFFFBF3F7, 0xFFF2C6DE, 0xFF8AB6D6, WallpaperPattern.WATERCOLOR_BLOBS, false),
                    Spec("Marble Gold Vein", 0xFFF9F8F6, 0xFFE5E2DC, 0xFFC8A158, WallpaperPattern.MARBLE_VEINS, false),
                    Spec("Obsidian Gold Marble", 0xFF141417, 0xFF27272E, 0xFFE5B869, WallpaperPattern.MARBLE_VEINS, true),
                    Spec("Oil Pastel Sky", 0xFFFFF3E6, 0xFFF8C6A0, 0xFF95A8E8, WallpaperPattern.OCEAN_WAVES, false),
                    Spec("Gouache Horizon", 0xFFF3EFEA, 0xFFD5B8A3, 0xFF4A6B7C, WallpaperPattern.MOUNTAIN_LAYERS, false),
                    Spec("Swirl Marbling", 0xFF1B2432, 0xFF435A7A, 0xFFF2A65A, WallpaperPattern.AURORA_RIBBONS, true),
                    Spec("Confetti Joy", 0xFFFFFBF2, 0xFFFDE6B8, 0xFFEC4899, WallpaperPattern.TERRAZZO, false),
                    Spec("Stained Glass", 0xFF161B33, 0xFF474973, 0xFFF18F01, WallpaperPattern.ORIGAMI_FACETS, true),
                    Spec("Sahara Dunes", 0xFFFDF0E2, 0xFFF2C69E, 0xFFC26A3D, WallpaperPattern.OCEAN_WAVES, false),
                    Spec("Volcanic Ember", 0xFF1C1010, 0xFF4D1A18, 0xFFFF6B35, WallpaperPattern.WATERCOLOR_BLOBS, true),
                ).mapIndexed { idx, s -> toWallpaper(idx + 81, WallpaperCategory.ABSTRACT_PAINT, s) }
            )
            // 91..100: Seasons & Cozy
            addAll(
                listOf(
                    Spec("Fireplace Amber", 0xFF23120E, 0xFF5C2618, 0xFFF79D42, WallpaperPattern.BOKEH_ORBS, true),
                    Spec("Frost Window", 0xFFEEF7FC, 0xFFCEE7F5, 0xFF5B8FB9, WallpaperPattern.STARFIELD, false),
                    Spec("Pumpkin Spice", 0xFFFFF4E8, 0xFFF7CAA3, 0xFFD35400, WallpaperPattern.BOTANICAL_LEAVES, false),
                    Spec("Spring Drizzle", 0xFFEDF7F4, 0xFFC2E5DA, 0xFF499F85, WallpaperPattern.RAIN_STREAKS, false),
                    Spec("Summer Firefly", 0xFF0E1F19, 0xFF1E4435, 0xFFFDE68A, WallpaperPattern.BOKEH_ORBS, true),
                    Spec("Snowfall Pine", 0xFF12232E, 0xFF25485E, 0xFFE2F1F8, WallpaperPattern.MOUNTAIN_LAYERS, true),
                    Spec("Golden Harvest", 0xFFFEF7E4, 0xFFF9DC9B, 0xFFB7791F, WallpaperPattern.SUNBURST, false),
                    Spec("Starry Campfire", 0xFF131524, 0xFF2B2D48, 0xFFFF9F43, WallpaperPattern.STARFIELD, true),
                    Spec("Cozy Hot Cocoa", 0xFF2A1C19, 0xFF573B35, 0xFFE8C5B0, WallpaperPattern.CHERRY_PETALS, true),
                    Spec("Solstice Dawn", 0xFF231942, 0xFF9F5F80, 0xFFFFCA80, WallpaperPattern.MOUNTAIN_LAYERS, true),
                ).mapIndexed { idx, s -> toWallpaper(idx + 91, WallpaperCategory.SEASONS_COZY, s) }
            )
        }
        entries
    }

    private fun toWallpaper(id: Int, category: WallpaperCategory, s: Spec): DiaryWallpaper {
        return DiaryWallpaper(
            id = id,
            name = s.name,
            category = category,
            colors = listOf(Color(s.c1), Color(s.c2), Color(s.c3)),
            pattern = s.pattern,
            isDark = s.isDark,
        )
    }

    fun getById(id: Int): DiaryWallpaper {
        return allWallpapers.getOrElse((id - 1).coerceIn(0, allWallpapers.lastIndex)) {
            allWallpapers.first()
        }
    }
}

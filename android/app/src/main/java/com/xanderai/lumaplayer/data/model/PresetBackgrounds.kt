package com.xanderai.lumaplayer.data.model

import android.net.Uri
import androidx.annotation.DrawableRes
import androidx.annotation.RawRes
import androidx.compose.runtime.Immutable
import com.xanderai.lumaplayer.R

enum class PresetBackgroundCategory(val label: String) {
    STATIC("Estáticos"),
    ANIMATED("Animados")
}

@Immutable
data class PresetBackgroundItem(
    val id: String,
    val title: String,
    val subtitle: String,
    val category: PresetBackgroundCategory,
    val mediaType: CustomBackgroundType,
    @DrawableRes val thumbnailResId: Int,
    @DrawableRes val imageResId: Int? = null,
    @RawRes val videoResId: Int? = null,
    val isDefault: Boolean = false
)

object PresetBackgrounds {
    const val DEFAULT_ID: String = "eclipse_aureo"

    val all: List<PresetBackgroundItem> = listOf(
        // Fondos estáticos (5)
        PresetBackgroundItem(
            id = DEFAULT_ID,
            title = "Eclipse Áureo",
            subtitle = "Predeterminado de Aureo Player",
            category = PresetBackgroundCategory.STATIC,
            mediaType = CustomBackgroundType.IMAGE,
            thumbnailResId = R.drawable.bg_static_eclipse_aureo,
            imageResId = R.drawable.bg_static_eclipse_aureo,
            isDefault = true
        ),
        PresetBackgroundItem(
            id = "ondas_espectrales",
            title = "Ondas Espectrales",
            subtitle = "Onda de audio luminosa multicolor",
            category = PresetBackgroundCategory.STATIC,
            mediaType = CustomBackgroundType.IMAGE,
            thumbnailResId = R.drawable.bg_static_ondas_espectrales,
            imageResId = R.drawable.bg_static_ondas_espectrales
        ),
        PresetBackgroundItem(
            id = "seda_cromatica",
            title = "Seda Cromática",
            subtitle = "Pliegues fluidos en oro, cian y violeta",
            category = PresetBackgroundCategory.STATIC,
            mediaType = CustomBackgroundType.IMAGE,
            thumbnailResId = R.drawable.bg_static_seda_cromatica,
            imageResId = R.drawable.bg_static_seda_cromatica
        ),
        PresetBackgroundItem(
            id = "resonancia_sutil",
            title = "Resonancia Sutil",
            subtitle = "Anillos concéntricos y onda translúcida",
            category = PresetBackgroundCategory.STATIC,
            mediaType = CustomBackgroundType.IMAGE,
            thumbnailResId = R.drawable.bg_static_resonancia_sutil,
            imageResId = R.drawable.bg_static_resonancia_sutil
        ),
        PresetBackgroundItem(
            id = "brillo_aureo",
            title = "Brillo Áureo",
            subtitle = "Onda dorada cálida con partículas",
            category = PresetBackgroundCategory.STATIC,
            mediaType = CustomBackgroundType.IMAGE,
            thumbnailResId = R.drawable.bg_static_brillo_aureo,
            imageResId = R.drawable.bg_static_brillo_aureo
        ),
        // Fondos animados en bucle (6)
        PresetBackgroundItem(
            id = "panal_dual",
            title = "Panal Dual",
            subtitle = "Hexágonos en ámbar y cian animado",
            category = PresetBackgroundCategory.ANIMATED,
            mediaType = CustomBackgroundType.VIDEO,
            thumbnailResId = R.drawable.bg_thumb_anim_panal_dual,
            videoResId = R.raw.bg_anim_panal_dual
        ),
        PresetBackgroundItem(
            id = "mosaico_rgb",
            title = "Mosaico RGB",
            subtitle = "Placas oscuras con bordes neón RGB",
            category = PresetBackgroundCategory.ANIMATED,
            mediaType = CustomBackgroundType.VIDEO,
            thumbnailResId = R.drawable.bg_thumb_anim_mosaico_rgb,
            videoResId = R.raw.bg_anim_mosaico_rgb
        ),
        PresetBackgroundItem(
            id = "poligonos_prisma",
            title = "Polígonos Prisma",
            subtitle = "Pulsos de luz prismática en movimiento",
            category = PresetBackgroundCategory.ANIMATED,
            mediaType = CustomBackgroundType.VIDEO,
            thumbnailResId = R.drawable.bg_thumb_anim_poligonos_prisma,
            videoResId = R.raw.bg_anim_poligonos_prisma
        ),
        PresetBackgroundItem(
            id = "circuitos_neon",
            title = "Circuitos Neón",
            subtitle = "Trazos cibernéticos con luz fluida",
            category = PresetBackgroundCategory.ANIMATED,
            mediaType = CustomBackgroundType.VIDEO,
            thumbnailResId = R.drawable.bg_thumb_anim_circuitos_neon,
            videoResId = R.raw.bg_anim_circuitos_neon
        ),
        PresetBackgroundItem(
            id = "hexagonos_neon",
            title = "Hexágonos Neón",
            subtitle = "Relieve hexagonal con rutas luminosas",
            category = PresetBackgroundCategory.ANIMATED,
            mediaType = CustomBackgroundType.VIDEO,
            thumbnailResId = R.drawable.bg_thumb_anim_hexagonos_neon,
            videoResId = R.raw.bg_anim_hexagonos_neon
        ),
        PresetBackgroundItem(
            id = "curvas_laser",
            title = "Curvas Láser",
            subtitle = "Estelas cian y naranja sobre curvas oscuras",
            category = PresetBackgroundCategory.ANIMATED,
            mediaType = CustomBackgroundType.VIDEO,
            thumbnailResId = R.drawable.bg_thumb_anim_curvas_laser,
            videoResId = R.raw.bg_anim_curvas_laser
        )
    )

    val staticItems: List<PresetBackgroundItem> = all.filter { it.category == PresetBackgroundCategory.STATIC }

    val animatedItems: List<PresetBackgroundItem> = all.filter { it.category == PresetBackgroundCategory.ANIMATED }

    val defaultItem: PresetBackgroundItem = all.first { it.isDefault }

    fun findById(id: String?): PresetBackgroundItem? {
        if (id.isNullOrBlank()) return null
        return all.firstOrNull { it.id == id }
    }

    fun buildRawResourceUri(packageName: String, @RawRes resId: Int): Uri {
        return Uri.parse("android.resource://$packageName/$resId")
    }
}

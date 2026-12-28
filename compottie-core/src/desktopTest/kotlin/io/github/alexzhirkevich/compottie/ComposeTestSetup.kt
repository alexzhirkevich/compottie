package io.github.alexzhirkevich.compottie

import androidx.compose.ui.ImageComposeScene
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.createFontFamilyResolver

/** Since Compose 1.13 a Path or a font resolver can only be made after a scene registered the Skia backend. */
internal fun setupCompose() {
    ImageComposeScene(1, 1).close()
}

internal fun mockFontFamilyResolver(): FontFamily.Resolver = createFontFamilyResolver()

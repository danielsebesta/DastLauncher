package dev.sebesta.dastlauncher.data.icons

import android.content.Context
import android.graphics.Typeface
import androidx.core.content.res.ResourcesCompat
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import dev.sebesta.dastlauncher.core.designsystem.R as DesignR

@Singleton
internal class BundledGlyphTypefaces @Inject constructor(
    @ApplicationContext context: Context,
) {
    val materialSymbols: Typeface = checkNotNull(
        ResourcesCompat.getFont(context, R.font.material_symbols_rounded_subset),
    )
    val monogram: Typeface = checkNotNull(
        ResourcesCompat.getFont(context, DesignR.font.allo),
    )
}

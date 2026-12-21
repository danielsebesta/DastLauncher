package dev.sebesta.dastlauncher.feature.mediacard

import android.graphics.RuntimeShader
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.toArgb

@RequiresApi(Build.VERSION_CODES.TIRAMISU)
internal class SparkleLightWavePainter : MediaLightWavePainter {
    private val shader = RuntimeShader(SPARKLE_WAVE_AGSL)
    private val brush = ShaderBrush(shader)

    override fun draw(scope: DrawScope, origin: Offset, progress: Float, color: Color) {
        val radius = LightWaveGeometry.radius(origin, scope.size, progress)
        if (radius <= 0f) return
        shader.setFloatUniform("origin", origin.x, origin.y)
        shader.setFloatUniform("radius", radius)
        shader.setFloatUniform("band", radius * LightWaveGeometry.BAND_FRACTION)
        shader.setFloatUniform("alpha", LightWaveGeometry.alpha(progress))
        shader.setFloatUniform("seed", progress)
        shader.setColorUniform("tint", color.copy(alpha = 1f).toArgb())
        scope.drawRect(brush = brush)
    }
}

private const val SPARKLE_WAVE_AGSL = """
uniform float2 origin;
uniform float radius;
uniform float band;
uniform float alpha;
uniform float seed;
layout(color) uniform half4 tint;

float grain(float2 cell) {
    return fract(sin(dot(cell, float2(12.9898, 78.233))) * 43758.5453);
}

half4 main(float2 position) {
    float distanceFromOrigin = distance(position, origin);
    float front = smoothstep(radius - band, radius, distanceFromOrigin)
        * (1.0 - smoothstep(radius, radius + 1.5, distanceFromOrigin));
    float glow = (1.0 - smoothstep(0.0, radius, distanceFromOrigin)) * 0.35;
    float sparkle = step(0.93, grain(floor(position / 2.5) + floor(seed * 24.0)));
    float strength = (front * (0.55 + 0.45 * sparkle) + glow * sparkle) * alpha;
    return half4(tint.rgb * strength, strength);
}
"""

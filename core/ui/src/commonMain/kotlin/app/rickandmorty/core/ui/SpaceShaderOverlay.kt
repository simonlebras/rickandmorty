package app.rickandmorty.core.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color

internal const val SPACE_SHADER_SOURCE: String =
  // language=AGSL
  """
uniform float2 uResolution;
uniform float uTime;
uniform half4 uPrimary;
uniform half4 uSecondary;
uniform half4 uTertiary;
uniform float uIntensity;

float hash(float2 p) {
    p = fract(p * float2(123.34, 456.21));
    p += dot(p, p + 45.32);
    return fract(p.x * p.y);
}

float noise(float2 p) {
    float2 i = floor(p);
    float2 f = fract(p);
    f = f * f * (3.0 - 2.0 * f);
    float a = hash(i);
    float b = hash(i + float2(1.0, 0.0));
    float c = hash(i + float2(0.0, 1.0));
    float d = hash(i + float2(1.0, 1.0));
    return mix(mix(a, b, f.x), mix(c, d, f.x), f.y);
}

half4 main(float2 fragCoord) {
    float minDim = max(min(uResolution.x, uResolution.y), 1.0);
    float2 uv = fragCoord / uResolution;
    float2 aspectUv = (fragCoord - uResolution * float2(0.84, 0.16)) / minDim;

    float r = length(aspectUv);
    float angle = atan(aspectUv.y, aspectUv.x);
    float swirl = sin(r * 16.0 - angle * 2.0 - uTime * 0.65) * 0.5 + 0.5;
    float n = noise(aspectUv * 4.5 + float2(uTime * 0.08, -uTime * 0.06));
    float wormholeMask = smoothstep(0.72, 0.04, r) * (0.45 + 0.55 * swirl) * (0.55 + 0.45 * n);

    float2 bubbleUv = fragCoord / minDim * 5.0 + float2(0.0, uTime * 0.12);
    float2 cell = floor(bubbleUv);
    float2 local = fract(bubbleUv) - 0.5;
    float rnd = hash(cell);
    float2 offset = float2(sin(rnd * 6.28 + uTime * 0.3), cos(rnd * 12.56 + uTime * 0.25)) * 0.22;
    float d = length(local - offset);
    float mote = smoothstep(0.11, 0.015, d) * step(0.78, rnd);

    float nebula = noise(uv * 2.6 + float2(uTime * 0.025, uTime * 0.018));
    float nebulaMask = smoothstep(0.42, 0.88, nebula) * 0.35;

    half3 col = uPrimary.rgb * half(wormholeMask * 0.85)
              + uSecondary.rgb * half(mote * 0.9 + wormholeMask * 0.25)
              + uTertiary.rgb * half(nebulaMask);

    half alpha = half(clamp((wormholeMask * 0.7 + mote * 0.55 + nebulaMask * 0.45) * uIntensity, 0.0, 0.35));
    return half4(col * alpha, alpha);
}
"""

@Composable
internal expect fun SpaceShaderOverlay(
  isDark: Boolean,
  primaryColor: Color,
  secondaryColor: Color,
  tertiaryColor: Color,
  modifier: Modifier = Modifier,
)

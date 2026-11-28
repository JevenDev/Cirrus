#version 150

#moj_import <fog.glsl>

uniform sampler2D Sampler0;

uniform vec4 ColorModulator;
uniform float FogStart;
uniform float FogEnd;
uniform vec4 FogColor;
uniform float CirrusEnabled;
uniform float CirrusTimeOpacity;
uniform vec2 CirrusLightDirection;
uniform float CirrusSunWeight;
uniform float CirrusTimeTintEnabled;
uniform vec3 CirrusLightViewDirection;
uniform vec3 CirrusMoonViewDirection;
uniform vec4 CirrusSunBacklightColor;
uniform vec4 CirrusTwilightBacklightColor;
uniform vec4 CirrusMoonBacklightColor;
uniform float CirrusRainLevel;
uniform float CirrusThunderLevel;
uniform float CirrusRainCloudCoverage;
uniform float CirrusThunderCloudCoverage;
uniform float CirrusLightningFlash;
uniform vec3 CirrusLightningViewPosition;
uniform vec3 CirrusWorldUpViewDirection;
uniform float CirrusLightningRadius;

in vec2 texCoord0;
in float vertexDistance;
in vec4 vertexColor;
in vec3 viewDirection;
flat in vec2 cloudNeighborOffset;

out vec4 fragColor;

const float COS_7_DEGREES = 0.9925462;
const float COS_30_DEGREES = 0.8660254;

const vec2 RAIN_CLOUD_PATTERN_OFFSET = vec2(83.0, 47.0);
const vec2 THUNDER_CLOUD_PATTERN_OFFSET = vec2(157.0, 109.0);

void main() {
    float rainLevel = clamp(CirrusRainLevel, 0.0, 1.0);
    float thunderLevel = clamp(CirrusThunderLevel, 0.0, 1.0);
    float rainCoverage = clamp(CirrusRainCloudCoverage, 0.0, 1.0);
    float thunderCoverage = clamp(CirrusThunderCloudCoverage, 0.0, 1.0);
    vec2 textureSizePixels = vec2(textureSize(Sampler0, 0));
    vec2 texelSize = 1.0 / textureSizePixels;
    vec4 cloudSample = texture(Sampler0, texCoord0);
    vec4 rainCloudSample = vec4(0.0);
    vec4 thunderCloudSample = vec4(0.0);
    if (rainCoverage > 0.001) {
        rainCloudSample = texture(Sampler0, texCoord0 + RAIN_CLOUD_PATTERN_OFFSET * texelSize);
    }
    if (thunderCoverage > 0.001) {
        thunderCloudSample = texture(Sampler0, texCoord0 + THUNDER_CLOUD_PATTERN_OFFSET * texelSize);
    }
    float baseCloudAlpha = cloudSample.a;
    float rainCloudAlpha = rainCloudSample.a * rainCoverage;
    float thunderCloudAlpha = thunderCloudSample.a * thunderCoverage;
    float supplementalCloudAlpha =
        1.0 - (1.0 - rainCloudAlpha) * (1.0 - thunderCloudAlpha);
    vec4 dominantWeatherSample =
        rainCloudAlpha >= thunderCloudAlpha ? rainCloudSample : thunderCloudSample;
    if (supplementalCloudAlpha > baseCloudAlpha) {
        cloudSample.rgb = dominantWeatherSample.rgb;
    }
    cloudSample.a =
        1.0 - (1.0 - baseCloudAlpha) * (1.0 - supplementalCloudAlpha);
    vec4 color = cloudSample * vertexColor * ColorModulator;
    if (color.a < 0.1) {
        discard;
    }

    if (any(notEqual(cloudNeighborOffset, vec2(0.0)))) {
        vec2 neighborCoord = texCoord0 + cloudNeighborOffset;
        float neighborBaseAlpha = texture(Sampler0, neighborCoord).a;
        float neighborRainAlpha = rainCoverage > 0.001
            ? texture(Sampler0, neighborCoord + RAIN_CLOUD_PATTERN_OFFSET * texelSize).a * rainCoverage
            : 0.0;
        float neighborThunderAlpha = thunderCoverage > 0.001
            ? texture(Sampler0, neighborCoord + THUNDER_CLOUD_PATTERN_OFFSET * texelSize).a * thunderCoverage
            : 0.0;
        float neighborSupplementalAlpha =
            1.0 - (1.0 - neighborRainAlpha) * (1.0 - neighborThunderAlpha);
        float neighborAlpha = 1.0 - (1.0 - neighborBaseAlpha) * (1.0 - neighborSupplementalAlpha);
        // hidden cell walls otherwise compete with the top and bottom at shared edges
        if (neighborAlpha >= cloudSample.a) {
            discard;
        }
    }

    if (CirrusEnabled > 0.5) {
        float lightStrength = length(CirrusLightDirection);
        float horizonAmount = smoothstep(0.05, 1.0, lightStrength);

        vec3 normalizedViewDirection = normalize(viewDirection);
        vec3 sunViewDirection = normalize(CirrusLightViewDirection);
        vec3 moonViewDirection = normalize(CirrusMoonViewDirection);
        float sunAlignment = dot(normalizedViewDirection, sunViewDirection);
        float moonAlignment = dot(normalizedViewDirection, moonViewDirection);
        vec3 worldUpViewDirection = normalize(CirrusWorldUpViewDirection);

        float sunIllumination = smoothstep(COS_30_DEGREES, COS_7_DEGREES, sunAlignment);
        color.a = mix(color.a, 1.0, sunIllumination * CirrusSunWeight);

        // Recolor the whole cloudscape as the sun crosses the horizon
        float viewHeight = abs(dot(normalizedViewDirection, worldUpViewDirection));
        float horizonBand = 1.0 - smoothstep(0.12, 0.72, viewHeight);
        float twilightAmount = smoothstep(0.82, 0.995, horizonAmount);
        float clearSkyAmount = 1.0 - clamp(rainLevel * 0.65 + thunderLevel * 0.55, 0.0, 0.88);

        float sunward = smoothstep(-0.30, 0.92, sunAlignment);
        float sunCore = smoothstep(0.55, 0.992, sunAlignment);
        vec3 farTwilightTint = vec3(0.84, 0.70, 1.04);
        vec3 nearTwilightTint = vec3(1.26, 0.70, 0.42);
        vec3 twilightTint = mix(farTwilightTint, nearTwilightTint, sunward);
        twilightTint = mix(twilightTint, vec3(1.34, 0.82, 0.48), sunCore);
        if (CirrusTimeTintEnabled > 0.5) {
            twilightTint = vec3(dot(twilightTint, vec3(0.2126, 0.7152, 0.0722)));
        }
        float twilightStrength = twilightAmount
            * clearSkyAmount
            * mix(0.24, 0.82, sunward)
            * mix(0.72, 1.0, horizonBand);
        color.rgb = mix(color.rgb, color.rgb * twilightTint, twilightStrength);

        float daylightAmount = CirrusSunWeight * (1.0 - twilightAmount);
        float daySunward = smoothstep(0.10, 0.96, sunAlignment);
        float daylightStrength = daylightAmount * daySunward * clearSkyAmount * 0.18;
        vec3 daylightTint = vec3(1.05, 1.015, 0.94);
        color.rgb = mix(color.rgb, color.rgb * daylightTint, daylightStrength);

        float moonward = smoothstep(0.05, 0.96, moonAlignment);
        float nightAmount = (1.0 - CirrusSunWeight) * (1.0 - twilightAmount * 0.72);
        float nightStrength = nightAmount * clearSkyAmount * mix(0.20, 0.36, moonward);
        vec3 nightTint = vec3(0.72, 0.84, 1.12);
        color.rgb = mix(color.rgb, color.rgb * nightTint, nightStrength);

        float brightness = max(max(color.r, color.g), color.b);
        float sunBacklight = mix(daySunward * CirrusSunWeight, sunward, twilightAmount);
        color.rgb = mix(color.rgb, brightness * CirrusSunBacklightColor.rgb,
                CirrusSunBacklightColor.a * sunBacklight * clearSkyAmount);
        float horizonLight = CirrusTwilightBacklightColor.a * smoothstep(0.25, 0.95, sunAlignment);
        vec3 horizonHighlight = min(vec3(1.0), CirrusTwilightBacklightColor.rgb * 1.12);
        color.rgb = mix(color.rgb, cloudSample.rgb * vertexColor.rgb * horizonHighlight, horizonLight);
        color.rgb = mix(color.rgb, brightness * CirrusMoonBacklightColor.rgb,
                CirrusMoonBacklightColor.a * moonward * nightAmount * clearSkyAmount);
    }

    color.rgb *= mix(1.0, 0.92, rainLevel);
    color.rgb *= mix(1.0, 0.84, thunderLevel);
    float lightningFlash = clamp(CirrusLightningFlash, 0.0, 1.0);
    if (lightningFlash > 0.001) {
    vec3 lightningOffset = viewDirection - CirrusLightningViewPosition;
    vec3 viewUp = normalize(CirrusWorldUpViewDirection);
    vec3 horizontalOffset = lightningOffset - viewUp * dot(lightningOffset, viewUp);
    float lightningRadius = max(CirrusLightningRadius, 1.0);
    float lightningDistance = length(horizontalOffset);
    float normalizedLightningDistance = lightningDistance / lightningRadius;
    float regionalFlash = 1.0 - smoothstep(0.08, 0.95, normalizedLightningDistance);
    float localFlash = 1.0 - smoothstep(0.015, 0.42, normalizedLightningDistance);
    float channelFlash = 1.0 - smoothstep(0.0, 0.13, normalizedLightningDistance);

    float neighboringAlpha = min(
        min(
            textureOffset(Sampler0, texCoord0, ivec2(-1, 0)).a,
            textureOffset(Sampler0, texCoord0, ivec2(1, 0)).a
        ),
        min(
            textureOffset(Sampler0, texCoord0, ivec2(0, -1)).a,
            textureOffset(Sampler0, texCoord0, ivec2(0, 1)).a
        )
    );
    float exposedEdge = 1.0 - smoothstep(0.08, 0.55, neighboringAlpha);
    float nearbyDensity = 0.125 * (
        textureOffset(Sampler0, texCoord0, ivec2(-1, 0)).a
        + textureOffset(Sampler0, texCoord0, ivec2(1, 0)).a
        + textureOffset(Sampler0, texCoord0, ivec2(0, -1)).a
        + textureOffset(Sampler0, texCoord0, ivec2(0, 1)).a
        + textureOffset(Sampler0, texCoord0, ivec2(-2, -2)).a
        + textureOffset(Sampler0, texCoord0, ivec2(2, -2)).a
        + textureOffset(Sampler0, texCoord0, ivec2(-2, 2)).a
        + textureOffset(Sampler0, texCoord0, ivec2(2, 2)).a
    );
    float wideDensity = 0.25 * (
        textureOffset(Sampler0, texCoord0, ivec2(-4, 0)).a
        + textureOffset(Sampler0, texCoord0, ivec2(4, 0)).a
        + textureOffset(Sampler0, texCoord0, ivec2(0, -4)).a
        + textureOffset(Sampler0, texCoord0, ivec2(0, 4)).a
    );
    float densityCavity = 1.0 - smoothstep(0.22, 0.90, mix(nearbyDensity, wideDensity, 0.42));
    float densityContrast = clamp(abs(cloudSample.a - nearbyDensity) * 2.8, 0.0, 1.0);
    float illuminatedFold = clamp(
        exposedEdge * 0.50 + densityCavity * 0.34 + densityContrast * 0.56,
        0.0,
        1.0
    );

    vec3 normalizedCloudDirection = normalize(viewDirection);
    float cloudAboveViewer = smoothstep(-0.04, 0.46, dot(normalizedCloudDirection, viewUp));
    float surfaceResponse = mix(0.78, 1.16, cloudAboveViewer);
    float flashEnergy = lightningFlash * surfaceResponse;

    vec3 coolScatter = vec3(0.42, 0.50, 0.82);
    vec3 hotScatter = vec3(0.96, 0.97, 1.0);
    float whiteHeat = clamp(localFlash * 0.68 + illuminatedFold * 0.46, 0.0, 1.0);
    vec3 lightningColor = mix(coolScatter, hotScatter, whiteHeat);
    color.rgb *= mix(vec3(1.0), vec3(0.76, 0.81, 1.06), regionalFlash * flashEnergy * 0.26);
    color.rgb += lightningColor * flashEnergy * (
        regionalFlash * (0.10 + illuminatedFold * 0.12)
        + localFlash * (0.34 + illuminatedFold * 0.42)
        + channelFlash * (0.22 + illuminatedFold * 0.15)
        + exposedEdge * localFlash * 0.18
    );
    color.a = mix(
        color.a,
        1.0,
        localFlash * lightningFlash * (0.10 + illuminatedFold * 0.18)
    );
    }

    fragColor = linear_fog(color, vertexDistance, FogStart, FogEnd, FogColor);
    fragColor.a *= CirrusTimeOpacity;
}

#version 330
#extension GL_ARB_separate_shader_objects : require

layout(std140) uniform CirrusMatrices {
    mat4 ModelViewMat;
    mat4 ProjMat;
};

layout(std140) uniform CirrusParams {
    vec4 CirrusStarAppearance;
    vec4 CirrusStarAnimation;
    vec2 CirrusStarAtmosphere;
    vec4 CirrusShootingStarAppearance;
    vec4 CirrusShootingStarAnimation;
    vec2 CirrusShootingStarDynamics;
    vec4 CirrusShootingStarVisual;
    float CirrusStarRenderMode;
    float CirrusStarCustomColors;
    vec3 CirrusStarBaseColor;
    vec3 CirrusStarWarmColor;
    vec3 CirrusStarCoolColor;
    vec3 CirrusShootingEvent;
};


layout(location = 0) in vec3 Position;
layout(location = 1) in vec2 UV0;
layout(location = 2) in vec4 Color;
layout(location = 3) in vec3 Normal;


layout(location = 0) out vec2 starCoordinate;
layout(location = 1) flat out vec4 starData;
layout(location = 2) flat out float starSelection;
layout(location = 3) flat out float shootingActive;
layout(location = 4) flat out float shootingProgress;

float starHash(vec3 position) {
    return fract(sin(dot(position, vec3(12.9898, 78.233, 37.719))) * 43758.5453);
}

void main() {
    starSelection = starHash(Position);
    if (CirrusStarRenderMode < 0.5 && starSelection > CirrusStarAppearance.x) {
        // clip the whole quad so hidden stars skip fragment work
        gl_Position = vec4(2.0, 0.0, 0.0, 1.0);
        return;
    }

    vec3 direction = normalize(Position);
    vec3 tangent = normalize(Normal);
    vec3 bitangent = normalize(cross(tangent, direction));
    float sizeRandom = pow(Color.g, 2.2);
    float northAmount = step(0.5, CirrusStarRenderMode) * (1.0 - step(1.5, CirrusStarRenderMode));
    float shootingAmount = step(1.5, CirrusStarRenderMode);

    float sizeMultiplier = mix(
        CirrusStarAnimation.x,
        CirrusStarAnimation.y,
        sizeRandom
    );
    float pulseWave = 0.5 + 0.5 * sin(
        CirrusStarAnimation.z * CirrusStarAnimation.w * 1.30
    );
    float northSizePulse = 0.94 + pulseWave * 0.12;
    float halfSize = 0.20
            * sizeMultiplier
            * mix(1.0, 2.35 * northSizePulse, northAmount);
    vec3 expandedPosition = Position
            + tangent * UV0.x * halfSize
            + bitangent * UV0.y * halfSize;

    shootingActive = 0.0;
    shootingProgress = 0.0;
    if (shootingAmount > 0.5) {
        float frequency = CirrusShootingStarAnimation.y;
        float eventIndex = CirrusShootingEvent.x;
        float eventElapsed = CirrusShootingEvent.y;
        if (CirrusShootingEvent.z < 0.5) {
            float eventInterval = 60.0 / max(frequency, 0.001);
            float eventCursor = CirrusShootingStarAnimation.x / eventInterval + 0.61803398875;
            eventIndex = floor(eventCursor);
            eventElapsed = fract(eventCursor) * eventInterval;
        }
        float selectedSlot = mod(eventIndex, 32.0) / 31.0;
        if (abs(Color.a - selectedSlot) >= 0.5 / 31.0) {
            gl_Position = vec4(2.0, 0.0, 0.0, 1.0);
            return;
        }
        float speedRandom = pow(Color.g, 1.35);
        float shootingSpeed = mix(
            CirrusShootingStarAnimation.z,
            CirrusShootingStarAnimation.w,
            speedRandom
        );
        float duration = 1.25 / shootingSpeed;
        float linearProgress = clamp(eventElapsed / duration, 0.0, 1.0);
        float motionRandom = starHash(
            direction + vec3(Color.a * 7.0, Color.b * 11.0, eventIndex * 0.031)
        );
        float speedCurve = exp2((motionRandom * 2.0 - 1.0) * CirrusShootingStarDynamics.x * 0.85);
        shootingProgress = pow(linearProgress, speedCurve);

        float eventActive = 1.0 - step(duration, eventElapsed);
        shootingActive = CirrusShootingStarAppearance.x
                * step(0.001, frequency)
                * eventActive;

        float shootingSize = mix(
            CirrusShootingStarAppearance.y,
            CirrusShootingStarAppearance.z,
            pow(Color.r, 1.8)
        );
        float alongTrail = clamp(UV0.x, 0.0, 1.0);
        float headAngle = shootingProgress * 0.62;
        float trailAngle = max(0.12 * CirrusShootingStarVisual.x, 0.001);
        float sampleAngle = headAngle - (1.0 - alongTrail) * trailAngle;
        vec3 pathDirection = direction * cos(sampleAngle) + tangent * sin(sampleAngle);
        vec3 travelTangent = normalize(
            -direction * sin(sampleAngle) + tangent * cos(sampleAngle)
        );
        vec3 widthTangent = normalize(cross(travelTangent, pathDirection));
        float widthTaper = mix(0.20, 1.0, pow(alongTrail, 0.62));
        float halfWidth = 0.34 * shootingSize * widthTaper;
        expandedPosition = pathDirection * length(Position)
                + widthTangent * UV0.y * halfWidth;
    }

    gl_Position = ProjMat * ModelViewMat * vec4(expandedPosition, 1.0);
    starCoordinate = UV0;
    starData = Color;
}

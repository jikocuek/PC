package com.example.graphics

import android.opengl.GLES30
import android.util.Log

class ShaderProgram(val programId: Int) {
    private val uniformCache = HashMap<String, Int>()

    fun use() {
        GLES30.glUseProgram(programId)
    }

    fun loc(name: String): Int {
        return uniformCache.getOrPut(name) {
            GLES30.glGetUniformLocation(programId, name)
        }
    }

    fun setMat4(name: String, m: FloatArray) {
        val l = loc(name)
        if (l >= 0) GLES30.glUniformMatrix4fv(l, 1, false, m, 0)
    }

    fun setVec2(name: String, x: Float, y: Float) {
        val l = loc(name)
        if (l >= 0) GLES30.glUniform2f(l, x, y)
    }

    fun setVec3(name: String, x: Float, y: Float, z: Float) {
        val l = loc(name)
        if (l >= 0) GLES30.glUniform3f(l, x, y, z)
    }

    fun setVec4(name: String, x: Float, y: Float, z: Float, w: Float) {
        val l = loc(name)
        if (l >= 0) GLES30.glUniform4f(l, x, y, z, w)
    }

    fun setFloat(name: String, v: Float) {
        val l = loc(name)
        if (l >= 0) GLES30.glUniform1f(l, v)
    }

    fun setInt(name: String, v: Int) {
        val l = loc(name)
        if (l >= 0) GLES30.glUniform1i(l, v)
    }

    fun delete() {
        if (programId != 0) GLES30.glDeleteProgram(programId)
    }
}

object ShaderLibrary {
    private const val TAG = "WarnetShader"

    const val PATTERN_SOLID = 0
    const val PATTERN_TILE = 1
    const val PATTERN_ASPHALT = 2
    const val PATTERN_BRICK = 3
    const val PATTERN_WOOD = 4
    const val PATTERN_SCREEN = 5
    const val PATTERN_GRASS = 6
    const val PATTERN_WINDOW = 7

    private const val PBR_VERT = """#version 300 es
precision highp float;

layout(location = 0) in vec3 aPosition;
layout(location = 1) in vec3 aNormal;
layout(location = 2) in vec2 aTexCoord;

uniform mat4 uModel;
uniform mat4 uViewProj;

out vec3 vWorldPos;
out vec3 vNormal;
out vec2 vUv;

void main() {
    vec4 worldPos = uModel * vec4(aPosition, 1.0);
    vWorldPos = worldPos.xyz;
    vNormal = normalize(mat3(uModel) * aNormal);
    vUv = aTexCoord;
    gl_Position = uViewProj * worldPos;
}
"""

    private const val PBR_FRAG = """#version 300 es
precision highp float;

in vec3 vWorldPos;
in vec3 vNormal;
in vec2 vUv;

uniform vec3 uCameraPos;
uniform vec4 uBaseColor;
uniform float uMetallic;
uniform float uRoughness;
uniform vec3 uEmissive;
uniform float uTime;
uniform int uPattern;

uniform int uUseTexture;
uniform sampler2D uAlbedoTex;
uniform vec2 uUvScale;
uniform float uTexEmissive;

uniform vec3 uSunDir;
uniform vec3 uSunColor;
uniform vec3 uAmbientSky;
uniform vec3 uAmbientGround;
uniform vec3 uFogColor;
uniform float uFogDensity;
uniform int uEnableFog;
uniform int uEnableBloom;
uniform int uEnableDynamicLights;

uniform int uPointCount;
uniform vec3 uPointPos[6];
uniform vec3 uPointColor[6];
uniform float uPointRadius[6];

out vec4 fragColor;

float hash21(vec2 p) {
    p = fract(p * vec2(123.34, 456.21));
    p += dot(p, p + 45.32);
    return fract(p.x * p.y);
}

vec3 computePattern(vec3 base, inout float roughness) {
    if (uPattern == 1) {
        vec2 g = fract(vWorldPos.xz * 1.15);
        float edge = step(g.x, 0.03) + step(g.y, 0.03);
        base *= edge > 0.5 ? 0.65 : 1.04;
    } else if (uPattern == 2) {
        float n = hash21(floor(vWorldPos.xz * 14.0));
        base *= mix(0.84, 1.16, n);
        roughness = clamp(roughness + (n - 0.5) * 0.14, 0.22, 0.95);
    } else if (uPattern == 3) {
        vec2 p = vec2(vWorldPos.x + vWorldPos.z, vWorldPos.y) * vec2(2.2, 4.4);
        float row = floor(p.y);
        p.x += mod(row, 2.0) * 0.5;
        vec2 f = fract(p);
        float mortar = step(f.x, 0.05) + step(f.y, 0.08);
        if (mortar > 0.5) {
            base = mix(base, vec3(0.42, 0.40, 0.39), 0.72);
        }
    } else if (uPattern == 4) {
        float grain = sin((vWorldPos.x * 16.0 + vWorldPos.z * 6.0) + sin(vWorldPos.z * 9.0) * 1.3);
        base *= mix(0.88, 1.1, grain * 0.5 + 0.5);
    } else if (uPattern == 5) {
        vec2 uv = vUv;
        float wave = sin(uv.x * 10.0 + uTime * 2.4) * cos(uv.y * 7.0 - uTime * 1.8);
        float scan = 0.93 + 0.07 * sin(uv.y * 85.0 + uTime * 6.0);
        vec3 screenA = vec3(0.18, 0.68, 0.98);
        vec3 screenB = vec3(0.96, 0.62, 0.08);
        vec3 gameCol = mix(screenA, screenB, smoothstep(-0.35, 0.65, wave));
        float minimap = step(0.76, uv.x) * step(uv.y, 0.28);
        base = mix(base * 0.4, gameCol, 0.82) * scan + vec3(0.22, 0.9, 0.48) * minimap * 0.28;
    } else if (uPattern == 6) {
        float n = hash21(floor(vWorldPos.xz * 7.0));
        base *= mix(0.86, 1.15, n);
    } else if (uPattern == 7) {
        float ref = smoothstep(0.25, 0.75, sin(vWorldPos.x * 1.1 + vWorldPos.y * 0.5));
        base = mix(base, vec3(0.42, 0.72, 0.92), ref * 0.28);
    }
    return base;
}

vec3 acesToneMap(vec3 x) {
    float a = 2.51;
    float b = 0.03;
    float c = 2.43;
    float d = 0.59;
    float e = 0.14;
    return clamp((x * (a * x + b)) / (x * (c * x + d) + e), 0.0, 1.0);
}

void main() {
    vec3 N = normalize(vNormal);
    vec3 V = normalize(uCameraPos - vWorldPos);
    float roughness = clamp(uRoughness, 0.08, 1.0);

    vec3 albedo;
    vec3 extraEmissive = vec3(0.0);
    if (uUseTexture == 1) {
        vec2 uv = vUv * uUvScale;
        vec3 texCol = texture(uAlbedoTex, vec2(uv.x, 1.0 - uv.y)).rgb;
        albedo = texCol * uBaseColor.rgb;
        extraEmissive = texCol * uTexEmissive;
    } else {
        albedo = computePattern(uBaseColor.rgb, roughness);
    }

    float hemi = N.y * 0.5 + 0.5;
    float ao = mix(0.58, 1.0, smoothstep(0.0, 0.85, vWorldPos.y));
    vec3 ambient = mix(uAmbientGround, uAmbientSky, hemi) * albedo * ao;

    vec3 F0 = mix(vec3(0.04), albedo, uMetallic);
    vec3 kD = (1.0 - F0) * (1.0 - uMetallic);

    vec3 L = normalize(-uSunDir);
    float ndl = max(dot(N, L), 0.0);
    vec3 H = normalize(L + V);
    float specPow = mix(96.0, 8.0, roughness);
    float spec = pow(max(dot(N, H), 0.0), specPow) * mix(1.3, 0.08, roughness);
    vec3 direct = (kD * albedo + F0 * spec) * uSunColor * ndl;

    vec3 R = reflect(-V, N);
    float skyRef = smoothstep(-0.2, 0.8, R.y);
    vec3 envSpec = mix(uAmbientGround, uAmbientSky, skyRef) * F0 * (1.0 - roughness) * 0.72;

    vec3 pointAcc = vec3(0.0);
    if (uEnableDynamicLights == 1) {
        for (int i = 0; i < 6; i++) {
            if (i >= uPointCount) break;
            vec3 toLight = uPointPos[i] - vWorldPos;
            float dist = length(toLight);
            if (dist < uPointRadius[i]) {
                vec3 pL = toLight / max(dist, 0.001);
                float att = clamp(1.0 - dist / uPointRadius[i], 0.0, 1.0);
                att = att * att;
                float pNdl = max(dot(N, pL), 0.0);
                vec3 pH = normalize(pL + V);
                float pSpec = pow(max(dot(N, pH), 0.0), specPow * 0.65) * (1.0 - roughness * 0.68);
                pointAcc += (kD * albedo * pNdl + (F0 + vec3(0.04)) * pSpec) * uPointColor[i] * att * 1.48;
            }
        }
    }

    vec3 emissive = uEmissive + extraEmissive;
    if (uPattern == 5) {
        emissive += albedo * 0.85;
    }
    if (uEnableBloom == 1) {
        float lum = dot(emissive, vec3(0.299, 0.587, 0.114));
        emissive *= 1.0 + smoothstep(0.38, 1.0, lum) * 0.45;
    }

    vec3 color = ambient + direct + envSpec + pointAcc + emissive;
    color = acesToneMap(color);

    if (uEnableFog == 1) {
        float camDist = length(uCameraPos - vWorldPos);
        float fogFactor = 1.0 - exp(-pow(camDist * uFogDensity, 1.32));
        color = mix(color, uFogColor, clamp(fogFactor, 0.0, 0.84));
    }

    fragColor = vec4(color, uBaseColor.a);
}
"""

    private const val SKY_VERT = """#version 300 es
precision highp float;

layout(location = 0) in vec3 aPosition;

uniform mat4 uViewProjNoTrans;
out vec3 vDir;

void main() {
    vDir = aPosition;
    vec4 pos = uViewProjNoTrans * vec4(aPosition, 1.0);
    gl_Position = pos.xyww;
}
"""

    private const val SKY_FRAG = """#version 300 es
precision highp float;

in vec3 vDir;

uniform vec3 uZenithColor;
uniform vec3 uHorizonColor;
uniform vec3 uSunDir;
uniform vec3 uSunColor;
uniform float uNightFactor;
uniform float uTime;

out vec4 fragColor;

float hash31(vec3 p) {
    p = fract(p * 0.1031);
    p += dot(p, p.yzx + 33.33);
    return fract((p.x + p.y) * p.z);
}

void main() {
    vec3 d = normalize(vDir);
    float h = clamp(d.y, 0.0, 1.0);
    vec3 col = mix(uHorizonColor, uZenithColor, pow(h, 0.56));

    vec3 sunTo = normalize(-uSunDir);
    float sunAmt = max(dot(d, sunTo), 0.0);
    col += uSunColor * pow(sunAmt, 22.0) * 0.52;
    col += uSunColor * pow(sunAmt, 360.0) * 1.35;

    if (uNightFactor > 0.15 && d.y > 0.05) {
        vec3 starCell = floor(d * 145.0);
        float s = hash31(starCell);
        if (s > 0.994) {
            float twinkle = 0.65 + 0.35 * sin(uTime * 2.8 + s * 42.0);
            col += vec3(0.86, 0.92, 1.0) * twinkle * uNightFactor * smoothstep(0.05, 0.35, d.y);
        }
    }

    float band = exp(-abs(d.y) * 9.0);
    col = mix(col, uHorizonColor * 1.12, band * 0.42);
    fragColor = vec4(col, 1.0);
}
"""

    fun createPbrProgram(): ShaderProgram = ShaderProgram(linkProgram(PBR_VERT, PBR_FRAG))
    fun createSkyProgram(): ShaderProgram = ShaderProgram(linkProgram(SKY_VERT, SKY_FRAG))

    private fun linkProgram(vertSrc: String, fragSrc: String): Int {
        val v = compile(GLES30.GL_VERTEX_SHADER, vertSrc)
        val f = compile(GLES30.GL_FRAGMENT_SHADER, fragSrc)
        val p = GLES30.glCreateProgram()
        GLES30.glAttachShader(p, v)
        GLES30.glAttachShader(p, f)
        GLES30.glLinkProgram(p)
        val status = IntArray(1)
        GLES30.glGetProgramiv(p, GLES30.GL_LINK_STATUS, status, 0)
        if (status[0] == 0) {
            Log.e(TAG, "Link error: ${GLES30.glGetProgramInfoLog(p)}")
        }
        GLES30.glDeleteShader(v)
        GLES30.glDeleteShader(f)
        return p
    }

    private fun compile(type: Int, src: String): Int {
        val s = GLES30.glCreateShader(type)
        GLES30.glShaderSource(s, src)
        GLES30.glCompileShader(s)
        val status = IntArray(1)
        GLES30.glGetShaderiv(s, GLES30.GL_COMPILE_STATUS, status, 0)
        if (status[0] == 0) {
            Log.e(TAG, "Compile error: ${GLES30.glGetShaderInfoLog(s)}")
        }
        return s
    }
}

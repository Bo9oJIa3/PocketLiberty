package com.armsx3

/**
 * Conservative Snapdragon 778G profile for GTA IV (PS3 edition).
 *
 * This deliberately uses only settings that are already mapped to real RPCS3
 * configuration nodes by Rpcs3Settings. It does not invent renderer switches
 * or promise a frame rate the device cannot guarantee.
 *
 * Apply after the PS3 title has been selected and before booting it. These are
 * global RPCS3 settings; callers should snapshot/restore the previous values if
 * they need per-title isolation (the existing ConfigStore already supports
 * per-title settings in the frontend).
 */
object GtaIvMobileProfile {
    const val DISPLAY_NAME = "GTA IV · Snapdragon 778G"

    data class Result(val accepted: Int, val rejected: Int)

    // These are the three GTA IV PS3 executables already covered by the source tree's
    // GTA IV SPU collision patch. Keep detection tied to known serials rather than a
    // loose "GTA" substring that could tune Episodes from Liberty City or another title.
    private val titleIdPattern = Regex("(?:^|[^A-Z0-9])(BLUS30682|BLUS30127|NPUB30702)(?:[^A-Z0-9]|$)", RegexOption.IGNORE_CASE)

    fun matchesPath(path: String): Boolean = titleIdPattern.containsMatchIn(path)

    fun matchesSerial(serial: String?): Boolean = serial?.trim()?.uppercase()?.let {
        it == "BLUS30682" || it == "BLUS30127" || it == "NPUB30702"
    } ?: false

    /** Apply a low-overhead profile using only existing, verified setters. */
    fun apply(): Result {
        var accepted = 0
        var rejected = 0
        fun write(ok: Boolean) { if (ok) accepted++ else rejected++ }

        // Renderer / image quality. 50% is a starting point, not a magic fix;
        // lower it further if GPU load or thermal throttling is high.
        write(Rpcs3Settings.setRenderer("vulkan"))
        write(Rpcs3Settings.setResolutionScalePercent(50))
        write(Rpcs3Settings.setMsaa(0))
        write(Rpcs3Settings.setShaderMode(1))
        write(Rpcs3Settings.setFrameGeneration(0))
        write(Rpcs3Settings.setZeroFg(0))
        write(Rpcs3Settings.setFrameGenPerformance(true))
        write(Rpcs3Settings.setFrameGenFlowScale(50))
        write(Rpcs3Settings.setFrameGenTargetRate(0))
        write(Rpcs3Settings.setMultithreadedRsx(true))
        write(Rpcs3Settings.setDisableZcull(true))
        write(Rpcs3Settings.setRelaxedZcull(true))
        write(Rpcs3Settings.setGpuTextureScaling(true))
        write(Rpcs3Settings.setForceCpuBlit(false))
        write(Rpcs3Settings.setStrictRendering(false))
        write(Rpcs3Settings.setWriteDepthBuffer(false))
        write(Rpcs3Settings.setReadColorBuffers(false))
        write(Rpcs3Settings.setReadDepthBuffer(false))
        write(Rpcs3Settings.setShaderCompilerThreads(2))
        write(Rpcs3Settings.setTextureLodBias(0))

        // CPU / SPU. Conservative values avoid forcing every device into the
        // same thread count; LLVM recompilers are preferred where available.
        write(Rpcs3Settings.setPpuDecoder(1))
        write(Rpcs3Settings.setSpuDecoder(3))
        write(Rpcs3Settings.setSpuBlockSize(0))
        write(Rpcs3Settings.setPreferredSpuThreads(0))
        write(Rpcs3Settings.setSpuLoopDetection(true))
        write(Rpcs3Settings.setAccurateSpuDma(false))
        write(Rpcs3Settings.setMaxSpursThreads(4))
        write(Rpcs3Settings.setSpuCache(true))
        write(Rpcs3Settings.setLlvmPrecompilation(true))

        // 30 FPS cap is a pacing target only; it cannot make the emulation
        // itself reach 30 FPS when the CPU/GPU cannot keep up.
        write(Rpcs3Settings.setFrameLimitMode("30"))
        write(Rpcs3Settings.setSecondFrameLimit(0f)) // clear any stale secondary cap
        return Result(accepted, rejected)
    }

    /**
     * Compatibility preset: lowers GPU load and avoids optional frame-generation paths.
     * This can reduce some instability sources, but cannot prevent native-core/device crashes.
     */
    fun applyCompatibility(): Result {
        var accepted = 0
        var rejected = 0
        fun write(ok: Boolean) { if (ok) accepted++ else rejected++ }
        write(Rpcs3Settings.setRenderer("vulkan"))
        write(Rpcs3Settings.setResolutionScalePercent(35))
        write(Rpcs3Settings.setMsaa(0))
        write(Rpcs3Settings.setShaderMode(2))
        write(Rpcs3Settings.setFrameGeneration(0))
        write(Rpcs3Settings.setZeroFg(0))
        write(Rpcs3Settings.setMultithreadedRsx(true))
        write(Rpcs3Settings.setDisableZcull(true))
        write(Rpcs3Settings.setRelaxedZcull(true))
        write(Rpcs3Settings.setStrictRendering(true))
        write(Rpcs3Settings.setAccurateSpuDma(true))
        write(Rpcs3Settings.setSpuBlockSize(0))
        write(Rpcs3Settings.setSpuCache(true))
        write(Rpcs3Settings.setLlvmPrecompilation(true))
        write(Rpcs3Settings.setShaderCompilerThreads(1))
        write(Rpcs3Settings.setFrameLimitMode("30"))
        write(Rpcs3Settings.setSecondFrameLimit(0f))
        return Result(accepted, rejected)
    }
}

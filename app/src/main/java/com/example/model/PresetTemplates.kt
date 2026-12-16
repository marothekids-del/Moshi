package com.example.model

data class TemplateItem(
    val id: String,
    val title: String,
    val category: String,
    val durationSeconds: Int,
    val aspectRatio: String = "16:9",
    val isFavorite: Boolean = false,
    val primaryColorHex: Long = 0xFF7C5CFF,
    val secondaryColorHex: Long = 0xFF22D3EE,
    val sampleComposition: Composition
)

object PresetTemplates {

    val nileDeltaComposition = Composition(
        id = "comp_nile_delta",
        name = "Nile Delta Doc",
        width = 1920,
        height = 1080,
        aspectRatio = "16:9",
        fps = 30,
        durationMs = 12000L,
        currentPlayheadMs = 9800L, // 00:00:09:24
        tracks = listOf(
            TimelineTrack(
                id = "track_video_1",
                name = "Video 1",
                type = LayerType.VIDEO,
                clips = listOf(
                    MotionLayer(
                        id = "clip_vid_1",
                        name = "Aerial Delta.mp4",
                        type = LayerType.VIDEO,
                        startTimeMs = 0L,
                        durationMs = 7000L,
                        mediaData = MediaData("aerial_delta", "Aerial Delta.mp4", isVideo = true, durationMs = 7000L),
                        initialTransform = Transform(positionX = 960f, positionY = 540f, scaleX = 1f, scaleY = 1f)
                    ),
                    MotionLayer(
                        id = "clip_vid_2",
                        name = "Sunrise.mp4",
                        type = LayerType.VIDEO,
                        startTimeMs = 7000L,
                        durationMs = 5000L,
                        mediaData = MediaData("sunrise", "Sunrise.mp4", isVideo = true, durationMs = 5000L),
                        initialTransform = Transform(positionX = 960f, positionY = 540f, scaleX = 1f, scaleY = 1f)
                    )
                )
            ),
            TimelineTrack(
                id = "track_title",
                name = "Title",
                type = LayerType.TEXT,
                clips = listOf(
                    MotionLayer(
                        id = "clip_title_delta",
                        name = "NILE DELTA",
                        type = LayerType.TEXT,
                        startTimeMs = 1500L,
                        durationMs = 4500L,
                        textData = TextData(
                            text = "NILE DELTA",
                            fontSize = 68f,
                            fontColorHex = 0xFFFFFFFF,
                            fontFamilyName = "Inter",
                            isBold = true
                        ),
                        initialTransform = Transform(
                            positionX = 960f,
                            positionY = 460f,
                            scaleX = 1f,
                            scaleY = 1f,
                            opacity = 1f
                        ),
                        keyframes = mapOf(
                            PropertyType.POSITION_Y to listOf(
                                Keyframe(id = "kf_py_1", timeMs = 2000L, value = 520f, easingType = EasingType.EASE_IN, bezier = CubicBezier(0.42f, 0f, 1f, 1f)),
                                Keyframe(id = "kf_py_2", timeMs = 3000L, value = 460f, easingType = EasingType.EASE_IN, bezier = CubicBezier(0.42f, 0f, 1f, 1f)),
                                Keyframe(id = "kf_py_3", timeMs = 4000L, value = 460f, easingType = EasingType.EASE_IN, bezier = CubicBezier(0.42f, 0f, 1f, 1f))
                            ),
                            PropertyType.SCALE to listOf(
                                Keyframe(id = "kf_sc_1", timeMs = 2000L, value = 0.85f, easingType = EasingType.EASE_IN, bezier = CubicBezier(0.42f, 0f, 1f, 1f)),
                                Keyframe(id = "kf_sc_2", timeMs = 3500L, value = 1.0f, easingType = EasingType.EASE_IN, bezier = CubicBezier(0.42f, 0f, 1f, 1f))
                            ),
                            PropertyType.OPACITY to listOf(
                                Keyframe(id = "kf_op_1", timeMs = 1500L, value = 0f, easingType = EasingType.EASE_IN, bezier = CubicBezier.EaseIn),
                                Keyframe(id = "kf_op_2", timeMs = 2200L, value = 1f, easingType = EasingType.EASE_IN, bezier = CubicBezier.EaseIn)
                            )
                        )
                    )
                )
            ),
            TimelineTrack(
                id = "track_subtitle",
                name = "Subtitle",
                type = LayerType.TEXT,
                clips = listOf(
                    MotionLayer(
                        id = "clip_sub_nile",
                        name = "نهر النيل · 12 دقيقة",
                        type = LayerType.TEXT,
                        startTimeMs = 6000L,
                        durationMs = 5000L,
                        textData = TextData(
                            text = "نهر النيل · 12 دقيقة",
                            fontSize = 38f,
                            fontColorHex = 0xFF22D3EE,
                            fontFamilyName = "Cairo",
                            isRtl = true,
                            isBold = false
                        ),
                        initialTransform = Transform(positionX = 960f, positionY = 560f, scaleX = 1f, scaleY = 1f, opacity = 1f)
                    )
                )
            ),
            TimelineTrack(
                id = "track_logo",
                name = "Logo",
                type = LayerType.SHAPE,
                clips = listOf(
                    MotionLayer(
                        id = "clip_logo_dot",
                        name = "Logo.png",
                        type = LayerType.SHAPE,
                        startTimeMs = 2000L,
                        durationMs = 3000L,
                        shapeData = ShapeData(
                            shapeType = ShapeType.CIRCLE,
                            fillColorHex = 0xFFFF5722,
                            width = 50f,
                            height = 50f
                        ),
                        initialTransform = Transform(positionX = 960f, positionY = 380f, scaleX = 1f, scaleY = 1f)
                    )
                )
            ),
            TimelineTrack(
                id = "track_shape",
                name = "Shape",
                type = LayerType.SHAPE,
                clips = listOf(
                    MotionLayer(
                        id = "clip_grad_bar",
                        name = "Gradient bar",
                        type = LayerType.SHAPE,
                        startTimeMs = 1000L,
                        durationMs = 8500L,
                        shapeData = ShapeData(
                            shapeType = ShapeType.GRADIENT_BAR,
                            fillColorHex = 0xFF22D3EE,
                            gradientEndColorHex = 0xFF7C5CFF,
                            width = 460f,
                            height = 10f,
                            cornerRadius = 5f
                        ),
                        initialTransform = Transform(positionX = 960f, positionY = 510f, scaleX = 1f, scaleY = 1f),
                        keyframes = mapOf(
                            PropertyType.SCALE to listOf(
                                Keyframe(id = "kf_gb_1", timeMs = 1000L, value = 0f, easingType = EasingType.OVERSHOOT),
                                Keyframe(id = "kf_gb_2", timeMs = 2500L, value = 1f, easingType = EasingType.EASE_OUT),
                                Keyframe(id = "kf_gb_3", timeMs = 7000L, value = 1f, easingType = EasingType.EASE_IN)
                            )
                        )
                    )
                )
            ),
            TimelineTrack(
                id = "track_audio",
                name = "Audio 1",
                type = LayerType.AUDIO,
                clips = listOf(
                    MotionLayer(
                        id = "clip_audio_score",
                        name = "Cinematic_Theme.mp3",
                        type = LayerType.AUDIO,
                        startTimeMs = 0L,
                        durationMs = 12000L,
                        audioData = AudioData(
                            trackName = "Cinematic_Theme.mp3",
                            volume = 0.85f,
                            waveformPoints = generateWaveformPoints(60)
                        )
                    )
                )
            )
        )
    )

    val neonPulseComposition = Composition(
        id = "comp_neon_pulse",
        name = "Neon Pulse Intro",
        width = 1920,
        height = 1080,
        aspectRatio = "16:9",
        fps = 30,
        durationMs = 12000L,
        currentPlayheadMs = 3000L,
        tracks = listOf(
            TimelineTrack(
                name = "Neon Burst",
                type = LayerType.SHAPE,
                clips = listOf(
                    MotionLayer(
                        name = "Circle Burst",
                        type = LayerType.SHAPE,
                        startTimeMs = 0L,
                        durationMs = 6000L,
                        shapeData = ShapeData(
                            shapeType = ShapeType.BURST,
                            fillColorHex = 0xFF7C5CFF,
                            gradientEndColorHex = 0xFF22D3EE,
                            width = 500f,
                            height = 500f
                        ),
                        initialTransform = Transform(positionX = 960f, positionY = 540f, scaleX = 1.2f, scaleY = 1.2f)
                    )
                )
            ),
            TimelineTrack(
                name = "Channel Title",
                type = LayerType.TEXT,
                clips = listOf(
                    MotionLayer(
                        name = "NEON PULSE",
                        type = LayerType.TEXT,
                        startTimeMs = 1000L,
                        durationMs = 8000L,
                        textData = TextData(
                            text = "NEON PULSE",
                            fontSize = 72f,
                            fontColorHex = 0xFFFFFFFF,
                            fontFamilyName = "Inter",
                            isBold = true
                        ),
                        initialTransform = Transform(positionX = 960f, positionY = 540f, scaleX = 1f, scaleY = 1f)
                    )
                )
            )
        )
    )

    val allTemplates: List<TemplateItem> = listOf(
        TemplateItem(
            id = "tmpl_neon_pulse",
            title = "Neon Pulse Intro",
            category = "YouTube Intros",
            durationSeconds = 12,
            aspectRatio = "16:9",
            isFavorite = true,
            primaryColorHex = 0xFF7C5CFF,
            secondaryColorHex = 0xFF22D3EE,
            sampleComposition = neonPulseComposition
        ),
        TemplateItem(
            id = "tmpl_desert_doc",
            title = "Desert Documentary",
            category = "Documentary",
            durationSeconds = 45,
            aspectRatio = "16:9",
            isFavorite = false,
            primaryColorHex = 0xFFFF6B4A,
            secondaryColorHex = 0xFFFBBF24,
            sampleComposition = nileDeltaComposition.copy(id = "comp_desert_doc", name = "Desert Documentary", durationMs = 45000L)
        ),
        TemplateItem(
            id = "tmpl_cinematic_title",
            title = "Cinematic Title Rise",
            category = "Cinematic Titles",
            durationSeconds = 8,
            aspectRatio = "16:9",
            isFavorite = true,
            primaryColorHex = 0xFF3B82F6,
            secondaryColorHex = 0xFFEC4899,
            sampleComposition = nileDeltaComposition.copy(id = "comp_cinematic_rise", name = "Cinematic Title Rise", durationMs = 8000L)
        ),
        TemplateItem(
            id = "tmpl_kinetic_words",
            title = "Kinetic Words",
            category = "Kinetic Typography",
            durationSeconds = 10,
            aspectRatio = "1:1",
            isFavorite = false,
            primaryColorHex = 0xFF10B981,
            secondaryColorHex = 0xFFF59E0B,
            sampleComposition = nileDeltaComposition.copy(id = "comp_kinetic_words", name = "Kinetic Words", width = 1080, height = 1080, aspectRatio = "1:1", durationMs = 10000L)
        ),
        TemplateItem(
            id = "tmpl_coffee_ad",
            title = "Coffee Ad Cut",
            category = "Commercial Ads",
            durationSeconds = 30,
            aspectRatio = "16:9",
            isFavorite = false,
            primaryColorHex = 0xFFF97316,
            secondaryColorHex = 0xFFEAB308,
            sampleComposition = nileDeltaComposition.copy(id = "comp_coffee_ad", name = "Coffee Ad Cut", durationMs = 30000L)
        ),
        TemplateItem(
            id = "tmpl_channel_intro",
            title = "Channel Intro v3",
            category = "YouTube Intros",
            durationSeconds = 8,
            aspectRatio = "16:9",
            isFavorite = false,
            primaryColorHex = 0xFF8B5CF6,
            secondaryColorHex = 0xFF06B6D4,
            sampleComposition = nileDeltaComposition.copy(id = "comp_channel_intro_3", name = "Channel Intro v3", durationMs = 8000L)
        ),
        TemplateItem(
            id = "tmpl_ramadan_promo",
            title = "إعلان رمضان موشي",
            category = "Social Media",
            durationSeconds = 45,
            aspectRatio = "16:9",
            isFavorite = true,
            primaryColorHex = 0xFF059669,
            secondaryColorHex = 0xFFF59E0B,
            sampleComposition = nileDeltaComposition.copy(id = "comp_ramadan_promo", name = "إعلان رمضان موشي", durationMs = 45000L)
        ),
        TemplateItem(
            id = "tmpl_tech_lower_third",
            title = "Tech Lower Third",
            category = "Lower Thirds",
            durationSeconds = 6,
            aspectRatio = "16:9",
            isFavorite = false,
            primaryColorHex = 0xFF06B6D4,
            secondaryColorHex = 0xFF3B82F6,
            sampleComposition = nileDeltaComposition.copy(id = "comp_tech_lower_third", name = "Tech Lower Third", durationMs = 6000L)
        ),
        TemplateItem(
            id = "tmpl_minimal_logo_reveal",
            title = "Minimal Logo Reveal",
            category = "Logo Reveals",
            durationSeconds = 5,
            aspectRatio = "16:9",
            isFavorite = false,
            primaryColorHex = 0xFFEC4899,
            secondaryColorHex = 0xFF8B5CF6,
            sampleComposition = nileDeltaComposition.copy(id = "comp_logo_reveal", name = "Minimal Logo Reveal", durationMs = 5000L)
        ),
        TemplateItem(
            id = "tmpl_vertical_story",
            title = "Shorts & Reels Hook",
            category = "Reels/Shorts",
            durationSeconds = 15,
            aspectRatio = "9:16",
            isFavorite = true,
            primaryColorHex = 0xFF8B5CF6,
            secondaryColorHex = 0xFF22D3EE,
            sampleComposition = nileDeltaComposition.copy(id = "comp_vertical_story", name = "Shorts & Reels Hook", width = 1080, height = 1920, aspectRatio = "9:16", durationMs = 15000L)
        )
    )

    val defaultAssets: List<AssetItem> = listOf(
        AssetItem(name = "Circle Burst", category = AssetCategory.SHAPES, shapeType = ShapeType.BURST, previewPrimaryColorHex = 0xFFFF6B4A, previewSecondaryColorHex = 0xFFEC4899),
        AssetItem(name = "Arrow Set", category = AssetCategory.SHAPES, shapeType = ShapeType.ARROW, previewPrimaryColorHex = 0xFFFBBF24, previewSecondaryColorHex = 0xFF8B5CF6),
        AssetItem(name = "Wave Lines", category = AssetCategory.SHAPES, shapeType = ShapeType.WAVE_LINE, previewPrimaryColorHex = 0xFF22D3EE, previewSecondaryColorHex = 0xFF8B5CF6),
        AssetItem(name = "Grain Paper", category = AssetCategory.EFFECTS, previewPrimaryColorHex = 0xFFFF8A65, previewSecondaryColorHex = 0xFF26A69A),
        AssetItem(name = "Light Leak", category = AssetCategory.EFFECTS, previewPrimaryColorHex = 0xFFF59E0B, previewSecondaryColorHex = 0xFF3B82F6),
        AssetItem(name = "Stripe Mask", category = AssetCategory.SHAPES, shapeType = ShapeType.ROUNDED_RECT, previewPrimaryColorHex = 0xFF10B981, previewSecondaryColorHex = 0xFF8B5CF6),
        AssetItem(name = "Sticker Star", category = AssetCategory.STICKERS, shapeType = ShapeType.STAR, previewPrimaryColorHex = 0xFFEC4899, previewSecondaryColorHex = 0xFF22D3EE),
        AssetItem(name = "Whoosh SFX", category = AssetCategory.AUDIO, previewPrimaryColorHex = 0xFFEC4899, previewSecondaryColorHex = 0xFF3B82F6),
        AssetItem(name = "Lower Third Pack", category = AssetCategory.LOWER_THIRDS, previewPrimaryColorHex = 0xFF059669, previewSecondaryColorHex = 0xFFF59E0B)
    )

    fun generateWaveformPoints(count: Int): List<Float> {
        val random = java.util.Random(1337)
        return (0 until count).map {
            val base = 0.3f + 0.6f * kotlin.math.sin(it * 0.25).toFloat().coerceIn(0f, 1f)
            val noise = (random.nextFloat() * 0.4f)
            (base * 0.7f + noise * 0.3f).coerceIn(0.15f, 1.0f)
        }
    }
}

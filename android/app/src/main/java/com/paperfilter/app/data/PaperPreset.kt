package com.paperfilter.app.data

/**
 * Curated paper looks. Each preset is simply a starting point for the four
 * tunable layers (warmth, tint strength, grain, dimming); the user can keep
 * adjusting after picking one.
 */
enum class PaperPreset(
    val displayName: String,
    val warmth: Float,
    val intensity: Float,
    val grain: Float,
    val dim: Float,
    val description: String
) {
    WHITE(
        displayName = "White Paper",
        warmth = 0.22f,
        intensity = 0.28f,
        grain = 0.35f,
        dim = 0.05f,
        description = "Clean, neutral paper with a mild warm tint."
    ),
    CREAM(
        displayName = "Cream",
        warmth = 0.55f,
        intensity = 0.40f,
        grain = 0.50f,
        dim = 0.10f,
        description = "Warm reading paper — the everyday default."
    ),
    KRAFT(
        displayName = "Kraft",
        warmth = 0.80f,
        intensity = 0.50f,
        grain = 0.65f,
        dim = 0.15f,
        description = "Cozy brown paper for long reading sessions."
    ),
    GRAPHITE(
        displayName = "Graphite",
        warmth = 0.45f,
        intensity = 0.60f,
        grain = 0.30f,
        dim = 0.45f,
        description = "Dark, low-glare paper for night use."
    );

    companion object {
        fun fromName(name: String?): PaperPreset =
            entries.firstOrNull { it.name == name } ?: CREAM
    }
}

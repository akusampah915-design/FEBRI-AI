package com.kingfebri.febriai.data.model

import java.util.UUID

enum class Sender {
    USER,
    AI
}

data class ChatAttachment(
    val id: String = UUID.randomUUID().toString(),
    val displayName: String,
    val mimeType: String,
    val isImage: Boolean,
    val sizeBytes: Long,
    val localPath: String? = null,
    val base64Data: String? = null,
    val textContent: String? = null
)

data class ChatMessage(
    val id: String = UUID.randomUUID().toString(),
    val text: String,
    val sender: Sender,
    val timestamp: Long = System.currentTimeMillis(),
    val isError: Boolean = false,
    val attachment: ChatAttachment? = null
)

data class ChatSession(
    val id: String = UUID.randomUUID().toString(),
    val title: String = "Obrolan baru",
    val messages: List<ChatMessage> = emptyList(),
    val updatedAt: Long = System.currentTimeMillis(),
    val isPinned: Boolean = false
)

enum class ThemeMode(
    val label: String,
    val subtitle: String,
    val isNeon: Boolean = false,
    val is3D: Boolean = false
) {
    SYSTEM("Otomatis", "Ikuti pengaturan perangkat", false, false),
    LIGHT("Terang", "Putih bersih dan minimalis", false, false),
    DARK("Gelap", "Abu arang nyaman di mata", false, false),
    CYBERPUNK_3D("Cyberpunk 3D", "Night City kuning-cyan & grid 3D", true, true),
    MATRIX_3D("Matrix 3D", "Hitam OLED & hijau fosfor terminal", true, true),
    SYNTHWAVE_3D("Synthwave 3D", "Retro 80an magenta-oranye & grid 3D", true, true),
    OLED_3D("OLED 3D", "Hitam total AMOLED & kilau bevel 3D", true, true),
    CRIMSON_3D("Crimson 3D", "Karbon gaming & merah menyala 3D", true, true),
    NEON_NIGHT("Neon Malam", "Ungu-biru dengan aksen cyan", true, false),
    NEON_CYBER("Neon Cyber", "Gelap teal & cyan futuristik", true, false),
    NEON_MAGENTA("Neon Magenta", "Pink & ungu elektrik", true, false),
    NEON_GOLD("Neon Emas", "Kuning keemasan & oranye menyala", true, false),
    NEON_GREEN("Neon Hijau", "Hijau neon & emerald tajam", true, false),
    NEON_RED("Neon Merah", "Merah menyala & coral tegas", true, false),
    NEON_ICE_BLUE("Neon Biru Es", "Gelap kebiruan & biru muda elektrik", true, false),
    NEON_PURPLE("Neon Ungu", "Ungu elektrik & lilac pekat", true, false),
    NEON_ORANGE("Neon Oranye", "Oranye terang & peach hangat", true, false),
    NEON_MINT("Neon Mint", "Hijau mint & toska segar", true, false),
    NEON_SAKURA("Neon Sakura", "Pink lembut & rose elegan", true, false),
    NEON_MONO("Neon Monokrom", "Gelap netral & aksen putih terang", true, false),
    NEON_LIME("Neon Lime", "Hijau limau tajam & segar", true, false),
    NEON_COBALT("Neon Cobalt", "Biru kobalt & indigo tegas", true, false);

    fun next(): ThemeMode {
        val all = entries
        return all[(ordinal + 1) % all.size]
    }
}

enum class ResponsePersona(
    val label: String,
    val subtitle: String,
    val instructionSuffix: String
) {
    CASUAL(
        label = "Santai",
        subtitle = "Akrab, ringan, dan mudah dipahami",
        instructionSuffix = "Gunakan gaya bahasa santai, akrab, dan kekinian yang tetap sopan dan jelas. Jangan mengaku punya perasaan atau pengalaman manusia."
    ),
    CONCISE(
        label = "Ringkas",
        subtitle = "Langsung ke inti, poin cepat",
        instructionSuffix = "Jawab sangat singkat, padat, dan langsung ke inti dalam poin-poin bila cocok."
    ),
    CODING(
        label = "Mode Koding",
        subtitle = "Fokus kode rapi & solusi teknis",
        instructionSuffix = "Fokus pada solusi teknis yang rapi, praktik terbaik, dan sertakan blok kode markdown lengkap dengan penjelasan singkat."
    ),
    FORMAL(
        label = "Formal",
        subtitle = "Sopan, profesional, terstruktur",
        instructionSuffix = "Gunakan bahasa Indonesia baku, sopan, profesional, dan struktur jawaban yang rapi."
    )
}

enum class FontScaleOption(
    val label: String,
    val multiplier: Float
) {
    SMALL("Kecil", 0.90f),
    NORMAL("Normal", 1.00f),
    LARGE("Besar", 1.14f)
}

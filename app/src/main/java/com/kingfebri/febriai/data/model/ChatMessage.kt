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
    val updatedAt: Long = System.currentTimeMillis()
)

enum class ThemeMode(
    val label: String,
    val subtitle: String,
    val isNeon: Boolean = false
) {
    SYSTEM("Otomatis", "Ikuti pengaturan perangkat", false),
    LIGHT("Terang", "Putih bersih dan minimalis", false),
    DARK("Gelap", "Abu arang nyaman di mata", false),
    NEON_NIGHT("Neon Malam", "Ungu-biru dengan aksen cyan", true),
    NEON_CYBER("Neon Cyber", "Gelap teal & cyan futuristik", true),
    NEON_MAGENTA("Neon Magenta", "Pink & ungu elektrik", true),
    NEON_GOLD("Neon Emas", "Kuning keemasan & oranye menyala", true),
    NEON_GREEN("Neon Hijau", "Hijau neon & emerald tajam", true),
    NEON_RED("Neon Merah", "Merah menyala & coral tegas", true),
    NEON_ICE_BLUE("Neon Biru Es", "Gelap kebiruan & biru muda elektrik", true),
    NEON_PURPLE("Neon Ungu", "Ungu elektrik & lilac pekat", true),
    NEON_ORANGE("Neon Oranye", "Oranye terang & peach hangat", true),
    NEON_MINT("Neon Mint", "Hijau mint & toska segar", true),
    NEON_SAKURA("Neon Sakura", "Pink lembut & rose elegan", true),
    NEON_MONO("Neon Monokrom", "Gelap netral & aksen putih terang", true),
    NEON_LIME("Neon Lime", "Hijau limau tajam & segar", true),
    NEON_COBALT("Neon Cobalt", "Biru kobalt & indigo tegas", true);

    fun next(): ThemeMode {
        val all = entries
        return all[(ordinal + 1) % all.size]
    }
}

package com.kingfebri.febriai.ui.chat

import java.util.Calendar
import kotlin.random.Random

enum class TimePeriod {
    MORNING,
    AFTERNOON,
    EVENING,
    NIGHT
}

data class DynamicGreeting(
    val period: TimePeriod,
    val index: Int,
    val text: String
)

object GreetingProvider {

    private val morningGreetings = listOf(
        "Pagi! Ada ide atau tugas yang mau dibantu beresin hari ini?",
        "Selamat pagi, mau mulai hari dengan brainstorm atau cari info cepat?",
        "Pagi nih, drop pertanyaan atau file yang perlu dirangkum di sini.",
        "Gas pagi ini! Butuh bantuan nulis, koding, atau nyusun rencana?",
        "Pagi! Mau bahas apa dulu biar urusan hari ini lebih sat-set?",
        "Selamat pagi, asisten AI siap bantu kamu riset dan eksekusi ide."
    )

    private val afternoonGreetings = listOf(
        "Siang! Butuh bantuan cepet buat tugas, ide konten, atau riset?",
        "Selamat siang, ada teks, foto, atau dokumen yang mau dibahas?",
        "Siang nih, drop aja pertanyaannya biar langsung dicariin solusinya.",
        "Lagi nyari referensi atau butuh draf pesan? Gas tanya di sini.",
        "Siang! Mau beresin revisi atau breakdown materi yang ribet?",
        "Selamat siang, kirim soal atau topik yang mau diulas bareng AI."
    )

    private val eveningGreetings = listOf(
        "Sore! Mau ngerapiin kerjaan, bikin rangkuman, atau cari ide baru?",
        "Selamat sore, ada hal yang perlu dijawab cepat atau dirangkum?",
        "Sore nih, lempar aja prompt atau dokumen buat dibantu proses.",
        "Mau nyicil ide konten atau belajar topik baru sore ini? Gas!",
        "Sore! Butuh bantuan cek teks, kode, atau brainstorm singkat?",
        "Selamat sore, siap bantu selesain daftar pertanyaan kamu."
    )

    private val nightGreetings = listOf(
        "Malam! Ada ide, tugas, atau materi yang mau dibahas malam ini?",
        "Selamat malam, drop pertanyaan atau file yang mau dirangkum di sini.",
        "Malam nih, mau diskusi konsep, bikin draf, atau ngulik kode?",
        "Masih nyari solusi atau referensi? Tulis aja prompt kamu di bawah.",
        "Malam! Asisten AI aktif terus kalau kamu butuh bantuan cepet.",
        "Selamat malam, ada hal seru atau kerjaan yang mau dibantu beresin?"
    )

    fun currentPeriod(hourOfDay: Int = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)): TimePeriod {
        return when (hourOfDay) {
            in 4..10 -> TimePeriod.MORNING
            in 11..14 -> TimePeriod.AFTERNOON
            in 15..17 -> TimePeriod.EVENING
            else -> TimePeriod.NIGHT
        }
    }

    fun pickGreeting(
        hourOfDay: Int = Calendar.getInstance().get(Calendar.HOUR_OF_DAY),
        excludeIndex: Int? = null,
        random: Random = Random.Default
    ): DynamicGreeting {
        val period = currentPeriod(hourOfDay)
        val pool = greetingsFor(period)
        val candidateIndices = if (excludeIndex != null && pool.size > 1) {
            pool.indices.filter { it != excludeIndex }
        } else {
            pool.indices.toList()
        }
        val chosenIndex = candidateIndices[random.nextInt(candidateIndices.size)]
        return DynamicGreeting(
            period = period,
            index = chosenIndex,
            text = pool[chosenIndex]
        )
    }

    fun nextGreeting(
        current: DynamicGreeting,
        hourOfDay: Int = Calendar.getInstance().get(Calendar.HOUR_OF_DAY),
        random: Random = Random.Default
    ): DynamicGreeting {
        val newPeriod = currentPeriod(hourOfDay)
        return if (newPeriod == current.period) {
            pickGreeting(hourOfDay = hourOfDay, excludeIndex = current.index, random = random)
        } else {
            pickGreeting(hourOfDay = hourOfDay, excludeIndex = null, random = random)
        }
    }

    private fun greetingsFor(period: TimePeriod): List<String> {
        return when (period) {
            TimePeriod.MORNING -> morningGreetings
            TimePeriod.AFTERNOON -> afternoonGreetings
            TimePeriod.EVENING -> eveningGreetings
            TimePeriod.NIGHT -> nightGreetings
        }
    }
}

package com.novaapp.mjcadhhje

enum class KarachiSector(val sectorName: String, val bgTint: Int) {
    SADDAR("সদ্দার এমপ্রেস মার্কেট (রাতের আঁধার)", 0xFF0D0B12.toInt()),
    CLIFTON("ক্লিফটন বিচ (অন্ধকার উপকূল)", 0xFF070E14.toInt()),
    TARIQ_ROAD("তারিক রোড (ভাঙ্গা ধ্বংসস্তূপ)", 0xFF120808.toInt()),
    LYARI("লিয়ারি আন্ডারপাস (ঘুটঘুটে অন্ধকার)", 0xFF09060E.toInt())
}

enum class ZombieType(
    val displayName: String,
    val maxHp: Float,
    val speed: Float,
    val shirtColor: Int,
    val skinColor: Int,
    val pantsColor: Int,
    val heightScale: Float,
    val scoreValue: Int
) {
    WALKER("সংক্রমিত পথচারী", 65f, 2.2f, 0xFF4E5D6C.toInt(), 0xFF7E8B75.toInt(), 0xFF2A2E33.toInt(), 1.0f, 15),
    SPRINTER("লিয়ারি রানার", 40f, 4.3f, 0xFF8B2635.toInt(), 0xFF6B8E63.toInt(), 0xFF1C1D21.toInt(), 0.95f, 25),
    BERSERKER("দানবাকৃতি জম্বি", 160f, 1.5f, 0xFF2B3A42.toInt(), 0xFF5D7052.toInt(), 0xFF15181B.toInt(), 1.35f, 45)
}

data class Zombie3D(
    val id: Long,
    var x: Float,
    var y: Float,
    val type: ZombieType,
    var hp: Float,
    val maxHp: Float,
    val speed: Float,
    var angle: Float = 0f,
    var animPhase: Float = 0f,
    var hitShake: Float = 0f
) {
    fun takeDamage(dmg: Float): Boolean {
        hp -= dmg
        hitShake = 12f
        return hp <= 0
    }
}

data class ThrownAxe(
    var x: Float,
    var y: Float,
    val vx: Float,
    val vy: Float,
    val damage: Float = 55f,
    var rotation: Float = 0f,
    var active: Boolean = true,
    var distanceTraveled: Float = 0f
)

data class BloodParticle(
    var x: Float,
    var y: Float,
    var vx: Float,
    var vy: Float,
    var alpha: Int,
    val color: Int,
    val radius: Float
)
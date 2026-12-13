package com.novaapp.mjcadhhje

import kotlin.math.hypot

enum class KarachiSector(val sectorName: String, val description: String, val bgTint: Int) {
    SADDAR("Saddar Empress Market", "Narrow alleys packed with shambling infected shoppers.", 0xFF2B201A.toInt()),
    CLIFTON("Clifton Beach Seaview", "Foggy coastline with toxic drowned zombies emerging from the Arabian Sea.", 0xFF142426.toInt()),
    TARIQ_ROAD("Tariq Road Plaza", "Rooftops and broken rickshaws swarming with fast sprinter zombies.", 0xFF2A1616.toInt()),
    LYARI("Lyari Underpass", "Dark claustrophobic concrete zone crawl with resilient berserkers.", 0xFF1E1724.toInt())
}

enum class ZombieType(val displayName: String, val maxHp: Float, val speed: Float, val color: Int, val radius: Float) {
    RUNNER("Lyari Sprinter", 40f, 4.5f, 0xFFE53935.toInt(), 26f),
    SHAMBLER("Saddar Mob", 90f, 2.0f, 0xFF7CB342.toInt(), 32f),
    DROWNED("Sea Raider", 160f, 1.4f, 0xFF00897B.toInt(), 40f),
    MUTANT("Empress Hulk", 350f, 1.0f, 0xFF8E24AA.toInt(), 52f)
}

data class Zombie(
    var id: Long,
    var x: Float,
    var y: Float,
    val type: ZombieType,
    var hp: Float,
    val maxHp: Float,
    val speed: Float,
    val radius: Float
) {
    fun takeDamage(dmg: Float): Boolean {
        hp -= dmg
        return hp <= 0
    }
}

data class Bullet(
    var x: Float,
    var y: Float,
    val vx: Float,
    val vy: Float,
    val damage: Float,
    var active: Boolean = true
)

data class Particle(
    var x: Float,
    var y: Float,
    var vx: Float,
    var vy: Float,
    var alpha: Int,
    val color: Int,
    val radius: Float
)
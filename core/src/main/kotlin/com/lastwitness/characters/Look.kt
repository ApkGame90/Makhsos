package com.lastwitness.characters

import com.lastwitness.core.Col

private fun h(v: Int) = Col.hex(v)

/** Appearance of a character. Every named character in the story has its own look. */
class Look(
    val id: String,
    val name: String,
    val skin: Int,
    val hair: Int,
    val style: Int,          // 0 short hair, 1 covered (scarf/chador), 2 bald, 3 receding
    val top: Int,
    val coat: Int?,
    val pants: Int,
    val shoes: Int,
    val acc: Set<String> = emptySet(),
    val wide: Int = 0,       // body width bonus
    val legExtra: Int = 0,   // taller (+) or shorter (-) legs
    val female: Boolean = false
)

/** Registry of all character looks used by the campaign. */
object Looks {
    val all: Map<String, Look> = listOf(
        Look("arash", "آرش نادری", h(0xd8a47c), h(0x17120e), 0, h(0xd8d4c8), h(0x4a3a2c), h(0x262a36), h(0x16120e), setOf("tie", "notebook")),
        Look("fazeli", "سرهنگ فاضلی", h(0xc89870), h(0x7a7a78), 3, h(0x2e3a4e), null, h(0x232c3c), h(0x101014), setOf("cap", "mustache", "badge"), wide = 2),
        Look("mahdavi", "گروهبان مهدوی", h(0xd8a47c), h(0x201810), 0, h(0x4a5a6e), null, h(0x2a3444), h(0x101014), setOf("cap", "badge")),
        Look("roghayeh", "رقیه خانم", h(0xe0b08a), h(0xb0b0b0), 1, h(0x2c2c3c), h(0x2c2c3c), h(0x2c2c3c), h(0x181818), setOf("chador", "floral"), female = true),
        Look("jafari", "آقای جعفری", h(0xc89870), h(0x2a2018), 3, h(0xd0ccc0), h(0x6a5a3a), h(0x3a3a3a), h(0x1c1812), setOf("mustache", "vest"), wide = 3),
        Look("reza", "رضا", h(0xd8a47c), h(0x120e0a), 0, h(0x3a5a7a), null, h(0x2a3a5a), h(0xd8d4c8), setOf("hood")),
        Look("shirin", "شیرین توکلی", h(0xe0b08a), h(0x201810), 1, h(0x5a2a3a), h(0x5a2a3a), h(0x2a2a30), h(0x181818), setOf("roosari", "glasses"), female = true),
        Look("hamid", "حمید سبزی", h(0xb4825a), h(0x24201a), 0, h(0x6a6a54), h(0x5a5a3a), h(0x3a3a34), h(0x1c1812), setOf("beard"), wide = 1),
        Look("karimi", "آقای کریمی", h(0xd8a47c), h(0x9a9a98), 3, h(0xc8c4b4), h(0x6a6a5a), h(0x3a3a3a), h(0x1c1812), setOf("glasses"), wide = 1),
        Look("bahram", "استاد بهرام", h(0xc89870), h(0xd8d8d4), 3, h(0xc8c0a8), h(0x4a3a3a), h(0x2a2a2a), h(0x1c1812), setOf("beard", "glasses", "scarf"), wide = 1),
        Look("mehri", "مهری خانم", h(0xd0a07c), h(0xa0a0a0), 1, h(0x1c1c20), h(0x1c1c20), h(0x1c1c20), h(0x101010), setOf("chador"), female = true),
        Look("nasrin", "نسرین", h(0xe0b08a), h(0x201810), 1, h(0x3a4a5a), h(0x3a4a5a), h(0x2a3040), h(0xb8b8b8), setOf("roosari"), legExtra = -3, female = true),
        Look("unknown", "ناشناس", h(0x101014), h(0x101014), 2, h(0x14141a), h(0x14141a), h(0x101014), h(0x08080a), setOf("hat", "hidden")),
        Look("dispatcher", "مسئول آژانس", h(0xc89870), h(0x2a2018), 0, h(0xc8c8b8), h(0x4a5a7a), h(0x2a2a30), h(0x1c1812), setOf("mustache")),
        Look("doctor", "دکتر سلیمی", h(0xd8a47c), h(0x3a3028), 0, h(0xe8e8e4), h(0xe8e8e4), h(0x3a3a46), h(0x181818), setOf("glasses", "mustache")),
        Look("guard", "پاسبان", h(0xd8a47c), h(0x201810), 0, h(0x3a4a5e), null, h(0x232c3c), h(0x101014), setOf("cap", "badge"))
    ).associateBy { it.id }

    fun get(id: String): Look = all[id] ?: all.getValue("arash")
}

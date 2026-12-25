package com.example

/**
 * Colour sets for the retro player, as 0xRRGGBB. The pictures are made in cream and recoloured from
 * there, so a null means "leave that part as it is".
 */
enum class RetroColor(
    val displayName: String,
    val body: Int,
    val keys: Int? = null,
    val screen: Int? = null,
    val badge: Int? = null,
    val cassette: Int? = null
) {
    CREAM("Cream", 0xE4D3AA),
    CHARCOAL("Charcoal", 0x424347, keys = 0xA84A2A, screen = 0xE0A046, badge = 0xECE2C8, cassette = 0x585A60),
    CHERRY("Cherry", 0xB0342A, screen = 0xBEC4AC, badge = 0xF0E5CC, cassette = 0x404146),
    MINT("Mint", 0xA3CCB8, keys = 0x3A5850, screen = 0xAEBD8B, badge = 0xB8310F, cassette = 0x465454),
    SKY("Sky", 0x8BB4CE, keys = 0x30465C, screen = 0xAABEAA, badge = 0x1E3A5C, cassette = 0x3E4A5C),
    ROSE("Rose", 0xE2B0B0, keys = 0x704654, screen = 0xC8BAB0, badge = 0x962234, cassette = 0x5C4852);

    companion object {
        /** Average colours of the cream pictures, which the sets above replace. */
        const val SOURCE_BODY = 0xE4D3AA
        const val SOURCE_KEYS = 0x565858
        const val SOURCE_SCREEN = 0xA5B486
        const val SOURCE_CASSETTE = 0x52545E

        fun byName(name: String?): RetroColor = entries.firstOrNull { it.name == name } ?: CREAM
    }
}

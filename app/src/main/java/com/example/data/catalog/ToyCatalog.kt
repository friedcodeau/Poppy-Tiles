package com.example.data.catalog

import androidx.compose.ui.graphics.Color
import com.example.model.ToyCategory
import com.example.model.ToyDefinition

object ToyCatalog {
    val toys: List<ToyDefinition> = listOf(
        ToyDefinition(
            id = "mochi_bunny",
            name = "Mochi Bunny",
            stageNumber = 1,
            category = ToyCategory.CUTE_ANIMAL,
            tagline = "Loves sleepy starlight lullabies!",
            primaryColor = Color(0xFFFFC1DC),
            secondaryColor = Color(0xFFFFF5FA),
            accentColor = Color(0xFFFFD166),
            signatureJingle = listOf(72, 76, 79, 84, 79)
        ),
        ToyDefinition(
            id = "boba_corgi",
            name = "Boba Corgi",
            stageNumber = 2,
            category = ToyCategory.CUTE_ANIMAL,
            tagline = "Wiggles his fluffy tail to every beat!",
            primaryColor = Color(0xFFFFB74D),
            secondaryColor = Color(0xFFFFF3E0),
            accentColor = Color(0xFF42A5FF),
            signatureJingle = listOf(69, 72, 76, 74, 79)
        ),
        ToyDefinition(
            id = "mina_star",
            name = "Mina Star",
            stageNumber = 3,
            category = ToyCategory.KPOP_STAR,
            tagline = "Twin-tails pop singer with a glowing heart stick!",
            primaryColor = Color(0xFFB388FF),
            secondaryColor = Color(0xFFFF6BA9),
            accentColor = Color(0xFFFFE066),
            signatureJingle = listOf(74, 77, 81, 86, 84, 86)
        ),
        ToyDefinition(
            id = "puddle_penguin",
            name = "Puddle Penguin",
            stageNumber = 4,
            category = ToyCategory.CUTE_ANIMAL,
            tagline = "Slides on icy rainbows in cozy headphones!",
            primaryColor = Color(0xFF56CCF2),
            secondaryColor = Color(0xFFFFFFFF),
            accentColor = Color(0xFF2CE0B8),
            signatureJingle = listOf(72, 74, 76, 79, 76, 84)
        ),
        ToyDefinition(
            id = "kai_beat",
            name = "Kai Beat",
            stageNumber = 5,
            category = ToyCategory.KPOP_STAR,
            tagline = "Mint-haired DJ who spins bubbly synth beats!",
            primaryColor = Color(0xFF2CE0B8),
            secondaryColor = Color(0xFF5A67FF),
            accentColor = Color(0xFFFFB703),
            signatureJingle = listOf(72, 75, 79, 82, 84, 79)
        ),
        ToyDefinition(
            id = "bamboo_panda",
            name = "Bamboo Panda",
            stageNumber = 6,
            category = ToyCategory.CUTE_ANIMAL,
            tagline = "Plays tiny rainbow chords with chubby paws!",
            primaryColor = Color(0xFF3E3A52),
            secondaryColor = Color(0xFFFFFFFF),
            accentColor = Color(0xFF6BCB77),
            signatureJingle = listOf(67, 72, 76, 79, 84)
        ),
        ToyDefinition(
            id = "sora_spark",
            name = "Sora Spark",
            stageNumber = 7,
            category = ToyCategory.KPOP_STAR,
            tagline = "Peach-bob lead vocalist with a starry mic!",
            primaryColor = Color(0xFFFF8E72),
            secondaryColor = Color(0xFFFFD166),
            accentColor = Color(0xFFFF4F8B),
            signatureJingle = listOf(76, 79, 83, 88, 86, 88)
        ),
        ToyDefinition(
            id = "peaches_kitty",
            name = "Peaches Kitty",
            stageNumber = 8,
            category = ToyCategory.CUTE_ANIMAL,
            tagline = "Purrs in harmony wearing a sparkly crown!",
            primaryColor = Color(0xFFFFB5A7),
            secondaryColor = Color(0xFFFFF8F0),
            accentColor = Color(0xFFFF5A8E),
            signatureJingle = listOf(74, 78, 81, 86, 81, 86)
        ),
        ToyDefinition(
            id = "juno_groove",
            name = "Juno Groove",
            stageNumber = 9,
            category = ToyCategory.KPOP_STAR,
            tagline = "Sky-blue dance captain with light-up sneakers!",
            primaryColor = Color(0xFF38A8FF),
            secondaryColor = Color(0xFF9366FF),
            accentColor = Color(0xFF2CE0B8),
            signatureJingle = listOf(72, 76, 79, 83, 84, 88)
        ),
        ToyDefinition(
            id = "hana_crown",
            name = "Hana Crown",
            stageNumber = 10,
            category = ToyCategory.KPOP_STAR,
            tagline = "Grand rainbow pop queen of the final encore!",
            primaryColor = Color(0xFFFF4F8B),
            secondaryColor = Color(0xFFFFD166),
            accentColor = Color(0xFF8B5CF6),
            signatureJingle = listOf(72, 76, 79, 84, 88, 91, 96)
        )
    )

    fun byId(id: String): ToyDefinition = toys.first { it.id == id }

    fun byStage(stageNumber: Int): ToyDefinition =
        toys.first { it.stageNumber == stageNumber }
}

package com.kurukshetra.game

/**
 * The complete knowledge base: the weapon universe with tactical categories,
 * the 25 playable commanders of the Kaurava and Pandava armies (each with
 * their own weapon list), and the 18 days of Kurukshetra as knowledge
 * encounters.
 *
 * Encounter design: each scene requires a WEAPON CATEGORY (the tactical
 * answer — pure archery, water against fire, wind against illusion, an
 * equal supreme astra, a never-missing strike, ...). The player never sees
 * options: the remaining arsenal is shown as face-down cards and the player
 * flips one — a random draw from their character's weapon list.
 */

enum class Category { BOW, FIRE, WATER, WIND, SERPENT, THUNDER, CERTAIN, SUPREME }

data class Weapon(val id: String, val name: String, val symbol: String, val category: Category, val blurb: String)

enum class Army { PANDAVA, KAURAVA }

data class Warrior(
    val name: String,
    val army: Army,
    val symbol: String,
    val epithet: String,
    val weapons: List<String>, // Weapon ids — the character's own arsenal
)

data class Scene(
    val narration: String,
    val opponent: String,
    val opponentSymbol: String,
    val required: Category,        // the tactical answer
    val historic: String,          // the weapon history remembers (lore)
    val lore: String,              // shown after a correct draw
)

data class Day(
    val day: Int,
    val title: String,
    val scenes: List<Scene>,
)

object Armory {
    val ALL = listOf(
        // --- Bows (BOW: pure archery — the everyday, never-forbidden answer) ---
        Weapon("GANDIVA", "Gandiva & Celestial Arrows", "🏹", Category.BOW,
            "Arjuna's bow, with twin quivers that never empty. Swift, precise, never forbidden."),
        Weapon("VIJAYA", "Vijaya Bow", "🏹", Category.BOW,
            "Karna's bow, given by Parashurama — 'Victory'. Never misses when its wielder's mind is clear."),
        Weapon("SARANGA", "Saranga Bow", "🏹", Category.BOW,
            "The bow of the Yadava champions — swift as the Yamuna's current."),
        Weapon("CELESTIAL_BOW", "Celestial Bow", "🏹", Category.BOW,
            "A maharatha's celestial bow, drawn ten thousand times in training."),

        // --- Elemental counters ---
        Weapon("AGNEYASTRA", "Agneyastra (Fire)", "🔥", Category.FIRE,
            "Agni's fire-weapon. Burns barricades, forests, and formations — but is fed by other fire."),
        Weapon("VARUNASTRA", "Varunastra (Water)", "🌊", Category.WATER,
            "Varuna's flood. The counter to every fire-weapon, and the quench for serpent venom."),
        Weapon("VAYAVASTRA", "Vayavastra (Wind)", "🌪️", Category.WIND,
            "The wind-weapon. Scatters illusions, fog, smoke, and loose formations."),
        Weapon("NAGASTRA", "Nagastra", "🐍", Category.SERPENT,
            "The serpent-weapon. Carries the fury of the Nagas — and pierces serpent-scale armour that turns ordinary arrows."),

        // --- Thunder (armor-breaking force) ---
        Weapon("VAJRA", "Vajra (Thunderbolt)", "🪓", Category.THUNDER,
            "Indra's thunderbolt. Shatters any armour forged or blessed by mortals."),
        Weapon("GADA", "The Crushing Gada", "🔨", Category.THUNDER,
            "The mace of Bhima and Duryodhana. Where arrows glance, pure crushing force answers."),

        // --- Certain strike (never misses its appointed moment) ---
        Weapon("ANJALIKA", "Anjalika Astra", "⚡", Category.CERTAIN,
            "Indra's certain-strike astra. It never misses its appointed target."),
        Weapon("VASAVI_SHAKTI", "Vasavi Shakti", "☄️", Category.CERTAIN,
            "Indra's dart — but it can be spent only ONCE in a lifetime. Karna's fatal one-shot."),
        Weapon("PRASVASTRA", "Prasvastra", "🎯", Category.CERTAIN,
            "The grandsire's never-failing celestial missile."),
        Weapon("SHAKTI", "Shakti Spear", "🔱", Category.CERTAIN,
            "The thrown spear of certain death, taught to every maharatha."),

        // --- Supreme astras (answer only their own kind) ---
        Weapon("PASHUPATASTRA", "Pashupatastra", "🕉️", Category.SUPREME,
            "Shiva's personal weapon, granted to Arjuna after his penance. Supreme among destructive astras."),
        Weapon("BRAHMASTRA", "Brahmastra", "✴️", Category.SUPREME,
            "Brahma's weapon of absolute destruction. Answers only another supreme astra."),
        Weapon("BRAHMASHIRSHA", "Brahmashirsha Astra", "💫", Category.SUPREME,
            "The four-headed crown of Brahma's weapons, capable of ending creation itself."),
        Weapon("BHARGAVASTRA", "Bhargavastra", "🔅", Category.SUPREME,
            "Parashurama's own weapon, of Bhargava's line — his pupils Karna and Drona alone command it."),
        Weapon("NARAYANASTRA", "Narayanastra", "🔵", Category.SUPREME,
            "Krishna's clan-weapon, which answers only total surrender — or its own kind."),
        Weapon("VAISHNAVASTRA", "Vaishnastra", "💠", Category.SUPREME,
            "Vishnu's own discus-boon, held by Bhagadatta of Pragjyotisha."),
    )

    private val byId = ALL.associateBy { it.id }
    fun of(id: String): Weapon = byId.getValue(id)
}

object Warriors {
    val ALL = listOf(
        // ---------------- Pandava side (13) ----------------
        Warrior("Arjuna", Army.PANDAVA, "🏹", "Savyasachi, wielder of the Gandiva",
            listOf("GANDIVA", "AGNEYASTRA", "VARUNASTRA", "VAYAVASTRA", "NAGASTRA", "VAJRA", "ANJALIKA", "PASHUPATASTRA", "BRAHMASTRA", "BRAHMASHIRSHA")),
        Warrior("Yudhishthira", Army.PANDAVA, "⚖️", "The just king, never once a liar by intent",
            listOf("CELESTIAL_BOW", "AGNEYASTRA", "VARUNASTRA", "VAYAVASTRA", "NAGASTRA", "VAJRA", "SHAKTI", "BRAHMASTRA")),
        Warrior("Bhima", Army.PANDAVA, "🔨", "Vrikodara, terror of the mace",
            listOf("CELESTIAL_BOW", "AGNEYASTRA", "VARUNASTRA", "VAYAVASTRA", "NAGASTRA", "GADA", "SHAKTI", "BRAHMASTRA")),
        Warrior("Nakula", Army.PANDAVA, "🐎", "Master of swords and horses",
            listOf("CELESTIAL_BOW", "AGNEYASTRA", "VARUNASTRA", "VAYAVASTRA", "NAGASTRA", "VAJRA", "SHAKTI", "BRAHMASTRA")),
        Warrior("Sahadeva", Army.PANDAVA, "🌟", "Wisest of the twins, knower of fates",
            listOf("CELESTIAL_BOW", "AGNEYASTRA", "VARUNASTRA", "VAYAVASTRA", "NAGASTRA", "VAJRA", "SHAKTI", "BRAHMASTRA")),
        Warrior("Abhimanyu", Army.PANDAVA, "🌀", "Who broke the Chakravyuha at sixteen",
            listOf("CELESTIAL_BOW", "AGNEYASTRA", "VARUNASTRA", "VAYAVASTRA", "NAGASTRA", "VAJRA", "SHAKTI", "BRAHMASTRA")),
        Warrior("Ghatotkacha", Army.PANDAVA, "🌙", "Rakshasa son of Bhima, master of maya",
            listOf("CELESTIAL_BOW", "AGNEYASTRA", "VARUNASTRA", "VAYAVASTRA", "NAGASTRA", "VAJRA", "SHAKTI", "BRAHMASTRA")),
        Warrior("Satyaki", Army.PANDAVA, "🪶", "The Yadava who stood by the Pandavas",
            listOf("SARANGA", "AGNEYASTRA", "VARUNASTRA", "VAYAVASTRA", "NAGASTRA", "VAJRA", "SHAKTI", "BRAHMASTRA")),
        Warrior("Dhrishtadyumna", Army.PANDAVA, "🔥", "Born of fire to end Drona",
            listOf("CELESTIAL_BOW", "AGNEYASTRA", "VARUNASTRA", "VAYAVASTRA", "NAGASTRA", "VAJRA", "SHAKTI", "BRAHMASTRA")),
        Warrior("Shikhandi", Army.PANDAVA, "🛡️", "The answer to Bhishma's vow",
            listOf("CELESTIAL_BOW", "AGNEYASTRA", "VARUNASTRA", "VAYAVASTRA", "NAGASTRA", "VAJRA", "SHAKTI", "BRAHMASTRA")),
        Warrior("Drupada", Army.PANDAVA, "👑", "King of Panchala",
            listOf("CELESTIAL_BOW", "AGNEYASTRA", "VARUNASTRA", "VAYAVASTRA", "NAGASTRA", "VAJRA", "SHAKTI", "BRAHMASTRA")),
        Warrior("Virata", Army.PANDAVA, "🐄", "King of the Matsyas, Arjuna's father-in-law",
            listOf("CELESTIAL_BOW", "AGNEYASTRA", "VARUNASTRA", "VAYAVASTRA", "NAGASTRA", "VAJRA", "SHAKTI", "BRAHMASTRA")),
        Warrior("Yuyutsu", Army.PANDAVA, "⚖️", "Dhritarashtra's son who chose dharma",
            listOf("CELESTIAL_BOW", "AGNEYASTRA", "VARUNASTRA", "VAYAVASTRA", "NAGASTRA", "VAJRA", "SHAKTI", "BRAHMASTRA")),

        // ---------------- Kaurava side (12) ----------------
        Warrior("Bhishma", Army.KAURAVA, "👴", "The grandsire, invincible while he chooses to live",
            listOf("CELESTIAL_BOW", "AGNEYASTRA", "VARUNASTRA", "VAYAVASTRA", "NAGASTRA", "VAJRA", "PRASVASTRA", "BRAHMASTRA")),
        Warrior("Drona", Army.KAURAVA, "🧘", "Teacher of both armies",
            listOf("CELESTIAL_BOW", "AGNEYASTRA", "VARUNASTRA", "VAYAVASTRA", "NAGASTRA", "VAJRA", "SHAKTI", "BRAHMASTRA", "BRAHMASHIRSHA")),
        Warrior("Karna", Army.KAURAVA, "🅚", "Son of the Sun, lord of the Vijaya",
            listOf("VIJAYA", "AGNEYASTRA", "VARUNASTRA", "VAYAVASTRA", "NAGASTRA", "GADA", "VASAVI_SHAKTI", "BHARGAVASTRA", "BRAHMASTRA")),
        Warrior("Duryodhana", Army.KAURAVA, "👑", "The mace-master king of the Kauravas",
            listOf("CELESTIAL_BOW", "AGNEYASTRA", "VARUNASTRA", "VAYAVASTRA", "NAGASTRA", "GADA", "SHAKTI", "BRAHMASTRA")),
        Warrior("Ashwatthama", Army.KAURAVA, "💎", "The immortal son of Drona",
            listOf("CELESTIAL_BOW", "AGNEYASTRA", "VARUNASTRA", "VAYAVASTRA", "NAGASTRA", "VAJRA", "SHAKTI", "BRAHMASTRA", "BRAHMASHIRSHA", "NARAYANASTRA")),
        Warrior("Kripa", Army.KAURAVA, "📜", "The first teacher of the princes",
            listOf("CELESTIAL_BOW", "AGNEYASTRA", "VARUNASTRA", "VAYAVASTRA", "NAGASTRA", "VAJRA", "SHAKTI", "BRAHMASTRA")),
        Warrior("Duhshasana", Army.KAURAVA, "🖤", "The second Kaurava, Bhima's sworn quarry",
            listOf("CELESTIAL_BOW", "AGNEYASTRA", "VARUNASTRA", "VAYAVASTRA", "NAGASTRA", "GADA", "SHAKTI", "BRAHMASTRA")),
        Warrior("Vikarna", Army.KAURAVA, "🤍", "The Kaurava brother who spoke for Draupadi",
            listOf("CELESTIAL_BOW", "AGNEYASTRA", "VARUNASTRA", "VAYAVASTRA", "NAGASTRA", "VAJRA", "SHAKTI", "BRAHMASTRA")),
        Warrior("Shalya", Army.KAURAVA, "🐂", "King of Madra, finest charioteer alive",
            listOf("CELESTIAL_BOW", "AGNEYASTRA", "VARUNASTRA", "VAYAVASTRA", "NAGASTRA", "GADA", "SHAKTI", "BRAHMASTRA")),
        Warrior("Bhagadatta", Army.KAURAVA, "🐘", "Lord of Pragjyotisha on Supratika",
            listOf("CELESTIAL_BOW", "AGNEYASTRA", "VARUNASTRA", "VAYAVASTRA", "NAGASTRA", "VAJRA", "SHAKTI", "VAISHNAVASTRA")),
        Warrior("Kritavarma", Army.KAURAVA, "🔵", "The Yadava who sided with Duryodhana",
            listOf("SARANGA", "AGNEYASTRA", "VARUNASTRA", "VAYAVASTRA", "NAGASTRA", "VAJRA", "SHAKTI", "NARAYANASTRA")),
        Warrior("Jayadratha", Army.KAURAVA, "🔒", "Whom Shiva blessed for a single day",
            listOf("CELESTIAL_BOW", "AGNEYASTRA", "VARUNASTRA", "VAYAVASTRA", "NAGASTRA", "VAJRA", "SHAKTI", "BRAHMASTRA")),
    )

    private val byName = ALL.associateBy { it.name }
    fun of(name: String): Warrior = byName.getValue(name)
}

object GameData {

    val days: List<Day> = listOf(

        Day(1, "The Oath of War", listOf(
            Scene(
                "The conches sound across Kurukshetra. The vanguard of the army is yours to command — but across the field stands Bhishma, the grandsire both armies revere. A weapon of mass destruction here would be adharma against an elder.",
                "Bhishma", "👴",
                Category.BOW, "GANDIVA",
                "Correct kind! Against elders and kin, celestial mass-destruction weapons are forbidden by dharma. The battle is met with pure archery — and Bhishma, loving the young ones, does not press to kill.",
            ),
            Scene(
                "Mid-battle, Arjuna drops his bow: \"How can I kill my own kin for a kingdom?\" Krishna teaches him the Gita — and the vanguard must rise again.",
                "Despair itself", "💭",
                Category.BOW, "GANDIVA",
                "Correct kind! \"Nishkama karma\" — fight without attachment to the fruit. The bow is strung once more, and the war truly begins.",
            ),
        )),

        Day(2, "The White Chariot Rages", listOf(
            Scene(
                "Day two. The Pandava charge carves through the Kaurava vyuha. Bhishma arrayed like Mount Meru bars the way once more.",
                "Bhishma", "👴",
                Category.BOW, "GANDIVA",
                "Correct kind! The old warrior cannot be beaten by greater weapons — only out-fought. Meet him shaft for shaft.",
            ),
            Scene(
                "Bhishma signals, and a hundred Kaurava archers loose a volley of Agneyastras — fire-weapons streaming toward your lines.",
                "Bhishma's fire-volley", "🔥",
                Category.WATER, "VARUNASTRA",
                "Correct kind! Fire answers only to water. A celestial flood swallows the flames whole. (Wind would only have fanned the fire!)",
            ),
        )),

        Day(3, "Krishna Breaks His Oath", listOf(
            Scene(
                "In the crescent formation, the armies meet for the third day running. The grandsire's arrows fall like monsoon rain.",
                "Bhishma", "👴",
                Category.BOW, "GANDIVA",
                "Correct kind! Formation warfare is decided by endless skilled archery, not by sky-splitting astras.",
            ),
            Scene(
                "Enraged that the Pandavas are not pressing the attack, Krishna — sworn not to take up arms — leaps from the chariot, Sudarshana in hand, and charges Bhishma.",
                "Krishna's vow", "🪀",
                Category.BOW, "GANDIVA",
                "Correct kind! Arjuna catches his charioteer and vows to make Krishna's oath true by himself destroying the Kauravas. No weapon of heaven is needed — only the bow, drawn harder.",
            ),
        )),

        Day(4, "The Iron Guard", listOf(
            Scene(
                "The Kaurava elephant corps — two thousand strong — thunders at the Pandava left wing. Bhima is buffeted in the crush.",
                "The elephant corps", "🐘",
                Category.BOW, "GANDIVA",
                "Correct kind! Arrows dance across the field — tendons cut, howdahs emptied — and the corps turns back on itself. No astra needed against beasts and their riders.",
            ),
            Scene(
                "Duryodhana's personal guard charges: princes clad in armour blessed with the strength of the treasury's gold — blades glance off as if from stone.",
                "Duryodhana's guard", "🛡️",
                Category.THUNDER, "VAJRA",
                "Correct kind! Mortal blessings bow to the King of Heaven. The thunderbolt — or a crushing force to match — shatters the blessed armour like clay pots.",
            ),
        )),

        Day(5, "The Venomous Fog", listOf(
            Scene(
                "Trigarta horse-archers wheel around the Pandava flanks, loosing from the saddle. Nakula and Sahadeva are hard pressed.",
                "Trigarta horse-archers", "🐎",
                Category.BOW, "GANDIVA",
                "Correct kind! Speed answers speed. The line holds, every rider met before he can nock.",
            ),
            Scene(
                "Duryodhana's sorcerers release a creeping venomous fog over the Pandava ranks; men cough and their grip fails. It cannot be cut by arrows.",
                "The sorcerers' miasma", "🌫️",
                Category.WIND, "VAYAVASTRA",
                "Correct kind! Only wind carries away a fog. One great gust sweeps the miasma off the field.",
            ),
        )),

        Day(6, "Supratika Rampages", listOf(
            Scene(
                "Bhishma again organizes the Kaurava line into a mountain of shields. It must be breached to reach the day's foes.",
                "Bhishma", "👴",
                Category.BOW, "GANDIVA",
                "Correct kind! Formations fall to archery and wit, not to world-ending astras. The line opens.",
            ),
            Scene(
                "Supratika, the mightiest war-elephant alive, tramples Bhima's chariot flat. Bhima is on foot, laughing, but outnumbered.",
                "Supratika", "🐘",
                Category.BOW, "GANDIVA",
                "Correct kind! Precise arrows turn the elephant — measured, sparing the beast where possible. (Bhagadatta's day of reckoning is coming.)",
            ),
        )),

        Day(7, "Serpent-Scale Armour", listOf(
            Scene(
                "The hundred Kaurava princes charge together, resplendent in armour polished by Duryodhana's gold. Behind them, Ashwatthama rallies the line.",
                "The Kaurava princes", "👑",
                Category.BOW, "GANDIVA",
                "Correct kind! The princes fall to flawless archery. Victory without cruelty is the higher dharma.",
            ),
            Scene(
                "A champion of the vanguard stands in serpent-scale armour that turns every arrow aside — the scales flex and swallow each shaft. The Naga smiths forged it.",
                "The serpent-armoured champion", "🐍",
                Category.SERPENT, "NAGASTRA",
                "Correct kind! Serpent answers serpent. The serpent-weapon slides between the scales that laugh at ordinary arrows.",
            ),
        )),

        Day(8, "Bhagadatta the Mountain", listOf(
            Scene(
                "Bhagadatta, lord of Pragjyotisha, rides Supratika — an elephant vast as a hill, armoured in celestial plate. He was Indra's friend, and he fights for Duryodhana.",
                "Bhagadatta on Supratika", "🐘",
                Category.BOW, "GANDIVA",
                "Correct kind! Celestial plate has one seam — the brow-band. Supratika crashes; Bhagadatta, old and magnificent, is released from the war with honour.",
            ),
            Scene(
                "Even falling, Bhagadatta hurls the Vaishnastra — Vishnu's own discus-boon — straight at the chariot. It cannot be dodged.",
                "The Vaishnastra", "💠",
                Category.BOW, "GANDIVA",
                "Correct kind! A master-archer's answer: a single crescent arrow, perfectly timed, splits the oncoming astra mid-air. (In the epic it is Krishna who takes it on his chest — His play, He says.)",
            ),
        )),

        Day(9, "The Grandsire's Last Effort", listOf(
            Scene(
                "Bhishma, knowing his time nears, fights with the fury of his youth. Half the Pandava army recoils before him.",
                "Bhishma", "👴",
                Category.BOW, "GANDIVA",
                "Correct kind! The grandsire cannot be answered with anything but respect and skill. The line holds, arrow after arrow.",
            ),
            Scene(
                "Again Krishna's heart burns — Bhishma rains destruction on the Pandava vanguard, and the Lord rises with the Sudarshana for the second time.",
                "Krishna's wrath", "🪀",
                Category.BOW, "GANDIVA",
                "Correct kind! Thrice Krishna has sworn not to fight, thrice been carried away by love of His friend. \"Let me win this war, or win it for me — but stay in the chariot.\"",
            ),
        )),

        Day(10, "The Fall of Bhishma", listOf(
            Scene(
                "The plan is set: Bhishma will not raise a weapon against Shikhandi. The grandsire must be brought down from behind Shikhandi's shield. Every bow-hand trembles.",
                "Bhishma, behind Shikhandi", "🛡️",
                Category.BOW, "GANDIVA",
                "Correct kind! There is no astra for this — only the hardest arrows of the war, shot through tears, with Shikhandi before them as dharma's permission.",
            ),
            Scene(
                "Bhishma lies on the bed of arrows, head unsupported, waiting for Uttarayana. He gestures: his head hangs awkward. What serves now?",
                "The pillow-arrow", "🏹",
                Category.BOW, "GANDIVA",
                "Correct kind! Three arrows beneath the grandsire's head — a pillow of arrows. Even in the bringing-down of him, the grandson serves him. Bhishma smiles.",
            ),
        )),

        Day(11, "The Samsaptaka Challenge", listOf(
            Scene(
                "With Bhishma fallen, Karna enters the war. But first the Trigarta king Susharma binds the vanguard with a vow: \"We die, or you do.\" The Samsaptakas drag the battle to a far corner of the field.",
                "Susharma & the Samsaptakas", "⚔️",
                Category.BOW, "GANDIVA",
                "Correct kind! A vow-bound army is broken by endless skill, not by world-ending astras. The challenge is accepted — and answered.",
            ),
            Scene(
                "The Samsaptaka rear-guard walls itself behind a great barricade of fresh logs and river reeds, loosing through the gaps. Arrows embed and die in the wet wood.",
                "The barricade", "🪵",
                Category.FIRE, "AGNEYASTRA",
                "Correct kind! Wet wood fears only fire. The fire-weapon turns the barricade into a pyre, and the rear-guard flees the flames.",
            ),
        )),

        Day(12, "The Thousand Susharmas", listOf(
            Scene(
                "Susharma's sorcerers weave maya: a thousand identical Susharmas charge at once, and arrows pass through phantom after phantom.",
                "The thousand illusions", "👥",
                Category.WIND, "VAYAVASTRA",
                "Correct kind! Illusion is smoke wearing armour. One great gust and the thousand dissolve into one man, coughing and real.",
            ),
            Scene(
                "The illusions spent, Susharma stands alone, wounded a hundred times, still smiling. \"Come, Dhananjaya,\" he says. \"Keep your vow with honour.\"",
                "Susharma", "⚔️",
                Category.BOW, "GANDIVA",
                "Correct kind! A brave enemy is given a clean end, face to face. Susharma falls, and the Samsaptaka vow dies with him.",
            ),
        )),

        Day(13, "The Thirteenth Sunset", listOf(
            Scene(
                "The sun climbs toward its setting. Jayadratha — whose machinations cost Abhimanyu his life — is walled inside an iron phalanx. Arjuna has sworn: Jayadratha dies before sunset, or Arjuna enters the fire.",
                "Jayadratha's phalanx", "🔒",
                Category.BOW, "GANDIVA",
                "Correct kind! No astra can out-promise the sun. Fourteen layers of steel are carved through with pure archery, Krishna steering the chariot like the wind itself.",
            ),
            Scene(
                "Karna seizes his chance and fires the Nagastra — the serpent-arrow of Ashwasena's clan — venom hissing as it streaks in.",
                "The Nagastra", "🐍",
                Category.WATER, "VARUNASTRA",
                "Correct kind! Serpent-venom drowns only in Varuna's waters. The flood-weapon swallows the Nagastra whole.",
            ),
        )),

        Day(14, "Night of the Moon", listOf(
            Scene(
                "Ghatotkacha, the rakshasa son, breaks the Kaurava night-battle — until Karna spends the Vasavi Shakti, Indra's one-shot weapon, to fell him. The Pandavas wail.",
                "Karna's Vasavi Shakti", "💀",
                Category.BOW, "GANDIVA",
                "Correct kind! Knowledge is a weapon too: the Vasavi Shakti can be used only ONCE, and it is spent. \"Karna has already aimed it at the wrong son. Now he is a mortal at last.\" Grief — and the bow stays ready.",
            ),
            Scene(
                "The second sunset races down. Jayadratha is found at last behind a wall of spears and overturned iron carts, sixty thousand guards around him.",
                "Jayadratha", "👤",
                Category.BOW, "GANDIVA",
                "Correct kind! Krishna covers the sun with His maya — and in the false dusk the guards relax their wall. The light returns: \"The sun is not yet set!\" One arrow through the eye-of-the-needle — Jayadratha falls before the true sunset. The vow stands.",
            ),
        )),

        Day(15, "The Teacher's Fall", listOf(
            Scene(
                "Drona, commander now, fights like a god and fires the Brahmastra at the Pandava vanguard. The sky splits with its coming.",
                "Drona", "🧘",
                Category.SUPREME, "BRAHMASTRA",
                "Correct kind! A supreme astra answers only a supreme astra — never less. Taught by the same teacher, an equal is released, and the two annihilations cancel in a blaze that blinds both armies.",
            ),
            Scene(
                "Drona cannot be killed while he holds his weapons high. Krishna asks for the words: \"Ashwatthama is dead.\" The tongue will not lie to the teacher.",
                "Drona's invincibility", "🧘",
                Category.BOW, "GANDIVA",
                "Correct kind! The truth, heavily spoken: \"Ashwatthama is dead — the elephant, I mean.\" It is Yudhishthira's half-truth that breaks Drona's focus, and Dhrishtadyumna ends the teacher.",
            ),
        )),

        Day(16, "Karna the Commander", listOf(
            Scene(
                "Karna leads the Kaurava army on the sixteenth day. He comes wreathed in the Bhargavastra — the weapon of his teacher Parashurama, wielder of Shiva's own arts.",
                "Karna's Bhargavastra", "🔅",
                Category.SUPREME, "PASHUPATASTRA",
                "Correct kind! Parashurama's weapon bows to his teacher's Teacher. A supreme astra of Shiva's own line — Pashupatastra, won by Arjuna's tapasya — is the equal it was reserved for.",
            ),
            Scene(
                "The duel rages through the afternoon. Karna glances at the lowering sun — his charioteer Shalya taunts, his bow-arm slows a breath.",
                "Karna", "🅚",
                Category.BOW, "GANDIVA",
                "Correct kind! The advantage is pressed with pure archery — the duel carried to the dusk, to be finished tomorrow. Karna lives this day only because the sun does.",
            ),
        )),

        Day(17, "The Anjalika", listOf(
            Scene(
                "The seventeenth day. Karna's chariot wheel sinks into the blood-soaked earth. He begs: wait, as dharma demands. Krishna's voice is iron: \"Where was dharma when Draupadi was dragged?\"",
                "Karna, wheelless", "🅚",
                Category.BOW, "GANDIVA",
                "Correct kind! The moment is not yet. Karna rises from the sunken chariot, straining at the wheel, his hands full of earth and fate. The bow is still the answer: hold him exactly where he is.",
            ),
            Scene(
                "NOW. Karna, still lifting the wheel, is motionless but a heartbeat. Krishna's command cuts the air. The hand goes to the one kind of astra that never misses.",
                "The appointed moment", "⚡",
                Category.CERTAIN, "ANJALIKA",
                "Correct kind! The certain-strike astra — history remembers the Anjalika, Indra's never-missing dart — leaves the bow like a falling star. Karna, the sun's own son, falls at sunset. The war's longest shadow ends.",
            ),
        )),

        Day(18, "The Last Day and the Night of Fire", listOf(
            Scene(
                "The eighteenth morning. What remains of the Kaurava host breaks and scatters like leaves. Duryodhana flees the field toward the lake. The remaining formations must be swept.",
                "The broken host", "🍂",
                Category.BOW, "GANDIVA",
                "Correct kind! A broken army is scattered, not annihilated. The fleeing columns are harried, and the Pandavas claim the field. Eighteen days.",
            ),
            Scene(
                "That night, Ashwatthama — burning with grief for his fallen father — releases the Brahmastra at the surviving Pandavas. The sky itself screams as it comes.",
                "Ashwatthama's Brahmastra", "☄️",
                Category.SUPREME, "BRAHMASTRA",
                "Correct kind! Only its equal can meet it. A counter-astra is released — and the twin cataclysms hang in the air, held apart by the will of the sages.",
            ),
            Scene(
                "\"Withdraw it!\" Vyasa commands. But Ashwatthama, mad with loss, instead readies the BRAHMASHIRSHA — the astra that ends worlds — aiming it at the womb of Uttara, the last hope of the Pandava line.",
                "The Brahmashirsha", "💫",
                Category.SUPREME, "BRAHMASHIRSHA",
                "Correct kind! Only its own crown can counter it — an equal is readied to meet it. Vyasa stands between the two heroes and commands both astras to withdraw. Parikshit lives. The war is over. Jaya has become Vijaya.",
            ),
        )),
    )
}

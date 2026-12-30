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
            Scene(
                "Duryodhana, greedy for the first blood of the war, leads the Kaurava vanguard straight at your lines, banner high, ninety feet of gleaming armour.",
                "Duryodhana", "👑",
                Category.BOW, "CELESTIAL_BOW",
                "Correct kind! The war is opened with archery, not with astras — shaft answers shaft until the prince's charge bends around your volley.",
            ),
            Scene(
                "Kripa, first teacher of both courts, wheels his horse-archers across your flank, loosing in perfect rhythm from the saddle.",
                "Kripa's horse-archers", "📜",
                Category.BOW, "SARANGA",
                "Correct kind! Speed answers speed with clean archery — every rider met before he can nock.",
            ),
            Scene(
                "Duhshasana drives an arrow-storm into the Pandava left, laughing, daring anyone to close with him.",
                "Duhshasana", "🖤",
                Category.BOW, "CELESTIAL_BOW",
                "Correct kind! The taunter is met with better archery — his storm broken shaft by shaft.",
            ),
            Scene(
                "Shalya's Madra wrestlers come on foot with gadas of black iron, splintering chariot wheels like eggshells.",
                "The Madra mace-wrestlers", "🐂",
                Category.THUNDER, "GADA",
                "Correct kind! Where arrows glance off sinew and iron, crushing thunder-force answers. Meet mace with mace — or the thunderbolt's kind.",
            ),
            Scene(
                "A rank of Kaurava fire-brand archers loose Agneyastras low across the grass, and a crawling flame runs toward your wounded.",
                "The fire-brand archers", "🔥",
                Category.WATER, "VARUNASTRA",
                "Correct kind! Fire bows only to water. Varuna's flood swallows the creeping flame.",
            ),
            Scene(
                "Naga auxiliaries in the Kaurava ranks draw venom-arrows that hiss as they fly, aimed at your chariot's horses.",
                "The Naga auxiliaries", "🐍",
                Category.SERPENT, "NAGASTRA",
                "Correct kind! Serpent answers serpent — the serpent-weapon drinks the venom mid-air.",
            ),
            Scene(
                "A Kaurava champion hurls the Shakti — the thrown spear of certain death — and its shadow crosses your chariot's rail.",
                "The Shakti champion", "🔱",
                Category.CERTAIN, "SHAKTI",
                "Correct kind! A certain strike answers a certain strike; the appointed moment is met, not fled.",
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
            Scene(
                "Ashwatthama holds the vyuha's gate like a tiger at a defile, and his counter-volley blanks the sky.",
                "Ashwatthama", "💎",
                Category.BOW, "SARANGA",
                "Correct kind! The gate is won by better archery, arrow for arrow.",
            ),
            Scene(
                "The Kaurava chariot corps — four thousand strong — comes on in a line a mile wide.",
                "The Kaurava chariot corps", "🛞",
                Category.BOW, "CELESTIAL_BOW",
                "Correct kind! A mile of chariots is answered by a mile of arrows; no astra wins what patience and skill win here.",
            ),
            Scene(
                "Kritavarma, the Yadava who chose Duryodhana, leads his archers in rolling volleys that walk your line backward.",
                "Kritavarma's archers", "🔵",
                Category.BOW, "GANDIVA",
                "Correct kind! Rolling volleys are stopped by steadier volleys. The line stands.",
            ),
            Scene(
                "Naga auxiliaries dip their arrowheads in venom and arc them into your packed centre.",
                "The venom-arrows", "🐍",
                Category.WATER, "VARUNASTRA",
                "Correct kind! Venom drowns only in Varuna's waters — the flood-weapon washes the shafts clean from the air.",
            ),
            Scene(
                "The Kaurava sorcerers raise a wall of black smoke to blind your archers while their spearmen advance.",
                "The wall of smoke", "🌫️",
                Category.WIND, "VAYAVASTRA",
                "Correct kind! Only wind parts smoke. One great gust strips the wall away and the spearmen stand naked to your arrows.",
            ),
            Scene(
                "Duryodhana's treasury-guard advances in armour blessed with the weight of his gold — blades and arrows ring off it.",
                "The treasury-guard", "🛡️",
                Category.THUNDER, "VAJRA",
                "Correct kind! Mortal blessings shatter before the King of Heaven's thunderbolt-kind.",
            ),
            Scene(
                "A barricade of overturned iron carts, chained and wedged, blocks the day's advance; arrows stick and die between the spars.",
                "The iron barricade", "🪵",
                Category.FIRE, "AGNEYASTRA",
                "Correct kind! Iron chained tight fears only fire. The fire-weapon heats the wedges loose and the way opens.",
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
            Scene(
                "Duhshasana rides the Pandava line, taunting the sons of Pandu with Draupadi's name.",
                "Duhshasana", "🖤",
                Category.BOW, "CELESTIAL_BOW",
                "Correct kind! Rage is spent best through the bow — shaft by shaft his laughter is driven back down his throat.",
            ),
            Scene(
                "Shalya's Madra horsemen sweep in a wide crescent, wheeling and shooting like the wind itself.",
                "The Madra horsemen", "🐂",
                Category.BOW, "SARANGA",
                "Correct kind! A crescent of riders is broken by disciplined volleys — met horse to arrow.",
            ),
            Scene(
                "The horn of your crescent formation bends under the combined weight of six Kaurava divisions.",
                "The six divisions", "⚔️",
                Category.BOW, "GANDIVA",
                "Correct kind! Formations are held by archery and nerve, not by heaven-splitting astras. The horn holds.",
            ),
            Scene(
                "Serpent-charmers of the Kaurava rear conjure glowing coils that bind your vanguard's arms mid-draw.",
                "The conjured coils", "🐍",
                Category.SERPENT, "NAGASTRA",
                "Correct kind! Serpent-kind answers serpent-kind — the coils dissolve into smoke.",
            ),
            Scene(
                "A sorcerer's cyclone shelters the Kaurava retreat, grinding dust and broken shields into a whirling wall.",
                "The sorcerer's cyclone", "🌪️",
                Category.WIND, "VAYAVASTRA",
                "Correct kind! Wind masters wind. Your gust unpicks the cyclone and the retreat becomes a rout.",
            ),
            Scene(
                "Flaming carts, oil-soaked and blazing, are rolled downhill into the Pandava elephant lines.",
                "The flaming carts", "🔥",
                Category.FIRE, "AGNEYASTRA",
                "Correct kind! Fire is spent against wood and oil — the fire-weapon scatters the carts before they reach the lines.",
            ),
            Scene(
                "Duryodhana's mace-guard forms a ring around the Kaurava great flag and dares the Pandavas to touch it.",
                "The mace-guard ring", "🔨",
                Category.THUNDER, "GADA",
                "Correct kind! Armoured mace-men are met with crushing force of the same kind — thunder answers thunder.",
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
            Scene(
                "Bhishma's fire-chariots, their floors heaped with burning coals, sweep along your front.",
                "The fire-chariots", "🛞",
                Category.WATER, "VARUNASTRA",
                "Correct kind! Fire answers only to water — the coals hiss into steam as Varuna's flood crosses their path.",
            ),
            Scene(
                "Ashwatthama's arrows trail a blinding smoke-powder; your front rank fires at shadows.",
                "The smoke-powder arrows", "💨",
                Category.WIND, "VAYAVASTRA",
                "Correct kind! Wind clears what eyes cannot — the powder is blown back into the shooters' faces.",
            ),
            Scene(
                "Drona's galloper volleys strike in perfect time, three flights where one was expected.",
                "Drona's gallopers", "🧘",
                Category.BOW, "SARANGA",
                "Correct kind! Timing is beaten by better timing — the bow answers the teacher.",
            ),
            Scene(
                "The Trigartas feint hard at your right wing, threatening to roll the whole line.",
                "The Trigarta feint", "🐎",
                Category.BOW, "CELESTIAL_BOW",
                "Correct kind! A feint dies under patient archery — the wing does not move a step.",
            ),
            Scene(
                "Kripa feeds the Kaurava reserves into the gap in three waves, each one timed to your reload.",
                "The three waves", "📜",
                Category.BOW, "GANDIVA",
                "Correct kind! Waves are broken by ceaseless archery — the gap holds.",
            ),
            Scene(
                "Envenomed barbs from the Naga auxiliaries whicker into your elephants' legs.",
                "The envenomed barbs", "🐍",
                Category.SERPENT, "NAGASTRA",
                "Correct kind! Serpent-venom is answered by the serpent-weapon's own kind.",
            ),
            Scene(
                "A white temple-elephant, armoured in celestial plate, leads the Kaurava right like a moving hill.",
                "The white armoured elephant", "🐘",
                Category.THUNDER, "VAJRA",
                "Correct kind! Celestial plate melts before the thunderbolt's kind — the hill is turned.",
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
            Scene(
                "Duryodhana hurls a wedge of his finest at the tip of the Pandava crescent, seeking to snap it like a green branch.",
                "The wedge of the finest", "👑",
                Category.BOW, "CELESTIAL_BOW",
                "Correct kind! The wedge is met and blunted by massed archery.",
            ),
            Scene(
                "Vikarna — the one Kaurava brother who spoke for Draupadi — holds the Kaurava left with grim, honest archery.",
                "Vikarna", "🤍",
                Category.BOW, "SARANGA",
                "Correct kind! The honest brother is met with honest archery, arrow for arrow, without cruelty.",
            ),
            Scene(
                "At noon Bhishma gathers the whole Kaurava line and drives at your centre like a monsoon surge.",
                "The monsoon surge", "👴",
                Category.BOW, "GANDIVA",
                "Correct kind! A surge is weathered by endless steady archery — the centre bends but does not break.",
            ),
            Scene(
                "Kaurava fire-priests chant in a ring and loose a dozen Agneyastras at once into your centre.",
                "The ring of fire-priests", "🔥",
                Category.WATER, "VARUNASTRA",
                "Correct kind! Many fires, one flood — Varuna's kind swallows them all.",
            ),
            Scene(
                "The dry reed-beds behind your camp are fired; the smoke rolls toward your sick-lines.",
                "The burning reed-beds", "🌾",
                Category.FIRE, "AGNEYASTRA",
                "Correct kind! The fire is beaten back with its own kind, and the reed-beds burn no further.",
            ),
            Scene(
                "From the Kaurava rear a volley of Nagastras comes hissing over the front lines.",
                "The Nagastra volley", "🐍",
                Category.SERPENT, "NAGASTRA",
                "Correct kind! Serpent is answered by serpent — hissing meets hissing and both fall to earth.",
            ),
            Scene(
                "Shalya's mace-bearers batter their way into your left wing, laughing under their breath.",
                "The mace-bearers", "🔨",
                Category.THUNDER, "GADA",
                "Correct kind! Mace is met with mace-kind; the laughter stops.",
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
            Scene(
                "Kritavarma's Yadava cavalry sweeps wide and falls on your baggage park.",
                "The Yadava cavalry", "🔵",
                Category.BOW, "SARANGA",
                "Correct kind! Raiding cavalry is run down by steady archery before the tents burn.",
            ),
            Scene(
                "Ashwatthama storms the Pandava centre, firing as fast as his string can return.",
                "Ashwatthama", "💎",
                Category.BOW, "CELESTIAL_BOW",
                "Correct kind! Fury is outshot by patience — the centre holds shaft for shaft.",
            ),
            Scene(
                "Duhshasana trots the length of your front, taunting each champion by name.",
                "Duhshasana", "🖤",
                Category.BOW, "GANDIVA",
                "Correct kind! Every taunt is answered with a shaft in the right place — and silence.",
            ),
            Scene(
                "At the river ford, Kaurava fire-priests set the water itself alight to bar your crossing.",
                "The burning ford", "🌊",
                Category.WATER, "VARUNASTRA",
                "Correct kind! Burning water is still fire — the flood-weapon quenches the ford.",
            ),
            Scene(
                "A maya-veil hides the Kaurava reserves massing behind the second line.",
                "The maya-veil", "🌫️",
                Category.WIND, "VAYAVASTRA",
                "Correct kind! Wind tears the veil — the reserves stand revealed and the volley is ready before they are.",
            ),
            Scene(
                "Bhagadatta's vanguard elephants, sheathed in celestial plate, shoulder into your pikes.",
                "The plate-sheathed elephants", "🐘",
                Category.THUNDER, "VAJRA",
                "Correct kind! Celestial plate is mortal before the thunderbolt's kind.",
            ),
            Scene(
                "Jayadratha's Sindhu spearmen cast their shaktis in timed flights, each aimed at a chariot's heart.",
                "The Sindhu spearmen", "🔱",
                Category.CERTAIN, "SHAKTI",
                "Correct kind! Certain death is answered by certain death — the appointed moment is kept.",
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
            Scene(
                "The Kamboja horse-archers circle your squares like wolves, shooting at the gallop.",
                "The Kamboja horse-archers", "🐺",
                Category.BOW, "CELESTIAL_BOW",
                "Correct kind! Wolves are met with a fence of arrows — none reaches the squares.",
            ),
            Scene(
                "Kripa, the old teacher, covers the Kaurava left with a rearguard volley that never hurries and never misses.",
                "Kripa's rearguard", "📜",
                Category.BOW, "SARANGA",
                "Correct kind! The teacher is answered with steadier patience still — the left gives ground but not the field.",
            ),
            Scene(
                "Duryodhana rallies his hundred brothers for one great push at the broken ground.",
                "The hundred brothers", "👑",
                Category.BOW, "GANDIVA",
                "Correct kind! The push is absorbed by flawless archery — victory without cruelty is the higher dharma.",
            ),
            Scene(
                "A ring of fire-priests calls the Agneyastra down upon your chariot column.",
                "The Agneyastra ring", "🔥",
                Category.FIRE, "AGNEYASTRA",
                "Correct kind! Fire is answered with fire — the two flames meet and die in the air.",
            ),
            Scene(
                "The fire-ring spreads toward the wounded lying in the dry grass.",
                "The spreading fire-ring", "🔥",
                Category.WATER, "VARUNASTRA",
                "Correct kind! Only water may be spent to save the helpless — Varuna's flood parts the ring.",
            ),
            Scene(
                "An illusory mist walks the field, showing enemies where friends stand.",
                "The illusory mist", "🌫️",
                Category.WIND, "VAYAVASTRA",
                "Correct kind! Wind scatters the mist and the field is true again.",
            ),
            Scene(
                "Duryodhana's mace-line guards the gate of the Kaurava formation, iron-shod and silent.",
                "The iron-shod mace-line", "🔨",
                Category.THUNDER, "GADA",
                "Correct kind! The gate is forced by crushing thunder-kind — mace answers mace.",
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
            Scene(
                "Supratika rampages through your left wing, emptying ranks with every swing of his trunk.",
                "Supratika's rampage", "🐘",
                Category.BOW, "CELESTIAL_BOW",
                "Correct kind! The rampage is checked by precise archery — measured, sparing the beast where dharma allows.",
            ),
            Scene(
                "Bhagadatta's Pragjyotisha archers volley from the howdahs as their elephants advance.",
                "The Pragjyotisha archers", "🐘",
                Category.BOW, "SARANGA",
                "Correct kind! Howdah-volleys are outshot by earth-bound archers with steadier footing.",
            ),
            Scene(
                "Jars of burning naphtha are hurled from the howdahs into your ranks.",
                "The burning naphtha", "🏺",
                Category.WATER, "VARUNASTRA",
                "Correct kind! Naphtha fears water alone — the flood-weapon drowns the jars mid-air.",
            ),
            Scene(
                "Supratika's trumpeting and the trample of ten thousand feet raise a dust-storm that blinds your archers.",
                "The dust-storm", "🌪️",
                Category.WIND, "VAYAVASTRA",
                "Correct kind! Wind masters dust — one great gust opens the sky again.",
            ),
            Scene(
                "The Pragjyotisha guard wears celestial plate, forged in Indra's own forges.",
                "The celestial plate-guard", "🛡️",
                Category.THUNDER, "VAJRA",
                "Correct kind! Indra's forges yield to Indra's thunderbolt — the plate splits like pith.",
            ),
            Scene(
                "The Kauravas fire the plain behind your lines to strand the army.",
                "The fired plain", "🔥",
                Category.FIRE, "AGNEYASTRA",
                "Correct kind! Fire is beaten with fire — a counter-burn clears a black road to safety.",
            ),
            Scene(
                "An old ally of Bhagadatta looses the Prasvastra, the never-failing missile, at your standard.",
                "The never-failing missile", "🎯",
                Category.CERTAIN, "PRASVASTRA",
                "Correct kind! A never-failing dart is met by the same certain kind — the appointed moment belongs to you.",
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
            Scene(
                "The grandsire's dawn volley strips the Pandava standards from their poles one after another.",
                "The dawn volley", "👴",
                Category.BOW, "CELESTIAL_BOW",
                "Correct kind! Every standard lost is answered by a shaft recovered — archery, and only archery.",
            ),
            Scene(
                "Drona's students volley in perfect time, a wall of arrows with no gap in it.",
                "The wall of arrows", "🧘",
                Category.BOW, "SARANGA",
                "Correct kind! A wall without gaps is worn down by archers who never tire of being precise.",
            ),
            Scene(
                "Duhshasana drives hard at Drupada's wing, seeking revenge for an old humiliation.",
                "Duhshasana", "🖤",
                Category.BOW, "GANDIVA",
                "Correct kind! The old quarrel is decided by better archery, nothing more.",
            ),
            Scene(
                "Fire-weapons rain on the camp-followers' quarter behind your lines.",
                "Fire on the camp-followers", "🔥",
                Category.WATER, "VARUNASTRA",
                "Correct kind! Where the helpless stand, only water may be spent — the flood-weapon shields them.",
            ),
            Scene(
                "A whirling dust-devil of maya follows your archers, stinging their eyes at each draw.",
                "The dust-devil of maya", "🌪️",
                Category.WIND, "VAYAVASTRA",
                "Correct kind! Maya is wind wearing armour — the wind-weapon takes the armour off.",
            ),
            Scene(
                "Naga venom-arrows arc deliberately into the wounded and the bearers.",
                "The venom-arrows", "🐍",
                Category.SERPENT, "NAGASTRA",
                "Correct kind! Serpent-venom is met by the serpent-weapon's kind, and the bearers are spared.",
            ),
            Scene(
                "A Kaurava champion casts the Shakti of certain death at the just king's chariot.",
                "The Shakti at the just king", "⚖️",
                Category.CERTAIN, "SHAKTI",
                "Correct kind! Dharma keeps its own appointments — a certain strike answers the certain one.",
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
            Scene(
                "The whole Kaurava host, seeing its grandsire sway, fights with the fury of sons defending a father.",
                "The furious host", "⚔️",
                Category.BOW, "CELESTIAL_BOW",
                "Correct kind! Fury is weathered by archery and tears together — the shafts fly, and no one exults.",
            ),
            Scene(
                "Ashwatthama, seeing his father's friend fall, fires a vengeance-volley that never seems to end.",
                "The vengeance-volley", "💎",
                Category.BOW, "SARANGA",
                "Correct kind! Grief is answered with respect and better archery — the volley ends.",
            ),
            Scene(
                "In despair the Kaurava rear releases its fire-weapons without order or aim.",
                "The unordered fire", "🔥",
                Category.WATER, "VARUNASTRA",
                "Correct kind! Undirected fire is drowned by one directed flood.",
            ),
            Scene(
                "Kripa covers the Kaurava retreat with drifts of smoke, saving what can be saved.",
                "The drifts of smoke", "🌫️",
                Category.WIND, "VAYAVASTRA",
                "Correct kind! The smoke is lifted by wind, and the retreat is watched, not butchered.",
            ),
            Scene(
                "Duryodhana's mace-guard charges to tear the grandsire's conquerors from the field.",
                "The mace-guard charge", "🔨",
                Category.THUNDER, "GADA",
                "Correct kind! Thunder-force meets thunder-force, and the charge breaks.",
            ),
            Scene(
                "In Bhishma's honor a champion looses the grandsire's own never-failing missile.",
                "The grandsire's missile", "🎯",
                Category.CERTAIN, "PRASVASTRA",
                "Correct kind! The never-failing dart is answered in kind — with respect, and without triumph.",
            ),
            Scene(
                "The Naga auxiliaries fight their last battle for the grandsire who loved them.",
                "The Nagas' last battle", "🐍",
                Category.SERPENT, "NAGASTRA",
                "Correct kind! Serpent meets serpent, and the last venom falls short.",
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
            Scene(
                "Karna enters the field at last, and his first volley beheads the Pandava banners at three hundred paces.",
                "Karna's first volley", "🅺",
                Category.BOW, "CELESTIAL_BOW",
                "Correct kind! The sun's son is met with the bow's whole grammar — volley for volley.",
            ),
            Scene(
                "Vrishasena, Karna's son, rides down your skirmish line with boyish, terrible joy.",
                "Vrishasena", "🐎",
                Category.BOW, "SARANGA",
                "Correct kind! The son is checked by the same patience that will one day meet the father.",
            ),
            Scene(
                "A second Samsaptaka wave, sworn to the same vow, comes singing to die.",
                "The singing second wave", "⚔️",
                Category.BOW, "GANDIVA",
                "Correct kind! Men sworn to die are given honest archery and an honest end.",
            ),
            Scene(
                "Karna's fire-arrows set the dry field burning between the two armies.",
                "The burning field between", "🔥",
                Category.WATER, "VARUNASTRA",
                "Correct kind! The burning field is drowned in Varuna's flood, and the battle lines meet again.",
            ),
            Scene(
                "Samsaptaka sorcerers conjure mirror-armies that charge from three sides at once.",
                "The mirror-armies", "👥",
                Category.WIND, "VAYAVASTRA",
                "Correct kind! Mirrors are blown away by wind — three charges become one.",
            ),
            Scene(
                "Armoured Samsaptaka elephants shoulder into your squares, sworn men on sworn beasts.",
                "The sworn elephants", "🐘",
                Category.THUNDER, "VAJRA",
                "Correct kind! Sworn armour splits before the thunderbolt's kind.",
            ),
            Scene(
                "Ashwasena, the young Naga whose mother Karna spared, fights beside the Samsaptakas for vengeance of his own.",
                "Ashwasena", "🐍",
                Category.SERPENT, "NAGASTRA",
                "Correct kind! Serpent answers serpent, and the debt is not yet paid.",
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
            Scene(
                "The Samsaptaka last stand forms among their own broken chariots, shields braced on shattered wheels.",
                "The last stand", "🛞",
                Category.BOW, "CELESTIAL_BOW",
                "Correct kind! A last stand is honored with clean archery — no astra, no humiliation.",
            ),
            Scene(
                "Karna, finding no Arjuna at the Samsaptaka corner, harries the Pandava left instead.",
                "Karna at the left", "🅺",
                Category.BOW, "SARANGA",
                "Correct kind! The left is held by archery until the vow is paid elsewhere.",
            ),
            Scene(
                "Susharma's lieutenants throw themselves into the breach in pairs, buying each other seconds.",
                "The bought seconds", "⚔️",
                Category.BOW, "GANDIVA",
                "Correct kind! Bought seconds are confiscated by precise archery, pair by pair.",
            ),
            Scene(
                "Burning wagons are rolled down the slope into your advancing ranks.",
                "The rolling burning wagons", "🔥",
                Category.FIRE, "AGNEYASTRA",
                "Correct kind! Fire stops fire — the wagons burn to ash before the line.",
            ),
            Scene(
                "Nagastras arc into the stream your army drinks from, and the water turns dark.",
                "The darkened stream", "💧",
                Category.WATER, "VARUNASTRA",
                "Correct kind! Venom yields to Varuna — the stream runs clean again.",
            ),
            Scene(
                "Samsaptaka mace-heroes ring Susharma and dare the bow to come closer.",
                "The mace-ring", "🔨",
                Category.THUNDER, "GADA",
                "Correct kind! The ring is broken by crushing thunder-kind.",
            ),
            Scene(
                "An appointed duelist steps from the ranks and casts his Shakti at your chariot.",
                "The appointed duelist", "🔱",
                Category.CERTAIN, "SHAKTI",
                "Correct kind! The appointment is kept by the same certain kind.",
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
            Scene(
                "Six akshauhinis stand between your chariot and Jayadratha, and the sun is already leaning west.",
                "The six armies", "⚔️",
                Category.BOW, "CELESTIAL_BOW",
                "Correct kind! The sun cannot be hurried, but archery can — layer after layer opens.",
            ),
            Scene(
                "Karna plants himself across your path, the Vijaya drawn, offering the duel you cannot afford.",
                "Karna across the path", "🅺",
                Category.BOW, "GANDIVA",
                "Correct kind! The duel is refused and the path is shot open — the vow is the only task.",
            ),
            Scene(
                "Duryodhana throws his own guard into your path, begging them to buy one hour.",
                "The guard that buys an hour", "👑",
                Category.BOW, "SARANGA",
                "Correct kind! One hour is not bought — the guard is shot aside with steady archery.",
            ),
            Scene(
                "Maya conceals Jayadratha's pavilion; the ground lies about where it stands.",
                "The hidden pavilion", "🌫️",
                Category.WIND, "VAYAVASTRA",
                "Correct kind! Wind strips the lie from the ground, and the pavilion shows true.",
            ),
            Scene(
                "The Kauravas fire the dry grass across your line of advance, a moving wall of flame.",
                "The wall of flame", "🔥",
                Category.FIRE, "AGNEYASTRA",
                "Correct kind! Fire is answered with fire — a burned corridor opens through the wall.",
            ),
            Scene(
                "The inner ring around Jayadratha wears Duryodhana's blessed plate.",
                "The blessed inner ring", "🛡️",
                Category.THUNDER, "VAJRA",
                "Correct kind! Blessed plate bows to the thunderbolt's kind.",
            ),
            Scene(
                "A guard casts the Shakti at your moving chariot, and the spear's shadow rides the wheel.",
                "The Shakti's shadow", "🔱",
                Category.CERTAIN, "SHAKTI",
                "Correct kind! Certain death is caught by the certain kind — the moment is yours, not his.",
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
            Scene(
                "The night battle is lit by burning torches; shapes charge out of the dark on both sides.",
                "The torchlit dark", "🕯️",
                Category.BOW, "CELESTIAL_BOW",
                "Correct kind! In the dark, only trained archery knows its own arrows — and they land.",
            ),
            Scene(
                "Duhshasana, guarding the road to Jayadratha, fights better than he ever has by torchlight.",
                "Duhshasana at the road", "🖤",
                Category.BOW, "SARANGA",
                "Correct kind! His best night's work is still met by better arrows.",
            ),
            Scene(
                "Nagastra venom glows green in the torchlight as it comes.",
                "The glowing venom", "💚",
                Category.WATER, "VARUNASTRA",
                "Correct kind! The glowing venom is drowned in Varuna's dark flood.",
            ),
            Scene(
                "Karna orders the dead fires raked into an ash-smoke that hangs like a curtain.",
                "The curtain of ash", "🌫️",
                Category.WIND, "VAYAVASTRA",
                "Correct kind! The curtain of ash is pulled down by the wind-weapon.",
            ),
            Scene(
                "Rakshasa fire-spirits clash in the woods, and the trees themselves begin to burn.",
                "The burning woods", "🌲",
                Category.FIRE, "AGNEYASTRA",
                "Correct kind! Burning woods are turned by a counter-burn, and the night battle goes on.",
            ),
            Scene(
                "Duryodhana's night-guard forms a mace-line at the ford, silent under the torches.",
                "The night mace-line", "🔨",
                Category.THUNDER, "GADA",
                "Correct kind! The ford is forced with crushing thunder-kind.",
            ),
            Scene(
                "A Kaurava duelist steps from the torchlight and casts his Shakti at the sound of your wheels.",
                "The duelist in the dark", "🔱",
                Category.CERTAIN, "SHAKTI",
                "Correct kind! Even blind, the certain kind keeps its appointment.",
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
            Scene(
                "Drona's chakravyuha turns like a burning wheel, grinding your centre inward.",
                "The burning wheel", "☸️",
                Category.BOW, "CELESTIAL_BOW",
                "Correct kind! The wheel is stopped at the spokes by relentless archery.",
            ),
            Scene(
                "Ashwatthama guards his father's flank, fighting like a man guarding his own heart.",
                "Ashwatthama at the flank", "💎",
                Category.BOW, "SARANGA",
                "Correct kind! The heart is reached only after the flank is shot open.",
            ),
            Scene(
                "The Kaurava priests send fire-astras low along the ground to scorch your advancing lines.",
                "The ground-fire astras", "🔥",
                Category.WATER, "VARUNASTRA",
                "Correct kind! Ground-fire is quenched by ground-water — the flood runs to meet it.",
            ),
            Scene(
                "Maya multiplies Drona a hundred times; a hundred teachers wheel on your squares.",
                "The hundred teachers", "👥",
                Category.WIND, "VAYAVASTRA",
                "Correct kind! A hundred teachers are one wind-gust away from being one old man.",
            ),
            Scene(
                "In fury Drona's rear-guard looses the Nagastra at Satyaki's hard-pressed division.",
                "The Nagastra at Satyaki", "🐍",
                Category.SERPENT, "NAGASTRA",
                "Correct kind! The serpent-weapon meets its own kind and both fall harmless.",
            ),
            Scene(
                "Duryodhana's mace-guard throws itself before the teacher, shields of men against arrows.",
                "The wall of men", "🔨",
                Category.THUNDER, "GADA",
                "Correct kind! The wall of men is broken by thunder-force of the same kind.",
            ),
            Scene(
                "A loyal champion looses the never-failing Prasvastra at Dhrishtadyumna, the fated slayer.",
                "The fated slayer", "🎯",
                Category.CERTAIN, "PRASVASTRA",
                "Correct kind! Fate's appointments are met with the same certain kind.",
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
            Scene(
                "Karna's morning volley strips the Pandava left wing to bare standards.",
                "The stripped wing", "🅺",
                Category.BOW, "CELESTIAL_BOW",
                "Correct kind! The wing is rebuilt behind a fence of arrows, volley by volley.",
            ),
            Scene(
                "Vrishasena, seventeen and glorious, challenges every Pandava champion within earshot.",
                "Vrishasena", "🐎",
                Category.BOW, "SARANGA",
                "Correct kind! The boy is met with respect and honest archery — he earns every wound he takes.",
            ),
            Scene(
                "Shalya taunts Karna from the box, and each taunt lands like an arrow on the archer's own timing.",
                "The taunting charioteer", "🐂",
                Category.BOW, "GANDIVA",
                "Correct kind! The taunt is answered on the field, not in the ear — arrows against a slowing bow.",
            ),
            Scene(
                "Karna's fire-arrows reach the dry granaries behind the Pandava camp.",
                "Fire at the granaries", "🌾",
                Category.WATER, "VARUNASTRA",
                "Correct kind! The granaries are drowned in Varuna's flood before one sack burns.",
            ),
            Scene(
                "A sorcerer's fog covers Karna's flanking ride toward the Pandava rear.",
                "The covering fog", "🌫️",
                Category.WIND, "VAYAVASTRA",
                "Correct kind! The fog is torn open, and the flanking ride is met in the open.",
            ),
            Scene(
                "The sixteenth day's guard wears armour blessed by every temple in Hastinapura.",
                "The blessed guard", "🛡️",
                Category.THUNDER, "VAJRA",
                "Correct kind! Every blessing yields to the thunderbolt's kind.",
            ),
            Scene(
                "Ashwasena looses the Nagastra from Karna's own chariot-box.",
                "Ashwasena's Nagastra", "🐍",
                Category.SERPENT, "NAGASTRA",
                "Correct kind! Serpent meets serpent, and the boy's vengeance is postponed again.",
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
            Scene(
                "Before the wheel sinks, Karna fires his last great volley — the sky is full of it.",
                "The sky full of arrows", "🅺",
                Category.BOW, "CELESTIAL_BOW",
                "Correct kind! The whole sky of arrows is answered by the whole grammar of the bow.",
            ),
            Scene(
                "The Kaurava right makes its last organized stand among the dead elephants.",
                "The last organized stand", "🐘",
                Category.BOW, "SARANGA",
                "Correct kind! Among the fallen beasts, archery alone decides — and decides cleanly.",
            ),
            Scene(
                "Vrishasena falls fighting, his father watching from across the field.",
                "The son falls fighting", "🐎",
                Category.BOW, "GANDIVA",
                "Correct kind! The boy is given the clean end of a warrior — the bow, not the astra.",
            ),
            Scene(
                "In despair Karna's rear-guard spends its fire-weapons at random.",
                "The random fire", "🔥",
                Category.WATER, "VARUNASTRA",
                "Correct kind! Random fire is gathered up by one directed flood.",
            ),
            Scene(
                "The burning field raises clouds of ash that sit on the archers' eyes.",
                "The clouds of ash", "🌫️",
                Category.WIND, "VAYAVASTRA",
                "Correct kind! Wind lifts the ash, and the duel is seen clearly to its end.",
            ),
            Scene(
                "Duryodhana's guard cuts its way toward Karna's sunken chariot.",
                "The rescue at the wheel-lines", "🔨",
                Category.THUNDER, "GADA",
                "Correct kind! The rescue is stopped by crushing thunder-kind at the wheel-lines.",
            ),
            Scene(
                "Ashwasena spends his final Nagastra, screaming his mother's name.",
                "The final Nagastra", "🐍",
                Category.SERPENT, "NAGASTRA",
                "Correct kind! The last venom is answered by the serpent-weapon's kind — and the account closes.",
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
            Scene(
                "Shalya, king of Madra, takes command of the last Kaurava host and fights it like a man burying his own honor.",
                "Shalya", "🐂",
                Category.BOW, "SARANGA",
                "Correct kind! The Madra king is met with honest archery, and falls with honor — as he wished.",
            ),
            Scene(
                "The last Naga allies of the Kauravas strike in the dusk and are gone.",
                "The dusk-strikers", "🐍",
                Category.SERPENT, "NAGASTRA",
                "Correct kind! Serpent answers serpent even in the dark.",
            ),
            Scene(
                "Stragglers fire the abandoned camps to cover their flight.",
                "The covering fire", "🔥",
                Category.FIRE, "AGNEYASTRA",
                "Correct kind! The covering fire is answered with a counter-burn, and the road out is watched.",
            ),
            Scene(
                "The Kaurava rear dips its last arrows in venom as dusk comes down.",
                "The last venom", "💧",
                Category.WATER, "VARUNASTRA",
                "Correct kind! The last venom drowns in Varuna's last flood.",
            ),
            Scene(
                "Shakuni, the dice-player who began it all, tries to slip away as the field burns.",
                "Shakuni", "🎲",
                Category.CERTAIN, "SHAKTI",
                "Correct kind! The gambler who threw the dice of war is ended by a certain strike — no second throw.",
            ),
            Scene(
                "Duryodhana hides in the enchanted lake, its surface woven with maya, waiting for night.",
                "The enchanted lake", "🌊",
                Category.WIND, "VAYAVASTRA",
                "Correct kind! Wind parts the woven water-lie, and the last Kaurava is found.",
            ),
            Scene(
                "Duryodhana rises from the lake at last and demands the mace-duel — man to man, no astras, no arrows.",
                "Duryodhana's mace-duel", "🔨",
                Category.THUNDER, "GADA",
                "Correct kind! The last duel of the war is fought with crushing force alone — mace against mace, as Bhima vowed.",
            ),
        )),
    )
}

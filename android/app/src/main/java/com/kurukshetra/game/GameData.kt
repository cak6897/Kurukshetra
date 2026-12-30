package com.kurukshetra.game

/**
 * The complete knowledge base of the game: Arjuna's arsenal and the 18 days
 * of the Kurukshetra war, structured as knowledge encounters.
 *
 * Design notes:
 *  - Every scene presents a situation and four weapon choices; exactly one
 *    is historically/lore-correct.
 *  - Correct answer: +1000 points, and the weapon is (re-)added to the
 *    arsenal. Wrong answer: 0 points and the weapon is LOST from the
 *    arsenal; the player is prompted to restart the day or continue
 *    without it. If the arsenal is ever empty, Arjuna falls to the very
 *    next first strike.
 */

enum class WeaponId {
    GANDIVA, AGNEYASTRA, VARUNASTRA, VAYAVASTRA, PASHUPATASTRA,
    BRAHMASTRA, BRAHMASHIRSHA, ANJALIKA, NAGASTRA, VAJRA
}

data class Weapon(val id: WeaponId, val name: String, val symbol: String, val blurb: String)

data class Scene(
    val narration: String,
    val opponent: String,
    val opponentSymbol: String,
    val options: List<WeaponId>,
    val answer: WeaponId,
    val lore: String, // shown when the player answers correctly
)

data class Day(
    val day: Int,
    val title: String,
    val scenes: List<Scene>,
)

object Arsenal {
    val ALL = listOf(
        Weapon(WeaponId.GANDIVA, "Gandiva & Celestial Arrows", "🏹",
            "The twin quivers that never empty, drawn on the Gandiva bow. Arjuna's everyday answer — swift, precise, and never forbidden."),
        Weapon(WeaponId.AGNEYASTRA, "Agneyastra (Fire)", "🔥",
            "Agni's fire-weapon. Burns barricades, forests, and formations — but is fed by other fire."),
        Weapon(WeaponId.VARUNASTRA, "Varunastra (Water)", "🌊",
            "Varuna's flood. The counter to every fire-weapon, and the quench for serpent venom."),
        Weapon(WeaponId.VAYAVASTRA, "Vayavastra (Wind)", "🌪️",
            "The wind-weapon. Scatters illusions, fog, smoke, and loose formations."),
        Weapon(WeaponId.PASHUPATASTRA, "Pashupatastra", "🕉️",
            "Shiva's personal weapon, granted to Arjuna after his penance. Supreme among destructive astras — to be used only against an equal, never in anger against elders."),
        Weapon(WeaponId.BRAHMASTRA, "Brahmastra", "✴️",
            "Brahma's weapon of absolute destruction. Answers only another Brahmastra."),
        Weapon(WeaponId.BRAHMASHIRSHA, "Brahmashirsha Astra", "💫",
            "The four-headed crown of Brahma's weapons, capable of ending creation itself. Invoked only against an equal invocation."),
        Weapon(WeaponId.ANJALIKA, "Anjalika Astra", "⚡",
            "Indra's certain-strike astra. It never misses its appointed target."),
        Weapon(WeaponId.NAGASTRA, "Nagastra", "🐍",
            "The serpent-weapon. Carries the fury of the Nagas — and pierces serpent-scale armour that turns ordinary arrows."),
        Weapon(WeaponId.VAJRA, "Vajra (Thunderbolt)", "🪓",
            "Indra's thunderbolt, wielded by his son. Shatters any armour forged or blessed by mortals."),
    )

    private val byId = ALL.associateBy { it.id }
    fun of(id: WeaponId): Weapon = byId.getValue(id)
}

object GameData {

    val days: List<Day> = listOf(

        Day(1, "The Oath of War", listOf(
            Scene(
                "The conches sound across Kurukshetra. Arjuna's Gandiva is drawn — but across the field stands Bhishma, the grandsire who raised him. A weapon of mass destruction here would be adharma against an elder.",
                "Bhishma", "👴",
                listOf(WeaponId.PASHUPATASTRA, WeaponId.GANDIVA, WeaponId.BRAHMASTRA, WeaponId.ANJALIKA),
                WeaponId.GANDIVA,
                "Correct! Against elders and kin, celestial mass-destruction weapons are forbidden by dharma. Arjuna fights Bhishma with skill at ordinary archery — and Bhishma, loving him, does not press to kill.",
            ),
            Scene(
                "Mid-battle, Arjuna drops his bow: \"How can I kill my own kin for a kingdom?\" Krishna teaches him the Gita — and Arjuna must rise again.",
                "His own despair", "💭",
                listOf(WeaponId.GANDIVA, WeaponId.AGNEYASTRA, WeaponId.VARUNASTRA, WeaponId.VAJRA),
                WeaponId.GANDIVA,
                "Correct! \"Nishkama karma\" — fight without attachment to the fruit. Arjuna strings the Gandiva once more, and the war truly begins.",
            ),
        )),

        Day(2, "The White Chariot Rages", listOf(
            Scene(
                "Day two. Arjuna's white horses carve through the Kaurava vyuha. Bhishma arrayed like Mount Meru bars the way once more.",
                "Bhishma", "👴",
                listOf(WeaponId.GANDIVA, WeaponId.NAGASTRA, WeaponId.BRAHMASTRA, WeaponId.ANJALIKA),
                WeaponId.GANDIVA,
                "Correct! Again and again Arjuna duels Bhishma with pure archery — the duel of grandson and grandsire, fought with love on both sides.",
            ),
            Scene(
                "Bhishma signals, and a hundred Kaurava archers loose a volley of Agneyastras — fire-weapons streaming toward the white chariot.",
                "Bhishma's fire-volley", "🔥",
                listOf(WeaponId.AGNEYASTRA, WeaponId.VAYAVASTRA, WeaponId.VARUNASTRA, WeaponId.GANDIVA),
                WeaponId.VARUNASTRA,
                "Correct! Fire answers only to water. Arjuna releases Varunastra, and a celestial flood swallows the flames whole. (Vayavastra would only have fanned the fire!)",
            ),
        )),

        Day(3, "Krishna Breaks His Oath", listOf(
            Scene(
                "In the crescent formation, Arjuna and Bhishma meet for the third day running. The grandsire's arrows fall like monsoon rain.",
                "Bhishma", "👴",
                listOf(WeaponId.GANDIVA, WeaponId.VAJRA, WeaponId.BRAHMASHIRSHA, WeaponId.NAGASTRA),
                WeaponId.GANDIVA,
                "Correct! The old warrior cannot be beaten by greater weapons — only out-fought. Arjuna meets him shaft for shaft.",
            ),
            Scene(
                "Enraged that Arjuna is not pressing the attack, Krishna — sworn not to take up arms — leaps from the chariot, Sudarshana in hand, and charges Bhishma.",
                "Krishna's vow", "🪀",
                listOf(WeaponId.ANJALIKA, WeaponId.GANDIVA, WeaponId.PASHUPATASTRA, WeaponId.BRAHMASTRA),
                WeaponId.GANDIVA,
                "Correct! Arjuna leaps after Him, catches his charioteer, and vows to make Krishna's oath true by himself destroying the Kauravas. No weapon of heaven is needed — only the Gandiva, drawn harder.",
            ),
        )),

        Day(4, "The Iron Guard", listOf(
            Scene(
                "The Kaurava elephant corps — two thousand strong — thunders at the Pandava left wing. Bhima is buffeted in the crush.",
                "The elephant corps", "🐘",
                listOf(WeaponId.VARUNASTRA, WeaponId.GANDIVA, WeaponId.BRAHMASTRA, WeaponId.ANJALIKA),
                WeaponId.GANDIVA,
                "Correct! Arjuna's arrows dance across the field — tendons cut, howdahs emptied — and the corps turns back on itself. No astra needed against beasts and their riders.",
            ),
            Scene(
                "Duryodhana's personal guard charges: princes clad in armour blessed with the strength of the treasury's gold — blades glance off as if from stone.",
                "Duryodhana's guard", "🛡️",
                listOf(WeaponId.GANDIVA, WeaponId.VAJRA, WeaponId.VAYAVASTRA, WeaponId.NAGASTRA),
                WeaponId.VAJRA,
                "Correct! Mortal blessings bow to the King of Heaven. The Vajra — Indra's thunderbolt, in his son Arjuna's hand — shatters the blessed armour like clay pots.",
            ),
        )),

        Day(5, "The Venomous Fog", listOf(
            Scene(
                "Trigarta horse-archers wheel around the Pandava flanks, loosing from the saddle. Nakula and Sahadeva are hard pressed.",
                "Trigarta horse-archers", "🐎",
                listOf(WeaponId.GANDIVA, WeaponId.BRAHMASTRA, WeaponId.AGNEYASTRA, WeaponId.ANJALIKA),
                WeaponId.GANDIVA,
                "Correct! Speed answers speed. Arjuna rides the line, his arrows meeting each rider before his own can nock.",
            ),
            Scene(
                "Duryodhana's sorcerers release a creeping venomous fog over the Pandava ranks; men cough and their grip fails. It cannot be cut by arrows.",
                "The sorcerers' miasma", "🌫️",
                listOf(WeaponId.VARUNASTRA, WeaponId.GANDIVA, WeaponId.VAYAVASTRA, WeaponId.AGNEYASTRA),
                WeaponId.VAYAVASTRA,
                "Correct! Only wind carries away a fog. Vayavastra sweeps the miasma off the field in a single great gust.",
            ),
        )),

        Day(6, "Supratika Rampages", listOf(
            Scene(
                "Bhishma again organizes the Kaurava line into a mountain of shields. Arjuna must breach it to reach the day's foes.",
                "Bhishma", "👴",
                listOf(WeaponId.GANDIVA, WeaponId.PASHUPATASTRA, WeaponId.BRAHMASTRA, WeaponId.NAGASTRA),
                WeaponId.GANDIVA,
                "Correct! Formations fall to archery and wit, not to sky-splitting astras. The Gandiva sings, and the line opens.",
            ),
            Scene(
                "Supratika, the mightiest war-elephant alive, tramples Bhima's chariot flat. Bhima is on foot, laughing, but outnumbered.",
                "Supratika", "🐘",
                listOf(WeaponId.GANDIVA, WeaponId.VAYAVASTRA, WeaponId.VARUNASTRA, WeaponId.BRAHMASHIRSHA),
                WeaponId.GANDIVA,
                "Correct! Arjuna's arrows turn the elephant — precise, measured, sparing the beast where he can. (Bhagadatta's day of reckoning is coming.)",
            ),
        )),

        Day(7, "Serpent-Scale Armour", listOf(
            Scene(
                "The hundred Kaurava princes charge together, resplendent in armour polished by Duryodhana's gold — but armour alone cannot stop Arjuna. Behind them, Ashwatthama rallies the line.",
                "The Kaurava princes", "👑",
                listOf(WeaponId.GANDIVA, WeaponId.VARUNASTRA, WeaponId.VAJRA, WeaponId.AGNEYASTRA),
                WeaponId.GANDIVA,
                "Correct! The princes fall to flawless archery. Arjuna spares what he may — his vow binds him only to the war, not to cruelty.",
            ),
            Scene(
                "A champion of the vanguard stands in serpent-scale armour that turns every arrow aside — the scales flex and swallow each shaft. The Naga smiths forged it.",
                "The serpent-armoured champion", "🐍",
                listOf(WeaponId.NAGASTRA, WeaponId.GANDIVA, WeaponId.VAJRA, WeaponId.VAYAVASTRA),
                WeaponId.NAGASTRA,
                "Correct! Serpent answers serpent. The Nagastra slides between the scales that laugh at ordinary arrows, and the champion falls.",
            ),
        )),

        Day(8, "Bhagadatta the Mountain", listOf(
            Scene(
                "Bhagadatta, lord of Pragjyotisha, rides Supratika — an elephant vast as a hill, armoured in celestial plate. He was Indra's friend, and he fights for Duryodhana.",
                "Bhagadatta on Supratika", "🐘",
                listOf(WeaponId.GANDIVA, WeaponId.BRAHMASTRA, WeaponId.VARUNASTRA, WeaponId.ANJALIKA),
                WeaponId.GANDIVA,
                "Correct! Arjuna's arrows find the one seam in the celestial plate — the brow-band. Supratika crashes; Bhagadatta, old and magnificent, is released from the war with honour.",
            ),
            Scene(
                "Even falling, Bhagadatta hurls the Vaishnavastra — Vishnu's own discus-boon — straight at Arjuna's head. It cannot be dodged.",
                "The Vaishnastra", "💠",
                listOf(WeaponId.GANDIVA, WeaponId.PASHUPATASTRA, WeaponId.VAYAVASTRA, WeaponId.AGNEYASTRA),
                WeaponId.GANDIVA,
                "Correct! A master-archer's answer: a single crescent arrow, perfectly timed, splits the oncoming astra mid-air. (In the epic it is Krishna who takes it on his chest — His play, He says.)",
            ),
        )),

        Day(9, "The Grandsire's Last Effort", listOf(
            Scene(
                "Bhishma, knowing his time nears, fights with the fury of his youth. Half the Pandava army recoils before him.",
                "Bhishma", "👴",
                listOf(WeaponId.GANDIVA, WeaponId.BRAHMASTRA, WeaponId.NAGASTRA, WeaponId.VAJRA),
                WeaponId.GANDIVA,
                "Correct! The grandsire cannot be answered with anything but respect and skill. Arjuna holds the line, arrow after arrow.",
            ),
            Scene(
                "Again Krishna's heart burns — Bhishma rains destruction on Arjuna, and the Lord rises with the Sudarshana for the second time.",
                "Krishna's wrath", "🪀",
                listOf(WeaponId.BRAHMASTRA, WeaponId.GANDIVA, WeaponId.ANJALIKA, WeaponId.VARUNASTRA),
                WeaponId.GANDIVA,
                "Correct! Arjuna seizes Krishna — thrice he has sworn, thrice been carried away by love of His friend. He begs: \"Let me win this war, or win it for me — but stay in the chariot.\"",
            ),
        )),

        Day(10, "The Fall of Bhishma", listOf(
            Scene(
                "The plan is set: Bhishma will not raise a weapon against Shikhandi. Arjuna must shoot the grandsire from behind Shikhandi's shield. His bow-hand trembles.",
                "Bhishma, behind Shikhandi", "🛡️",
                listOf(WeaponId.GANDIVA, WeaponId.BRAHMASTRA, WeaponId.PASHUPATASTRA, WeaponId.ANJALIKA),
                WeaponId.GANDIVA,
                "Correct! There is no astra for this — only the hardest arrow of Arjuna's life, shot through his own tears, with Shikhandi before him as dharma's permission.",
            ),
            Scene(
                "Bhishma lies on the bed of arrows, head unsupported, waiting for Uttarayana. He gestures: his head hangs awkward. What weapon serves now?",
                "The pillow-arrow", "🏹",
                listOf(WeaponId.VARUNASTRA, WeaponId.GANDIVA, WeaponId.NAGASTRA, WeaponId.VAYAVASTRA),
                WeaponId.GANDIVA,
                "Correct! Arjuna shoots three arrows beneath the grandsire's head — a pillow of arrows. Even in the killing of him, the grandson serves him. Bhishma smiles.",
            ),
        )),

        Day(11, "The Samsaptaka Challenge", listOf(
            Scene(
                "With Bhishma fallen, Karna enters the war. But first the Trigarta king Susharma binds Arjuna with a vow: \"We die, or you do.\" The Samsaptakas drag him to a far corner of the field.",
                "Susharma & the Samsaptakas", "⚔️",
                listOf(WeaponId.GANDIVA, WeaponId.BRAHMASTRA, WeaponId.ANJALIKA, WeaponId.PASHUPATASTRA),
                WeaponId.GANDIVA,
                "Correct! A vow-bound army is broken by endless skill, not by world-ending astras. Arjuna accepts the challenge — as he is bound to — and the Gandiva answers.",
            ),
            Scene(
                "The Samsaptaka rear-guard walls itself behind a great barricade of fresh logs and river reeds, loosing through the gaps. Arrows embed and die in the wet wood.",
                "The barricade", "🪵",
                listOf(WeaponId.VARUNASTRA, WeaponId.GANDIVA, WeaponId.AGNEYASTRA, WeaponId.VAJRA),
                WeaponId.AGNEYASTRA,
                "Correct! Wet wood fears only fire. The Agneyastra turns the barricade into a pyre, and the rear-guard flees the flames.",
            ),
        )),

        Day(12, "The Thousand Susharmas", listOf(
            Scene(
                "Susharma's sorcerers weave maya: a thousand identical Susharmas charge at once, and Arjuna's arrows pass through phantom after phantom.",
                "The thousand illusions", "👥",
                listOf(WeaponId.GANDIVA, WeaponId.VAYAVASTRA, WeaponId.AGNEYASTRA, WeaponId.BRAHMASTRA),
                WeaponId.VAYAVASTRA,
                "Correct! Illusion is smoke wearing armour. One great gust of Vayavastra and the thousand dissolve into one man, coughing and real.",
            ),
            Scene(
                "The illusions spent, Susharma stands alone, wounded a hundred times, still smiling. \"Come, Dhananjaya,\" he says. \"Keep your vow with honour.\"",
                "Susharma", "⚔️",
                listOf(WeaponId.GANDIVA, WeaponId.NAGASTRA, WeaponId.VARUNASTRA, WeaponId.VAJRA),
                WeaponId.GANDIVA,
                "Correct! A brave enemy is given a clean end: the Gandiva, face to face. Susharma falls, and the Samsaptaka vow dies with him.",
            ),
        )),

        Day(13, "The Thirteenth Sunset", listOf(
            Scene(
                "The sun climbs toward its setting. Jayadratha — whose machinations cost Abhimanyu his life — is walled inside an iron phalanx. Arjuna has sworn: Jayadratha dies before sunset, or Arjuna enters the fire.",
                "Jayadratha's phalanx", "🔒",
                listOf(WeaponId.GANDIVA, WeaponId.BRAHMASTRA, WeaponId.PASHUPATASTRA, WeaponId.AGNEYASTRA),
                WeaponId.GANDIVA,
                "Correct! No astra can out-promise the sun. Arjuna carve-charges through fourteen layers of steel with pure archery, Krishna steering the chariot like the wind itself.",
            ),
            Scene(
                "Karna seizes his chance and fires the Nagastra — the serpent-arrow of Ashwasena's clan — venom hissing as it streaks in.",
                "The Nagastra", "🐍",
                listOf(WeaponId.AGNEYASTRA, WeaponId.VARUNASTRA, WeaponId.VAYAVASTRA, WeaponId.NAGASTRA),
                WeaponId.VARUNASTRA,
                "Correct! Serpent-venom drowns only in Varuna's waters. The flood-weapon swallows the Nagastra whole.",
            ),
        )),

        Day(14, "Night of the Moon", listOf(
            Scene(
                "Ghatotkacha, the rakshasa son, breaks the Kaurava night-battle — until Karna spends the Vasavi Shakti, Indra's one-shot weapon, to fell him. The Pandavas wail. Arjuna's jaw sets.",
                "Karna's Vasavi Shakti", "💀",
                listOf(WeaponId.BRAHMASTRA, WeaponId.GANDIVA, WeaponId.PASHUPATASTRA, WeaponId.ANJALIKA),
                WeaponId.GANDIVA,
                "Correct! Knowledge is a weapon too: the Vasavi Shakti can be used only ONCE, and it is spent. \"Karna has already aimed it at the wrong son,\" Krishna says. \"Now he is a mortal at last.\" Arjuna grieves — and keeps his Gandiva ready.",
            ),
            Scene(
                "The second sunset races down. Jayadratha is found at last behind a wall of spears and overturned iron carts, sixty thousand guards around him.",
                "Jayadratha", "👤",
                listOf(WeaponId.GANDIVA, WeaponId.VARUNASTRA, WeaponId.BRAHMASHIRSHA, WeaponId.NAGASTRA),
                WeaponId.GANDIVA,
                "Correct! Krishna covers the sun with His maya — and in the false dusk the guards relax their wall. The light returns: \"The sun is not yet set, Arjuna!\" One arrow through the phalanx's eye-of-the-needle — Jayadratha falls before the true sunset. The vow stands.",
            ),
        )),

        Day(15, "The Teacher's Fall", listOf(
            Scene(
                "Drona, commander now, fights like a god and fires the Brahmastra at Arjuna himself. The sky splits with its coming.",
                "Drona", "🧘",
                listOf(WeaponId.BRAHMASTRA, WeaponId.GANDIVA, WeaponId.VAYAVASTRA, WeaponId.AGNEYASTRA),
                WeaponId.BRAHMASTRA,
                "Correct! A Brahmastra answers only a Brahmastra — never less. Arjuna, taught by the same teacher, releases his own, and the two annihilations cancel in a blaze that blinds both armies.",
            ),
            Scene(
                "Drona cannot be killed while he holds his weapons high. Krishna asks Arjuna to say the words: \"Ashwatthama is dead.\" Arjuna hesitates — his tongue will not lie to his teacher.",
                "Drona's invincibility", "🧘",
                listOf(WeaponId.GANDIVA, WeaponId.BRAHMASHIRSHA, WeaponId.ANJALIKA, WeaponId.NAGASTRA),
                WeaponId.GANDIVA,
                "Correct! Arjuna speaks the truth with a heavy heart: \"Ashwatthama is dead — the elephant, I mean.\" It is Yudhishthira's half-truth that breaks Drona's focus, and Dhrishtadyumna ends the teacher. Arjuna's weapons stay honest.",
            ),
        )),

        Day(16, "Karna the Commander", listOf(
            Scene(
                "Karna leads the Kaurava army on the sixteenth day. He comes at Arjuna wreathed in the Bhargavastra — the weapon of his teacher Parashurama, wielder of Shiva's own arts.",
                "Karna's Bhargavastra", "🔅",
                listOf(WeaponId.BRAHMASTRA, WeaponId.PASHUPATASTRA, WeaponId.VARUNASTRA, WeaponId.ANJALIKA),
                WeaponId.PASHUPATASTRA,
                "Correct! Parashurama's weapon bows to his teacher's Teacher. The Pashupatastra — Shiva's own, won by Arjuna's tapasya in the Himalaya — is the only answer to a weapon of Bhargava's line, and this is the equal it was reserved for.",
            ),
            Scene(
                "The duel rages through the afternoon. Karna glances at the lowering sun — his charioteer Shalya taunts, his bow-arm slows a breath.",
                "Karna", "🅚",
                listOf(WeaponId.GANDIVA, WeaponId.BRAHMASTRA, WeaponId.NAGASTRA, WeaponId.VAJRA),
                WeaponId.GANDIVA,
                "Correct! Arjuna presses the advantage with pure archery — the duel is carried to the dusk, to be finished tomorrow. Karna lives this day only because the sun does.",
            ),
        )),

        Day(17, "The Anjalika", listOf(
            Scene(
                "The seventeenth day. Karna's chariot wheel sinks into the blood-soaked earth. He begs Arjuna: wait, as dharma demands. Krishna's voice is iron: \"Where was dharma when Draupadi was dragged?\"",
                "Karna, wheelless", "🅚",
                listOf(WeaponId.GANDIVA, WeaponId.PASHUPATASTRA, WeaponId.BRAHMASTRA, WeaponId.VARUNASTRA),
                WeaponId.GANDIVA,
                "Correct! Arjuna hesitates — but the moment is not yet. Karna rises from the sunken chariot, straining at the wheel, his hands full of earth and fate. The bow is still the answer: hold him exactly where he is.",
            ),
            Scene(
                "NOW. Karna, still lifting the wheel, is motionless but a heartbeat. Krishna's command cuts the air. Arjuna's hand goes to the one astra that never misses.",
                "The appointed moment", "⚡",
                listOf(WeaponId.ANJALIKA, WeaponId.BRAHMASTRA, WeaponId.PASHUPATASTRA, WeaponId.NAGASTRA),
                WeaponId.ANJALIKA,
                "Correct! The Anjalika Astra — Indra's certain strike — leaves the Gandiva like a falling star. Karna, the sun's own son, falls at sunset. The war's longest shadow ends.",
            ),
        )),

        Day(18, "The Last Day and the Night of Fire", listOf(
            Scene(
                "The eighteenth morning. What remains of the Kaurava host breaks and scatters like leaves. Duryodhana flees the field toward the lake. The remaining formations must be swept.",
                "The broken host", "🍂",
                listOf(WeaponId.GANDIVA, WeaponId.BRAHMASTRA, WeaponId.PASHUPATASTRA, WeaponId.ANJALIKA),
                WeaponId.GANDIVA,
                "Correct! A broken army is scattered, not annihilated. Arjuna's arrows harry the fleeing columns, and the Pandavas claim the field. Eighteen days. The Gandiva never once failed him.",
            ),
            Scene(
                "That night, Ashwatthama — burning with grief for his fallen father — releases the Brahmastra at the surviving Pandavas. The sky itself screams as it comes.",
                "Ashwatthama's Brahmastra", "☄️",
                listOf(WeaponId.AGNEYASTRA, WeaponId.BRAHMASTRA, WeaponId.PASHUPATASTRA, WeaponId.VARUNASTRA),
                WeaponId.BRAHMASTRA,
                "Correct! Only its equal can meet it. Arjuna, roused by Vyasa, releases his own Brahmastra — and the twin cataclysms hang in the air, held apart by the will of the sages.",
            ),
            Scene(
                "\"Withdraw it!\" Vyasa commands. But Ashwatthama, mad with loss, instead readies the BRAHMASHIRSHA — the astra that ends worlds — aiming it at the womb of Uttara, the last hope of the Pandava line.",
                "The Brahmashirsha", "💫",
                listOf(WeaponId.BRAHMASTRA, WeaponId.BRAHMASHIRSHA, WeaponId.PASHUPATASTRA, WeaponId.ANJALIKA),
                WeaponId.BRAHMASHIRSHA,
                "Correct! Only its own crown can counter it — Arjuna readies the Brahmashirsha to meet it. Vyasa stands between the two heroes and commands both astras to withdraw. Parikshit lives. The war is over. Jaya has become Vijaya.",
            ),
        )),
    )
}

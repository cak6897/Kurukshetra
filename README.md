# Kurukshetra — The 18-Day War

A single-player knowledge game for Android: you command any of **25 main
warriors** of the Pandava and Kaurava armies and fight the entire Mahabharata
war, one level per day, all 18 days of Kurukshetra.

## Rules (as implemented in `GameEngine.kt`)

- At login the **Hall of Fame** is shown once: the **top 5 warriors by points**
  (still playing or fallen), kept on the device.
- You **choose any of 25 commanders** (Arjuna, Bhishma, Karna, Drona, Bhima,
  Ghatotkacha, …). Each commander has their **own weapon list** covering all
  eight tactical categories (bows, fire, water, wind, serpent, thunder,
  certain-strike, supreme astra).
- Each scene shows the situation, **your commander vs the opponent's name**,
  and requires a **kind of weapon** (the tactical answer).
- **Weapon options are never shown.** Your remaining arsenal is dealt as
  **face-down cards**; you flip one — a **random draw** from your character's
  weapon list. Only after the flip do you learn what you drew.
- **Right kind of weapon:** +1000 points, and the weapon is (re-)added to the
  arsenal.
- **Wrong draw:** 0 points and the weapon is **removed**. You're prompted to
  **restart the day** or **continue without it**.
- **A commander never dies from a first strike** — unless every weapon has
  been lost through wrong draws, in which case the wrong draw is fatal.
- **Points are lifetime points**: they carry across days and commanders until
  either (a) you complete all 18 days alive — the score enters the Hall of
  Fame and resets to zero for a fresh run — or (b) you **die on any day**, in
  which case the points are recorded once in the Hall of Fame and
  **automatically reset to zero**.
- **Every day now holds 24 encounters — 18 × 24 = 432 scenes**; 1000 points
  each; **432,000 maximum**. There is no per-day cap: a player keeps fighting
  the day's events, accumulating points, until they are killed (the arsenal
  runs empty) or survive beyond the 18th day.

### Scenes per day

| Day | 1 | 2 | 3 | 4 | 5 | 6 | 7 | 8 | 9 | 10 | 11 | 12 | 13 | 14 | 15 | 16 | 17 | 18 |
|-----|---|---|---|---|---|---|---|---|---|----|----|----|----|----|----|----|----|----|
| Scenes | 24 | 24 | 24 | 24 | 24 | 24 | 24 | 24 | 24 | 24 | 24 | 24 | 24 | 24 | 24 | 24 | 24 | 24 |

### Every commander's fate (fixed by the epic)

A player may fight only up to their commander's fate day; on that day the run
ends with the commander's historical end (opponents decided by the day of the
war), the score is sung once in the Hall of Fame, and the points reset.

| Commander | Fights | Highest possible score |
|---|---|---|
| Arjuna, Yudhishthira, Bhima, Nakula, Sahadeva, Satyaki, Yuyutsu, Ashwatthama, Kripa, Kritavarma | Days 1–18 | **432,000** |
| Duryodhana, Vikarna, Shalya, Dhrishtadyumna, Shikhandi | Days 1–18 (fall at its end) | **432,000** |
| Karna, Duhshasana | Days 1–17 | 408,000 |
| Drona, Drupada, Virata | Days 1–15 | 360,000 |
| Ghatotkacha, Jayadratha | Days 1–14 | 336,000 |
| Abhimanyu | Days 1–13 | 312,000 |
| Bhishma | Days 1–10 (felled behind Shikhandi's shield) | 240,000 |
| Bhagadatta | Days 1–8 | 192,000 |

### Duration (Arjuna, maximum run)

432 encounters at roughly 45–60 seconds each (read the situation, flip a
face-down card, read the reveal) ≈ **6 hours of play**, naturally split across
18 war-day sittings of ≈ 20 minutes each.

## Revenue: weekly subscription (₹29/week)

- Day 1 is free; Days 2–18 require an active subscription.
- Product ID: `kurukshetra_weekly_29` — **Subscription, auto-renewing,
  weekly base plan, ₹29**. Create it in Play Console → Monetize → Products →
  Subscriptions before releasing.
- Purchases are acknowledged and re-verified on every app resume
  (`BillingManager.checkEntitlement()`); entitlement is authoritative from
  Google Play, with a cached flag for offline starts.

## AI-generated scene images

All **432 scenes** now ship with dedicated AI-generated oil-painting art
(one 1024×768 JPEG per scene, ~54–150 KB each, committed under `images/`).

- Every image is generated from the epic's **fictional combatants** with an
  explicit "fictional generic face, not resembling any living person"
  instruction — characters are deliberately non-identifiable and never
  user-supplied.
- Art matches the day's light phase (pale dawn → noon glare → red dusk →
  fading twilight → torchlit night on Day 18) and a motif per weapon
  category (arrow volleys, celestial flood, flames, dust storm, serpent
  light, thunderbolt, fated spear, colliding astras).
- Delivery uses the remote pipeline: `SceneArt` fetches
  `{IMAGE_BASE_URL}/day{d}_scene{s}.jpg` (default: this repo's `images/`
  on main; override with the `KK_IMAGE_BASE_URL` env var). Bundled
  drawables still take priority if you add them, and the procedural
  gradient art remains the offline fallback, so the game is always
  playable.
- APK size is unchanged — the ~44 MB of art is fetched from GitHub, not
  packaged.

## Build

```bash
gradle -p android assembleDebug        # or assembleRelease (unsigned)
```

CI (`.github/workflows/android-apk.yml`) builds debug + release APKs on every
push and uploads them as artifacts (`kurukshetra-debug-apk`,
`kurukshetra-release-apk-unsigned`).

## Source of truth

All 18 days, opponents, and correct answers live in
`android/app/src/main/java/com/kurukshetra/game/GameData.kt` — edit there to
add scenes or re-tune the knowledge base.

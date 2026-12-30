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
- 163 knowledge encounters across 18 days (8–10 scenes per day; the last day
  carries 10, ending in the twin supreme-astra confrontations); 1000 points
  each; 163,000 maximum.

## Revenue: weekly subscription (₹29/week)

- Day 1 is free; Days 2–18 require an active subscription.
- Product ID: `kurukshetra_weekly_29` — **Subscription, auto-renewing,
  weekly base plan, ₹29**. Create it in Play Console → Monetize → Products →
  Subscriptions before releasing.
- Purchases are acknowledged and re-verified on every app resume
  (`BillingManager.checkEntitlement()`); entitlement is authoritative from
  Google Play, with a cached flag for offline starts.

## AI-generated scene images

The game ships with vivid procedural scene art and a ready image pipeline:

1. **Bundled:** add images named `day{1..18}_scene{0..n}.jpg` to
   `android/app/src/main/res/drawable-nodpi/` (generate with any AI image
   tool from the scene narrations in `GameData.kt`).
2. **Remote:** or host them at `{IMAGE_BASE_URL}/day{d}_scene{s}.jpg`
   (default: `images/` on the repo's main branch; override at build time
   with the `KK_IMAGE_BASE_URL` env var).
3. Bundled takes priority; the procedural gradient art is the final fallback,
   so the game is always playable.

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

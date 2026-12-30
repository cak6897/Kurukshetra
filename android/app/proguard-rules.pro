# Kurukshetra R8 rules.

# Google Play Billing ships consumer rules; keep them defensively so the
# paywall / entitlement path is never stripped or renamed.
-keep class com.android.billingclient.** { *; }
-dontwarn com.android.billingclient.**

# The game's data model is referenced only from Kotlin directly, but keep the
# engine + data objects intact so crash reports remain readable.
-keepnames class com.kurukshetra.game.GameEngine
-keepnames class com.kurukshetra.game.Warrior
-keepnames class com.kurukshetra.game.Weapon

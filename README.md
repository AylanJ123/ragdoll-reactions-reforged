# Ragdoll Reactions Reforged

An independent fork of [Ragdoll Reactions 0.8.0](https://modrinth.com/mod/ragdoll-reactions/version/ITBE1E6c) by Leonardoinc22 and contributors. Players and mobs ragdoll after hard impacts. This version prioritizes nearby mobs during explosions and reduces chain reactions in crowds.

For Minecraft 1.21.1, NeoForge 21.1.268+, Sable 2.0.6+ and [Sable Ragdolls Reforged 0.8.1.1](https://github.com/AylanJ123/sable-ragdolls-reforged). Install on both sides in place of the original Ragdoll Reactions.

## Build

Install Git and JDK 21. Clone with submodules so Gradle can build the matching version of Sable Ragdolls Reforged.

```sh
git clone --recurse-submodules https://github.com/AylanJ123/ragdoll-reactions-reforged.git
cd ragdoll-reactions-reforged
./gradlew jar
```

On Windows, use `.\gradlew.bat jar` for the last step. The mod is written to `build/libs/`.

If you cloned without submodules, run `git submodule update --init`. You can also skip the submodule by passing `-PragdollsJar=/path/to/sable-ragdolls-reforged-0.8.1.1.jar`.

The first build needs internet access. Gradle downloads the original releases and Sable from Modrinth and checks their SHA-256 hashes. The build packages the original Reactions release with the changes in [src/main](src/main). Both Sable and Sable Ragdolls Reforged stay separate dependencies.

## Credits

Original mod by [Leonardoinc22 and contributors](https://github.com/Leo-T22/ragdoll-reactions). Fork maintained by AylanJ123 under the [Apache License 2.0](src/main/resources/META-INF/LICENSE). See [NOTICE](src/main/resources/META-INF/NOTICE) for attribution and changes.

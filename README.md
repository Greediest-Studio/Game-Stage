## Mod-wide item stages

`mods.ItemStages.stageModItems` and ZenStages `addModId` set a fallback stage for the item registry namespace. Each call replaces that namespace's previous fallback and does not enumerate item variants. Explicit item rules take precedence, including explicit metadata wildcards.

`removeItemStage` also excludes matching items from the namespace fallback, even if it is registered later. Use exact metadata to exclude one variant, or `:*` without NBT to exclude the whole item. An exclusion with NBT matches stacks that contain the specified tags. ZenStages local and global item overrides also exclude stacks from its fallback. Explicit item, enchantment, and recipe restrictions still apply independently.

## Tiered Tooltips

The built-in client integration supports the existing CraftTweaker call `mods.tieredtooltips.colorStage(stage, background, borderStart, borderEnd)`. Colors are six-digit RGB or eight-digit ARGB strings without a prefix. Tooltip colors use the same item stage lookup as item restrictions, including mod-wide fallbacks and exceptions.

Keep the standalone Tiered Tooltips JAR disabled or remove it to avoid duplicate script registration. If you disabled `RespectLockedStages` in the old config, set `tieredtooltips.respectLockedStages` to `false` in the GameStages config.

## TemplateDevEnv
_For Kotlin see [TemplateDevEnvKt](https://github.com/CleanroomMC/TemplateDevEnvKt)_

Template workspace for modding Minecraft 1.12.2. Licensed under MIT, it is made for public use.

This template runs on **Java 25**, **Gradle 9.7.0** + **[RetroFuturaGradle](https://github.com/GTNewHorizons/RetroFuturaGradle) 2.0.3** + **Forge 14.23.5.2847**.

With **coremod and mixin support** that is easy to configure.

### Instructions:

1. Click `use this template` at the top.
2. Clone the repository that you have created with this template to your local machine.
3. Make sure IDEA is using Java 25 for Gradle before you sync the project. Verify this by going to IDEA's `Settings > Build, Execution, Deployment > Build Tools > Gradle > Gradle JVM`.
4. Open the project folder in IDEA. When prompted, click "Load Gradle Project" as it detects the `build.gradle`, if you weren't prompted, right-click the project's `build.gradle` in IDEA, select `Link Gradle Project`, after completion, hit `Refresh All` in the gradle tab on the right.
5. Run gradle tasks such as `runClient` and `runServer` in the IDEA gradle tab, or use the auto-imported run configurations like `1. Run Client`.

### Notes:
- Dependencies script in [gradle/scripts/dependencies.gradle](gradle/scripts/dependencies.gradle), explanations are commented in the file.
- Publishing script in [gradle/scripts/publishing.gradle](gradle/scripts/publishing.gradle).
- When writing Mixins on IntelliJ, it is advisable to use latest [MinecraftDev Fork for RetroFuturaGradle](https://github.com/eigenraven/MinecraftDev/releases).

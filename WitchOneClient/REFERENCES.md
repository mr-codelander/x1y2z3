# References used

- [Official Forge 1.8.9 downloads](https://files.minecraftforge.net/net/minecraftforge/forge/index_1.8.9.html) — Forge 11.15.1.2318 and MDK artifact details.
- [Forge 1.8.9 API: RenderGameOverlayEvent](https://skmedix.github.io/ForgeJavaDocs/javadoc/forge/1.8.9-11.15.1.2318/net/minecraftforge/client/event/RenderGameOverlayEvent.html) — HUD overlay event model.
- [Forge 1.8.9 API: Potion](https://skmedix.github.io/ForgeJavaDocs/javadoc/forge/1.8.9-11.15.1.2318/net/minecraft/potion/Potion.html) — potion names and duration formatting.
- [Forge 1.8.9 API: World](https://skmedix.github.io/ForgeJavaDocs/javadoc/forge/1.8.9-11.15.1.2318/net/minecraft/world/World.html) — local world time and weather methods.
- [Oracle Java SE 8 API: ImageIO](https://docs.oracle.com/javase/8/docs/api/javax/imageio/ImageIO.html) — PNG resource loading for the window icon.
- [Oracle Java SE 8 API: Properties](https://docs.oracle.com/javase/8/docs/api/java/util/Properties.html) — persistent module and HUD settings.
- [Gradle Actions: setup-gradle](https://github.com/gradle/actions/blob/main/docs/setup-gradle.md) — provisioning a pinned Gradle distribution in GitHub Actions.

This project uses the legacy ForgeGradle 2.1 build line because the selected Minecraft version is 1.8.9. The current Forge MDK and modern Forge documentation target newer Minecraft releases, so the 1.8.9 API Javadocs and versioned Forge download page are the relevant compatibility references.

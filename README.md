# Tidal Waves (UNOFFICIAL)

Watch waves roll in from the ocean and wash up on the beach. Rocky coastlines send spray into the air, and waves glow on full moon nights. These effects are visual and leave terrain and water physics unchanged.

## Installation

Install on the client with Minecraft 1.20.1, Java 17, Fabric Loader 0.16.14 or newer, Fabric API and MidnightLib 1.9.3 for 1.20.1. Mod Menu is optional. No server installation is needed.

## Alpha notes

This backport adapts particle data, world changes and texture loading to 1.20.1. Automated checks cover seven particle types and nine wave textures. The graphical client has not been tested. You may see seams where waves meet or foam floating over uneven ground.

## Credits

Unofficial backport of [Tidal Waves](https://modrinth.com/mod/tidal-waves) by Superkat32, released under MIT. [Original source](https://github.com/Superkat32/Tidal/tree/d6434aa19ad4ddf31dbc0eec2f7f898ec305d785) · [Backport source](https://github.com/JustHari01/Tidal-Waves-1.20.1-Fabric-Backport)

AI tools assisted with porting, testing, icon preparation and documentation.

## Build and verify

Use Gradle 8.14.3 with JDK 21 and run `gradle build particleCheck`. The Java 17 JAR is in build/libs. See NOTICE for the pinned source and changes. For custom resource packs, preserve the texture paths and use wave_animation with frame_height and frametime in the PNG metadata. A frametime of zero spreads the frames over the lifetime of a wave.

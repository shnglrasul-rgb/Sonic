# Jenny Transformation (Hero Forms)

Fabric mod for Minecraft Java 1.21.11.

This branch develops a player transformation inspired by Jenny from the Jenny Mod. The current repository already contains the first custom player mesh/texture pipeline and server-authoritative transformation controls.

## Current prototype
- R — toggle transformation.
- G — dash attack.
- V — boosted jump.
- Fall-damage immunity while transformed.
- Sprint particle effect.
- Transformation state synchronized to clients and persisted on the player attachment.
- Custom player rendering through the client renderer mixin.

## Scope and assets
The project targets a non-explicit gameplay implementation. It does not include sexual scenes or adult interactions. Only assets that are appropriate for general gameplay should be included. The existing `hero.bin`, `hero0.png`, and `hero1.png` are retained pending verification that they are the intended Jenny model and textures.

## Build
Run `gradle build` with Java 21 or a compatible toolchain. GitHub Actions uploads the JAR as the `HeroForms-JAR` workflow artifact.

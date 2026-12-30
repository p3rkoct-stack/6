# GreekGods 1.0.0

## Install
Requires Paper 1.21.11 or newer.
1. With JDK 21 and Maven: `mvn package`
2. Put `target/GreekGods-1.0.0.jar` in your Paper server's `plugins/` folder.
3. Give players `GreekGods-resourcepack.zip` (their resourcepacks folder, or set it as the server pack).

## Commands (op / greekgods.admin)
- `/gg domain <god>`  teleport to that god's arena world (built on first visit)
- `/gg spawn <god>`   spawn the boss in front of you (be in survival to be targeted)
- `/gg cast <ability>` force an ability, e.g. `/gg cast supernova`
- `/gg icons [god]`   get the ability icon items
- `/gg relic <god>`   get the god's relic (sneak + right-click)
- `/gg stop`          remove all bosses

## Fights
Phase 1: abilities 1-3. Phase 2 (65% health): 1-5. Phase 3 (25%): ultimate, then all six.
Red warning rings show where damage will land. Hide behind a pillar from Supernova.
Balance values are starting points: cooldowns in Ability.java, health in God.java, damage in Abilities.java.

## Added in 1.0.0
- Dyed armor per god, synthesized cast, impact and theme sounds, six relic textures and powers
- Temple, throne and floating islands in each domain (delete old gg_ worlds to rebuild them)
- Permanent stats in plugins/GreekGods/stats.yml, shown with `/gg stats`
- No mob-farming drops, no natural spawns in domain worlds
- `.github/workflows/build.yml`: push this folder to GitHub and it builds the jar for you

## Relic powers (sneak + right-click, 15s)
Hades heals per enemy swept. Zeus chains lightning. Poseidon throws enemies back.
Ares gains strength and speed. Athena shields you. Apollo fires a piercing beam.

## Limits
- Bosses are vanilla mob shapes; custom 3D models and animations need a modeling tool such as Blockbench
- GUI and admin panel: waiting for the GUI prompt
- Terrain destruction left out on purpose

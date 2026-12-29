# Vanilla Tweaks 1.1.3: in-game test on the Mac

Four builds, the ones with the most downloads: Fabric 26.3, Fabric 26.4, NeoForge 1.21.1, Forge 1.21.11.

## 1. Get the branch and build

```sh
git fetch origin && git checkout release/1.1.3
export JAVA21_HOME=$(/usr/libexec/java_home -v 21)
export JAVA25_HOME=$(/usr/libexec/java_home -v 25)

# NeoForge 1.21.1 (root project, JDK 21)
JAVA_HOME=$JAVA21_HOME ./gradlew build runClient

# The other three (JDK 25)
export JAVA_HOME=$JAVA25_HOME
./targets/gradlew -p targets -Ptarget=fabric-26.3   :fabric-26.3:build   :fabric-26.3:runClient
./targets/gradlew -p targets -Ptarget=fabric-26.4   :fabric-26.4:build   :fabric-26.4:runClient
./targets/gradlew -p targets -Ptarget=forge-1.21.11 :forge-1.21.11:build :forge-1.21.11:runClient
```

If the build fails, copy the last 40 lines of the error and send them.

## 2. What to check in each version

Create a Survival world with cheats on. Commands: `/give @s diamond_pickaxe`, `/enchant @s efficiency 5`, `/give @s book`, `/give @s grindstone`, `/experience set @s 0 levels`.

**Grindstone (the fix)**
1. Pickaxe with Efficiency V in the top slot, Book in the bottom slot, 0 levels. The result shows an Enchanted Book.
2. Try to take it with a click, Shift + click, a number key (1–9) and Q. **The book must stay.** Pickaxe and book do not change, levels stay at 0.
3. `/experience set @s 30 levels`. Take the book. It works, levels go down, the pickaxe loses Efficiency V.
4. `/gamemode creative`: take it with 0 levels. It works (creative does not pay).

**Spanish**
5. Options → Language → Español (España). Hold Shift over a trimmed armor piece: the text is in Spanish. Let a tool reach 10% durability: the warning is in Spanish.

**Quick look at the rest (2 min)**
6. Mod list shows version 1.1.3.
7. A beacon with an Amethyst Cluster above the beam: the beam turns.
8. Silk Touch Netherite Pickaxe on a spawner: the spawner drops with its mob.
9. Totem in any inventory slot saves you when you die.

## 3. Send back

For each version: OK, or what went wrong (screenshot or log). With the four OK, 1.1.3 goes to CurseForge (16 files) and then to Modrinth.

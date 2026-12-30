# Lootr Bee Compat

Standalone NeoForge addon for Minecraft 1.21.1. It lets Productive Bees configured with
`postPollination: "sus"` recognize already-opened Lootr archaeology blocks.

## Behavior

1. A Sussy Bee can discover an opened Lootr suspicious sand/gravel block if its ordinary
   Productive Bees target search did not find another target.
2. The bee's normal flower-validity check accepts that opened Lootr block while it works on it.
3. After Productive Bees' superclass pollination handling, the addon replaces the Lootr block
   with the matching vanilla suspicious block.
4. Productive Bees' original `sus` post-pollination branch assigns the usual archaeology loot
   table and seed to the vanilla `BrushableBlockEntity`.
5. Lootr's existing vanilla brushable-block detection/conversion path handles conversion back to
   a Lootr block entity. The addon does not implement Lootr's reset logic itself.

## Compatibility strategy

- Targets Minecraft 1.21.1.
- Declares Productive Bees and Lootr as required mods without pinning their patch versions.
- Uses string-targeted, optional mixins and reflection for Lootr's implementation-specific
  block-entity check. This avoids compiling against private classes in either dependency.
- `defaultRequire: 0` and `require = 0` prevent a missing injection point from being treated as
  an unconditional hard failure. This is not a guarantee that changed future implementations
  will remain compatible; the log must still be checked after updating either dependency.

## Build

Requires Java 21 and Gradle 8.8+ (or a compatible wrapper). The NeoForge build baseline is set
in `gradle.properties` (`neo_version=21.1.268`). This is a development baseline, not a runtime
version pin for Productive Bees or Lootr. If your ATMons instance uses a newer 21.1.x NeoForge,
change only that property to match it before building.

Run:

```powershell
gradle build
```

The output JAR will be in `build/libs/`. Install only that addon JAR alongside the normal
Productive Bees and Lootr mods; do not put dependency copies inside the addon JAR.

## Important validation note

This source project has not yet been compiled or tested in-game. In particular, verify the
`postPollinate` injection point and the synthetic `this$0` outer-instance field against the
runtime mappings for the exact Productive Bees build in use. If either target changes, adjust the
mixin rather than adding a hard version gate.

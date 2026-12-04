# Overencumbered

Dynamic inventory weight for Paper/Spigot 1.21.x — every item has heft, and carrying too much
slows, then crushes, the player.

> **Note:** This source tree was recovered by decompiling `Overencumbered-1.0.0.jar`
> (from [Modrinth](https://modrinth.com/plugin/overencumbered)) with CFR 0.152. The package
> structure, config and resources are original; method bodies are faithful reconstructions and
> may differ cosmetically from the author's hand-written source.

## How it works

Every `hud.update-interval-ticks` (default 10 = twice a second) the plugin:

1. Sums the weight of inventory, armor, offhand and (optionally) ender chest — including the
   contents of shulker boxes at a configurable fraction.
2. Divides the total by the player's capacity.
3. Picks a tier and applies its effects.

| Tier | Threshold (default) | Effects (default) |
| --- | --- | --- |
| **Light** | under 50% | none |
| **Overburdened** | 50–80% | Slowness I, extra hunger drain |
| **Crushed** | 80%+ | Slowness II, heavier hunger drain, no sprint, no jump, periodic damage |

## Weight resolution

Exact material entries are checked first, then item tags, then `default-weight`:

```yaml
default-weight: 0.5

weights:
  minecraft:netherite_block: 64.0
  minecraft:iron_block: 36.0
  minecraft:stone: 1.0

tags:
  minecraft:logs: 1.5
  minecraft:swords: 6.0
```

Invalid tag names are ignored safely.

## Commands

| Command | Description | Permission |
| --- | --- | --- |
| `/overencumbered` | Show your own weight, capacity and tier | `overencumbered.use` |
| `/overencumbered check [player]` | Show another player's weight | `overencumbered.admin` |
| `/overencumbered top` | Heaviest players online | `overencumbered.use` |
| `/overencumbered reload` | Reload configuration | `overencumbered.admin` |

Aliases: `/weight`, `/encumbrance`, `/oe`.
`overencumbered.bypass` lets staff ignore all weight effects entirely.

## Permissions

- `overencumbered.use` — view your own weight and the leaderboard (default: true)
- `overencumbered.bypass` — ignore all weight effects (default: false)
- `overencumbered.admin` — reload config and inspect other players (default: op)
- `overencumbered.capacity.*` — per-permission capacity overrides, e.g.
  `overencumbered.capacity.vip: 1500.0` (highest matching grant wins)

## Building

Requires Java 21 and Maven.

```bash
mvn package
```

The jar lands in `target/Overencumbered-1.0.0.jar` — drop it into `plugins/` and restart.

## Layout

```
src/main/java/com/xryloth/overencumbered/
├── Overencumbered.java          # main plugin: scheduler, tiers, effects, HUD
├── command/WeightCommand.java   # /overencumbered + tab completion
├── config/WeightSettings.java   # config.yml -> typed settings
├── listener/WeightListener.java # sprint/jump blocking, join/quit
├── util/Text.java               # legacy '&' color deserialization
└── weight/
    ├── Tier.java                # LIGHT / OVERBURDENED / CRUSHED
    ├── WeightCalculator.java    # inventory + shulker recursion
    └── WeightTable.java         # material/tag weight lookup
src/main/resources/
├── config.yml
└── plugin.yml
```

## License

MIT (as published on Modrinth).

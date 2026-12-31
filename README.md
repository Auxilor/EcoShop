<div align="center">

# EcoShop

**Server shops with GUIs, sell wands and dynamic pricing.**

[![Version](https://img.shields.io/github/v/tag/Auxilor/EcoShop?sort=semver&style=for-the-badge&label=version&color=2ea44f)](https://ecohub.wiki/resources/ecoshop)
[![Build](https://img.shields.io/github/actions/workflow/status/Auxilor/EcoShop/build.yml?branch=master&style=for-the-badge&label=build)](https://github.com/Auxilor/EcoShop/actions/workflows/build.yml)
[![Servers](https://img.shields.io/bstats/servers/16978?style=for-the-badge&color=informational)](https://bstats.org/plugin/bukkit/EcoShop/16978)
[![Players](https://img.shields.io/bstats/players/16978?style=for-the-badge&color=informational)](https://bstats.org/plugin/bukkit/EcoShop/16978)
[![Discord](https://img.shields.io/discord/452518336627081236?style=for-the-badge&label=discord&color=5865F2)](https://discord.gg/ZcwpSsE)

![Minecraft 1.21+](https://img.shields.io/badge/Minecraft-1.21+-62B47A?style=flat-square)
![Spigot, Paper and Folia](https://img.shields.io/badge/Spigot%20%7C%20Paper%20%7C%20Folia-supported-F7CF0D?style=flat-square)
[![License](https://img.shields.io/badge/license-GPLv3-lightgrey?style=flat-square)](LICENSE.md)

[Buy](#buy) · [Documentation](https://ecohub.wiki/wiki/ecoshop) · [Features](#features) · [Build](#build) · [Discord](https://ecohub.wiki/discord) · [Donate](https://ecohub.wiki/donate)

</div>

---

## Features

- **Shops and categories.** Run one `/shop` or dozens of themed shops.
- **Several currencies.** Sell an item for coins or crystals and let the player choose.
- **Dynamic pricing.** Prices rise and fall with demand, using formulas you control.
- **Rotating shops.** Swap a weighted selection of items on a timer.
- **Mass selling.** `/sell` GUI and commands, sell wands and sell chests.
- **Effect items.** A purchase can run effects, such as giving a rank, in place of an item.

## Buy

| | |
| --- | --- |
| **EcoShop** | [EcoHub](https://ecohub.wiki/resources/ecoshop), [SpigotMC](https://www.spigotmc.org/resources/106529/), [BuiltByBit](https://builtbybit.com/resources/26251/), [VoxelShop](https://polymart.org/resource/3177) or [McModels](https://mcmodels.net/products/17410/ecoshop/) |
| **Requires** | [eco](https://ecohub.wiki/resources/eco) 2027.01 or newer |
| **Minecraft** | 1.21 or newer |
| **Server** | Paper (recommended), Spigot or Folia |

Put EcoShop and eco in `plugins/` and restart.

> [!IMPORTANT]
> **Coming from a version before 2027.01?** Back up your server and database, then update eco and all of your eco plugins
> together. Old and new versions do not work with each other. The [eco README](https://github.com/Auxilor/eco#download) has the
> details.

## Documentation

The [wiki](https://ecohub.wiki/wiki/ecoshop) covers everything. Good places to start:

- [How to Make a Shop](ecohub/ecoshop/how-to-make-a-shop.md)
- [How to Make a Category](ecohub/ecoshop/how-to-make-a-category.md)
- [How to Make an Item](ecohub/ecoshop/how-to-make-an-item.md)
- [How to Make a Sell Wand](ecohub/ecoshop/how-to-make-a-sell-wand.md)
- [How to Make a Sell Chest](ecohub/ecoshop/how-to-make-a-sell-chest.md)
- [Dynamic Pricing](ecohub/ecoshop/dynamic-pricing.md)
- [Rotating Shops](ecohub/ecoshop/rotating-shops.md)
- [PlaceholderAPI](ecohub/ecoshop/placeholderapi.md)
- [Commands and Permissions](ecohub/ecoshop/commands-and-permissions.md)
- [Plugin Config](ecohub/ecoshop/plugin-config.md)

## Build

You need Java 25 or newer to run Gradle.

```bash
git clone https://github.com/Auxilor/EcoShop
cd EcoShop
./gradlew build
```

### API

`build.gradle.kts`

```kotlin
repositories {
    maven("https://ecohub.wiki/maven/api/")
}

dependencies {
    compileOnly("wiki.ecohub:EcoShop:2027.01")
}
```

Questions are welcome in the [Discord](https://ecohub.wiki/discord).

## License

EcoShop is licensed under the [GNU GPLv3](LICENSE.md).

---

<div align="center">

### Our hosting partner

<a href="https://bearded.wtf/eco"><img src="https://ecohub.wiki/api/public/media/beardedhost-wide" alt="BeardedHost"></a>

</div>

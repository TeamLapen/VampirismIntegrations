Vampirism Integrations for MC 26.1 - Latest branch
==================================================
[![](https://cf.way2muchnoise.eu/versions/282433.svg)](https://www.curseforge.com/minecraft/mc-mods/vampirism-integrations)  

This mod handles integrations or respectively compatibility with other mods.

[![vampirism](https://github.com/TeamLapen/Vampirism/blob/751485ba7eff34788719b9f6ebd79ef9c052897e/project/resources/badge/requires_vampirism200x59.png?raw=true)](https://github.com/TeamLapen/Vampirism)
[![](https://cdn.jsdelivr.net/npm/@intergrav/devins-badges@3/assets/cozy/available/curseforge_vector.svg)](https://www.curseforge.com/minecraft/mc-mods/vampirism-integrations)
[![](https://cdn.jsdelivr.net/npm/@intergrav/devins-badges@3/assets/cozy/available/modrinth_vector.svg)](https://modrinth.com/mod/vampirism-integrations)

While the JEI and GuideAPI integration will stay inside the main mod, any additional compatibility will be implemented here.

Therefore, this mod is only useful if you are using one or more of the supported mods.

## Supported mods
- [Better Combat](https://modrinth.com/mod/better-combat)
- [Biomes O' Plenty](https://modrinth.com/mod/biomes-o-plenty)
- [ChoiceTheorem's Overhauled Village](https://modrinth.com/mod/ct-overhaul-village)
- [EvilCraft](https://modrinth.com/mod/evilcraft)
- [Guard Villagers](https://modrinth.com/mod/guard-villagers)
- [Jade](https://modrinth.com/mod/jade)
- [MCA Reborn](https://modrinth.com/mod/minecraft-comes-alive-reborn)
- [Nyctophobia](https://modrinth.com/mod/nyctophobia)
- [Tough As Nails](https://modrinth.com/mod/tough-as-nails)
- [WTHIT](https://modrinth.com/mod/wthit)

## Why is this separate from the main mod
a) Mod integrations are a lot of work regarding Minecraft updates. If MC updates, but the other mods are not finished yet, I have to uncomment all the relevant parts in Vampirism codes, remove the dependencies and redo all these things once the mod eventually updates.  
b) If a other mods changes and requires changes, I don't want to release an update for Vampirism each time  
c) It keeps Vampirism's code slightly more organized  
d) It verifies that Vampirism's API is working, shows me areas for improvement and can act as an example.  
e) It makes it more straight-forward for others contribute and add more integrations (hope this is gonna happen, but I did not have any luck so far)  
  
The most important integrations will stay in Vampirism (JEI, GuideAPI,?), but any additional (hopefully many) will be added into the separate mod.  
If you are already installing many mods or a modpack it should not make that much a difference anyway.

## Configuration
Integrations can be disabled per mod.  
Some integrations also allow more detailed customization.

## Licence
This mod is licenced under [LGPLv3](https://raw.githubusercontent.com/TeamLapen/VampirismIntegrations/master/LICENCE)
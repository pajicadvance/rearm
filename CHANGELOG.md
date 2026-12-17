### Hostile mob tweaks

Makes hostile mob attacks easier to read and react to by telegraphing them, and adjusts the stats of some mobs:

- **Mob attribute changes** - A built-in data pack utilizing the new data-driven attribute overrides adjusts the stats of some mobs:
    - Spider: 20 max health (up from 16), 1 block step height and 6 block safe fall distance
    - Cave spider: 1 block step height and 6 block safe fall distance
    - Creeper: 16 max health (down from 20)
    - Vex: 1 max health (down from 14)
- **Melee attack telegraphing** - Melee mobs deal damage at the end of their attack animation instead of at the start, and only if the target is still in range. Spiders, silverfish and endermites get an attack animation.
- **Leap telegraphing** - Mobs that use the vanilla leap attack, like spiders and wolves, stop and make a sound shortly before leaping at their target.
- **Improved leap attack** - Mobs that use the vanilla leap attack leap from up to 6 blocks away and aim where the target will be when they land if it keeps walking, so walking away doesn't avoid the leap, but sprinting does.
- **Slime jump telegraphing** - Slimes, magma cubes and other slime-like mobs squish down before jumping at their target.
- **Vex dash telegraphing** - Vexes stop and make a sound shortly before dashing at their target.
- **Heavy hitter recovery** - Vindicators, piglin brutes, hoglins and endermen stand still and can't attack for a short time after dealing melee damage.
- **Explosions disable shields** - Blocking a creeper explosion disables the shield for 3 seconds.
- **Tridents interrupt guardian beams** - Getting hit by a trident interrupts a guardian's beam like a melee hit does.
- **Lightning immunity** - Creepers, witches, zombified piglins, mooshrooms and copper golems don't take damage or catch fire from lightning strikes. Creepers still get charged.
- **Extended blaze fireball sound range** - Blaze fireballs can be heard from slightly further away than the range at which blazes can shoot.
- **Thinner guardian beams** - Guardian beams get thinner the closer they are to the camera so they obstruct the view less.

Every mob change, including the mob attribute changes, is toggleable and adjustable in the mod configuration. Data packs can change which mobs are affected and adjust the attributes of any mob, see data-driven features.

### Netherite shield trims

Netherite shields can now be trimmed with armor trims in the smithing table, coloring the frame of the shield and adding a unique symbol to the center for each armor trim. If the shield has both a banner and a trim, the trim is layered on top of the banner.

### Mod compatibility

- Hold My Items: Axes are now correctly displayed in hand and axe throwing now has a custom animation when the mod is installed.
- Malum: Magic damage from the mod and other mods using Lodestone 1.8.2 and older (1.21.1 NeoForge) no longer ignore Magic Protection and other damage reductions.

### Data-driven features

- Added data-driven attribute overrides. Data packs can set any attribute of any living entity with a file in `data/<namespace>/rearm/attribute_override/`. The mob attribute changes are a built-in data pack that uses this feature.
- Added entity tags that control which entities are affected by mob changes: `rearm:heavy_hitters`, `rearm:shield_disabling_explosion_sources`, `rearm:guardian_beam_interrupting_projectiles` and `rearm:lightning_immune_mobs`.

### Changes

- Sweeping Edge now also increases the maximum distance from the player at which mobs are hit by a sweep attack by 1 block per level, instead of only increasing the sweep area around the attacked mob.
- Parrying a melee attack now slightly knocks back the attacker. The knockback strength is adjustable in the config (`parryKnockback`).
- The shield is no longer disabled during the entire time Bash is on cooldown. After bashing, the shield is disabled for 3 seconds, while Bash gets an 8-second cooldown. These cooldowns are also now configurable.
- Shields enchanted with Bash now show the Bash cooldown in their inventory slot, tinted red so it stays visible alongside the shield's own cooldown.
- Parrying now also plays the mace air smash sound on top of the shield block sound.
- ReArm's built-in resource packs and data packs are now hidden from the resource pack and data pack screens.
- Added value ranges to config options that didn't have them and changed how float and double options appear in the config GUI.
  
### Fixes

- Fixed the Sweeping Edge damage increase counting entities that weren't hit by the sweep attack, including the attacking player.
- Fixed disabled enchantment changes still renaming enchantments and changing their descriptions. Enchantment name and description changes are now built-in resource packs that are enabled based on the config.
- Fixed a crash when loading data packs that contain broken damage type tags.

package me.pajic.rearm.config;

import me.fzzyhmstrs.fzzy_config.annotations.Action;
import me.fzzyhmstrs.fzzy_config.annotations.RequiresAction;
import me.fzzyhmstrs.fzzy_config.annotations.Version;
import me.fzzyhmstrs.fzzy_config.config.Config;
import me.fzzyhmstrs.fzzy_config.config.ConfigSection;
import me.fzzyhmstrs.fzzy_config.validation.collection.ValidatedMap;
import me.fzzyhmstrs.fzzy_config.validation.collection.ValidatedSet;
import me.fzzyhmstrs.fzzy_config.validation.minecraft.ValidatedIdentifier;
import me.fzzyhmstrs.fzzy_config.validation.misc.ValidatedBoolean;
import me.fzzyhmstrs.fzzy_config.validation.misc.ValidatedString;
import me.fzzyhmstrs.fzzy_config.validation.number.ValidatedDouble;
import me.fzzyhmstrs.fzzy_config.validation.number.ValidatedFloat;
import me.fzzyhmstrs.fzzy_config.validation.number.ValidatedInt;
import me.pajic.rearm.ReArm;
import net.minecraft.resources.Identifier;

import java.util.HashMap;
import java.util.Map;

@Version(version = 3)
public class ModConfig extends Config {

    public ModConfig() {
        super(ReArm.id("config"));
    }

    public Bow bow = new Bow();
    public Crossbow crossbow = new Crossbow();
    public Sword sword = new Sword();
    public Axe axe = new Axe();
	public Trident trident = new Trident();
    public Shield shield = new Shield();
    public Armor armor = new Armor();
    public Protection protection = new Protection();
    public Mobs mobs = new Mobs();
    public Tweaks tweaks = new Tweaks();
	public BugFixes bugFixes = new BugFixes();

    public static class Protection extends ConfigSection {
        @RequiresAction(action = Action.RESTART) public ValidatedBoolean meleeProtection = new ValidatedBoolean();
        @RequiresAction(action = Action.RESTART) public ValidatedBoolean elementalProtection = new ValidatedBoolean();
        @RequiresAction(action = Action.RESTART) public ValidatedBoolean magicProtection = new ValidatedBoolean();
        @RequiresAction(action = Action.RESTART) public ValidatedBoolean normalizeEnchantmentCosts = new ValidatedBoolean();
        public ValidatedBoolean allowMultipleProtectionEnchantments = new ValidatedBoolean();
        public ValidatedInt maxProtectionEnchantments = new ValidatedInt(2, 7, 1);
    }

    @RequiresAction(action = Action.RESTART)
    public static class Armor extends ConfigSection {
        public ValidatedBoolean armorRebalance = new ValidatedBoolean();
        public ValidatedFloat armorMultiplier = ConfigUtil.steppedFloat(2.0F, 10.0F, 1.0F, 0.1F, "0.##");
        public ValidatedInt helmetArmorPercent = new ValidatedInt(20, 100, 0);
        public ValidatedInt chestplateArmorPercent = new ValidatedInt(35, 100, 0);
        public ValidatedInt leggingsArmorPercent = new ValidatedInt(30, 100, 0);
        public ValidatedInt bootsArmorPercent = new ValidatedInt(15, 100, 0);
        public ValidatedInt bodyArmorPercent = new ValidatedInt(80, 100, 0);
        @SuppressWarnings({"unchecked", "rawtypes"})
        public ValidatedMap<Identifier, Integer> totalArmorOverrides = (new ValidatedMap.Builder())
                .keyHandler(new ValidatedIdentifier())
                .valueHandler(new ValidatedInt(0, 200, 0))
                .defaults(Map.of(
                        Identifier.withDefaultNamespace("leather"), 8,
                        Identifier.withDefaultNamespace("copper"), 16,
                        Identifier.withDefaultNamespace("gold"), 16,
                        Identifier.withDefaultNamespace("iron"), 24,
                        Identifier.withDefaultNamespace("chainmail"), 24,
                        Identifier.withDefaultNamespace("diamond"), 32,
                        Identifier.withDefaultNamespace("netherite"), 40,
                        Identifier.withDefaultNamespace("turtle_scute"), 24,
                        Identifier.withDefaultNamespace("armadillo_scute"), 40,
                        Identifier.parse("enderscape:shadoline"), 24
                ))
                .build();
        public ValidatedBoolean enchantmentBasedToughness = new ValidatedBoolean();
        @SuppressWarnings({"unchecked", "rawtypes"})
        public ValidatedMap<String, Float> toughnessPerEnchantment = (new ValidatedMap.Builder())
                .keyHandler(new ValidatedString())
                .valueHandler(ConfigUtil.steppedFloat(0, 1, 0, 0.05F, "0.##"))
                .defaults(Map.of(
                        "blast_protection", 0.8F,
                        "protection", 0.3F,
                        "projectile_protection", 0.3F,
                        "fire_protection", 0.1F,
                        "magic_protection", 0.8F
                ))
                .build();
        public ValidatedBoolean defenseBasedKnockbackResist = new ValidatedBoolean();
    }

    public static class Mobs extends ConfigSection {
        @RequiresAction(action = Action.RESTART) public ValidatedBoolean mobAttributeChanges = new ValidatedBoolean();
        public ValidatedBoolean meleeTelegraphing = new ValidatedBoolean();
        public ValidatedInt meleeTelegraphDelay = new ValidatedInt(6, 40, 1);
        public ValidatedBoolean meleeTelegraphingHostileOnly = new ValidatedBoolean();
        public ValidatedSet<Identifier> meleeTelegraphingExcludedMobs = new ValidatedIdentifier().toSet();
        public ValidatedBoolean leapTelegraphing = new ValidatedBoolean();
        public ValidatedInt leapTelegraphDelay = new ValidatedInt(10, 40, 1);
        public ValidatedSet<Identifier> leapTelegraphingExcludedMobs = new ValidatedIdentifier().toSet();
        public ValidatedBoolean improvedLeapAttack = new ValidatedBoolean();
        public ValidatedDouble leapRange = ConfigUtil.steppedDouble(6.0, 16.0, 2.0, 0.5, "0.##");
        public ValidatedSet<Identifier> improvedLeapAttackExcludedMobs = new ValidatedIdentifier().toSet();
        public ValidatedBoolean slimeJumpTelegraphing = new ValidatedBoolean();
        public ValidatedInt slimeJumpTelegraphDelay = new ValidatedInt(10, 40, 1);
        public ValidatedSet<Identifier> slimeJumpTelegraphingExcludedMobs = new ValidatedIdentifier().toSet();
        public ValidatedBoolean heavyHitterRecovery = new ValidatedBoolean();
        public ValidatedFloat heavyHitterRecoveryTime = ConfigUtil.steppedFloat(1.0F, 10.0F, 0.05F, 0.05F, "0.##");
        public ValidatedBoolean explosionsDisableShields = new ValidatedBoolean();
        public ValidatedFloat explosionShieldDisableTime = ConfigUtil.steppedFloat(3.0F, 60.0F, 0.05F, 0.05F, "0.##");
        public ValidatedBoolean vexDashTelegraphing = new ValidatedBoolean();
        public ValidatedInt vexDashTelegraphDelay = new ValidatedInt(10, 100, 1);
        public ValidatedBoolean guardianBeamInterruption = new ValidatedBoolean();
        public ValidatedBoolean lightningImmunity = new ValidatedBoolean();
        public ValidatedBoolean extendedBlazeShootSoundRange = new ValidatedBoolean();
        public ValidatedInt blazeShootSoundRangeBeyondFollowRange = new ValidatedInt(4, 64, 0);
        public ValidatedBoolean thinnerGuardianBeams = new ValidatedBoolean();
        public ValidatedFloat guardianBeamThinningDistance = ConfigUtil.steppedFloat(4.0F, 32.0F, 0.1F, 0.1F, "0.##");
        public ValidatedFloat guardianBeamMinWidth = ConfigUtil.steppedFloat(0.2F, 1.0F, 0.0F, 0.05F, "0.##");
    }

    public static class Tweaks extends ConfigSection {
        public ValidatedBoolean improvedSneaking = new ValidatedBoolean();
        public ValidatedInt detectionRangeReduction = new ValidatedInt(80, 100, 0);
        public ValidatedBoolean infinityFix = new ValidatedBoolean();
        @RequiresAction(action = Action.RESTART) public ValidatedBoolean infinimending = new ValidatedBoolean(false);
        @RequiresAction(action = Action.RESTART) public ValidatedBoolean craftTippedArrowsWithRegularPotions = new ValidatedBoolean();
		@RequiresAction(action = Action.RESTART) public ValidatedBoolean hideDisabledItemsFromRecipeViewers = new ValidatedBoolean();
	}

    public static class Bow extends ConfigSection {
        public ValidatedBoolean enablePerfectShot = new ValidatedBoolean();
        public ValidatedInt perfectShotAdditionalDamage = new ValidatedInt(2, 20, 1);
        public ValidatedInt perfectShotTimeframe = new ValidatedInt(3, 20, 1);
        @RequiresAction(action = Action.RESTART) public ValidatedBoolean enableBackstep = new ValidatedBoolean();
        @RequiresAction(action = Action.RESTART) public ValidatedInt backstepTimeframe = new ValidatedInt(5, 20, 1);
        @RequiresAction(action = Action.RESTART) public ValidatedBoolean improvedMultishot = new ValidatedBoolean();
        @RequiresAction(action = Action.RESTART) public ValidatedInt maxMultishotLevel = new ValidatedInt(3, 10, 1);
        @RequiresAction(action = Action.RESTART) public ValidatedInt additionalArrowsPerLevel = new ValidatedInt(1, 10, 1);
		@RequiresAction(action = Action.RESTART) public ValidatedBoolean acceptMultishot = new ValidatedBoolean();
		@RequiresAction(action = Action.RESTART) public ValidatedBoolean bowNetheriteVariant = new ValidatedBoolean();
		public ValidatedBoolean chargeBar = new ValidatedBoolean();
        public ValidatedBoolean playerDrawingSounds = new ValidatedBoolean();
        public ValidatedBoolean mobDrawingSounds = new ValidatedBoolean();
    }

    public static class Crossbow extends ConfigSection {
        @RequiresAction(action = Action.RESTART) public ValidatedBoolean improvedPiercing = new ValidatedBoolean();
        @RequiresAction(action = Action.RESTART) public ValidatedInt percentArmorIgnoredPerLevel = new ValidatedInt(15, 100, 1);
        public ValidatedBoolean stopPiercingOnArmoredEntity = new ValidatedBoolean();
        public ValidatedBoolean fixedArrowDamage = new ValidatedBoolean();
        public ValidatedInt fixedArrowDamageAmount = new ValidatedInt(10, 100, 1);
        public ValidatedBoolean modifyFireworkDamage = new ValidatedBoolean();
        public ValidatedInt baseFireworkDamage = new ValidatedInt(12, 100, 1);
        public ValidatedInt damagePerFireworkStar = new ValidatedInt(3, 50, 0);
        public ValidatedBoolean modifyLoadSpeed = new ValidatedBoolean();
        public ValidatedFloat loadTime = ConfigUtil.steppedFloat(2.0F, 4.0F, 0.05F, 0.05F, "0.##");
        @RequiresAction(action = Action.RESTART) public ValidatedBoolean rejectMultishot = new ValidatedBoolean();
        @RequiresAction(action = Action.RESTART) public ValidatedBoolean acceptPower = new ValidatedBoolean();
        @RequiresAction(action = Action.RESTART) public ValidatedBoolean acceptInfinity = new ValidatedBoolean();
        @RequiresAction(action = Action.RESTART) public ValidatedBoolean crossbowNetheriteVariant = new ValidatedBoolean();
		public ValidatedBoolean chargeBar = new ValidatedBoolean();
    }

    public static class Sword extends ConfigSection {
        public ValidatedBoolean enableCriticalCounter = new ValidatedBoolean();
        public ValidatedInt criticalCounterTimeframe = new ValidatedInt(10, 40, 1);
		public ValidatedBoolean disableVanillaCrits = new ValidatedBoolean();
        @RequiresAction(action = Action.RESTART) public ValidatedBoolean improvedSweepingEdge = new ValidatedBoolean();
        public ValidatedFloat sweepingEdgeAdditionalDamagePerMob = ConfigUtil.steppedFloat(1.0F, 10.0F, 0.0F, 0.1F, "0.##");
        public ValidatedInt maxMobAmountUsedForDamageIncrease = new ValidatedInt(10, 50, 1);
        @RequiresAction(action = Action.RESTART) public ValidatedBoolean rejectKnockback = new ValidatedBoolean();
    }

    public static class Axe extends ConfigSection {
        @RequiresAction(action = Action.RESTART) public ValidatedBoolean cripplingThrow = new ValidatedBoolean();
        public ValidatedInt cripplingThrowBleedingDuration = new ValidatedInt(120, 1200, 1);
        public ValidatedFloat cripplingThrowBaseBleedingDPS = ConfigUtil.steppedFloat(1.0F, 10.0F, 0.0F, 0.1F, "0.##");
        public ValidatedFloat cripplingThrowBleedingDPSIncreasePerLevel = ConfigUtil.steppedFloat(0.5F, 10.0F, 0.0F, 0.1F, "0.##");
        public ValidatedInt cripplingThrowBaseSlownessAmplifier = new ValidatedInt(1, 10, 1);
        public ValidatedInt cripplingThrowSlownessAmplifierIncreasePerLevel = new ValidatedInt(1, 10, 1);
        public ValidatedInt maxTimeStuckInTarget = new ValidatedInt(240, 2400, 1);
		@RequiresAction(action = Action.RESTART) public ValidatedBoolean requireLoyaltyForRecall = new ValidatedBoolean();
        public ValidatedBoolean enableCriticalCounter = new ValidatedBoolean(false);
		public ValidatedBoolean disableVanillaCrits = new ValidatedBoolean(false);
		@RequiresAction(action = Action.RESTART) public ValidatedBoolean acceptKnockback = new ValidatedBoolean();
		@RequiresAction(action = Action.RESTART) public ValidatedBoolean acceptLooting = new ValidatedBoolean();
		public ValidatedBoolean chargeBar = new ValidatedBoolean();
    }

	public static class Trident extends ConfigSection {
		@RequiresAction(action = Action.RESTART) public ValidatedBoolean improvedImpaling = new ValidatedBoolean();
		public ValidatedBoolean returnToHand = new ValidatedBoolean();
		public ValidatedBoolean returnFromVoid = new ValidatedBoolean();
		public ValidatedBoolean chargeBar = new ValidatedBoolean();
	}

    public static class Shield extends ConfigSection {
        @RequiresAction(action = Action.RESTART) public ValidatedBoolean enableBash = new ValidatedBoolean();
        public ValidatedInt bashCooldown = new ValidatedInt(8, 60, 0);
        public ValidatedInt bashShieldCooldown = new ValidatedInt(3, 60, 0);
        public ValidatedFloat bashBaseDamage = ConfigUtil.steppedFloat(0.0F, 20.0F, 0.0F, 0.5F, "0.##");
        public ValidatedFloat bashDamagePerLevel = ConfigUtil.steppedFloat(2.0F, 20.0F, 0.0F, 0.5F, "0.##");
        public ValidatedDouble bashBaseRange = ConfigUtil.steppedDouble(1.5, 8.0, 0.0, 0.25, "0.##");
        public ValidatedDouble bashRangePerLevel = ConfigUtil.steppedDouble(0.5, 4.0, 0.0, 0.25, "0.##");
        public ValidatedDouble bashBaseKnockback = ConfigUtil.steppedDouble(0.75, 5.0, 0.0, 0.25, "0.##");
        public ValidatedDouble bashKnockbackPerLevel = ConfigUtil.steppedDouble(0.75, 5.0, 0.0, 0.25, "0.##");
        public ValidatedBoolean enableParry = new ValidatedBoolean();
        public ValidatedInt parryTimeframe = new ValidatedInt(5, 20, 1);
        public ValidatedDouble parryKnockback = ConfigUtil.steppedDouble(0.5, 5.0, 0.0, 0.25, "0.##");
        public ValidatedFloat parryShieldDisableTime = ConfigUtil.steppedFloat(1.0F, 5.0F, 0.0F, 0.05F, "0.##");
        @RequiresAction(action = Action.RESTART) public ValidatedBoolean shieldNetheriteVariant = new ValidatedBoolean();
		@RequiresAction(action = Action.RESTART) public ValidatedBoolean enchantableVanillaShield = new ValidatedBoolean();
    }

	public static class BugFixes extends ConfigSection {
		public ValidatedBoolean dragonBreathDamageTypeFix = new ValidatedBoolean();
		public ValidatedBoolean enderDragonVelocityFix = new ValidatedBoolean();
		public ValidatedBoolean powerDamageFix = new ValidatedBoolean();
		public ValidatedBoolean shieldDelayFix = new ValidatedBoolean();
		public ValidatedBoolean entitySyncFix = new ValidatedBoolean();
	}

    @Override
    public void update(int deserializedVersion) {
        if (deserializedVersion == 1 && !armor.totalArmorOverrides.containsKey(Identifier.parse("enderscape:shadoline"))) {
            Map<Identifier, Integer> updated = new HashMap<>(armor.totalArmorOverrides);
            updated.put(Identifier.parse("enderscape:shadoline"), 24);
            armor.totalArmorOverrides.validateAndSet(updated);
        }
        if (deserializedVersion < 3 && shield.bashShieldCooldown.get() == 8) {
            shield.bashShieldCooldown.validateAndSet(3);
        }
    }
}

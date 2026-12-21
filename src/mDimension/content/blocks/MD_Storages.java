package mDimension.content.blocks;

import mDimension.content.MD_Fx;
import mDimension.content.MD_Items;
import mDimension.content.MD_UnitTypes;
import mDimension.entity.bullet.BallLightningBulletType;
import mDimension.world.blocks.DumpStorageBlock;
import mDimension.world.blocks.MD_TurretCoreBlock;
import mDimension.world.blocks.MD_SpawnUnitCoreBlock;
import mindustry.Vars;
import mindustry.content.Fx;
import mindustry.content.Items;
import mindustry.entities.bullet.BasicBulletType;
import mindustry.entities.bullet.BulletType;
import mindustry.entities.effect.MultiEffect;
import mindustry.gen.Sounds;
import mindustry.type.Category;
import mindustry.world.blocks.storage.StorageBlock;
import mindustry.world.meta.BuildVisibility;

import static mindustry.type.ItemStack.with;
import static mDimension.content.blocks.MD_blocks.*;
public class MD_Storages {
    static BuildVisibility core = new BuildVisibility(()->BuildVisibility.coreZoneOnly.visible()||Vars.state.isCampaign());
    public static void load(){
        //region storage
        coreSteady = new MD_TurretCoreBlock("core-steady"){{
            requirements(Category.effect, core, with(Items.silicon, 1200, MD_Items.aluminium,1500,Items.graphite,1000));
            alwaysUnlocked = true;
            hasPower = true;
            conductivePower = true;

            powerProduction = 5f;

            isFirstTier = true;
            unitType =  MD_UnitTypes.primitive;
            armor = 4;
            reload = 60f;
            health = 3500;
            itemCapacity = 6000;
            buildCostMultiplier = 1f;
            thrusterLength = 38f/4f;
            shootSound = Sounds.shootArc;
            float r = range = 8*30f;
            shootType = new BallLightningBulletType(0,0){{
                width = height = 0;
                instantDisappear = true;
                keepVelocity = false;
                collides = false;
                pierce = true;
                hittable = false;
                absorbable = false;
                removeAfterPierce = false;
                delayFrags = true;
                shockDamage = 50f;
                shockRange = r+3f;
                shockLimit=2;
                totalShockAmount = 7;
                shockEffect = new MultiEffect(Fx.chainLightning,MD_Fx.hitBulletColor(12f,8,15f));
            }};
            unitCapModifier = 30;
            size = 4;
        }};
        corePhase = new MD_TurretCoreBlock("core-phase"){{
            requirements(Category.effect, core, with(Items.silicon, 4000, MD_Items.aluminium,4000,MD_Items.al_alloy,2000,MD_Items.light_ceramic,1000));
            hasPower = true;
            conductivePower = true;
            powerProduction = 1000.01f/60f;
            unitType =  MD_UnitTypes.primitive;
            shootSound = Sounds.shootBeamPlasma;
            shootSoundVolume = 0.6f;
            researchCostMultiplier = 0.15f;
            ballRadius*=1.2f;
            lines = 6;
            armor = 6;
            health = 12000;
            reload = 90f;
            itemCapacity = 10000;
            buildCostMultiplier = 1f;
            thrusterLength = 42f/4f;
            float r = range = 8*35f;
            inaccuracy = 360f;
            shootType = new BulletType(0,0){{
                shootEffect = MD_Fx.hitBulletColor(32f,15,40f);
                instantDisappear = true;
                keepVelocity = false;
                collides = false;
                pierce = true;
                hittable = false;
                absorbable = false;
                removeAfterPierce = false;
                fragBullets = 30;
                despawnEffect = hitEffect = smokeEffect = Fx.none;
                fragVelocityMin = 0.7f;
                fragBullet = new BasicBulletType(42*8/60f,15){{
                    homingPower = 0.15f;
                    homingRange = 220;
                    homingDelay = 5f;
                    lifetime = 70f;
                    trailLength = 8;
                    width = 8;
                    height = 15;
                    trailWidth = 2f;
                    armorMultiplier = 0.8f;
                    impact = true;
                    knockback = 3;
                    splashDamage = 10f;
                    splashDamageRadius = 8f;

                    setDefault(this);
                }};
                setDefaults = false;
                fragOnDespawn = true;
            }};
            unitCapModifier = 15;
            size = 5;
        }};

        coreEngineering = new MD_SpawnUnitCoreBlock("core-engineering"){{
            requirements(Category.effect,core, with(Items.silicon, 1200, MD_Items.aluminium,1500,MD_Items.al_alloy,500));
            conductivePower = true;
            isFirstTier = true;
            researchCostMultiplier = 0.5f;
            unitType =  MD_UnitTypes.primitive;
            spawnUnitType = MD_UnitTypes.engineering_drone;
            unitAmount = 2;
            spawnRotate = 45f;
            offset = 12f;
            armor = 2;
            health = 3000;
            itemCapacity = 8000;
            buildCostMultiplier = 1.2f;
            thrusterLength = 34f/4f;
            unitCapModifier = 12;
            size = 4;
        }};

        proof_container = new StorageBlock("proof-container"){{
            requirements(Category.effect, with(MD_Items.aluminium,80, MD_Items.polymer,60));
            size = 2;
            itemCapacity = 220;
            scaledHealth = 100;
            baseExplosiveness = -100f;
            explosivenessScale = 0.015f;
            flammabilityScale = 0.1f;
            fullOverride = this.name + "-full";
        }};

        stack = new DumpStorageBlock("stack"){{
            requirements(Category.effect, with(MD_Items.aluminium,20, MD_Items.polymer,15,Items.silicon,20));
            squareSprite = false;
            buildCostMultiplier = 2;
            size = 1;
            health = 100;
            solid = false;
            fullOverride = this.name + "-full";
            itemCapacity = 40;
        }};
        //endregion
    }
}

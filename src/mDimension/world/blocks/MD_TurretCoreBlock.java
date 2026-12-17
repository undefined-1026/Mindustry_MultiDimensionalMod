package mDimension.world.blocks;

import arc.Core;
import arc.audio.Sound;
import arc.func.Boolf;
import arc.graphics.Color;
import arc.graphics.g2d.Draw;
import arc.graphics.g2d.Fill;
import arc.graphics.g2d.Lines;
import arc.math.Mathf;
import arc.math.geom.Vec2;
import arc.struct.ObjectIntMap;
import arc.struct.ObjectMap;
import arc.util.Strings;
import arc.util.Time;
import arc.util.Tmp;
import arc.util.io.Reads;
import arc.util.io.Writes;
import mDimension.entity.bullet.BallLightningBulletType;
import mDimension.tool.Drawff;
import mindustry.content.Fx;
import mindustry.entities.*;
import mindustry.entities.bullet.BasicBulletType;
import mindustry.entities.bullet.BulletType;
import mindustry.entities.bullet.LaserBulletType;
import mindustry.game.Team;
import mindustry.gen.*;
import mindustry.graphics.Drawf;
import mindustry.graphics.Layer;
import mindustry.graphics.Pal;
import mindustry.ui.Bar;
import mindustry.world.meta.Stat;
import mindustry.world.meta.StatUnit;
import mindustry.world.meta.StatValues;

import java.util.Arrays;

import static mindustry.Vars.tilesize;

public class MD_TurretCoreBlock extends MD_CoreBlock {

    public float ballRadius = 4.5f;
    public int lines = 5;
    public float powerProduction = 5f;
    public float warmupTime = 600f;
    public float range = 8*30f;
    public final int timerTarget = timers++;
    public float reload;
    public BulletType shootType = new BulletType();
    public boolean changeColorFormTeam = true,targetAir = true,targetGround = true,targetBlocks = true,targetUnderBlocks = false,targetHealing = true,predictTarget = true;
    public Boolf<Unit> unitFilter = u -> true;
    public Boolf<Building> buildingFilter = b -> targetUnderBlocks || !b.block.underBullets;
    public Units.Sortf unitSort = UnitSorts.closest;
    public boolean alwaysShooting = false;
    public float inaccuracy=0f;
    public Sound shootSound;
    public float soundPitchMin=0.8f,soundPitchMax=1.1f,shootSoundVolume=1f;
    private BulletType[]teamType = new BulletType[1];

    public MD_TurretCoreBlock(String name){
        super(name);
        outputsPower = true;
        consumesPower = false;

    }

    @Override
    public void drawPlace(int x, int y, int rotation, boolean valid) {
        super.drawPlace(x, y, rotation, valid);
        Drawf.dashCircle(x * tilesize,y* tilesize, range, Pal.placing);
    }

    @Override
    public void load() {
        super.load();
        shootType.ammoMultiplier = 1f;
        shootType.displayAmmoMultiplier = false;
    }

    @Override
    public void setStats() {
        super.setStats();
        stats.add(Stat.reload, 60f / reload, StatUnit.perSecond);
        stats.add(Stat.targetsAir, targetAir);
        stats.add(Stat.targetsGround, targetGround);

        stats.add(Stat.ammo, StatValues.ammo(ObjectMap.of(this, shootType)));
    }

    public void setBars(){
        super.setBars();

        if(hasPower && outputsPower){
            addBar("power", (md_ElectricFieoldCoreBuild entity) -> new Bar(() ->
                    Core.bundle.format("bar.poweroutput",
                            Strings.fixed(entity.getPowerProduction() * 60 * entity.timeScale(), 1)),
                    () -> Pal.powerBar,
                    ()->entity.warmup));
        }
    }
    public class md_ElectricFieoldCoreBuild extends  CoreBuild {
        public float warmup = 0f;
        public float reloadCounter = 0f;
        public Posc target = null;
        public Vec2 targetPos = new Vec2();
        public boolean wasShooting;
        @Override
        public float getPowerProduction(){
            return powerProduction * warmup;
        }
        @Override
        public void updateTile(){
            if(warmup<1f){
                warmup+= delta()/warmupTime;
                warmup = warmup>1f?1:warmup;
            }
            if(!validateTarget()) target = null;

            if(timer(timerTarget,20)){
                findTarget();
            }
            if(reloadCounter<=reload)reloadCounter += delta() * warmup;
            wasShooting = false;
            if(validateTarget()){
                boolean canShoot;
                //default AI behavior
                targetPosition(target);

                if(Float.isNaN(rotation)) rotation = 0;
                canShoot = within(target, range() + (target instanceof Sized hb ? hb.hitSize()/1.9f : 0f));

                float targetRot = angleTo(targetPos);

                if(!alwaysShooting && canShoot){
                    wasShooting = true;
                    updateShooting();
                }
            }else{
                target = null;
            }

            if(alwaysShooting){
                wasShooting = true;
                updateShooting();
            }
        }
        float range(){
            return MD_TurretCoreBlock.this.range;
        }
        public void targetPosition(Posc pos){
            if(pos == null) return;
            BulletType bullet = bulletType();

            var offset = Tmp.v1.setZero();


            if(predictTarget && bullet.speed >= 0.01f){
                targetPos.set(Predict.intercept(this, pos, offset.x, offset.y, bullet.speed));
            }else{
                targetPos.set(pos);
            }

            if(targetPos.isZero()){
                targetPos.set(pos);
            }
        }

        BulletType bulletType(){
            if(!changeColorFormTeam)return shootType;
            if(teamType.length<=this.team.id){
                teamType = Arrays.copyOf(teamType,team.id+1);
            }
            if(teamType[this.team.id] == null){
                var b = shootType.copy();
                setColorOfBullet(b,team.color);
                teamType[team.id] = b;
            }
            return teamType[team.id];
        }

        void setColorOfBullet(BulletType b,Color color){
            if(b == null)return;
            b.hitColor = b.trailColor = color;
            if(b instanceof BasicBulletType bb)bb.backColor = color;
            if(b instanceof LaserBulletType bb)bb.colors =new Color[]{color.cpy().mul(1f, 1f, 1f, 0.4f), color, Color.white};
            setColorOfBullet(b.fragBullet = (b.fragBullet == null?null:b.fragBullet.copy()),color);
            setColorOfBullet(b.intervalBullet = (b.intervalBullet == null?null:b.intervalBullet.copy()),color);
        }
        protected boolean validateTarget(){
            return !Units.invalidateTarget(target, canHeal() ? Team.derelict : team, x, y);
        }
        void updateShooting(){
            if(reloadCounter >= reload){
                BulletType type = bulletType();

                shoot(type);

                reloadCounter %= reloadCounter;
            }
        };
        void shoot(BulletType type){
            if(dead) return;

            float shootAngle = this.angleTo(targetPos) + Mathf.range(inaccuracy + type.inaccuracy);


            //TODO aimX / aimY for multi shot turrets?
            type.create(this, team, x, y, shootAngle, -1f, 1f , 1, null, null, targetPos.x, targetPos.y);

            if(type.shootEffect!=null)type.shootEffect.at(x, y, rotation, type.hitColor);
            if(type.smokeEffect!=null)type.smokeEffect.at(x, y, rotation, type.hitColor);
            (type.shootSound != Sounds.none ? type.shootSound : shootSound).at(x, y, Mathf.random(soundPitchMin, soundPitchMax), shootSoundVolume);

        }
        protected Posc findEnemy(float range){
            var ammo = bulletType();
            Units.Sortf sort = ammo.unitSort != UnitSorts.closest ? ammo.unitSort : unitSort;
            if(targetAir && !targetGround){
                return Units.bestEnemy(team, x, y, range, e -> !e.dead() && !e.isGrounded() && unitFilter.get(e), sort);
            }else{
                boolean buildings = targetGround && targetBlocks && (ammo == null || ammo.targetBlocks), missiles = ammo == null || ammo.targetMissiles;
                return Units.bestTarget(team, x, y, range,
                        e -> !e.dead() && unitFilter.get(e) && (e.isGrounded() || targetAir) && (!e.isGrounded() || targetGround) && (missiles || !(e instanceof TimedKillc)),
                        b -> buildings && buildingFilter.get(b), sort);
            }
        }

        protected void findTarget(){
            float trackRange = range;

            target = findEnemy(range);
            //find another target within the tracking range, but only if there's nothing else (always prioritize standard target)
            if(!Mathf.equal(trackRange, range) && target == null){
                target = findEnemy(trackRange);
            }

            if(target == null && canHeal()){
                target = Units.findAllyTile(team, x, y, range, b -> b.damaged() && b != this);
            }
        }

        protected boolean canHeal(){
            return targetHealing && bulletType().collidesTeam && bulletType().heals();
        }


        @Override
        public void draw(){
            super.draw();
            if(team == Team.derelict)return;
            float rad = warmup<0.99f?(float) (ballRadius*Math.pow(Math.sin(warmup*Math.PI/2),0.8f)):ballRadius;
            rad += Mathf.sin(Time.time/60,1f,0.25f);
            Draw.z(Layer.effect-1f);
            Draw.color(this.team.color,Color.white,0.1f);
            Draw.alpha(1F);
            Fill.circle(x,y,rad);
            if(rad>0.1f) Drawff.prominence(
                    id,
                    x,y,
                    12,12,rad*1.4f,
                    rad*1.2f,rad,6);
            Lines.stroke(warmup*4.5f/ballRadius);
            for(int i = 0;i<lines;i++){
                Lines.arc(x,y,rad*1.22f,1f/(lines+1.5f),(Time.time)/3 + i*(360f/lines));
            }
//            if(Time.progress%15<=Time.delta&&!Vars.state.isPaused()){
//                md_Fx.leakage.at(x,y,0,team.color.cpy().a(0.9f),new float[]{rad,rad,1});
//            }
            Draw.color(Color.white.cpy().lerp(this.team.color, 0.4F));
            Fill.circle(x,y,rad*0.6f);


        }

        @Override
        public void drawSelect() {
            super.drawSelect();
            Drawf.dashCircle(x,y, range,Pal.placing);
        }

        @Override
        public void write(Writes write){
            super.write(write);
            write.f(warmup);
            write.f(reloadCounter);
        }

        @Override
        public void read(Reads read, byte revision){
            super.read(read, revision);
            warmup = read.f();
            reloadCounter = read.f();

        }
    }
}

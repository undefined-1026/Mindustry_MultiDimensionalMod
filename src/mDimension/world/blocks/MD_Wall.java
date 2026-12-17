package mDimension.world.blocks;

import arc.audio.Sound;
import arc.graphics.Color;
import arc.math.Mathf;
import arc.struct.ObjectMap;
import mDimension.meta.MD_Stat;
import mindustry.entities.Lightning;
import mindustry.entities.bullet.BulletType;
import mindustry.gen.Bullet;
import mindustry.gen.Posc;
import mindustry.gen.Sounds;
import mindustry.graphics.Pal;
import mindustry.world.blocks.defense.Wall;
import mindustry.world.meta.Stat;
import mindustry.world.meta.StatUnit;
import mindustry.world.meta.StatValues;

public class MD_Wall extends Wall {
    public float bulletChance = -1f;
    public BulletType bulletType;
    public Sound sound = Sounds.none;
    public float inheritSpeed = -1f;
    /// 子弹生成方向为反射角
    public boolean spatter = false;
    public MD_Wall(String name) {
        super(name);
    }

    @Override
    public void setStats(){
        super.setStats();
        if(bulletChance > 0f && bulletType!=null){
            stats.add(MD_Stat.bulletchance, bulletChance * 100f, StatUnit.percent);
            stats.add(Stat.ammo, StatValues.ammo(ObjectMap.of(this, bulletType)));
        }
    }

    @Override
    public void load() {
        super.load();
        bulletType.displayAmmoMultiplier = false;
    }

    public class MD_WallBuild extends WallBuild{
        @Override
        public boolean collision(Bullet bullet){
            super.collision(bullet);
            //deflect bullets if necessary
            if(bulletChance>0f){
                if(Mathf.chance(bulletChance)) {
                    var target = bullet.owner();

                    var b = bulletType.create(this, team, bullet.x, bullet.y, bullet.rotation(), -1f, 1f, 1, null, null,-1,-1);
                    b.trns(-bullet.vel.x, -bullet.vel.y);
                    if(inheritSpeed>0f){
                        b.vel.setLength2(bullet.vel.len2() * inheritSpeed * inheritSpeed);
                    }
                    if (!spatter) {
                        float shootAngle;
                        if (target == null) {
                            shootAngle = this.angleTo(bullet);
                        } else if (target instanceof Posc p) {
                            shootAngle = this.angleTo(p);
                            b.aimX(p.x());
                            b.aimY(p.y());
                        } else {
                            shootAngle = Mathf.random(360f);
                        }
                        b.rotation(shootAngle);
                    } else {
                        float penX = Math.abs(x - bullet.x), penY = Math.abs(y - bullet.y);
                        if (penX > penY) {
                            b.vel.x *= -1;
                        } else {
                            b.vel.y *= -1;
                        }
                    }
                }
            }
            return true;
        }
    }
}

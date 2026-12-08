package mDimension.world.blocks;

import arc.Core;
import arc.graphics.Blending;
import arc.graphics.g2d.Draw;
import arc.graphics.g2d.TextureRegion;
import arc.math.Mathf;
import mindustry.Vars;
import mindustry.content.Fx;
import mindustry.content.UnitTypes;
import mindustry.gen.*;
import mindustry.graphics.Drawf;
import mindustry.graphics.Layer;
import mindustry.type.UnitType;
import mindustry.world.Block;
import mindustry.world.blocks.storage.CoreBlock;
import mindustry.world.meta.BlockGroup;

import static mindustry.Vars.*;

public class MD_TemporaryUnitConstructor extends Block {
    public TextureRegion top,glow;
    public float buildTime = 60f;
    public UnitType unitType = UnitTypes.flare;
    public MD_TemporaryUnitConstructor(String name) {
        super(name);
        update = true;
        group = BlockGroup.units;
        canOverdrive = false;
    }

    @Override
    public void load() {
        super.load();
        top = Core.atlas.find(name+"-top");
        glow = Core.atlas.find(name+"-glow");
    }

    public class MD_TemporaryUnitConstructorBuild extends Building{
        public float progress=0;
        public float lightWarmup=0;
        public float buildWarmup=0;
        public float time=0;

        @Override
        public float progress() {
            return progress;
        }

        @Override
        public float totalProgress() {
            return time;
        }

        @Override
        public void updateTile() {
            if(progress<1f && efficiency>0.01f){
                buildWarmup = Mathf.approachDelta(buildWarmup,1f,1/60f);
                progress += getProgressIncrease(buildTime);
            }else{
                buildWarmup = Mathf.approachDelta(buildWarmup,0,1/60f);
            }
            if (progress>=1f){
                lightWarmup = Mathf.approachDelta(lightWarmup,1f,1/60f);
            }else{
                lightWarmup = Mathf.approachDelta(lightWarmup,0,1/60f);
            }
            time+=edelta();
        }

        @Override
        public boolean canControlSelect(Unit player){
            return player.isPlayer() && progress>=1f;
        }

        @Override
        public void onControlSelect(Unit unit){
            if(!unit.isPlayer() || progress<1f) return;
            Player player = unit.getPlayer();

            Fx.spawn.at(player);
            if(net.client() && player == Vars.player){
                control.input.controlledType = null;
            }

            player.clearUnit();
            player.deathTimer = Player.deathDelay + 1f;

            requestSpawn(player);
            consume();
            progress=0f;
        }

        public void requestSpawn(Player player){
            //do not try to respawn in unsupported environments at all
            if(!unitType.supportsEnv(state.rules.env)) return;

            if (Vars.net.server() || !Vars.net.active()) {
                UnitType spawnType = unitType;
                if(this.wasVisible){
                    Fx.spawn.at(this);
                }

                player.set(this);

                if(!net.client()){
                    Unit unit = spawnType.create(tile.team());
                    //reset reload so that the player can't shoot immediately
                    for(var mount : unit.mounts){
                        mount.reload = mount.weapon.reload;
                    }
                    unit.set(this);
                    unit.rotation(90f);
                    unit.impulse(0f, 3f);
                    unit.spawnedByCore(true);
                    unit.controller(player);
                    unit.add();
                }

                if(state.isCampaign() && player == Vars.player){
                    spawnType.unlock();
                }
            }
        }

        @Override
        public void draw() {
            super.draw();

            if(buildWarmup>0.01f){
                Draw.draw(Layer.blockOver, () -> {
                    Drawf.construct(this, unitType,90f, progress,buildWarmup * efficiency,time);
                });
            }else{
                Draw.z(Layer.blockOver);
                unitType.drawSoftShadow(x,y,0,1f);
                Draw.rect(unitType.fullIcon,x,y,90f);
            }
            Draw.z(Layer.blockOver+0.1f);

            if(top.found())Draw.rect(top,x,y);

            if(glow.found()) {
                Draw.blend(Blending.additive);
                Draw.rect(glow, x, y, rotdeg());
                Draw.blend();
            }
        }
    }
}

package mDimension.world.blocks;

import arc.Core;
import arc.graphics.Blending;
import arc.graphics.g2d.Draw;
import arc.graphics.g2d.TextureRegion;
import arc.math.Mathf;
import arc.struct.Seq;
import arc.util.Strings;
import arc.util.io.Reads;
import arc.util.io.Writes;
import mindustry.Vars;
import mindustry.content.Fx;
import mindustry.content.UnitTypes;
import mindustry.gen.*;
import mindustry.graphics.Drawf;
import mindustry.graphics.Layer;
import mindustry.graphics.Pal;
import mindustry.type.UnitType;
import mindustry.ui.Bar;
import mindustry.world.Block;
import mindustry.world.blocks.storage.CoreBlock;
import mindustry.world.meta.BlockGroup;
import mindustry.world.meta.Stat;
import mindustry.world.meta.StatUnit;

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

    @Override
    public void setStats() {
        super.setStats();
        stats.add(Stat.productionTime,buildTime/60f, StatUnit.seconds);
    }

    @Override
    protected TextureRegion[] icons() {
        return (new Seq<TextureRegion>()).addAll(super.icons()).add(top).toArray(TextureRegion.class);
    }

    @Override
    public void setBars() {
        super.setBars();
        addBar("progress",b->
                new Bar(
                        ()->Core.bundle.format("bar.progress",(int)Math.min(100f,b.progress()*100f)),
                        ()-> Pal.accent,
                        b::progress
                )
                );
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

        @Override
        public void write(Writes w) {
            super.write(w);
            w.f(progress);
        }

        @Override
        public void read(Reads r, byte revision) {
            super.read(r, revision);
            progress = r.f();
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

            Draw.draw(Layer.blockOver, () -> {
                Draw.alpha(progress);
                Drawf.construct(this, unitType,0, progress,buildWarmup * efficiency,time);
            });
            Draw.z(Layer.blockOver+0.1f);

            if(top.found())Draw.rect(top,x,y);

            if(glow.found() && lightWarmup>0.01f){
                Draw.alpha(lightWarmup);
                Draw.blend(Blending.additive);
                Draw.rect(glow, x, y, rotdeg());
                Draw.blend();
            }
        }
    }
}

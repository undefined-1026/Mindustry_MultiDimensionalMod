package mDimension.core;

import arc.Core;
import arc.Events;
import arc.graphics.Color;
import arc.graphics.Texture;
import arc.graphics.g2d.Draw;
import arc.graphics.gl.*;
import arc.struct.Seq;
import arc.util.pooling.Pool;
import mindustry.Vars;
import mindustry.game.EventType;

import static arc.Core.graphics;
import static arc.Core.settings;
//*参考了eu**/
public class MDRenderer {
    public static MDRenderer renderer;

    private FrameBuffer invBuffer;
    private FrameBuffer invBuffer2;
    private FrameBuffer holeBuffer;
   // private Texture sample;
    private Seq<Hole> holes = new Seq<>();
    private Pool<Hole> holePool = new Pool<Hole>() {
        @Override
        protected Hole newObject() {
            return new Hole();
        }

        @Override
        protected void reset(Hole o) {
            o.radius = 10;
            o.x = o.y = o.strength = 0;
        }
    };
    public static final float extBloomLayer = 42f;

    public static void addHole(float x,float y,float str,float rad){
        renderer.holes.add(renderer.holePool.obtain().init(x,y,str,rad));
    }
//Vars.renderer
    public static Well well;
    protected MDRenderer(){
        if(!Vars.headless) {
            invBuffer = new FrameBuffer();
            invBuffer2 = new FrameBuffer();
            holeBuffer = new FrameBuffer();
            well = new Well();
            well.init();
            Events.run(EventType.Trigger.draw, this::renderer);
        }
    }
    public static void init(){
        if(renderer == null) renderer = new MDRenderer();
    }

    public void renderer(){
        BeamRenderer.renderer();

        if(!settings.getBool("pixelate") && settings.getBool("bloom")){
            Draw.draw(extBloomLayer-0.01f, () -> {
                Vars.renderer.bloom.capture();
            });

            Draw.draw(extBloomLayer+1.01f, () -> {
                Vars.renderer.bloom.render();
            });

//            Draw.drawRange(212f,well::capture,well::render);
//            Draw.draw(-12 ,()->{
//                invBuffer.resize(Core.graphics.getWidth(), Core.graphics.getHeight());
//                invBuffer.begin(Color.clear);
//                holeBuffer.resize(Core.graphics.getWidth(), Core.graphics.getHeight());
//                holeBuffer.begin(Color.clear);
//                Draw.rect();
//            });

//            Draw.drawRange(211,0.2f,()->{
//                invBuffer.end();
//                invBuffer2.resize(Core.graphics.getWidth(), Core.graphics.getHeight());
//                invBuffer2.begin(Color.clear);
//            },()->{
//                MDShaders.invert.teakSample = invBuffer.getTexture();
//                invBuffer2.end();
//                invBuffer2.blit(MDShaders.invert);
//            });
//            Draw.draw(140.1f,()->{
//                holeBuffer.end();
//                MDShaders.hole.setOfSeq(holes);
//                holeBuffer.blit(MDShaders.hole);
//                renderer.holePool.freeAll(holes);
//            });
        }

        holes.clear();
    }

    public static class Well{

        private Shader shader;
        private FrameBuffer buffer;

        private boolean capturing = false;

        public void init(){
            buffer = new FrameBuffer();
            shader = MDShaders.well;
            //shader.apply();
        }
        public void capture(){
            if(!capturing){
                capturing = true;
                buffer.resize(Core.graphics.getWidth(), Core.graphics.getHeight());
                buffer.begin(Color.clear);
            }
        }

        public void render(){
            if(capturing){
                capturing = false;
                buffer.end();
            }
            buffer.blit(shader);

            buffer.begin();
            Draw.rect();
            buffer.end();
        }
    }
    public static class Hole{
        public float x,y,strength,radius;
        public Hole() {
        }
        public Hole(float x, float y, float strength, float radius) {
            this.x = x;
            this.y = y;
            this.strength = strength;
            this.radius = radius;
        }

        public Hole init(float x, float y, float strength, float radius){
            this.x = x;
            this.y = y;
            this.strength = strength;
            this.radius = radius;
            return this;
        }
    }

}
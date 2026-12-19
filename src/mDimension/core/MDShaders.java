package mDimension.core;

import arc.graphics.gl.Shader;
import mindustry.graphics.Shaders;

public class MDShaders {
    public static InvertColorShader invert;
    public static HoleShader hole;
    public static void init(){
        invert = new InvertColorShader("invert");
        hole = new HoleShader("gravitation-lens");
    }
}

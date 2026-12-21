package mDimension.content;

import arc.Core;
import mindustry.game.Team;
import mindustry.gen.Icon;
import mindustry.graphics.MultiPacker;
import mindustry.type.Planet;
import mindustry.type.SectorPreset;

public class MD_SectorPresets {
    public static SectorPreset starting_point,marginal_outpost,halo_canyon,roaring_peaks
            //crystallization_oil_rift
            ;
    public static void load(){
        starting_point = new MD_SectorPreset("starting-point", MD_Planets.depicilon,0){{
            alwaysUnlocked = true;
            difficulty = 2;
            captureWave = 23;
            noLighting = true;
        }};

        marginal_outpost = new MD_SectorPreset("marginal-outpost", MD_Planets.depicilon,35){{
            difficulty = 3;
        }};

        halo_canyon = new MD_SectorPreset("halo-canyon",MD_Planets.depicilon,37){{
            difficulty = 5;
            captureWave = 35;
        }};

        roaring_peaks = new MD_SectorPreset("roaring-peaks",MD_Planets.depicilon,1){{
            difficulty = 4;

        }};

//        crystallization_oil_rift = new MD_SectorPreset("crystallization-oil-rift", MD_Planets.depicilon,171){{
//            difficulty = 4;
//        }};
    }

    static class MD_SectorPreset extends SectorPreset{

        public MD_SectorPreset(String name, Planet planet, int sector) {
            super(name, planet, sector);
        }

        @Override
        public void createIcons(MultiPacker packer){
            super.createIcons(packer);

            if(outline && Core.atlas.has(name)){
                makeOutline(MultiPacker.PageType.ui, packer, Core.atlas.find(name), false, outlineColor, outlineRadius, outlineRadius);
            }
        }

        @Override
        public void loadIcon(){
            if(Icon.terrain != null){
                uiIcon = fullIcon = Core.atlas.find(name, Icon.terrain.getRegion());
            }
        }

    }
}

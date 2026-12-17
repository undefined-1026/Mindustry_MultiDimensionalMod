package mDimension.content.building;
import mDimension.content.MD_Items;
import mDimension.entity.bullet.RefractedLaserBulletType;
import mDimension.world.blocks.MD_Wall;
import mindustry.content.Items;
import mindustry.type.Category;
import mindustry.world.blocks.defense.AutoDoor;
import mindustry.world.blocks.defense.Door;
import mindustry.world.blocks.defense.Wall;

import static mDimension.content.building.MD_blocks.*;
import static mindustry.type.ItemStack.with;

public class MD_Walls {
    public static void load(){
        //region wall
        small_al_alloy_door = new AutoDoor("small-al-alloy-door"){{
            requirements(Category.defense,with(MD_Items.al_alloy,6 ,Items.silicon,20));
            scaledHealth = 750f;
            armor = 7;
        }};
        al_alloy_door = new AutoDoor("al-alloy-door"){{
            requirements(Category.defense,with(MD_Items.al_alloy,24, Items.silicon,20));
            scaledHealth = 750f;
            armor = 7;
            size = 2;
        }};
        aluminium_wall = new Wall("aluminium-wall"){{
            requirements(Category.defense,with(MD_Items.aluminium,6));
            scaledHealth = 550f;
            armor = 1;
            researchCost = with( MD_Items.aluminium, 20);

        }};
        aluminium_wall_large = new Wall("aluminium-wall-large"){{
            requirements(Category.defense,with(MD_Items.aluminium,24));
            scaledHealth = 550f;
            armor = 1;
            size = 2;
            researchCost = with( MD_Items.aluminium, 80);

        }};

        al_alloy_wall = new Wall("al-alloy-wall"){{
            requirements(Category.defense,with(MD_Items.al_alloy,6));
            scaledHealth = 750f;
            armor = 8;
            researchCost = with( MD_Items.al_alloy, 200);

        }};
        al_alloy_wall_large = new Wall("al-alloy-wall-large"){{
            requirements(Category.defense,with(MD_Items.al_alloy,24));
            scaledHealth = 750f;
            armor = 8;
            size = 2;
            researchCost = with( MD_Items.al_alloy, 1000);

        }};

        light_ceramic_wall = new MD_Wall("light-ceramic-wall"){{
            requirements(Category.defense,with(MD_Items.light_ceramic,6));
            scaledHealth = 650;
            armor = 15;
            bulletChance = 0.06f;
            bulletType = new RefractedLaserBulletType(){{
                damage = 120;
                pierceCap = 5;
            }};
        }};
        light_ceramic_wall_large = new MD_Wall("light-ceramic-wall-large"){{
            requirements(Category.defense,with(MD_Items.light_ceramic,24));
            scaledHealth = 650;
            armor = 15;
            size = 2;
            bulletChance = 0.06f;
            bulletType = ((MD_Wall)light_ceramic_wall).bulletType;
        }};
        //endregion
    }
}

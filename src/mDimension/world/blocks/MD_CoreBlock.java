package mDimension.world.blocks;

import arc.Core;
import arc.graphics.g2d.TextureRegion;
import mindustry.game.Team;
import mindustry.gen.Unit;
import mindustry.graphics.MultiPacker;
import mindustry.world.blocks.storage.CoreBlock;

public class MD_CoreBlock extends CoreBlock {

    public MD_CoreBlock(String name) {
        super(name);
        squareSprite = false;
        fullOverride = this.name + "-private";
    }

    @Override
    protected TextureRegion[] icons() {
        TextureRegion r = (TextureRegion)(this.variants > 0 ? Core.atlas.find(this.name + "1") : this.region);
        return this.teamRegion.found() ? new TextureRegion[]{r, this.teamRegions[Team.sharded.id]} : new TextureRegion[]{r};
    }

    @Override
    public void createIcons(MultiPacker packer) {
        super.createIcons(packer);
    }
}

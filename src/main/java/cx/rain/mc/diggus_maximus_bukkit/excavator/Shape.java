package cx.rain.mc.diggus_maximus_bukkit.excavator;

import cx.rain.mc.diggus_maximus_bukkit.excavator.spread.*;
import lombok.Getter;

@Getter
public enum Shape {
    NONE(new NoShapeSpreadStrategy()),
    HORIZONTAL_LAYER(new HorizontalLayerSpreadStrategy()),
    LAYER(new LayerSpreadStrategy()),
    HOLE(new HoleSpreadStrategy()),
    ONE_BY_TWO(new OneByTwoSpreadStrategy()),
    ONE_BY_TWO_TUNNEL(new OneByTwoTunnelSpreadStrategy()),
    THREE_BY_THREE(new ThreeByThreeSpreadStrategy()),
    THREE_BY_THREE_TUNNEL(new ThreeByThreeTunnelSpreadStrategy()),
    ;

    private final ISpreadStrategy spreadStrategy;

    Shape(ISpreadStrategy spreadStrategy) {
        this.spreadStrategy = spreadStrategy;
    }
}

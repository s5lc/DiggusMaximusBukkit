package cx.rain.mc.diggus_maximus_bukkit.network.v1;

import cx.rain.mc.diggus_maximus_bukkit.excavator.Shape;

public class V1ShapeHelper {
    public static Shape getShape(int id) {
        return switch (id) {
            case -1 -> Shape.NONE;
            case 0 -> Shape.HORIZONTAL_LAYER;
            case 1 -> Shape.LAYER;
            case 2 -> Shape.HOLE;
            case 3 -> Shape.ONE_BY_TWO;
            case 4 -> Shape.ONE_BY_TWO_TUNNEL;
            case 5 -> Shape.THREE_BY_THREE;
            case 6 -> Shape.THREE_BY_THREE_TUNNEL;
            default -> throw new IllegalArgumentException("Unknown shape id: " + id);
        };
    }

    public static int getShapeId(Shape shape) {
        return switch (shape) {
            case Shape.NONE -> -1;
            case Shape.HORIZONTAL_LAYER -> 0;
            case Shape.LAYER -> 1;
            case Shape.HOLE -> 2;
            case Shape.ONE_BY_TWO -> 3;
            case Shape.ONE_BY_TWO_TUNNEL -> 4;
            case Shape.THREE_BY_THREE -> 5;
            case Shape.THREE_BY_THREE_TUNNEL -> 6;
        };
    }
}

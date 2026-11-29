package net.awyvrix.virtual;

import net.minecraft.core.Direction;

import java.util.EnumMap;
import java.util.Map;

public class VirtualPartContainer {
    private final Map<Direction, VirtualPart> parts = new EnumMap<>(Direction.class);

    public boolean has(Direction side) {
        return parts.containsKey(side);
    }

    public VirtualPart get(Direction side) {
        return parts.get(side);
    }

    public void set(Direction side, VirtualPart part) {
        parts.put(side, part);
    }

    public void remove(Direction side) {
        parts.remove(side);
    }
}
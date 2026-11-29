package net.awyvrix.genetics.content.data.custom;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

public record Health(int freshness, int freezeTime, long frozenAt) {
    public static final Codec<Health> CODEC = RecordCodecBuilder.create(i -> i.group(
            Codec.intRange(0, 100).fieldOf("freshness").forGetter(Health::freshness),
            Codec.intRange(0, 100).fieldOf("freezeTime").forGetter(Health::freezeTime),
            Codec.LONG.fieldOf("frozenAt").forGetter(Health::frozenAt)
    ).apply(i, Health::new));

    public Health increaseFreshness(int v) {
        int next = Math.clamp(freshness + v, 0, 100);
        return new Health(next, freezeTime, frozenAt);
    }

    public Health increaseFreezeTime(int v, long tick) {
        int next = Math.clamp(freezeTime + v, 0, 100);
        if (v > 0) return new Health(freshness, next, tick);
        return new Health(freshness, next, frozenAt);
    }

    public Health update(long currentTick) {
        if (frozenAt == -1) {
            if (freezeTime == 0) return increaseFreshness(-1);
            return increaseFreezeTime(-1, currentTick);
        }
        long elapsedTicks = Math.max(0, currentTick - frozenAt);
        int s = (int) (elapsedTicks / 100L);
        int freezeDelta = freezeTime - s;

        if (freezeDelta < 0) {
            int newFreshness = Math.max(0, freshness + freezeDelta);
            return new Health(newFreshness, 0, -1L);
        } else {
            return new Health(freshness, freezeDelta, currentTick);
        }
    }
}
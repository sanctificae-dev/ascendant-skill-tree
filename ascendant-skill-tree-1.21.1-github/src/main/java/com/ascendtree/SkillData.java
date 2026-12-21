package com.ascendtree;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

import java.util.Arrays;
import java.util.List;

/** Everything saved for one player. */
public class SkillData {
    public static final int MAX_LEVEL = 250;
    public static final int MAX_ASCENSION = 8;

    public int level;
    public int xp;
    public int ascension;
    public final int[] ranks = new int[Skill.values().length];

    public static final Codec<SkillData> CODEC = RecordCodecBuilder.create(i -> i.group(
            Codec.INT.fieldOf("level").forGetter((SkillData d) -> d.level),
            Codec.INT.fieldOf("xp").forGetter((SkillData d) -> d.xp),
            Codec.INT.fieldOf("ascension").forGetter((SkillData d) -> d.ascension),
            Codec.INT.listOf().fieldOf("ranks").forGetter((SkillData d) -> Arrays.stream(d.ranks).boxed().toList())
    ).apply(i, SkillData::of));

    public static final StreamCodec<ByteBuf, SkillData> STREAM_CODEC = ByteBufCodecs.fromCodec(CODEC);

    private static SkillData of(int level, int xp, int ascension, List<Integer> ranks) {
        SkillData d = new SkillData();
        d.level = Math.clamp(level, 0, MAX_LEVEL);
        d.xp = Math.max(0, xp);
        d.ascension = Math.clamp(ascension, 0, MAX_ASCENSION);
        for (int n = 0; n < Math.min(ranks.size(), d.ranks.length); n++) {
            d.ranks[n] = Math.clamp(ranks.get(n), 0, Skill.MAX_RANK);
        }
        return d;
    }

    public SkillData copy() {
        return of(level, xp, ascension, Arrays.stream(ranks).boxed().toList());
    }

    public int spent() {
        return Arrays.stream(ranks).sum();
    }

    public int points() {
        return Math.max(0, level - spent());
    }

    public int xpForNext() {
        return 10 + level / 5 + ascension * 4;
    }

    public boolean unlocked(Skill s) {
        return s.parent < 0 || ranks[s.parent] >= Skill.REQUIRED_PARENT_RANK;
    }

    public boolean treeFull() {
        return spent() >= Skill.values().length * Skill.MAX_RANK;
    }

    public boolean canAscend() {
        return ascension < MAX_ASCENSION && treeFull();
    }

    public void addXp(int amount) {
        if (level >= MAX_LEVEL) return;
        xp += amount;
        while (level < MAX_LEVEL && xp >= xpForNext()) {
            xp -= xpForNext();
            level++;
        }
        if (level >= MAX_LEVEL) xp = 0;
    }

    public boolean buy(Skill s, int amount) {
        int n = Math.min(amount, Math.min(points(), Skill.MAX_RANK - ranks[s.ordinal()]));
        if (n <= 0 || !unlocked(s)) return false;
        ranks[s.ordinal()] += n;
        return true;
    }

    public void ascend() {
        ascension++;
        level = 0;
        xp = 0;
        Arrays.fill(ranks, 0);
    }
}

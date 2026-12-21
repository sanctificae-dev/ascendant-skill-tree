package com.ascendtree;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

public final class Network {
    /** Client's copy of its own data. Holds no client-only classes, so servers can load it. */
    public static SkillData clientData = new SkillData();

    public record Sync(SkillData data) implements CustomPacketPayload {
        public static final Type<Sync> TYPE = new Type<>(AscendTree.id("sync"));
        public static final StreamCodec<ByteBuf, Sync> CODEC =
                StreamCodec.composite(SkillData.STREAM_CODEC, Sync::data, Sync::new);

        @Override
        public Type<Sync> type() {
            return TYPE;
        }
    }

    /** skill = -1 means Ascend. */
    public record Action(int skill, int amount) implements CustomPacketPayload {
        public static final Type<Action> TYPE = new Type<>(AscendTree.id("action"));
        public static final StreamCodec<ByteBuf, Action> CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_INT, Action::skill, ByteBufCodecs.VAR_INT, Action::amount, Action::new);

        @Override
        public Type<Action> type() {
            return TYPE;
        }
    }

    public static void register(RegisterPayloadHandlersEvent event) {
        var registrar = event.registrar("1");
        // copy(): singleplayer passes the object directly between threads
        registrar.playToClient(Sync.TYPE, Sync.CODEC, (p, ctx) -> clientData = p.data().copy());
        registrar.playToServer(Action.TYPE, Action.CODEC, (p, ctx) -> {
            if (ctx.player() instanceof ServerPlayer player) handle(player, p);
        });
    }

    public static void sync(ServerPlayer player) {
        PacketDistributor.sendToPlayer(player, new Sync(player.getData(AscendTree.DATA).copy()));
    }

    private static void handle(ServerPlayer player, Action action) {
        if (!player.isAlive()) return;
        SkillData data = player.getData(AscendTree.DATA);
        if (action.skill() == -1) {
            if (!data.canAscend()) return;
            data.ascend();
            Effects.apply(player);
            player.setHealth(player.getMaxHealth());
            player.serverLevel().playSound(null, player.blockPosition(),
                    SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, SoundSource.PLAYERS, 1f, 1f);
            player.server.getPlayerList().broadcastSystemMessage(Component.translatable(
                    "message.ascendtree.ascended", player.getDisplayName(), data.ascension), false);
        } else if (action.skill() >= 0 && action.skill() < Skill.values().length) {
            if (data.buy(Skill.values()[action.skill()], action.amount())) Effects.apply(player);
        }
        sync(player);
    }
}

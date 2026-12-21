package com.ascendtree;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerXpEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import java.util.function.BiConsumer;

/** XP gain, the eight Ascension perks, syncing and admin commands. */
@EventBusSubscriber(modid = AscendTree.ID)
public final class ServerEvents {

    @SubscribeEvent
    static void onXp(PlayerXpEvent.XpChange event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || event.getAmount() <= 0) return;
        SkillData data = player.getData(AscendTree.DATA);
        int before = data.level;
        double scholar = data.ascension >= 1 ? 1.25 : 1.0;
        data.addXp((int) Math.ceil(Math.min(100000, event.getAmount()) * scholar * AscendTree.XP_MULTIPLIER.get()));
        if (data.level > before) {
            player.displayClientMessage(Component.translatable("message.ascendtree.level", data.level), true);
        }
        Network.sync(player);
    }

    @SubscribeEvent
    static void onTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || !player.isAlive()
                || player.tickCount % 100 != 0) return;
        int a = player.getData(AscendTree.DATA).ascension;
        if (a >= 2) player.heal(1f);
    }

    @SubscribeEvent
    static void onIncomingDamage(LivingIncomingDamageEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        int a = player.getData(AscendTree.DATA).ascension;
        if ((a >= 4 && event.getSource().is(DamageTypeTags.IS_FIRE))
                || (a >= 5 && event.getSource().is(DamageTypeTags.IS_FALL))
                || (a >= 6 && event.getSource().is(DamageTypeTags.IS_DROWNING))) {
            event.setCanceled(true);
        } else if (a >= 7 && !event.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            event.setAmount(event.getAmount() * 0.85f);
        }
    }

    @SubscribeEvent
    static void onDamageDealt(LivingDamageEvent.Post event) {
        if (event.getSource().getEntity() instanceof ServerPlayer player && player != event.getEntity()
                && player.isAlive() && player.getData(AscendTree.DATA).ascension >= 3) {
            player.heal(event.getNewDamage() * 0.05f);
        }
    }

    private static final String UNDYING_READY = "ascendtree.undyingReady";

    /** Ascension 8: survive a lethal hit once every 5 minutes. */
    @SubscribeEvent
    static void onDeath(LivingDeathEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)
                || player.getData(AscendTree.DATA).ascension < 8
                || event.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY)) return;
        long now = player.server.overworld().getGameTime();
        if (now < player.getPersistentData().getLong(UNDYING_READY)) return;
        player.getPersistentData().putLong(UNDYING_READY, now + 20 * 60 * 5);
        event.setCanceled(true);
        player.setHealth(player.getMaxHealth() / 2);
        player.clearFire();
        player.level().broadcastEntityEvent(player, (byte) 35); // totem animation
    }

    @SubscribeEvent
    static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        refresh(event.getEntity());
    }

    @SubscribeEvent
    static void onRespawn(PlayerEvent.PlayerRespawnEvent event) {
        refresh(event.getEntity());
        if (!event.isEndConquered()) event.getEntity().setHealth(event.getEntity().getMaxHealth());
    }

    @SubscribeEvent
    static void onDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        refresh(event.getEntity());
    }

    private static void refresh(net.minecraft.world.entity.player.Player p) {
        if (p instanceof ServerPlayer player) {
            Effects.apply(player);
            Network.sync(player);
        }
    }

    @SubscribeEvent
    static void onCommands(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("ascendtree").requires(s -> s.hasPermission(2))
                .then(number("addlevels", 250, (player, n) -> {
                    SkillData d = player.getData(AscendTree.DATA);
                    d.level = Math.min(SkillData.MAX_LEVEL, d.level + n);
                }))
                .then(number("setascension", SkillData.MAX_ASCENSION, (player, n) -> {
                    SkillData d = player.getData(AscendTree.DATA);
                    d.ascension = n;
                }))
                .then(Commands.literal("reset").executes(c -> {
                    ServerPlayer player = c.getSource().getPlayerOrException();
                    player.setData(AscendTree.DATA, new SkillData());
                    refresh(player);
                    return 1;
                })));
    }

    private static com.mojang.brigadier.builder.LiteralArgumentBuilder<net.minecraft.commands.CommandSourceStack> number(
            String name, int max, BiConsumer<ServerPlayer, Integer> action) {
        return Commands.literal(name).then(Commands.argument("amount", IntegerArgumentType.integer(0, max))
                .executes(c -> {
                    ServerPlayer player = c.getSource().getPlayerOrException();
                    action.accept(player, IntegerArgumentType.getInteger(c, "amount"));
                    refresh(player);
                    return 1;
                }));
    }
}

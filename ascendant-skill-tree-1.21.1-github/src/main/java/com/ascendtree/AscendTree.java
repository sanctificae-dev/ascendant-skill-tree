package com.ascendtree;

import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.common.ModConfigSpec;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.function.Supplier;

@Mod(AscendTree.ID)
public class AscendTree {
    public static final String ID = "ascendtree";

    private static final DeferredRegister<AttachmentType<?>> ATTACHMENTS =
            DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, ID);
    public static final Supplier<AttachmentType<SkillData>> DATA = ATTACHMENTS.register("skills",
            () -> AttachmentType.builder(() -> new SkillData()).serialize(SkillData.CODEC).copyOnDeath().build());

    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();
    public static final ModConfigSpec.DoubleValue XP_MULTIPLIER = BUILDER
            .comment("Skill XP gained per point of vanilla XP")
            .defineInRange("xpMultiplier", 1.0, 0.1, 100.0);
    private static final ModConfigSpec SPEC = BUILDER.build();

    public AscendTree(IEventBus modBus, ModContainer container) {
        ATTACHMENTS.register(modBus);
        modBus.addListener(Network::register);
        container.registerConfig(ModConfig.Type.SERVER, SPEC);
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(ID, path);
    }
}

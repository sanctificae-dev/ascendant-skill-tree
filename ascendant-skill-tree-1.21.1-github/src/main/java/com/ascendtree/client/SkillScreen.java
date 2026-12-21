package com.ascendtree.client;

import com.ascendtree.Network;
import com.ascendtree.Skill;
import com.ascendtree.SkillData;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.ConfirmScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.ArrayList;
import java.util.List;

public class SkillScreen extends Screen {
    private static final int W = 300, H = 206, NODE_W = 90, NODE_H = 26;
    /** Accent colour per Ascension tier. */
    private static final int[] ACCENTS = {0xFFB0BEC5, 0xFF81C784, 0xFF4FC3F7, 0xFF7986CB, 0xFFBA68C8,
            0xFFFFB74D, 0xFFE57373, 0xFFFFD54F, 0xFF80FFEA};

    private int left, top;
    private Button ascend;

    public SkillScreen() {
        super(Component.translatable("screen.ascendtree.title"));
    }

    @Override
    protected void init() {
        left = (width - W) / 2;
        top = (height - H) / 2;
        ascend = addRenderableWidget(Button.builder(Component.translatable("screen.ascendtree.ascend"),
                b -> confirmAscend()).bounds(left + 90, top + 180, 120, 20).build());
    }

    private void confirmAscend() {
        minecraft.setScreen(new ConfirmScreen(yes -> {
            if (yes) PacketDistributor.sendToServer(new Network.Action(-1, 0));
            minecraft.setScreen(this);
        }, Component.translatable("screen.ascendtree.confirm"),
                Component.translatable("screen.ascendtree.confirm.detail")
                        .append("\n")
                        .append(perk(Network.clientData.ascension + 1))));
    }

    private static Component perk(int ascension) {
        return Component.translatable("perk.ascendtree." + ascension);
    }

    private int nodeX(Skill s) {
        return left + (s == Skill.VITALITY ? 105 : 6 + ((s.ordinal() - 1) % 3) * 99);
    }

    private int nodeY(Skill s) {
        return top + (s == Skill.VITALITY ? 40 : 72 + ((s.ordinal() - 1) / 3) * 32);
    }

    private Skill hovered(double mx, double my) {
        for (Skill s : Skill.values()) {
            if (mx >= nodeX(s) && mx < nodeX(s) + NODE_W && my >= nodeY(s) && my < nodeY(s) + NODE_H) return s;
        }
        return null;
    }

    @Override
    public void renderBackground(GuiGraphics g, int mx, int my, float pt) {
        super.renderBackground(g, mx, my, pt);
        SkillData data = Network.clientData;
        int accent = ACCENTS[data.ascension];
        g.fill(left - 1, top - 1, left + W + 1, top + H + 1, accent);
        g.fill(left, top, left + W, top + H, 0xF0101018);

        // Branch lines, lit once the child is unlocked
        for (Skill s : Skill.values()) {
            if (s.parent < 0) continue;
            Skill p = Skill.values()[s.parent];
            int color = data.unlocked(s) ? accent : 0xFF44444C;
            int x = nodeX(s) + NODE_W / 2;
            int px = nodeX(p) + NODE_W / 2;
            int mid = nodeY(s) - 3;
            g.fill(px, nodeY(p) + NODE_H, px + 1, mid, color);
            g.fill(Math.min(x, px), mid, Math.max(x, px) + 1, mid + 1, color);
            g.fill(x, mid, x + 1, nodeY(s), color);
        }
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float pt) {
        SkillData data = Network.clientData;
        ascend.visible = data.ascension < SkillData.MAX_ASCENSION;
        ascend.active = data.canAscend();
        super.render(g, mx, my, pt);
        int accent = ACCENTS[data.ascension];

        g.drawCenteredString(font, Component.translatable("tier.ascendtree." + data.ascension)
                .append("  " + data.ascension + "/" + SkillData.MAX_ASCENSION), width / 2, top + 6, accent);
        g.drawString(font, Component.translatable("screen.ascendtree.level", data.level), left + 6, top + 18, -1);
        Component points = Component.translatable("screen.ascendtree.points", data.points());
        g.drawString(font, points, left + W - 6 - font.width(points), top + 18, 0xFFFFE082);

        float progress = data.level >= SkillData.MAX_LEVEL ? 1f : (float) data.xp / data.xpForNext();
        g.fill(left + 6, top + 30, left + W - 6, top + 34, 0xFF2A2A33);
        g.fill(left + 6, top + 30, left + 6 + (int) ((W - 12) * progress), top + 34, accent);

        for (Skill s : Skill.values()) drawNode(g, data, s, s == hovered(mx, my));

        g.drawCenteredString(font, Component.translatable("screen.ascendtree.hearts", data.ascension * 2),
                width / 2, top + 168, 0xFFFF8A80);
        if (data.ascension >= SkillData.MAX_ASCENSION) {
            g.drawCenteredString(font, Component.translatable("screen.ascendtree.max"), width / 2, top + 186, accent);
        }

        Skill s = hovered(mx, my);
        if (s != null) g.renderComponentTooltip(font, tooltip(data, s), mx, my);
        else if (my >= top + 4 && my < top + 16 && mx >= left && mx < left + W) {
            List<Component> perks = new ArrayList<>();
            for (int a = 1; a <= SkillData.MAX_ASCENSION; a++) {
                perks.add(perk(a).copy().withStyle(a <= data.ascension ? ChatFormatting.GREEN : ChatFormatting.DARK_GRAY));
            }
            g.renderComponentTooltip(font, perks, mx, my);
        }
    }

    private void drawNode(GuiGraphics g, SkillData data, Skill s, boolean hover) {
        int x = nodeX(s), y = nodeY(s), rank = data.ranks[s.ordinal()];
        boolean open = data.unlocked(s);
        int border = rank == Skill.MAX_RANK ? 0xFFFFD54F : open ? ACCENTS[data.ascension] : 0xFF44444C;
        g.fill(x, y, x + NODE_W, y + NODE_H, border);
        g.fill(x + 1, y + 1, x + NODE_W - 1, y + NODE_H - 1, hover && open ? 0xFF33333F : 0xFF1C1C24);
        g.renderItem(new ItemStack(s.icon), x + 4, y + 5);
        g.drawString(font, Component.translatable(s.nameKey(data.ascension)), x + 23, y + 4,
                !open ? 0xFF777777 : s.evolved(data.ascension) ? 0xFFFFE082 : 0xFFFFFFFF);
        g.drawString(font, rank + "/" + Skill.MAX_RANK, x + 23, y + 15, 0xFFAAAAAA);
    }

    private List<Component> tooltip(SkillData data, Skill s) {
        List<Component> lines = new ArrayList<>();
        lines.add(Component.translatable(s.nameKey(data.ascension)).withStyle(ChatFormatting.GOLD));
        lines.add(Component.translatable("skill.ascendtree." + s.key + ".desc"));
        if (s.evolved(data.ascension)) {
            lines.add(Component.translatable("skill.ascendtree." + s.key + ".bonus")
                    .withStyle(ChatFormatting.LIGHT_PURPLE));
        } else {
            lines.add(Component.translatable("screen.ascendtree.evolves", s.evolveAt)
                    .withStyle(ChatFormatting.DARK_PURPLE));
        }
        lines.add(Component.translatable("screen.ascendtree.potency", (int) (Skill.potency(data.ascension) * 100))
                .withStyle(ChatFormatting.AQUA));
        if (!data.unlocked(s)) {
            lines.add(Component.translatable("screen.ascendtree.requires",
                    Component.translatable(Skill.values()[s.parent].nameKey(data.ascension)),
                    Skill.REQUIRED_PARENT_RANK).withStyle(ChatFormatting.RED));
        } else {
            lines.add(Component.translatable("screen.ascendtree.click").withStyle(ChatFormatting.GRAY));
        }
        return lines;
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        Skill s = hovered(mx, my);
        SkillData data = Network.clientData;
        if (button == 0 && s != null && data.unlocked(s) && data.points() > 0
                && data.ranks[s.ordinal()] < Skill.MAX_RANK) {
            PacketDistributor.sendToServer(new Network.Action(s.ordinal(), hasShiftDown() ? Skill.MAX_RANK : 1));
            minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1f));
            return true;
        }
        return super.mouseClicked(mx, my, button);
    }

    @Override
    public boolean keyPressed(int key, int scan, int mods) {
        if (ClientEvents.OPEN.matches(key, scan)) {
            onClose();
            return true;
        }
        return super.keyPressed(key, scan, mods);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}

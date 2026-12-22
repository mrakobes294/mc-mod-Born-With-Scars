package net.mcreator.bornwithscars.client.gui;

import net.minecraft.world.level.Level;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.network.chat.Component;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.Mth;

import net.mcreator.bornwithscars.world.inventory.PerksGUIMenu;
import net.mcreator.bornwithscars.network.PerksGUIButtonMessage;
import net.mcreator.bornwithscars.network.BornWithScarsModVariables;
import net.mcreator.bornwithscars.TraitRegistry;
import net.mcreator.bornwithscars.TraitRegistry.TraitDef;
import net.mcreator.bornwithscars.BornWithScarsMod;

import java.util.Comparator;
import java.util.List;

public class PerksGUIScreen extends AbstractContainerScreen<PerksGUIMenu> {
    private static final ResourceLocation WIDGETS_LOCATION = new ResourceLocation("textures/gui/widgets.png");
    private final Level world;
    private final Player entity;
    private double scrollPos = 0, scrollCenter = 0, scrollNeg = 0;
    private Button playBtn;

    public PerksGUIScreen(PerksGUIMenu container, Inventory inventory, Component text) {
        super(container, inventory, text);
        this.world = container.world;
        this.entity = container.entity;
    }

    private BornWithScarsModVariables.PlayerVariables pVars() {
        return entity.getCapability(BornWithScarsModVariables.PLAYER_VARIABLES_CAPABILITY, null).orElse(new BornWithScarsModVariables.PlayerVariables());
    }

    @Override
    public void init() {
        super.init();
        int colW = Math.min(140, (this.width - 40) / 3);
        this.playBtn = Button.builder(Component.translatable("gui.bornwithscars.play"), e -> BornWithScarsMod.PACKET_HANDLER.sendToServer(new PerksGUIButtonMessage(-1)))
                .bounds(this.width / 2 - colW / 2, this.height - 32, colW, 20).build();
        this.addRenderableWidget(this.playBtn);
    }

    private List<TraitDef> activePos() {
        return TraitRegistry.BY_ID.values().stream()
                .filter(t -> t.isEnabled() && t.isPositive())
                .sorted(Comparator.comparingInt((TraitDef t) -> Math.abs(t.getCost())).thenComparingInt(TraitDef::id))
                .toList();
    }

    private List<TraitDef> activeNeg() {
        return TraitRegistry.BY_ID.values().stream()
                .filter(t -> t.isEnabled() && !t.isPositive())
                .sorted(Comparator.comparingInt((TraitDef t) -> Math.abs(t.getCost())).thenComparingInt(TraitDef::id))
                .toList();
    }

    private List<TraitDef> activeChosen() {
        var vars = pVars();
        return TraitRegistry.BY_ID.values().stream().filter(t -> t.isEnabled() && t.getter().test(vars)).toList();
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTicks) {
        if (this.minecraft != null) {
            this.minecraft.getToasts().clear();
        }
        this.renderDirtBackground(g);

        int pts = (int) pVars().perk_points;
        this.playBtn.active = pts >= 0;

        int colW = Math.min(140, (this.width - 40) / 3);
        int centerX = this.width / 2 - colW / 2;
        int leftX = centerX - colW - 10;
        int rightX = centerX + colW + 10;
        int topY = 36, bottomY = this.height - 42;

        g.drawCenteredString(this.font, Component.translatable("gui.bornwithscars.title"), this.width / 2, 10, 0xFFFFFF);
        g.drawCenteredString(this.font, Component.translatable("gui.bornwithscars.positive"), leftX + colW / 2, 24, 0x55FF55);
        g.drawCenteredString(this.font, Component.translatable("gui.bornwithscars.chosen"), centerX + colW / 2, 24, 0xFFFF55);
        g.drawCenteredString(this.font, Component.translatable("gui.bornwithscars.negative"), rightX + colW / 2, 24, 0xFF5555);

        TraitDef h1 = drawList(g, activePos(), leftX, topY, colW, bottomY - topY, scrollPos, mouseX, mouseY, false);
        TraitDef h2 = drawList(g, activeChosen(), centerX, topY, colW, bottomY - topY - 18, scrollCenter, mouseX, mouseY, true);
        TraitDef h3 = drawList(g, activeNeg(), rightX, topY, colW, bottomY - topY, scrollNeg, mouseX, mouseY, false);

        int ptsColor = pts > 0 ? 0xFFFF55 : (pts == 0 ? 0x55FF55 : 0xFF5555);
        g.drawCenteredString(this.font, Component.translatable("gui.bornwithscars.points", pts), this.width / 2, bottomY - 12, ptsColor);

        super.render(g, mouseX, mouseY, partialTicks);

        TraitDef hovered = h1 != null ? h1 : (h2 != null ? h2 : h3);
        if (hovered != null) {
            Component desc = Component.translatable("gui.bornwithscars.trait." + hovered.key() + ".desc");
            int maxWidth = Math.max(120, Math.min(220, this.width / 3));
            g.renderTooltip(this.font, this.font.split(desc, maxWidth), mouseX, mouseY);
        }
    }
    
    private TraitDef drawList(GuiGraphics g, List<TraitDef> list, int x, int y, int w, int h, double scroll, int mx, int my, boolean isCenter) {
        g.fill(x, y, x + w, y + h, 0x80000000);
        g.renderOutline(x, y, w, h, 0xFF555555);
        g.enableScissor(x + 1, y + 1, x + w - 1, y + h - 1);

        var vars = pVars();
        TraitDef hovered = null;
        for (int i = 0; i < list.size(); i++) {
            TraitDef t = list.get(i);
            int iy = (int) (y + 3 + i * 22 - scroll);
            if (iy + 20 < y || iy > y + h) continue;

            boolean sel = t.getter().test(vars);
            boolean blocked = !sel && TraitRegistry.hasConflict(vars, t);
            boolean disabledStyle = (sel || blocked) && !isCenter;
            boolean hover = mx >= x + 3 && mx <= x + w - 3 && my >= Math.max(y, iy) && my <= Math.min(y + h, iy + 20);
            if (hover) hovered = t;

            int vOffset = disabledStyle ? 46 : (hover ? 86 : 66);
            g.blitNineSliced(WIDGETS_LOCATION, x + 3, iy, w - 6, 20, 20, 4, 200, 20, 0, vOffset);

            int cost = Math.abs(t.getCost());
            String costStr = t.isPositive() ? ("-" + cost) : ("+" + cost);
            int textColor = disabledStyle ? 0xA0A0A0 : (hover ? 0xFFFFA0 : 0xFFFFFF);

            int costW = this.font.width(costStr);
            g.drawString(this.font, costStr, x + w - 8 - costW, iy + 6, textColor);

            Component nameComp = Component.translatable("gui.bornwithscars.trait." + t.key());
            int maxNameW = w - 18 - costW;
            int nameW = this.font.width(nameComp);

            if (nameW > maxNameW && maxNameW > 10) {
                float scale = (float) maxNameW / (float) nameW;
                g.pose().pushPose();
                g.pose().translate(x + 8, iy + 6 + (8 * (1 - scale)) / 2f, 0);
                g.pose().scale(scale, scale, 1.0f);
                g.drawString(this.font, nameComp, 0, 0, textColor);
                g.pose().popPose();
            } else {
                g.drawString(this.font, nameComp, x + 8, iy + 6, textColor);
            }
        }
        g.disableScissor();
        return hovered;
    }

    @Override
    public boolean mouseClicked(double mx, double my, int btn) {
        if (btn == 0) {
            int colW = Math.min(140, (this.width - 40) / 3);
            int centerX = this.width / 2 - colW / 2;
            int topY = 36, bottomY = this.height - 42;

            if (clickList(activePos(), centerX - colW - 10, topY, colW, bottomY - topY, scrollPos, mx, my)) return true;
            if (clickList(activeChosen(), centerX, topY, colW, bottomY - topY - 18, scrollCenter, mx, my)) return true;
            if (clickList(activeNeg(), centerX + colW + 10, topY, colW, bottomY - topY, scrollNeg, mx, my)) return true;
        }
        return super.mouseClicked(mx, my, btn);
    }

    private boolean clickList(List<TraitDef> list, int x, int y, int w, int h, double scroll, double mx, double my) {
        if (mx < x + 3 || mx > x + w - 3 || my < y || my > y + h) return false;
        for (int i = 0; i < list.size(); i++) {
            int iy = (int) (y + 3 + i * 22 - scroll);
            if (my >= iy && my <= iy + 20) {
                BornWithScarsMod.PACKET_HANDLER.sendToServer(new PerksGUIButtonMessage(list.get(i).id()));
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double delta) {
        int colW = Math.min(140, (this.width - 40) / 3);
        int centerX = this.width / 2 - colW / 2;
        int topY = 36, bottomY = this.height - 42;
        if (my >= topY && my <= bottomY) {
            if (mx >= centerX - colW - 10 && mx <= centerX - 10) scrollPos = Mth.clamp(scrollPos - delta * 15, 0, Math.max(0, activePos().size() * 22 + 4 - (bottomY - topY)));
            else if (mx >= centerX && mx <= centerX + colW) scrollCenter = Mth.clamp(scrollCenter - delta * 15, 0, Math.max(0, activeChosen().size() * 22 + 4 - (bottomY - topY - 18)));
            else if (mx >= centerX + colW + 10 && mx <= centerX + colW * 2 + 10) scrollNeg = Mth.clamp(scrollNeg - delta * 15, 0, Math.max(0, activeNeg().size() * 22 + 4 - (bottomY - topY)));
            return true;
        }
        return super.mouseScrolled(mx, my, delta);
    }

    @Override protected void renderBg(GuiGraphics g, float pt, int gx, int gy) {}
    @Override protected void renderLabels(GuiGraphics g, int mx, int my) {}
    @Override public boolean shouldCloseOnEsc() { return false; }
}

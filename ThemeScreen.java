package aurora;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;

class ThemeScreen extends Base {
    private final Screen parent;
    ThemeScreen(Screen parent) { super("Темы"); this.parent = parent; }

    private int size() { return Math.max(20, Math.min(72, Math.min((width - 50) / 4, (height - 116) / 2))); }
    private int cx(int i) { return width / 2 - (size() * 4 + 18) / 2 + (i % 4) * (size() + 6); }
    private int cy(int i) { return height / 2 - size() - 3 + (i / 4) * (size() + 6); }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mx, int my, float delta) {
        round(g, cx(0) - 12, cy(0) - 24, size() * 4 + 42, size() * 2 + 92, 12, 0xC0101522);
        g.centeredText(font, "Выбери тему оформления", width / 2, cy(0) - 16, 0xFFFFFFFF);
        int s = size();
        for (int i = 0; i < Aurora.IDS.length; i++) {
            boolean active = !Aurora.vanilla && i == Aurora.theme;
            if (active || over(mx, my, cx(i), cy(i), s, s))
                round(g, cx(i) - 2, cy(i) - 2, s + 4, s + 4, 4, 0xFF000000 | Aurora.ACCENT[i]);
            image(g, Aurora.IDS[i] + "_th", cx(i), cy(i), s, s, s, s);
            g.fill(cx(i), cy(i) + s - 14, cx(i) + s, cy(i) + s, 0xA0000000);
            g.centeredText(font, Aurora.NAMES[i], cx(i) + s / 2, cy(i) + s - 11, 0xFFFFFFFF);
        }
        button(g, Aurora.vanilla ? "Обычный вид включён" : "Обычный вид Minecraft", width / 2 - 130, cy(4) + s0(), 150, 20, mx, my);
        button(g, "Назад", width / 2 + 26, cy(4) + s0(), 104, 20, mx, my);
        button(g, Aurora.dashboard() ? "Стиль меню: Панель" : "Стиль меню: Классика", width / 2 - 75, cy(4) + s0() + 26, 150, 20, mx, my);
        super.extractRenderState(g, mx, my, delta);
        fade(g);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent e, boolean twice) {
        if (e.button() != InputConstants.MOUSE_BUTTON_LEFT) return false;
        if (over(e.x(), e.y(), width / 2 - 75, cy(4) + s0() + 26, 150, 20)) {
            Aurora.toggleStyle();
            minecraft.gui.setScreen(Aurora.menu());
            return true;
        }
        for (int i = 0; i < Aurora.IDS.length; i++)
            if (over(e.x(), e.y(), cx(i), cy(i), size(), size())) {
                Aurora.setTheme(i);
                minecraft.gui.setScreen(Aurora.menu());
                return true;
            }
        if (over(e.x(), e.y(), width / 2 - 130, cy(4) + s0(), 150, 20)) {
            Aurora.setVanilla();
            minecraft.gui.setScreen(new TitleScreen());
            return true;
        }
        if (over(e.x(), e.y(), width / 2 + 26, cy(4) + s0(), 104, 20)) { onClose(); return true; }
        return false;
    }

    private int s0() { return size() + 8; }

    @Override
    public void onClose() { minecraft.gui.setScreen(parent); }
}

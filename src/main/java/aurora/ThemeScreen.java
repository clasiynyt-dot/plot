package aurora;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;

class ThemeScreen extends Base {
    private final Screen parent;
    ThemeScreen(Screen parent) { super("Темы"); this.parent = parent; }

    private int size() { return Math.min((width - 40) / 3, (height - 80) / 2) - 8; }
    private int cx(int i) { return width / 2 - (size() * 3 + 16) / 2 + (i % 3) * (size() + 8); }
    private int cy(int i) { return 30 + (i / 3) * (size() + 8); }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mx, int my, float delta) {
        g.centeredText(font, "Выбери тему оформления", width / 2, 12, 0xFFFFFFFF);
        int s = size();
        for (int i = 0; i < 6; i++) {
            boolean hot = i == Aurora.theme || over(mx, my, cx(i), cy(i), s, s);
            if (hot) round(g, cx(i) - 2, cy(i) - 2, s + 4, s + 4, 6, 0xFF000000 | Aurora.ACCENT[i]);
            image(g, Aurora.IDS[i] + "_bg", cx(i), cy(i), s, s, s, s);
            image(g, Aurora.IDS[i], cx(i), cy(i), s, s, s, s);
            g.centeredText(font, Aurora.NAMES[i], cx(i) + s / 2, cy(i) + s * 2 / 3, 0xFFFFFFFF);
        }
        button(g, "Назад", width / 2 - 60, height - 28, 120, 20, mx, my);
        super.extractRenderState(g, mx, my, delta);
        fade(g);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent e, boolean twice) {
        for (int i = 0; i < 6; i++)
            if (over(e.x(), e.y(), cx(i), cy(i), size(), size())) { Aurora.setTheme(i); return true; }
        if (over(e.x(), e.y(), width / 2 - 60, height - 28, 120, 20)) { onClose(); return true; }
        return false;
    }

    @Override
    public void onClose() { minecraft.gui.setScreen(parent); }
}

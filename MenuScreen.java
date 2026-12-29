package aurora;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.client.gui.screens.worldselection.SelectWorldScreen;
import net.minecraft.client.input.MouseButtonEvent;

class MenuScreen extends Base {
    private static final String[] ICON = {"home", "stats", "gear", "exit"};

    MenuScreen() { super("Aurora Pack"); }

    private final float[] glow = new float[5];
    private long last = System.nanoTime();

    private float scale() { return Math.min(height / 464f, width / 464f) * 0.72f; }
    private float ox() { return width / 2f - 170 * scale(); }
    private float oy() { return height / 2f - 165 * scale(); }

    private int hit(double mx, double my) {
        double x = (mx - ox()) / scale(), y = (my - oy()) / scale();
        for (int i = 0; i < 4; i++)
            if (over(x, y, 18, 100 + i * 54, 304, 45)) return i;
        return -1;
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mx, int my, float delta) {
        int t = Aurora.theme, hot = hit(mx, my);
        boolean gearHot = over(mx, my, width - 30, 6, 24, 24);
        long now = System.nanoTime();
        float step = Math.min(1, (now - last) / 1e9f * 14);
        last = now;
        for (int i = 0; i < 4; i++) glow[i] += ((i == hot ? 1 : 0) - glow[i]) * step;
        glow[4] += ((gearHot ? 1 : 0) - glow[4]) * step;

        float s = scale(), pop = 0.88f + 0.12f * appear(0);
        g.pose().pushMatrix();
        g.pose().translate(width / 2f, oy() + 165 * s);
        g.pose().scale(s * pop, s * pop);
        g.pose().translate(-170, -165);
        round(g, 0, 0, 340, 330, 22, 0x80000000 | Aurora.ACCENT[t]);
        round(g, 1.5f, 1.5f, 337, 327, 21, 0x9A0B0E18);
        image(g, "title", 26, 22, 288, 54, 288, 54);
        g.pose().popMatrix();

        for (int i = 0; i < 4; i++) {
            float in = appear(0.1f + i * 0.08f);
            if (in <= 0) continue;
            float h = glow[i], zoom = 1 + 0.05f * h;
            g.pose().pushMatrix();
            g.pose().translate(ox() + 170 * s, oy() + (122.5f + i * 54) * s + (1 - in) * 60);
            g.pose().scale(s * zoom * in, s * zoom * in);
            g.pose().translate(-152, -22.5f);
            int c = Aurora.ACCENT[t];
            for (int r = 3; r >= 1; r--)
                round(g, -r * 3, -r * 3, 304 + r * 6, 45 + r * 6, 12 + r * 3, (int) (h * 34) << 24 | c);
            round(g, 0, 0, 304, 45, 12, h > 0.5f ? 0xFF000000 | c : 0x70FFFFFF);
            round(g, 1.5f, 1.5f, 301, 42, 11, 0xC8101522);
            round(g, 1.5f, 1.5f, 301, 42, 11, (int) (h * 80) << 24 | c);
            g.pose().pushMatrix();
            g.pose().translate(28 + h * 8, 9);
            image(g, "icon_" + ICON[i], 0, 0, 27, 27, 27, 27);
            g.pose().popMatrix();
            image(g, "label" + i, 86, 8, 181, 29, 181, 29);
            g.pose().popMatrix();
        }

        glass(g, width - 30, 6, 24, 24, gearHot);
        g.pose().pushMatrix();
        g.pose().translate(width - 18, 18);
        g.pose().rotate(glow[4] * 1.6f);
        image(g, "icon_gear", -8, -8, 16, 16, 16, 16);
        g.pose().popMatrix();
        super.extractRenderState(g, mx, my, delta);
        fade(g);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent e, boolean twice) {
        if (e.button() != InputConstants.MOUSE_BUTTON_LEFT) return false;
        if (over(e.x(), e.y(), width - 30, 6, 24, 24)) { minecraft.gui.setScreen(new ThemeScreen(this)); return true; }
        switch (hit(e.x(), e.y())) {
            case 0 -> minecraft.gui.setScreen(new SelectWorldScreen(this));
            case 1 -> minecraft.gui.setScreen(new JoinMultiplayerScreen(this));
            case 2 -> minecraft.gui.setScreen(new OptionsScreen(this, minecraft.options));
            case 3 -> minecraft.stop();
            default -> { return false; }
        }
        return true;
    }

    @Override
    public boolean shouldCloseOnEsc() { return false; }
}

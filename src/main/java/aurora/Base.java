package aurora;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

abstract class Base extends Screen {
    Base(String title) { super(Component.literal(title)); }

    static Identifier tex(String n) { return Identifier.fromNamespaceAndPath("aurora", "textures/gui/" + n + ".png"); }

    static void image(GuiGraphicsExtractor g, String n, int x, int y, int w, int h, int tw, int th) {
        g.blit(RenderPipelines.GUI_TEXTURED, tex(n), x, y, 0f, 0f, w, h, tw, th, tw, th);
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor g, int mx, int my, float delta) {
        // фон «cover» без искажения пропорций
        int w = Math.max(width, height * 16 / 9), h = w * 9 / 16;
        image(g, Aurora.IDS[Aurora.theme] + "_bg", (width - w) / 2, (height - h) / 2, w, h, w, h);
    }

    /** Скруглённый прямоугольник в физических пикселях, чтобы углы были гладкими. */
    void round(GuiGraphicsExtractor g, float x, float y, float w, float h, float r, int argb) {
        float k = (float) minecraft.getWindow().getGuiScale();
        g.pose().pushMatrix();
        g.pose().translate(x, y);
        g.pose().scale(1f / k, 1f / k);
        int pw = Math.round(w * k), ph = Math.round(h * k), pr = Math.min(Math.round(r * k), ph / 2);
        for (int i = 0; i < pr; i++) {
            double d = pr - i - 0.5;
            int in = (int) Math.round(pr - Math.sqrt(pr * pr - d * d));
            g.fill(in, i, pw - in, i + 1, argb);
            g.fill(in, ph - i - 1, pw - in, ph - i, argb);
        }
        g.fill(0, pr, pw, ph - pr, argb);
        g.pose().popMatrix();
    }

    /** Стеклянная кнопка; при наведении светится цветом темы. */
    void glass(GuiGraphicsExtractor g, float x, float y, float w, float h, boolean hot) {
        int c = Aurora.ACCENT[Aurora.theme];
        if (hot) round(g, x - 2, y - 2, w + 4, h + 4, 9, 0x45000000 | c);
        round(g, x, y, w, h, 7, hot ? 0xFF000000 | c : 0x70FFFFFF);
        round(g, x + 1, y + 1, w - 2, h - 2, 6, 0xC0101522);
        if (hot) round(g, x + 1, y + 1, w - 2, h - 2, 6, 0x40000000 | c);
    }

    void button(GuiGraphicsExtractor g, String s, int x, int y, int w, int h, int mx, int my) {
        glass(g, x, y, w, h, over(mx, my, x, y, w, h));
        g.centeredText(font, s, x + w / 2, y + (h - 8) / 2, 0xFFFFFFFF);
    }

    static boolean over(double mx, double my, double x, double y, double w, double h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }
}

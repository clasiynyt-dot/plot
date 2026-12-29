package aurora;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

abstract class Base extends Screen {
    private long opened = System.nanoTime();

    Base(String title) { super(Component.literal(title)); }

    @Override
    protected void init() { opened = System.nanoTime(); }

    float time() { return (System.nanoTime() - opened) / 1e9f; }

    /** 0..1 с плавным замедлением, начиная с задержки delay. */
    float appear(float delay) {
        float p = Math.max(0, Math.min(1, (time() - delay) / 0.45f));
        return 1 - (1 - p) * (1 - p) * (1 - p);
    }

    private void particles(GuiGraphicsExtractor g) {
        int t = Aurora.theme;
        float now = (System.nanoTime() % 3_600_000_000_000L) / 1e9f;
        boolean up = t == 0 || t == 5 || t == 6;
        for (int i = 0; i < 34; i++) {
            float a = i * 0.618034f % 1, b = i * 0.754877f % 1;
            float p = (b + now * (0.025f + a * 0.045f)) % 1;
            float x = a * width + (float) Math.sin(now * 0.8f + i) * 18;
            float y = (up ? 1 - p : p) * (height + 40) - 20;
            int s = (t == 5 || t == 7 ? 10 : 5) + (i * 7) % 11;
            g.pose().pushMatrix();
            g.pose().translate(x, y);
            g.pose().rotate(now * (b - 0.5f) * 2 + i);
            image(g, "p_" + Aurora.IDS[t], -s / 2, -s / 2, s, s, s, s);
            g.pose().popMatrix();
        }
    }

    /** Плавное появление из темноты, рисуется поверх всего. */
    void fade(GuiGraphicsExtractor g) {
        int a = (int) (255 * (1 - Math.min(1, time() / 0.35f)));
        if (a > 0) g.fill(0, 0, width, height, a << 24);
    }

    static Identifier tex(String n) { return Identifier.fromNamespaceAndPath("aurora", "textures/gui/" + n + ".png"); }

    static void image(GuiGraphicsExtractor g, String n, int x, int y, int w, int h, int tw, int th) {
        g.blit(RenderPipelines.GUI_TEXTURED, tex(n), x, y, 0f, 0f, w, h, tw, th, tw, th);
    }

    /** Фон на весь экран без полей и без искажения пропорций. */
    static void wallpaper(GuiGraphicsExtractor g, int width, int height) {
        int w = Math.max(width, height * 16 / 9), h = Math.max(height, w * 9 / 16);
        image(g, Aurora.IDS[Aurora.theme] + "_bg", (width - w) / 2, (height - h) / 2, w, h, w, h);
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor g, int mx, int my, float delta) {
        wallpaper(g, width, height);
        particles(g);
    }

    /** Скруглённый прямоугольник в физических пикселях, чтобы углы были гладкими. */
    static void round(GuiGraphicsExtractor g, float x, float y, float w, float h, float r, int argb) {
        float k = (float) Minecraft.getInstance().getWindow().getGuiScale();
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

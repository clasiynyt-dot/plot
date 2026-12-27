package aurora;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.client.gui.screens.worldselection.SelectWorldScreen;
import net.minecraft.client.input.MouseButtonEvent;

class MenuScreen extends Base {
    // положение кнопок внутри картинки каждой темы (картинка 464x464)
    private static final int[] BX = {84, 62, 84, 85, 79, 87};
    private static final int[] BY = {180, 181, 187, 169, 169, 176};
    private static final String[] LABEL = {"Одиночная игра", "Сетевая игра", "Настройки", "Выход"};
    private static final String[] ICON = {"home", "stats", "gear", "exit"};

    MenuScreen() { super("Aurora Pack"); }

    private float scale() { return Math.min(height / 464f, width / 464f); }
    private float ox() { return (width - 464 * scale()) / 2; }
    private float oy() { return (height - 464 * scale()) / 2; }

    private int hit(double mx, double my) {
        double x = (mx - ox()) / scale(), y = (my - oy()) / scale();
        for (int i = 0; i < 4; i++)
            if (over(x, y, BX[Aurora.theme], BY[Aurora.theme] + i * 50, 304, 45)) return i;
        return -1;
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mx, int my, float delta) {
        int t = Aurora.theme, hot = hit(mx, my);
        g.pose().pushMatrix();
        g.pose().translate(ox(), oy());
        g.pose().scale(scale(), scale());
        image(g, Aurora.IDS[t], 0, 0, 464, 464, 464, 464);
        g.pose().popMatrix();
        for (int i = 0; i < 4; i++) {
            float s = scale(), x = ox() + BX[t] * s, y = oy() + (BY[t] + i * 50) * s;
            glass(g, x, y, 304 * s, 45 * s, i == hot);
            g.pose().pushMatrix();
            g.pose().translate(x, y);
            g.pose().scale(s, s);
            image(g, "icon_" + ICON[i], 28, 7, 30, 30, 30, 30);
            g.pose().translate(88, 15);
            g.pose().scale(1.7f, 1.7f);
            g.text(font, LABEL[i], 0, 0, 0xFFFFFFFF, true);
            g.pose().popMatrix();
        }
        // шестерёнка выбора темы справа сверху
        glass(g, width - 30, 6, 24, 24, over(mx, my, width - 30, 6, 24, 24));
        image(g, "icon_gear", width - 26, 10, 16, 16, 16, 16);
        super.extractRenderState(g, mx, my, delta);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent e, boolean twice) {
        if (e.button() != 0) return false;
        if (over(e.x(), e.y(), width - 30, 6, 24, 24)) { minecraft.gui.setScreen(new ThemeScreen(this)); return true; }
        switch (hit(e.x(), e.y())) {
            case 0 -> minecraft.gui.setScreen(new SelectWorldScreen(this));
            case 1 -> minecraft.gui.setScreen(new ServersScreen(this));
            case 2 -> minecraft.gui.setScreen(new OptionsScreen(this, minecraft.options, false));
            case 3 -> minecraft.stop();
            default -> { return false; }
        }
        return true;
    }

    @Override
    public boolean shouldCloseOnEsc() { return false; }
}

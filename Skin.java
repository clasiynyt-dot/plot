package aurora;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractSelectionList;
import net.minecraft.client.gui.layouts.LayoutElement;
import net.minecraft.client.gui.screens.Screen;

/** Тема поверх обычных экранов: сервера, миры, настройки. Кнопки остаются настоящими. */
final class Skin {
    static void draw(Screen screen, GuiGraphicsExtractor g) {
        Base.wallpaper(g, screen.width, screen.height);
        g.fill(0, 0, screen.width, screen.height, 0x50000000);
        int accent = Aurora.ACCENT[Aurora.theme];
        for (Object child : screen.children()) {
            if (!(child instanceof AbstractSelectionList<?> list)) continue;
            g.enableScissor(list.getX(), list.getY(), list.getX() + list.getWidth(), list.getY() + list.getHeight());
            java.util.List<?> rows = list.children();
            for (Object row : rows) {
                if (!(row instanceof LayoutElement entry)) continue;
                int x = entry.getX(), y = entry.getY(), w = entry.getWidth(), h = entry.getHeight();
                Base.round(g, x, y + 1, w, h - 2, 9, 0x90000000 | accent);
                Base.round(g, x + 1, y + 2, w - 2, h - 4, 8, 0xD0101522);
            }
            g.disableScissor();
        }
    }
}

package aurora;

import com.mojang.blaze3d.platform.InputConstants;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.ConnectScreen;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.client.gui.screens.worldselection.SelectWorldScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.multiplayer.ServerList;
import net.minecraft.client.multiplayer.resolver.ServerAddress;

/** Стиль «Панель»: профиль, быстрый вход на серверы и ряд кнопок внизу. */
class DashScreen extends Base {
    private static final String[] LABEL = {"Миры", "Серверы", "Настройки", "Темы", "Выход"};
    private static final String[] ICON = {"home", "stats", "gear", null, "exit"};
    private ServerList servers;

    DashScreen() { super("Aurora Pack"); }

    @Override
    protected void init() {
        super.init();
        servers = new ServerList(minecraft);
        servers.load();
    }

    private int bw() { return Math.min(76, (width - 40) / 5); }
    private int bx(int i) { return width / 2 - (bw() * 5) / 2 + i * bw(); }
    private int sw() { return Math.min(170, width / 2 - 20); }
    private int count() { return Math.min(4, servers.size()); }

    private void card(GuiGraphicsExtractor g, int x, int y, int w, int h) {
        round(g, x, y, w, h, 10, 0x80000000 | Aurora.ACCENT[Aurora.theme]);
        round(g, x + 1, y + 1, w - 2, h - 2, 9, 0xC80B0E18);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mx, int my, float delta) {
        int accent = 0xFF000000 | Aurora.ACCENT[Aurora.theme];
        float in = appear(0);

        // профиль слева сверху
        String player = minecraft.getUser().getName();
        card(g, 10, 10, Math.max(120, font.width(player) + 52), 36);
        round(g, 16, 16, 24, 24, 6, accent);
        g.centeredText(font, player.substring(0, Math.min(1, player.length())).toUpperCase(), 28, 24, 0xFF000000);
        g.text(font, player, 46, 18, 0xFFFFFFFF, true);
        g.text(font, "Модов: " + FabricLoader.getInstance().getAllMods().size(), 46, 30, 0xFFB8C0D0, false);

        // часы и название
        String time = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm"));
        g.pose().pushMatrix();
        g.pose().translate(width / 2f, height * 0.2f);
        image(g, "title", -96, -18, 192, 36, 192, 36);
        g.pose().popMatrix();
        g.centeredText(font, time, width / 2, (int) (height * 0.2f) + 22, 0xFFFFFFFF);

        // быстрый вход
        int x = width - sw() - 10, y = height / 2 - 60 + (int) ((1 - in) * 30);
        card(g, x, y, sw(), 26 + Math.max(1, count()) * 24);
        g.text(font, "Быстрый вход", x + 10, y + 9, accent, true);
        if (count() == 0) g.text(font, "Добавь сервер в списке", x + 10, y + 32, 0xFFB8C0D0, false);
        for (int i = 0; i < count(); i++) {
            int ry = y + 24 + i * 24;
            glass(g, x + 6, ry, sw() - 12, 21, over(mx, my, x + 6, ry, sw() - 12, 21));
            g.text(font, font.plainSubstrByWidth(servers.get(i).name, sw() - 28), x + 14, ry + 7, 0xFFFFFFFF, true);
        }

        // ряд кнопок внизу
        card(g, bx(0) - 6, height - 58, bw() * 5 + 12, 50);
        for (int i = 0; i < 5; i++) {
            boolean hot = over(mx, my, bx(i) + 2, height - 52, bw() - 4, 38);
            int lift = hot ? 3 : 0;
            glass(g, bx(i) + 2, height - 52 - lift, bw() - 4, 38, hot);
            if (ICON[i] != null) image(g, "icon_" + ICON[i], bx(i) + bw() / 2 - 8, height - 48 - lift, 16, 16, 16, 16);
            else round(g, bx(i) + bw() / 2 - 7, height - 47 - lift, 14, 14, 7, accent);
            g.centeredText(font, LABEL[i], bx(i) + bw() / 2, height - 27 - lift, 0xFFFFFFFF);
        }
        super.extractRenderState(g, mx, my, delta);
        fade(g);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent e, boolean twice) {
        if (e.button() != InputConstants.MOUSE_BUTTON_LEFT) return false;
        int x = width - sw() - 10, y = height / 2 - 60;
        for (int i = 0; i < count(); i++)
            if (over(e.x(), e.y(), x + 6, y + 24 + i * 24, sw() - 12, 21)) {
                ServerData d = servers.get(i);
                ConnectScreen.startConnecting(this, minecraft, ServerAddress.parseString(d.ip), d, false, null);
                return true;
            }
        for (int i = 0; i < 5; i++)
            if (over(e.x(), e.y(), bx(i) + 2, height - 52, bw() - 4, 38)) {
                switch (i) {
                    case 0 -> minecraft.gui.setScreen(new SelectWorldScreen(this));
                    case 1 -> minecraft.gui.setScreen(new JoinMultiplayerScreen(this));
                    case 2 -> minecraft.gui.setScreen(new OptionsScreen(this, minecraft.options));
                    case 3 -> minecraft.gui.setScreen(new ThemeScreen(this));
                    default -> minecraft.stop();
                }
                return true;
            }
        return false;
    }

    @Override
    public boolean shouldCloseOnEsc() { return false; }
}

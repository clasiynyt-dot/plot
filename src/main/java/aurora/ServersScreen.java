package aurora;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.ConnectScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.multiplayer.ServerList;
import net.minecraft.client.multiplayer.resolver.ServerAddress;
import net.minecraft.network.chat.Component;

class ServersScreen extends Base {
    private static final String[] BAR = {"Подключиться", "Добавить", "Удалить", "Назад"};
    private final Screen parent;
    private ServerList list;
    private EditBox name, address;
    private int selected = -1, scroll;
    private boolean adding, confirm;

    ServersScreen(Screen parent) { super("Сетевая игра"); this.parent = parent; }

    @Override
    protected void init() {
        super.init();
        list = new ServerList(minecraft);
        list.load();
        if (adding) {
            name = new EditBox(font, width / 2 - 100, height / 2 - 30, 200, 20, Component.literal("Название"));
            address = new EditBox(font, width / 2 - 100, height / 2 + 6, 200, 20, Component.literal("Адрес"));
            address.setMaxLength(128);
            addRenderableWidget(name);
            addRenderableWidget(address);
        }
    }

    private int left() { return width / 2 - Math.min(160, width / 2 - 10); }
    private int cw() { return width - left() * 2; }
    private int barW() { return cw() / 4; }
    private int visible() { return Math.max(1, (height - 68) / 40); }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mx, int my, float delta) {
        g.centeredText(font, adding ? "Новый сервер" : "Сетевая игра", width / 2, 12, 0xFF000000 | Aurora.ACCENT[Aurora.theme]);
        if (adding) {
            g.text(font, "Название", width / 2 - 100, height / 2 - 40, 0xFFFFFFFF, true);
            g.text(font, "Адрес", width / 2 - 100, height / 2 - 6, 0xFFFFFFFF, true);
            button(g, "Сохранить", width / 2 - 100, height / 2 + 36, 96, 20, mx, my);
            button(g, "Отмена", width / 2 + 4, height / 2 + 36, 96, 20, mx, my);
        } else {
            if (list.size() == 0) g.centeredText(font, "Серверов пока нет", width / 2, height / 2, 0xFFFFFFFF);
            for (int row = 0; row < visible() && row + scroll < list.size(); row++) {
                int i = row + scroll, y = 30 + row * 40;
                ServerData d = list.get(i);
                float in = appear(row * 0.06f);
                if (in <= 0) continue;
                g.pose().pushMatrix();
                g.pose().translate((1 - in) * 90, 0);
                glass(g, left(), y, cw(), 34, i == selected || over(mx, my, left(), y, cw(), 34));
                g.text(font, d.name, left() + 14, y + 7, 0xFFFFFFFF, true);
                g.text(font, d.ip, left() + 14, y + 20, 0xFFB8C0D0, false);
                g.pose().popMatrix();
            }
            for (int i = 0; i < 4; i++)
                button(g, i == 2 && confirm ? "Точно?" : BAR[i], left() + i * barW(), height - 28, barW() - 4, 20, mx, my);
        }
        super.extractRenderState(g, mx, my, delta);
        fade(g);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent e, boolean twice) {
        if (super.mouseClicked(e, twice)) return true;
        double x = e.x(), y = e.y();
        if (e.button() != InputConstants.MOUSE_BUTTON_LEFT) return false;
        if (adding) {
            if (over(x, y, width / 2 - 100, height / 2 + 36, 96, 20) && !address.getValue().isBlank()) {
                String n = name.getValue().isBlank() ? address.getValue() : name.getValue();
                list.add(new ServerData(n, address.getValue().trim(), ServerData.Type.OTHER), false);
                list.save();
                adding = false;
                rebuildWidgets();
            } else if (over(x, y, width / 2 + 4, height / 2 + 36, 96, 20)) {
                adding = false;
                rebuildWidgets();
            }
            return true;
        }
        for (int row = 0; row < visible() && row + scroll < list.size(); row++)
            if (over(x, y, left(), 30 + row * 40, cw(), 34)) {
                selected = row + scroll;
                confirm = false;
                if (twice) join();
                return true;
            }
        for (int i = 0; i < 4; i++)
            if (over(x, y, left() + i * barW(), height - 28, barW() - 4, 20)) {
                if (i == 0) join();
                else if (i == 1) { adding = true; rebuildWidgets(); }
                else if (i == 2 && selected >= 0) {
                    if (confirm) { list.remove(list.get(selected)); list.save(); selected = -1; scroll = 0; }
                    confirm = !confirm;
                } else if (i == 3) onClose();
                return true;
            }
        return false;
    }

    private void join() {
        if (selected < 0) return;
        ServerData d = list.get(selected);
        ConnectScreen.startConnecting(this, minecraft, ServerAddress.parseString(d.ip), d, false, null);
    }

    @Override
    public boolean mouseScrolled(double x, double y, double sx, double sy) {
        scroll = Math.max(0, Math.min(list.size() - visible(), scroll - (int) Math.signum(sy)));
        return true;
    }

    @Override
    public void onClose() { minecraft.gui.setScreen(parent); }
}

package aurora;

import java.nio.file.*;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.network.chat.Component;

public class Aurora implements ClientModInitializer {
    static final String[] NAMES = {"Пляж", "Зима", "Осень", "Сакура", "Киберпанк", "Хрусталь", "Замок", "Хэллоуин"};
    static final String[] IDS = {"beach", "snow", "maple", "blossom", "city", "crystal", "castle", "halloween"};
    static final int[] ACCENT = {0xFF9A3C, 0x6FB8FF, 0xFF7A18, 0xFF80D5, 0xC04CFF, 0xB8C8FF, 0xC9CBD6, 0xFF6A00};
    static int theme;
    static boolean vanilla;

    private static Path file() { return FabricLoader.getInstance().getConfigDir().resolve("aurora.txt"); }

    private static void save() {
        try { Files.writeString(file(), theme + (vanilla ? " vanilla" : "")); } catch (Exception ignored) {}
    }

    static void setTheme(int t) { theme = t; vanilla = false; save(); }

    private static Path styleFile() { return FabricLoader.getInstance().getConfigDir().resolve("aurora-style.txt"); }

    static boolean dashboard() { return Files.exists(styleFile()); }

    static void toggleStyle() {
        try {
            if (dashboard()) Files.delete(styleFile());
            else Files.writeString(styleFile(), "panel");
        } catch (Exception ignored) {}
    }

    static Screen menu() { return dashboard() ? new DashScreen() : new MenuScreen(); }

    static void setVanilla() { vanilla = true; save(); }

    @Override
    public void onInitializeClient() {
        try {
            String[] saved = Files.readString(file()).trim().split(" ");
            theme = Math.floorMod(Integer.parseInt(saved[0]), IDS.length);
            vanilla = saved.length > 1;
        } catch (Exception ignored) {}
        ScreenEvents.AFTER_INIT.register((mc, screen, w, h) -> {
            if (vanilla) {
                // в обычном меню оставляем кнопку, чтобы вернуть темы
                if (screen instanceof TitleScreen)
                    Screens.getWidgets(screen).add(Button.builder(Component.literal("Темы"),
                            button -> mc.gui.setScreen(new ThemeScreen(screen))).bounds(w - 56, 6, 50, 20).build());
            } else if (mc.level == null && !(screen instanceof Base) && !(screen instanceof TitleScreen)) {
                ScreenEvents.afterBackground(screen).register((s, g, mx, my, delta) -> Skin.draw(s, g));
            }
        });
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            var s = mc.gui.screen();
            if (s == null || vanilla) return;
            if (s.getClass() == TitleScreen.class) mc.gui.setScreen(menu());
        });
    }
}

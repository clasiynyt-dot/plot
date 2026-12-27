package aurora;

import java.nio.file.*;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;

public class Aurora implements ClientModInitializer {
    static final String[] NAMES = {"Неон", "Сакура", "Лёд", "Осень", "Листва", "Зима"};
    static final String[] IDS = {"neon", "sakura", "ice", "autumn", "leaf", "winter"};
    static final int[] ACCENT = {0x17D4FF, 0xFF8FD8, 0xDCE4FF, 0xFFB018, 0xA6F52C, 0x8FD8FF};
    static int theme;

    private static Path file() { return FabricLoader.getInstance().getConfigDir().resolve("aurora.txt"); }

    static void setTheme(int t) {
        theme = t;
        try { Files.writeString(file(), Integer.toString(t)); } catch (Exception ignored) {}
    }

    @Override
    public void onInitializeClient() {
        try { theme = Math.floorMod(Integer.parseInt(Files.readString(file()).trim()), 6); } catch (Exception ignored) {}
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            var s = mc.gui.screen();
            if (s == null) return;
            if (s.getClass() == TitleScreen.class) mc.gui.setScreen(new MenuScreen());
            else if (s.getClass() == JoinMultiplayerScreen.class) mc.gui.setScreen(new ServersScreen(new MenuScreen()));
        });
    }
}

package pl.dezz.boatbot;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.vehicle.BoatEntity;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

/**
 * BoatBot starter implementation.
 * Press B to toggle assisted forward driving; press B again to stop.
 * Steering automation and race-specific power-up logic are intentionally
 * left configurable for the actual track layout and server rules.
 */
public final class BoatBotClient implements ClientModInitializer {
    private static KeyBinding toggleKey;
    private static boolean enabled = false;
    private static int tickCounter = 0;

    @Override
    public void onInitializeClient() {
        toggleKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.boatbot.toggle",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_B,
                KeyBinding.Category.MISC
        ));

        ClientTickEvents.END_CLIENT_TICK.register(BoatBotClient::onClientTick);
    }

    private static void onClientTick(MinecraftClient client) {
        while (toggleKey.wasPressed()) {
            enabled = !enabled;
            if (client.player != null) {
                client.player.sendMessage(Text.literal(enabled
                        ? "§a[BoatBot] Asysta włączona."
                        : "§c[BoatBot] Asysta wyłączona."), true);
            }
        }

        if (!enabled || client.player == null || client.world == null) return;

        if (!(client.player.getVehicle() instanceof BoatEntity)) {
            if (++tickCounter % 40 == 0) {
                client.player.sendMessage(Text.literal("§e[BoatBot] Wsiądź do łódki, aby uruchomić asystę."), true);
            }
            return;
        }

        // Keep forward input held while the player is riding a boat.
        client.options.forwardKey.setPressed(true);
    }
}

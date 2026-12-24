package com.kevin.pvfarm;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

public class PvFarmClient implements ClientModInitializer {
	public static final String MOD_ID = "pvfarm";

	private static KeyBinding openPanel;
	private static KeyBinding toggleHoldUse;
	private final HoldUseController holdUse = new HoldUseController();
	private final PvVaciar pvVaciar = new PvVaciar();

	private final Reconexion reconexion = new Reconexion();

	@Override
	public void onInitializeClient() {
		Config.load();

		KeyBinding.Category categoria = KeyBinding.Category.create(Identifier.of(MOD_ID, "main"));
		openPanel = KeyBindingHelper.registerKeyBinding(new KeyBinding(
			"key.pvfarm.open_panel", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_J, categoria));

		toggleHoldUse = KeyBindingHelper.registerKeyBinding(new KeyBinding(
			"key.pvfarm.toggle_hold_use", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_K, categoria));

		// START: se pulsa antes de que Minecraft procese los controles de ese tick
		ClientTickEvents.START_CLIENT_TICK.register(holdUse::alInicioDelTick);
		ClientTickEvents.END_CLIENT_TICK.register(this::alTick);
	}

	private void alTick(MinecraftClient mc) {
		while (openPanel.wasPressed()) {
			mc.setScreen(new PanelScreen());
		}

		while (toggleHoldUse.wasPressed()) {
			Config.mantenerClicDerecho = !Config.mantenerClicDerecho;
			Config.save();
			if (mc.player != null) {
				mc.player.sendMessage(Text.literal("[PV Farm] Mantener clic derecho: "
					+ (Config.mantenerClicDerecho ? "SÍ" : "NO")), true);
			}
		}

		if (!Config.teclaLPuesta) ponerTeclaL(mc);
		pvVaciar.alTick(mc);
		reconexion.alTick(mc);
	}

	/** Asigna L al panel de CurvedNav y la quita de Logros para que no choquen. */
	private void ponerTeclaL(MinecraftClient mc) {
		for (KeyBinding tecla : mc.options.allKeys) {
			if (tecla.getId().equals("key.curvednav.open_panel")) {
				mc.options.advancementsKey.setBoundKey(InputUtil.UNKNOWN_KEY);
				tecla.setBoundKey(InputUtil.Type.KEYSYM.createFromCode(GLFW.GLFW_KEY_L));
				KeyBinding.updateKeysByCode();
				mc.options.write();
				Config.teclaLPuesta = true;
				Config.save();
				return;
			}
		}
	}
}

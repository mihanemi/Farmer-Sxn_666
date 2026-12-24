package com.kevin.pvfarm;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.client.gui.screen.Screen;

/**
 * Mantiene pulsado el clic derecho (tecla "usar").
 *
 * Minecraft suelta todas las teclas cuando se abre una pantalla (como el chat).
 * Por eso se vuelve a pulsar en CADA tick, antes de que el juego procese los controles.
 * Solo se mantiene sin pantalla o con el chat abierto: con el inventario u otros menús se suelta.
 */
public final class HoldUseController {
	private boolean sujetando = false;

	/** Llamar al INICIO de cada tick del cliente. */
	public void alInicioDelTick(MinecraftClient mc) {
		boolean quiere = Config.mantenerClicDerecho && mc.player != null && mc.world != null
			&& !(Config.autoReconectar && Reconexion.enLobby(mc));
		Screen pantalla = mc.currentScreen;
		boolean pantallaPermitida = pantalla == null || pantalla instanceof ChatScreen;

		if (quiere && pantallaPermitida) {
			mc.options.useKey.setPressed(true);
			sujetando = true;
		} else if (sujetando) {
			soltar(mc);
		}
	}

	public void soltar(MinecraftClient mc) {
		if (mc.options != null) {
			mc.options.useKey.setPressed(false);
		}
		sujetando = false;
	}
}

package com.kevin.pvfarm;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.client.gui.screen.GameMenuScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;

/**
 * Mantiene el clic derecho.
 * Sin ventanas abiertas se deja pulsada la tecla "usar". Con el chat, el menú de Escape
 * o el panel abiertos el juego no procesa las teclas, así que el clic se hace directamente.
 * Con el inventario, baúles u otros menús no hace nada.
 */
public final class HoldUseController {
	private boolean sujetando = false;
	private int espera = 0;

	/** Llamar al INICIO de cada tick del cliente. */
	public void alInicioDelTick(MinecraftClient mc) {
		boolean quiere = Config.mantenerClicDerecho && mc.player != null && mc.world != null
			&& !(Config.autoReconectar && Reconexion.enLobby(mc));
		Screen pantalla = mc.currentScreen;
		boolean pantallaPermitida = pantalla instanceof ChatScreen
			|| pantalla instanceof GameMenuScreen || pantalla instanceof PanelScreen;

		if (quiere && pantalla == null) {
			mc.options.useKey.setPressed(true);
			sujetando = true;
		} else if (quiere && pantallaPermitida) {
			if (--espera <= 0) {
				usar(mc);
				espera = 4; // mismo ritmo que al dejar el botón pulsado
			}
		} else if (sujetando) {
			soltar(mc);
		}
	}

	private void usar(MinecraftClient mc) {
		if (mc.crosshairTarget instanceof BlockHitResult bloque && bloque.getType() == HitResult.Type.BLOCK
				&& mc.interactionManager.interactBlock(mc.player, Hand.MAIN_HAND, bloque).isAccepted()) {
			mc.player.swingHand(Hand.MAIN_HAND);
			return;
		}
		mc.interactionManager.interactItem(mc.player, Hand.MAIN_HAND);
	}

	public void soltar(MinecraftClient mc) {
		if (mc.options != null) {
			mc.options.useKey.setPressed(false);
		}
		sujetando = false;
	}
}

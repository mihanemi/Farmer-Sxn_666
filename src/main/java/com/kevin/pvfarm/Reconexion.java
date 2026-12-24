package com.kevin.pvfarm;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.DisconnectedScreen;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.gui.screen.ingame.GenericContainerScreen;
import net.minecraft.client.gui.screen.multiplayer.ConnectScreen;
import net.minecraft.client.network.ServerAddress;
import net.minecraft.client.network.ServerInfo;
import net.minecraft.item.Items;
import net.minecraft.screen.GenericContainerScreenHandler;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;

/**
 * Autorreconexión a BlurKit.
 * - Al abrir el juego, o en la pantalla "Desconectado", vuelve a conectar.
 * - En el lobby (brújula en la casilla 5) abre el menú y entra a Gens OP.
 * Salir a mano con "Desconectarse" NO reconecta.
 */
public final class Reconexion {
	private static final String IP = "mc.blurkit.net";
	private static final int CASILLA_BRUJULA = 4;   // casilla 5 (se cuenta desde 0)
	private static final int CASILLA_RESPALDO = 14; // casilla 15 del menú

	private boolean inicioPendiente = true;
	private int esperaPantalla = 0;
	private int intentos = 0;
	private int esperaLobby = 30;
	private int esperaMenu = 0;

	public static boolean enLobby(MinecraftClient mc) {
		return mc.player != null && mc.player.getInventory().getStack(CASILLA_BRUJULA).isOf(Items.COMPASS);
	}

	public void alTick(MinecraftClient mc) {
		if (!Config.autoReconectar) {
			if (mc.currentScreen instanceof TitleScreen) inicioPendiente = false;
			esperaPantalla = 0;
			return;
		}
		if (mc.world == null) {
			fueraDelServidor(mc);
		} else if (enLobby(mc)) {
			enElLobby(mc);
		} else {
			// Ya está dentro de la modalidad: no se hace ningún clic
			intentos = 0;
			esperaLobby = 30;
			esperaMenu = 0;
		}
	}

	private void fueraDelServidor(MinecraftClient mc) {
		boolean inicio = inicioPendiente && mc.currentScreen instanceof TitleScreen && mc.getOverlay() == null;
		boolean caido = mc.currentScreen instanceof DisconnectedScreen;
		if (!inicio && !caido) {
			esperaPantalla = 0;
			return;
		}
		// 3 s las primeras 5 veces; después cada 15 s (por si no hay internet)
		if (++esperaPantalla < (intentos < 5 ? 60 : 300)) return;
		esperaPantalla = 0;
		inicioPendiente = false;
		intentos++;
		esperaLobby = 30;
		esperaMenu = 0;
		ConnectScreen.connect(new TitleScreen(), mc, ServerAddress.parse(IP),
			new ServerInfo("BlurKit", IP, ServerInfo.ServerType.OTHER), false, null);
	}

	private void enElLobby(MinecraftClient mc) {
		inicioPendiente = false;
		if (CurvedNavLink.corriendo()) CurvedNavLink.detener();

		if (mc.currentScreen instanceof GenericContainerScreen menu
				&& menu.getTitle().getString().toLowerCase().contains("modalidades")) {
			if (++esperaMenu < 10) return;   // medio segundo para que carguen los iconos
			GenericContainerScreenHandler h = menu.getScreenHandler();
			int destino = CASILLA_RESPALDO;
			for (int i = 0; i < h.getRows() * 9; i++) {
				if (h.getSlot(i).getStack().getName().getString().toLowerCase().contains("gens")) {
					destino = i;
					break;
				}
			}
			mc.interactionManager.clickSlot(h.syncId, destino, 0, SlotActionType.PICKUP, mc.player);
			mc.player.sendMessage(Text.literal("[PV Farm] Entrando a Gens (casilla " + (destino + 1) + ")"), false);
			mc.player.closeHandledScreen();
			esperaMenu = 0;
			esperaLobby = 200;   // si en 10 s sigue en el lobby, reintenta
			return;
		}

		esperaMenu = 0;
		if (mc.currentScreen != null || --esperaLobby > 0) return;
		mc.player.getInventory().setSelectedSlot(CASILLA_BRUJULA);
		mc.interactionManager.interactItem(mc.player, Hand.MAIN_HAND);
		esperaLobby = 100;   // si el menú no abre en 5 s, reintenta
	}
}

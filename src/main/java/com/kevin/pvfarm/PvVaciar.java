package com.kevin.pvfarm;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.ingame.GenericContainerScreen;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.screen.GenericContainerScreenHandler;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.text.Text;

/**
 * "Vaciar inv. farmeo".
 *
 * Mientras CurvedNav está farmeando y el inventario se llena:
 *   1. espera 1 segundo y pausa CurvedNav,
 *   2. escribe /pv N y espera a que se abra el baúl "Vault",
 *   3. pasa todo el inventario al baúl con shift+clic, EXCEPTO la herramienta
 *      (la casilla 1 de la barra rápida, que nunca se toca),
 *   4. cierra el baúl. Si el PV quedó lleno pasa al siguiente (/pv N+1) y repite;
 *      si no, reanuda CurvedNav.
 */
public final class PvVaciar {
	private enum Fase { INACTIVO, ESPERA_INICIAL, ESPERA_PANTALLA, MOVIENDO, VERIFICANDO, CERRANDO, REANUDAR }

	private static final int ESPERA_1S = 20;            // ticks
	private static final int TIMEOUT_PANTALLA = 100;    // 5 s para que abra el /pv
	private static final int CLICS_POR_TICK = 2;        // ritmo tranquilo, sin ráfagas

	private Fase fase = Fase.INACTIVO;
	private int espera = 0;
	private int enfriamiento = 0;
	private int indice = 0;
	private int reintentos = 0;
	private boolean pvLleno = false;

	public void alTick(MinecraftClient mc) {
		ClientPlayerEntity jugador = mc.player;
		if (jugador == null || !Config.vaciarInv) {
			if (fase != Fase.INACTIVO) fase = Fase.INACTIVO;
			return;
		}
		if (enfriamiento > 0) enfriamiento--;

		switch (fase) {
			case INACTIVO -> {
				// Solo actúa si CurvedNav está farmeando y el inventario está lleno
				if (enfriamiento == 0 && jugador.getInventory().getEmptySlot() == -1 && CurvedNavLink.corriendo()) {
					CurvedNavLink.detener();
					aviso(jugador, "Inventario lleno: guardando en /pv " + Config.pvActual + "…");
					reintentos = 0;
					fase = Fase.ESPERA_INICIAL;
					espera = ESPERA_1S;   // pausa de 1 segundo, sin parón brusco
				}
			}
			case ESPERA_INICIAL -> {
				if (--espera > 0) return;
				if (Config.pvActual > Config.TOTAL_PVS) {
					aviso(jugador, "Todos los PV (1-" + Config.TOTAL_PVS + ") están llenos. Vacía alguno o pulsa «Reiniciar PV».");
					terminar(false);
					return;
				}
				jugador.networkHandler.sendChatCommand("pv " + Config.pvActual);
				fase = Fase.ESPERA_PANTALLA;
				espera = TIMEOUT_PANTALLA;
			}
			case ESPERA_PANTALLA -> {
				if (mc.currentScreen instanceof GenericContainerScreen pantalla && esVault(pantalla)) {
					indice = 0;
					pvLleno = false;
					fase = Fase.MOVIENDO;
					espera = 0;
				} else if (--espera <= 0) {
					if (++reintentos <= 3) {
						fase = Fase.ESPERA_INICIAL;
						espera = ESPERA_1S;
					} else {
						aviso(jugador, "No se abrió el /pv " + Config.pvActual + ". Vaciado cancelado.");
						terminar(false);
					}
				}
			}
			case MOVIENDO -> {
				if (!(mc.currentScreen instanceof GenericContainerScreen pantalla) || !esVault(pantalla)) {
					fase = Fase.INACTIVO; // se cerró solo: se vuelve a evaluar
					return;
				}
				GenericContainerScreenHandler h = pantalla.getScreenHandler();
				int tamBaul = h.getRows() * 9;
				int herramienta = h.slots.size() - 9;   // casilla 1 de la barra rápida: NUNCA se toca
				int clics = 0;
				while (indice < h.slots.size() && clics < CLICS_POR_TICK) {
					int i = indice++;
					if (i < tamBaul || i == herramienta) continue;
					if (h.getSlot(i).getStack().isEmpty()) continue;
					mc.interactionManager.clickSlot(h.syncId, i, 0, SlotActionType.QUICK_MOVE, jugador);
					clics++;
				}
				if (indice >= h.slots.size()) {
					fase = Fase.VERIFICANDO;
					espera = 6;  // deja que el servidor confirme los movimientos
				}
			}
			case VERIFICANDO -> {
				if (--espera > 0) return;
				if (mc.currentScreen instanceof GenericContainerScreen pantalla && esVault(pantalla)) {
					GenericContainerScreenHandler h = pantalla.getScreenHandler();
					int tamBaul = h.getRows() * 9;
					int herramienta = h.slots.size() - 9;
					boolean sobran = false;
					for (int i = tamBaul; i < h.slots.size(); i++) {
						if (i != herramienta && !h.getSlot(i).getStack().isEmpty()) { sobran = true; break; }
					}
					boolean baulSinHueco = true;
					for (int i = 0; i < tamBaul; i++) {
						if (h.getSlot(i).getStack().isEmpty()) { baulSinHueco = false; break; }
					}
					// Solo cuenta como "PV lleno" si sobran cosas Y el baúl no tiene ningún hueco.
					// Si sobran pero hay huecos, el servidor rechaza esos ítems: no se pasa al siguiente PV.
					pvLleno = sobran && baulSinHueco;
					if (sobran && !baulSinHueco) {
						aviso(jugador, "Algunos ítems no se pudieron guardar en el /pv " + Config.pvActual + " (quedan en tu inventario).");
					}
				}
				fase = Fase.CERRANDO;
				espera = 10;
			}
			case CERRANDO -> {
				if (--espera > 0) return;
				jugador.closeHandledScreen();
				if (pvLleno) {
					Config.pvActual++;
					Config.save();
					reintentos = 0;
					fase = Fase.ESPERA_INICIAL;   // el inventario sigue lleno: siguiente PV
					espera = ESPERA_1S;
				} else {
					fase = Fase.REANUDAR;
					espera = ESPERA_1S;
				}
			}
			case REANUDAR -> {
				if (--espera > 0) return;
				boolean ok = CurvedNavLink.reanudar();
				aviso(jugador, ok ? "Listo: farmeo reanudado." : "Listo. No pude reanudar CurvedNav: actívalo tú.");
				terminar(false);
			}
		}
	}

	private void terminar(boolean reanudado) {
		fase = Fase.INACTIVO;
		enfriamiento = 200; // 10 s antes de volver a evaluar, para no entrar en bucle
	}

	private static boolean esVault(GenericContainerScreen pantalla) {
		return pantalla.getTitle().getString().toLowerCase().contains("vault");
	}

	private static void aviso(ClientPlayerEntity jugador, String texto) {
		jugador.sendMessage(Text.literal("[PV Farm] " + texto), true);
	}
}

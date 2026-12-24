package com.kevin.pvfarm;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.nio.file.Files;
import java.nio.file.Path;

/** Configuración guardada en .minecraft/config/pvfarm.json */
public final class Config {
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("pvfarm.json");

	public static final int TOTAL_PVS = 20;

	/** "Vaciar inv. farmeo": Sí / No */
	public static boolean vaciarInv = false;
	/** PV donde se sigue guardando (el primero que aún tiene espacio). */
	public static int pvActual = 1;
	/** Mantiene el clic derecho pulsado, incluso con el chat abierto. */
	public static boolean mantenerClicDerecho = false;

	/** Volver a entrar solo a BlurKit. */
	public static boolean autoReconectar = false;

	/** La tecla L ya se asignó a CurvedNav (solo se hace una vez). */
	public static boolean teclaLPuesta = false;

	private static final class Data {
		boolean teclaLPuesta;
		boolean autoReconectar;
		boolean vaciarInv;
		int pvActual = 1;
		boolean mantenerClicDerecho;
	}

	public static void load() {
		try {
			if (Files.exists(FILE)) {
				Data d = GSON.fromJson(Files.readString(FILE), Data.class);
				if (d != null) {
					vaciarInv = d.vaciarInv;
					pvActual = Math.max(1, Math.min(TOTAL_PVS + 1, d.pvActual));
					mantenerClicDerecho = d.mantenerClicDerecho;
					autoReconectar = d.autoReconectar;
					teclaLPuesta = d.teclaLPuesta;
				}
			}
		} catch (Exception e) {
			System.err.println("[PV Farm] No se pudo leer la configuración: " + e);
		}
	}

	public static void save() {
		try {
			Data d = new Data();
			d.vaciarInv = vaciarInv;
			d.pvActual = pvActual;
			d.mantenerClicDerecho = mantenerClicDerecho;
			d.autoReconectar = autoReconectar;
			d.teclaLPuesta = teclaLPuesta;
			Files.writeString(FILE, GSON.toJson(d));
		} catch (Exception e) {
			System.err.println("[PV Farm] No se pudo guardar la configuración: " + e);
		}
	}

	private Config() {}
}

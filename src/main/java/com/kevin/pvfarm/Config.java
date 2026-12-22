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

	/** Casilla "Llenar PVs": Sí / No */
	public static boolean llenarPvs = false;
	/** Cantidad de PVs a llenar (de /pv 1 a /pv N). Lo usará la fase 2. */
	public static int totalPvs = 20;
	/** Mantiene el clic derecho pulsado, incluso con el chat abierto. */
	public static boolean mantenerClicDerecho = false;

	private static final class Data {
		boolean llenarPvs;
		int totalPvs = 20;
		boolean mantenerClicDerecho;
	}

	public static void load() {
		try {
			if (Files.exists(FILE)) {
				Data d = GSON.fromJson(Files.readString(FILE), Data.class);
				if (d != null) {
					llenarPvs = d.llenarPvs;
					totalPvs = Math.max(1, Math.min(30, d.totalPvs));
					mantenerClicDerecho = d.mantenerClicDerecho;
				}
			}
		} catch (Exception e) {
			System.err.println("[PV Farm] No se pudo leer la configuración: " + e);
		}
	}

	public static void save() {
		try {
			Data d = new Data();
			d.llenarPvs = llenarPvs;
			d.totalPvs = totalPvs;
			d.mantenerClicDerecho = mantenerClicDerecho;
			Files.writeString(FILE, GSON.toJson(d));
		} catch (Exception e) {
			System.err.println("[PV Farm] No se pudo guardar la configuración: " + e);
		}
	}

	private Config() {}
}

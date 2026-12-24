package com.kevin.pvfarm;

import java.lang.reflect.Method;

/** Controla CurvedNav (si está instalado) sin depender de él: se usa reflexión. */
public final class CurvedNavLink {
	private static Object mod() {
		try {
			Class<?> c = Class.forName("com.curvednav.MainMod");
			return c.getMethod("get").invoke(null);
		} catch (Throwable t) {
			return null;
		}
	}

	public static boolean corriendo() {
		try {
			Object m = mod();
			if (m == null) return false;
			Object estado = m.getClass().getMethod("status").invoke(m);
			return (Boolean) estado.getClass().getMethod("isRunning").invoke(estado);
		} catch (Throwable t) {
			return false;
		}
	}

	public static void detener() {
		try {
			Object m = mod();
			if (m != null) m.getClass().getMethod("stop").invoke(m);
		} catch (Throwable t) {
			// sin CurvedNav, no hay nada que detener
		}
	}

	public static boolean reanudar() {
		try {
			Object m = mod();
			if (m == null) return false;
			Method start = m.getClass().getMethod("start");
			return (Boolean) start.invoke(m);
		} catch (Throwable t) {
			return false;
		}
	}

	private CurvedNavLink() {}
}

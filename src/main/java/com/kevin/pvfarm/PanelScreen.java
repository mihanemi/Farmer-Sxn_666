package com.kevin.pvfarm;

import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

/** Panel de PV Farm (tecla J). */
public class PanelScreen extends Screen {
	public PanelScreen() {
		super(Text.literal("PV Farm"));
	}

	private static String sn(boolean v) {
		return v ? "Sí" : "No";
	}

	@Override
	protected void init() {
		int x = this.width / 2 - 100;
		int y = Math.max(10, this.height / 2 - 52);

		this.addDrawableChild(ButtonWidget.builder(Text.literal("Vaciar inv. farmeo: " + sn(Config.vaciarInv)), b -> {
			Config.vaciarInv = !Config.vaciarInv;
			b.setMessage(Text.literal("Vaciar inv. farmeo: " + sn(Config.vaciarInv)));
			Config.save();
		}).dimensions(x, y, 200, 20).build());

		this.addDrawableChild(ButtonWidget.builder(Text.literal("Reiniciar PV (1-" + Config.TOTAL_PVS + ")  ·  ahora: /pv " + Math.min(Config.pvActual, Config.TOTAL_PVS)), b -> {
			Config.pvActual = 1;
			b.setMessage(Text.literal("Reiniciar PV (1-" + Config.TOTAL_PVS + ")  ·  ahora: /pv 1"));
			Config.save();
		}).dimensions(x, y + 26, 200, 20).build());

		this.addDrawableChild(ButtonWidget.builder(Text.literal("Mantener clic: " + sn(Config.mantenerClicDerecho)), b -> {
			Config.mantenerClicDerecho = !Config.mantenerClicDerecho;
			b.setMessage(Text.literal("Mantener clic: " + sn(Config.mantenerClicDerecho)));
			Config.save();
		}).dimensions(x, y + 52, 200, 20).build());

		this.addDrawableChild(ButtonWidget.builder(Text.literal("Autorreconexión: " + sn(Config.autoReconectar)), b -> {
			Config.autoReconectar = !Config.autoReconectar;
			b.setMessage(Text.literal("Autorreconexión: " + sn(Config.autoReconectar)));
			Config.save();
		}).dimensions(x, y + 78, 200, 20).build());

		this.addDrawableChild(ButtonWidget.builder(Text.literal("Cerrar"), b -> this.close())
			.dimensions(x, y + 110, 200, 20).build());
	}

	@Override
	public void close() {
		Config.save();
		super.close();
	}
}

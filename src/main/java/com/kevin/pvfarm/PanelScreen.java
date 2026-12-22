package com.kevin.pvfarm;

import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

/** Panel que se abre con la tecla N. */
public class PanelScreen extends Screen {
	private ButtonWidget botonLlenar;

	public PanelScreen() {
		super(Text.literal("PV Farm"));
	}

	private Text textoMantener() {
		return Text.literal("Mantener clic derecho: " + (Config.mantenerClicDerecho ? "Sí" : "No"));
	}

	private Text textoLlenar() {
		return Text.literal("Llenar PVs: " + (Config.llenarPvs ? "Sí" : "No"));
	}

	@Override
	protected void init() {
		int x = this.width / 2 - 100;
		int y = this.height / 2 - 20;

		botonLlenar = ButtonWidget.builder(textoLlenar(), b -> {
			Config.llenarPvs = !Config.llenarPvs;
			b.setMessage(textoLlenar());
			Config.save();
		}).dimensions(x, y, 200, 20).build();
		this.addDrawableChild(botonLlenar);

		this.addDrawableChild(ButtonWidget.builder(textoMantener(), b -> {
			Config.mantenerClicDerecho = !Config.mantenerClicDerecho;
			b.setMessage(textoMantener());
			Config.save();
		}).dimensions(x, y + 28, 200, 20).build());

		this.addDrawableChild(ButtonWidget.builder(Text.literal("Cerrar"), b -> this.close())
			.dimensions(x, y + 56, 200, 20).build());
	}

	@Override
	public void close() {
		Config.save();
		super.close();
	}
}

package de.luckymcdev.foundryengine.editor.client.panel.test;

import de.luckymcdev.foundryengine.Common;
import de.luckymcdev.foundryengine.editor.client.panel.annotation.AnnotatedPanel;
import de.luckymcdev.foundryengine.editor.client.panel.annotation.Widgets;
import imgui.type.ImBoolean;
import imgui.type.ImFloat;

public final class SmokeTestPanel extends AnnotatedPanel {
	public static final SmokeTestPanel INSTANCE = new SmokeTestPanel();

	@Widgets.Slider(label = "Volume", order = 1, min = 0.0f, max = 100.0f, format = "%.0f%%")
	private final ImFloat volume = new ImFloat(75.0f);

	@Widgets.Checkbox(label = "Muted", order = 2)
	private final ImBoolean muted = new ImBoolean(false);

	@Widgets.Combo(label = "Mode", order = 3)
	private final ToneMode mode = ToneMode.BALANCED;

	public SmokeTestPanel() {
		super(new Builder(Common.id("smoke_test")));
	}

	public enum ToneMode {QUIET, BALANCED, LOUD}
}

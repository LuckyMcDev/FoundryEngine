package de.luckymcdev.foundryengine.editor.client.panel.annotation;

import de.luckymcdev.foundryengine.editor.client.panel.Panel;
import de.luckymcdev.foundryengine.imgui.client.ImGraphicsExtractor;

public abstract class AnnotatedPanel extends Panel {

	protected AnnotatedPanel(Builder builder) {
		super(builder);
	}

	@Override
	public final void content(ImGraphicsExtractor g) {
		contentBeforeFields(g);
		for (FieldDescriptor d : FieldScanner.descriptorsOf(getClass())) {
			Renderers.render(d, this, g);
		}
		contentAfterFields(g);
	}

	protected void contentBeforeFields(ImGraphicsExtractor g) {
	}

	protected void contentAfterFields(ImGraphicsExtractor g) {
	}
}
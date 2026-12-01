package de.luckymcdev.foundryengine.editor.client.panel.annotation;

import de.luckymcdev.foundryengine.editor.client.panel.Panel;
import de.luckymcdev.foundryengine.imgui.client.ImGraphicsExtractor;

import java.lang.annotation.Annotation;
import java.lang.reflect.Field;

public interface FieldRenderer<A extends Annotation> {
	Class<A> annotation();

	boolean supports(Field field);

	void render(FieldDescriptor d, A a, Panel panel, ImGraphicsExtractor g);
}
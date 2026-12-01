package de.luckymcdev.foundryengine.editor.client.panel.annotation;

import de.luckymcdev.foundryengine.editor.client.panel.Panel;
import de.luckymcdev.foundryengine.imgui.client.ImGraphicsExtractor;
import imgui.ImGui;

import java.lang.annotation.Annotation;

public abstract class AbstractFieldRenderer<A extends Annotation> implements FieldRenderer<A> {
	protected static final float MIN_WIDGET_WIDTH = 80.0f;

	protected static String labelId(FieldDescriptor d) {
		return d.label() + "##" + d.field().getName();
	}

	protected static float labelAwareWidth(FieldDescriptor d) {
		float labelWidth = ImGui.calcTextSize(d.label()).x;
		float innerSpacing = ImGui.getStyle().getItemInnerSpacingX();
		float avail = ImGui.getContentRegionAvailX();
		return Math.max(MIN_WIDGET_WIDTH, avail - labelWidth - innerSpacing);
	}

	protected static void applyLabelAwareWidth(FieldDescriptor d) {
		ImGui.setNextItemWidth(labelAwareWidth(d));
	}

	protected abstract boolean widget(FieldDescriptor d, A a, Panel panel, ImGraphicsExtractor g);

	protected boolean disabled(FieldDescriptor d, A a, Panel panel) {
		return false;
	}

	@Override
	public final void render(FieldDescriptor d, A a, Panel panel, ImGraphicsExtractor g) {
		ImGui.pushID(d.field().getName());
		try {
			boolean dis = disabled(d, a, panel);
			if (dis) {
				ImGui.beginDisabled(true);
			}
			widget(d, a, panel, g);
			if (dis) {
				ImGui.endDisabled();
			}

			if (ImGui.isItemHovered() && !d.tooltip().isEmpty()) {
				ImGui.setTooltip(d.tooltip());
			}
		} finally {
			ImGui.popID();
		}
	}
}
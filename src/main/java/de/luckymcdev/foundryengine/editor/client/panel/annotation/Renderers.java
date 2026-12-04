package de.luckymcdev.foundryengine.editor.client.panel.annotation;

import de.luckymcdev.foundryengine.editor.client.panel.Panel;
import de.luckymcdev.foundryengine.imgui.client.ImGraphicsExtractor;
import imgui.ImGui;
import imgui.flag.ImGuiColorEditFlags;
import imgui.type.ImBoolean;
import imgui.type.ImFloat;
import imgui.type.ImInt;
import imgui.type.ImString;

import java.lang.annotation.Annotation;
import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

public final class Renderers {
	private static final Map<Class<? extends Annotation>, FieldRenderer<?>> REGISTRY = new HashMap<>();

	static {
		register(new SliderRenderer());
		register(new DragRenderer());
		register(new CheckboxRenderer());
		register(new TextFieldRenderer());
		register(new MultiLineRenderer());
		register(new IntInputRenderer());
		register(new ColorEditRenderer());
		register(new ComboRenderer());
	}

	public static <A extends Annotation> void register(FieldRenderer<A> r) {
		REGISTRY.put(r.annotation(), r);
	}

	static FieldRenderer<?> getRenderer(Class<? extends Annotation> type) {
		return REGISTRY.get(type);
	}

	static boolean hasRenderer(Class<? extends Annotation> type) {
		return REGISTRY.containsKey(type);
	}

	@SuppressWarnings("unchecked")
	static void render(FieldDescriptor d, Panel panel, ImGraphicsExtractor g) {
		FieldRenderer<Annotation> r = (FieldRenderer<Annotation>) REGISTRY.get(d.widget().annotationType());
		if (r != null) {
			r.render(d, d.widget(), panel, g);
		}
	}

	public static final class SliderRenderer extends AbstractFieldRenderer<Widgets.Slider> {
		@Override
		public Class<Widgets.Slider> annotation() {
			return Widgets.Slider.class;
		}

		@Override
		public boolean supports(Field f) {
			return f.getType() == ImFloat.class || f.getType() == ImInt.class;
		}

		@Override
		protected boolean widget(FieldDescriptor d, Widgets.Slider a, Panel panel, ImGraphicsExtractor g) {
			Object v = d.readValue(panel);
			applyLabelAwareWidth(d);
			if (v instanceof ImFloat f) {
				return ImGui.sliderFloat(labelId(d), f.getData(), a.min(), a.max(), a.format());
			}
			if (v instanceof ImInt i) {
				return ImGui.sliderInt(labelId(d), i.getData(), (int) a.min(), (int) a.max(), a.format());
			}
			return false;
		}
	}

	public static final class DragRenderer extends AbstractFieldRenderer<Widgets.Drag> {
		@Override
		public Class<Widgets.Drag> annotation() {
			return Widgets.Drag.class;
		}

		@Override
		public boolean supports(Field f) {
			return f.getType() == ImFloat.class || f.getType() == ImInt.class;
		}

		@Override
		protected boolean widget(FieldDescriptor d, Widgets.Drag a, Panel panel, ImGraphicsExtractor g) {
			Object v = d.readValue(panel);
			applyLabelAwareWidth(d);
			if (v instanceof ImFloat f) {
				return ImGui.dragFloat(labelId(d), f.getData(), a.speed(), a.min(), a.max(), a.format());
			}
			if (v instanceof ImInt i) {
				return ImGui.dragInt(labelId(d), i.getData(), a.speed(), (int) a.min(), (int) a.max());
			}
			return false;
		}
	}

	public static final class CheckboxRenderer extends AbstractFieldRenderer<Widgets.Checkbox> {
		@Override
		public Class<Widgets.Checkbox> annotation() {
			return Widgets.Checkbox.class;
		}

		@Override
		public boolean supports(Field f) {
			return f.getType() == ImBoolean.class;
		}

		@Override
		protected boolean widget(FieldDescriptor d, Widgets.Checkbox a, Panel panel, ImGraphicsExtractor g) {
			return ImGui.checkbox(labelId(d), (ImBoolean) d.readValue(panel));
		}
	}

	public static final class TextFieldRenderer extends AbstractFieldRenderer<Widgets.TextField> {
		@Override
		public Class<Widgets.TextField> annotation() {
			return Widgets.TextField.class;
		}

		@Override
		public boolean supports(Field f) {
			return f.getType() == ImString.class;
		}

		@Override
		protected boolean widget(FieldDescriptor d, Widgets.TextField a, Panel panel, ImGraphicsExtractor g) {
			ImString s = (ImString) d.readValue(panel);
			applyLabelAwareWidth(d);
			return a.hint().isEmpty()
				? ImGui.inputText(labelId(d), s)
				: ImGui.inputTextWithHint(labelId(d), a.hint(), s);
		}
	}

	public static final class MultiLineRenderer extends AbstractFieldRenderer<Widgets.MultiLine> {
		@Override
		public Class<Widgets.MultiLine> annotation() {
			return Widgets.MultiLine.class;
		}

		@Override
		public boolean supports(Field f) {
			return f.getType() == ImString.class;
		}

		@Override
		protected boolean widget(FieldDescriptor d, Widgets.MultiLine a, Panel panel, ImGraphicsExtractor g) {
			ImString s = (ImString) d.readValue(panel);
			float h = a.height() > 0.0f ? a.height() : ImGui.getContentRegionAvailY();
			float w = labelAwareWidth(d);
			return ImGui.inputTextMultiline(labelId(d), s, w, h, 0);
		}
	}

	public static final class IntInputRenderer extends AbstractFieldRenderer<Widgets.IntInput> {
		@Override
		public Class<Widgets.IntInput> annotation() {
			return Widgets.IntInput.class;
		}

		@Override
		public boolean supports(Field f) {
			return f.getType() == ImInt.class;
		}

		@Override
		protected boolean widget(FieldDescriptor d, Widgets.IntInput a, Panel panel, ImGraphicsExtractor g) {
			ImInt v = (ImInt) d.readValue(panel);
			applyLabelAwareWidth(d);
			boolean changed = ImGui.inputInt(labelId(d), v);
			int clamped = Math.clamp(v.get(), a.min(), a.max());
			if (clamped != v.get()) {
				v.set(clamped);
				changed = true;
			}
			return changed;
		}
	}

	public static final class ColorEditRenderer extends AbstractFieldRenderer<Widgets.ColorEdit> {
		@Override
		public Class<Widgets.ColorEdit> annotation() {
			return Widgets.ColorEdit.class;
		}

		@Override
		public boolean supports(Field f) {
			return f.getType() == float[].class;
		}

		@Override
		protected boolean widget(FieldDescriptor d, Widgets.ColorEdit a, Panel panel, ImGraphicsExtractor g) {
			float[] col = (float[]) d.readValue(panel);
			int flags = 0;
			if (!a.inputs()) {
				flags |= ImGuiColorEditFlags.NoInputs;
			}
			if (!a.picker()) {
				flags |= ImGuiColorEditFlags.NoPicker;
			}
			if (a.alpha()) {
				flags |= ImGuiColorEditFlags.AlphaPreviewHalf;
			}

			if (a.inputs()) {
				applyLabelAwareWidth(d);
			} else {
				ImGui.setNextItemWidth(40.0f);
			}
			return a.alpha()
				? ImGui.colorEdit4(labelId(d), col, flags)
				: ImGui.colorEdit3(labelId(d), col, flags);
		}
	}

	public static final class ComboRenderer extends AbstractFieldRenderer<Widgets.Combo> {
		@Override
		public Class<Widgets.Combo> annotation() {
			return Widgets.Combo.class;
		}

		@Override
		public boolean supports(Field f) {
			return f.getType().isEnum();
		}

		@Override
		protected boolean widget(FieldDescriptor d, Widgets.Combo a, Panel panel, ImGraphicsExtractor g) {
			Object[] constants = d.field().getType().getEnumConstants();
			String[] labels = new String[constants.length];
			Object value = d.readValue(panel);
			int current = 0;
			for (int i = 0; i < constants.length; i++) {
				labels[i] = constants[i].toString();
				if (constants[i].equals(value)) {
					current = i;
				}
			}
			ImInt sel = new ImInt(current);

			applyLabelAwareWidth(d);
			if (ImGui.combo(labelId(d), sel, labels)) {
				d.writeValue(panel, constants[sel.get()]);
				return true;
			}
			return false;
		}
	}
}
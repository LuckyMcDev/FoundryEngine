package de.luckymcdev.foundryengine.editor.client.panel.annotation;

import java.lang.annotation.Annotation;
import java.lang.reflect.Field;

public final class FieldDescriptor {
	private final Field field;
	private final Annotation widget;
	private final String label;
	private final int order;
	private final String group;
	private final String tooltip;

	FieldDescriptor(Field field, Annotation widget, WidgetMeta meta) {
		this.field = field;
		this.widget = widget;
		this.label = meta.readString(widget, "label").orElse(field.getName());
		this.order = meta.readInt(widget, "order").orElse(0);
		this.group = meta.readString(widget, "group").orElse("");
		this.tooltip = meta.readString(widget, "tooltip").orElse("");
	}

	public Field field() {
		return field;
	}

	public Annotation widget() {
		return widget;
	}

	public String label() {
		return label;
	}

	public int order() {
		return order;
	}

	public String group() {
		return group;
	}

	public String tooltip() {
		return tooltip;
	}

	@SuppressWarnings("unchecked")
	public <A extends Annotation> A widgetAs(Class<A> type) {
		return (A) widget;
	}

	public void writeValue(Object panel, Object value) {
		try {
			if (!field.canAccess(panel)) {
				field.setAccessible(true);
			}
			field.set(panel, value);
		} catch (IllegalAccessException e) {
			throw new IllegalStateException("Cannot write " + field, e);
		}
	}

	public Object readValue(Object panel) {
		try {
			if (!field.canAccess(panel)) {
				field.setAccessible(true);
			}
			return field.get(panel);
		} catch (IllegalAccessException e) {
			throw new IllegalStateException("Cannot read " + field, e);
		}
	}
}
package de.luckymcdev.foundryengine.editor.client.panel.annotation;

import java.lang.annotation.Annotation;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

final class FieldScanner {
	private static final Map<Class<?>, List<FieldDescriptor>> CACHE = new ConcurrentHashMap<>();

	static List<FieldDescriptor> descriptorsOf(Class<?> panelType) {
		return CACHE.computeIfAbsent(panelType, FieldScanner::scan);
	}

	private static List<FieldDescriptor> scan(Class<?> panelType) {
		List<FieldDescriptor> out = new ArrayList<>();
		for (Class<?> c = panelType; c != null && c != Object.class; c = c.getSuperclass()) {
			for (Field f : c.getDeclaredFields()) {
				Annotation widget = findWidgetAnnotation(f);
				if (widget == null) {
					continue;
				}

				validate(panelType, f, widget);
				WidgetMeta meta = WidgetMeta.of(widget.annotationType());
				out.add(new FieldDescriptor(f, widget, meta));
			}
		}
		out.sort(Comparator.comparingInt(FieldDescriptor::order)
			.thenComparing(d -> d.field().getName()));
		return List.copyOf(out);
	}

	private static void validate(Class<?> panelType, Field f, Annotation widget) {
		if (Modifier.isStatic(f.getModifiers())) {
			throw new IllegalStateException(
				"Annotated field must be an instance field: " + f
					+ " in " + panelType.getName());
		}
		if (!Renderers.hasRenderer(widget.annotationType())) {
			throw new IllegalStateException(
				"No FieldRenderer registered for @" + widget.annotationType().getSimpleName()
					+ " on " + f);
		}
		FieldRenderer<?> r = Renderers.getRenderer(widget.annotationType());
		if (!r.supports(f)) {
			throw new IllegalStateException(
				"@" + widget.annotationType().getSimpleName()
					+ " does not support field type " + f.getType().getName()
					+ " (" + f + ")");
		}
	}

	private static Annotation findWidgetAnnotation(Field f) {
		for (Annotation a : f.getAnnotations()) {
			if (a.annotationType().isAnnotationPresent(Widget.class)) {
				return a;
			}
		}
		return null;
	}
}
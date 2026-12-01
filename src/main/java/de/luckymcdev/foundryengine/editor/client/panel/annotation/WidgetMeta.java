package de.luckymcdev.foundryengine.editor.client.panel.annotation;

import java.lang.annotation.Annotation;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

final class WidgetMeta {
	private static final String[] SHARED = {"label", "order", "group", "tooltip"};

	private final Map<String, Method> methods = HashMap.newHashMap(SHARED.length);

	static WidgetMeta of(Class<? extends Annotation> type) {
		WidgetMeta meta = new WidgetMeta();
		for (String name : SHARED) {
			try {
				meta.methods.put(name, type.getMethod(name));
			} catch (NoSuchMethodException ignored) {
				// annotation doesn't declare this attribute; leave absent
			}
		}
		return meta;
	}

	private Optional<Object> read(Annotation a, String name) {
		Method m = methods.get(name);
		if (m == null) {
			return Optional.empty();
		}
		try {
			return Optional.of(m.invoke(a));
		} catch (ReflectiveOperationException e) {
			return Optional.empty();
		}
	}

	Optional<String> readString(Annotation a, String name) {
		return read(a, name)
			.filter(v -> v instanceof String s && !s.isEmpty())
			.map(String.class::cast);
	}

	Optional<Integer> readInt(Annotation a, String name) {
		return read(a, name)
			.filter(Integer.class::isInstance)
			.map(Integer.class::cast);
	}
}
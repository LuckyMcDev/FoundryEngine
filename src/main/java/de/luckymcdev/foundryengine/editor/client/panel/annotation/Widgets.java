// Slider.java
package de.luckymcdev.foundryengine.editor.client.panel.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

public final class Widgets {
	@Widget
	@Retention(RetentionPolicy.RUNTIME)
	@Target(ElementType.FIELD)
	public @interface Slider {
		String label() default "";

		int order() default 0;

		String group() default "";

		String tooltip() default "";

		float min() default 0.0f;

		float max() default 1.0f;

		String format() default "%.2f";
	}

	@Widget
	@Retention(RetentionPolicy.RUNTIME)
	@Target(ElementType.FIELD)
	public @interface Drag {
		String label() default "";

		int order() default 0;

		String group() default "";

		String tooltip() default "";

		float speed() default 0.1f;

		float min() default -Float.MAX_VALUE;

		float max() default Float.MAX_VALUE;

		String format() default "%.2f";
	}

	@Widget
	@Retention(RetentionPolicy.RUNTIME)
	@Target(ElementType.FIELD)
	public @interface Checkbox {
		String label() default "";

		int order() default 0;

		String group() default "";

		String tooltip() default "";
	}

	@Widget
	@Retention(RetentionPolicy.RUNTIME)
	@Target(ElementType.FIELD)
	public @interface TextField {
		String label() default "";

		int order() default 0;

		String group() default "";

		String tooltip() default "";

		String hint() default "";
	}

	@Widget
	@Retention(RetentionPolicy.RUNTIME)
	@Target(ElementType.FIELD)
	public @interface MultiLine {
		String label() default "";

		int order() default 0;

		String group() default "";

		String tooltip() default "";

		float height() default 120.0f;   // 0 = fill remaining region
	}

	@Widget
	@Retention(RetentionPolicy.RUNTIME)
	@Target(ElementType.FIELD)
	public @interface IntInput {
		String label() default "";

		int order() default 0;

		String group() default "";

		String tooltip() default "";

		int min() default Integer.MIN_VALUE;

		int max() default Integer.MAX_VALUE;
	}

	@Widget
	@Retention(RetentionPolicy.RUNTIME)
	@Target(ElementType.FIELD)
	public @interface ColorEdit {
		String label() default "";

		int order() default 0;

		String group() default "";

		String tooltip() default "";

		boolean alpha() default true;   // float[4] vs float[3]

		boolean inputs() default true;

		boolean picker() default true;
	}

	@Widget
	@Retention(RetentionPolicy.RUNTIME)
	@Target(ElementType.FIELD)
	public @interface Combo {
		String label() default "";

		int order() default 0;

		String group() default "";

		String tooltip() default "";
	}
}
package de.luckymcdev.foundryengine.cutscene.common.util;

import net.minecraft.util.EasingType;
import net.minecraft.util.Mth;

public enum LerpType implements LerpOperation<Float> {
	LINEAR(EasingType.LINEAR),

	SINE_IN(EasingType.IN_SINE),
	SINE_OUT(EasingType.OUT_SINE),
	SINE_IN_OUT(EasingType.IN_OUT_SINE),

	CUBIC_IN(EasingType.IN_CUBIC),
	CUBIC_OUT(EasingType.OUT_CUBIC),
	CUBIC_IN_OUT(EasingType.IN_OUT_CUBIC),

	QUINT_IN(EasingType.IN_QUINT),
	QUINT_OUT(EasingType.OUT_QUINT),
	QUINT_IN_OUT(EasingType.IN_OUT_QUINT),

	BOUNCE_OUT(EasingType.OUT_BOUNCE),
	BOUNCE_IN(EasingType.IN_BOUNCE),
	BOUNCE_IN_OUT(EasingType.IN_OUT_BOUNCE);

	private final EasingType easing;

	LerpType(EasingType easing) {
		this.easing = easing;
	}

	public static LerpType fromString(String name) {
		if (name == null) {
			return LINEAR;
		}
		for (LerpType lerpType : values()) {
			if (lerpType.name().equalsIgnoreCase(name)) {
				return lerpType;
			}
			if (lerpType.easing.toString().equalsIgnoreCase(name)) {
				return lerpType;
			}
		}
		return LINEAR;
	}

	@Override
	public Float compute(Float t) {
		if (t == null) {
			return 0.0f;
		}
		float clamped = Mth.clamp(t, 0.0f, 1.0f);
		return easing.apply(clamped);
	}
}

package de.luckymcdev.foundryengine.manager.common;

import de.luckymcdev.foundryengine.savedata.common.SaveSection;
import de.luckymcdev.foundryengine.savedata.common.SavedDataManager;
import net.minecraft.nbt.CompoundTag;

public interface Persistable {
	SaveSection saveSection();

	default SavedDataManager.Scope saveScope() {
		return SavedDataManager.Scope.WORLD;
	}

	CompoundTag saveData();

	void loadData(CompoundTag data);
}

package de.luckymcdev.foundryengine.render.client.obj;

import de.luckymcdev.foundryengine.Common;
import de.luckymcdev.foundryengine.manager.common.EngineManager;
import net.neoforged.neoforge.client.event.AddClientReloadListenersEvent;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import org.jetbrains.annotations.ApiStatus;

import java.util.ArrayList;
import java.util.List;

public class ObjModelManager implements EngineManager, ResourceManagerReloadListener {
	private static final int MAX_OBJ_MODELS = 256;

	public List<ObjModel> OBJ_MODELS = new ArrayList<>();

	public void onAddClientReloadListeners(AddClientReloadListenersEvent event) {
		event.addListener(Common.id("obj_models"), this);
	}

	public ObjModel registerObjModel(ObjModel objModel) {
		OBJ_MODELS.add(objModel);
		while (OBJ_MODELS.size() > MAX_OBJ_MODELS) {
			OBJ_MODELS.removeFirst();
		}
		return objModel;
	}

	@ApiStatus.Internal
	public void loadModels() {
		OBJ_MODELS.forEach(ObjModel::loadModel);
	}

	@Override
	public void onResourceManagerReload(ResourceManager resourceManager) {
		loadModels();
	}
}
package de.luckymcdev.foundryengine.network.common.packet.sync;

import de.luckymcdev.foundryengine.Common;
import de.luckymcdev.foundryengine.manager.common.Persistable;
import de.luckymcdev.foundryengine.network.common.AbstractPacket;
import de.luckymcdev.foundryengine.network.common.PacketBounds;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record SavedDataSyncPacket(CompoundTag data) implements AbstractPacket<SavedDataSyncPacket> {

	public static final Type<SavedDataSyncPacket> TYPE = AbstractPacket.createType(Common.id("savedata_sync"));

	public static final StreamCodec<RegistryFriendlyByteBuf, SavedDataSyncPacket> CODEC = StreamCodec.composite(
		AbstractPacket.GENEROUS_NBT_CODEC, SavedDataSyncPacket::data,
		SavedDataSyncPacket::new
	);

	public static final Definition<SavedDataSyncPacket> DEFINITION = new Definition<>(
		TYPE,
		PacketBounds.CLIENT,
		CODEC,
		(packet, ctx) -> handleClient(packet, ctx),
		null
	);

	private static void handleClient(SavedDataSyncPacket packet, IPayloadContext ctx) {
		ctx.enqueueWork(() -> {
			Common.getSavedDataManager().setData(packet.data());
			for (Persistable manager : Common.getManagers().getAll(Persistable.class)) {
				manager.loadData(Common.getSavedDataManager().getSection(manager.saveSection()));
			}
		});
	}

	@Override
	public Type<SavedDataSyncPacket> getType() {
		return TYPE;
	}

	@Override
	public PacketBounds getBoundTo() {
		return PacketBounds.CLIENT;
	}

	@Override
	public StreamCodec<RegistryFriendlyByteBuf, SavedDataSyncPacket> getCodec() {
		return CODEC;
	}
}

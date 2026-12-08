package de.luckymcdev.foundryengine.editor.client.panel.editor;

import de.luckymcdev.foundryengine.Common;
import de.luckymcdev.foundryengine.area.common.AABBArea;
import de.luckymcdev.foundryengine.area.common.Area;
import de.luckymcdev.foundryengine.area.common.AreaManager;
import de.luckymcdev.foundryengine.area.common.BlockArea;
import de.luckymcdev.foundryengine.editor.client.config.PanelCategory;
import de.luckymcdev.foundryengine.editor.client.panel.Panel;
import de.luckymcdev.foundryengine.editor.client.popup.PopUp;
import de.luckymcdev.foundryengine.imgui.client.ImColorVariant;
import de.luckymcdev.foundryengine.imgui.client.ImGraphicsExtractor;
import de.luckymcdev.foundryengine.imgui.client.icon.ImIcons;
import de.luckymcdev.foundryengine.network.common.packet.editor.AreaPacket;
import de.luckymcdev.foundryengine.util.common.color.Color;
import imgui.ImGui;
import imgui.flag.ImGuiColorEditFlags;
import imgui.flag.ImGuiInputTextFlags;
import imgui.flag.ImGuiPopupFlags;
import imgui.flag.ImGuiWindowFlags;
import imgui.type.ImBoolean;
import imgui.type.ImInt;
import imgui.type.ImString;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.Map;

public class AreaPanel extends Panel {
	public static final AreaPanel INSTANCE = new AreaPanel();

	private static final float LEFT_PANEL_WIDTH = 240.0f;
	private final ImString newAreaName = new ImString(64);
	private final ImInt areaSizeX = new ImInt(5);
	private final ImInt areaSizeY = new ImInt(4);
	private final ImInt areaSizeZ = new ImInt(5);
	private final ImInt areaOffsetY = new ImInt(0);
	private final ImBoolean creatingBlockArea = new ImBoolean(false);
	private final PopUp createAreaPopup = new PopUp(
		Common.id("area_create"), "Create Area", true,
		ImGuiPopupFlags.None, ImGuiWindowFlags.AlwaysAutoResize
	) {
		@Override
		public void content() {
			renderCreateForm();
		}
	};
	private final List<PopUp> popups = List.of(createAreaPopup);
	private float[] newAreaColor;
	private int selectedIndex = -1;

	private AreaPanel() {
		super(new Builder(Common.id("area_panel"))
			.icon(ImIcons.MAP)
			.category(PanelCategory.EDITOR)
			.menuBar(true));
		newAreaColor = Area.DEFAULT_COLOR.toFloatArray();
	}

	@Override
	public void content(ImGraphicsExtractor g) {
		if (!requireWorld("You need to join a world to manage areas.")) {
			return;
		}

		renderMenuBar();
		ImGui.separator();

		List<Area> areas = getAreas();
		renderLeftPanel(g, areas);
		ImGui.sameLine();
		renderRightPanel(g, areas);
	}

	public List<PopUp> getPopups() {
		return popups;
	}

	private void renderMenuBar() {
		menuBar(() -> {
			if (ImGui.menuItem(ImIcons.PLUS + " New")) {
				resetCreateForm();
				createAreaPopup.open();
			}
			if (ImGui.menuItem(ImIcons.ROTATE_RIGHT + " Sync")) {
				Common.getNetworkManager().sendToServer(AreaPacket.requestSync());
				setStatus("Sync requested.");
			}
		});
	}

	private void resetCreateForm() {
		newAreaName.set("");
		areaSizeX.set(5);
		areaSizeY.set(4);
		areaSizeZ.set(5);
		areaOffsetY.set(0);
		creatingBlockArea.set(false);
		newAreaColor = Area.DEFAULT_COLOR.toFloatArray();
	}

	private void renderCreateForm() {
		ImGui.textColored(0.6f, 0.85f, 1.0f, 1.0f, ImIcons.PLUS + " Create New Area");
		ImGui.setNextItemWidth(300);
		ImGui.inputTextWithHint("Name", "area_name (or namespace:path)", newAreaName,
			ImGuiInputTextFlags.EnterReturnsTrue);

		ImGui.checkbox("Single Block", creatingBlockArea);
		ImGui.sameLine();
		ImGui.textDisabled("(?)");
		if (ImGui.isItemHovered()) {
			ImGui.setTooltip("Creates a single-block area at your feet instead of a box area.");
		}

		if (!creatingBlockArea.get()) {
			ImGui.text("Size");
			ImGui.setNextItemWidth(80);
			ImGui.inputInt("X##sizeX", areaSizeX);
			ImGui.sameLine();
			ImGui.setNextItemWidth(80);
			ImGui.inputInt("Y##sizeY", areaSizeY);
			ImGui.sameLine();
			ImGui.setNextItemWidth(80);
			ImGui.inputInt("Z##sizeZ", areaSizeZ);
		}

		ImGui.setNextItemWidth(100);
		ImGui.inputInt("Y-offset##offsetY", areaOffsetY);
		ImGui.colorEdit3("Color##newAreaColor", newAreaColor);

		ImGui.spacing();
		boolean validInput = !newAreaName.get().trim().isBlank()
			&& (creatingBlockArea.get() || (areaSizeX.get() > 0 && areaSizeY.get() > 0 && areaSizeZ.get() > 0));

		ImGui.beginDisabled(!validInput);
		boolean createClicked;
		try {
			createClicked = ImGui.button("Create", 140, 0);
		} finally {
			ImGui.endDisabled();
		}

		if (createClicked) {
			createArea(newAreaName.get().trim());
			createAreaPopup.close();
		}

		ImGui.sameLine();
		if (ImGui.button("Cancel", 140, 0)) {
			createAreaPopup.close();
		}
	}

	private void renderLeftPanel(ImGraphicsExtractor g, List<Area> areas) {
		g.scrollableRegion("##area_list", LEFT_PANEL_WIDTH, 0, true, () -> {
			if (areas.isEmpty()) {
				g.emptyState("No areas.");
			} else {
				for (int i = 0; i < areas.size(); i++) {
					int index = i;
					Area a = areas.get(i);
					boolean sel = (i == selectedIndex);

					g.withId(i, () -> {
						Color color = a.color();
						ImGui.colorButton("##area_color",
							color.r(), color.g(), color.b(), color.a(),
							ImGuiColorEditFlags.NoTooltip | ImGuiColorEditFlags.NoDragDrop | ImGuiColorEditFlags.NoAlpha, 12, 12);
						ImGui.sameLine();

						String label = a.id() + "##area_" + index;
						float selectableWidth = ImGui.getContentRegionAvailX();
						if (ImGui.selectable(label, sel, 0, selectableWidth, 0)) {
							selectedIndex = sel ? -1 : index;
						}
					});
				}
			}
		});
	}

	private void renderRightPanel(ImGraphicsExtractor g, List<Area> areas) {
		g.scrollableRegion("##area_detail", 0, 0, false, () -> {
			if (selectedIndex < 0 || selectedIndex >= areas.size()) {
				g.emptyState("Select an area on the left.");
				return;
			}

			Area area = areas.get(selectedIndex);

			ImGui.textWrapped(area.id().toString());
			ImGui.separator();

			ImGui.text("Dimension: " + area.dimension().identifier());
			ImGui.spacing();

			var b = area.bounds();
			ImGui.text(String.format("Min: (%.0f, %.0f, %.0f)", b.minX, b.minY, b.minZ));
			ImGui.text(String.format("Max: (%.0f, %.0f, %.0f)", b.maxX, b.maxY, b.maxZ));
			ImGui.text(String.format("Size: %.0f x %.0f x %.0f",
				b.maxX - b.minX, b.maxY - b.minY, b.maxZ - b.minZ));

			ImGui.spacing();
			Color color = area.color();
			float[] col = {color.r(), color.g(), color.b(), color.a()};
			ImGui.colorEdit4("##area_detail_color", col,
				ImGuiColorEditFlags.NoInputs | ImGuiColorEditFlags.NoPicker | ImGuiColorEditFlags.NoAlpha);
			ImGui.sameLine();
			ImGui.text("Color");

			ImGui.spacing();

			Map<String, Identifier> links = area.linkedAreas();
			if (!links.isEmpty()) {
				ImGui.text("Linked Areas:");
				ImGui.indent();
				for (var entry : links.entrySet()) {
					ImGui.textWrapped(entry.getKey() + " -> " + entry.getValue());
				}
				ImGui.unindent();
				ImGui.spacing();
			}

			if (g.button(ImIcons.TRASH + " Delete " + area.id(), ImColorVariant.RED)) {
				Common.getNetworkManager().sendToServer(AreaPacket.remove(area.id()));
				selectedIndex = -1;
				setStatus("Deleted: " + area.id());
			}
		});
	}

	private List<Area> getAreas() {
		Minecraft mc = Minecraft.getInstance();
		if (mc.level == null) {
			return List.of();
		}
		AreaManager manager = Common.getAreaManager();
		return manager.getAreasForDimension(mc.level.dimension());
	}

	private void createArea(String name) {
		Minecraft mc = Minecraft.getInstance();
		if (mc.player == null || mc.level == null) {
			return;
		}

		Color color = new Color(newAreaColor);
		int colon = name.indexOf(':');
		Identifier id = colon >= 0
			? Identifier.fromNamespaceAndPath(name.substring(0, colon), name.substring(colon + 1))
			: Common.id(name);

		Area area;
		if (creatingBlockArea.get()) {
			var playerPos = mc.player.blockPosition();
			int offsetY = areaOffsetY.get();
			area = BlockArea.of(id, new BlockPos(playerPos.getX(), playerPos.getY() + offsetY, playerPos.getZ()), mc.level.dimension(), color);
		} else {
			int sizeX = areaSizeX.get();
			int sizeY = areaSizeY.get();
			int sizeZ = areaSizeZ.get();
			int offsetY = areaOffsetY.get();

			var playerPos = mc.player.position();
			double centerY = playerPos.y + offsetY;

			var min = new Vec3(
				playerPos.x - sizeX / 2.0,
				centerY - sizeY / 2.0,
				playerPos.z - sizeZ / 2.0
			);
			var max = new Vec3(
				playerPos.x + sizeX / 2.0,
				centerY + sizeY / 2.0,
				playerPos.z + sizeZ / 2.0
			);

			area = AABBArea.of(id, min, max, mc.level.dimension(), color);
		}

		Common.getNetworkManager().sendToServer(AreaPacket.create(area));
		setStatus("Area creation request sent: " + id);
	}
}
package de.luckymcdev.foundryengine.editor.client.panel.tool;

import de.luckymcdev.foundryengine.Client;
import de.luckymcdev.foundryengine.Common;
import de.luckymcdev.foundryengine.editor.client.config.PanelCategory;
import de.luckymcdev.foundryengine.editor.client.panel.Panel;
import de.luckymcdev.foundryengine.imgui.client.ImGraphicsExtractor;
import de.luckymcdev.foundryengine.imgui.client.icon.ImIcons;
import de.luckymcdev.foundryengine.post.PostProcessingMod;
import de.luckymcdev.foundryengine.post.client.internal.PostEffectEntry;
import imgui.ImGui;
import imgui.flag.ImGuiCol;
import imgui.flag.ImGuiStyleVar;

import java.util.List;

public class EffectPanel extends Panel {
	public static final EffectPanel INSTANCE = new EffectPanel();

	public EffectPanel() {
		super(new Builder(Common.id("effect_panel"))
			.icon(ImIcons.SLIDERS)
			.category(PanelCategory.TOOLS));
	}

	@Override
	public void content(ImGraphicsExtractor g) {
		if (!PostProcessingMod.isEnabled()) {
			g.emptyState("Post Processing is disabled.");
			return;
		}
		var mgr = Client.getPostEffectManager();
		if (mgr == null) {
			g.emptyState("Post Processing is unavailable.");
			return;
		}
		List<PostEffectEntry> entries = mgr.getRegistry().getEntries();

		int enabledCount = (int) entries.stream().filter(PostEffectEntry::isEnabled).count();

		g.cardBegin("##effects_header");
		ImGui.text(ImIcons.SLIDERS + "  Post Processing Effects");
		ImGui.sameLine();
		ImGui.textDisabled("(" + enabledCount + "/" + entries.size() + " active)");
		g.cardEnd();

		ImGui.spacing();

		if (entries.isEmpty()) {
			g.emptyState("No post-processing effects registered.");
			return;
		}

		for (var entry : entries) {
			renderEffectCard(g, entry);
		}

		ImGui.dummy(0, 4);

		int activeCount = (int) entries.stream().filter(PostEffectEntry::isActive).count();
		if (activeCount > 0) {
			g.section("Active Effects", () -> {
				for (var entry : entries) {
					if (entry.isEnabled()) {
						renderActiveIndicator(entry);
					}
				}
			});
		}
	}

	private void renderEffectCard(ImGraphicsExtractor g, PostEffectEntry entry) {
		boolean enabled = entry.isEnabled();
		String path = entry.getId().getPath();

		g.withStack(() -> {
			g.setStyleVar(ImGuiStyleVar.FramePadding, 8, 6);
			g.withStyleColor(ImGuiCol.ChildBg, enabled ? 0x1A4CAF50 : 0x1A666666, () ->
				g.scrollableRegion("##effect_" + path, 0, ImGui.getTextLineHeightWithSpacing() + 20, true, () ->
					g.withGroup(() -> {
						if (ImGui.checkbox("##toggle_" + path, enabled)) {
							entry.setEnabled(!enabled);
						}
						if (ImGui.isItemHovered()) {
							ImGui.setTooltip(enabled ? "Disable effect" : "Enable effect");
						}

						ImGui.sameLine();
						ImGui.textColored(enabled ? 0xFFCCCCCC : 0xFF666666, path);

						ImGui.sameLine(ImGui.getContentRegionAvailX() + ImGui.getCursorPosX() - 16);
						if (entry.isActive()) {
							ImGui.textColored(0xFF4CAF50, ImGraphicsExtractor.icon(ImIcons.CIRCLE));
							if (ImGui.isItemHovered()) {
								ImGui.setTooltip("Effect is active");
							}
						} else if (enabled) {
							ImGui.textDisabled(ImGraphicsExtractor.icon(ImIcons.CIRCLE));
							if (ImGui.isItemHovered()) {
								ImGui.setTooltip("Effect is loaded but not currently active");
							}
						}
					})));
		});
	}

	private void renderActiveIndicator(PostEffectEntry entry) {
		String status = entry.isActive() ? "Active" : "Inactive";
		int color = entry.isActive() ? 0xFF4CAF50 : 0xFF888888;
		ImGui.textColored(color, "  " + ImGraphicsExtractor.icon(ImIcons.CIRCLE) + " " + status + " · " + entry.getId().getPath());
	}
}

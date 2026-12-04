package de.luckymcdev.foundryengine.editor.client.panel.editor;

import de.luckymcdev.foundryengine.Common;
import de.luckymcdev.foundryengine.dialogue.common.DialogueNode;
import de.luckymcdev.foundryengine.dialogue.common.DialogueOption;
import de.luckymcdev.foundryengine.dialogue.common.DialogueTree;
import de.luckymcdev.foundryengine.editor.client.config.PanelCategory;
import de.luckymcdev.foundryengine.editor.client.panel.Panel;
import de.luckymcdev.foundryengine.editor.client.popup.PopUp;
import de.luckymcdev.foundryengine.imgui.client.ImColorVariant;
import de.luckymcdev.foundryengine.imgui.client.ImGraphicsExtractor;
import de.luckymcdev.foundryengine.imgui.client.icon.ImIcons;
import de.luckymcdev.foundryengine.network.common.packet.dialogue.DialogueSavePacket;
import de.luckymcdev.foundryengine.util.common.color.Color;
import imgui.ImGui;
import imgui.flag.ImGuiCol;
import imgui.flag.ImGuiColorEditFlags;
import imgui.flag.ImGuiInputTextFlags;
import imgui.flag.ImGuiPopupFlags;
import imgui.flag.ImGuiSelectableFlags;
import imgui.flag.ImGuiTreeNodeFlags;
import imgui.flag.ImGuiWindowFlags;
import imgui.type.ImInt;
import imgui.type.ImString;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;

import java.util.ArrayList;
import java.util.List;


public class DialogueEditorPanel extends Panel {
	public static final DialogueEditorPanel INSTANCE = new DialogueEditorPanel();
	private static final float TREE_PANEL_WIDTH = 220.0f;
	private static final float SECTION_SPACING = 8.0f;
	private static final float ACCENT_R = 0.33f, ACCENT_G = 0.62f, ACCENT_B = 1.0f;

	private final ArrayList<DialogueTree> trees = new ArrayList<>();
	private final ImString editSpeaker = new ImString("", 64);
	private final ImString editText = new ImString("", 4096);
	private final ImString editNextNode = new ImString("", 64);
	private final float[] editSpeakerColor = {0.33f, 1.0f, 0.33f, 1.0f};
	private final ImString newTreeId = new ImString(64);
	private final ImString newNodeId = new ImString(64);
	private final ImString newNodeSpeaker = new ImString(64);
	private final ImString newNodeText = new ImString(4096);
	private final ImString newOptionText = new ImString(256);
	private final ImString newOptionTarget = new ImString(64);
	private int selectedTree = -1;
	private int selectedNode = -1;
	private int lastEditedNode = -1;
	private int lastEditedTree = -1;
	private final PopUp newTreePopup = new PopUp(
		Common.id("dialogue_new_tree"), "New Dialogue Tree", true,
		ImGuiPopupFlags.None, ImGuiWindowFlags.AlwaysAutoResize
	) {
		@Override
		public void content() {
			renderNewTreePopup();
		}
	};
	private final PopUp newNodePopup = new PopUp(
		Common.id("dialogue_new_node"), "New Dialogue Node", true,
		ImGuiPopupFlags.None, ImGuiWindowFlags.AlwaysAutoResize
	) {
		@Override
		public void content() {
			renderNewNodePopup();
		}
	};
	private final PopUp newOptionPopup = new PopUp(
		Common.id("dialogue_new_option"), "New Dialogue Option", true,
		ImGuiPopupFlags.None, ImGuiWindowFlags.AlwaysAutoResize
	) {
		@Override
		public void content() {
			renderNewOptionPopup();
		}
	};
	private final PopUp resetStylePopup = new PopUp(
		Common.id("dialogue_reset_style"), "Reset Dialogue Styles", true,
		ImGuiPopupFlags.None, ImGuiWindowFlags.AlwaysAutoResize
	) {
		@Override
		public void content() {
			renderResetStylePopup();
		}
	};
	private final List<PopUp> popups = List.of(newTreePopup, newNodePopup, newOptionPopup, resetStylePopup);
	private DialogueTree pendingNodeTree;
	private DialogueTree pendingResetTree;
	private DialogueNode pendingOptionNode;

	private DialogueEditorPanel() {
		super(new Builder(Common.id("dialogue_editor"))
			.icon(ImIcons.COMMENT)
			.category(PanelCategory.EDITOR)
			.menuBar(true));
	}

	@Override
	public void content(ImGraphicsExtractor g) {
		if (!requireWorld()) {
			return;
		}

		renderMenuBar();
		ImGui.separator();

		renderTreePanel(g);
		ImGui.sameLine();
		renderDetailPanel(g);
	}

	@Override
	public void onOpened() {
		loadFromServer();
	}

	public List<PopUp> getPopups() {
		return popups;
	}

	private void renderMenuBar() {
		menuBar(() -> {
			if (ImGui.menuItem(ImIcons.PLUS + " New Tree")) {
				newTreeId.set("");
				newTreePopup.open();
			}
			if (ImGui.menuItem(ImIcons.SAVE + " Save")) {
				saveToServer();
			}
			if (ImGui.menuItem(ImIcons.DOWNLOAD + " Load")) {
				loadFromServer();
			}
			if (ImGui.menuItem(ImIcons.TRASH + " Delete Tree")) {
				if (selectedTree >= 0 && selectedTree < trees.size()) {
					trees.remove(selectedTree);
					selectedTree = Math.min(selectedTree, trees.size() - 1);
					selectedNode = -1;
				}
			}
		});
	}

	private void renderTreePanel(ImGraphicsExtractor g) {
		g.scrollableRegion("##tree_panel", TREE_PANEL_WIDTH, 0, true, () -> {
			g.sectionLabel("TREES");

			if (trees.isEmpty()) {
				g.emptyState("No dialogue trees yet.");
			} else {
				for (int i = 0; i < trees.size(); i++) {
					int index = i;
					var tree = trees.get(i);
					boolean selected = i == selectedTree;

					g.withId("tree" + i, () -> {
						Runnable renderTree = () -> {
							String label = ImIcons.COMMENT + "  " + tree.getId();
							if (ImGui.selectable(label, selected, ImGuiSelectableFlags.None, 0, 24)) {
								selectedTree = selected ? -1 : index;
								selectedNode = -1;
								syncEditFields();
							}

							if (ImGui.isItemHovered() && !selected) {
								ImGui.setTooltip("Click to open " + tree.getId());
							}
						};

						if (selected) {
							g.withStyleColor(ImGuiCol.Header, ACCENT_R, ACCENT_G, ACCENT_B, 0.35f, () ->
								g.withStyleColor(ImGuiCol.HeaderHovered, ACCENT_R, ACCENT_G, ACCENT_B, 0.45f, renderTree));
						} else {
							renderTree.run();
						}
					});
				}
			}
		});
	}

	private void renderNewTreePopup() {
		ImGui.textWrapped("Create a dialogue tree with a namespace-qualified identifier.");
		ImGui.setNextItemWidth(300);
		boolean submit = ImGui.inputTextWithHint(
			"Identifier", "namespace:path", newTreeId, ImGuiInputTextFlags.EnterReturnsTrue
		);

		ImGui.spacing();
		boolean create = ImGui.button("Create", 140, 0) || submit;
		ImGui.sameLine();
		boolean cancel = ImGui.button("Cancel", 140, 0);

		if (create && !newTreeId.get().trim().isEmpty()) {
			var id = Identifier.parse(newTreeId.get().trim());
			var tree = new DialogueTree(id, "start");
			tree.addNode(new DialogueNode("start", "NPC", "Hello!"));
			trees.add(tree);
			selectedTree = trees.size() - 1;
			selectedNode = 0;
			syncEditFields();
			newTreePopup.close();
		} else if (cancel) {
			newTreePopup.close();
		}
	}

	private void renderDetailPanel(ImGraphicsExtractor g) {
		g.scrollableRegion("##detail_panel", 0, 0, false, () -> {
			if (selectedTree < 0 || selectedTree >= trees.size()) {
				g.emptyState("Select a tree on the left to start editing.");
				return;
			}

			var tree = trees.get(selectedTree);

			renderTreeHeader(tree, g);
			ImGui.dummy(0, SECTION_SPACING);

			renderStyleEditor(tree, g);
			ImGui.dummy(0, SECTION_SPACING);

			g.cardBegin("##nodes_card");
			g.sectionLabel("NODES");
			renderNodeBar(tree, g);
			ImGui.spacing();
			renderNodeEdit(tree, g);
			g.cardEnd();

			ImGui.dummy(0, SECTION_SPACING);
			renderOptionList(tree, g);
		});
	}

	private void renderTreeHeader(DialogueTree tree, ImGraphicsExtractor g) {
		g.withStyleColor(ImGuiCol.Text, ACCENT_R, ACCENT_G, ACCENT_B, 1.0f,
			() -> ImGui.text(ImIcons.COMMENT + "  " + tree.getId()));

		ImGui.spacing();
		g.withGroup(() -> {
			var nodeIds = new ArrayList<>(tree.getNodes().keySet());
			int rootIdx = Math.max(0, nodeIds.indexOf(tree.getRootNodeId()));
			var rootNodeIndex = new ImInt(rootIdx);
			String[] items = nodeIds.toArray(String[]::new);

			ImGui.setNextItemWidth(220);
			if (ImGui.combo("Root Node", rootNodeIndex, items)) {
				tree.setRootNodeId(nodeIds.get(rootNodeIndex.get()));
			}

			ImGui.sameLine(0, 16);
			if (ImGui.button(ImIcons.PLUS + " Add Node")) {
				newNodeId.set("node_" + tree.getNodes().size());
				newNodeSpeaker.set("NPC");
				newNodeText.set("");
				pendingNodeTree = tree;
				newNodePopup.open();
			}
		});
	}

	private void renderStyleEditor(DialogueTree tree, ImGraphicsExtractor g) {
		boolean resetClicked = g.button(ImIcons.UNDO + " Reset Styles", ImColorVariant.RED, 130);
		if (ImGui.isItemHovered()) {
			ImGui.setTooltip("Restore this tree's default colors and sizes");
		}

		boolean open = ImGui.collapsingHeader(ImIcons.PAINT_BRUSH + " Style");

		if (resetClicked) {
			pendingResetTree = tree;
			resetStylePopup.open();
		}

		if (!open) {
			return;
		}

		var s = tree.getStyle();
		ImGui.indent();

		if (ImGui.treeNodeEx("Dialogue Box", ImGuiTreeNodeFlags.DefaultOpen)) {
			Color c = g.colorEdit4("Background##dialogueBg", s.getDialogueBackground());
			if (c != null) {
				s.setDialogueBackground(c);
			}
			c = g.colorEdit4("Border##dialogueBorder", s.getDialogueBorder());
			if (c != null) {
				s.setDialogueBorder(c);
			}

			var bw = new ImInt(s.getDialogueBorderWidth());
			ImGui.setNextItemWidth(100);
			if (ImGui.inputInt("Border Width##dbw", bw)) {
				s.setDialogueBorderWidth(Math.max(0, bw.get()));
			}
			ImGui.treePop();
		}

		if (ImGui.treeNodeEx("Options Box", ImGuiTreeNodeFlags.DefaultOpen)) {
			Color c = g.colorEdit4("Background##optionsBg", s.getOptionsBackground());
			if (c != null) {
				s.setOptionsBackground(c);
			}
			c = g.colorEdit4("Border##optionsBorder", s.getOptionsBorder());
			if (c != null) {
				s.setOptionsBorder(c);
			}

			var bw = new ImInt(s.getOptionsBorderWidth());
			ImGui.setNextItemWidth(100);
			if (ImGui.inputInt("Border Width##obw", bw)) {
				s.setOptionsBorderWidth(Math.max(0, bw.get()));
			}
			ImGui.treePop();
		}

		if (ImGui.treeNodeEx("Buttons", ImGuiTreeNodeFlags.DefaultOpen)) {
			Color c = g.colorEdit4("Background##btnBg", s.getButtonBackground());
			if (c != null) {
				s.setButtonBackground(c);
			}
			c = g.colorEdit4("Hover##btnHover", s.getButtonHover());
			if (c != null) {
				s.setButtonHover(c);
			}
			c = g.colorEdit4("Border##btnBorder", s.getButtonBorder());
			if (c != null) {
				s.setButtonBorder(c);
			}
			ImGui.treePop();
		}

		if (ImGui.treeNodeEx("Navigation Buttons", ImGuiTreeNodeFlags.None)) {
			Color c = g.colorEdit4("Background##navBg", s.getNavButtonBackground());
			if (c != null) {
				s.setNavButtonBackground(c);
			}
			c = g.colorEdit4("Hover##navHover", s.getNavButtonHover());
			if (c != null) {
				s.setNavButtonHover(c);
			}
			c = g.colorEdit4("Border##navBorder", s.getNavButtonBorder());
			if (c != null) {
				s.setNavButtonBorder(c);
			}
			ImGui.treePop();
		}

		if (ImGui.treeNodeEx("Overlay & Text", ImGuiTreeNodeFlags.None)) {
			Color c = g.colorEdit4("Overlay##overlay", s.getOverlayColor());
			if (c != null) {
				s.setOverlayColor(c);
			}

			ImGui.spacing();
			var iv = new ImInt(s.getSpeakerFontSize());
			ImGui.setNextItemWidth(100);
			if (ImGui.inputInt("Speaker Font", iv)) {
				s.setSpeakerFontSize(Math.max(1, iv.get()));
			}
			iv.set(s.getDialogueFontSize());
			ImGui.setNextItemWidth(100);
			if (ImGui.inputInt("Dialogue Font", iv)) {
				s.setDialogueFontSize(Math.max(1, iv.get()));
			}
			iv.set(s.getOptionFontSize());
			ImGui.setNextItemWidth(100);
			if (ImGui.inputInt("Option Font", iv)) {
				s.setOptionFontSize(Math.max(1, iv.get()));
			}
			ImGui.treePop();
		}

		if (ImGui.treeNodeEx("Layout", ImGuiTreeNodeFlags.None)) {
			var iv = new ImInt(s.getMargin());
			ImGui.setNextItemWidth(100);
			if (ImGui.inputInt("Margin", iv)) {
				s.setMargin(Math.max(0, iv.get()));
			}
			iv.set(s.getPanelHeight());
			ImGui.setNextItemWidth(100);
			if (ImGui.inputInt("Panel Height", iv)) {
				s.setPanelHeight(Math.max(20, iv.get()));
			}
			iv.set(s.getButtonHeight());
			ImGui.setNextItemWidth(100);
			if (ImGui.inputInt("Button Height", iv)) {
				s.setButtonHeight(Math.max(10, iv.get()));
			}
			iv.set(s.getOptionGap());
			ImGui.setNextItemWidth(100);
			if (ImGui.inputInt("Option Gap", iv)) {
				s.setOptionGap(Math.max(0, iv.get()));
			}
			ImGui.treePop();
		}

		if (ImGui.treeNodeEx("Typewriter", ImGuiTreeNodeFlags.None)) {
			if (ImGui.checkbox("Sound", s.isTypewriterSoundEnabled())) {
				s.setTypewriterSoundEnabled(!s.isTypewriterSoundEnabled());
			}

			var iv = new ImInt(s.getTypewriterCharsPerSecond());
			ImGui.setNextItemWidth(100);
			if (ImGui.inputInt("Chars/Second", iv)) {
				s.setTypewriterCharsPerSecond(Math.max(1, iv.get()));
			}
			ImGui.treePop();
		}

		ImGui.unindent();
	}

	/**
	 * Resets the tree's style back to engine defaults.
	 */
	private void resetStyleToDefaults(DialogueTree tree) {
		tree.getStyle().reset();
		setStatus("Style reset to defaults for " + tree.getId() + ".");
	}

	private void renderNodeBar(DialogueTree tree, ImGraphicsExtractor g) {
		var nodes = new ArrayList<>(tree.getNodes().values());

		g.scrollableRegion("##node_tabs", 0, 40, true,
			ImGuiWindowFlags.HorizontalScrollbar | ImGuiWindowFlags.NoScrollWithMouse, () -> {
				for (int i = 0; i < nodes.size(); i++) {
					int index = i;
					var node = nodes.get(i);
					boolean selected = i == selectedNode;
					boolean isRoot = node.getId().equals(tree.getRootNodeId());

					g.withId("nodetab" + i, () -> {
						Runnable renderButton = () -> {
							String label = (isRoot ? ImIcons.HOME + " " : "") + node.getId();
							if (ImGui.button(label, 0, 26)) {
								selectedNode = selected ? -1 : index;
								syncEditFields();
							}
						};

						if (selected) {
							g.withStyleColor(ImGuiCol.Button, ACCENT_R, ACCENT_G, ACCENT_B, 0.9f, () ->
								g.withStyleColor(ImGuiCol.ButtonHovered, ACCENT_R, ACCENT_G, ACCENT_B, 1.0f, renderButton));
						} else {
							renderButton.run();
						}
					});

					if (i < nodes.size() - 1) {
						ImGui.sameLine(0, 6);
					}
				}

				if (nodes.isEmpty()) {
					g.emptyState("No nodes in this tree yet.");
				}
			}
		);
	}

	private void renderNewNodePopup() {
		DialogueTree tree = pendingNodeTree;
		if (tree == null) {
			ImGui.text("The selected dialogue tree is no longer available.");
			if (ImGui.button("Close")) {
				newNodePopup.close();
			}
			return;
		}

		ImGui.textWrapped("Add a node to " + tree.getId() + ".");
		ImGui.setNextItemWidth(300);
		ImGui.inputTextWithHint("Node ID", "node_id", newNodeId);
		ImGui.setNextItemWidth(300);
		ImGui.inputTextWithHint("Speaker", "NPC", newNodeSpeaker);
		ImGui.text("Dialogue Text");
		ImGui.inputTextMultiline("##new_node_text", newNodeText, 300, 100);

		ImGui.spacing();
		boolean add = ImGui.button(ImIcons.CHECK + " Add Node", 140, 0);
		ImGui.sameLine();
		boolean cancel = ImGui.button("Cancel", 140, 0);

		if (add && !newNodeId.get().trim().isEmpty()) {
			tree.addNode(new DialogueNode(newNodeId.get().trim(), newNodeSpeaker.get(), newNodeText.get()));
			selectedTree = trees.indexOf(tree);
			selectedNode = new ArrayList<>(tree.getNodes().values()).size() - 1;
			syncEditFields();
			pendingNodeTree = null;
			newNodePopup.close();
		} else if (cancel) {
			pendingNodeTree = null;
			newNodePopup.close();
		}
	}

	private void renderNodeEdit(DialogueTree tree, ImGraphicsExtractor g) {
		var nodes = new ArrayList<>(tree.getNodes().values());

		if (selectedNode < 0 || selectedNode >= nodes.size()) {
			g.emptyState("Select a node above to edit its contents.");
			return;
		}

		if (selectedTree != lastEditedTree || selectedNode != lastEditedNode) {
			syncEditFields();
		}

		var node = nodes.get(selectedNode);
		g.withId("ne_" + node.getId(), () -> {
			g.withGroup(() -> {
				ImGui.setNextItemWidth(180);
				ImGui.inputText("Speaker", editSpeaker);
				ImGui.sameLine(0, 12);
				ImGui.colorEdit4("Color", editSpeakerColor, ImGuiColorEditFlags.NoInputs | ImGuiColorEditFlags.NoAlpha);
				if (ImGui.isItemHovered()) {
					ImGui.setTooltip("Speaker name color");
				}

				ImGui.setNextItemWidth(220);
				ImGui.inputTextWithHint("Next Node ID", "(leave empty if none)", editNextNode);
			});

			ImGui.spacing();
			ImGui.textDisabled("Dialogue text");
			ImGui.setNextItemWidth(-1);
			ImGui.inputTextMultiline("##text", editText, 0, 140);

			int newColor = ((int) (editSpeakerColor[0] * 255) << 16) | ((int) (editSpeakerColor[1] * 255) << 8) | (int) (editSpeakerColor[2] * 255);
			if (!editSpeaker.get().equals(node.getSpeaker()) || !editText.get().equals(node.getText()) || !editNextNode.get().equals(node.getNextNodeId() != null ? node.getNextNodeId() : "") || newColor != node.getSpeakerColor()) {
				var updated = new DialogueNode(node.getId(), editSpeaker.get(), editText.get(), newColor);
				updated.setNextNodeId(editNextNode.get().trim().isEmpty() ? null : editNextNode.get().trim());
				updated.getOptions().addAll(node.getOptions());
				updated.getEnterActionIds().addAll(node.getEnterActionIds());
				updated.getConditionIds().addAll(node.getConditionIds());
				tree.getNodes().put(node.getId(), updated);
			}

			ImGui.spacing();
			ImGui.separator();
			ImGui.spacing();

			g.withGroup(() -> {
				if (ImGui.button(ImIcons.PLUS + " Add Option")) {
					newOptionText.set("");
					newOptionTarget.set("");
					pendingOptionNode = node;
					newOptionPopup.open();
				}

				ImGui.sameLine(0, 12);
				if (g.button(ImIcons.TRASH + " Delete Node", ImColorVariant.RED)) {
					tree.removeNode(node.getId());
					selectedNode = -1;
				}
			});

		});
	}

	private void renderNewOptionPopup() {
		DialogueNode node = pendingOptionNode;
		if (node == null) {
			ImGui.text("The selected dialogue node is no longer available.");
			if (ImGui.button("Close")) {
				newOptionPopup.close();
			}
			return;
		}

		ImGui.textWrapped("Add a response option to this node.");
		ImGui.setNextItemWidth(320);
		ImGui.inputTextWithHint("Option Text", "What should the player say?", newOptionText);
		ImGui.setNextItemWidth(320);
		ImGui.inputTextWithHint("Target Node", "node_id", newOptionTarget);

		ImGui.spacing();
		boolean add = ImGui.button(ImIcons.CHECK + " Add Option", 150, 0);
		ImGui.sameLine();
		boolean cancel = ImGui.button("Cancel", 150, 0);

		if (add) {
			node.getOptions().add(new DialogueOption(
				"opt_" + (node.getOptions().size() + 1),
				newOptionText.get().trim(),
				newOptionTarget.get().trim()
			));
			pendingOptionNode = null;
			newOptionPopup.close();
		} else if (cancel) {
			pendingOptionNode = null;
			newOptionPopup.close();
		}
	}

	private void renderResetStylePopup() {
		ImGui.textWrapped("Reset all style settings for this tree to their defaults?");
		ImGui.spacing();
		if (ImGui.button("Yes, Reset", 140, 0)) {
			if (pendingResetTree != null) {
				resetStyleToDefaults(pendingResetTree);
				pendingResetTree = null;
			}
			resetStylePopup.close();
		}
		ImGui.sameLine();
		if (ImGui.button("Cancel", 140, 0)) {
			pendingResetTree = null;
			resetStylePopup.close();
		}
	}

	private void renderOptionList(DialogueTree tree, ImGraphicsExtractor g) {
		var nodes = new ArrayList<>(tree.getNodes().values());
		if (selectedNode < 0 || selectedNode >= nodes.size()) {
			return;
		}

		var node = nodes.get(selectedNode);
		var options = node.getOptions();

		g.cardBegin("##options_card");
		g.sectionLabel("OPTIONS (" + options.size() + ")");

		if (options.isEmpty()) {
			g.emptyState("This node has no options yet -- add one above.");
			g.cardEnd();
			return;
		}

		ImInt removeIndex = new ImInt(-1);

		for (int i = 0; i < options.size(); i++) {
			int index = i;
			var opt = options.get(i);
			g.withId("opt" + index, () -> g.scrollableRegion("##opt_row" + index, 0, 64, true, () -> {
				ImGui.textColored(ACCENT_R, ACCENT_G, ACCENT_B, 1.0f, ImIcons.ARROW_RIGHT + " Option " + (index + 1));
				ImGui.sameLine(ImGui.getContentRegionAvailX() + ImGui.getCursorPosX() - 24);
				if (g.button(ImIcons.TIMES + "##del" + index, ImColorVariant.RED, 24)) {
					removeIndex.set(index);
				}

				var text = new ImString(opt.getText(), 256);
				ImGui.setNextItemWidth(-1);
				if (ImGui.inputText("##ot" + index, text)) {
					var updated = new DialogueOption(opt.getId(), text.get(), opt.getTargetNodeId(),
						opt.getConditionIds(), opt.getActionIds());
					options.set(index, updated);
				}

				ImGui.setNextItemWidth(180);
				var target = new ImString(opt.getTargetNodeId(), 64);
				if (ImGui.inputText("Target Node##tg" + index, target)) {
					opt.setTargetNodeId(target.get());
				}
			}));

			if (i < options.size() - 1) {
				ImGui.spacing();
			}
		}

		if (removeIndex.get() >= 0) {
			options.remove(removeIndex.get());
		}

		g.cardEnd();
	}

	private void syncEditFields() {
		if (selectedTree < 0 || selectedTree >= trees.size()) {
			return;
		}
		var nodes = new ArrayList<>(trees.get(selectedTree).getNodes().values());
		if (selectedNode >= 0 && selectedNode < nodes.size()) {
			var node = nodes.get(selectedNode);
			editSpeaker.set(node.getSpeaker());
			editText.set(node.getText());
			editNextNode.set(node.getNextNodeId() != null ? node.getNextNodeId() : "");
			int c = node.getSpeakerColor();
			editSpeakerColor[0] = ((c >> 16) & 0xFF) / 255.0f;
			editSpeakerColor[1] = ((c >> 8) & 0xFF) / 255.0f;
			editSpeakerColor[2] = (c & 0xFF) / 255.0f;
			editSpeakerColor[3] = 1.0f;
		} else {
			editSpeaker.set("");
			editText.set("");
			editNextNode.set("");
		}
		lastEditedTree = selectedTree;
		lastEditedNode = selectedNode;
	}

	private void saveToServer() {
		var mgr = Common.getDialogueManager();
		mgr.replaceAll(trees);
		var nbt = mgr.saveData();
		ClientPacketDistributor.sendToServer(new DialogueSavePacket(nbt));
		setStatus("Dialogue trees saved.");
	}

	private void loadFromServer() {
		var serverTrees = Common.getDialogueManager().getTrees();
		trees.clear();
		trees.addAll(serverTrees);
		selectedTree = trees.isEmpty() ? -1 : 0;
		selectedNode = -1;
		syncEditFields();
		setStatus("Loaded " + trees.size() + " trees from server.");
	}

	public void loadTree(DialogueTree t) {
		trees.add(t);
		selectedTree = trees.size() - 1;
		selectedNode = 0;
		syncEditFields();
	}

	public void clearTrees() {
		trees.clear();
		selectedTree = -1;
		selectedNode = -1;
	}

	@Override
	public void onClosed() {
		clearTrees();
	}
}
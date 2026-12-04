package de.luckymcdev.foundryengine.editor.client.panel.tool;

import de.luckymcdev.foundryengine.Common;
import de.luckymcdev.foundryengine.editor.client.config.PanelCategory;
import de.luckymcdev.foundryengine.editor.client.panel.Panel;
import de.luckymcdev.foundryengine.imgui.client.ImGraphicsExtractor;
import de.luckymcdev.foundryengine.imgui.client.icon.ImIcons;
import de.luckymcdev.foundryengine.log.common.EngineLogAppender;
import de.luckymcdev.foundryengine.log.common.LogEntry;
import imgui.ImGui;
import imgui.flag.ImGuiCol;
import imgui.flag.ImGuiInputTextFlags;
import imgui.flag.ImGuiKey;
import imgui.type.ImString;
import net.minecraft.client.Minecraft;
import net.neoforged.fml.event.lifecycle.FMLConstructModEvent;
import org.apache.logging.log4j.Level;

import java.util.ArrayList;
import java.util.List;

/**
 * A Panel to display the Console output in game. Can be used to see any errors without having to look
 * at an outside program.
 * Starts capturing the Log at {@link FMLConstructModEvent}
 */
public class ConsolePanel extends Panel {
	public static final ConsolePanel INSTANCE = new ConsolePanel();

	private final ImString filter = new ImString(256);
	private final List<LogEntry> filteredCache = new ArrayList<>();
	private final ImString commandInput = new ImString(256);
	private String lastFilterText = "";
	private int lastLogSize = -1;
	private boolean autoScroll = true;

	private ConsolePanel() {
		super(new Builder(Common.id("console"))
			.icon(ImIcons.TERMINAL)
			.category(PanelCategory.TOOLS)
			.menuBar(true));
	}

	private List<LogEntry> getFilteredLogs() {
		String currentFilter = filter.get().toLowerCase();
		int currentSize = EngineLogAppender.Holder.get().getHistory().size();

		// Only re-filter if something actually changed
		if (!currentFilter.equals(lastFilterText) || currentSize != lastLogSize) {
			filteredCache.clear();
			for (LogEntry entry : EngineLogAppender.Holder.get().getHistory()) {
				if (currentFilter.isEmpty() ||
					entry.message().toLowerCase().contains(currentFilter) ||
					entry.logger().toLowerCase().contains(currentFilter)) {
					filteredCache.add(entry);
				}
			}
			lastFilterText = currentFilter;
			lastLogSize = currentSize;
		}
		return filteredCache;
	}

	@Override
	public void content(ImGraphicsExtractor g) {
		renderControls();

		List<LogEntry> logsToRender = getFilteredLogs();

		g.scrollableRegion("##scrollingRegion", 0, -ImGui.getFrameHeightWithSpacing(), false, () -> {
			for (LogEntry entry : logsToRender) {
				renderLogEntry(g, entry);
			}

			if (autoScroll && ImGui.getScrollY() >= ImGui.getScrollMaxY()) {
				ImGui.setScrollHereY(1.0f);
			}
		});

		ImGui.separator();
		renderCommandInput();
	}

	private void renderControls() {
		menuBar(() -> {
			ImGui.setNextItemWidth(200);
			ImGui.inputTextWithHint("##Filter", "Filter...", filter);

			ImGui.separator();

			if (ImGui.menuItem("Clear")) {
				EngineLogAppender.Holder.get().clearHistory();
			}

			ImGui.separator();

			if (ImGui.menuItem("Auto-scroll", "", autoScroll)) {
				autoScroll = !autoScroll;
			}

			ImGui.separator();

			if (ImGui.button("Copy To Clipboard")) {
				StringBuilder sb = new StringBuilder();
				for (LogEntry entry : filteredCache) {
					sb.append(entry.format()).append("\n");
				}
				ImGui.setClipboardText(sb.toString());
			}
		});
	}

	private void renderCommandInput() {
		ImGui.setNextItemWidth(-1);

		if (ImGui.inputTextWithHint("##CommandInput", "Enter command...", commandInput,
			ImGuiInputTextFlags.EnterReturnsTrue)) {
			executeCommand(commandInput.get());
			commandInput.set("");
		}

		if (ImGui.isWindowFocused() && ImGui.isKeyPressed(ImGuiKey.Enter)) {
			ImGui.setKeyboardFocusHere(-1);
		}
	}

	private void executeCommand(String command) {
		if (command == null || command.trim().isEmpty()) {
			return;
		}

		String trimmedCommand = command.trim();

		if (trimmedCommand.startsWith("/")) {
			trimmedCommand = trimmedCommand.substring(1);
		}

		if (Minecraft.getInstance().getConnection() != null) {
			Minecraft.getInstance().getConnection().sendCommand(trimmedCommand);
		}
	}

	private void renderLogEntry(ImGraphicsExtractor g, LogEntry entry) {
		int level = entry.level().intLevel();
		if (level == Level.INFO.intLevel()) {
			ImGui.textUnformatted(entry.format());
			return;
		}

		g.pushStack();
		try {
			if (level <= Level.ERROR.intLevel()) {
				g.setStyleCol(ImGuiCol.Text, 1.0f, 0.33f, 0.33f, 1.0f);
			} else if (level == Level.WARN.intLevel()) {
				g.setStyleCol(ImGuiCol.Text, 1.0f, 0.82f, 0.0f, 1.0f);
			} else if (level == Level.DEBUG.intLevel()) {
				g.setStyleCol(ImGuiCol.Text, 0.44f, 0.85f, 1.0f, 1.0f);
			} else {
				g.setStyleCol(ImGuiCol.Text, 0.55f, 0.55f, 0.55f, 1.0f);
			}
			ImGui.textUnformatted(entry.format());
		} finally {
			g.popStack();
		}
	}
}
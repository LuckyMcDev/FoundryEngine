package de.luckymcdev.foundryengine.editor.client.panel;

import de.luckymcdev.foundryengine.Client;
import de.luckymcdev.foundryengine.editor.client.config.ImGuiWindowType;
import de.luckymcdev.foundryengine.editor.client.config.PanelCategory;
import de.luckymcdev.foundryengine.editor.client.config.PanelStyle;
import de.luckymcdev.foundryengine.editor.client.panel.requirments.MinecraftPanelRequirements;
import de.luckymcdev.foundryengine.editor.client.panel.requirments.PanelRequirements;
import de.luckymcdev.foundryengine.imgui.client.ImGraphicsExtractor;
import de.luckymcdev.foundryengine.imgui.client.hotkey.ImHotKey;
import de.luckymcdev.foundryengine.imgui.client.icon.ImIcon;
import imgui.ImGui;
import imgui.flag.ImGuiWindowFlags;
import imgui.type.ImBoolean;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.permissions.PermissionLevel;
import org.jspecify.annotations.Nullable;

public abstract class Panel {
	private static final PanelRequirements REQUIREMENTS = new MinecraftPanelRequirements();
	private static final long STATUS_DURATION_MS = 4000L;
	private static final String CONTENT_CHILD_ID = "##panel_content_scroll";

	private final Identifier id;
	private final Component label;
	private final @Nullable ImIcon icon;
	private final ImHotKey.@Nullable HotKey shortcutHotkey;
	private final PanelCategory category;
	private final boolean temporary;
	private final boolean menuBar;
	private final PanelStyle style;
	private final ImBoolean windowOpen = new ImBoolean(false);
	private boolean unsaved;
	private boolean focused;
	private boolean open;
	private ImGuiWindowType windowType = ImGuiWindowType.WINDOW;

	private String statusMessage = "";
	private long statusExpiry = 0L;
	private boolean beganChild = false;

	protected Panel(Builder builder) {
		this.id = builder.id;
		this.label = builder.label;
		this.icon = builder.icon;
		this.shortcutHotkey = builder.shortcutHotkey;
		this.category = builder.category;
		this.temporary = builder.temporary;
		this.menuBar = builder.menuBar;
		this.unsaved = builder.unsaved;
		this.style = builder.style;
	}

	protected static boolean requireWorld() {
		return REQUIREMENTS.requireWorld();
	}

	protected static boolean requireWorld(String message) {
		return REQUIREMENTS.requireWorld(message);
	}

	protected static boolean requireLevel(PermissionLevel level) {
		return REQUIREMENTS.requireLevel(level);
	}

	protected static boolean requireLevel(PermissionLevel level, String message) {
		return REQUIREMENTS.requireLevel(level, message);
	}

	protected static boolean requireLevelOnServer(PermissionLevel level) {
		return REQUIREMENTS.requireLevelOnServer(level);
	}

	protected static boolean requireLocal() {
		return REQUIREMENTS.requireLocal();
	}

	protected static String translationKey(Identifier id) {
		return "panel.%s.%s".formatted(id.getNamespace(), id.getPath());
	}

	protected static String translationKey(Identifier id, String suffix) {
		return "panel.%s.%s.%s".formatted(id.getNamespace(), id.getPath(), suffix);
	}

	protected static Component translatable(Identifier id) {
		return Component.translatable(translationKey(id));
	}

	public abstract void content(ImGraphicsExtractor g);

	protected void onOpened() {
	}

	protected void onClosed() {
	}

	/**
	 * @implNote if you override this method, call {@code super.onPreContent()} to keep the
	 * transient status-message scroll region working.
	 */
	protected void onPreContent() {
		if (hasStatus() && !hasMenuBar()) {
			ImGui.beginChild(CONTENT_CHILD_ID, 0, -getStatusReservedHeight(), false);
			beganChild = true;
		} else {
			beganChild = false;
		}
	}

	/**
	 * @implNote if you override this method, call {@code super.onPostContent()} to keep the
	 * transient status-message rendering working.
	 */
	protected void onPostContent() {
		if (beganChild) {
			ImGui.endChild();
		}
		renderStatus();
	}

	protected void onPreWindow() {
	}

	protected void tick() {
	}

	protected int customFlags() {
		return ImGuiWindowFlags.None;
	}

	public final Identifier getId() {
		return id;
	}

	public final String translationKey() {
		return translationKey(id);
	}

	public final String translationKey(String suffix) {
		return translationKey(id, suffix);
	}

	protected final Component translatable() {
		return translatable(id);
	}

	public final Component getLabel() {
		return label;
	}

	public final @Nullable ImIcon getIcon() {
		return icon;
	}

	public final ImHotKey.@Nullable HotKey getShortcut() {
		return shortcutHotkey;
	}

	public final PanelCategory getCategory() {
		return category;
	}

	public final boolean isTemporary() {
		return temporary;
	}

	public final boolean hasMenuBar() {
		return menuBar;
	}

	public final boolean isUnsaved() {
		return unsaved;
	}

	protected final void setUnsaved(boolean unsaved) {
		this.unsaved = unsaved;
	}

	public final PanelStyle getStyle() {
		return style;
	}

	public final boolean isOpen() {
		return open;
	}

	public final boolean isFocused() {
		return focused;
	}

	public final ImGuiWindowType getWindowType() {
		return windowType;
	}

	/**
	 * Display a transient status message for a few seconds at the bottom of the panel.
	 */
	protected final void setStatus(String message) {
		this.statusMessage = message;
		this.statusExpiry = System.currentTimeMillis() + STATUS_DURATION_MS;
	}

	private boolean hasStatus() {
		return !statusMessage.isEmpty() && System.currentTimeMillis() <= statusExpiry;
	}

	private float getStatusReservedHeight() {
		return ImGui.getTextLineHeightWithSpacing() + ImGui.getStyle().getItemSpacingY() * 2;
	}

	private void renderStatus() {
		if (!hasStatus()) {
			statusMessage = "";
			return;
		}

		ImGui.separator();
		float availWidth = ImGui.getContentRegionAvailX();
		float textWidth = ImGui.calcTextSize(statusMessage).x;
		if (textWidth > availWidth) {
			ImGui.textWrapped(statusMessage);
		} else {
			ImGui.textDisabled(statusMessage);
		}
	}

	public final void open() {
		if (open) {
			return;
		}
		open = true;
		onOpened();
	}

	public final void close() {
		if (!open) {
			return;
		}
		open = false;
		onClosed();
	}

	public final boolean handleRender() {
		if (!open) {
			return false;
		}

		windowOpen.set(true);
		int flags = getFlags();

		if (style != PanelStyle.NORMAL && windowType != ImGuiWindowType.DOCKED) {
			flags |= ImGuiWindowFlags.NoTitleBar | ImGuiWindowFlags.AlwaysAutoResize;

			if (windowType == ImGuiWindowType.VIEWPORT && style == PanelStyle.TRANSPARENT) {
				flags |= ImGuiWindowFlags.NoBackground | ImGuiWindowFlags.NoDecoration;
			}

			ImGui.setNextWindowSizeConstraints(0.0F, 0.0F, 600.0F, Minecraft.getInstance().getWindow().getHeight() - 80.0F);
		} else {
			ImGui.setNextWindowSizeConstraints(160.0F, 90.0F, Float.MAX_VALUE, Float.MAX_VALUE);
		}

		onPreWindow();

		String title = getFormattedLabel() + "###" + this.id;
		boolean visible = ImGui.begin(title, windowOpen, flags);

		ImGraphicsExtractor g = Client.getImGraphics();
		g.pushStack();
		try {
			if (visible) {
				this.focused = ImGui.isWindowFocused();
				onPreContent();
				content(g);
				onPostContent();
			} else {
				this.focused = false;
			}

			windowType = ImGuiWindowType.get(Minecraft.getInstance().getWindow().handle());
		} finally {
			ImGui.end();
			g.popStack();
		}

		if (!windowOpen.get()) {
			close();
		}

		return open;
	}

	public final void handleTick() {
		tick();
	}

	protected final void menuBar(Runnable body) {
		if (ImGui.beginMenuBar()) {
			body.run();
			ImGui.endMenuBar();
		}
	}

	public String getFormattedLabel() {
		String resolved = this.label.getString();
		if (this.icon == null) {
			return resolved;
		}
		return resolved + " " + ImGraphicsExtractor.icon(this.icon);
	}

	private int getFlags() {
		int flags = ImGuiWindowFlags.None;

		if (unsaved) {
			flags |= ImGuiWindowFlags.UnsavedDocument;
		}

		if (temporary) {
			flags |= ImGuiWindowFlags.NoSavedSettings;
		}

		if (menuBar) {
			flags |= ImGuiWindowFlags.MenuBar;
		}

		flags |= customFlags();

		return flags;
	}

	public static final class Builder {
		private final Identifier id;
		private final Component label;
		private @Nullable ImIcon icon;
		private ImHotKey.@Nullable HotKey shortcutHotkey;
		private PanelCategory category = PanelCategory.OPEN;
		private boolean temporary;
		private boolean menuBar;
		private boolean unsaved;
		private PanelStyle style = PanelStyle.NORMAL;

		public Builder(Identifier id, Component label) {
			this.id = id;
			this.label = label;
		}

		public Builder(Identifier id) {
			this.id = id;
			this.label = translatable(id);
		}

		public Builder icon(@Nullable ImIcon icon) {
			this.icon = icon;
			return this;
		}

		public Builder shortcut(ImHotKey.@Nullable HotKey shortcutHotkey) {
			this.shortcutHotkey = shortcutHotkey;
			return this;
		}

		public Builder category(PanelCategory category) {
			this.category = category;
			return this;
		}

		public Builder temporary(boolean temporary) {
			this.temporary = temporary;
			return this;
		}

		public Builder menuBar(boolean menuBar) {
			this.menuBar = menuBar;
			return this;
		}

		public Builder unsaved(boolean unsaved) {
			this.unsaved = unsaved;
			return this;
		}

		public Builder style(PanelStyle style) {
			this.style = style;
			return this;
		}
	}
}
package games.enchanted.enchanteds_sodium_options.common.gui.widget.scroll;

import games.enchanted.enchanteds_sodium_options.common.Logging;
import games.enchanted.enchanteds_sodium_options.common.ModConstants;
import games.enchanted.enchanteds_sodium_options.common.config.ConfigOptions;
import games.enchanted.enchanteds_sodium_options.common.util.ComponentUtil;
import net.caffeinemc.mods.sodium.client.gui.ColorTheme;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.CommonColors;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class VideoOptionsList extends VerticalScrollContainerWidget<VideoOptionsList.Entry> {
    public static final Identifier INWORLD_PADDING_SEPARATOR = Identifier.fromNamespaceAndPath(ModConstants.MOD_ID, "textures/gui/inworld_padding_separator.png");
    public static final Identifier PADDING_SEPARATOR = Identifier.fromNamespaceAndPath(ModConstants.MOD_ID, "textures/gui/padding_separator.png");

    private static final Identifier VANILLA_INWORLD_HEADER_SEPARATOR = Identifier.withDefaultNamespace("textures/gui/inworld_header_separator.png");
    private static final Identifier VANILLA_INWORLD_FOOTER_SEPARATOR = Identifier.withDefaultNamespace("textures/gui/inworld_footer_separator.png");

    public static final Identifier LIST_BACKGROUND = Identifier.withDefaultNamespace("textures/gui/menu_list_background.png");
    public static final Identifier INWORLD_LIST_BACKGROUND = Identifier.withDefaultNamespace("textures/gui/inworld_menu_list_background.png");

    public static final Identifier MENU_BACKGROUND = Identifier.withDefaultNamespace("textures/gui/menu_background.png");
    private static final Identifier INWORLD_MENU_BACKGROUND = Identifier.withDefaultNamespace("textures/gui/inworld_menu_background.png");

    public static final int MOD_TITLE_TOP_PADDING_MIN = 6;
    public static final int MOD_TITLE_TOP_PADDING_MAX = 16;
    public static final int CATEGORY_TITLE_TOP_PADDING_MIN = 2;
    public static final int CATEGORY_TITLE_TOP_PADDING_MAX = 8;

    public static final int LIST_BACKGROUND_TEXTURE_SIZE = 32;
    public static final int MENU_BACKGROUND_TEXTURE_SIZE = 16;

    public static final int DEFAULT_CHILD_HEIGHT = 25;
    public static final int DEFAULT_CHILD_WIDTH = 150;
    public static final int ROW_WIDTH = 310;

    protected final int topPadding;

    private final ArrayList<ModTitlePosition> modCategoryTitlePositions = new ArrayList<>();
    @Nullable private OptionEntry lastEntry = null;

    public VideoOptionsList(int x, int y, int width, int height, int topPadding) {
        super(x, y, width, height);
        this.topPadding = topPadding;
    }

    @Override
    public void visitChildren(Consumer<AbstractWidget> visitor) {
        this.children().forEach(child -> child.widgetChildren().forEach(visitor));
    }


    public WidgetPosition addOption(AbstractWidget child, ModInfo modInfo) {
        if(this.lastEntry != null) {
            this.lastEntry.setSecondChild(child);
            this.lastEntry = null;
            return new WidgetPosition(this.children().size() - 1, true);
        }
        child.setWidth(DEFAULT_CHILD_WIDTH);
        OptionEntry entry = new OptionEntry(child, modInfo);
        this.lastEntry = entry;
        this.addChild(entry);
        return new WidgetPosition(this.children().size() - 1, false);
    }

    public WidgetPosition addBigOption(AbstractWidget child, ModInfo modInfo) {
        this.lastEntry = null;
        child.setWidth(ROW_WIDTH);
        this.addChild(new OptionEntry(child, modInfo));
        return new WidgetPosition(this.children().size() - 1, false);
    }

    public void addModTitle(Component name, String version, @Nullable Identifier icon, boolean monochromeIcon, ModInfo modInfo) {
        boolean hasBiggerTopPadding = !this.modCategoryTitlePositions.isEmpty();
        this.modCategoryTitlePositions.add(new ModTitlePosition(modInfo, this.children().size()));
        trySetLastInCategoryOnBottomEntry(modInfo);
        this.lastEntry = null;
        this.addChild(new ModTitleEntry(name, version, icon, monochromeIcon, hasBiggerTopPadding ? MOD_TITLE_TOP_PADDING_MAX : MOD_TITLE_TOP_PADDING_MIN, modInfo));
    }

    public void addCategoryHeader(Component header, ModInfo modInfo) {
        trySetLastInCategoryOnBottomEntry(modInfo);
        this.lastEntry = null;
        boolean hasLessTopPadding =
            this.children().getLast() instanceof ModTitleEntry ||
            ConfigOptions.USE_TABS.getValue() && this.children().size() == 1 && this.children().getFirst() instanceof SpacerEntry;
        this.addChild(new CategoryHeaderEntry(header, modInfo, hasLessTopPadding ? CATEGORY_TITLE_TOP_PADDING_MIN : CATEGORY_TITLE_TOP_PADDING_MAX));
    }

    public void addGroupName(Component header, ModInfo modInfo) {
        trySetLastInCategoryOnBottomEntry(modInfo);
        this.lastEntry = null;
        this.addChild(new GroupTitleEntry(header, modInfo));
    }

    public void addSpacer(int height, ModInfo modInfo) {
        trySetLastInCategoryOnBottomEntry(modInfo);
        this.lastEntry = null;
        this.addChild(new SpacerEntry(height, modInfo));
    }

    public void trySetLastInCategoryOnBottomEntry(ModInfo info) {
        if(this.children().isEmpty()) return;
        if(this.children().getLast() instanceof OptionEntry entry && !entry.id.equals(info.id())) {
            entry.lastInCategory = true;
        }
    }


    public void setWidgetAlpha(WidgetPosition position, float alpha) {
        Entry entry = this.children().get(position.entryIndex());
        if(!(entry instanceof OptionEntry optionEntry)) {
            Logging.warn("Cannot set alpha of non-option widget");
            return;
        }
        if(position.secondary() && optionEntry.secondChild != null) {
            optionEntry.secondChild.setAlpha(alpha);
        } else {
            optionEntry.child.setAlpha(alpha);
        }
    }


    @Override
    public int getRowWidth() {
        return ROW_WIDTH;
    }

    @Override
    public int getRowLeft() {
        return this.getMiddleX() - (ROW_WIDTH / 2);
    }

    @Override
    public int getRowRight() {
        return this.getMiddleX() + (ROW_WIDTH / 2);
    }

    private int getMiddleX() {
        return this.getX() + (this.getWidth() / 2);
    }

    @Override
    protected int scrollBarX() {
        return getRowRight() + 8;
    }

    @Override
    protected void renderBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        boolean notInWorld = Minecraft.getInstance().level == null;
        boolean useTabs = ConfigOptions.USE_TABS.getValue();
        int paddedY = this.getY() - this.topPadding;

        graphics.blit(
            GuiPipeline.TEXTURED,
            notInWorld ? (useTabs ? MENU_BACKGROUND : LIST_BACKGROUND) : (useTabs ? INWORLD_MENU_BACKGROUND : INWORLD_LIST_BACKGROUND),
            this.getX(),
            paddedY,
            this.getRight(),
            this.getBottom() + (int)this.scrollAmount(),
            this.getWidth(),
            this.getHeight() + this.topPadding,
            useTabs ? MENU_BACKGROUND_TEXTURE_SIZE : LIST_BACKGROUND_TEXTURE_SIZE,
            useTabs ? MENU_BACKGROUND_TEXTURE_SIZE : LIST_BACKGROUND_TEXTURE_SIZE
        );

        int separatorTextureWidth = 32;
        int separatorTextureHeight = 2;
        int separatorHeight = 2;
        int paddingSeparatorTextureHeight = 1;
        int paddingSeparatorHeight = 1;

        if(!useTabs) {
            Identifier headerSeparator = notInWorld ? Screen.HEADER_SEPARATOR : VANILLA_INWORLD_HEADER_SEPARATOR;
            graphics.blit(
                GuiPipeline.TEXTURED,
                headerSeparator,
                this.getX(),
                paddedY - 2,
                0.0F,
                0.0F,
                this.getWidth(),
                separatorTextureHeight,
                separatorTextureWidth,
                separatorHeight
            );
        }

        if(this.topPadding > 0) {
            Identifier paddingSeparator = notInWorld ? PADDING_SEPARATOR : INWORLD_PADDING_SEPARATOR;
            graphics.blit(
                GuiPipeline.TEXTURED,
                paddingSeparator,
                this.getX(),
                this.getY() - 1,
                0.0F,
                0.0F,
                this.getWidth(),
                paddingSeparatorTextureHeight,
                separatorTextureWidth,
                paddingSeparatorHeight
            );
        }

        Identifier footerSeparator = notInWorld ? Screen.FOOTER_SEPARATOR : VANILLA_INWORLD_FOOTER_SEPARATOR;
        graphics.blit(
            GuiPipeline.TEXTURED,
            footerSeparator,
            this.getX(),
            this.getBottom(),
            0.0F,
            0.0F,
            this.getWidth(),
            separatorTextureHeight,
            separatorTextureWidth,
            separatorHeight
        );

        renderScrollbarIcons(graphics, mouseX, mouseY, partialTick);
    }

    protected void renderScrollbarIcons(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        // TODO: implement this properly
//        if(this.modCategoryTitlePositions.isEmpty()) return;
//
//        final Font font = Minecraft.getInstance().font;
//        final int totalChildren = this.children().size();
//        final int size = this.modCategoryTitlePositions.size();
//        final int height = this.getHeight();
//        final float percentMouseY = (((float) mouseY - getY()) / height);
//
//        for (int i = 0; i < size; i++) {
//            final boolean isLast = i == size - 1;
//            ModTitlePosition position = this.modCategoryTitlePositions.get(i);
//            ModTitlePosition nextPosition = this.modCategoryTitlePositions.get(Math.min(i + 1, size - 1));
//            final float percentSize = (float) position.index() / totalChildren;
//            final float nextPercentSize = isLast ? 1f : (float) nextPosition.index() / totalChildren;
//
//            final boolean isHovered = percentSize <= percentMouseY && percentMouseY <= nextPercentSize;
//            if(!isHovered) continue;
//
//            int y = (int) ((percentSize * height) + this.getY());
//            ModInfo info = position.info();
//            graphics.fill(
//                this.scrollBarX() + 6,
//                y,
//                this.scrollBarX() + 7,
//                (int) ((nextPercentSize * height) + this.getY()),
//                info.theme().theme
//            );
//            graphics.drawString(
//                font,
//                info.name(),
//                this.scrollBarX() + 8,
//                y,
//                -1
//            );
//        }
    }

    @Override
    protected void narrateChildPosition(NarrationElementOutput output, Entry child) {
    }

    public static abstract class Entry extends Child {
        private static final int ACCENT_LEFT_OFFSET = 4;
        private static final int ACCENT_TOPMOST_OFFSET = 5;
        private static final int ACCENT_BOTTOMMOST_OFFSET = 4;

        final int accentColour;
        final String id;

        Entry(ModInfo info) {
            this.accentColour = info.theme().theme;
            this.id = info.id();
        }

        @Override
        public void extractContent(GuiGraphicsExtractor graphics, int mouseX, int mouseY, boolean hovered, float partialTick) {
            if(!ConfigOptions.ACCENT_BARS.getValue()) return;
            graphics.fill(
                this.getX() - ACCENT_LEFT_OFFSET - 1,
                this.accentTop(),
                this.getX() - ACCENT_LEFT_OFFSET,
                this.accentBottom(),
                this.accentColour
            );
        }

        protected int accentTop() {
            return this.getY();
        }

        protected int accentBottom() {
            return this.getY() + this.getHeight();
        }

        @Override
        protected int height() {
            return DEFAULT_CHILD_HEIGHT;
        }

        @Override
        public List<? extends AbstractWidget> widgetChildren() {
            return List.of();
        }

        @Override
        public List<? extends NarratableEntry> narratableChildren() {
            return List.of();
        }

        @Override
        public List<? extends GuiEventListener> children() {
            return List.of();
        }

        @Override
        void updateNarration(NarrationElementOutput output) {
            List<? extends NarratableEntry> narratableChildren = this.narratableChildren();
            Screen.NarratableSearchResult result = Screen.findNarratableWidget(narratableChildren, this.lastNarratable, output.narrationTrigger());
            if (result == null) return;

            if (result.priority().isTerminal()) {
                this.lastNarratable = result.entry();
            }

            result.entry().updateNarration(output.nest());
        }
    }

    static class OptionEntry extends Entry {
        final AbstractWidget child;
        @Nullable AbstractWidget secondChild;
        boolean lastInCategory = false;

        OptionEntry(AbstractWidget widget, ModInfo info) {
            super(info);
            setMargins(new Margin(0, 0));
            this.child = widget;
        }

        void setSecondChild(AbstractWidget child) {
            this.secondChild = child;
        }

        @Override
        public void extractContent(GuiGraphicsExtractor graphics, int mouseX, int mouseY, boolean hovered, float partialTick) {
            super.extractContent(graphics, mouseX, mouseY, hovered, partialTick);

            this.child.setX(this.getContentX());
            this.child.setY(this.getContentYMiddle() - this.child.getHeight() / 2);
            this.child.extractRenderState(graphics);

            if(this.secondChild == null) return;
            this.secondChild.setX(this.getContentRight() - this.secondChild.getWidth());
            this.secondChild.setY(this.getContentYMiddle() - this.secondChild.getHeight() / 2);
            this.secondChild.extractRenderState(graphics);
        }

        @Override
        protected int accentBottom() {
            if(!this.lastInCategory) return super.accentBottom();
            return super.accentBottom() - Entry.ACCENT_BOTTOMMOST_OFFSET;
        }

        @Override
        public List<? extends AbstractWidget> widgetChildren() {
            if(secondChild != null) return List.of(child, secondChild);
            return List.of(child);
        }

        @Override
        public List<? extends NarratableEntry> narratableChildren() {
            if(secondChild != null) return List.of(child, secondChild);
            return List.of(child);
        }

        @Override
        public List<? extends GuiEventListener> children() {
            if(secondChild != null) return List.of(child, secondChild);
            return List.of(child);
        }
    }

    static class ModTitleEntry extends Entry {
        final Component title;
        final Font font = Minecraft.getInstance().font;
        @Nullable final Identifier icon;
        final Component version;
        final Component truncatedVersion;
        final boolean monochromeIcon;
        final int iconColour;
        final int titleColour;
        final int versionColour;

        ModTitleEntry(Component title, String version, @Nullable Identifier icon, boolean monochromeIcon, int topMargin, ModInfo info) {
            super(info);
            setMargins(new Margin(topMargin, 0, CategoryHeaderEntry.LEFT_TEXT_OFFSET, 0));
            this.title = title.copy().withStyle(style -> style.withBold(true));
            this.icon = icon;
            this.version = ComponentUtil.versionString(version);
            this.truncatedVersion = ComponentUtil.versionString(version.split("\\+")[0]);
            this.monochromeIcon = monochromeIcon;
            this.iconColour = info.theme().themeLighter;
            this.titleColour = info.theme().theme;
            this.versionColour = info.theme().themeDarker;
        }

        @Override
        protected int height() {
            return this.font.lineHeight;
        }

        @Override
        public void extractContent(GuiGraphicsExtractor graphics, int mouseX, int mouseY, boolean hovered, float partialTick) {
            super.extractContent(graphics, mouseX, mouseY, hovered, partialTick);
            final boolean hasIcon = this.icon != null && ConfigOptions.SHOW_MOD_ICONS.getValue();

            final int iconSize = hasIcon ? (int) (this.font.lineHeight * 1.5) : 0;
            final int gap = hasIcon ? 3 : 0;

            if(hasIcon) {
                graphics.blit(
                    GuiPipeline.TEXTURED,
                    this.icon,
                    this.getContentX(),
                    this.getContentY() - (iconSize / 4),
                    0,
                    0,
                    iconSize,
                    iconSize,
                    iconSize,
                    iconSize,
                    this.monochromeIcon ? this.iconColour : -1
                );
            }

            final boolean colouredText = ConfigOptions.COLOURED_HEADER_TEXT.getValue();
            graphics.text(this.font, this.title, this.getContentX() + iconSize + gap, this.getContentY(), colouredText ? this.titleColour : -1);

            if(ConfigOptions.SHOW_MOD_VERSIONS.getValue()) {
                Component versionComponent = hovered ? this.version : this.truncatedVersion;
                final int versionWidth = this.font.width(versionComponent);
                graphics.text(this.font, versionComponent, this.getContentRight() - versionWidth, this.getContentY(), colouredText ? this.versionColour : CommonColors.LIGHT_GRAY);
            }
        }

        @Override
        protected int accentTop() {
            return super.accentTop() + this.getMargins().top() - 1;
        }
    }

    static class CategoryHeaderEntry extends Entry {
        private static final int LEFT_TEXT_OFFSET = 1;

        final Font font = Minecraft.getInstance().font;
        final Component title;
        final int textColour;

        CategoryHeaderEntry(Component header, ModInfo info, int topPadding) {
            this(header, info, info.theme().themeLighter, topPadding);
        }

        CategoryHeaderEntry(Component header, ModInfo info, int textColour, int topPadding) {
            super(info);
            setMargins(new Margin(topPadding, CATEGORY_TITLE_TOP_PADDING_MIN, LEFT_TEXT_OFFSET, 0));
            this.title = header.copy().withStyle(style -> style.withBold(true).withUnderlined(true));
            this.textColour = textColour;
        }

        protected int getTextColour() {
            return ConfigOptions.COLOURED_CATEGORY_TEXT.getValue() ? this.textColour : CommonColors.WHITE;
        }

        @Override
        protected int height() {
            return this.font.lineHeight;
        }

        @Override
        public void extractContent(GuiGraphicsExtractor graphics, int mouseX, int mouseY, boolean hovered, float partialTick) {
            super.extractContent(graphics, mouseX, mouseY, hovered, partialTick);

            graphics.centeredText(
                this.font,
                this.title,
                this.getContentXMiddle(),
                this.getContentY(),
                this.getTextColour()
            );
        }
    }

    static class GroupTitleEntry extends CategoryHeaderEntry {
        GroupTitleEntry(Component header, ModInfo info) {
            super(header, info, CommonColors.TEXT_GRAY, 2);
            setMargins(new Margin(4, 0, 14, 0));
        }

        @Override
        public void extractContent(GuiGraphicsExtractor graphics, int mouseX, int mouseY, boolean hovered, float partialTick) {
            super.extractContent(graphics, mouseX, mouseY, hovered, partialTick);

            graphics.text(
                this.font,
                "-",
                this.getContentX() - this.font.width("- "),
                this.getContentY(),
                this.getTextColour()
            );
        }

        @Override
        protected int getTextColour() {
            return CommonColors.LIGHTER_GRAY;
        }
    }

    static class SpacerEntry extends Entry {
        final int height;

        SpacerEntry(int height, ModInfo info) {
            super(info);
            this.setMargins(new Margin(0, 0));
            this.height = height;
        }

        @Override
        protected int height() {
            return this.height;
        }
    }

    public record WidgetPosition(int entryIndex, boolean secondary) {
    }

    public record ModInfo(String id, Component name, ColorTheme theme, @Nullable IconInfo iconInfo) {
    }

    public record IconInfo(Identifier icon, boolean monochrome) {
        public static @Nullable IconInfo create(@Nullable Identifier icon, boolean monochrome) {
            if(icon == null) return null;
            return new IconInfo(icon, monochrome);
        }
    }

    private record ModTitlePosition(ModInfo info, int index) {
    }
}

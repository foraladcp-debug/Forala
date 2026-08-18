package tech.javelin.client.screens.dropdown;


public class DropDownScreen extends Screen implements IClient {
    
    private final List<CategoryPanel> panels = new ArrayList<>();
    private final Animation openAnimation = new Animation(250, Easing.CUBIC_OUT);
    public boolean needToClose = false;
    public static boolean searching = false;
    public static String searchText = "";
    private boolean showThemePicker = false;
    
    private static final ColorRGBA SEARCH_BG = new ColorRGBA(24, 25, 25, 255);
    
    public DropDownScreen() {
        super(Text.of("Dropdown"));
    }
    
    @Override
    protected void init() {
        super.init();
        needToClose = false;
        searching = false;
        searchText = "";
        openAnimation.reset();
        initPanels();
    }
    
    public void reinitPanels() {
        initPanels();
    }
    
    private void initPanels() {
        panels.clear();
        float panelWidth = 110;
        float panelHeight = 280;
        float spacing = 4;
        
        int categoryCount = 0;
        for (Category category : Category.values()) {
            if (category != Category.THEMES) categoryCount++;
        }
        
        float totalWidth = categoryCount * panelWidth + (categoryCount - 1) * spacing;
        float startX = (width - totalWidth) / 2f;
        float startY = (height - panelHeight) / 2f;
        
        for (Category category : Category.values()) {
            if (category == Category.THEMES) continue;
            panels.add(new CategoryPanel(category, startX, startY, panelWidth));
            startX += panelWidth + spacing;
        }
    }
    
    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        openAnimation.update(!needToClose);
        
        if (openAnimation.getValue() <= 0.01f && needToClose) {
            mc.player.closeHandledScreen();
            return;
        }
        
        CustomDrawContext drawContext = CustomDrawContext.of(context);
        Theme theme = Huyina.getInstance().getThemeManager().getCurrentTheme();
        
        float alpha = openAnimation.getValue();
        
        for (CategoryPanel panel : panels) {
            panel.render(drawContext, mouseX, mouseY, alpha, theme);
        }
        
        float searchWidth = 150;
        float searchHeight = 20;
        float searchX = width / 2f - searchWidth / 2f - 20;
        float searchY = height - 55;
        
        RenderUtils.drawRoundedRect(drawContext.getMatrices(), searchX, searchY, searchWidth, searchHeight, 
            BorderRadius.all(4), SEARCH_BG.withAlpha((int)(255 * alpha)));
        
        String searchDisplay;
        if (searching) {
            searchDisplay = searchText + (System.currentTimeMillis() % 1000 > 500 ? "|" : "");
        } else if (searchText.isEmpty()) {
            searchDisplay = "Поиск";
        } else {
            searchDisplay = searchText;
        }
        
        float textWidth = Fonts.getGuiFont().getWidth(searchDisplay, 8);
        drawContext.drawText(Fonts.getGuiFont().getFont(8), searchDisplay, 
            searchX + searchWidth / 2 - textWidth / 2, searchY + 7, 
            new ColorRGBA(200, 200, 200, (int)(200 * alpha)));
        
        float themeButtonX = searchX + searchWidth + 10;
        float themeButtonY = searchY;
        float themeButtonSize = 22;
        
        RenderUtils.drawRoundedRect(drawContext.getMatrices(), themeButtonX, themeButtonY, themeButtonSize, themeButtonSize, 
            BorderRadius.all(4), SEARCH_BG.withAlpha((int)(255 * alpha)));
        
        RenderUtils.drawRoundedRect(drawContext.getMatrices(), themeButtonX + 4, themeButtonY + 4, 14, 14,
            BorderRadius.all(3), theme.getColor().withAlpha((int)(255 * alpha)));
        
        if (showThemePicker) {
            renderThemePicker(drawContext, mouseX, mouseY, alpha, themeButtonX, themeButtonY - 5);
        }
    }
    
    private void renderThemePicker(CustomDrawContext ctx, int mouseX, int mouseY, float alpha, float anchorX, float anchorY) {
        ThemeManager themeManager = Huyina.getInstance().getThemeManager();
        List<Theme> themes = themeManager.getThemes();
        
        int columns = 5;
        int rows = (int) Math.ceil(themes.size() / (float) columns);
        float squareSize = 18;
        float spacing = 4;
        float padding = 8;
        
        float pickerWidth = columns * squareSize + (columns - 1) * spacing + padding * 2;
        float pickerHeight = rows * squareSize + (rows - 1) * spacing + padding * 2;
        
        float pickerX = anchorX - pickerWidth + 22;
        float pickerY = anchorY - pickerHeight;
        
        RenderUtils.drawRoundedRect(ctx.getMatrices(), pickerX, pickerY, pickerWidth, pickerHeight,
            BorderRadius.all(6), SEARCH_BG.withAlpha((int)(240 * alpha)));
        
        float themeX = pickerX + padding;
        float themeY = pickerY + padding;
        int index = 0;
        
        for (Theme t : themes) {
            boolean isSelected = t == themeManager.getCurrentTheme();
            boolean isHovered = MathUtil.isHovered(mouseX, mouseY, themeX, themeY, squareSize, squareSize);
            
            if (isSelected) {
                RenderUtils.drawRoundedRect(ctx.getMatrices(), themeX - 2, themeY - 2, squareSize + 4, squareSize + 4, 
                    BorderRadius.all(4), new ColorRGBA(255, 255, 255, (int)(200 * alpha)));
            }
            
            RenderUtils.drawRoundedRect(ctx.getMatrices(), themeX, themeY, squareSize, squareSize,
                BorderRadius.all(3), t.getColor(), t.getSecondColor(), t.getSecondColor(), t.getColor());
            
            if (isHovered && !isSelected) {
                RenderUtils.drawRoundedBorder(ctx.getMatrices(), themeX, themeY, squareSize, squareSize, 
                    1, BorderRadius.all(3), new ColorRGBA(255, 255, 255, (int)(150 * alpha)));
            }
            
            index++;
            if (index % columns == 0) {
                themeX = pickerX + padding;
                themeY += squareSize + spacing;
            } else {
                themeX += squareSize + spacing;
            }
        }
    }
    
    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        float searchWidth = 150;
        float searchHeight = 20;
        float searchX = width / 2f - searchWidth / 2f - 20;
        float searchY = height - 55;
        
        float themeButtonX = searchX + searchWidth + 10;
        float themeButtonY = searchY;
        float themeButtonSize = 22;
        
        if (showThemePicker) {
            if (handleThemePickerClick(mouseX, mouseY, themeButtonX, themeButtonY - 5)) {
                return true;
            }
        }
        
        if (MathUtil.isHovered(mouseX, mouseY, themeButtonX, themeButtonY, themeButtonSize, themeButtonSize)) {
            showThemePicker = !showThemePicker;
            return true;
        }
        
        if (showThemePicker) {
            showThemePicker = false;
        }
        
        if (mouseX >= searchX && mouseX <= searchX + searchWidth && mouseY >= searchY && mouseY <= searchY + searchHeight) {
            searching = !searching;
            return true;
        }
        
        for (CategoryPanel panel : panels) {
            if (panel.mouseClicked(mouseX, mouseY, button)) {
                return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }
    
    private boolean handleThemePickerClick(double mouseX, double mouseY, float anchorX, float anchorY) {
        ThemeManager themeManager = Huyina.getInstance().getThemeManager();
        List<Theme> themes = themeManager.getThemes();
        
        int columns = 5;
        int rows = (int) Math.ceil(themes.size() / (float) columns);
        float squareSize = 18;
        float spacing = 4;
        float padding = 8;
        
        float pickerWidth = columns * squareSize + (columns - 1) * spacing + padding * 2;
        float pickerHeight = rows * squareSize + (rows - 1) * spacing + padding * 2;
        
        float pickerX = anchorX - pickerWidth + 22;
        float pickerY = anchorY - pickerHeight;
        
        if (!MathUtil.isHovered(mouseX, mouseY, pickerX, pickerY, pickerWidth, pickerHeight)) {
            return false;
        }
        
        float themeX = pickerX + padding;
        float themeY = pickerY + padding;
        int index = 0;
        
        for (Theme t : themes) {
            if (MathUtil.isHovered(mouseX, mouseY, themeX, themeY, squareSize, squareSize)) {
                themeManager.setCurrentTheme(t);
                showThemePicker = false;
                return true;
            }
            
            index++;
            if (index % columns == 0) {
                themeX = pickerX + padding;
                themeY += squareSize + spacing;
            } else {
                themeX += squareSize + spacing;
            }
        }
        
        return true;
    }
    
    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        for (CategoryPanel panel : panels) {
            panel.mouseReleased(mouseX, mouseY, button);
        }
        return super.mouseReleased(mouseX, mouseY, button);
    }
    
    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        for (CategoryPanel panel : panels) {
            if (panel.mouseScrolled(mouseX, mouseY, verticalAmount)) {
                return true;
            }
        }
        return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
    }
    
    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == GLFW.GLFW_KEY_ESCAPE) {
            if (searching) {
                searching = false;
                searchText = "";
                return true;
            }
            needToClose = true;
            Menu.INSTANCE.setEnabled(false);
            return true;
        }
        
        if (searching && keyCode == GLFW.GLFW_KEY_BACKSPACE && !searchText.isEmpty()) {
            searchText = searchText.substring(0, searchText.length() - 1);
            return true;
        }
        
        if (keyCode == GLFW.GLFW_KEY_ENTER && searching) {
            searching = false;
            return true;
        }
        
        for (CategoryPanel panel : panels) {
            if (panel.keyPressed(keyCode, scanCode, modifiers)) {
                return true;
            }
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }
    
    @Override
    public boolean charTyped(char chr, int modifiers) {
        if (searching && searchText.length() < 13) {
            searchText += chr;
            return true;
        }
        return super.charTyped(chr, modifiers);
    }
    
    @Override
    public boolean shouldCloseOnEsc() {
        return false;
    }
}

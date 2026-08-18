package tech.javelin.client.screens.dropdown;


public class ConfigPanel {
    
    private float x, y, width, height;
    private final List<ConfigObject> configObjects = new ArrayList<>();
    private boolean searching = false;
    private String searchText = "";
    
    public ConfigPanel(float x, float y, float width) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = 100;
        
        refreshConfigs();
    }
    
    public void refreshConfigs() {
        configObjects.clear();
        ConfigManager manager = Huyina.getInstance().getConfigManager();
        
        for (String configName : manager.configNames()) {
            String displayName = configName;
            if (displayName.contains(".")) {
                displayName = displayName.substring(0, displayName.lastIndexOf("."));
            }
            configObjects.add(new ConfigObject(displayName));
        }
    }
    
    public void render(CustomDrawContext ctx, int mouseX, int mouseY, float alpha, Theme theme) {
        RenderUtils.drawRoundedRect(ctx.getMatrices(), x, y, width, height,
            BorderRadius.all(4), new ColorRGBA(24, 25, 25, (int)(255 * alpha)));
        
        ctx.drawText(Fonts.getGuiFont().getFont(7), "Конфиги", x + 5, y + 5,
            new ColorRGBA(255, 255, 255, (int)(255 * alpha)));
        
        RenderUtils.drawRoundedRect(ctx.getMatrices(), x + width - 80, y + 3, 75, 14,
            BorderRadius.all(3), new ColorRGBA(17, 17, 17, (int)(255 * alpha)));
        
        String searchDisplay = searching ? searchText + (System.currentTimeMillis() % 1000 > 500 ? "|" : "") : 
            (searchText.isEmpty() ? "Поиск..." : searchText);
        ctx.drawText(Fonts.getGuiFont().getFont(5), searchDisplay, x + width - 77, y + 7, 
            new ColorRGBA(150, 150, 150, (int)(255 * alpha)));
        
        float offsetX = 5;
        float offsetY = y + 22;
        
        for (ConfigObject obj : configObjects) {
            if (!searchText.isEmpty() && !obj.configName.toLowerCase().contains(searchText.toLowerCase())) {
                continue;
            }
            
            obj.x = x + offsetX;
            obj.y = offsetY;
            obj.render(ctx, mouseX, mouseY, alpha, theme);
            
            offsetX += obj.width + 5;
            if (offsetX + obj.width > width) {
                offsetX = 5;
                offsetY += obj.height + 5;
            }
        }
        
        height = Math.max(60, offsetY - y + 35);
    }
    
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (MathUtil.isHovered(mouseX, mouseY, x + width - 80, y + 3, 75, 14)) {
            searching = !searching;
            return true;
        }
        
        ConfigManager manager = Huyina.getInstance().getConfigManager();
        
        for (ConfigObject obj : configObjects) {
            if (!searchText.isEmpty() && !obj.configName.toLowerCase().contains(searchText.toLowerCase())) {
                continue;
            }
            
            int action = obj.mouseClicked(mouseX, mouseY, button);
            if (action == 0) {
                manager.loadConfig(obj.configName);
                return true;
            } else if (action == 1) {
                manager.saveConfig(obj.configName);
                return true;
            } else if (action == 2) {
                manager.deleteConfig(obj.configName);
                refreshConfigs();
                return true;
            }
        }
        
        return false;
    }
    
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (searching) {
            if (keyCode == 259 && !searchText.isEmpty()) {
                searchText = searchText.substring(0, searchText.length() - 1);
                return true;
            }
            if (keyCode == 257) {
                searching = false;
                return true;
            }
        }
        return false;
    }
    
    public boolean charTyped(char chr, int modifiers) {
        if (searching && searchText.length() < 15) {
            searchText += chr;
            return true;
        }
        return false;
    }
    
    public void setPosition(float x, float y) {
        this.x = x;
        this.y = y;
    }
    
    public float getHeight() {
        return height;
    }
}

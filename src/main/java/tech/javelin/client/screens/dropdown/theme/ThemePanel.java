package tech.javelin.client.screens.dropdown;


public class ThemePanel {
    
    private float x, y, width, height;
    private final List<ThemeObject> themeObjects = new ArrayList<>();
    
    public ThemePanel(float x, float y, float width) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = 60;
        
        initThemes();
    }
    
    private void initThemes() {
        themeObjects.clear();
        ThemeManager manager = Huyina.getInstance().getThemeManager();
        
        for (Theme theme : manager.getThemes()) {
            themeObjects.add(new ThemeObject(theme));
        }
    }
    
    public void render(CustomDrawContext ctx, int mouseX, int mouseY, float alpha) {
        Theme currentTheme = Huyina.getInstance().getThemeManager().getCurrentTheme();
        
        RenderUtils.drawRoundedRect(ctx.getMatrices(), x, y, width, height,
            BorderRadius.all(4), new ColorRGBA(24, 25, 25, (int)(255 * alpha)));
        
        ctx.drawText(Fonts.getGuiFont().getFont(7), "Темы", x + 5, y + 5,
            new ColorRGBA(255, 255, 255, (int)(255 * alpha)));
        
        float offsetX = 5;
        float offsetY = y + 20;
        
        for (ThemeObject obj : themeObjects) {
            obj.x = x + offsetX;
            obj.y = offsetY;
            
            boolean selected = obj.theme == currentTheme;
            obj.render(ctx, mouseX, mouseY, alpha, selected);
            
            offsetX += obj.width + 5;
            if (offsetX + obj.width > width) {
                offsetX = 5;
                offsetY += obj.height + 5;
            }
        }
        
        height = offsetY - y + 25;
    }
    
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button != 0) return false;
        
        for (ThemeObject obj : themeObjects) {
            if (obj.isHovered(mouseX, mouseY)) {
                Huyina.getInstance().getThemeManager().setCurrentTheme(obj.theme);
                return true;
            }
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

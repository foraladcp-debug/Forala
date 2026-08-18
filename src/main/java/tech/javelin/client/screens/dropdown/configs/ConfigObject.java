package tech.javelin.client.screens.dropdown;


public class ConfigObject {
    
    public float x, y, width, height;
    public final String configName;
    private final Animation hoverAnimation = new Animation(150, Easing.CUBIC_OUT);
    private boolean renaming = false;
    private String displayName;
    
    public ConfigObject(String configName) {
        this.configName = configName;
        this.displayName = configName;
        this.width = 100;
        this.height = 30;
    }
    
    public void render(CustomDrawContext ctx, int mouseX, int mouseY, float alpha, Theme theme) {
        boolean hovered = MathUtil.isHovered(mouseX, mouseY, x, y, width, height);
        hoverAnimation.update(hovered);
        
        ColorRGBA bgColor = hovered ? 
            new ColorRGBA(40, 40, 40, (int)(220 * alpha)) : 
            new ColorRGBA(30, 30, 30, (int)(200 * alpha));
        
        RenderUtils.drawRoundedRect(ctx.getMatrices(), x, y, width, height, 
            BorderRadius.all(3), bgColor);
        
        String name = renaming ? displayName + "_" : displayName;
        if (name.length() > 12) {
            name = name.substring(0, 12) + "..";
        }
        ctx.drawText(Fonts.getGuiFont().getFont(6), name, x + 5, y + 5, 
            new ColorRGBA(255, 255, 255, (int)(255 * alpha)));
        
        float btnY = y + height - 12;
        float btnWidth = (width - 15) / 3;
        
        RenderUtils.drawRoundedRect(ctx.getMatrices(), x + 3, btnY, btnWidth, 10,
            BorderRadius.all(2), theme.getColor().withAlpha((int)(200 * alpha)));
        ctx.drawText(Fonts.getGuiFont().getFont(5), "Load", x + 5, btnY + 3, 
            new ColorRGBA(255, 255, 255, (int)(255 * alpha)));
        
        RenderUtils.drawRoundedRect(ctx.getMatrices(), x + 6 + btnWidth, btnY, btnWidth, 10,
            BorderRadius.all(2), new ColorRGBA(60, 60, 60, (int)(200 * alpha)));
        ctx.drawText(Fonts.getGuiFont().getFont(5), "Save", x + 8 + btnWidth, btnY + 3, 
            new ColorRGBA(255, 255, 255, (int)(255 * alpha)));
        
        RenderUtils.drawRoundedRect(ctx.getMatrices(), x + 9 + btnWidth * 2, btnY, btnWidth, 10,
            BorderRadius.all(2), new ColorRGBA(150, 50, 50, (int)(200 * alpha)));
        ctx.drawText(Fonts.getGuiFont().getFont(5), "Del", x + 11 + btnWidth * 2, btnY + 3, 
            new ColorRGBA(255, 255, 255, (int)(255 * alpha)));
    }
    
    public int mouseClicked(double mouseX, double mouseY, int button) {
        if (!MathUtil.isHovered(mouseX, mouseY, x, y, width, height)) return -1;
        
        float btnY = y + height - 12;
        float btnWidth = (width - 15) / 3;
        
        if (MathUtil.isHovered(mouseX, mouseY, x + 3, btnY, btnWidth, 10)) {
            return 0;
        }
        if (MathUtil.isHovered(mouseX, mouseY, x + 6 + btnWidth, btnY, btnWidth, 10)) {
            return 1;
        }
        if (MathUtil.isHovered(mouseX, mouseY, x + 9 + btnWidth * 2, btnY, btnWidth, 10)) {
            return 2;
        }
        
        return -1;
    }
    
    public void setRenaming(boolean renaming) {
        this.renaming = renaming;
    }
    
    public boolean isRenaming() {
        return renaming;
    }
    
    public void setDisplayName(String name) {
        this.displayName = name;
    }
    
    public String getDisplayName() {
        return displayName;
    }
}

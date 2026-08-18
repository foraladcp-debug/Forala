package tech.javelin.client.screens.dropdown;


public class BooleanObject extends SettingObject {
    
    private final BooleanSetting bool;
    
    public BooleanObject(BooleanSetting bool) {
        super(bool);
        this.bool = bool;
        this.height = 12;
    }
    
    @Override
    public void render(CustomDrawContext ctx, int mouseX, int mouseY, float alpha, Theme theme) {
        if (!setting.isVisible()) return;
        
        ColorRGBA checkColor = bool.isEnabled() ? 
            theme.getColor().withAlpha((int)(255 * alpha)) : 
            new ColorRGBA(50, 50, 50, (int)(255 * alpha));
        
        RenderUtils.drawRoundedRect(ctx.getMatrices(), x + width - 14, y + 2, 8, 8, 
            BorderRadius.all(2), checkColor);
        
        if (bool.isEnabled()) {
            ctx.drawText(Fonts.getGuiFont().getFont(6), "✓", x + width - 13, y + 3, 
                new ColorRGBA(255, 255, 255, (int)(255 * alpha)));
        }
        
        ctx.drawText(Fonts.getGuiFont().getFont(6), bool.getName(), x + 8, y + 3, 
            new ColorRGBA(200, 200, 200, (int)(255 * alpha)));
    }
    
    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (!setting.isVisible()) return false;
        
        if (MathUtil.isHovered(mouseX, mouseY, x + 8, y, width - 16, height) && button == 0) {
            bool.setEnabled(!bool.isEnabled());
            return true;
        }
        return false;
    }
    
    @Override
    public void mouseReleased(double mouseX, double mouseY, int button) {}
    
    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        return false;
    }
}

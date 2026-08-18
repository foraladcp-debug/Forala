package tech.javelin.client.screens.dropdown;


public class ColorObject extends SettingObject {
    
    private final ColorSetting color;
    private boolean expanded = false;
    
    public ColorObject(ColorSetting color) {
        super(color);
        this.color = color;
        this.height = 12;
    }
    
    @Override
    public void render(CustomDrawContext ctx, int mouseX, int mouseY, float alpha, Theme theme) {
        if (!setting.isVisible()) return;
        
        ctx.drawText(Fonts.getGuiFont().getFont(6), color.getName(), x + 8, y + 3, 
            new ColorRGBA(200, 200, 200, (int)(255 * alpha)));
        
        RenderUtils.drawRoundedRect(ctx.getMatrices(), x + width - 20, y + 2, 12, 8, 
            BorderRadius.all(2), color.getColor().withAlpha((int)(255 * alpha)));
        
        if (expanded) {
            height = 50;
        } else {
            height = 12;
        }
    }
    
    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (!setting.isVisible()) return false;
        
        if (MathUtil.isHovered(mouseX, mouseY, x + width - 20, y + 2, 12, 8) && button == 1) {
            expanded = !expanded;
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
    
    public boolean isExpanded() {
        return expanded;
    }
}

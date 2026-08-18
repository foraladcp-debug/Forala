package tech.javelin.client.screens.dropdown;


public class MultiObject extends SettingObject {
    
    private final MultiBooleanSetting multi;
    private MultiBooleanSetting.Value bindingValue = null;
    
    public MultiObject(MultiBooleanSetting multi) {
        super(multi);
        this.multi = multi;
        updateHeight();
    }
    
    private void updateHeight() {
        this.height = 14 + multi.getBooleanSettings().size() * 12;
    }
    
    @Override
    public void render(CustomDrawContext ctx, int mouseX, int mouseY, float alpha, Theme theme) {
        if (!setting.isVisible()) return;
        
        ctx.drawText(Fonts.getGuiFont().getFont(6), multi.getName(), x + 8, y + 3, 
            new ColorRGBA(200, 200, 200, (int)(255 * alpha)));
        
        float offsetY = y + 14;
        for (MultiBooleanSetting.Value val : multi.getBooleanSettings()) {
            ColorRGBA valColor = val.isEnabled() ? 
                theme.getColor().withAlpha((int)(200 * alpha)) : 
                new ColorRGBA(50, 50, 50, (int)(200 * alpha));
            
            RenderUtils.drawRoundedRect(ctx.getMatrices(), x + 10, offsetY, width - 20, 10, 
                BorderRadius.all(2), valColor);
            
            String valName = bindingValue == val ? val.getName() + " [...]" : val.getName();
            ctx.drawText(Fonts.getGuiFont().getFont(5), valName, x + 13, offsetY + 3, 
                new ColorRGBA(255, 255, 255, (int)(255 * alpha)));
            
            offsetY += 12;
        }
    }
    
    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (!setting.isVisible()) return false;
        
        float offsetY = y + 14;
        for (MultiBooleanSetting.Value val : multi.getBooleanSettings()) {
            if (MathUtil.isHovered(mouseX, mouseY, x + 10, offsetY, width - 20, 10)) {
                if (button == 0) {
                    val.toggle();
                    return true;
                }
                if (button == 2) {
                    bindingValue = val;
                    return true;
                }
            }
            offsetY += 12;
        }
        return false;
    }
    
    @Override
    public void mouseReleased(double mouseX, double mouseY, int button) {}
    
    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (bindingValue != null) {
            if (keyCode == GLFW.GLFW_KEY_ESCAPE || keyCode == GLFW.GLFW_KEY_DELETE) {
                bindingValue.setKeyCode(-1);
            } else {
                bindingValue.setKeyCode(keyCode);
            }
            bindingValue = null;
            return true;
        }
        return false;
    }
}

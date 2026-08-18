package tech.javelin.client.screens.dropdown;


public class ModeObject extends SettingObject {
    
    private final ModeSetting mode;
    
    public ModeObject(ModeSetting mode) {
        super(mode);
        this.mode = mode;
        this.height = 12;
    }
    
    @Override
    public void render(CustomDrawContext ctx, int mouseX, int mouseY, float alpha, Theme theme) {
        if (!setting.isVisible()) return;
        
        ctx.drawText(Fonts.getGuiFont().getFont(6), mode.getName() + ": " + mode.get(), x + 8, y + 3, 
            new ColorRGBA(200, 200, 200, (int)(255 * alpha)));
    }
    
    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (!setting.isVisible()) return false;
        
        if (MathUtil.isHovered(mouseX, mouseY, x + 8, y, width - 16, height) && button == 0) {
            mode.cycle();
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

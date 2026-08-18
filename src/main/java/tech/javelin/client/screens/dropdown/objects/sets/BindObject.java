package tech.javelin.client.screens.dropdown;


public class BindObject extends SettingObject {
    
    private final KeySetting key;
    private boolean binding = false;
    
    public BindObject(KeySetting key) {
        super(key);
        this.key = key;
        this.height = 12;
    }
    
    @Override
    public void render(CustomDrawContext ctx, int mouseX, int mouseY, float alpha, Theme theme) {
        if (!setting.isVisible()) return;
        
        String keyName = binding ? "[...]" : Keyboard.getKeyName(key.getKeyCode());
        ctx.drawText(Fonts.getGuiFont().getFont(6), key.getName() + ": " + keyName, x + 8, y + 3, 
            new ColorRGBA(200, 200, 200, (int)(255 * alpha)));
    }
    
    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (!setting.isVisible()) return false;
        
        if (MathUtil.isHovered(mouseX, mouseY, x + 8, y, width - 16, height) && button == 0) {
            binding = true;
            return true;
        }
        return false;
    }
    
    @Override
    public void mouseReleased(double mouseX, double mouseY, int button) {}
    
    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (binding) {
            if (keyCode == GLFW.GLFW_KEY_ESCAPE || keyCode == GLFW.GLFW_KEY_DELETE) {
                key.setKeyCode(-1);
            } else {
                key.setKeyCode(keyCode);
            }
            binding = false;
            return true;
        }
        return false;
    }
    
    public boolean isBinding() {
        return binding;
    }
}

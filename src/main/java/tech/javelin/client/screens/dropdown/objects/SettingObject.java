package tech.javelin.client.screens.dropdown;


public abstract class SettingObject {
    
    protected float x, y, width, height;
    protected Setting setting;
    
    public SettingObject(Setting setting) {
        this.setting = setting;
    }
    
    public abstract void render(CustomDrawContext ctx, int mouseX, int mouseY, float alpha, Theme theme);
    
    public abstract boolean mouseClicked(double mouseX, double mouseY, int button);
    
    public abstract void mouseReleased(double mouseX, double mouseY, int button);
    
    public abstract boolean keyPressed(int keyCode, int scanCode, int modifiers);
    
    public void setPosition(float x, float y, float width) {
        this.x = x;
        this.y = y;
        this.width = width;
    }
    
    public float getHeight() {
        return height;
    }
    
    public Setting getSetting() {
        return setting;
    }
}

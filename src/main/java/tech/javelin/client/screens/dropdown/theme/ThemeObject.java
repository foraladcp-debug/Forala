package tech.javelin.client.screens.dropdown;


public class ThemeObject {
    
    public float x, y, width, height;
    public final Theme theme;
    private final Animation hoverAnimation = new Animation(150, Easing.CUBIC_OUT);
    
    public ThemeObject(Theme theme) {
        this.theme = theme;
        this.width = 50;
        this.height = 20;
    }
    
    public void render(CustomDrawContext ctx, int mouseX, int mouseY, float alpha, boolean selected) {
        boolean hovered = MathUtil.isHovered(mouseX, mouseY, x, y, width, height);
        hoverAnimation.update(hovered || selected);
        
        ColorRGBA bgColor = selected ? 
            theme.getColor().withAlpha((int)(200 * alpha)) : 
            new ColorRGBA(30, 30, 30, (int)(200 * alpha));
        
        RenderUtils.drawRoundedRect(ctx.getMatrices(), x, y, width, height, 
            BorderRadius.all(3), bgColor);
        
        RenderUtils.drawRoundedRect(ctx.getMatrices(), x + 3, y + 3, 14, 14,
            BorderRadius.all(2), theme.getColor().withAlpha((int)(255 * alpha)));
        
        String name = theme.getName();
        if (name.length() > 5) {
            name = name.substring(0, 5) + "..";
        }
        ctx.drawText(Fonts.getGuiFont().getFont(5), name, x + 20, y + 8, 
            new ColorRGBA(255, 255, 255, (int)(255 * alpha)));
    }
    
    public boolean isHovered(double mouseX, double mouseY) {
        return MathUtil.isHovered(mouseX, mouseY, x, y, width, height);
    }
}

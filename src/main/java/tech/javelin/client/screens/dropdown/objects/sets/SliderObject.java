package tech.javelin.client.screens.dropdown;


public class SliderObject extends SettingObject {
    
    private final NumberSetting number;
    private boolean dragging = false;
    
    public SliderObject(NumberSetting number) {
        super(number);
        this.number = number;
        this.height = 18;
    }
    
    @Override
    public void render(CustomDrawContext ctx, int mouseX, int mouseY, float alpha, Theme theme) {
        if (!setting.isVisible()) return;
        
        if (dragging) {
            updateSlider(mouseX);
        }
        
        ctx.drawText(Fonts.getGuiFont().getFont(6), number.getName(), x + 8, y + 2, 
            new ColorRGBA(200, 200, 200, (int)(255 * alpha)));
        
        String value = String.format("%.2f", number.getCurrent());
        ctx.drawText(Fonts.getGuiFont().getFont(6), value, x + width - 8 - Fonts.getGuiFont().getWidth(value, 6), y + 2, 
            new ColorRGBA(200, 200, 200, (int)(255 * alpha)));
        
        float sliderWidth = width - 16;
        float progress = (number.getCurrent() - number.getMin()) / (number.getMax() - number.getMin());
        
        RenderUtils.drawRoundedRect(ctx.getMatrices(), x + 8, y + 11, sliderWidth, 3, 
            BorderRadius.all(1), new ColorRGBA(50, 50, 50, (int)(255 * alpha)));
        RenderUtils.drawRoundedRect(ctx.getMatrices(), x + 8, y + 11, sliderWidth * progress, 3, 
            BorderRadius.all(1), theme.getColor().withAlpha((int)(255 * alpha)));
    }
    
    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (!setting.isVisible()) return false;
        
        if (MathUtil.isHovered(mouseX, mouseY, x + 8, y + 10, width - 16, 5) && button == 0) {
            dragging = true;
            updateSlider(mouseX);
            return true;
        }
        return false;
    }
    
    @Override
    public void mouseReleased(double mouseX, double mouseY, int button) {
        dragging = false;
    }
    
    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        return false;
    }
    
    private void updateSlider(double mouseX) {
        float progress = (float)((mouseX - (x + 8)) / (width - 16));
        progress = MathHelper.clamp(progress, 0, 1);
        float value = number.getMin() + progress * (number.getMax() - number.getMin());
        
        BigDecimal bd = BigDecimal.valueOf(value);
        BigDecimal inc = BigDecimal.valueOf(number.getIncrement());
        BigDecimal divided = bd.divide(inc, 0, RoundingMode.HALF_UP);
        number.setCurrent(divided.multiply(inc).floatValue());
    }
    
    public boolean isDragging() {
        return dragging;
    }
}

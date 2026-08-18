package tech.javelin.client.screens.dropdown;


public class CategoryPanel {
    
    private final Category category;
    private float x, y;
    private final float width;
    private final float panelHeight = 280;
    private float needToScroll = 0;
    private final Animation scroll = new Animation(200, Easing.CUBIC_OUT);
    private float maxScroll = 0;
    
    private final List<ModuleEntry> modules = new ArrayList<>();
    
    private boolean dragging = false;
    private float dragOffsetX, dragOffsetY;
    
    private Module bindingModule = null;
    private NumberSetting draggingSlider = null;
    private KeySetting bindingKeySetting = null;
    private MultiBooleanSetting.Value bindingMultiValue = null;
    
    private final Map<ModeSetting.Value, Animation> modeAnimations = new HashMap<>();
    private final Map<MultiBooleanSetting.Value, Animation> multiBoolAnimations = new HashMap<>();
    private final Map<Setting, Animation> visibilityAnimations = new HashMap<>();
    
    private static final ColorRGBA PANEL_BG = new ColorRGBA(24, 25, 25, 255);
    private static final ColorRGBA PANEL_INNER_BG = new ColorRGBA(17, 17, 17, 255);
    private static final ColorRGBA MODULE_BG = new ColorRGBA(30, 30, 35, 255);
    private static final ColorRGBA SETTING_BG = new ColorRGBA(60, 60, 65, 255);
    
    public CategoryPanel(Category category, float x, float y, float width) {
        this.category = category;
        this.x = x;
        this.y = y;
        this.width = width;
        
        for (Module module : Huyina.getInstance().getModuleManager().getModules()) {
            if (module.getCategory() == category) {
                modules.add(new ModuleEntry(module));
            }
        }
    }
    
    public void render(CustomDrawContext ctx, int mouseX, int mouseY, float alpha, Theme theme) {
        scroll.update(needToScroll);
        
        if (dragging) {
            x = mouseX - dragOffsetX;
            y = mouseY - dragOffsetY;
        }
        
        RenderUtils.drawBlur(ctx.getMatrices(), x, y, width, panelHeight, 50, BorderRadius.all(6), new ColorRGBA(255, 255, 255, (int)(255 * alpha)));
        RenderUtils.drawRoundedRect(ctx.getMatrices(), x, y, width, panelHeight, 
            BorderRadius.all(6), new ColorRGBA(17, 17, 17, (int)(180 * alpha)));
        
        float innerX = x;
        float innerY = y + 28;
        float innerWidth = width;
        float innerHeight = panelHeight - 35;
        
        RenderUtils.drawRoundedRect(ctx.getMatrices(), x, y, width, 26,
            new BorderRadius(6, 6, 0, 0), new ColorRGBA(1, 1, 1, (int)(160 * alpha)));
        
        String categoryName = category.getName();
        float categoryWidth = Fonts.SEMIBOLD.getWidth(categoryName, 10);
        
        float headerHeight = 26;
        float textCenterY = y + (headerHeight - 10) / 2;
        
        ctx.drawText(Fonts.SEMIBOLD.getFont(10), categoryName,
            x + 10, textCenterY, 
            new ColorRGBA(255, 255, 255, (int)(255 * alpha)));
        
        ctx.drawText(category.getIconFont().getFont(10), category.getIcon(),
            x + width - 18 + category.getIconOffsetX(), textCenterY + category.getIconOffsetY(), 
            new ColorRGBA(255, 255, 255, (int)(200 * alpha)));
        
        ctx.enableScissor((int)x, (int)(y + 26), (int)(x + width), (int)(y + panelHeight));
        
        float moduleY = innerY + scroll.getValue();
        float totalHeight = 0;
        
        for (ModuleEntry entry : modules) {
            if (!DropDownScreen.searchText.isEmpty()) {
                if (!entry.module.getName().toLowerCase().contains(DropDownScreen.searchText.toLowerCase())) {
                    continue;
                }
            }
            
            float moduleHeight = calculateModuleHeight(entry.module, entry.expandAnimation.getValue());
            renderModule(ctx, entry, mouseX, mouseY, moduleY, alpha, theme, innerX, innerWidth);
            
            entry.y = moduleY;
            entry.height = moduleHeight;
            entry.moduleX = innerX + 5;
            entry.moduleWidth = innerWidth - 10;
            
            float spacing = 4.5f;
            moduleY += moduleHeight + spacing;
            totalHeight += moduleHeight + spacing;
        }
        
        ctx.disableScissor();
        
        maxScroll = Math.max(0, totalHeight - innerHeight + 6);
        
        if (draggingSlider != null) {
            updateSlider(mouseX, draggingSlider);
        }
    }
    
    private float calculateModuleHeight(Module module, float expandAnim) {
        float settingsHeight = 0;
        if (expandAnim > 0.01f) {
            settingsHeight = calculateSettingsHeight(module) * expandAnim;
        }
        return 18 + settingsHeight;
    }
    
    private void renderModule(CustomDrawContext ctx, ModuleEntry entry, int mouseX, int mouseY, 
                               float moduleY, float alpha, Theme theme, float innerX, float innerWidth) {
        Module module = entry.module;
        entry.expandAnimation.update(module.isExpanded());
        entry.enableAnimation.update(module.isEnabled());
        
        float expandAnim = entry.expandAnimation.getValue();
        float enableAnim = entry.enableAnimation.getValue();
        float totalHeight = calculateModuleHeight(module, expandAnim);
        float moduleX = innerX + 5;
        float moduleWidth = innerWidth - 10;
        
        ColorRGBA disabledColor = new ColorRGBA(80, 80, 80, (int)(64 * alpha));
        ColorRGBA enabledColor = theme.getColor().withAlpha((int)(64 * alpha));
        ColorRGBA moduleBg = disabledColor.mix(enabledColor, enableAnim);
        RenderUtils.drawRoundedRect(ctx.getMatrices(), moduleX, moduleY, moduleWidth, totalHeight, 
            BorderRadius.all(4), moduleBg);
        
        String name = module.getName();
        if (bindingModule == module) {
            name = name + "...";
        }
        float maxNameWidth = moduleWidth - 44;
        float nameY = moduleY + (19.25f - 8) / 2;
        MsdfRenderer.renderText(Fonts.getGuiFont().getFont(8).getFont(), name, 8f,
            new ColorRGBA(255, 255, 255, (int)(255 * alpha)).getRGB(), 
            ctx.getMatrices().peek().getPositionMatrix(), 
            moduleX + 6, nameY, 0, true, 0.75f, 1.0f, maxNameWidth);
        
        float rightOffset = 6;
        if (!module.getSettings().isEmpty()) {
            entry.arrowAnimation.update(module.isExpanded());
            
            entry.closedArrowAlpha.update(!module.isExpanded());
            entry.openedArrowAlpha.update(module.isExpanded());
            
            float arrowAnim = entry.arrowAnimation.getValue();
            float closedAlpha = entry.closedArrowAlpha.getValue();
            float openedAlpha = entry.openedArrowAlpha.getValue();
            
            float arrowBoxSize = 12;
            float arrowBoxX = moduleX + moduleWidth - arrowBoxSize - 4;
            float arrowBoxY = moduleY + 3;
            
            float maxAlpha = Math.max(closedAlpha, openedAlpha);
            if (maxAlpha > 0.01f) {
                RenderUtils.drawBlur(ctx.getMatrices(), arrowBoxX, arrowBoxY, arrowBoxSize, arrowBoxSize, 50, 
                    BorderRadius.all(3), new ColorRGBA(100, 100, 100, (int)(120 * alpha * maxAlpha)));
            }
            
            float centerX = arrowBoxX + arrowBoxSize / 2;
            float centerY = arrowBoxY + arrowBoxSize / 2;
            
            ctx.getMatrices().push();
            ctx.getMatrices().translate(centerX, centerY, 0);
            ctx.getMatrices().multiply(net.minecraft.util.math.RotationAxis.POSITIVE_Z.rotationDegrees(45));
            
            if (closedAlpha > 0.01f) {
                ctx.drawText(Fonts.getGuiFont().getFont(6), "<", -3.5f, -3f, 
                    new ColorRGBA(255, 255, 255, (int)(255 * alpha * closedAlpha)));
                ctx.drawText(Fonts.getGuiFont().getFont(6), ">", 1f, -3f, 
                    new ColorRGBA(255, 255, 255, (int)(255 * alpha * closedAlpha)));
            }
            
            if (openedAlpha > 0.01f) {
                ctx.drawText(Fonts.getGuiFont().getFont(6), ">", -3.5f, -3f, 
                    new ColorRGBA(255, 255, 255, (int)(255 * alpha * openedAlpha)));
                ctx.drawText(Fonts.getGuiFont().getFont(6), "<", 1f, -3f, 
                    new ColorRGBA(255, 255, 255, (int)(255 * alpha * openedAlpha)));
            }
            
            ctx.getMatrices().pop();
            
            rightOffset = 22;
        }
        
        String bindText = bindingModule == module ? "..." : (module.getKeyCode() != -1 ? Keyboard.getKeyName(module.getKeyCode()) : "...");
        float iconSize = 6;
        float bindTextWidth = Fonts.getGuiFont().getWidth(bindText, 6);
        float totalBindWidth = iconSize + 2 + bindTextWidth + 6;
        float bindWidth = Math.max(totalBindWidth, 18);
        float bindHeight = 12;
        float bindX = moduleX + moduleWidth - rightOffset - bindWidth + 2;
        float bindY = moduleY + 3;
        
        RenderUtils.drawBlur(ctx.getMatrices(), bindX, bindY, bindWidth, bindHeight, 50, BorderRadius.all(3), new ColorRGBA(100, 100, 100, (int)(120 * alpha)));
        
        float bindCenterY = bindY + (bindHeight - 5.5f) / 2;
        ctx.drawText(Fonts.ICONS.getFont(5.5f), "D", bindX + 3, bindCenterY, new ColorRGBA(255, 255, 255, (int)(255 * alpha)));
        
        float bindTextCenterY = bindY + (bindHeight - 5f) / 2;
        ctx.drawText(Fonts.getGuiFont().getFont(6), bindText, 
            bindX + iconSize + 5, bindTextCenterY, 
            new ColorRGBA(255, 255, 255, (int)(255 * alpha)));
        
        if (expandAnim > 0.01f && !module.getSettings().isEmpty()) {
            float settingY = moduleY + 18 - 2;
            boolean isFirst = true;
            for (Setting setting : module.getSettings()) {
                Animation visAnim = visibilityAnimations.computeIfAbsent(setting, s -> new Animation(200, Easing.CUBIC_OUT));
                visAnim.update(setting.isVisible());
                float visValue = visAnim.getValue();
                
                if (visValue < 0.01f) continue;
                settingY = renderSetting(ctx, setting, mouseX, mouseY, settingY, alpha, theme, expandAnim, moduleX, moduleWidth, module.isEnabled(), visValue, isFirst);
                isFirst = false;
            }
        }
        
    }
    
    private float renderSetting(CustomDrawContext ctx, Setting setting, int mouseX, int mouseY, 
                                float settingY, float alpha, Theme theme, float expandAlpha,
                                float moduleX, float moduleWidth, boolean moduleEnabled, float visibilityAnim, boolean isFirst) {
        float settingAlpha = alpha * expandAlpha * visibilityAnim;
        float leftPad = moduleX + 5;
        float rightPad = moduleX + moduleWidth - 5;
        float settingWidth = moduleWidth - 10;
        
        if (setting instanceof BooleanSetting bool) {
            float topPadding = isFirst ? 3 : 0;
            float height = (12 + topPadding) * visibilityAnim;
            String displayName = bool.getName();
            ctx.drawText(Fonts.getGuiFont().getFont(7), displayName, leftPad, settingY + 1.75f + topPadding, 
                new ColorRGBA(222, 222, 222, (int)(255 * settingAlpha)));
            
            float anim = bool.getAnimation().getValue();
            
            float boxSize = 10;
            float boxX = rightPad - boxSize + 3;
            float boxY = settingY + topPadding - 1;
            RenderUtils.drawBlur(ctx.getMatrices(), boxX, boxY, boxSize, boxSize, 50, 
                BorderRadius.all(2), new ColorRGBA(100, 100, 100, (int)(120 * settingAlpha)));
            
            if (anim > 0.01f) {
                float iconSize = 6.5f;
                float scaledSize = iconSize * anim;
                float iconX = boxX + (boxSize - scaledSize) / 2;
                float iconY = boxY + (boxSize - scaledSize) / 2;
                ColorRGBA colorGalochka = new ColorRGBA(80, 255, 80, (int)(255 * settingAlpha * anim));
                ctx.drawText(Fonts.ICONS.getFont(scaledSize), "S", iconX + 0.9f, iconY + 0.6f, colorGalochka);
            }
            
            if (anim < 0.99f) {
                float crossAnim = 1f - anim;
                float iconSize = 5.5f;
                float scaledSize = iconSize * crossAnim;
                float iconX = boxX + (boxSize - scaledSize) / 2;
                float iconY = boxY + (boxSize - scaledSize) / 2;
                ColorRGBA colorMark = new ColorRGBA(255, 80, 80, (int)(255 * settingAlpha * crossAnim));
                ctx.drawText(Fonts.ICONS.getFont(scaledSize), "M", iconX + 0.9f, iconY + 0.6f, colorMark);
            }
            
            return settingY + height;
        }
        
        if (setting instanceof NumberSetting number) {
            float height = 19 * visibilityAnim;
            String displayName = number.getName();
            
            int scale = Math.max(0, new BigDecimal(String.valueOf(number.getIncrement())).scale());
            BigDecimal bdDisplay = new BigDecimal(Float.toString(number.getCurrent()))
                    .setScale(scale, RoundingMode.HALF_UP)
                    .stripTrailingZeros();
            String valueStr = bdDisplay.toPlainString();
            
            ctx.drawText(Fonts.getGuiFont().getFont(6.5f), displayName, leftPad, settingY + 1.5f, 
                new ColorRGBA(222, 222, 222, (int)(255 * settingAlpha)));
            ctx.drawText(Fonts.getGuiFont().getFont(6.5f), valueStr, rightPad - Fonts.getGuiFont().getWidth(valueStr, 7), settingY + 1.5f, 
                new ColorRGBA(222, 222, 222, (int)(255 * settingAlpha)));
            
            float sliderY = settingY + 11 * visibilityAnim;
            float sliderWidth = settingWidth;
            float sliderHeight = 4;
            float progress = (number.getCurrent() - number.getMin()) / (number.getMax() - number.getMin());
            
            ColorRGBA sliderBg = moduleEnabled
                ? theme.getColor().withAlpha((int)(25 * settingAlpha))
                : new ColorRGBA(0, 0, 0, (int)(25 * settingAlpha));
            RenderUtils.drawRoundedRect(ctx.getMatrices(), leftPad, sliderY, sliderWidth, sliderHeight, 
                BorderRadius.all(1), sliderBg);
            
            if (progress > 0) {
                RenderUtils.drawRoundedRect(ctx.getMatrices(), leftPad, sliderY, sliderWidth * progress, sliderHeight, 
                    BorderRadius.all(1), 
                    theme.getColor().darker(0.75f).withAlpha((int)(255 * settingAlpha)), 
                    theme.getColor().darker(0.75f).withAlpha((int)(255 * settingAlpha)), 
                    theme.getColor().withAlpha((int)(255 * settingAlpha)), 
                    theme.getColor().withAlpha((int)(255 * settingAlpha)));
            }
            
            float circleSize = 7;
            float circleX = leftPad + MathHelper.clamp(sliderWidth * progress, 0, sliderWidth) - circleSize / 2;
            float circleY = sliderY - (circleSize - sliderHeight) / 2;
            RenderUtils.drawRoundedRect(ctx.getMatrices(), circleX, circleY, circleSize, circleSize, 
                BorderRadius.all(circleSize / 2), new ColorRGBA(255, 255, 255, (int)(255 * settingAlpha)));
            
            return settingY + height;
        }
        
        if (setting instanceof ModeSetting mode) {
            float rowHeight = 10;
            float boxHeight = Math.max(22, mode.getValues().size() * rowHeight + 8);
            float totalHeight = (12 + boxHeight + 5) * visibilityAnim;
            
            ctx.drawText(Fonts.getGuiFont().getFont(7), mode.getName(), leftPad, settingY + 3,
                new ColorRGBA(255, 255, 255, (int)(255 * settingAlpha)));
            
            float boxY = settingY + 12 * visibilityAnim;
            RenderUtils.drawRoundedRect(ctx.getMatrices(), leftPad - 2, boxY, settingWidth + 4, boxHeight * visibilityAnim, 
                BorderRadius.all(4), new ColorRGBA(30, 30, 30, (int)(180 * settingAlpha)));
            
            float optionY = boxY + 4 * visibilityAnim;
            for (ModeSetting.Value val : mode.getValues()) {
                boolean selected = val.isSelected();
                
                Animation anim = modeAnimations.computeIfAbsent(val, v -> new Animation(350, Easing.CUBIC_OUT));
                anim.update(selected);
                float animValue = anim.getValue();
                
                int textBrightness = (int)(150 + 105 * animValue);
                ColorRGBA textColor = new ColorRGBA(textBrightness, textBrightness, textBrightness, (int)(255 * settingAlpha));
                float textY = optionY + (rowHeight - 6) / 2;
                ctx.drawText(Fonts.getGuiFont().getFont(6), val.getName(), leftPad + 2, textY, textColor);
                
                if (animValue > 0.01f) {
                    float circleSize = 4.5f;
                    float circleX = rightPad - circleSize - 1.5f;
                    float circleY = textY + 0.3f;
                    RenderUtils.drawRoundedRect(ctx.getMatrices(), circleX, circleY, circleSize, circleSize,
                        BorderRadius.all(circleSize / 2), theme.getColor().withAlpha((int)(255 * settingAlpha * animValue)));
                }
                
                optionY += rowHeight * visibilityAnim;
            }
            return settingY + totalHeight;
        }
        
        if (setting instanceof MultiBooleanSetting multi) {
            float rowHeight = 10;
            float boxHeight = multi.getBooleanSettings().size() * rowHeight + 8;
            float totalHeight = (14 + boxHeight + 5) * visibilityAnim;
            
            int enabled = (int) multi.getBooleanSettings().stream().filter(MultiBooleanSetting.Value::isEnabled).count();
            String count = enabled + "/" + multi.getBooleanSettings().size();
            float nameWidth = Fonts.getGuiFont().getWidth(multi.getName(), 7);
            
            ctx.drawText(Fonts.getGuiFont().getFont(7), multi.getName(), leftPad, settingY + 3, 
                new ColorRGBA(255, 255, 255, (int)(255 * settingAlpha)));
            ctx.drawText(Fonts.getGuiFont().getFont(6), count, leftPad + nameWidth + 4, settingY + 4, 
                new ColorRGBA(120, 120, 120, (int)(255 * settingAlpha)));
            
            float boxY = settingY + 14 * visibilityAnim;
            RenderUtils.drawRoundedRect(ctx.getMatrices(), leftPad - 2, boxY, settingWidth + 4, boxHeight * visibilityAnim, 
                BorderRadius.all(4), new ColorRGBA(30, 30, 30, (int)(180 * settingAlpha)));
            
            float optionY = boxY + 4 * visibilityAnim;
            for (MultiBooleanSetting.Value val : multi.getBooleanSettings()) {
                boolean selected = val.isEnabled();
                
                Animation anim = multiBoolAnimations.computeIfAbsent(val, v -> new Animation(350, Easing.CUBIC_OUT));
                anim.update(selected);
                float animValue = anim.getValue();
                
                int textBrightness = (int)(150 + 105 * animValue);
                ColorRGBA textColor = new ColorRGBA(textBrightness, textBrightness, textBrightness, (int)(255 * settingAlpha));
                float textY = optionY + (rowHeight - 6) / 2;
                ctx.drawText(Fonts.getGuiFont().getFont(6), val.getName(), leftPad + 2, textY, textColor);
                
                if (animValue > 0.01f) {
                    float circleSize = 4.5f;
                    float circleX = rightPad - circleSize - 1.5f;
                    float circleY = textY + 0.3f;
                    RenderUtils.drawRoundedRect(ctx.getMatrices(), circleX, circleY, circleSize, circleSize,
                        BorderRadius.all(circleSize / 2), theme.getColor().withAlpha((int)(255 * settingAlpha * animValue)));
                }
                
                optionY += rowHeight * visibilityAnim;
            }
            return settingY + totalHeight;
        }
        
        if (setting instanceof KeySetting key) {
            float topPadding = isFirst ? 3 : 0;
            float height = (11 + topPadding) * visibilityAnim;
            ctx.drawText(Fonts.getGuiFont().getFont(6), key.getName(), leftPad, settingY + 1 + topPadding, 
                new ColorRGBA(255, 255, 255, (int)(255 * settingAlpha)));
            
            String keyName = bindingKeySetting == key ? "..." : Keyboard.getKeyName(key.getKeyCode());
            ctx.drawText(Fonts.getGuiFont().getFont(6), keyName, rightPad - Fonts.getGuiFont().getWidth(keyName, 6), settingY + 1 + topPadding, 
                new ColorRGBA(255, 255, 255, (int)(255 * settingAlpha)));
            return settingY + height;
        }
        
        if (setting instanceof ColorSetting color) {
            float height = 11 * visibilityAnim;
            ctx.drawText(Fonts.getGuiFont().getFont(6), color.getName(), leftPad, settingY + 1, 
                new ColorRGBA(255, 255, 255, (int)(255 * settingAlpha)));
            
            RenderUtils.drawRoundedRect(ctx.getMatrices(), rightPad - 14, settingY, 12, 8, 
                BorderRadius.all(2), color.getColor().withAlpha((int)(255 * settingAlpha)));
            return settingY + height;
        }
        
        return settingY + 11 * visibilityAnim;
    }

    
    private float calculateSettingsHeight(Module module) {
        float h = 0;
        for (Setting setting : module.getSettings()) {
            Animation visAnim = visibilityAnimations.get(setting);
            float visValue = visAnim != null ? visAnim.getValue() : (setting.isVisible() ? 1f : 0f);
            if (visValue < 0.01f) continue;
            
            if (setting instanceof BooleanSetting) {
                h += 12 * visValue;
            } else if (setting instanceof NumberSetting) {
                h += 19 * visValue;
            } else if (setting instanceof ModeSetting mode) {
                float rowHeight = 10;
                float boxHeight = Math.max(22, mode.getValues().size() * rowHeight + 8);
                h += (12 + boxHeight + 5) * visValue;
            } else if (setting instanceof MultiBooleanSetting multi) {
                float rowHeight = 10;
                float boxHeight = multi.getBooleanSettings().size() * rowHeight + 8;
                h += (14 + boxHeight + 5) * visValue;
            } else {
                h += 11 * visValue;
            }
        }
        return h + 2;
    }
    
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (!MathUtil.isHovered(mouseX, mouseY, x, y, width, panelHeight)) {
            return false;
        }
        
        for (ModuleEntry entry : modules) {
            if (!DropDownScreen.searchText.isEmpty()) {
                if (!entry.module.getName().toLowerCase().contains(DropDownScreen.searchText.toLowerCase())) continue;
            }
            
            if (MathUtil.isHovered(mouseX, mouseY, entry.moduleX, entry.y, entry.moduleWidth, 18)) {
                if (button == 0) { entry.module.toggle(); return true; }
                if (button == 1 && !entry.module.getSettings().isEmpty()) { entry.module.setExpanded(!entry.module.isExpanded()); return true; }
                if (button == 2) { bindingModule = entry.module; return true; }
            }
            
            if (entry.module.isExpanded()) {
                float settingY = entry.y + 16;
                for (Setting setting : entry.module.getSettings()) {
                    if (!setting.isVisible()) continue;
                    float leftPad = entry.moduleX + 5;
                    float rightPad = entry.moduleX + entry.moduleWidth - 5;
                    float settingWidth = entry.moduleWidth - 10;
                    
                    if (setting instanceof BooleanSetting bool) {
                        if (MathUtil.isHovered(mouseX, mouseY, leftPad, settingY - 1, settingWidth, 13)) {
                            bool.setEnabled(!bool.isEnabled()); return true;
                        }
                        settingY += 12;
                    } else if (setting instanceof NumberSetting number) {
                        if (MathUtil.isHovered(mouseX, mouseY, leftPad - 3, settingY - 1, settingWidth + 6, 17)) {
                            draggingSlider = number; 
                            updateSliderWithBounds(mouseX, number, leftPad, settingWidth); 
                            return true;
                        }
                        settingY += 16;
                    } else if (setting instanceof ModeSetting mode) {
                        float boxY = settingY + 12;
                        float rowHeight = 10;
                        float boxHeight = Math.max(22, mode.getValues().size() * rowHeight + 8);
                        float optionY = boxY + 4;
                        for (ModeSetting.Value val : mode.getValues()) {
                            if (MathUtil.isHovered(mouseX, mouseY, leftPad - 2, optionY, settingWidth + 4, rowHeight)) {
                                val.select(); return true;
                            }
                            optionY += rowHeight;
                        }
                        settingY = boxY + boxHeight + 5;
                    } else if (setting instanceof MultiBooleanSetting multi) {
                        float boxY = settingY + 14;
                        float rowHeight = 10;
                        float boxHeight = multi.getBooleanSettings().size() * rowHeight + 8;
                        float optionY = boxY + 4;
                        for (MultiBooleanSetting.Value val : multi.getBooleanSettings()) {
                            if (MathUtil.isHovered(mouseX, mouseY, leftPad - 2, optionY, settingWidth + 4, rowHeight)) {
                                if (button == 0) val.toggle();
                                if (button == 2) bindingMultiValue = val;
                                return true;
                            }
                            optionY += rowHeight;
                        }
                        settingY = boxY + boxHeight + 5;
                    } else if (setting instanceof KeySetting key) {
                        if (MathUtil.isHovered(mouseX, mouseY, leftPad, settingY, settingWidth, 11)) {
                            bindingKeySetting = key; return true;
                        }
                        settingY += 11;
                    } else {
                        settingY += 11;
                    }
                }
            }
        }
        return false;
    }
    
    public void mouseReleased(double mouseX, double mouseY, int button) {
        dragging = false;
        draggingSlider = null;
    }
    
    public boolean mouseScrolled(double mouseX, double mouseY, double delta) {
        if (MathUtil.isHovered(mouseX, mouseY, x, y, width, panelHeight)) {
            needToScroll += (float)(delta * 15);
            needToScroll = MathHelper.clamp(needToScroll, Math.min(-maxScroll, 0), 0);
            return true;
        }
        return false;
    }
    
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (bindingModule != null) {
            if (keyCode == GLFW.GLFW_KEY_ESCAPE || keyCode == GLFW.GLFW_KEY_DELETE) {
                bindingModule.setKeyCode(-1);
            } else {
                bindingModule.setKeyCode(keyCode);
            }
            bindingModule = null;
            return true;
        }
        
        if (bindingKeySetting != null) {
            if (keyCode == GLFW.GLFW_KEY_ESCAPE || keyCode == GLFW.GLFW_KEY_DELETE) {
                bindingKeySetting.setKeyCode(-1);
            } else {
                bindingKeySetting.setKeyCode(keyCode);
            }
            bindingKeySetting = null;
            return true;
        }
        
        if (bindingMultiValue != null) {
            if (keyCode == GLFW.GLFW_KEY_ESCAPE || keyCode == GLFW.GLFW_KEY_DELETE) {
                bindingMultiValue.setKeyCode(-1);
            } else {
                bindingMultiValue.setKeyCode(keyCode);
            }
            bindingMultiValue = null;
            return true;
        }
        
        return false;
    }
    
    private void updateSlider(double mouseX, NumberSetting number) {
        for (ModuleEntry entry : modules) {
            if (entry.module.isExpanded()) {
                float leftPad = entry.moduleX + 5;
                float sliderWidth = entry.moduleWidth - 10;
                updateSliderWithBounds(mouseX, number, leftPad, sliderWidth);
                break;
            }
        }
    }
    
    private void updateSliderWithBounds(double mouseX, NumberSetting number, float leftPad, float sliderWidth) {
        float progress = (float)((mouseX - leftPad) / sliderWidth);
        progress = MathHelper.clamp(progress, 0, 1);
        float value = number.getMin() + progress * (number.getMax() - number.getMin());
        
        BigDecimal bd = BigDecimal.valueOf(value);
        BigDecimal inc = BigDecimal.valueOf(number.getIncrement());
        BigDecimal divided = bd.divide(inc, 0, RoundingMode.HALF_UP);
        number.setCurrent(divided.multiply(inc).floatValue());
    }
    
    private static class ModuleEntry {
        final Module module;
        final Animation expandAnimation = new Animation(350, Easing.CUBIC_OUT);
        final Animation arrowAnimation = new Animation(350, Easing.CUBIC_OUT);
        final Animation closedArrowAlpha = new Animation(1, Easing.CUBIC_IN_OUT);
        final Animation openedArrowAlpha = new Animation(1, Easing.CUBIC_IN_OUT);
        final Animation enableAnimation = new Animation(350, Easing.CUBIC_OUT);
        float y;
        float height;
        float moduleX;
        float moduleWidth;
        
        ModuleEntry(Module module) {
            this.module = module;
        }
    }
}

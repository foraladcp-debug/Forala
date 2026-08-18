package tech.javelin.client.screens.dropdown;


public class ModuleObject {
    
    private final Module module;
    private final List<SettingObject> settingObjects = new ArrayList<>();
    private final Animation expandAnimation = new Animation(200, Easing.CUBIC_OUT);
    
    public float x, y, width, height;
    public boolean isBinding = false;
    
    public ModuleObject(Module module) {
        this.module = module;
        
        for (Setting setting : module.getSettings()) {
            if (setting instanceof BooleanSetting bool) {
                settingObjects.add(new BooleanObject(bool));
            } else if (setting instanceof NumberSetting number) {
                settingObjects.add(new SliderObject(number));
            } else if (setting instanceof ModeSetting mode) {
                settingObjects.add(new ModeObject(mode));
            } else if (setting instanceof KeySetting key) {
                settingObjects.add(new BindObject(key));
            } else if (setting instanceof ColorSetting color) {
                settingObjects.add(new ColorObject(color));
            } else if (setting instanceof MultiBooleanSetting multi) {
                settingObjects.add(new MultiObject(multi));
            }
        }
    }
    
    public Module getModule() {
        return module;
    }
    
    public List<SettingObject> getSettingObjects() {
        return settingObjects;
    }
    
    public Animation getExpandAnimation() {
        return expandAnimation;
    }
}

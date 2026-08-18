package tech.javelin.client.hud.elements.component;

import net.minecraft.text.Text;
import tech.javelin.client.modules.api.Module;

public interface INotifyComponent {
    void addTextNotification(String icon, Text text);
    void addTotemNotification(String playerName, boolean hasEnchantments);
    void addNotification(Module module, boolean enabled);
}

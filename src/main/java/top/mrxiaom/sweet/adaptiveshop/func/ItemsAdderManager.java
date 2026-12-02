package top.mrxiaom.sweet.adaptiveshop.func;

import dev.lone.itemsadder.api.Events.ItemsAdderLoadDataEvent;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import top.mrxiaom.pluginbase.func.AutoRegister;
import top.mrxiaom.sweet.adaptiveshop.SweetAdaptiveShop;

@AutoRegister(requirePlugins = "ItemsAdder")
public class ItemsAdderManager extends AbstractModule implements Listener {
    public ItemsAdderManager(SweetAdaptiveShop plugin) {
        super(plugin);
        registerEvents();
    }

    @EventHandler
    public void load(ItemsAdderLoadDataEvent e) {
        plugin.getScheduler().runTask(plugin::reloadPendingItemConfigs);
    }
}

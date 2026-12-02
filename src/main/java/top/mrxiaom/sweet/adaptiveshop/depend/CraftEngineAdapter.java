package top.mrxiaom.sweet.adaptiveshop.depend;

import net.momirealms.craftengine.bukkit.api.CraftEngineItems;
import net.momirealms.craftengine.bukkit.api.event.CraftEngineReloadEvent;
import net.momirealms.craftengine.bukkit.item.BukkitItemDefinition;
import net.momirealms.craftengine.bukkit.plugin.BukkitCraftEngine;
import net.momirealms.craftengine.core.util.Key;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import top.mrxiaom.pluginbase.func.AutoRegister;
import top.mrxiaom.pluginbase.utils.Pair;
import top.mrxiaom.pluginbase.utils.Util;
import top.mrxiaom.sweet.adaptiveshop.SweetAdaptiveShop;
import top.mrxiaom.sweet.adaptiveshop.api.ItemAdapter;
import top.mrxiaom.sweet.adaptiveshop.func.AbstractModule;

@AutoRegister(requirePlugins = "CraftEngine")
public class CraftEngineAdapter extends AbstractModule implements ItemAdapter, Listener {
    private boolean ready;

    public CraftEngineAdapter(SweetAdaptiveShop plugin) {
        super(plugin);
        if (Util.isPresent("net.momirealms.craftengine.bukkit.item.BukkitItemDefinition")) {
            ready = hasFinishedLoading();
            plugin.registerItemAdapter("CraftEngine", this);
            registerEvents();
            info("已挂钩 CraftEngine");
        } else {
            warn("CraftEngine 版本过低，请升级到 26.5 或以上");
        }
    }

    private static boolean hasFinishedLoading() {
        BukkitCraftEngine craftEngine = BukkitCraftEngine.instance();
        try {
            return craftEngine.isFullyLoaded();
        } catch (NoSuchMethodError ignored) {
            // Older supported CraftEngine versions expose isInitializing() instead.
            try {
                return !(boolean) craftEngine.getClass().getMethod("isInitializing").invoke(craftEngine);
            } catch (ReflectiveOperationException ignoredLegacy) {
                return false;
            }
        }
    }

    public boolean isReady() {
        return ready;
    }

    @EventHandler
    public void onCraftEngineReload(CraftEngineReloadEvent event) {
        ready = true;
        plugin.reloadPendingItemConfigs();
    }

    private static Key of(String id) {
        String[] strings = new String[]{"minecraft", id};
        int i = id.indexOf(':');
        if (i >= 0) {
            strings[1] = id.substring(i + 1);
            if (i >= 1) {
                strings[0] = id.substring(0, i);
            }
        }
        return new Key(strings[0], strings[1]);
    }

    @Override
    public @NotNull Pair<Object, ItemStack> parseItem(String str) throws IllegalStateException {
        if (str == null) throw new IllegalStateException("未配置 CE 物品");
        BukkitItemDefinition customItem = CraftEngineItems.byId(of(str));
        if (customItem == null) throw new IllegalStateException("找不到 CE 物品 " + str);
        return Pair.of(customItem.id(), customItem.buildBukkitItem());
    }

    @Override
    public boolean isTheSameId(@Nullable ItemStack item, @NotNull Object id) {
        if (item == null) return false;
        return id.equals(CraftEngineItems.getCustomItemId(item));
    }
}

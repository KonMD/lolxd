package pro.cyrent.load;

import pro.cyrent.anticheat.Anticheat;
import com.github.retrooper.packetevents.PacketEvents;
import io.github.retrooper.packetevents.factory.spigot.SpigotPacketEventsBuilder;
import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;

/**
 * @date 4/20/2024
 * @author Moose1301
 */
public class LoaderHook implements Hook{


    public void enablePlugin(JavaPlugin plugin) {

        PacketEvents.setAPI(SpigotPacketEventsBuilder.build(plugin));
        PacketEvents.getAPI().getSettings().reEncodeByDefault(false);
        PacketEvents.getAPI().load();

        Anticheat.INSTANCE.listenersToRegister(consumer -> consumer.forEach(listener ->
                Bukkit.getServer().getPluginManager().registerEvents(listener, plugin)));

        Anticheat.INSTANCE.enable(plugin);

        PacketEvents.getAPI().init();
    }

    public void disablePlugin(JavaPlugin plugin) {
        PacketEvents.getAPI().terminate();
        Anticheat.INSTANCE.disable(plugin);

    }
}

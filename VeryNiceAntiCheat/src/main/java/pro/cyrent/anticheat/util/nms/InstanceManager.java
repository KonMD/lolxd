package pro.cyrent.anticheat.util.nms;

import pro.cyrent.anticheat.Anticheat;
import pro.cyrent.anticheat.util.nms.instances.Instance1_8_R3;
import pro.cyrent.anticheat.util.nms.instances.ModernInstance;
import lombok.Getter;
import org.bukkit.Bukkit;

@Getter
public class InstanceManager {
    private Instance instance;
    public final String version = Bukkit.getServer().getClass().getPackage().getName()
            .replace(".", ",").split(",")[3];


    public void create() {
        if (version.equalsIgnoreCase("v1_8_R3")) {
            this.instance = new Instance1_8_R3();
            Anticheat.INSTANCE.serverVersion = 18;
        } else {
            this.instance = new ModernInstance();
            Anticheat.INSTANCE.serverVersion = determineServerVersion();
        }
    }

    private int determineServerVersion() {
        String bukkitVersion = Bukkit.getBukkitVersion();

        if (bukkitVersion == null) {
            return 121;
        }

        if (bukkitVersion.startsWith("1.21")) return 121;
        if (bukkitVersion.startsWith("1.20")) return 120;
        if (bukkitVersion.startsWith("1.19")) return 119;
        if (bukkitVersion.startsWith("1.18")) return 118;
        if (bukkitVersion.startsWith("1.17")) return 117;
        if (bukkitVersion.startsWith("1.16")) return 116;
        if (bukkitVersion.startsWith("1.15")) return 115;
        if (bukkitVersion.startsWith("1.14")) return 114;
        if (bukkitVersion.startsWith("1.13")) return 113;
        if (bukkitVersion.startsWith("1.12")) return 122;
        if (bukkitVersion.startsWith("1.8")) return 18;

        return 121;
    }
}
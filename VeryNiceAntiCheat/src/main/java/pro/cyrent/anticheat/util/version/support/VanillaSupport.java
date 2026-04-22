package pro.cyrent.anticheat.util.version.support;

import pro.cyrent.anticheat.Anticheat;
import pro.cyrent.anticheat.api.user.PlayerData;
import pro.cyrent.anticheat.util.version.IVersion;
import org.bukkit.Bukkit;

public class VanillaSupport implements IVersion {

    private int serverToProtocol;

    @Override
    public int getClientVersion(PlayerData user) {
        return this.serverToProtocol;
    }

    @Override
    public void onLoad() {
        Anticheat.INSTANCE.getPlugin().getLogger()
                .info("Didn't find any protocol support plugins, not hooking into anything.");

        this.serverToProtocol = this.serverToProtocol();
    }

    int serverToProtocol() {
        String bukkitVersion = Bukkit.getBukkitVersion();

        if (bukkitVersion == null) {
            return legacyServerToProtocol();
        }

        if (bukkitVersion.startsWith("1.21.8")) return 772;
        if (bukkitVersion.startsWith("1.21.7")) return 772;
        if (bukkitVersion.startsWith("1.21.6")) return 771;
        if (bukkitVersion.startsWith("1.21.5")) return 770;
        if (bukkitVersion.startsWith("1.21.4")) return 769;
        if (bukkitVersion.startsWith("1.21.3")) return 768;
        if (bukkitVersion.startsWith("1.21.2")) return 768;
        if (bukkitVersion.startsWith("1.21.1")) return 767;
        if (bukkitVersion.startsWith("1.21")) return 767;
        if (bukkitVersion.startsWith("1.20.6")) return 766;
        if (bukkitVersion.startsWith("1.20.5")) return 766;
        if (bukkitVersion.startsWith("1.20.4")) return 765;
        if (bukkitVersion.startsWith("1.20.3")) return 765;
        if (bukkitVersion.startsWith("1.20.2")) return 764;
        if (bukkitVersion.startsWith("1.20.1")) return 763;
        if (bukkitVersion.startsWith("1.20")) return 763;
        if (bukkitVersion.startsWith("1.19.4")) return 762;
        if (bukkitVersion.startsWith("1.19.3")) return 761;
        if (bukkitVersion.startsWith("1.19.2")) return 760;
        if (bukkitVersion.startsWith("1.19.1")) return 760;
        if (bukkitVersion.startsWith("1.19")) return 759;
        if (bukkitVersion.startsWith("1.18.2")) return 758;
        if (bukkitVersion.startsWith("1.18")) return 757;
        if (bukkitVersion.startsWith("1.17.1")) return 756;
        if (bukkitVersion.startsWith("1.17")) return 755;
        if (bukkitVersion.startsWith("1.16.5")) return 754;
        if (bukkitVersion.startsWith("1.16.4")) return 754;
        if (bukkitVersion.startsWith("1.16.3")) return 753;
        if (bukkitVersion.startsWith("1.16.2")) return 751;
        if (bukkitVersion.startsWith("1.16.1")) return 736;
        if (bukkitVersion.startsWith("1.16")) return 735;
        if (bukkitVersion.startsWith("1.15.2")) return 578;
        if (bukkitVersion.startsWith("1.15.1")) return 575;
        if (bukkitVersion.startsWith("1.15")) return 573;
        if (bukkitVersion.startsWith("1.14.4")) return 498;
        if (bukkitVersion.startsWith("1.14.3")) return 490;
        if (bukkitVersion.startsWith("1.14.2")) return 485;
        if (bukkitVersion.startsWith("1.14.1")) return 480;
        if (bukkitVersion.startsWith("1.14")) return 477;
        if (bukkitVersion.startsWith("1.13.2")) return 404;
        if (bukkitVersion.startsWith("1.13.1")) return 401;
        if (bukkitVersion.startsWith("1.13")) return 393;
        if (bukkitVersion.startsWith("1.12.2")) return 340;
        if (bukkitVersion.startsWith("1.12.1")) return 338;
        if (bukkitVersion.startsWith("1.12")) return 335;
        if (bukkitVersion.startsWith("1.11.1")) return 316;
        if (bukkitVersion.startsWith("1.11")) return 315;
        if (bukkitVersion.startsWith("1.10")) return 210;
        if (bukkitVersion.startsWith("1.9.4")) return 110;
        if (bukkitVersion.startsWith("1.9.3")) return 110;
        if (bukkitVersion.startsWith("1.9.2")) return 109;
        if (bukkitVersion.startsWith("1.9.1")) return 108;
        if (bukkitVersion.startsWith("1.9")) return 107;
        if (bukkitVersion.startsWith("1.8")) return 47;
        if (bukkitVersion.startsWith("1.7.10")) return 5;
        if (bukkitVersion.startsWith("1.7")) return 4;

        return legacyServerToProtocol();
    }

    private int legacyServerToProtocol() {
        switch (Anticheat.INSTANCE.getServerVersion()) {
            case 17:
                return 5;
            case 18:
                return 47;
            case 122:
                return 340;
            default:
                return -1;
        }
    }
}

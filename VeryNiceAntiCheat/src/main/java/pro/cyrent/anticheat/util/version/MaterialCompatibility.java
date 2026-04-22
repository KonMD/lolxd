package pro.cyrent.anticheat.util.version;

import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

public final class MaterialCompatibility {

    private MaterialCompatibility() {
    }

    public static boolean isAir(Material material) {
        return material == null || name(material).endsWith("AIR");
    }

    public static boolean isSword(ItemStack itemStack) {
        return itemStack != null && isSword(itemStack.getType());
    }

    public static boolean isSword(Material material) {
        String name = name(material);
        return name.endsWith("_SWORD") || name.equals("WOOD_SWORD") || name.equals("GOLD_SWORD");
    }

    public static boolean isSplashPotion(ItemStack itemStack) {
        if (itemStack == null || itemStack.getType() == null) {
            return false;
        }

        String name = name(itemStack.getType());
        return name.contains("SPLASH_POTION");
    }

    public static boolean isMilkBucket(Material material) {
        return matches(material, "MILK_BUCKET");
    }

    public static boolean isArrow(Material material) {
        return matches(material, "ARROW");
    }

    public static boolean isGoldenApple(Material material) {
        return matches(material, "GOLDEN_APPLE");
    }

    public static boolean isBow(Material material) {
        return matches(material, "BOW");
    }

    public static boolean isMovementExemptItem(Material material) {
        String name = name(material);
        return name.equals("LADDER")
                || name.equals("VINE")
                || isWeb(material)
                || name.contains("ICE")
                || isWater(material)
                || name.equals("WATER_BUCKET")
                || isLava(material)
                || name.equals("LAVA_BUCKET")
                || name.equals("SLIME_BLOCK");
    }

    public static boolean isWeb(Material material) {
        return matches(material, "WEB", "COBWEB");
    }

    public static boolean isWater(Material material) {
        return name(material).contains("WATER");
    }

    public static boolean isLava(Material material) {
        return name(material).contains("LAVA");
    }

    public static boolean isLiquid(Material material) {
        return isWater(material) || isLava(material) || matches(material, "BUBBLE_COLUMN");
    }

    public static boolean isSign(Material material) {
        return name(material).contains("SIGN");
    }

    public static boolean isPressurePlate(Material material) {
        String name = name(material);
        return name.contains("PRESSURE_PLATE") || name.endsWith("_PLATE") || name.contains("PLATE");
    }

    public static boolean isRail(Material material) {
        return name(material).contains("RAIL");
    }

    public static boolean isRedstoneWireLike(Material material) {
        String name = name(material);
        return name.equals("REDSTONE") || name.equals("REDSTONE_WIRE");
    }

    public static boolean isTorchLike(Material material) {
        String name = name(material);
        return name.contains("TORCH");
    }

    public static boolean isTripwireLike(Material material) {
        String name = name(material);
        return name.contains("TRIPWIRE") || name.equals("STRING");
    }

    public static boolean isSkull(Material material) {
        String name = name(material);
        return name.contains("SKULL") || name.contains("HEAD");
    }

    public static boolean isLegacyBed(Material material) {
        String name = name(material);
        return name.equals("BED") || name.equals("BED_BLOCK") || name.endsWith("_BED");
    }

    public static boolean matches(Material material, String... names) {
        String actual = name(material);
        for (String name : names) {
            if (actual.equals(name)) {
                return true;
            }
        }
        return false;
    }

    public static Material resolveMaterial(String... names) {
        for (String name : names) {
            Material material = Material.matchMaterial(name);
            if (material != null) {
                return material;
            }
        }

        return Material.AIR;
    }

    private static String name(Material material) {
        return material == null ? "" : material.name();
    }
}

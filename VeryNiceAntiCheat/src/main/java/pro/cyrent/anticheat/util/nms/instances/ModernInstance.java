package pro.cyrent.anticheat.util.nms.instances;

import com.github.retrooper.packetevents.PacketEvents;
import com.github.retrooper.packetevents.wrapper.PacketWrapper;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerKeepAlive;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerPing;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.potion.PotionEffect;
import org.bukkit.util.Vector;
import pro.cyrent.anticheat.api.user.PlayerData;
import pro.cyrent.anticheat.util.block.PreScannedBoxes;
import pro.cyrent.anticheat.util.block.box.BoundingBox;
import pro.cyrent.anticheat.util.enums.ServerProperty;
import pro.cyrent.anticheat.util.location.FlyingLocation;
import pro.cyrent.anticheat.util.nms.Instance;
import pro.cyrent.anticheat.util.version.MaterialCompatibility;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ModernInstance extends Instance {

    @Override
    public void sendStopBlockingPacket(Player player) {
    }

    @Override
    public boolean isBlockingAnimation(Player player) {
        return player != null && player.isBlocking();
    }

    @Override
    public Material getType(World world, double x, double y, double z) {
        if (world == null) {
            return Material.AIR;
        }

        int blockX = floor(x);
        int blockY = floor(y);
        int blockZ = floor(z);

        if (!world.isChunkLoaded(blockX >> 4, blockZ >> 4)) {
            return Material.AIR;
        }

        return world.getBlockAt(blockX, blockY, blockZ).getType();
    }

    @Override
    public List<PotionEffect> potionEffectList(PlayerData user) {
        if (user == null || user.getPlayer() == null) {
            return Collections.emptyList();
        }

        return new ArrayList<>(user.getPlayer().getActivePotionEffects());
    }

    @Override
    public List<PreScannedBoxes> getCollidingBoxes(World world, pro.cyrent.anticheat.util.nms.BoundingBox box, PlayerData user) {
        return collectBlockBoxes(world, box);
    }

    @Override
    public List<PreScannedBoxes> getBlockBox(World world, FlyingLocation flyingLocation, PlayerData user) {
        if (world == null || flyingLocation == null) {
            return Collections.emptyList();
        }

        pro.cyrent.anticheat.util.nms.BoundingBox box = new pro.cyrent.anticheat.util.nms.BoundingBox(
                flyingLocation.getPosX(),
                flyingLocation.getPosY(),
                flyingLocation.getPosZ(),
                flyingLocation.getPosX(),
                flyingLocation.getPosY(),
                flyingLocation.getPosZ()
        ).grow(1.0, 1.0, 1.0);

        return collectBlockBoxes(world, box);
    }

    @Override
    public void sendBlockUpdate(PlayerData user, double x, double y, double z) {
        if (user == null || user.getPlayer() == null || user.getPlayer().getWorld() == null) {
            return;
        }

        Location location = new Location(user.getPlayer().getWorld(), x, y, z);
        Block block = user.getPlayer().getWorld().getBlockAt(location);
        user.getPlayer().sendBlockChange(location, block.getType(), block.getData());
    }

    @Override
    public Entity[] getEntities(World world, int x, int z) {
        if (world == null || !world.isChunkLoaded(x >> 4, z >> 4)) {
            return null;
        }

        return world.getChunkAt(x >> 4, z >> 4).getEntities();
    }

    @Override
    public void sendActionBar(Player player, String message) {
        if (player == null) {
            return;
        }

        player.sendMessage(message);
    }

    @Override
    public Object createTransaction(short id) {
        return new WrapperPlayServerPing(id);
    }

    @Override
    public Object createKeepAlive(long id) {
        return new WrapperPlayServerKeepAlive(id);
    }

    @Override
    public void teleport(PlayerData user, Location location) {
        if (user != null && user.getPlayer() != null && location != null) {
            user.getPlayer().teleport(location);
        }
    }

    @Override
    public BoundingBox getEntityBoundingBox(Entity entity) {
        BoundingBox reflected = tryGetReflectiveBoundingBox(entity);
        if (reflected != null) {
            return reflected;
        }

        if (entity == null || entity.getLocation() == null) {
            return new BoundingBox(0, 0, 0, 0, 0, 0);
        }

        Location location = entity.getLocation();
        double width = 0.4D;
        double height = entity instanceof Player ? 1.8D : 1.0D;
        return new BoundingBox(
                location.getX() - width,
                location.getY(),
                location.getZ() - width,
                location.getX() + width,
                location.getY() + height,
                location.getZ() + width
        );
    }

    @Override
    public boolean getEntityBoundingBoxGround(Entity entity) {
        return entity != null && entity.isOnGround();
    }

    @Override
    public float getSlipperiness(PlayerData playerData, Location location) {
        if (location == null || location.getWorld() == null) {
            return 0.6F;
        }

        Material material = location.getWorld().getBlockAt(
                location.getBlockX(),
                Math.max(0, location.getBlockY() - 1),
                location.getBlockZ()
        ).getType();

        if (material == null) {
            return 0.6F;
        }

        String name = material.name();
        if (name.contains("ICE")) {
            return 0.98F;
        }
        if (name.contains("SLIME")) {
            return 0.8F;
        }
        if (name.contains("HONEY")) {
            return 0.4F;
        }

        return 0.6F;
    }

    @Override
    public void checkEntities(PlayerData playerData) {
    }

    @Override
    public double getAttributeMovementSpeed(PlayerData data) {
        if (data == null || data.getPlayer() == null) {
            return 0.1D;
        }

        return data.getPlayer().getWalkSpeed() / 2.0F;
    }

    @Override
    public double getBaseSpeed(PlayerData user) {
        return getAttributeMovementSpeed(user);
    }

    @Override
    public void sendVelocityPacket(PlayerData user, double x, double y, double z, double percent) {
        if (user != null && user.getPlayer() != null) {
            user.getPlayer().setVelocity(new Vector(x * percent, y * percent, z * percent));
        }
    }

    @Override
    public void crashClient(PlayerData user, CrashTypes crashType) {
    }

    @Override
    public void setNMSYaw(Player player, float yaw) {
        if (player == null) {
            return;
        }

        Location location = player.getLocation();
        location.setYaw(yaw);
        player.teleport(location);
    }

    @Override
    public Object createTransactionPacket(short action) {
        return new WrapperPlayServerPing(action);
    }

    @Override
    public void dropFPS(PlayerData user) {
    }

    @Override
    public void showDemo(PlayerData user) {
    }

    @Override
    public void potionCrash(PlayerData user) {
    }

    @Override
    public boolean isDead(Player player) {
        return player == null || player.isDead();
    }

    @Override
    public void disconnect(PlayerData user) {
        if (user != null && user.getPlayer() != null) {
            user.getPlayer().kickPlayer("Disconnected");
        }
    }

    @Override
    public void sendPacket(Object packet, PlayerData data) {
        if (packet instanceof PacketWrapper<?> && data != null && data.getPlayer() != null) {
            PacketEvents.getAPI().getPlayerManager().sendPacket(data.getPlayer(), (PacketWrapper<?>) packet);
        }
    }

    @Override
    public boolean checkMovement(PlayerData data) {
        return false;
    }

    @Override
    public ItemStack getItemInHand(PlayerData user) {
        if (user == null || user.getPlayer() == null || user.getPlayer().getInventory() == null) {
            return null;
        }

        PlayerInventory inventory = user.getPlayer().getInventory();

        try {
            Method getItemInMainHand = inventory.getClass().getMethod("getItemInMainHand");
            return (ItemStack) getItemInMainHand.invoke(inventory);
        } catch (Exception ignored) {
            return inventory.getItemInHand();
        }
    }

    @Override
    public double getMotionYEntity(PlayerData user) {
        if (user == null || user.getPlayer() == null) {
            return 0.0D;
        }

        Vector velocity = user.getPlayer().getVelocity();
        return velocity == null ? 0.0D : velocity.getY();
    }

    @Override
    public int getNMSPing(PlayerData user) {
        if (user == null || user.getPlayer() == null) {
            return 0;
        }

        try {
            Method getPing = user.getPlayer().getClass().getMethod("getPing");
            Object result = getPing.invoke(user.getPlayer());
            if (result instanceof Number) {
                return ((Number) result).intValue();
            }
        } catch (Exception ignored) {
        }

        try {
            Object spigot = user.getPlayer().spigot();
            Method getPing = spigot.getClass().getMethod("getPing");
            Object result = getPing.invoke(spigot);
            if (result instanceof Number) {
                return ((Number) result).intValue();
            }
        } catch (Exception ignored) {
        }

        return 0;
    }

    @Override
    public void hidePlayerFromTab(Player player) {
    }

    @Override
    public void showPlayerInTab(Player player) {
    }

    @Override
    public void setServerProperty(ServerProperty property, Object value) {
    }

    @Override
    public void savePropertiesFile() {
    }

    @Override
    public int getNetworkThreshold(String license) {
        File serverProperties = new File("server.properties");

        if (!serverProperties.exists()) {
            return 0;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(serverProperties))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.startsWith("network-compression-threshold=")) {
                    return Integer.parseInt(line.substring(line.indexOf('=') + 1).trim());
                }
            }
        } catch (Exception ignored) {
        }

        return 0;
    }

    private List<PreScannedBoxes> collectBlockBoxes(World world, pro.cyrent.anticheat.util.nms.BoundingBox scanBox) {
        if (world == null || scanBox == null) {
            return Collections.emptyList();
        }

        List<PreScannedBoxes> boxes = new ArrayList<>();
        int minX = floor(scanBox.getMinX());
        int maxX = floor(scanBox.getMaxX() + 1.0D);
        int minY = floor(scanBox.getMinY());
        int maxY = floor(scanBox.getMaxY() + 1.0D);
        int minZ = floor(scanBox.getMinZ());
        int maxZ = floor(scanBox.getMaxZ() + 1.0D);

        for (int x = minX; x < maxX; x++) {
            for (int y = minY; y < maxY; y++) {
                for (int z = minZ; z < maxZ; z++) {
                    if (!world.isChunkLoaded(x >> 4, z >> 4)) {
                        continue;
                    }

                    Block block = world.getBlockAt(x, y, z);
                    Material material = block.getType();

                    if (MaterialCompatibility.isAir(material)) {
                        continue;
                    }

                    pro.cyrent.anticheat.util.nms.BoundingBox blockBox = tryGetReflectiveBlockBoundingBox(block);
                    if (blockBox == null) {
                        blockBox = new pro.cyrent.anticheat.util.nms.BoundingBox(x, y, z, x + 1.0D, y + 1.0D, z + 1.0D);
                    }

                    boxes.add(new PreScannedBoxes(blockBox, material, null));
                }
            }
        }

        return boxes;
    }

    private pro.cyrent.anticheat.util.nms.BoundingBox tryGetReflectiveBlockBoundingBox(Block block) {
        try {
            Method method = block.getClass().getMethod("getBoundingBox");
            Object box = method.invoke(block);
            return readModernNmsBoundingBox(box);
        } catch (Exception ignored) {
            return null;
        }
    }

    private BoundingBox tryGetReflectiveBoundingBox(Entity entity) {
        if (entity == null) {
            return null;
        }

        try {
            Method method = entity.getClass().getMethod("getBoundingBox");
            Object box = method.invoke(entity);
            return readModernEntityBoundingBox(box);
        } catch (Exception ignored) {
            return null;
        }
    }

    private pro.cyrent.anticheat.util.nms.BoundingBox readModernNmsBoundingBox(Object box) {
        if (box == null) {
            return null;
        }

        try {
            Class<?> type = box.getClass();
            double minX = ((Number) type.getMethod("getMinX").invoke(box)).doubleValue();
            double minY = ((Number) type.getMethod("getMinY").invoke(box)).doubleValue();
            double minZ = ((Number) type.getMethod("getMinZ").invoke(box)).doubleValue();
            double maxX = ((Number) type.getMethod("getMaxX").invoke(box)).doubleValue();
            double maxY = ((Number) type.getMethod("getMaxY").invoke(box)).doubleValue();
            double maxZ = ((Number) type.getMethod("getMaxZ").invoke(box)).doubleValue();
            return new pro.cyrent.anticheat.util.nms.BoundingBox(minX, minY, minZ, maxX, maxY, maxZ);
        } catch (Exception ignored) {
            return null;
        }
    }

    private BoundingBox readModernEntityBoundingBox(Object box) {
        if (box == null) {
            return null;
        }

        try {
            Class<?> type = box.getClass();
            double minX = ((Number) type.getMethod("getMinX").invoke(box)).doubleValue();
            double minY = ((Number) type.getMethod("getMinY").invoke(box)).doubleValue();
            double minZ = ((Number) type.getMethod("getMinZ").invoke(box)).doubleValue();
            double maxX = ((Number) type.getMethod("getMaxX").invoke(box)).doubleValue();
            double maxY = ((Number) type.getMethod("getMaxY").invoke(box)).doubleValue();
            double maxZ = ((Number) type.getMethod("getMaxZ").invoke(box)).doubleValue();
            return new BoundingBox(minX, minY, minZ, maxX, maxY, maxZ);
        } catch (Exception ignored) {
            return null;
        }
    }

    private int floor(double value) {
        return (int) Math.floor(value);
    }
}

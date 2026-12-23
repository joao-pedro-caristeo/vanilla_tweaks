package com.vanillatweaks.mount;

import com.vanillatweaks.config.ServerConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.animal.happyghast.HappyGhast;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.UUID;

public final class HappyGhastHandler {
    private static final String OWNER_TAG_PREFIX = "vanillatweaks.happy_ghast.owner.";
    private static final String HORN_TARGET = "vanillatweaks_happy_ghast";
    private static final String HORN_OWNER = "vanillatweaks_happy_ghast_owner";
    private static final AttributeModifier SPEED_BONUS = new AttributeModifier(
            Identifier.fromNamespaceAndPath("vanillatweaks", "happy_ghast_speed"),
            1.0, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);

    private HappyGhastHandler() {}

    public static boolean canBind() {
        return ServerConfig.MOUNT_IMPROVEMENTS.get() && ServerConfig.HAPPY_GHAST_HORN.get();
    }

    public static void bind(ServerPlayer player, HappyGhast ghast, ItemStack horn) {
        if (ghast.isBaby() || !ghast.isWearingBodyArmor()) {
            message(player, "needs_harness");
            return;
        }
        String ownerTag = OWNER_TAG_PREFIX + player.getUUID();
        if (ghast.entityTags().stream().anyMatch(tag -> tag.startsWith(OWNER_TAG_PREFIX) && !tag.equals(ownerTag))) {
            message(player, "owned");
            return;
        }
        CustomData existing = horn.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY);
        var existingTag = existing.copyTag();
        if (ghast.entityTags().contains(ownerTag)
                && ghast.getStringUUID().equals(existingTag.getStringOr(HORN_TARGET, ""))
                && player.getStringUUID().equals(existingTag.getStringOr(HORN_OWNER, ""))) {
            ghast.removeTag(ownerTag);
            CustomData.update(DataComponents.CUSTOM_DATA, horn, tag -> {
                tag.remove(HORN_TARGET);
                tag.remove(HORN_OWNER);
            });
            message(player, "unbound");
            return;
        }
        if (!ghast.entityTags().contains(ownerTag) && !ghast.addTag(ownerTag)) {
            message(player, "binding_failed");
            return;
        }
        CustomData.update(DataComponents.CUSTOM_DATA, horn, tag -> {
            tag.putString(HORN_TARGET, ghast.getStringUUID());
            tag.putString(HORN_OWNER, player.getStringUUID());
        });
        message(player, "bound");
    }

    public static void call(ServerPlayer player, ItemStack horn) {
        if (!canBind() || player.isSpectator()) return;
        CustomData data = horn.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY);
        var tag = data.copyTag();
        String target = tag.getStringOr(HORN_TARGET, "");
        if (target.isEmpty()) return;
        if (!player.getStringUUID().equals(tag.getStringOr(HORN_OWNER, ""))) {
            message(player, "owned");
            return;
        }
        UUID uuid;
        try {
            uuid = UUID.fromString(target);
        } catch (IllegalArgumentException invalidUuid) {
            message(player, "unavailable");
            return;
        }
        ServerLevel level = (ServerLevel) player.level();
        if (!(level.getEntity(uuid) instanceof HappyGhast ghast) || !ghast.isAlive()
                || !ghast.entityTags().contains(OWNER_TAG_PREFIX + player.getUUID())
                || ghast.isBaby() || !ghast.isWearingBodyArmor()) {
            message(player, "unavailable");
            return;
        }
        if (ghast.isVehicle() || ghast.isPassenger() || ghast.isLeashed() || ghast.isLeashHolder()
                || hasPlayerOnTop(level, ghast)) {
            message(player, "busy");
            return;
        }
        Vec3 destination = findDestination(level, player, ghast);
        if (destination == null) {
            message(player, "no_space");
            return;
        }
        ghast.teleportTo(destination.x, destination.y, destination.z);
        ghast.setDeltaMovement(Vec3.ZERO);
        ghast.getNavigation().stop();
        ghast.getBrain().eraseMemory(MemoryModuleType.WALK_TARGET);
        ghast.getBrain().eraseMemory(MemoryModuleType.LOOK_TARGET);
        message(player, "called");
    }

    private static boolean hasPlayerOnTop(ServerLevel level, HappyGhast ghast) {
        AABB bounds = ghast.getBoundingBox();
        AABB above = new AABB(bounds.minX - 1, bounds.maxY - 0.001, bounds.minZ - 1,
                bounds.maxX + 1, bounds.maxY + bounds.getYsize() / 2, bounds.maxZ + 1);
        return !level.getEntitiesOfClass(Player.class, above, player -> !player.isSpectator()).isEmpty();
    }

    private static Vec3 findDestination(ServerLevel level, ServerPlayer player, HappyGhast ghast) {
        // The whole ghast must fit in already-loaded, empty space away from the player.
        for (int height : new int[]{1, 5, 9, 13}) {
            for (int radius : new int[]{6, 10, 14}) {
                for (int direction = 0; direction < 8; direction++) {
                    double angle = Math.toRadians(player.getYRot() + 45 * direction);
                    Vec3 destination = player.position().add(-Math.sin(angle) * radius, height,
                            Math.cos(angle) * radius);
                    AABB box = ghast.getBoundingBox().move(destination.subtract(ghast.position()));
                    if (box.minY < level.getMinY() || box.maxY >= level.getMaxY()
                            || !level.getWorldBorder().isWithinBounds(box)
                            || !level.isLoaded(BlockPos.containing(box.minX, box.minY, box.minZ))
                            || !level.isLoaded(BlockPos.containing(box.maxX, box.minY, box.maxZ))
                            || !level.isLoaded(BlockPos.containing(box.minX, box.minY, box.maxZ))
                            || !level.isLoaded(BlockPos.containing(box.maxX, box.minY, box.minZ))) continue;
                    if (level.noCollision(ghast, box) && !level.containsAnyLiquid(box)) return destination;
                }
            }
        }
        return null;
    }

    public static void updateSpeed(HappyGhast ghast) {
        boolean faster = !ghast.isBaby() && ServerConfig.MOUNT_IMPROVEMENTS.get()
                && ServerConfig.HAPPY_GHAST_SPEED.get();
        updateSpeedAttribute(ghast.getAttribute(Attributes.FLYING_SPEED), faster);
        updateSpeedAttribute(ghast.getAttribute(Attributes.MOVEMENT_SPEED), faster);
    }

    private static void updateSpeedAttribute(AttributeInstance attribute, boolean faster) {
        if (attribute == null) return;
        boolean applied = attribute.hasModifier(SPEED_BONUS.id());
        if (faster && !applied) attribute.addTransientModifier(SPEED_BONUS);
        else if (!faster && applied) attribute.removeModifier(SPEED_BONUS.id());
    }

    private static void message(ServerPlayer player, String key) {
        player.sendOverlayMessage(Component.translatable("message.vanillatweaks.happy_ghast." + key));
    }
}

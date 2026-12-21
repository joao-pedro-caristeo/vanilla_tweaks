package com.vanillatweaks.evolution;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;


import net.minecraft.commands.arguments.DoubleArgument;
import com.vanillatweaks.VanillaTweaks;
import com.vanillatweaks.config.ServerConfig;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;



import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

@EventBusSubscriber(modid = VanillaTweaks.MOD_ID)
public final class EvolutionCommands {
    @SubscribeEvent
    public static void register(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("vanillatweaks")
                .requires(Commands.hasPermission(net.minecraft.commands.CommandPermissionLevels.LEVEL_GAMEMASTERS))
                .then(Commands.literal("evolution")
                        .then(Commands.literal("status").executes(context -> status(context.getSource())))
                        .then(Commands.literal("set")
                                .then(Commands.argument("percent", DoubleArgument.doubleArg(0.0, 100.0))
                                        .executes(context -> set(context.getSource(), DoubleArgument.getDouble(context, "percent")))))
                        .then(Commands.literal("add")
                                .then(Commands.argument("percent", DoubleArgument.doubleArg(-100.0, 100.0))
                                        .executes(context -> add(context.getSource(), DoubleArgument.getDouble(context, "percent")))))
                        .then(Commands.literal("reset").executes(context -> reset(context.getSource())))
                        .then(Commands.literal("debug").executes(context -> debug(context.getSource())))));
    }

    private static int status(CommandSourceStack source) {
        EvolutionProgression.Snapshot snapshot = EvolutionProgression.snapshot(source.getServer());
        WorldProgressionData data = WorldProgressionData.get(source.getServer());
        line(source, "==========[ Vanilla Tweaks: World Evolution ]==========", ChatFormatting.GOLD, true);
        line(source, "Dias do mundo: " + snapshot.worldDays(), ChatFormatting.GRAY, false);
        line(source, "Tempo: " + percent(snapshot.time()) + " | Dimensões: " + percent(snapshot.dimensions()), ChatFormatting.AQUA, false);
        line(source, "Bosses: " + percent(snapshot.bosses()) + " | Marcos: " + percent(snapshot.landmarks()), ChatFormatting.LIGHT_PURPLE, false);
        line(source, "Registrados: " + (data.milestones().isEmpty() ? "nenhum" : data.milestones().stream()
                .map(value -> value.name().toLowerCase(Locale.ROOT)).sorted().collect(Collectors.joining(", "))), ChatFormatting.DARK_GRAY, false);
        line(source, "Progressão global: " + percent(snapshot.total()), ChatFormatting.RED, true);
        line(source, "--- Bônus globais (antes da dificuldade local) ---", ChatFormatting.DARK_GRAY, false);
        line(source, "Vida " + percent(snapshot.total() * ServerConfig.EVOLUTION_MAX_HEALTH.get())
                + " | Dano " + percent(snapshot.total() * ServerConfig.EVOLUTION_ATTACK_DAMAGE.get())
                + " | Velocidade " + percent(snapshot.total() * ServerConfig.EVOLUTION_MOVEMENT_SPEED.get()), ChatFormatting.GREEN, false);
        line(source, "Knockback Res. " + percent(snapshot.total() * ServerConfig.EVOLUTION_KNOCKBACK_RESISTANCE.get())
                + " | Alcance " + percent(snapshot.total() * ServerConfig.EVOLUTION_FOLLOW_RANGE.get()), ChatFormatting.GREEN, false);
        line(source, "Armadura " + percent(snapshot.total() * ServerConfig.EVOLUTION_ARMOR.get())
                + " | Attack Knockback " + percent(snapshot.total() * ServerConfig.EVOLUTION_ATTACK_KNOCKBACK.get()), ChatFormatting.GREEN, false);
        return 1;
    }

    private static int set(CommandSourceStack source, double percent) {
        WorldProgressionData.get(source.getServer()).setManualOverride(percent / 100.0);
        EvolutionMilestoneHandler.changed(source.getServer());
        source.sendSuccess(() -> Component.translatable("command.vanillatweaks.evolution.set", String.format(Locale.ROOT, "%.2f", percent))
                .withStyle(ChatFormatting.GREEN), true);
        return 1;
    }

    private static int add(CommandSourceStack source, double percent) {
        double updated = Math.clamp(EvolutionProgression.snapshot(source.getServer()).total() + percent / 100.0, 0.0, 1.0);
        WorldProgressionData.get(source.getServer()).setManualOverride(updated);
        EvolutionMilestoneHandler.changed(source.getServer());
        source.sendSuccess(() -> Component.translatable("command.vanillatweaks.evolution.set", String.format(Locale.ROOT, "%.2f", updated * 100.0))
                .withStyle(ChatFormatting.GREEN), true);
        return 1;
    }

    private static int reset(CommandSourceStack source) {
        WorldProgressionData.get(source.getServer()).reset();
        EvolutionMilestoneHandler.recalculateRecoverable(source.getServer());
        source.sendSuccess(() -> Component.translatable("command.vanillatweaks.evolution.reset")
                .withStyle(ChatFormatting.YELLOW), true);
        return 1;
    }

    private static int debug(CommandSourceStack source) {
        ServerPlayer player;
        try {
            player = source.getPlayerOrException();
        } catch (Exception exception) {
            source.sendFailure(Component.translatable("command.vanillatweaks.evolution.player_only"));
            return 0;
        }
        Vec3 start = player.getEyePosition();
        Vec3 end = start.add(player.getLookAngle().scale(32.0));
        EntityHitResult hit = ProjectileUtil.getEntityHitResult(player, start, end,
                player.getBoundingBox().expandTowards(player.getLookAngle().scale(32.0)).inflate(1.0),
                entity -> entity instanceof Mob && entity.isPickable(), 32.0 * 32.0);
        if (hit == null || !(hit.getEntity() instanceof Mob mob)) {
            source.sendFailure(Component.translatable("command.vanillatweaks.evolution.no_target"));
            return 0;
        }
        boolean eligible = EvolutionMobScaling.eligible(mob, mob.getTarget() != null);
        line(source, "==========[ Evolution Debug ]==========", ChatFormatting.GOLD, true);
        line(source, "Entidade: " + mob.getName().getString() + " | Elegível: " + eligible, eligible ? ChatFormatting.GREEN : ChatFormatting.RED, false);
        line(source, "Dificuldade local: " + String.format(Locale.ROOT, "%.3f", player.level()
                .getCurrentDifficultyAt(mob.blockPosition()).getEffectiveDifficulty()), ChatFormatting.AQUA, false);
        for (Map.Entry<String, Double> entry : EvolutionMobScaling.calculatedBonuses(mob, player.level()).entrySet()) {
            line(source, entry.getKey() + ": " + percent(entry.getValue()), ChatFormatting.GRAY, false);
        }
        return 1;
    }

    private static void line(CommandSourceStack source, String text, ChatFormatting color, boolean bold) {
        source.sendSuccess(() -> Component.literal(text).withStyle(style -> style.withColor(color).withBold(bold)), false);
    }

    private static String percent(double value) {
        return String.format(Locale.ROOT, "%.2f%%", value * 100.0);
    }

    private EvolutionCommands() {}
}

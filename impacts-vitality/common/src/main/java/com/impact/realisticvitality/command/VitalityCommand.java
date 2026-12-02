package com.impact.realisticvitality.command;

import com.impact.realisticvitality.air.TankAir;
import com.impact.realisticvitality.link.VitalityLinks;
import com.impact.realisticvitality.thirst.WaterGrades;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

/**
 * {@code /impacts vitality show <player>}: the grade of the water in the player's main hand, their fullest tank, the
 * air quality where they stand, and whether a tank is supplying them.
 */
public final class VitalityCommand {
    private static final String TARGET = "target";
    private static final String NONE = "none";

    private VitalityCommand() {
    }

    public static LiteralArgumentBuilder<CommandSourceStack> build() {
        return Commands.literal("vitality")
                .then(Commands.literal("show").then(Commands.argument(TARGET, EntityArgument.player()).executes(VitalityCommand::show)));
    }

    private static int show(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer player = EntityArgument.getPlayer(context, TARGET);
        String grade = WaterGrades.of(player.getMainHandItem()).map(water -> water.serializedName).orElse(NONE);
        String tank = TankAir.fullestTank(player).map(reading -> reading.pressure() + "/" + reading.rating() + " PSI").orElse(NONE);
        String report = String.format("%s: water in hand %s, fullest tank %s, air %s, breathing from tank %s",
                player.getScoreboardName(), grade, tank, VitalityLinks.air().qualityAt(player.level(), player.getEyePosition()),
                TankAir.isBreathingFromTank(player));
        context.getSource().sendSuccess(() -> Component.literal(report), false);
        return 1;
    }
}

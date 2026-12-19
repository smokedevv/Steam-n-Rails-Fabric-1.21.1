package com.railwayteam.railways.registry.commands;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.railwayteam.railways.content.palettes.PalettesColor;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.network.chat.Component;

import java.util.Arrays;
import java.util.Locale;

final class PaintColorArgument {
    private static final DynamicCommandExceptionType INVALID = new DynamicCommandExceptionType(
        name -> Component.translatable("argument.color.invalid", name));

    private PaintColorArgument() {}

    static RequiredArgumentBuilder<CommandSourceStack, String> argument(String name) {
        return Commands.argument(name, StringArgumentType.word())
            .suggests((context, builder) -> SharedSuggestionProvider.suggest(
                Arrays.stream(PalettesColor.values()).map(PalettesColor::getSerializedName), builder));
    }

    static PalettesColor get(CommandContext<CommandSourceStack> context, String name) throws CommandSyntaxException {
        String input = StringArgumentType.getString(context, name);
        PalettesColor color = PalettesColor.byName(input.toLowerCase(Locale.ROOT), null);
        if (color == null) throw INVALID.create(input);
        return color;
    }
}

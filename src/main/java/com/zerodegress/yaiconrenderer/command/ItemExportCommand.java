package com.zerodegress.yaiconrenderer.command;

import static net.minecraft.commands.Commands.argument;
import static net.minecraft.commands.Commands.literal;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.zerodegress.yaiconrenderer.export.ModItemExportManager;
import com.zerodegress.yaiconrenderer.export.ModItemExportTask;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.client.event.RegisterClientCommandsEvent;

public final class ItemExportCommand {
    private static final String MOD_ID_ARGUMENT = "modid";

    private final ModItemExportManager exportManager;

    public ItemExportCommand() {
        this(new ModItemExportManager());
    }

    public ItemExportCommand(ModItemExportManager exportManager) {
        this.exportManager = exportManager;
    }

    public void register(RegisterClientCommandsEvent event) {
        this.register(event.getDispatcher());
    }

    public void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(
            literal("yaiconr")
                .then(literal("export")
                    .then(literal("item")
                        .then(argument(MOD_ID_ARGUMENT, StringArgumentType.word())
                            .executes(this::exportItems))))
        );
    }

    private int exportItems(CommandContext<CommandSourceStack> context) {
        String modId = StringArgumentType.getString(context, MOD_ID_ARGUMENT);
        CommandSourceStack source = context.getSource();

        try {
            if (this.exportManager.hasActiveTask()) {
                source.sendFailure(Component.literal("Another export task is already running for mod " + this.exportManager.getActiveModId() + "."));
                return 0;
            }

            ModItemExportTask result = this.exportManager.start(modId);
            source.sendSuccess(
                () -> Component.literal("Started exporting " + result.totalItems() + " items for mod " + modId + "."),
                false
            );
            return result.totalItems();
        } catch (Exception exception) {
            source.sendFailure(Component.literal("Failed to export items for mod " + modId + ": " + exception.getMessage()));
            return 0;
        }
    }
}

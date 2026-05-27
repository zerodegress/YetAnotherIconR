package com.zerodegress.yaiconrenderer;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.zerodegress.yaiconrenderer.command.ItemExportCommand;
import com.zerodegress.yaiconrenderer.export.ModItemExportManager;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterClientCommandsEvent;
import net.neoforged.neoforge.common.NeoForge;

@Mod(YetAnotherIconRenderer.MODID)
public class YetAnotherIconRenderer {
    public static final String MODID = "yaiconr";
    public static final Logger logger = LoggerFactory.getLogger("Yet Another Icon Renderer");

    public YetAnotherIconRenderer(IEventBus modEventBus, ModContainer modContainer) {
        ModItemExportManager exportManager = new ModItemExportManager();
        ItemExportCommand itemExportCommand = new ItemExportCommand(exportManager);
        NeoForge.EVENT_BUS.addListener(RegisterClientCommandsEvent.class, itemExportCommand::register);
        NeoForge.EVENT_BUS.addListener(ClientTickEvent.Post.class, exportManager::onClientTickPost);
    }
}

package net.ytpanel.neoforge_1_21_5;

import com.cozooo.dlc_fileops_helper.FileOpsHelperBootstrap;
import com.mojang.logging.LogUtils;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.server.ServerStartingEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.ytpanel.YTPanel;
import net.ytpanel.neoforge_1_21_5.command.YTPanelCommand;
import net.ytpanel.neoforge_helper.config.Config;
import net.ytpanel.neoforge_helper.config.ConfigManagerImpl;
import net.ytpanel.neoforge_1_21_5.terminal.LogListenerManagerImpl;
import org.apache.logging.log4j.Level;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.core.config.Configurator;
import org.slf4j.Logger;

import java.nio.file.Paths;

@Mod(value = Main.MODID, dist = Dist.DEDICATED_SERVER)
public class Main {
    public static final String MODID = "ytpanel";
    public static final Logger LOGGER = LogUtils.getLogger();
    public YTPanel instance;

    private LogListenerManagerImpl logListenerAppender;

    public Main(IEventBus modEventBus, ModContainer modContainer) {
        Configurator.setLevel("net.ytpanel.deps.jetty", Level.INFO);
        FileOpsHelperBootstrap.initialize(Paths.get(""), YTPanel.TMP_DIR_PATH);

        modContainer.registerConfig(ModConfig.Type.COMMON, Config.SPEC);
        NeoForge.EVENT_BUS.register(this);
        NeoForge.EVENT_BUS.register(new NeoListener());

        initLogListenerAppender();
    }

    @SubscribeEvent
    public void onServerStarting(ServerStartingEvent event) {
        instance = new YTPanel(new ConfigManagerImpl(), new LoggerImpl(LOGGER));
        instance.setLogListenerManager(logListenerAppender);

        YTPanelCommand.instance = instance;
    }

    private void initLogListenerAppender() {
        final org.apache.logging.log4j.core.Logger logger = (org.apache.logging.log4j.core.Logger) LogManager.getRootLogger();
        logListenerAppender = LogListenerManagerImpl.createAppender("LogListenerAppender", true);
        logListenerAppender.start();
        logger.addAppender(logListenerAppender);
    }

    private void disposeLogListenerAppender() {
        final org.apache.logging.log4j.core.Logger logger = (org.apache.logging.log4j.core.Logger) LogManager.getRootLogger();
        logger.removeAppender(logListenerAppender);
        logListenerAppender.clearListeners();
    }

    @SubscribeEvent
    public void onServerStart(ServerStartedEvent event) {
        if(instance == null) throw new NullPointerException("YTPanel is not initialized.");

        instance.setServer(new NeoServer(event.getServer()));

        try {
            instance.getWebServer().start(); // default port 3000
            instance.getMapRenderManager().init();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @SubscribeEvent
    public void onServerStop(ServerStoppingEvent event) {
        try {
            if(logListenerAppender != null) disposeLogListenerAppender();
        } catch (Exception e) {
            LOGGER.error("Failed to dispose log listener appender: " + e.getMessage());
        }
        
        try {
            if(instance != null) instance.stop();
        } catch (Exception e) {
            LOGGER.error("Failed to stop YTPanel instance: " + e.getMessage());
        }
    }

    @SubscribeEvent
    public void onServerTick(ServerTickEvent.Post event) {
        if(instance == null) throw new NullPointerException("YTPanel is not initialized.");

        instance.onTick();
    }
}

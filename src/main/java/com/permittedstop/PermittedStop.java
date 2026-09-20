package com.permittedstop;

import java.io.File;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

import net.minecraft.command.ICommandSender;
import net.minecraft.command.server.CommandStop;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.MinecraftServer;
import net.minecraftforge.common.config.Configuration;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.event.FMLServerStartingEvent;

@Mod(
    modid = PermittedStop.MODID,
    name = PermittedStop.NAME,
    version = PermittedStop.VERSION,
    acceptedMinecraftVersions = "[1.12.2]",
    serverSideOnly = true,
    acceptableRemoteVersions = "*"
)
public final class PermittedStop {
    public static final String MODID = "permittedstop";
    public static final String NAME = "Permitted Stop";
    public static final String VERSION = "1.0.0";

    private static final String CONFIG_CATEGORY = "permissions";
    private static final String CONFIG_KEY = "allowedPlayers";
    private static final Set<String> ALLOWED_PLAYERS = new HashSet<String>();

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        loadConfiguration(event.getSuggestedConfigurationFile());
    }

    @Mod.EventHandler
    public void serverStarting(FMLServerStartingEvent event) {
        event.registerServerCommand(new ConfiguredStopCommand());
    }

    private static void loadConfiguration(File file) {
        Configuration config = new Configuration(file);
        try {
            config.load();

            String[] configuredPlayers = config.getStringList(
                CONFIG_KEY,
                CONFIG_CATEGORY,
                new String[0],
                "Player names explicitly permitted to execute /stop while not being operators. "
                    + "Leave this list empty unless access is intentionally granted."
            );

            ALLOWED_PLAYERS.clear();
            for (String playerName : configuredPlayers) {
                String normalizedName = normalize(playerName);
                if (!normalizedName.isEmpty()) {
                    ALLOWED_PLAYERS.add(normalizedName);
                }
            }
        } finally {
            if (config.hasChanged()) {
                config.save();
            }
        }
    }

    private static String normalize(String playerName) {
        return playerName == null ? "" : playerName.trim().toLowerCase(Locale.ROOT);
    }

    private static boolean isExplicitlyAllowed(EntityPlayerMP player) {
        return player != null
            && ALLOWED_PLAYERS.contains(normalize(player.getGameProfile().getName()));
    }

    private static final class ConfiguredStopCommand extends CommandStop {
        @Override
        public boolean checkPermission(MinecraftServer server, ICommandSender sender) {
            if (super.checkPermission(server, sender)) {
                return true;
            }

            return sender instanceof EntityPlayerMP
                && isExplicitlyAllowed((EntityPlayerMP) sender);
        }
    }
}

package org.popcraft.chunky;

import org.bukkit.command.*;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Listener;
import org.bukkit.event.server.ServerLoadEvent;
import org.bukkit.event.world.WorldInitEvent;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.ServicePriority;
import org.bukkit.plugin.java.JavaPlugin;
import org.jetbrains.annotations.NotNull;
import org.popcraft.chunky.api.ChunkyAPI;
import org.popcraft.chunky.command.ChunkyCommand;
import org.popcraft.chunky.command.CommandArguments;
import org.popcraft.chunky.command.CommandLiteral;
import org.popcraft.chunky.integration.WorldBorderIntegration;
import org.popcraft.chunky.platform.PaperConfig;
import org.popcraft.chunky.platform.PaperPlayer;
import org.popcraft.chunky.platform.PaperSender;
import org.popcraft.chunky.platform.PaperServer;
import org.popcraft.chunky.platform.Sender;
import org.popcraft.chunky.util.TranslationKey;

import java.util.*;

public final class ChunkyPaper extends JavaPlugin implements Listener, CommandExecutor, TabCompleter {
    private static final String COMMAND_PERMISSION_KEY = "chunky.command.";
    private Chunky chunky;

    @Override
    public void onEnable() {
        this.chunky = new Chunky(new PaperServer(this), new PaperConfig(this));
        getServer().getServicesManager().register(Chunky.class, chunky, this, ServicePriority.Normal);
        getServer().getServicesManager().register(ChunkyAPI.class, chunky.getApi(), this, ServicePriority.Normal);
        if (getServer().getPluginManager().getPlugin("WorldBorder") != null && WorldBorderIntegration.isSupported()) {
            chunky.getServer().getIntegrations().put("border", new WorldBorderIntegration());
        }
        getServer().getPluginManager().registerEvents(this, this);
        if (chunky.getConfig().getContinueOnRestart()) {
            getServer().getScheduler().scheduleSyncDelayedTask(this, () -> chunky.getCommands().get(CommandLiteral.CONTINUE).execute(chunky.getServer().getConsole(), CommandArguments.empty()));
        }
        final PluginCommand command = getCommand(CommandLiteral.CHUNKY);
        command.setExecutor(this);
        command.setTabCompleter(this);
    }

    @Override
    public void onDisable() {
        HandlerList.unregisterAll((Plugin) this);
        if (chunky != null) {
            chunky.disable();
        }
    }

    @Override
    public boolean onCommand(@NotNull final CommandSender sender, @NotNull final Command command, final @NotNull String label, final String[] args) {
        final Sender paperSender = sender instanceof final Player player ? new PaperPlayer(player) : new PaperSender(sender);
        final Map<String, ChunkyCommand> commands = chunky.getCommands();
        final CommandArguments arguments = CommandArguments.of(Arrays.copyOfRange(args, Math.min(1, args.length), args.length));
        if (args.length > 0 && commands.containsKey(args[0].toLowerCase(Locale.ROOT))) {
            if (sender.hasPermission(COMMAND_PERMISSION_KEY + args[0].toLowerCase(Locale.ROOT))) {
                commands.get(args[0].toLowerCase(Locale.ROOT)).execute(paperSender, arguments);
            } else {
                paperSender.sendMessage(TranslationKey.COMMAND_NO_PERMISSION);
            }
        } else {
            commands.get(CommandLiteral.HELP).execute(paperSender, arguments);
        }
        return true;
    }

    @Override
    public List<String> onTabComplete(final @NotNull CommandSender sender, @NotNull final Command command, @NotNull final String alias, final String[] args) {
        if (args.length < 1) {
            return List.of();
        }
        final List<String> suggestions = new ArrayList<>();
        final Map<String, ChunkyCommand> commands = chunky.getCommands();
        if (args.length == 1) {
            commands.keySet().stream().filter(name -> sender.hasPermission(COMMAND_PERMISSION_KEY + name)).forEach(suggestions::add);
        } else if (commands.containsKey(args[0].toLowerCase(Locale.ROOT)) && sender.hasPermission(COMMAND_PERMISSION_KEY + args[0].toLowerCase(Locale.ROOT))) {
            final CommandArguments arguments = CommandArguments.of(Arrays.copyOfRange(args, 1, args.length));
            suggestions.addAll(commands.get(args[0].toLowerCase(Locale.ROOT)).suggestions(arguments));
        }
        return suggestions.stream()
                .filter(suggestion -> suggestion.toLowerCase().contains(args[args.length - 1].toLowerCase(Locale.ROOT)))
                .toList();
    }

    public Chunky getChunky() {
        return chunky;
    }

    @EventHandler
    public void onWorldInit(final WorldInitEvent event) {
        chunky.getRegionCache().clear(event.getWorld().getKey().toString());
    }

    @EventHandler
    public void onServerLoad(final ServerLoadEvent event) {
        if (event.getType() == ServerLoadEvent.LoadType.STARTUP) {
            if (chunky.getConfig().getContinueOnRestart()) {
                chunky.getCommands().get(CommandLiteral.CONTINUE).execute(chunky.getServer().getConsole(), CommandArguments.empty());
            }
        }
    }
}

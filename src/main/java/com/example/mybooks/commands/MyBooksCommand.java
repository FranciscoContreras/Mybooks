package com.example.mybooks.commands;

import com.example.mybooks.MyBooksPlugin;
import com.example.mybooks.book.BookManager;
import com.example.mybooks.config.ConfigManager;
import com.example.mybooks.util.TextFormatter;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class MyBooksCommand implements CommandExecutor, TabCompleter {
    
    private final MyBooksPlugin plugin;
    private final ConfigManager configManager;
    private final BookManager bookManager;
    
    public MyBooksCommand(MyBooksPlugin plugin, ConfigManager configManager, BookManager bookManager) {
        this.plugin = plugin;
        this.configManager = configManager;
        this.bookManager = bookManager;
    }
    
    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission("mybooks.admin")) {
            sender.sendMessage(TextFormatter.formatText(configManager.getMessage("no-permission")));
            return true;
        }
        
        if (args.length == 0) {
            showHelp(sender, label);
            return true;
        }
        
        String subCommand = args[0].toLowerCase();
        
        switch (subCommand) {
            case "reload":
                handleReload(sender);
                break;
                
            case "help":
                showHelp(sender, label);
                break;
                
            case "info":
                showInfo(sender);
                break;
                
            case "debug":
                handleDebug(sender, args);
                break;
                
            default:
                sender.sendMessage(TextFormatter.formatText(configManager.getMessage("prefix") + 
                    "&cUnknown subcommand. Use &e/" + label + " help &cfor available commands."));
                break;
        }
        
        return true;
    }
    
    private void handleReload(CommandSender sender) {
        try {
            plugin.reload();
            sender.sendMessage(TextFormatter.formatText(configManager.getMessage("config-reloaded")));
        } catch (Exception e) {
            sender.sendMessage(TextFormatter.formatText(configManager.getMessage("prefix") + 
                "&cFailed to reload: " + e.getMessage()));
            plugin.getLogger().severe("Failed to reload plugin: " + e.getMessage());
            if (configManager.isDebugEnabled()) {
                e.printStackTrace();
            }
        }
    }
    
    private void showHelp(CommandSender sender, String label) {
        List<String> helpMessages = configManager.getMessageList("help");
        
        if (helpMessages.isEmpty()) {
            // Fallback help if not configured
            helpMessages = Arrays.asList(
                "&6=== MyBooks Help ===",
                "&e/book <name> [player] &7- Give a book to yourself or another player",
                "&e/books &7- List all available books",
                "&e/" + label + " reload &7- Reload configuration and books",
                "&e/" + label + " info &7- Show plugin information",
                "&e/" + label + " help &7- Show this help message"
            );
        }
        
        for (String message : helpMessages) {
            sender.sendMessage(TextFormatter.formatText(message));
        }
    }
    
    private void showInfo(CommandSender sender) {
        String prefix = configManager.getMessageWithoutPrefix("prefix");
        
        sender.sendMessage(TextFormatter.formatText(prefix + "&6=== MyBooks Plugin Info ==="));
        sender.sendMessage(TextFormatter.formatText(prefix + "&7Version: &e" + plugin.getDescription().getVersion()));
        sender.sendMessage(TextFormatter.formatText(prefix + "&7Author: &e" + plugin.getDescription().getAuthors()));
        sender.sendMessage(TextFormatter.formatText(prefix + "&7Books loaded: &e" + bookManager.getBookCount()));
        sender.sendMessage(TextFormatter.formatText(prefix + "&7Books folder: &e" + configManager.getBooksFolder()));
        sender.sendMessage(TextFormatter.formatText(prefix + "&7Debug mode: " + 
            (configManager.isDebugEnabled() ? "&aEnabled" : "&cDisabled")));
        sender.sendMessage(TextFormatter.formatText(prefix + "&7Auto-reload: " + 
            (configManager.isAutoReloadEnabled() ? "&aEnabled" : "&cDisabled")));
    }
    
    private void handleDebug(CommandSender sender, String[] args) {
        if (args.length < 2) {
            sender.sendMessage(TextFormatter.formatText(configManager.getMessage("prefix") + 
                "&cUsage: /mybooks debug <on|off|status>"));
            return;
        }
        
        String action = args[1].toLowerCase();
        
        switch (action) {
            case "on":
                configManager.getConfig().set("settings.debug", true);
                sender.sendMessage(TextFormatter.formatText(configManager.getMessage("prefix") + 
                    "&aDebug mode enabled!"));
                break;
                
            case "off":
                configManager.getConfig().set("settings.debug", false);
                sender.sendMessage(TextFormatter.formatText(configManager.getMessage("prefix") + 
                    "&cDebug mode disabled!"));
                break;
                
            case "status":
                sender.sendMessage(TextFormatter.formatText(configManager.getMessage("prefix") + 
                    "&7Debug mode is currently " + 
                    (configManager.isDebugEnabled() ? "&aenabled" : "&cdisabled")));
                break;
                
            default:
                sender.sendMessage(TextFormatter.formatText(configManager.getMessage("prefix") + 
                    "&cUsage: /mybooks debug <on|off|status>"));
                break;
        }
    }
    
    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        List<String> completions = new ArrayList<>();
        
        if (args.length == 1) {
            String partial = args[0].toLowerCase();
            List<String> subCommands = Arrays.asList("reload", "help", "info", "debug");
            
            completions.addAll(subCommands.stream()
                .filter(cmd -> cmd.startsWith(partial))
                .collect(Collectors.toList()));
        } else if (args.length == 2 && args[0].equalsIgnoreCase("debug")) {
            String partial = args[1].toLowerCase();
            List<String> debugCommands = Arrays.asList("on", "off", "status");
            
            completions.addAll(debugCommands.stream()
                .filter(cmd -> cmd.startsWith(partial))
                .collect(Collectors.toList()));
        }
        
        return completions;
    }
}

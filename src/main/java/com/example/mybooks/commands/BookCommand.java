package com.example.mybooks.commands;

import com.example.mybooks.MyBooksPlugin;
import com.example.mybooks.book.BookManager;
import com.example.mybooks.util.TextFormatter;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class BookCommand implements CommandExecutor, TabCompleter {
    
    private final MyBooksPlugin plugin;
    private final BookManager bookManager;
    
    public BookCommand(MyBooksPlugin plugin, BookManager bookManager) {
        this.plugin = plugin;
        this.bookManager = bookManager;
    }
    
    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission("mybooks.book")) {
            sender.sendMessage(TextFormatter.formatText(plugin.getConfigManager().getMessage("no-permission")));
            return true;
        }
        
        if (args.length == 0) {
            sender.sendMessage(TextFormatter.formatText(plugin.getConfigManager().getMessage("prefix") + 
                "&cUsage: /" + label + " <book-name> [player]"));
            return true;
        }
        
        String bookId = args[0];
        
        // Check if book exists first
        if (!bookManager.hasBook(bookId)) {
            String message = plugin.getConfigManager().getMessage("book-not-found")
                .replace("{book}", bookId);
            sender.sendMessage(TextFormatter.formatText(message));
            return true;
        }
        
        // Get the book to check if it's holdable
        com.example.mybooks.book.Book book = bookManager.getBook(bookId);
        
        // Determine if we should open directly:
        // - Non-holdable books: always open directly when sender is player
        // - Holdable books: give to inventory (never open directly)
        boolean shouldOpenDirectly = (sender instanceof Player) && !book.isHoldable();
        
        Player targetPlayer;
        
        if (args.length >= 2) {
            // Give book to specified player
            targetPlayer = Bukkit.getPlayer(args[1]);
            if (targetPlayer == null) {
                String message = plugin.getConfigManager().getMessage("player-not-found")
                    .replace("{player}", args[1]);
                sender.sendMessage(TextFormatter.formatText(message));
                return true;
            }
        } else {
            // Give book to command sender
            if (!(sender instanceof Player)) {
                sender.sendMessage(TextFormatter.formatText(plugin.getConfigManager().getMessage("prefix") + 
                    "&cYou must specify a player when using this command from console!"));
                return true;
            }
            targetPlayer = (Player) sender;
        }
        
        // Give or open the book
        boolean success;
        if (shouldOpenDirectly) {
            // Open book directly for the player (from book links)
            success = bookManager.openBookForPlayer(targetPlayer, bookId);
            if (success) {
                // Silent success for book links - no chat messages to avoid spam
            }
        } else {
            // Give book to inventory (normal command usage)
            success = bookManager.giveBookToPlayer(targetPlayer, bookId);
            if (success) {
                // Success messages
                if (!sender.equals(targetPlayer)) {
                    String givenMessage = plugin.getConfigManager().getMessage("book-given")
                        .replace("{book}", bookId)
                        .replace("{player}", targetPlayer.getName());
                    sender.sendMessage(TextFormatter.formatText(givenMessage));
                }
                
                String receivedMessage = plugin.getConfigManager().getMessage("book-received")
                    .replace("{book}", bookId);
                targetPlayer.sendMessage(TextFormatter.formatText(receivedMessage));
            }
        }
        
        if (!success) {
            sender.sendMessage(TextFormatter.formatText(plugin.getConfigManager().getMessage("prefix") + 
                "&cFailed to " + (shouldOpenDirectly ? "open" : "give") + " book. This shouldn't happen!"));
        }
        
        return true;
    }
    
    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        List<String> completions = new ArrayList<>();
        
        if (args.length == 1) {
            // Complete book names
            String partial = args[0].toLowerCase();
            completions.addAll(bookManager.getAvailableBooks().stream()
                .filter(book -> book.toLowerCase().startsWith(partial))
                .collect(Collectors.toList()));
        } else if (args.length == 2) {
            // Complete player names
            String partial = args[1].toLowerCase();
            completions.addAll(Bukkit.getOnlinePlayers().stream()
                .map(Player::getName)
                .filter(name -> name.toLowerCase().startsWith(partial))
                .collect(Collectors.toList()));
        }
        
        return completions;
    }
}

package com.example.mybooks.commands;

import com.example.mybooks.MyBooksPlugin;
import com.example.mybooks.book.Book;
import com.example.mybooks.book.BookManager;
import com.example.mybooks.util.TextFormatter;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;

import java.util.Set;

public class BooksCommand implements CommandExecutor {
    
    private final MyBooksPlugin plugin;
    private final BookManager bookManager;
    
    public BooksCommand(MyBooksPlugin plugin, BookManager bookManager) {
        this.plugin = plugin;
        this.bookManager = bookManager;
    }
    
    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission("mybooks.list")) {
            sender.sendMessage(TextFormatter.formatText(plugin.getConfigManager().getMessage("no-permission")));
            return true;
        }
        
        Set<String> availableBooks = bookManager.getAvailableBooks();
        
        if (availableBooks.isEmpty()) {
            sender.sendMessage(TextFormatter.formatText(plugin.getConfigManager().getMessage("no-books-available")));
            return true;
        }
        
        // Send header
        String prefix = plugin.getConfigManager().getMessageWithoutPrefix("prefix");
        sender.sendMessage(TextFormatter.formatText(prefix + "&6=== Available Books ==="));
        sender.sendMessage(TextFormatter.formatText(prefix + "&7Total: &e" + availableBooks.size() + " &7books"));
        sender.sendMessage("");
        
        // List all books with details
        for (String bookId : availableBooks) {
            Book book = bookManager.getBook(bookId);
            if (book != null) {
                String bookInfo = String.format("&e%s &8- &7\"%s\" by %s &8(&7%d pages&8)",
                    book.getId(),
                    book.getTitle(),
                    book.getAuthor(),
                    book.getPageCount()
                );
                
                if (book.isSigned()) {
                    bookInfo += " &a[Signed]";
                } else {
                    bookInfo += " &c[Draft]";
                }
                
                sender.sendMessage(TextFormatter.formatText("  " + bookInfo));
            }
        }
        
        sender.sendMessage("");
        sender.sendMessage(TextFormatter.formatText(prefix + "&7Use &e/book <name> &7to get a book!"));
        
        return true;
    }
}

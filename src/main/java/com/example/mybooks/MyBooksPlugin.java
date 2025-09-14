package com.example.mybooks;

import org.bukkit.plugin.java.JavaPlugin;
import com.example.mybooks.commands.BookCommand;
import com.example.mybooks.commands.BooksCommand;
import com.example.mybooks.commands.MyBooksCommand;
import com.example.mybooks.config.ConfigManager;
import com.example.mybooks.book.BookManager;

public class MyBooksPlugin extends JavaPlugin {
    
    private ConfigManager configManager;
    private BookManager bookManager;
    
    @Override
    public void onEnable() {
        getLogger().info("MyBooks plugin is starting...");
        
        // Initialize managers
        this.configManager = new ConfigManager(this);
        this.bookManager = new BookManager(this, configManager);
        
        // Load configuration and books
        configManager.loadConfig();
        bookManager.loadBooks();
        
        // Register commands
        registerCommands();
        
        getLogger().info("MyBooks plugin has been enabled successfully!");
    }
    
    @Override
    public void onDisable() {
        getLogger().info("MyBooks plugin has been disabled.");
    }
    
    private void registerCommands() {
        getCommand("book").setExecutor(new BookCommand(this, bookManager));
        getCommand("books").setExecutor(new BooksCommand(this, bookManager));
        getCommand("mybooks").setExecutor(new MyBooksCommand(this, configManager, bookManager));
    }
    
    public ConfigManager getConfigManager() {
        return configManager;
    }
    
    public BookManager getBookManager() {
        return bookManager;
    }
    
    public void reload() {
        configManager.loadConfig();
        bookManager.loadBooks();
        getLogger().info("MyBooks configuration and books reloaded!");
    }
}
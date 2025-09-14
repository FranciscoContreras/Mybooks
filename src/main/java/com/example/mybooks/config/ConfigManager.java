package com.example.mybooks.config;

import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import com.example.mybooks.MyBooksPlugin;

import java.io.File;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;

public class ConfigManager {
    
    private final MyBooksPlugin plugin;
    private FileConfiguration config;
    private File configFile;
    
    public ConfigManager(MyBooksPlugin plugin) {
        this.plugin = plugin;
        this.configFile = new File(plugin.getDataFolder(), "config.yml");
    }
    
    public void loadConfig() {
        if (!plugin.getDataFolder().exists()) {
            plugin.getDataFolder().mkdirs();
        }
        
        if (!configFile.exists()) {
            createDefaultConfig();
        }
        
        config = YamlConfiguration.loadConfiguration(configFile);
        plugin.getLogger().info("Configuration loaded successfully!");
    }
    
    private void createDefaultConfig() {
        try {
            configFile.createNewFile();
            FileConfiguration defaultConfig = YamlConfiguration.loadConfiguration(configFile);
            
            // General settings
            defaultConfig.set("settings.debug", false);
            defaultConfig.set("settings.books-folder", "books");
            defaultConfig.set("settings.auto-reload", false);
            
            // Default formatting
            defaultConfig.set("formatting.default-color", "&f");
            defaultConfig.set("formatting.title-color", "&6");
            defaultConfig.set("formatting.author-color", "&e");
            
            // Messages
            defaultConfig.set("messages.prefix", "&8[&6MyBooks&8] &r");
            defaultConfig.set("messages.no-permission", "&cYou don't have permission to use this command!");
            defaultConfig.set("messages.book-not-found", "&cBook '{book}' not found!");
            defaultConfig.set("messages.book-given", "&aGave book '{book}' to {player}!");
            defaultConfig.set("messages.book-received", "&aYou received the book '{book}'!");
            defaultConfig.set("messages.config-reloaded", "&aConfiguration and books reloaded successfully!");
            defaultConfig.set("messages.player-not-found", "&cPlayer '{player}' not found!");
            defaultConfig.set("messages.no-books-available", "&cNo books are currently available.");
            
            // Help messages
            defaultConfig.set("messages.help", Arrays.asList(
                "&6=== MyBooks Help ===",
                "&e/book <name> [player] &7- Give a book to yourself or another player",
                "&e/books &7- List all available books",
                "&e/mybooks reload &7- Reload configuration and books",
                "&e/mybooks help &7- Show this help message"
            ));
            
            defaultConfig.save(configFile);
            plugin.getLogger().info("Default configuration created!");
            
        } catch (IOException e) {
            plugin.getLogger().severe("Could not create default configuration: " + e.getMessage());
        }
    }
    
    public FileConfiguration getConfig() {
        return config;
    }
    
    public String getMessage(String key) {
        String message = config.getString("messages." + key, "&cMessage not found: " + key);
        String prefix = config.getString("messages.prefix", "&8[&6MyBooks&8] &r");
        return prefix + message;
    }
    
    public List<String> getMessageList(String key) {
        return config.getStringList("messages." + key);
    }
    
    public String getMessageWithoutPrefix(String key) {
        return config.getString("messages." + key, "&cMessage not found: " + key);
    }
    
    public String getBooksFolder() {
        return config.getString("settings.books-folder", "books");
    }
    
    public boolean isDebugEnabled() {
        return config.getBoolean("settings.debug", false);
    }
    
    public boolean isAutoReloadEnabled() {
        return config.getBoolean("settings.auto-reload", false);
    }
    
    public String getDefaultColor() {
        return config.getString("formatting.default-color", "&f");
    }
    
    public String getTitleColor() {
        return config.getString("formatting.title-color", "&6");
    }
    
    public String getAuthorColor() {
        return config.getString("formatting.author-color", "&e");
    }
}

package com.example.mybooks.book;

import com.example.mybooks.MyBooksPlugin;
import com.example.mybooks.config.ConfigManager;
import com.example.mybooks.util.TextFormatter;
import net.md_5.bungee.api.chat.TextComponent;
import org.bukkit.Material;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.BookMeta;

import java.io.File;
import java.util.*;

public class BookManager {
    
    private final MyBooksPlugin plugin;
    private final ConfigManager configManager;
    private final Map<String, Book> books;
    private File booksFolder;
    
    public BookManager(MyBooksPlugin plugin, ConfigManager configManager) {
        this.plugin = plugin;
        this.configManager = configManager;
        this.books = new HashMap<>();
    }
    
    public void loadBooks() {
        books.clear();
        
        // Create books folder if it doesn't exist
        booksFolder = new File(plugin.getDataFolder(), configManager.getBooksFolder());
        if (!booksFolder.exists()) {
            booksFolder.mkdirs();
            createSampleBooks();
        }
        
        // Load all YAML files from books folder
        File[] bookFiles = booksFolder.listFiles((dir, name) -> name.toLowerCase().endsWith(".yml"));
        
        if (bookFiles != null) {
            for (File bookFile : bookFiles) {
                try {
                    loadBookFromFile(bookFile);
                } catch (Exception e) {
                    plugin.getLogger().warning("Failed to load book from " + bookFile.getName() + ": " + e.getMessage());
                    if (configManager.isDebugEnabled()) {
                        e.printStackTrace();
                    }
                }
            }
        }
        
        plugin.getLogger().info("Loaded " + books.size() + " books successfully!");
    }
    
    private void loadBookFromFile(File file) {
        YamlConfiguration config = YamlConfiguration.loadConfiguration(file);
        
        String id = file.getName().replace(".yml", "");
        String title = config.getString("title", "Untitled Book");
        String author = config.getString("author", "Unknown Author");
        boolean signed = config.getBoolean("signed", true);
        String generation = config.getString("generation", "ORIGINAL");
        boolean holdable = config.getBoolean("holdable", true); // Default to holdable for backwards compatibility
        
        List<String> pages = new ArrayList<>();
        
        // Load pages from different possible formats
        if (config.contains("pages")) {
            if (config.isList("pages")) {
                // Pages as a list
                pages.addAll(config.getStringList("pages"));
            } else if (config.isString("pages")) {
                // Single page as string
                pages.add(config.getString("pages"));
            }
        }
        
        // Load content and split into pages if specified
        if (config.contains("content")) {
            String content = config.getString("content", "");
            
            // Check if we should auto-split content into pages
            boolean autoSplit = config.getBoolean("auto-split", false);
            int maxCharsPerPage = config.getInt("max-chars-per-page", 256);
            
            if (autoSplit) {
                pages.addAll(splitContentIntoPages(content, maxCharsPerPage));
            } else {
                pages.add(content);
            }
        }
        
        // If no pages were found, create a default page
        if (pages.isEmpty()) {
            pages.add("This book appears to be empty.\n\nEdit the YAML file to add content!");
        }
        
        Book book = new Book(id, title, author, pages, signed, generation, holdable);
        books.put(id.toLowerCase(), book);
        
        if (configManager.isDebugEnabled()) {
            plugin.getLogger().info("Loaded book: " + book.toString());
        }
    }
    
    private List<String> splitContentIntoPages(String content, int maxCharsPerPage) {
        List<String> pages = new ArrayList<>();
        
        // Split by explicit page breaks first
        String[] sections = content.split("\\n---\\n|\\n--- \\n");
        
        for (String section : sections) {
            if (section.length() <= maxCharsPerPage) {
                pages.add(section.trim());
            } else {
                // Split long sections into multiple pages
                String[] words = section.split(" ");
                StringBuilder currentPage = new StringBuilder();
                
                for (String word : words) {
                    if (currentPage.length() + word.length() + 1 > maxCharsPerPage) {
                        pages.add(currentPage.toString().trim());
                        currentPage = new StringBuilder(word);
                    } else {
                        if (currentPage.length() > 0) {
                            currentPage.append(" ");
                        }
                        currentPage.append(word);
                    }
                }
                
                if (currentPage.length() > 0) {
                    pages.add(currentPage.toString().trim());
                }
            }
        }
        
        return pages;
    }
    
    private void copySampleBooksFromResources() {
        try {
            // List of sample book files to copy
            String[] sampleBooks = {"index.yml", "claims-guide.yml", "economy-guide.yml", "commands-guide.yml"};
            
            for (String bookName : sampleBooks) {
                File targetFile = new File(booksFolder, bookName);
                if (!targetFile.exists()) {
                    // Try to copy from resources
                    try (var inputStream = plugin.getResource("sample-books/" + bookName)) {
                        if (inputStream != null) {
                            java.nio.file.Files.copy(inputStream, targetFile.toPath());
                            plugin.getLogger().info("Copied sample book: " + bookName);
                        }
                    } catch (Exception e) {
                        plugin.getLogger().warning("Failed to copy sample book " + bookName + ": " + e.getMessage());
                    }
                }
            }
        } catch (Exception e) {
            plugin.getLogger().warning("Failed to copy sample books: " + e.getMessage());
        }
    }
    
    private void createSampleBooks() {
        try {
            // First, try to copy sample books from resources
            copySampleBooksFromResources();
            
            // Create welcome book
            File welcomeBook = new File(booksFolder, "welcome.yml");
            YamlConfiguration welcomeConfig = new YamlConfiguration();
            
            welcomeConfig.set("title", "Welcome to MyBooks!");
            welcomeConfig.set("author", "MyBooks Plugin");
            welcomeConfig.set("signed", true);
            welcomeConfig.set("generation", "ORIGINAL");
            welcomeConfig.set("holdable", true); // Welcome book should be holdable
            
            List<String> welcomePages = Arrays.asList(
                "**Welcome to MyBooks!**\n\nThis plugin allows you to create beautiful books from YAML files with *markdown-style* formatting.\n\n__Features:__\n- Hex colors: #ff6b6b\n- **Bold**, *italic*, __underline__\n- ~~Strikethrough~~ text\n- `Code blocks`",
                "**Formatting Guide**\n\n*Markdown Style:*\n- **Bold text**\n- *Italic text*\n- __Underlined text__\n- ~~Strikethrough~~\n- `Code text`\n\n*Colors:*\n- &c&lLegacy colors\n- #ff6b6b Hex colors\n- &r Reset formatting",
                "**Links & Interactions**\n\n[Click me!](https://minecraft.net)\n\n[Hover text]{This appears when you hover!}\n\n**Page Breaks**\nUse `---` to create page breaks in your content, or define pages as a list in YAML."
            );
            
            welcomeConfig.set("pages", welcomePages);
            welcomeConfig.save(welcomeBook);
            
            // Create formatting example book
            File exampleBook = new File(booksFolder, "formatting-example.yml");
            YamlConfiguration exampleConfig = new YamlConfiguration();
            
            exampleConfig.set("title", "Formatting Examples");
            exampleConfig.set("author", "MyBooks");
            exampleConfig.set("signed", false);
            exampleConfig.set("holdable", false); // Example book should not be holdable
            exampleConfig.set("auto-split", true);
            exampleConfig.set("max-chars-per-page", 200);
            
            String exampleContent = "# Formatting Examples\n\n" +
                "This book demonstrates various formatting options available in MyBooks.\n\n" +
                "## Text Formatting\n" +
                "**Bold text** makes things stand out.\n" +
                "*Italic text* adds emphasis.\n" +
                "__Underlined text__ draws attention.\n" +
                "~~Strikethrough text~~ shows corrections.\n" +
                "`Code text` is great for commands.\n\n" +
                "---\n\n" +
                "## Colors\n\n" +
                "Legacy colors: &a&lGreen &c&lRed &9&lBlue\n\n" +
                "Hex colors: #ff6b6b #4ecdc4 #45b7d1 #96ceb4\n\n" +
                "---\n\n" +
                "## Interactive Elements\n\n" +
                "[Visit Minecraft.net](https://minecraft.net)\n\n" +
                "[Hover for info]{This text appears when you hover over the link!}\n\n" +
                "Create engaging content with interactive elements!";
            
            exampleConfig.set("content", exampleContent);
            exampleConfig.save(exampleBook);
            
            plugin.getLogger().info("Created sample books in the books folder!");
            
        } catch (Exception e) {
            plugin.getLogger().warning("Failed to create sample books: " + e.getMessage());
        }
    }
    
    public ItemStack createBookItem(String bookId) {
        Book book = books.get(bookId.toLowerCase());
        if (book == null) return null;
        
        ItemStack bookItem = new ItemStack(book.isSigned() ? Material.WRITTEN_BOOK : Material.WRITABLE_BOOK);
        BookMeta meta = (BookMeta) bookItem.getItemMeta();
        
        if (meta != null) {
            // Set title and author
            meta.setTitle(TextFormatter.formatText(book.getTitle()));
            meta.setAuthor(TextFormatter.formatText(book.getAuthor()));
            
            // Set generation for signed books
            if (book.isSigned()) {
                try {
                    BookMeta.Generation generation = BookMeta.Generation.valueOf(book.getGeneration().toUpperCase());
                    meta.setGeneration(generation);
                } catch (IllegalArgumentException e) {
                    meta.setGeneration(BookMeta.Generation.ORIGINAL);
                }
            }
            
            // Add pages with formatting
            for (String page : book.getPages()) {
                if (hasAdvancedFormatting(page)) {
                    // Use advanced component formatting for links and hover text
                    TextComponent component = TextFormatter.createAdvancedComponent(page);
                    meta.spigot().addPage(new TextComponent[]{component});
                } else {
                    // Use simple string formatting
                    meta.addPage(TextFormatter.formatText(page));
                }
            }
            
            bookItem.setItemMeta(meta);
        }
        
        return bookItem;
    }
    
    private boolean hasAdvancedFormatting(String text) {
        return text.contains("[") && (text.contains("](") || text.contains("]{") || text.contains("]["));
    }
    
    public boolean giveBookToPlayer(Player player, String bookId) {
        ItemStack bookItem = createBookItem(bookId);
        if (bookItem == null) return false;
        
        player.getInventory().addItem(bookItem);
        return true;
    }
    
    public boolean openBookForPlayer(Player player, String bookId) {
        ItemStack bookItem = createBookItem(bookId);
        if (bookItem == null) return false;
        
        // Open the book directly without adding to inventory
        player.openBook(bookItem);
        return true;
    }
    
    public Set<String> getAvailableBooks() {
        return new HashSet<>(books.keySet());
    }
    
    public Book getBook(String bookId) {
        return books.get(bookId.toLowerCase());
    }
    
    public boolean hasBook(String bookId) {
        return books.containsKey(bookId.toLowerCase());
    }
    
    public int getBookCount() {
        return books.size();
    }
}

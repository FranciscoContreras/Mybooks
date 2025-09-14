package com.example.mybooks.util;

import net.md_5.bungee.api.ChatColor;
import net.md_5.bungee.api.chat.ClickEvent;
import net.md_5.bungee.api.chat.ComponentBuilder;
import net.md_5.bungee.api.chat.HoverEvent;
import net.md_5.bungee.api.chat.TextComponent;
import org.bukkit.Bukkit;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class TextFormatter {
    
    // Regex patterns for markdown-style formatting
    private static final Pattern BOLD_PATTERN = Pattern.compile("\\*\\*(.*?)\\*\\*");
    private static final Pattern ITALIC_PATTERN = Pattern.compile("\\*(.*?)\\*");
    private static final Pattern UNDERLINE_PATTERN = Pattern.compile("__(.*?)__");
    private static final Pattern STRIKETHROUGH_PATTERN = Pattern.compile("~~(.*?)~~");
    private static final Pattern CODE_PATTERN = Pattern.compile("`(.*?)`");
    
    // Color patterns
    private static final Pattern HEX_PATTERN = Pattern.compile("#([A-Fa-f0-9]{6})");
    private static final Pattern COLOR_CODE_PATTERN = Pattern.compile("&([0-9a-fk-or])");
    
    // Link patterns
    private static final Pattern LINK_PATTERN = Pattern.compile("\\[([^\\]]+)\\]\\(([^)]+)\\)");
    private static final Pattern HOVER_PATTERN = Pattern.compile("\\[([^\\]]+)\\]\\{([^}]+)\\}");
    private static final Pattern BOOK_LINK_PATTERN = Pattern.compile("\\[([^\\]]+)\\]\\[([^\\]]+)\\]");
    
    /**
     * Formats text with markdown-style formatting and color codes
     */
    public static String formatText(String text) {
        if (text == null) return "";
        
        // Apply markdown formatting
        text = applyMarkdownFormatting(text);
        
        // Apply color codes
        text = applyColorCodes(text);
        
        return text;
    }
    
    /**
     * Creates a TextComponent with advanced formatting including links and hover text
     */
    public static TextComponent createAdvancedComponent(String text) {
        if (text == null) return new TextComponent("");
        
        TextComponent result = new TextComponent();
        String[] parts = splitTextForComponents(text);
        
        for (String part : parts) {
            TextComponent component = processTextPart(part);
            result.addExtra(component);
        }
        
        return result;
    }
    
    private static String applyMarkdownFormatting(String text) {
        // Bold text
        text = BOLD_PATTERN.matcher(text).replaceAll("&l$1&r");
        
        // Italic text
        text = ITALIC_PATTERN.matcher(text).replaceAll("&o$1&r");
        
        // Underlined text
        text = UNDERLINE_PATTERN.matcher(text).replaceAll("&n$1&r");
        
        // Strikethrough text
        text = STRIKETHROUGH_PATTERN.matcher(text).replaceAll("&m$1&r");
        
        // Code text (gray background effect)
        text = CODE_PATTERN.matcher(text).replaceAll("&7&l$1&r");
        
        return text;
    }
    
    private static String applyColorCodes(String text) {
        // Convert hex colors to Bukkit format
        Matcher hexMatcher = HEX_PATTERN.matcher(text);
        while (hexMatcher.find()) {
            String hexCode = hexMatcher.group(1);
            if (isVersionSupported()) {
                text = text.replace("#" + hexCode, ChatColor.of("#" + hexCode).toString());
            } else {
                // Fallback to nearest legacy color for older versions
                text = text.replace("#" + hexCode, getNearestLegacyColor(hexCode));
            }
        }
        
        // Convert legacy color codes
        text = ChatColor.translateAlternateColorCodes('&', text);
        
        return text;
    }
    
    private static String[] splitTextForComponents(String text) {
        // Split text by links, hover text, and book link patterns
        return text.split("(?=\\[[^\\]]+\\]\\([^)]+\\))|(?=\\[[^\\]]+\\]\\{[^}]+\\})|(?=\\[[^\\]]+\\]\\[[^\\]]+\\])");
    }
    
    private static TextComponent processTextPart(String part) {
        TextComponent component = new TextComponent();
        
        // Check for links
        Matcher linkMatcher = LINK_PATTERN.matcher(part);
        if (linkMatcher.find()) {
            String linkText = linkMatcher.group(1);
            String linkUrl = linkMatcher.group(2);
            
            component.setText(formatText(linkText));
            component.setClickEvent(new ClickEvent(ClickEvent.Action.OPEN_URL, linkUrl));
            component.setHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, 
                new ComponentBuilder("Click to open: " + linkUrl).create()));
            
            return component;
        }
        
        // Check for book links
        Matcher bookLinkMatcher = BOOK_LINK_PATTERN.matcher(part);
        if (bookLinkMatcher.find()) {
            String linkText = bookLinkMatcher.group(1);
            String bookId = bookLinkMatcher.group(2);
            
            component.setText(formatText(linkText));
            component.setClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/book " + bookId));
            component.setHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, 
                new ComponentBuilder("Click to open book: " + bookId).create()));
            
            return component;
        }
        
        // Check for hover text
        Matcher hoverMatcher = HOVER_PATTERN.matcher(part);
        if (hoverMatcher.find()) {
            String hoverText = hoverMatcher.group(1);
            String hoverMessage = hoverMatcher.group(2);
            
            component.setText(formatText(hoverText));
            component.setHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, 
                new ComponentBuilder(formatText(hoverMessage)).create()));
            
            return component;
        }
        
        // Regular text
        component.setText(formatText(part));
        return component;
    }
    
    private static boolean isVersionSupported() {
        try {
            String version = Bukkit.getBukkitVersion();
            String[] versionParts = version.split("\\.");
            int major = Integer.parseInt(versionParts[0]);
            int minor = Integer.parseInt(versionParts[1]);
            
            // Hex colors supported in 1.16+
            return major > 1 || (major == 1 && minor >= 16);
        } catch (Exception e) {
            return false;
        }
    }
    
    private static String getNearestLegacyColor(String hexCode) {
        // Simple mapping of hex colors to nearest legacy colors
        // This is a basic implementation - you could make it more sophisticated
        switch (hexCode.toLowerCase().substring(0, 1)) {
            case "0":
            case "1":
            case "2":
                return "&0"; // Black
            case "3":
            case "4":
                return "&8"; // Dark Gray
            case "5":
            case "6":
                return "&7"; // Gray
            case "7":
            case "8":
                return "&f"; // White
            case "9":
                return "&9"; // Blue
            case "a":
                return "&a"; // Green
            case "b":
                return "&b"; // Aqua
            case "c":
                return "&c"; // Red
            case "d":
                return "&d"; // Light Purple
            case "e":
                return "&e"; // Yellow
            case "f":
                return "&f"; // White
            default:
                return "&f"; // Default to white
        }
    }
    
    /**
     * Strips all formatting codes from text
     */
    public static String stripFormatting(String text) {
        if (text == null) return "";
        
        // Remove hex colors
        text = HEX_PATTERN.matcher(text).replaceAll("");
        
        // Remove color codes
        text = COLOR_CODE_PATTERN.matcher(text).replaceAll("");
        
        // Remove markdown formatting
        text = BOLD_PATTERN.matcher(text).replaceAll("$1");
        text = ITALIC_PATTERN.matcher(text).replaceAll("$1");
        text = UNDERLINE_PATTERN.matcher(text).replaceAll("$1");
        text = STRIKETHROUGH_PATTERN.matcher(text).replaceAll("$1");
        text = CODE_PATTERN.matcher(text).replaceAll("$1");
        
        // Remove links
        text = LINK_PATTERN.matcher(text).replaceAll("$1");
        text = HOVER_PATTERN.matcher(text).replaceAll("$1");
        
        return text;
    }
}

# MyBooks - Minecraft Book Plugin

A Spigot/Paper plugin that allows you to create beautiful in-game books from YAML files with markdown-style formatting, hex colors, links, and hover text.

## Features

- 📚 Create books from YAML files with markdown-style formatting
- 🎨 Support for hex colors (#ff6b6b) and legacy color codes (&c)
- 🔗 Interactive links and hover text
- ⚡ Hot-reload configuration and books
- 🔧 Backwards and forwards compatible (1.13+)
- 📝 Multiple page formats and auto-splitting
- 🎯 Easy-to-use commands with tab completion

## Installation

1. Download the plugin JAR file
2. Place it in your server's `plugins` folder
3. Start/restart your server
4. The plugin will create default configuration and sample books

## Commands

| Command | Permission | Description |
|---------|------------|-------------|
| `/book <name> [player]` | `mybooks.book` | Give a book to yourself or another player |
| `/books` | `mybooks.list` | List all available books |
| `/mybooks reload` | `mybooks.admin` | Reload configuration and books |
| `/mybooks help` | `mybooks.admin` | Show help information |
| `/mybooks info` | `mybooks.admin` | Show plugin information |

## Permissions

| Permission | Description | Default |
|------------|-------------|---------|
| `mybooks.*` | Access to all commands | op |
| `mybooks.admin` | Admin commands (reload, etc.) | op |
| `mybooks.book` | Give books to players | true |
| `mybooks.list` | List available books | true |

## Configuration

The main configuration file is located at `plugins/MyBooks/config.yml`:

```yaml
settings:
  debug: false
  books-folder: "books"
  auto-reload: false

formatting:
  default-color: "&f"
  title-color: "&6"
  author-color: "&e"

messages:
  prefix: "&8[&6MyBooks&8] &r"
  # ... other messages
```

## Creating Books

Books are stored as YAML files in the `plugins/MyBooks/books/` folder. Each file represents one book.

### Basic Book Format

```yaml
title: "My Awesome Book"
author: "Your Name"
signed: true
generation: "ORIGINAL"
pages:
  - "This is page 1 with **bold** and *italic* text!"
  - "This is page 2 with #ff6b6b hex colors!"
  - "Page 3 with [links](https://minecraft.net) and [hover text]{Hover me!}"
```

### Alternative Content Format

```yaml
title: "Story Book"
author: "Storyteller"
signed: false
auto-split: true
max-chars-per-page: 256
content: |
  # Chapter 1: The Beginning
  
  Once upon a time, in a world made of blocks...
  
  ---
  
  # Chapter 2: The Adventure
  
  Our hero ventured forth into the unknown...
```

## Formatting Guide

### Text Formatting (Markdown-style)

- `**Bold text**` → **Bold text**
- `*Italic text*` → *Italic text*
- `__Underlined text__` → <u>Underlined text</u>
- `~~Strikethrough~~` → ~~Strikethrough~~
- `` `Code text` `` → `Code text`

### Colors

- **Legacy colors**: `&c&lRed Text` `&a&lGreen Text`
- **Hex colors**: `#ff6b6b Red` `#4ecdc4 Cyan`
- **Reset formatting**: `&r`

### Interactive Elements

- **External Links**: `[Click me!](https://minecraft.net)`
- **Hover text**: `[Hover me]{This text appears on hover!}`
- **Book Links**: `[Open Guide][guide-book]` - Opens another book directly

### Page Breaks

- Use `---` in content to create manual page breaks
- Or define pages as a list in YAML
- Enable `auto-split: true` for automatic page splitting

### Book Linking

Create interconnected books that players can navigate between:

- **Syntax**: `[Display Text][book-id]`
- **Example**: `[View Commands][commands-guide]` opens the `commands-guide.yml` book
- **Navigation**: Players click the link and the book opens directly (no inventory clutter)
- **Use Cases**: Index books, help systems, story chapters, tutorial series

### Holdable vs Non-Holdable Books

Control whether books can be kept in inventory or only opened temporarily:

- **Holdable Books** (`holdable: true`): 
  - Added to player's inventory when given
  - Players can keep and reference them anytime
  - Best for: Index books, reference guides, story books
  
- **Non-Holdable Books** (`holdable: false`):
  - Open directly without cluttering inventory
  - Temporary viewing only - close and it's gone
  - Best for: Detailed guides, help pages, temporary information

## Book Properties

| Property | Type | Description | Default |
|----------|------|-------------|---------|
| `title` | String | Book title | "Untitled Book" |
| `author` | String | Book author | "Unknown Author" |
| `signed` | Boolean | Whether book is signed | true |
| `generation` | String | Book generation (ORIGINAL, COPY_OF_ORIGINAL, etc.) | "ORIGINAL" |
| `holdable` | Boolean | Whether players can keep book in inventory | true |
| `pages` | List | List of pages | [] |
| `content` | String | Alternative single content block | "" |
| `auto-split` | Boolean | Auto-split content into pages | false |
| `max-chars-per-page` | Integer | Max characters per page when auto-splitting | 256 |

## Examples

### Adventure Book

```yaml
title: "The Great Adventure"
author: "Explorer"
signed: true
pages:
  - |
    **Chapter 1: The Journey Begins**
    
    You wake up in a strange land filled with *mysterious creatures* and __ancient ruins__.
    
    What will you do next?
  - |
    The path splits ahead:
    
    #ff6b6b **Danger lies to the left**
    #4ecdc4 **Safety lies to the right**
    
    [Choose wisely...]{Your choice will determine your fate!}
```

### Index Book with Links (Holdable)

```yaml
title: "Server Guide"
author: "Admin"
signed: true
holdable: true  # Players can keep this in inventory
pages:
  - |
    **Welcome to Our Server!**
    
    Click on any topic below to learn more:
    
    [🏠 Land Claims][claims-guide]
    [💰 Economy System][economy-guide]  
    [🔧 Commands][commands-guide]
  - |
    **Advanced Topics:**
    
    [⚔️ PvP Guide][pvp-guide]
    [🎯 Quests & Events][quests-guide]
    [🛠️ Custom Items][items-guide]
    
    Each link opens a detailed guide book!
```

### Detail Guide (Non-Holdable)

```yaml
title: "Land Claims Guide"
author: "Admin"
signed: true
holdable: false  # Opens directly, doesn't clutter inventory
auto-split: true
content: |
  # Land Claims System
  
  Detailed information about our land protection system...
  
  [← Back to main guide][server-guide]
```

### Tutorial Book

```yaml
title: "Server Rules & Info"
author: "Admin Team"
signed: true
auto-split: true
content: |
  # Welcome to Our Server!
  
  Please read these rules carefully:
  
  ## Rules
  1. **No griefing** - Respect other players' builds
  2. **No cheating** - Play fair and have fun
  3. **Be respectful** - Treat others with kindness
  
  ---
  
  ## Useful Links
  
  [Visit our website](https://yourserver.com)
  [Join our Discord](https://discord.gg/yourserver)
  
  [Need help?]{Contact an admin in-game or on Discord!}
```

## Building from Source

1. Clone the repository
2. Make sure you have Java 17+ and Maven installed
3. Run `mvn clean package`
4. The compiled JAR will be in the `target` folder

## Compatibility

- **Minecraft versions**: 1.13+ (tested up to 1.21.3)
- **Server software**: Spigot, Paper, and forks
- **Java version**: 17+

## Support

If you encounter any issues or have suggestions, please:
1. Check the console for error messages
2. Enable debug mode: `/mybooks debug on`
3. Create an issue on GitHub with relevant information

## License

This project is licensed under the MIT License.

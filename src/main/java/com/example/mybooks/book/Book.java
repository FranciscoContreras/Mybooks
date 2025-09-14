package com.example.mybooks.book;

import java.util.List;

public class Book {
    
    private final String id;
    private final String title;
    private final String author;
    private final List<String> pages;
    private final boolean signed;
    private final String generation;
    private final boolean holdable;
    
    public Book(String id, String title, String author, List<String> pages, boolean signed, String generation, boolean holdable) {
        this.id = id;
        this.title = title;
        this.author = author;
        this.pages = pages;
        this.signed = signed;
        this.generation = generation != null ? generation : "ORIGINAL";
        this.holdable = holdable;
    }
    
    public String getId() {
        return id;
    }
    
    public String getTitle() {
        return title;
    }
    
    public String getAuthor() {
        return author;
    }
    
    public List<String> getPages() {
        return pages;
    }
    
    public boolean isSigned() {
        return signed;
    }
    
    public String getGeneration() {
        return generation;
    }
    
    public boolean isHoldable() {
        return holdable;
    }
    
    public int getPageCount() {
        return pages.size();
    }
    
    @Override
    public String toString() {
        return "Book{" +
                "id='" + id + '\'' +
                ", title='" + title + '\'' +
                ", author='" + author + '\'' +
                ", pages=" + pages.size() +
                ", signed=" + signed +
                '}';
    }
}

package com.example.web;

import com.example.model.Book;
import com.example.model.CategoryNode;
import com.example.repo.BookRepository;
import org.primefaces.model.DefaultTreeNode;
import org.primefaces.model.TreeNode;

import javax.annotation.PostConstruct;
import javax.faces.view.ViewScoped;
import javax.inject.Inject;
import javax.inject.Named;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

@Named
@ViewScoped
public class BookBean implements Serializable {

    private static final long serialVersionUID = 1L;

    @Inject
    private BookRepository repo;

    private Long id;
    private Book book = new Book();

    // Cho TreeTable
    private TreeNode categoryRoot;

    // Cho Filter
    private String keyword;
    private String categoryFilter;

    @PostConstruct
    public void init() {
        System.out.println("📚 BookBean initialized");
        ensureSampleData();
        buildCategoryTree();
    }

    public void load() {
        if (id != null) {
            Book existing = repo.find(id);
            if (existing != null) {
                book = existing;
                System.out.println("📖 Loaded book: " + book);
            }
        }
    }

    public List<Book> getAll() {
        return repo.findAll();
    }

    public List<Book> getFiltered() {
        return getAll().stream()
                .filter(b -> keyword == null || keyword.isBlank()
                        || b.getTitle().toLowerCase().contains(keyword.toLowerCase())
                        || b.getAuthor().toLowerCase().contains(keyword.toLowerCase()))
                .filter(b -> categoryFilter == null || categoryFilter.isBlank()
                        || Objects.equals(b.getCategory(), categoryFilter))
                .collect(Collectors.toList());
    }

    public void prepareCreate() {
        book = new Book();
        System.out.println("➕ Prepare create new book");
    }

    public void save() {
        if (book.getPrice() == null) {
            book.setPrice(BigDecimal.ZERO);
        }
        repo.save(book);
        buildCategoryTree();
        System.out.println("💾 Book saved successfully");
    }

    public void delete(Long id) {
        repo.delete(id);
        buildCategoryTree();
        System.out.println("🗑️ Book deleted: #" + id);
    }

    // Helper Methods
    private void ensureSampleData() {
        List<Book> all = getAll();
        
        // Nếu chưa có data, tạo sample data
        if (all.isEmpty()) {
            createSampleBooks();
        }
        
        // Ensure cover URLs
        for (Book b : getAll()) {
            if (b.getCoverUrl() == null || b.getCoverUrl().isBlank()) {
                b.setCoverUrl("https://picsum.photos/seed/book" + b.getId() + "/300/400");
                repo.save(b);
            }
            if (b.getCategory() == null || b.getCategory().isBlank()) {
                b.setCategory(randomCategory());
                repo.save(b);
            }
        }
    }

    private void createSampleBooks() {
        List<Book> samples = Arrays.asList(
            new Book("Clean Code", "Robert C. Martin", new BigDecimal("450000"), "Programming"),
            new Book("Effective Java", "Joshua Bloch", new BigDecimal("520000"), "Programming"),
            new Book("The Pragmatic Programmer", "Andy Hunt", new BigDecimal("480000"), "Programming"),
            new Book("Domain-Driven Design", "Eric Evans", new BigDecimal("650000"), "Programming"),
            new Book("1984", "George Orwell", new BigDecimal("150000"), "Fiction"),
            new Book("To Kill a Mockingbird", "Harper Lee", new BigDecimal("180000"), "Fiction"),
            new Book("Sapiens", "Yuval Noah Harari", new BigDecimal("320000"), "Non-Fiction"),
            new Book("Educated", "Tara Westover", new BigDecimal("280000"), "Non-Fiction"),
            new Book("Dune", "Frank Herbert", new BigDecimal("350000"), "Sci-Fi"),
            new Book("The Lean Startup", "Eric Ries", new BigDecimal("380000"), "Business")
        );
        
        for (Book b : samples) {
            b.setCoverUrl("https://picsum.photos/seed/" + b.getTitle().hashCode() + "/300/400");
            repo.save(b);
        }
        
        System.out.println("✅ Created " + samples.size() + " sample books");
    }

    private String randomCategory() {
        List<String> cats = Arrays.asList("Fiction", "Non-Fiction", "Programming", "Business", "Sci-Fi", "History");
        return cats.get(new Random().nextInt(cats.size()));
    }

    private void buildCategoryTree() {
        Map<String, Long> stat = getAll().stream()
                .collect(Collectors.groupingBy(
                        b -> b.getCategory() == null ? "Uncategorized" : b.getCategory(),
                        Collectors.counting()
                ));

        long totalCount = stat.values().stream().mapToLong(Long::longValue).sum();
        categoryRoot = new DefaultTreeNode<>(new CategoryNode("All Categories", totalCount), null);

        // Create tree structure
        TreeNode<CategoryNode> fiction = new DefaultTreeNode<>(
                new CategoryNode("Fiction", stat.getOrDefault("Fiction", 0L)), categoryRoot);
        TreeNode<CategoryNode> nonfic = new DefaultTreeNode<>(
                new CategoryNode("Non-Fiction", stat.getOrDefault("Non-Fiction", 0L)), categoryRoot);
        TreeNode<CategoryNode> tech = new DefaultTreeNode<>(
                new CategoryNode("Tech", 0L), categoryRoot);
        
        new DefaultTreeNode<>(new CategoryNode("Programming", stat.getOrDefault("Programming", 0L)), tech);
        new DefaultTreeNode<>(new CategoryNode("Business", stat.getOrDefault("Business", 0L)), tech);
        new DefaultTreeNode<>(new CategoryNode("Sci-Fi", stat.getOrDefault("Sci-Fi", 0L)), categoryRoot);
        new DefaultTreeNode<>(new CategoryNode("History", stat.getOrDefault("History", 0L)), categoryRoot);
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Book getBook() {
        return book;
    }

    public void setBook(Book book) {
        this.book = book;
    }

    public TreeNode<CategoryNode> getCategoryRoot() {
        return categoryRoot;
    }

    public String getKeyword() {
        return keyword;
    }

    public void setKeyword(String keyword) {
        this.keyword = keyword;
    }

    public String getCategoryFilter() {
        return categoryFilter;
    }

    public void setCategoryFilter(String categoryFilter) {
        this.categoryFilter = categoryFilter;
    }
}
package ro.pao.biblioteca.model;

import ro.pao.biblioteca.enums.ItemFormat;

public class PhysicalBook extends LibraryItem {
    private String isbn;
    private int pages;
    private String shelfLocation;

    public PhysicalBook() {
        super();
        this.format = ItemFormat.PHYSICAL;
    }

    public PhysicalBook(int id, String title, int authorId, int categoryId, int publisherId,
                        int publicationYear, boolean available, String isbn, int pages, String shelfLocation) {
        super(id, title, authorId, categoryId, publisherId, publicationYear, ItemFormat.PHYSICAL, available);
        this.isbn = isbn;
        this.pages = pages;
        this.shelfLocation = shelfLocation;
    }

    public String getIsbn() {
        return isbn;
    }

    public void setIsbn(String isbn) {
        this.isbn = isbn;
    }

    public int getPages() {
        return pages;
    }

    public void setPages(int pages) {
        this.pages = pages;
    }

    public String getShelfLocation() {
        return shelfLocation;
    }

    public void setShelfLocation(String shelfLocation) {
        this.shelfLocation = shelfLocation;
    }

    @Override
    public String getExtraInfo() {
        return "ISBN=" + isbn + ", raft=" + shelfLocation;
    }
}

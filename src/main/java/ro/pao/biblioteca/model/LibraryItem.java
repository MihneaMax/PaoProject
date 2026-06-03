package ro.pao.biblioteca.model;

import ro.pao.biblioteca.enums.ItemFormat;
import ro.pao.biblioteca.interfaces.Printable;

public abstract class LibraryItem implements Printable {
    protected int id;
    protected String title;
    protected int authorId;
    protected int categoryId;
    protected int publisherId;
    protected int publicationYear;
    protected ItemFormat format;
    protected boolean available;

    public LibraryItem() {
    }

    public LibraryItem(int id, String title, int authorId, int categoryId, int publisherId,
                       int publicationYear, ItemFormat format, boolean available) {
        this.id = id;
        this.title = title;
        this.authorId = authorId;
        this.categoryId = categoryId;
        this.publisherId = publisherId;
        this.publicationYear = publicationYear;
        this.format = format;
        this.available = available;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public int getAuthorId() {
        return authorId;
    }

    public void setAuthorId(int authorId) {
        this.authorId = authorId;
    }

    public int getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(int categoryId) {
        this.categoryId = categoryId;
    }

    public int getPublisherId() {
        return publisherId;
    }

    public void setPublisherId(int publisherId) {
        this.publisherId = publisherId;
    }

    public int getPublicationYear() {
        return publicationYear;
    }

    public void setPublicationYear(int publicationYear) {
        this.publicationYear = publicationYear;
    }

    public ItemFormat getFormat() {
        return format;
    }

    public void setFormat(ItemFormat format) {
        this.format = format;
    }

    public boolean isAvailable() {
        return available;
    }

    public void setAvailable(boolean available) {
        this.available = available;
    }

    public abstract String getExtraInfo();

    @Override
    public String toDisplayString() {
        return "[" + id + "] " + title + " (" + format + ", " + publicationYear + ") "
                + getExtraInfo() + " | disponibil=" + available;
    }
}

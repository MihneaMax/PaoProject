package ro.pao.biblioteca.model;

import ro.pao.biblioteca.enums.ItemFormat;

public class EBook extends LibraryItem {
    private String fileFormat;
    private double fileSizeMb;
    private boolean drmProtected;

    public EBook() {
        super();
        this.format = ItemFormat.EBOOK;
    }

    public EBook(int id, String title, int authorId, int categoryId, int publisherId,
                 int publicationYear, boolean available, String fileFormat, double fileSizeMb, boolean drmProtected) {
        super(id, title, authorId, categoryId, publisherId, publicationYear, ItemFormat.EBOOK, available);
        this.fileFormat = fileFormat;
        this.fileSizeMb = fileSizeMb;
        this.drmProtected = drmProtected;
    }

    public String getFileFormat() {
        return fileFormat;
    }

    public void setFileFormat(String fileFormat) {
        this.fileFormat = fileFormat;
    }

    public double getFileSizeMb() {
        return fileSizeMb;
    }

    public void setFileSizeMb(double fileSizeMb) {
        this.fileSizeMb = fileSizeMb;
    }

    public boolean isDrmProtected() {
        return drmProtected;
    }

    public void setDrmProtected(boolean drmProtected) {
        this.drmProtected = drmProtected;
    }

    @Override
    public String getExtraInfo() {
        return fileFormat + ", " + fileSizeMb + " MB, DRM=" + drmProtected;
    }
}

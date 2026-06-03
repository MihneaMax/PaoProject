package ro.pao.biblioteca.model;

import ro.pao.biblioteca.interfaces.Printable;

import java.time.LocalDate;

public class Review implements Printable {
    private int id;
    private int bookId;
    private int memberId;
    private int rating;
    private String comment;
    private LocalDate reviewDate;

    public Review() {
    }

    public Review(int id, int bookId, int memberId, int rating, String comment, LocalDate reviewDate) {
        this.id = id;
        this.bookId = bookId;
        this.memberId = memberId;
        this.rating = rating;
        this.comment = comment;
        this.reviewDate = reviewDate;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getBookId() {
        return bookId;
    }

    public void setBookId(int bookId) {
        this.bookId = bookId;
    }

    public int getMemberId() {
        return memberId;
    }

    public void setMemberId(int memberId) {
        this.memberId = memberId;
    }

    public int getRating() {
        return rating;
    }

    public void setRating(int rating) {
        this.rating = rating;
    }

    public String getComment() {
        return comment;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }

    public LocalDate getReviewDate() {
        return reviewDate;
    }

    public void setReviewDate(LocalDate reviewDate) {
        this.reviewDate = reviewDate;
    }

    @Override
    public String toDisplayString() {
        return "[" + id + "] carte=" + bookId + ", membru=" + memberId
                + ", rating=" + rating + "/5: " + comment;
    }
}

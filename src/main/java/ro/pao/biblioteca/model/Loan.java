package ro.pao.biblioteca.model;

import ro.pao.biblioteca.enums.LoanStatus;
import ro.pao.biblioteca.interfaces.Printable;

import java.time.LocalDate;

public class Loan implements Printable {
    private int id;
    private int memberId;
    private int bookId;
    private LocalDate loanDate;
    private LocalDate dueDate;
    private LocalDate returnDate;
    private LoanStatus status;

    public Loan() {
    }

    public Loan(int id, int memberId, int bookId, LocalDate loanDate, LocalDate dueDate,
                LocalDate returnDate, LoanStatus status) {
        this.id = id;
        this.memberId = memberId;
        this.bookId = bookId;
        this.loanDate = loanDate;
        this.dueDate = dueDate;
        this.returnDate = returnDate;
        this.status = status;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getMemberId() {
        return memberId;
    }

    public void setMemberId(int memberId) {
        this.memberId = memberId;
    }

    public int getBookId() {
        return bookId;
    }

    public void setBookId(int bookId) {
        this.bookId = bookId;
    }

    public LocalDate getLoanDate() {
        return loanDate;
    }

    public void setLoanDate(LocalDate loanDate) {
        this.loanDate = loanDate;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public void setDueDate(LocalDate dueDate) {
        this.dueDate = dueDate;
    }

    public LocalDate getReturnDate() {
        return returnDate;
    }

    public void setReturnDate(LocalDate returnDate) {
        this.returnDate = returnDate;
    }

    public LoanStatus getStatus() {
        return status;
    }

    public void setStatus(LoanStatus status) {
        this.status = status;
    }

    @Override
    public String toDisplayString() {
        return "[" + id + "] membru=" + memberId + ", carte=" + bookId
                + ", " + loanDate + " -> " + dueDate
                + (returnDate != null ? ", returnat=" + returnDate : "")
                + ", status=" + status;
    }
}

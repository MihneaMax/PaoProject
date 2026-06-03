package ro.pao.biblioteca.model;

import ro.pao.biblioteca.interfaces.Calculable;
import ro.pao.biblioteca.interfaces.Printable;

import java.time.LocalDate;

public class Fine implements Printable, Calculable {
    private static final double DAILY_RATE = 2.5;

    private int id;
    private int loanId;
    private int memberId;
    private int overdueDays;
    private boolean paid;
    private LocalDate issuedDate;

    public Fine() {
    }

    public Fine(int id, int loanId, int memberId, int overdueDays, boolean paid, LocalDate issuedDate) {
        this.id = id;
        this.loanId = loanId;
        this.memberId = memberId;
        this.overdueDays = overdueDays;
        this.paid = paid;
        this.issuedDate = issuedDate;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getLoanId() {
        return loanId;
    }

    public void setLoanId(int loanId) {
        this.loanId = loanId;
    }

    public int getMemberId() {
        return memberId;
    }

    public void setMemberId(int memberId) {
        this.memberId = memberId;
    }

    public int getOverdueDays() {
        return overdueDays;
    }

    public void setOverdueDays(int overdueDays) {
        this.overdueDays = overdueDays;
    }

    public boolean isPaid() {
        return paid;
    }

    public void setPaid(boolean paid) {
        this.paid = paid;
    }

    public LocalDate getIssuedDate() {
        return issuedDate;
    }

    public void setIssuedDate(LocalDate issuedDate) {
        this.issuedDate = issuedDate;
    }

    @Override
    public double calculate() {
        return overdueDays * DAILY_RATE;
    }

    @Override
    public String toDisplayString() {
        return "[" + id + "] imprumut=" + loanId + ", membru=" + memberId
                + ", zile=" + overdueDays + ", suma=" + String.format("%.2f", calculate())
                + " RON, platit=" + paid;
    }
}

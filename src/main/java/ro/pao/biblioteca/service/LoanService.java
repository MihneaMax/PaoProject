package ro.pao.biblioteca.service;

import ro.pao.biblioteca.dao.BookDao;
import ro.pao.biblioteca.dao.LoanDao;
import ro.pao.biblioteca.dao.MemberDao;
import ro.pao.biblioteca.enums.LoanStatus;
import ro.pao.biblioteca.exception.NotFoundException;
import ro.pao.biblioteca.model.Fine;
import ro.pao.biblioteca.model.Loan;
import ro.pao.biblioteca.model.LibraryItem;
import ro.pao.biblioteca.model.Member;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

public class LoanService {
    private static final int LOAN_DAYS = 14;

    private final LoanDao loanDao = new LoanDao();
    private final BookDao bookDao = new BookDao();
    private final MemberDao memberDao = new MemberDao();
    private final AuditService audit = AuditService.getInstance();

    public int createLoan(int memberId, int bookId) throws SQLException, NotFoundException {
        Member member = memberDao.findById(memberId);
        if (member == null) {
            throw new NotFoundException("Membrul cu id " + memberId + " nu exista.");
        }
        LibraryItem book = bookDao.findById(bookId);
        if (book == null) {
            throw new NotFoundException("Cartea cu id " + bookId + " nu exista.");
        }
        if (!book.isAvailable()) {
            throw new NotFoundException("Cartea nu este disponibila pentru imprumut.");
        }
        int activeLoans = loanDao.countActiveByMember(memberId);
        if (activeLoans >= member.getMaxLoans()) {
            throw new NotFoundException("Membrul a atins limita de " + member.getMaxLoans() + " imprumuturi active.");
        }

        LocalDate today = LocalDate.now();
        Loan loan = new Loan(0, memberId, bookId, today, today.plusDays(LOAN_DAYS), null, LoanStatus.ACTIVE);
        int id = loanDao.insert(loan);
        bookDao.setAvailability(bookId, false);
        audit.log("creeaza_imprumut");
        return id;
    }

    public void returnBook(int loanId) throws SQLException, NotFoundException {
        Loan loan = loanDao.findById(loanId);
        if (loan == null) {
            throw new NotFoundException("Imprumutul cu id " + loanId + " nu exista.");
        }
        if (loan.getStatus() == LoanStatus.RETURNED) {
            throw new NotFoundException("Cartea a fost deja returnata.");
        }

        LocalDate today = LocalDate.now();
        loan.setReturnDate(today);
        loan.setStatus(LoanStatus.RETURNED);
        loanDao.update(loan);
        bookDao.setAvailability(loan.getBookId(), true);
        audit.log("returneaza_carte");
    }

    public List<Loan> listActiveLoans() throws SQLException {
        audit.log("listeaza_imprumuturi_active");
        return new ArrayList<>(loanDao.findActive());
    }

    public List<Loan> markOverdueLoans() throws SQLException {
        List<Loan> overdue = new ArrayList<>();
        for (Loan loan : loanDao.findActive()) {
            if (loan.getDueDate().isBefore(LocalDate.now())) {
                loan.setStatus(LoanStatus.OVERDUE);
                loanDao.update(loan);
                overdue.add(loan);
            }
        }
        audit.log("marcheaza_imprumuturi_intarziate");
        return overdue;
    }

    public Fine calculateFine(int loanId) throws SQLException, NotFoundException {
        Loan loan = loanDao.findById(loanId);
        if (loan == null) {
            throw new NotFoundException("Imprumutul cu id " + loanId + " nu exista.");
        }
        LocalDate reference = loan.getReturnDate() != null ? loan.getReturnDate() : LocalDate.now();
        long days = ChronoUnit.DAYS.between(loan.getDueDate(), reference);
        int overdueDays = (int) Math.max(0, days);

        Fine fine = new Fine(0, loanId, loan.getMemberId(), overdueDays, false, LocalDate.now());
        audit.log("calculeaza_amenda");
        return fine;
    }
}

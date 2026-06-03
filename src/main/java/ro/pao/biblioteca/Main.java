package ro.pao.biblioteca;

import ro.pao.biblioteca.db.DatabaseManager;
import ro.pao.biblioteca.enums.ItemFormat;
import ro.pao.biblioteca.enums.MemberType;
import ro.pao.biblioteca.exception.InvalidInputException;
import ro.pao.biblioteca.exception.NotFoundException;
import ro.pao.biblioteca.interfaces.Printable;
import ro.pao.biblioteca.model.*;
import ro.pao.biblioteca.service.*;
import ro.pao.biblioteca.util.InputValidator;

import java.util.List;
import java.util.Map;
import java.util.Scanner;
import java.util.Set;

public class Main {
    private final Scanner scanner = new Scanner(System.in);
    private final AuthorService authorService = new AuthorService();
    private final BookService bookService = new BookService();
    private final MemberService memberService = new MemberService();
    private final CategoryService categoryService = new CategoryService();
    private final LoanService loanService = new LoanService();
    private final ReviewService reviewService = new ReviewService();

    public static void main(String[] args) {
        DatabaseManager.getInstance();
        new Main().run();
    }

    private void run() {
        boolean running = true;
        while (running) {
            printMenu();
            System.out.print("Optiune: ");
            String choice = scanner.nextLine().trim();
            try {
                running = handleChoice(choice);
            } catch (InvalidInputException e) {
                System.out.println("Input invalid: " + e.getMessage());
            } catch (NotFoundException e) {
                System.out.println("Eroare: " + e.getMessage());
            } catch (Exception e) {
                System.out.println("Eroare sistem: " + e.getMessage());
            }
            System.out.println();
        }
        System.out.println("La revedere!");
    }

    private void printMenu() {
        System.out.println("=== BIBLIOTECA DIGITALA - PAO 2026 ===");
        System.out.println(" 1. Adauga autor");
        System.out.println(" 2. Adauga membru");
        System.out.println(" 3. Adauga categorie");
        System.out.println(" 4. Adauga carte fizica");
        System.out.println(" 5. Adauga eBook");
        System.out.println(" 6. Cauta carte dupa titlu");
        System.out.println(" 7. Filtreaza carti dupa categorie");
        System.out.println(" 8. Listeaza carti disponibile (Set)");
        System.out.println(" 9. Creeaza imprumut");
        System.out.println("10. Returneaza carte");
        System.out.println("11. Listeaza imprumuturi active");
        System.out.println("12. Adauga recenzie");
        System.out.println("13. Raport top autori (TreeMap)");
        System.out.println("14. Autori sortati (TreeSet)");
        System.out.println("15. Calculeaza amenda imprumut");
        System.out.println("16. Actualizeaza membru");
        System.out.println("17. Sterge carte");
        System.out.println("18. Listeaza tot (autori, membri, carti)");
        System.out.println("19. Rating mediu carte");
        System.out.println("20. Marcheaza imprumuturi intarziate");
        System.out.println(" 0. Iesire");
    }

    private boolean handleChoice(String choice) throws Exception {
        return switch (choice) {
            case "1" -> { addAuthor(); yield true; }
            case "2" -> { addMember(); yield true; }
            case "3" -> { addCategory(); yield true; }
            case "4" -> { addPhysicalBook(); yield true; }
            case "5" -> { addEBook(); yield true; }
            case "6" -> { searchBooks(); yield true; }
            case "7" -> { filterByCategory(); yield true; }
            case "8" -> { listAvailable(); yield true; }
            case "9" -> { createLoan(); yield true; }
            case "10" -> { returnLoan(); yield true; }
            case "11" -> { listActiveLoans(); yield true; }
            case "12" -> { addReview(); yield true; }
            case "13" -> { reportTopAuthors(); yield true; }
            case "14" -> { listSortedAuthors(); yield true; }
            case "15" -> { calculateFine(); yield true; }
            case "16" -> { updateMember(); yield true; }
            case "17" -> { deleteBook(); yield true; }
            case "18" -> { listAll(); yield true; }
            case "19" -> { averageRating(); yield true; }
            case "20" -> { markOverdue(); yield true; }
            case "0" -> false;
            default -> {
                System.out.println("Optiune invalida. Incercati din nou.");
                yield true;
            }
        };
    }

    private void addAuthor() throws Exception {
        System.out.print("Nume: ");
        String name = InputValidator.requireNonBlank(scanner.nextLine(), "Nume");
        System.out.print("Email: ");
        String email = InputValidator.requireNonBlank(scanner.nextLine(), "Email");
        System.out.print("Nationalitate: ");
        String nat = InputValidator.requireNonBlank(scanner.nextLine(), "Nationalitate");
        System.out.print("An nastere: ");
        int year = InputValidator.parsePositiveInt(scanner.nextLine(), "An nastere");

        Author author = new Author(0, name, email, nat, year);
        int id = authorService.addAuthor(author);
        System.out.println("Autor adaugat cu id " + id);
    }

    private void addMember() throws Exception {
        System.out.print("Nume: ");
        String name = InputValidator.requireNonBlank(scanner.nextLine(), "Nume");
        System.out.print("Email: ");
        String email = InputValidator.requireNonBlank(scanner.nextLine(), "Email");
        System.out.print("Tip (STANDARD/PREMIUM/LIBRARIAN): ");
        MemberType type = MemberType.valueOf(InputValidator.requireNonBlank(scanner.nextLine(), "Tip").toUpperCase());

        Member member;
        if (type == MemberType.LIBRARIAN) {
            System.out.print("Departament: ");
            String dept = InputValidator.requireNonBlank(scanner.nextLine(), "Departament");
            member = new Librarian(0, name, email, dept);
        } else {
            System.out.print("Max imprumuturi: ");
            int max = InputValidator.parsePositiveInt(scanner.nextLine(), "Max imprumuturi");
            member = new Member(0, name, email, type, max);
        }
        int id = memberService.addMember(member);
        System.out.println("Membru adaugat cu id " + id);
    }

    private void addCategory() throws Exception {
        System.out.print("Nume categorie: ");
        String name = InputValidator.requireNonBlank(scanner.nextLine(), "Nume");
        System.out.print("Descriere: ");
        String desc = InputValidator.requireNonBlank(scanner.nextLine(), "Descriere");
        int id = categoryService.addCategory(new Category(0, name, desc));
        System.out.println("Categorie adaugata cu id " + id);
    }

    private void addPhysicalBook() throws Exception {
        System.out.print("Titlu: ");
        String title = InputValidator.requireNonBlank(scanner.nextLine(), "Titlu");
        System.out.print("ID autor: ");
        int authorId = InputValidator.parsePositiveInt(scanner.nextLine(), "ID autor");
        System.out.print("ID categorie: ");
        int catId = InputValidator.parsePositiveInt(scanner.nextLine(), "ID categorie");
        System.out.print("ID editor: ");
        int pubId = InputValidator.parsePositiveInt(scanner.nextLine(), "ID editor");
        System.out.print("An publicare: ");
        int year = InputValidator.parsePositiveInt(scanner.nextLine(), "An publicare");
        System.out.print("ISBN: ");
        String isbn = InputValidator.requireNonBlank(scanner.nextLine(), "ISBN");
        System.out.print("Pagini: ");
        int pages = InputValidator.parsePositiveInt(scanner.nextLine(), "Pagini");
        System.out.print("Raft: ");
        String shelf = InputValidator.requireNonBlank(scanner.nextLine(), "Raft");

        PhysicalBook book = new PhysicalBook(0, title, authorId, catId, pubId, year, true, isbn, pages, shelf);
        int id = bookService.addPhysicalBook(book);
        System.out.println("Carte fizica adaugata cu id " + id);
    }

    private void addEBook() throws Exception {
        System.out.print("Titlu: ");
        String title = InputValidator.requireNonBlank(scanner.nextLine(), "Titlu");
        System.out.print("ID autor: ");
        int authorId = InputValidator.parsePositiveInt(scanner.nextLine(), "ID autor");
        System.out.print("ID categorie: ");
        int catId = InputValidator.parsePositiveInt(scanner.nextLine(), "ID categorie");
        System.out.print("ID editor: ");
        int pubId = InputValidator.parsePositiveInt(scanner.nextLine(), "ID editor");
        System.out.print("An publicare: ");
        int year = InputValidator.parsePositiveInt(scanner.nextLine(), "An publicare");
        System.out.print("Format fisier (EPUB/PDF): ");
        String format = InputValidator.requireNonBlank(scanner.nextLine(), "Format");
        System.out.print("Marime MB: ");
        double size = InputValidator.parsePositiveDouble(scanner.nextLine(), "Marime");
        System.out.print("DRM (da/nu): ");
        boolean drm = scanner.nextLine().trim().equalsIgnoreCase("da");

        EBook book = new EBook(0, title, authorId, catId, pubId, year, true, format, size, drm);
        int id = bookService.addEBook(book);
        System.out.println("eBook adaugat cu id " + id);
    }

    private void searchBooks() throws Exception {
        System.out.print("Cuvant cheie titlu: ");
        String kw = InputValidator.requireNonBlank(scanner.nextLine(), "Cuvant cheie");
        printList(bookService.searchByTitle(kw));
    }

    private void filterByCategory() throws Exception {
        System.out.print("ID categorie: ");
        int catId = InputValidator.parsePositiveInt(scanner.nextLine(), "ID categorie");
        printList(bookService.filterByCategory(catId));
    }

    private void listAvailable() throws Exception {
        Set<String> titles = bookService.availableBookTitles();
        if (titles.isEmpty()) {
            System.out.println("Nicio carte disponibila.");
        } else {
            System.out.println("Carti disponibile (HashSet):");
            titles.forEach(t -> System.out.println(" - " + t));
        }
    }

    private void createLoan() throws Exception {
        System.out.print("ID membru: ");
        int memberId = InputValidator.parsePositiveInt(scanner.nextLine(), "ID membru");
        System.out.print("ID carte: ");
        int bookId = InputValidator.parsePositiveInt(scanner.nextLine(), "ID carte");
        int id = loanService.createLoan(memberId, bookId);
        System.out.println("Imprumut creat cu id " + id + " (14 zile).");
    }

    private void returnLoan() throws Exception {
        System.out.print("ID imprumut: ");
        int loanId = InputValidator.parsePositiveInt(scanner.nextLine(), "ID imprumut");
        loanService.returnBook(loanId);
        System.out.println("Carte returnata cu succes.");
    }

    private void listActiveLoans() throws Exception {
        printList(loanService.listActiveLoans());
    }

    private void addReview() throws Exception {
        System.out.print("ID carte: ");
        int bookId = InputValidator.parsePositiveInt(scanner.nextLine(), "ID carte");
        System.out.print("ID membru: ");
        int memberId = InputValidator.parsePositiveInt(scanner.nextLine(), "ID membru");
        System.out.print("Rating 1-5: ");
        int rating = InputValidator.parseRating(scanner.nextLine());
        System.out.print("Comentariu: ");
        String comment = InputValidator.requireNonBlank(scanner.nextLine(), "Comentariu");
        int id = reviewService.addReview(bookId, memberId, rating, comment);
        System.out.println("Recenzie adaugata cu id " + id);
    }

    private void reportTopAuthors() throws Exception {
        List<String> report = authorService.reportTopAuthorsFormatted();
        if (report.isEmpty()) {
            System.out.println("Niciun autor cu carti.");
        } else {
            System.out.println("Top autori:");
            report.forEach(System.out::println);
        }
    }

    private void listSortedAuthors() throws Exception {
        System.out.println("Autori sortati (TreeSet):");
        for (Author a : authorService.getAuthorsSorted()) {
            System.out.println(a.toDisplayString());
        }
    }

    private void calculateFine() throws Exception {
        System.out.print("ID imprumut: ");
        int loanId = InputValidator.parsePositiveInt(scanner.nextLine(), "ID imprumut");
        Fine fine = loanService.calculateFine(loanId);
        System.out.println(fine.toDisplayString());
    }

    private void updateMember() throws Exception {
        System.out.print("ID membru: ");
        int id = InputValidator.parsePositiveInt(scanner.nextLine(), "ID membru");
        Member member = memberService.getMember(id);
        System.out.print("Nume nou [" + member.getName() + "]: ");
        String name = scanner.nextLine().trim();
        if (!name.isBlank()) {
            member.setName(name);
        }
        System.out.print("Email nou [" + member.getEmail() + "]: ");
        String email = scanner.nextLine().trim();
        if (!email.isBlank()) {
            member.setEmail(email);
        }
        memberService.updateMember(member);
        System.out.println("Membru actualizat.");
    }

    private void deleteBook() throws Exception {
        System.out.print("ID carte: ");
        int id = InputValidator.parsePositiveInt(scanner.nextLine(), "ID carte");
        bookService.deleteBook(id);
        System.out.println("Carte stearsa.");
    }

    private void listAll() throws Exception {
        System.out.println("--- Autori ---");
        authorService.listAuthors().forEach(a -> System.out.println(a.toDisplayString()));
        System.out.println("--- Membri ---");
        memberService.listMembers().forEach(m -> System.out.println(m.toDisplayString()));
        System.out.println("--- Carti ---");
        bookService.listBooks().forEach(b -> System.out.println(b.toDisplayString()));
        System.out.println("--- Categorii (Map) ---");
        for (Map.Entry<Integer, Category> e : categoryService.getCategoryMap().entrySet()) {
            System.out.println(e.getValue().toDisplayString());
        }
    }

    private void averageRating() throws Exception {
        System.out.print("ID carte: ");
        int bookId = InputValidator.parsePositiveInt(scanner.nextLine(), "ID carte");
        double avg = reviewService.averageRating(bookId);
        System.out.printf("Rating mediu: %.2f%n", avg);
    }

    private void markOverdue() throws Exception {
        List<Loan> overdue = loanService.markOverdueLoans();
        if (overdue.isEmpty()) {
            System.out.println("Niciun imprumut intarziat.");
        } else {
            System.out.println("Imprumuturi marcate OVERDUE:");
            printList(overdue);
        }
    }

    private void printList(List<? extends Printable> items) {
        if (items.isEmpty()) {
            System.out.println("Lista goala.");
            return;
        }
        items.forEach(i -> System.out.println(i.toDisplayString()));
    }
}

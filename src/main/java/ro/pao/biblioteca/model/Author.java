package ro.pao.biblioteca.model;

public class Author extends Person implements Comparable<Author> {
    private String nationality;
    private int birthYear;

    public Author() {
        super();
    }

    public Author(int id, String name, String email, String nationality, int birthYear) {
        super(id, name, email);
        this.nationality = nationality;
        this.birthYear = birthYear;
    }

    public String getNationality() {
        return nationality;
    }

    public void setNationality(String nationality) {
        this.nationality = nationality;
    }

    public int getBirthYear() {
        return birthYear;
    }

    public void setBirthYear(int birthYear) {
        this.birthYear = birthYear;
    }

    @Override
    public String toDisplayString() {
        return super.toDisplayString() + " | " + nationality + ", n. " + birthYear;
    }

    @Override
    public int compareTo(Author other) {
        int byName = this.name.compareToIgnoreCase(other.name);
        if (byName != 0) {
            return byName;
        }
        return Integer.compare(this.id, other.id);
    }
}

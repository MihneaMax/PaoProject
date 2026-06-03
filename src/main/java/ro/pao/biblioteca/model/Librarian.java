package ro.pao.biblioteca.model;

import ro.pao.biblioteca.enums.MemberType;

public class Librarian extends Member {
    private String department;

    public Librarian() {
        super();
    }

    public Librarian(int id, String name, String email, String department) {
        super(id, name, email, MemberType.LIBRARIAN, 20);
        this.department = department;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    @Override
    public String toDisplayString() {
        return super.toDisplayString() + " | departament=" + department;
    }
}

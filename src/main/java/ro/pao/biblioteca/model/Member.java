package ro.pao.biblioteca.model;

import ro.pao.biblioteca.enums.MemberType;

public class Member extends Person {
    private MemberType memberType;
    private int maxLoans;

    public Member() {
        super();
    }

    public Member(int id, String name, String email, MemberType memberType, int maxLoans) {
        super(id, name, email);
        this.memberType = memberType;
        this.maxLoans = maxLoans;
    }

    public MemberType getMemberType() {
        return memberType;
    }

    public void setMemberType(MemberType memberType) {
        this.memberType = memberType;
    }

    public int getMaxLoans() {
        return maxLoans;
    }

    public void setMaxLoans(int maxLoans) {
        this.maxLoans = maxLoans;
    }

    @Override
    public String toDisplayString() {
        return super.toDisplayString() + " | tip=" + memberType + ", maxImprumuturi=" + maxLoans;
    }
}

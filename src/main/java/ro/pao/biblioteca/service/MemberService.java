package ro.pao.biblioteca.service;

import ro.pao.biblioteca.dao.MemberDao;
import ro.pao.biblioteca.exception.NotFoundException;
import ro.pao.biblioteca.model.Member;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class MemberService {
    private final MemberDao memberDao = new MemberDao();
    private final AuditService audit = AuditService.getInstance();

    public int addMember(Member member) throws SQLException {
        int id = memberDao.insert(member);
        member.setId(id);
        audit.log("adauga_membru");
        return id;
    }

    public Member getMember(int id) throws SQLException, NotFoundException {
        Member member = memberDao.findById(id);
        if (member == null) {
            throw new NotFoundException("Membrul cu id " + id + " nu exista.");
        }
        audit.log("citeste_membru");
        return member;
    }

    public List<Member> listMembers() throws SQLException {
        audit.log("listeaza_membri");
        return new ArrayList<>(memberDao.findAll());
    }

    public void updateMember(Member member) throws SQLException, NotFoundException {
        if (memberDao.findById(member.getId()) == null) {
            throw new NotFoundException("Membrul cu id " + member.getId() + " nu exista.");
        }
        memberDao.update(member);
        audit.log("actualizeaza_membru");
    }

    public void deleteMember(int id) throws SQLException, NotFoundException {
        if (!memberDao.delete(id)) {
            throw new NotFoundException("Membrul cu id " + id + " nu exista.");
        }
        audit.log("sterge_membru");
    }
}

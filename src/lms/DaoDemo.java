package lms;

import lms.dao.Database;
import lms.dao.ItemDAO;
import lms.dao.LoanDAO;
import lms.dao.MemberDAO;
import lms.exception.DataAccessException;
import lms.model.Book;
import lms.model.DVD;
import lms.model.Student;

public class DaoDemo {
    public static void main(String[] args) {
        Database.init();

        ItemDAO itemDAO = new ItemDAO();
        MemberDAO memberDAO = new MemberDAO();
        LoanDAO loanDAO = new LoanDAO();

        itemDAO.insert(new Book("B100", "Head First Java", "Kathy Sierra"));
        itemDAO.insert(new DVD("D100", "Databases 101", 90));
        memberDAO.insert(new Student("M100", "Amal Fernando"));

        System.out.println("--- items in the database ---");
        itemDAO.findAll().forEach(System.out::println);

        System.out.println("--- members in the database ---");
        memberDAO.findAll().forEach(System.out::println);

        loanDAO.recordLoan("B100", "M100");
        System.out.println("--- open loans ---");
        loanDAO.findOpenLoans().forEach(System.out::println);

        loanDAO.recordReturn("B100");
        System.out.println("open loans after return: " + loanDAO.findOpenLoans().size());

        System.out.println("--- history (JOIN) ---");
        loanDAO.history().forEach(r -> System.out.println(
                r.borrowedAt() + " | " + r.itemTitle() + " | " + r.memberName() + " | " + r.returnedAt()
        ));

        System.out.println("--- foreign key check: loan for a member that does not exist ---");
        try {
            loanDAO.recordLoan("B100", "M999");
        } catch (DataAccessException e) {
            System.out.println("Rejected: " + e.getMessage());
        }
    }
}
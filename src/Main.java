import lms.model.*;
import lms.service.Library;

public class Main {
    public static void main(String[] args) {
        Library library = new Library();

        Book book = new Book("B1", "Clean Code", "Robert C. Martin");
        DVD dvd = new DVD("D1", "Introduction to Algorithms", 120);
        Magazine mag = new Magazine("M1", "Software Weekly", 42);

        library.addItem(book);
        library.addItem(dvd);
        library.addItem(mag);

        Member student = new Student("S1", "Nadeesha Perera");
        Member staff = new Staff("T1", "Mr. Kasun Silva");

        library.addMember(student);
        library.addMember(staff);

        library.printAllLateFees(3);

        System.out.println("--- Loans ---");
        library.lend(book, student);
        library.lend(book, staff);
        library.lend(dvd, staff);
        library.lend(mag, staff);

        System.out.println("--- Reservations ---");
        library.reserveIfPossible(book, staff);
        library.reserveIfPossible(dvd, staff);

        library.printMembersByActivity();
    }
}
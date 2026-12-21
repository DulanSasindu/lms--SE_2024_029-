package lms;

import lms.model.Book;
import lms.model.DVD;
import lms.model.Student;
import lms.model.Staff;
import lms.service.Library;

public class Main {
    public static void main(String[] args) {
        Library library = new Library();

        // 1. Create and add Books and DVD (declared types choose the overload)
        Book b1 = new Book("B001", "Clean Code", "Robert C. Martin");
        Book b2 = new Book("B002", "Effective Java", "Joshua Bloch");
        DVD d1 = new DVD("D001", "Introduction to Algorithms", 120);

        library.addItem(b1);
        library.addItem(b2);
        library.addItem(d1);

        // 2. Add Members (Student and Staff)
        library.addMember(new Student("M001", "Nadeesha Perera"));
        library.addMember(new Staff("M002", "Mr. Kasun Silva"));

        // 3. Display items, members, and late fees (Polymorphism in action!)
        library.listItems();
        library.listMembers();
        library.printAllLateFees(3);

        // 4. Streaming check with instanceof
        library.streamIfPossible(d1);
        library.streamIfPossible(b1);

        // 5. Test validation (try/catch for invalid book creation)
        try {
            new Book("B003", "", "Some Author");
        } catch (IllegalArgumentException e) {
            System.out.println("Rejected invalid book: " + e.getMessage());
        }
    }
}
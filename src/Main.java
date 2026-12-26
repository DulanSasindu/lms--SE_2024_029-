import lms.exception.ItemNotAvailableException;
import lms.exception.MemberNotFoundException;
import lms.model.*;
import lms.service.Library;

public class Main {
    private static void attempt(Library library, String itemId, String memberId) {
        try {
            library.borrowItem(itemId, memberId);
        } catch (ItemNotAvailableException e) {
            System.out.println("Cannot borrow: " + e.getMessage());
        } catch (MemberNotFoundException e) {
            System.out.println("Unknown member: " + e.getMemberId());
        } finally {
            System.out.println("  (attempt finished: item " + itemId + ", member " + memberId + ")");
        }
    }

    public static void main(String[] args) {
        Library library = new Library();

        Book book1 = new Book("B001", "Clean Code", "Robert C. Martin");
        DVD dvd1 = new DVD("D001", "Introduction to Algorithms", 120);
        Magazine mag1 = new Magazine("M001", "Software Weekly", 42);

        library.addItem(book1);
        library.addItem(dvd1);
        library.addItem(mag1);

        Member student = new Student("M001", "Nadeesha Perera");
        Member staff = new Staff("M002", "Mr. Kasun Silva");

        library.addMember(student);
        library.addMember(staff);

        System.out.println("--- 1. Happy path ---");
        attempt(library, "B001", "M001");

        System.out.println("--- 2. Already on loan (checked exception) ---");
        attempt(library, "B001", "M002");

        System.out.println("--- 3. Unknown member (unchecked exception) ---");
        attempt(library, "D001", "M999");

        System.out.println("--- 4. Unknown item ---");
        attempt(library, "X404", "M001");

        System.out.println("--- 5. Returning something not on loan ---");
        try {
            library.returnItem("D001");
        } catch (ItemNotAvailableException e) {
            System.out.println("Cannot return: " + e.getMessage());
        }

        System.out.println("--- 6. Bad data (IllegalArgumentException) ---");
        try {
            new Book("B002", "", "Someone");
        } catch (IllegalArgumentException e) {
            System.out.println("Invalid book: " + e.getMessage());
        }

        System.out.println("--- 7. Student limit of 3 ---");
        Book book3 = new Book("B003", "Refactoring", "Martin Fowler");
        Book book4 = new Book("B004", "Head First Java", "Kathy Sierra");
        Book book5 = new Book("B005", "Effective Java", "Joshua Bloch");
        library.addItem(book3);
        library.addItem(book4);
        library.addItem(book5);

        attempt(library, "D001", "M001");
        attempt(library, "M001", "M001");
        attempt(library, "B003", "M001");
        attempt(library, "B004", "M001");

        System.out.println("--- 8. Return frees a slot ---");
        try {
            library.returnItem("B001");
        } catch (ItemNotAvailableException e) {
            System.out.println("Cannot return: " + e.getMessage());
        }
        attempt(library, "B004", "M001");
    }
}
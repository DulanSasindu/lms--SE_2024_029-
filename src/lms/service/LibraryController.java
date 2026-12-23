package lms.service;

import lms.exception.ItemNotAvailableException;
import lms.model.*;

import java.util.List;

public class LibraryController {
    private final Library library;

    public LibraryController(Library library) {
        this.library = library;
    }

    public void addItem(String type, String id, String title, String detail) {
        String cleanId = id == null ? "" : id.trim();
        String cleanTitle = title == null ? "" : title.trim();
        String cleanDetail = detail == null ? "" : detail.trim();

        if (cleanId.isEmpty() || cleanTitle.isEmpty()) {
            throw new IllegalArgumentException("ID and Title are required");
        }
        if (library.hasItem(cleanId)) {
            throw new IllegalArgumentException("An item with id '" + cleanId + "' already exists");
        }

        switch (type) {
            case "Book" -> library.addItem(new Book(cleanId, cleanTitle, cleanDetail));
            case "DVD" -> library.addItem(new DVD(cleanId, cleanTitle, parseWholeNumber(cleanDetail, "Duration")));
            case "Magazine" -> library.addItem(new Magazine(cleanId, cleanTitle, parseWholeNumber(cleanDetail, "Issue number")));
            default -> throw new IllegalArgumentException("Unknown item type: " + type);
        }
    }

    public void borrow(String itemId, String memberId) throws ItemNotAvailableException {
        library.borrowItem(itemId, memberId);
    }

    public void giveBack(String itemId) throws ItemNotAvailableException {
        library.returnItem(itemId);
    }

    public List<LibraryItem> getItems() {
        return library.getItems();
    }

    public List<Member> getMembers() {
        return library.getMembers();
    }

    private int parseWholeNumber(String text, String label) {
        try {
            return Integer.parseInt(text.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(label + " must be a whole number");
        }
    }
}
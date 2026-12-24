package lms.service;

import lms.exception.ItemNotAvailableException;
import lms.exception.MemberNotFoundException;
import lms.model.*;

import java.util.*;
import java.util.stream.Collectors;

public class Library {
    private final Repository<LibraryItem> items = new Repository<>(LibraryItem::getId);
    private final Repository<Member> members = new Repository<>(Member::getMemberId);

    public void addItem(LibraryItem item) {
        items.add(item);
    }

    public void addItem(Book book) {
        items.add(book);
    }

    public void addItem(DVD dvd) {
        items.add(dvd);
    }

    public void addMember(Member member) {
        members.add(member);
    }

    public boolean hasItem(String itemId) {
        return items.exists(itemId);
    }

    public Member findMember(String memberId) {
        return members.findById(memberId)
                .orElseThrow(() -> new MemberNotFoundException(memberId));
    }

    public LibraryItem findItem(String itemId) throws ItemNotAvailableException {
        Optional<LibraryItem> found = items.findById(itemId);
        if (found.isEmpty()) {
            throw new ItemNotAvailableException("No item with id '" + itemId + "'");
        }
        return found.get();
    }

    public void borrowItem(String itemId, String memberId) throws ItemNotAvailableException {
        Member member = findMember(memberId);
        LibraryItem item = findItem(itemId);
        item.loan(member);
    }

    public void returnItem(String itemId) throws ItemNotAvailableException {
        LibraryItem item = findItem(itemId);
        item.returnItem();
    }

    public void lend(Loanable thing, Member member) throws ItemNotAvailableException {
        thing.loan(member);
    }

    public void reserveIfPossible(LibraryItem item, Member member) {
        if (item instanceof Reservable r) {
            r.reserve(member);
        } else {
            System.out.println(item.getTitle() + " cannot be reserved.");
        }
    }

    public List<LibraryItem> getItems() {
        return items.findAll();
    }

    public List<Member> getMembers() {
        return members.findAll();
    }

    public void listItems() {
        System.out.println("--- Library Items ---");
        for (LibraryItem item : items.findAll()) {
            System.out.println(item);
        }
    }

    public void listMembers() {
        System.out.println("--- Members ---");
        for (Member member : members.findAll()) {
            System.out.println(member);
        }
    }

    public void printAllLateFees(int daysLate) {
        System.out.println("--- Late fees if " + daysLate + " day(s) late ---");
        for (LibraryItem item : items.findAll()) {
            System.out.println(item.getTitle() + ": " + item.calculateLateFee(daysLate));
        }
    }

    public void streamIfPossible(LibraryItem item) {
        if (item instanceof DVD dvd) {
            System.out.println("Streaming " + dvd.getTitle() + " (" + dvd.getDurationMinutes() + " min)");
        } else {
            System.out.println(item.getTitle() + " cannot be streamed.");
        }
    }

    public void printMembersByActivity() {
        System.out.println("--- Members ranked by activity ---");
        List<Member> sorted = members.findAll();
        Collections.sort(sorted);
        for (Member m : sorted) {
            System.out.println(m.getName() + " (" + m.getBorrowedCount() + " borrowed)");
        }
    }

    public List<LibraryItem> search(String text) {
        String q = text == null ? "" : text.trim().toLowerCase();
        if (q.isEmpty()) {
            return items.findAll();
        }
        return items.search(i ->
                i.getTitle().toLowerCase().contains(q)
                        || i.getId().toLowerCase().contains(q)
                        || (i instanceof Book b && b.getAuthor().toLowerCase().contains(q))
        );
    }

    public Map<String, Long> loansPerMember() {
        return items.findAll().stream()
                .filter(LibraryItem::isBorrowed)
                .filter(i -> i.getBorrower() != null)
                .collect(Collectors.groupingBy(
                        i -> i.getBorrower().getName(),
                        TreeMap::new,
                        Collectors.counting()
                ));
    }

    public List<LibraryItem> availableItems() {
        return items.findAll().stream()
                .filter(i -> !i.isBorrowed())
                .sorted(Comparator.comparing(LibraryItem::getTitle))
                .toList();
    }

    public List<String> borrowedBookTitlesSorted() {
        return items.findAll().stream()
                .filter(i -> i.isBorrowed() && i instanceof Book)
                .map(LibraryItem::getTitle)
                .sorted()
                .toList();
    }
}
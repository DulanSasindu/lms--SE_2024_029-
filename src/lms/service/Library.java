package lms.service;

import lms.exception.ItemNotAvailableException;
import lms.exception.MemberNotFoundException;
import lms.model.*;

import java.util.*;
import java.util.stream.Collectors;

public class Library {
    private final Repository<LibraryItem> items = new Repository<>(LibraryItem::getId);
    private final Repository<Member> members = new Repository<>(Member::getMemberId);

    public synchronized void addItem(LibraryItem item) {
        items.add(item);
    }

    public synchronized void addItem(Book book) {
        items.add(book);
    }

    public synchronized void addItem(DVD dvd) {
        items.add(dvd);
    }

    public synchronized void addMember(Member member) {
        members.add(member);
    }

    public synchronized boolean hasItem(String itemId) {
        return items.exists(itemId);
    }

    public synchronized Member findMember(String memberId) {
        return members.findById(memberId)
                .orElseThrow(() -> new MemberNotFoundException(memberId));
    }

    public synchronized LibraryItem findItem(String itemId) throws ItemNotAvailableException {
        Optional<LibraryItem> found = items.findById(itemId);
        if (found.isEmpty()) {
            throw new ItemNotAvailableException("No item with id '" + itemId + "'");
        }
        return found.get();
    }

    public synchronized void borrowItem(String itemId, String memberId) throws ItemNotAvailableException {
        Member member = findMember(memberId);
        LibraryItem item = findItem(itemId);
        item.loan(member);
    }

    public synchronized void returnItem(String itemId) throws ItemNotAvailableException {
        LibraryItem item = findItem(itemId);
        item.returnItem();
    }

    public synchronized void lend(Loanable thing, Member member) throws ItemNotAvailableException {
        thing.loan(member);
    }

    public synchronized void reserveIfPossible(LibraryItem item, Member member) {
        if (item instanceof Reservable r) {
            r.reserve(member);
        } else {
            System.out.println(item.getTitle() + " cannot be reserved.");
        }
    }

    public synchronized List<LibraryItem> getItems() {
        return items.findAll();
    }

    public synchronized List<Member> getMembers() {
        return members.findAll();
    }

    public synchronized void listItems() {
        System.out.println("--- Library Items ---");
        for (LibraryItem item : items.findAll()) {
            System.out.println(item);
        }
    }

    public synchronized void listMembers() {
        System.out.println("--- Members ---");
        for (Member member : members.findAll()) {
            System.out.println(member);
        }
    }

    public synchronized void printAllLateFees(int daysLate) {
        System.out.println("--- Late fees if " + daysLate + " day(s) late ---");
        for (LibraryItem item : items.findAll()) {
            System.out.println(item.getTitle() + ": " + item.calculateLateFee(daysLate));
        }
    }

    public synchronized void streamIfPossible(LibraryItem item) {
        if (item instanceof DVD dvd) {
            System.out.println("Streaming " + dvd.getTitle() + " (" + dvd.getDurationMinutes() + " min)");
        } else {
            System.out.println(item.getTitle() + " cannot be streamed.");
        }
    }

    public synchronized void printMembersByActivity() {
        System.out.println("--- Members ranked by activity ---");
        List<Member> sorted = members.findAll();
        Collections.sort(sorted);
        for (Member m : sorted) {
            System.out.println(m.getName() + " (" + m.getBorrowedCount() + " borrowed)");
        }
    }

    public synchronized List<LibraryItem> search(String text) {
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

    public synchronized Map<String, Long> loansPerMember() {
        return items.findAll().stream()
                .filter(LibraryItem::isBorrowed)
                .filter(i -> i.getBorrower() != null)
                .collect(Collectors.groupingBy(
                        i -> i.getBorrower().getName(),
                        TreeMap::new,
                        Collectors.counting()
                ));
    }

    public synchronized List<LibraryItem> availableItems() {
        return items.findAll().stream()
                .filter(i -> !i.isBorrowed())
                .sorted(Comparator.comparing(LibraryItem::getTitle))
                .toList();
    }

    public synchronized List<String> borrowedBookTitlesSorted() {
        return items.findAll().stream()
                .filter(i -> i.isBorrowed() && i instanceof Book)
                .map(LibraryItem::getTitle)
                .sorted()
                .toList();
    }
}
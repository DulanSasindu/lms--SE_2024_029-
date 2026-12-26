package lms.service;

import lms.dao.Database;
import lms.dao.ItemDAO;
import lms.dao.LoanDAO;
import lms.dao.MemberDAO;
import lms.exception.DataAccessException;
import lms.exception.ItemNotAvailableException;
import lms.model.*;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class LibraryController {
    private final ItemDAO itemDAO;
    private final MemberDAO memberDAO;
    private final LoanDAO loanDAO;

    public LibraryController() {
        this(new ItemDAO(), new MemberDAO(), new LoanDAO());
    }

    public LibraryController(ItemDAO itemDAO, MemberDAO memberDAO, LoanDAO loanDAO) {
        this.itemDAO = itemDAO;
        this.memberDAO = memberDAO;
        this.loanDAO = loanDAO;
        Database.init();
    }

    public synchronized void addItem(String type, String id, String title, String detail) {
        String cleanId = id == null ? "" : id.trim();
        String cleanTitle = title == null ? "" : title.trim();
        String cleanDetail = detail == null ? "" : detail.trim();

        if (cleanId.isEmpty() || cleanTitle.isEmpty()) {
            throw new IllegalArgumentException("ID and Title are required");
        }

        boolean exists = itemDAO.findAll().stream()
                .anyMatch(item -> item.getId().equalsIgnoreCase(cleanId));
        if (exists) {
            throw new IllegalArgumentException("An item with id '" + cleanId + "' already exists");
        }

        LibraryItem item = switch (type) {
            case "Book" -> new Book(cleanId, cleanTitle, cleanDetail);
            case "DVD" -> new DVD(cleanId, cleanTitle, parseWholeNumber(cleanDetail, "Duration"));
            case "Magazine" -> new Magazine(cleanId, cleanTitle, parseWholeNumber(cleanDetail, "Issue number"));
            default -> throw new IllegalArgumentException("Unknown item type: " + type);
        };

        try {
            itemDAO.insert(item);
        } catch (DataAccessException e) {
            throw new IllegalStateException("Could not save item: " + e.getMessage(), e);
        }
    }

    public synchronized void addMember(String id, String name, String type) {
        String cleanId = id == null ? "" : id.trim();
        String cleanName = name == null ? "" : name.trim();
        if (cleanId.isEmpty() || cleanName.isEmpty()) {
            throw new IllegalArgumentException("Member ID and Name are required");
        }

        boolean exists = memberDAO.findAll().stream()
                .anyMatch(m -> m.getMemberId().equalsIgnoreCase(cleanId));
        if (exists) {
            throw new IllegalArgumentException("A member with id '" + cleanId + "' already exists");
        }

        Member member = switch (type) {
            case "Staff" -> new Staff(cleanId, cleanName);
            case "Student" -> new Student(cleanId, cleanName);
            default -> throw new IllegalArgumentException("Unknown member type: " + type);
        };

        try {
            memberDAO.insert(member);
        } catch (DataAccessException e) {
            throw new IllegalStateException("Could not add member: " + e.getMessage(), e);
        }
    }

    public synchronized void borrow(String itemId, String memberId) throws ItemNotAvailableException {
        String cleanItemId = itemId == null ? "" : itemId.trim();
        String cleanMemberId = memberId == null ? "" : memberId.trim();

        if (cleanItemId.isEmpty() || cleanMemberId.isEmpty()) {
            throw new IllegalArgumentException("Item ID and Member ID are required");
        }

        boolean alreadyOnLoan = loanDAO.findOpenLoans().stream()
                .anyMatch(loan -> loan.itemId().equals(cleanItemId));
        if (alreadyOnLoan) {
            throw new ItemNotAvailableException("Item '" + cleanItemId + "' is already on loan");
        }

        try {
            loanDAO.recordLoan(cleanItemId, cleanMemberId);
        } catch (DataAccessException e) {
            throw new ItemNotAvailableException("Could not borrow item '" + cleanItemId + "': " + e.getMessage());
        }
    }

    public synchronized void giveBack(String itemId) throws ItemNotAvailableException {
        String cleanItemId = itemId == null ? "" : itemId.trim();
        if (cleanItemId.isEmpty()) {
            throw new IllegalArgumentException("Item ID is required");
        }

        boolean openLoanExists = loanDAO.findOpenLoans().stream()
                .anyMatch(loan -> loan.itemId().equals(cleanItemId));
        if (!openLoanExists) {
            throw new ItemNotAvailableException("Item '" + cleanItemId + "' is not currently on loan");
        }

        try {
            loanDAO.recordReturn(cleanItemId);
        } catch (DataAccessException e) {
            throw new IllegalStateException("Could not return item '" + cleanItemId + "': " + e.getMessage(), e);
        }
    }

    public synchronized int countOverdue() {
        int days = Integer.getInteger("lms.loan.days", 14);
        return loanDAO.countOverdue(days);
    }

    public List<LibraryItem> getItems() {
        return itemDAO.findAll();
    }

    public List<Member> getMembers() {
        return memberDAO.findAll();
    }

    public List<LoanDAO.OpenLoan> getOpenLoans() {
        return loanDAO.findOpenLoans();
    }

    public List<LoanDAO.LoanHistoryRow> loanHistory() {
        return loanDAO.history();
    }

    public List<LibraryItem> search(String text) {
        List<LibraryItem> all = itemDAO.findAll();
        if (text == null || text.isBlank()) {
            return all;
        }
        String q = text.trim().toLowerCase();
        return all.stream()
                .filter(item -> item.getId().toLowerCase().contains(q)
                        || item.getTitle().toLowerCase().contains(q))
                .toList();
    }

    public String loanReport() {
        List<LibraryItem> items = itemDAO.findAll();
        List<Member> members = memberDAO.findAll();
        List<LoanDAO.OpenLoan> openLoans = loanDAO.findOpenLoans();

        Map<String, String> memberNamesById = new LinkedHashMap<>();
        for (Member m : members) {
            memberNamesById.put(m.getMemberId(), m.getName());
        }

        Map<String, Long> byMember = new LinkedHashMap<>();
        for (LoanDAO.OpenLoan loan : openLoans) {
            String memberName = memberNamesById.getOrDefault(loan.memberId(), loan.memberId());
            byMember.merge(memberName, 1L, Long::sum);
        }

        long onLoanCount = openLoans.size();
        long availableCount = Math.max(0, items.size() - onLoanCount);

        StringBuilder sb = new StringBuilder("Items currently on loan:\n");
        if (byMember.isEmpty()) {
            sb.append("  (none)\n");
        } else {
            byMember.forEach((name, count) ->
                    sb.append("  ").append(name).append(": ").append(count).append("\n")
            );
        }
        sb.append("\nAvailable: ").append(availableCount);

        List<String> borrowedItems = loanDAO.history().stream()
                .filter(r -> "(on loan)".equals(r.returnedAt()) || r.returnedAt() == null)
                .map(LoanDAO.LoanHistoryRow::itemTitle)
                .distinct()
                .sorted()
                .toList();

        if (!borrowedItems.isEmpty()) {
            sb.append("\nBorrowed items (A-Z): ").append(String.join(", ", borrowedItems));
        }
        return sb.toString();
    }

    private int parseWholeNumber(String text, String label) {
        try {
            return Integer.parseInt(text.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(label + " must be a whole number");
        }
    }
}
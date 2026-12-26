package lms;

import lms.dao.ItemDAO;
import lms.dao.LoanDAO;
import lms.dao.MemberDAO;
import lms.exception.DataAccessException;
import lms.exception.ItemNotAvailableException;
import lms.model.Book;
import lms.model.DVD;
import lms.model.LibraryItem;
import lms.model.Magazine;
import lms.model.Member;
import lms.model.Staff;
import lms.model.Student;
import lms.service.LibraryController;
import lms.service.OverdueChecker;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class GuiMain extends JFrame {
    private final LibraryController controller;

    private final JComboBox<String> typeCombo = new JComboBox<>(new String[]{"Book", "DVD", "Magazine"});
    private final JTextField idField = new JTextField(8);
    private final JTextField titleField = new JTextField(8);
    private final JTextField detailField = new JTextField(8);

    private final JTextField searchField = new JTextField(16);
    private final DefaultTableModel tableModel = new DefaultTableModel(
            new Object[]{"ID", "Title", "Type", "Detail", "Status"}, 0
    ) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(tableModel);

    private final JComboBox<MemberOption> memberCombo = new JComboBox<>();
    private final JLabel statusLabel = new JLabel("Ready");
    private final JLabel overdueLabel = new JLabel("Overdue (>14 days): 0");
    private final JProgressBar progressBar = new JProgressBar(0, 100);
    private JButton importBtn;

    public GuiMain(LibraryController controller) {
        super("Library Management System");
        this.controller = controller;

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(880, 460);
        setMinimumSize(new Dimension(780, 420));
        setLocationRelativeTo(null);

        buildLayout();
        refreshMembers();
        refreshItems(controller.getItems());
        startOverdueChecker();
    }

    private void buildLayout() {
        setLayout(new BorderLayout(6, 6));

        JLabel header = new JLabel("Library Management System", SwingConstants.CENTER);
        header.setFont(header.getFont().deriveFont(Font.BOLD, 16f));
        header.setBorder(BorderFactory.createEmptyBorder(6, 8, 2, 8));
        add(header, BorderLayout.NORTH);

        JPanel leftPanel = new JPanel();
        leftPanel.setLayout(new BoxLayout(leftPanel, BoxLayout.Y_AXIS));
        leftPanel.setBorder(BorderFactory.createEmptyBorder(2, 6, 2, 4));
        leftPanel.setPreferredSize(new Dimension(215, 0));
        leftPanel.setMaximumSize(new Dimension(215, Integer.MAX_VALUE));

        JPanel newItemPanel = new JPanel(new GridLayout(5, 2, 4, 4));
        newItemPanel.setBorder(BorderFactory.createTitledBorder("New item"));
        newItemPanel.add(new JLabel("Type:"));
        newItemPanel.add(typeCombo);
        newItemPanel.add(new JLabel("ID:"));
        newItemPanel.add(idField);
        newItemPanel.add(new JLabel("Title:"));
        newItemPanel.add(titleField);
        newItemPanel.add(new JLabel("Detail:"));
        newItemPanel.add(detailField);

        JButton addItemBtn = new JButton("Add Item");
        addItemBtn.addActionListener(e -> handleAddItem());
        newItemPanel.add(new JLabel());
        newItemPanel.add(addItemBtn);
        newItemPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, newItemPanel.getPreferredSize().height));

        JPanel libraryPanel = new JPanel(new GridLayout(4, 1, 0, 4));
        libraryPanel.setBorder(BorderFactory.createTitledBorder("Library"));

        JButton newMemberBtn = new JButton("New Member...");
        JButton loanReportBtn = new JButton("Loan Report");
        JButton loanHistoryBtn = new JButton("Loan History");
        importBtn = new JButton("Import Sample Books");

        newMemberBtn.addActionListener(e -> handleNewMember());
        loanReportBtn.addActionListener(e -> handleLoanReport());
        loanHistoryBtn.addActionListener(e -> handleLoanHistory());
        importBtn.addActionListener(e -> handleImportSampleBooks());

        libraryPanel.add(newMemberBtn);
        libraryPanel.add(loanReportBtn);
        libraryPanel.add(loanHistoryBtn);
        libraryPanel.add(importBtn);
        libraryPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, libraryPanel.getPreferredSize().height));

        leftPanel.add(newItemPanel);
        leftPanel.add(Box.createVerticalStrut(8));
        leftPanel.add(libraryPanel);
        add(leftPanel, BorderLayout.WEST);

        JPanel centerPanel = new JPanel(new BorderLayout(4, 4));
        centerPanel.setBorder(BorderFactory.createEmptyBorder(2, 4, 2, 6));

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        searchPanel.add(new JLabel("Search:"));
        searchPanel.add(searchField);
        JButton searchBtn = new JButton("Search");
        searchBtn.addActionListener(e -> refreshItems(controller.search(searchField.getText())));
        searchPanel.add(searchBtn);

        table.setRowHeight(20);
        table.setAutoResizeMode(JTable.AUTO_RESIZE_LAST_COLUMN);

        centerPanel.add(searchPanel, BorderLayout.NORTH);
        centerPanel.add(new JScrollPane(table), BorderLayout.CENTER);
        add(centerPanel, BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel(new BorderLayout(8, 0));
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(2, 6, 6, 6));

        progressBar.setStringPainted(true);
        progressBar.setPreferredSize(new Dimension(145, 20));

        JPanel leftStatus = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        leftStatus.add(statusLabel);
        leftStatus.add(overdueLabel);
        leftStatus.add(progressBar);
        bottomPanel.add(leftStatus, BorderLayout.WEST);

        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 4, 0));
        actionPanel.add(new JLabel("Member:"));
        actionPanel.add(memberCombo);

        JButton borrowBtn = new JButton("Borrow");
        JButton returnBtn = new JButton("Return");
        borrowBtn.addActionListener(e -> handleBorrow());
        returnBtn.addActionListener(e -> handleReturn());

        actionPanel.add(borrowBtn);
        actionPanel.add(returnBtn);
        bottomPanel.add(actionPanel, BorderLayout.EAST);

        add(bottomPanel, BorderLayout.SOUTH);
    }

    private void startOverdueChecker() {
        int days = Integer.getInteger("lms.loan.days", 14);
        OverdueChecker.start(controller, 3000, count ->
                SwingUtilities.invokeLater(() -> overdueLabel.setText("Overdue (>" + days + " days): " + count))
        );
    }

    private void handleImportSampleBooks() {
        importBtn.setEnabled(false);
        progressBar.setValue(0);
        progressBar.setString("Importing...");
        statusLabel.setText("Importing sample books...");

        ImportWorker worker = new ImportWorker(controller, progressBar, () -> {
            refreshItems(controller.getItems());
            importBtn.setEnabled(true);
            statusLabel.setText("Import finished");
        });
        worker.execute();
    }

    private void handleAddItem() {
        try {
            String type = (String) typeCombo.getSelectedItem();
            controller.addItem(type, idField.getText(), titleField.getText(), detailField.getText());
            idField.setText("");
            titleField.setText("");
            detailField.setText("");
            refreshItems(controller.getItems());
            statusLabel.setText("Item added");
        } catch (Exception ex) {
            showError("Cannot add item: " + ex.getMessage());
        }
    }

    private void handleNewMember() {
        JTextField memberIdField = new JTextField(10);
        JTextField memberNameField = new JTextField(16);
        JComboBox<String> memberTypeCombo = new JComboBox<>(new String[]{"Student", "Staff"});

        JPanel panel = new JPanel(new GridLayout(3, 2, 6, 6));
        panel.add(new JLabel("ID:"));
        panel.add(memberIdField);
        panel.add(new JLabel("Name:"));
        panel.add(memberNameField);
        panel.add(new JLabel("Type:"));
        panel.add(memberTypeCombo);

        int result = JOptionPane.showConfirmDialog(
                this, panel, "New Member", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE
        );
        if (result == JOptionPane.OK_OPTION) {
            try {
                controller.addMember(
                        memberIdField.getText(),
                        memberNameField.getText(),
                        (String) memberTypeCombo.getSelectedItem()
                );
                refreshMembers();
                statusLabel.setText("Member added");
            } catch (Exception ex) {
                showError("Cannot add member: " + ex.getMessage());
            }
        }
    }

    private void handleBorrow() {
        String itemId = getSelectedItemId();
        MemberOption member = (MemberOption) memberCombo.getSelectedItem();
        if (itemId == null || member == null) {
            showError("Select an item and a member first.");
            return;
        }
        try {
            controller.borrow(itemId, member.id());
            refreshItems(controller.getItems());
            statusLabel.setText(itemId + " borrowed by " + member.id());
        } catch (ItemNotAvailableException | RuntimeException ex) {
            showError(ex.getMessage());
        }
    }

    private void handleReturn() {
        String itemId = getSelectedItemId();
        if (itemId == null) {
            showError("Select an item to return.");
            return;
        }
        try {
            controller.giveBack(itemId);
            refreshItems(controller.getItems());
            statusLabel.setText(itemId + " returned");
        } catch (ItemNotAvailableException | RuntimeException ex) {
            showError(ex.getMessage());
        }
    }

    private void handleLoanReport() {
        JTextArea area = new JTextArea(controller.loanReport());
        area.setEditable(false);
        JOptionPane.showMessageDialog(this, new JScrollPane(area), "Loan Report", JOptionPane.INFORMATION_MESSAGE);
    }

    private void handleLoanHistory() {
        List<LoanDAO.LoanHistoryRow> rows = controller.loanHistory();
        DefaultTableModel historyModel = new DefaultTableModel(
                new Object[]{"Borrowed at", "Item", "Member", "Returned at"}, 0
        );
        for (LoanDAO.LoanHistoryRow r : rows) {
            historyModel.addRow(new Object[]{
                    r.borrowedAt(),
                    r.itemTitle(),
                    r.memberName(),
                    r.returnedAt() == null ? "(on loan)" : r.returnedAt()
            });
        }
        JTable historyTable = new JTable(historyModel);
        JScrollPane scroll = new JScrollPane(historyTable);
        scroll.setPreferredSize(new Dimension(620, 200));
        JOptionPane.showMessageDialog(this, scroll, "Loan History", JOptionPane.PLAIN_MESSAGE);
    }

    private String getSelectedItemId() {
        int row = table.getSelectedRow();
        return row < 0 ? null : String.valueOf(tableModel.getValueAt(row, 0));
    }

    private void refreshItems(List<LibraryItem> items) {
        Map<String, String> memberNames = new HashMap<>();
        for (Member m : controller.getMembers()) {
            memberNames.put(m.getMemberId(), m.getName());
        }

        Map<String, String> openLoanByItem = new HashMap<>();
        for (LoanDAO.OpenLoan loan : controller.getOpenLoans()) {
            openLoanByItem.put(loan.itemId(), memberNames.getOrDefault(loan.memberId(), loan.memberId()));
        }

        tableModel.setRowCount(0);
        for (LibraryItem item : items) {
            String type = item instanceof Book ? "Book" : item instanceof DVD ? "DVD" : "Magazine";
            String detail = item instanceof Book b ? b.getAuthor()
                    : item instanceof DVD d ? d.getDurationMinutes() + " min"
                    : "Issue " + ((Magazine) item).getIssueNumber();
            String borrower = openLoanByItem.get(item.getId());
            String status = borrower != null ? "On loan: " + borrower : "Available";
            tableModel.addRow(new Object[]{item.getId(), item.getTitle(), type, detail, status});
        }
    }

    private void refreshMembers() {
        memberCombo.removeAllItems();
        for (Member m : controller.getMembers()) {
            memberCombo.addItem(new MemberOption(m.getMemberId(), m.getName()));
        }
    }

    private void showError(String message) {
        statusLabel.setText(message);
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }

    private record MemberOption(String id, String name) {
        @Override
        public String toString() {
            return id + " - " + name;
        }
    }

    public static void main(String[] args) {
        LibraryController controller = new LibraryController();
        seedIfEmpty();

        SwingUtilities.invokeLater(() -> new GuiMain(controller).setVisible(true));
    }

    private static void seedIfEmpty() {
        ItemDAO itemDAO = new ItemDAO();
        MemberDAO memberDAO = new MemberDAO();

        if (itemDAO.findAll().isEmpty()) {
            safeInsertItem(itemDAO, new Book("B001", "Clean Code", "Robert C. Martin"));
            safeInsertItem(itemDAO, new Book("B002", "Refactoring", "Martin Fowler"));
            safeInsertItem(itemDAO, new DVD("D001", "Introduction to Algorithms", 120));
            safeInsertItem(itemDAO, new Magazine("G001", "Software Weekly", 42));
        }

        if (memberDAO.findAll().isEmpty()) {
            safeInsertMember(memberDAO, new Student("M001", "Nadeesha Perera"));
            safeInsertMember(memberDAO, new Staff("M002", "Mr. Kasun Silva"));
        }
    }

    private static void safeInsertItem(ItemDAO dao, LibraryItem item) {
        try {
            dao.insert(item);
        } catch (DataAccessException ignored) {
        }
    }

    private static void safeInsertMember(MemberDAO dao, Member member) {
        try {
            dao.insert(member);
        } catch (DataAccessException ignored) {
        }
    }
}
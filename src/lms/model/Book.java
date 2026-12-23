package lms.model;

public class Book extends LibraryItem implements Reservable {
    private String author;
    private Member reservedBy;

    public Book(String id, String title, String author) {
        super(id, title);
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("Title cannot be blank");
        }
        this.author = author;
        this.reservedBy = null;
    }

    public String getAuthor() {
        return author;
    }

    @Override
    public double calculateLateFee(int daysLate) {
        return daysLate * 10.0;
    }

    @Override
    public void reserve(Member member) {
        if (reservedBy != null) {
            System.out.println(getTitle() + " is already reserved for " + reservedBy.getName());
            return;
        }
        reservedBy = member;
        System.out.println(getTitle() + " reserved for " + member.getName());
    }

    @Override
    public void cancelReservation() {
        if (reservedBy != null) {
            System.out.println("Reservation cancelled for " + getTitle());
            reservedBy = null;
        }
    }

    @Override
    public boolean isReserved() {
        return reservedBy != null;
    }
}
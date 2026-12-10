package smap.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/** A service request (one ticket) submitted by a logged-in student. */
public class Request {

    public enum Status { PENDING, SERVED }

    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("MMM d, h:mm:ss a");

    private final String ticketNo;
    private final String category;
    private final String studentName;
    private final String username;
    private final String details;
    private final LocalDateTime submittedAt;
    private Status status = Status.PENDING;
    private LocalDateTime servedAt;

    public Request(String ticketNo, String category, String studentName, String username,
                   String details, LocalDateTime submittedAt) {
        this.ticketNo = ticketNo;
        this.category = category;
        this.studentName = studentName;
        this.username = username;
        this.details = details;
        this.submittedAt = submittedAt;
    }

    public String getTicketNo() { return ticketNo; }
    public String getCategory() { return category; }
    public String getStudentName() { return studentName; }
    public String getUsername() { return username; }
    public String getDetails() { return details; }
    public LocalDateTime getSubmittedAt() { return submittedAt; }
    public Status getStatus() { return status; }
    public LocalDateTime getServedAt() { return servedAt; }

    public String getSubmittedText() {
        return submittedAt.format(TIME_FORMAT);
    }

    public void markServed(LocalDateTime time) {
        this.status = Status.SERVED;
        this.servedAt = time;
    }

    /** Key used by the hash table to find an identical pending request of the same student. */
    public String duplicateKey() {
        return duplicateKey(username, category, details);
    }

    public static String duplicateKey(String username, String category, String details) {
        return username + "|" + category + "|" + details.trim().toLowerCase().replaceAll("\\s+", " ");
    }
}

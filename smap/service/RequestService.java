package smap.service;

import smap.ds.DynamicArray;
import smap.ds.HashTable;
import smap.ds.LinkedQueue;
import smap.model.Request;
import smap.model.UserAccount;

import java.time.LocalDateTime;

/**
 * Service-request logic (validation, FIFO queue, duplicate check, serving).
 *
 * Storage: requests are kept in memory only, inside ONE running copy of the
 * application on ONE computer. They are lost when the application is closed.
 * There is no network sharing between computers in the current version.
 *
 * Duplicate policy: the same student may not have two PENDING requests with the
 * same department and the same details (checked with the group's HashTable).
 * Different students may submit the same details. After a request is served,
 * the student may submit it again.
 */
public class RequestService {

    public static final String PLACEHOLDER = "-- Select a department --";
    public static final String[] CATEGORIES = {"Registrar", "Guidance", "Clinic", "Facility Maintenance"};
    public static final int MIN_DETAILS = 5;
    public static final int MAX_DETAILS = 300;

    private final LinkedQueue<Request> queue = new LinkedQueue<>();
    private final HashTable<Request> pendingIndex = new HashTable<>();
    private final DynamicArray<Request> served = new DynamicArray<>();
    private int nextTicket = 1;

    /** Result of a submit or serve action. */
    public static final class Result {
        private final boolean success;
        private final String message;
        private final Request request;

        private Result(boolean success, String message, Request request) {
            this.success = success;
            this.message = message;
            this.request = request;
        }

        public boolean isSuccess() { return success; }
        public String getMessage() { return message; }
        public Request getRequest() { return request; }
    }

    /** Validates the input, then enqueues the request. Enqueue is O(1); duplicate check is expected O(1). */
    public Result submit(UserAccount user, String category, String details) {
        if (user == null) {
            return new Result(false, "Please log in before submitting a request.", null);
        }
        if (user.isStaff()) {
            return new Result(false, "Office staff accounts cannot submit student requests.", null);
        }
        if (category == null || category.equals(PLACEHOLDER) || !isValidCategory(category)) {
            return new Result(false, "Please select a valid department.", null);
        }
        String text = details == null ? "" : details.trim();
        if (text.isEmpty()) {
            return new Result(false, "Please enter your request details.", null);
        }
        if (text.length() < MIN_DETAILS) {
            return new Result(false, "Please describe your request in at least " + MIN_DETAILS + " characters.", null);
        }
        if (text.length() > MAX_DETAILS) {
            return new Result(false, "Request details must not exceed " + MAX_DETAILS
                    + " characters (you entered " + text.length() + ").", null);
        }
        String key = Request.duplicateKey(user.getUsername(), category, text);
        Request existing = pendingIndex.get(key);
        if (existing != null) {
            return new Result(false, "You already have the same pending request (ticket "
                    + existing.getTicketNo() + "). Please wait until it is served.", existing);
        }
        Request request = new Request(String.format("R-%04d", nextTicket++), category,
                user.getDisplayName(), user.getUsername(), text, LocalDateTime.now());
        queue.enqueue(request);
        pendingIndex.put(key, request);
        return new Result(true, "Request " + request.getTicketNo() + " was added to the queue. Position in line: "
                + queue.size() + ".", request);
    }

    /** Serves the request at the FRONT of the queue (staff only). O(1). */
    public Result serveNext(UserAccount user) {
        if (user == null || !user.isStaff()) {
            return new Result(false, "Only office staff can serve requests.", null);
        }
        if (queue.isEmpty()) {
            return new Result(false, "There are no pending requests to serve.", null);
        }
        Request request = queue.dequeue();
        request.markServed(LocalDateTime.now());
        pendingIndex.remove(request.duplicateKey());
        served.add(request);
        return new Result(true, "Served " + request.getTicketNo() + " (" + request.getStudentName()
                + ", " + request.getCategory() + ").", request);
    }

    private static boolean isValidCategory(String category) {
        for (String c : CATEGORIES) {
            if (c.equals(category)) {
                return true;
            }
        }
        return false;
    }

    /** Pending requests from front to rear (read-only copy for the table). O(n). */
    public DynamicArray<Request> pendingInOrder() {
        DynamicArray<Request> list = new DynamicArray<>(Math.max(1, queue.size()));
        for (Request r : queue) {
            list.add(r);
        }
        return list;
    }

    public DynamicArray<Request> servedHistory() {
        return served;
    }

    public Request peekNext() {
        return queue.isEmpty() ? null : queue.peek();
    }

    public int pendingCount() {
        return queue.size();
    }
}

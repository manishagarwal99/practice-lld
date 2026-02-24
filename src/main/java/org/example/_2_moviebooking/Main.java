package org.example._2_moviebooking;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Minimal Movie Ticket Booking System (single-file demo)
 * - In-memory repos
 * - Seat locking with TTL to prevent double-booking
 * - Simple payment simulation
 */
public class Main {

    // ===================== Enums =====================
    enum SeatType { REGULAR, PREMIUM, RECLINER }
    enum SeatStatus { AVAILABLE, LOCKED, BOOKED }
    enum BookingStatus { PENDING_PAYMENT, CONFIRMED, CANCELLED, EXPIRED }
    enum PaymentStatus { INITIATED, SUCCESS, FAILED }
    enum PaymentMethod { CARD, UPI, WALLET }

    // ===================== Entities =====================
    record User(int id, String name, String email) {}

    static class Movie {
        private final int id;
        private final String title;
        private final int durationMin;
        private final String language;
        private final String genre;

        public Movie(int id, String title, int durationMin, String language, String genre) {
            this.id = id; this.title = title; this.durationMin = durationMin;
            this.language = language; this.genre = genre;
        }
        public int getId() { return id; }
        public String getTitle() { return title; }
    }

    //cinema is theatre like inox, pvr
    static class Cinema {
        private final int id;
        private final String name;
        private final String location;
        private final List<Screen> screens = new ArrayList<>();

        public Cinema(int id, String name, String location) {
            this.id = id; this.name = name; this.location = location;
        }
        public int getId() { return id; }
        public String getName() { return name; }
        public String getLocation() { return location; }
        public List<Screen> getScreens() { return screens; }
        public void addScreen(Screen s) { screens.add(s); }
    }

    static class Screen {
        private final int id;
        private final String name;
        private final List<Seat> seats = new ArrayList<>();

        public Screen(int id, String name) { this.id = id; this.name = name; }
        public int getId() { return id; }
        public String getName() { return name; }
        public List<Seat> getSeats() { return seats; }
        public void addSeat(Seat seat) { seats.add(seat); }
    }

    static class Seat {
        private final int id;
        private final String row;
        private final int number;
        private final SeatType type;

        public Seat(int id, String row, int number, SeatType type) {
            this.id = id; this.row = row; this.number = number; this.type = type;
        }
        public int getId() { return id; }
        public String getLabel() { return row + number; }
        public SeatType getType() { return type; }
        @Override public String toString() { return getLabel() + " (" + type + ")"; }
    }

    static class Show {
        private final int id;
        private final Movie movie;
        private final Screen screen;
        private final LocalDateTime startTime;
        private final LocalDateTime endTime;

        // Per-seat status for this show
        private final Map<Integer, SeatStatus> seatStatus = new ConcurrentHashMap<>();

        public Show(int id, Movie movie, Screen screen, LocalDateTime startTime, LocalDateTime endTime) {
            this.id = id; this.movie = movie; this.screen = screen; this.startTime = startTime; this.endTime = endTime;
            // initialize seat statuses for this show
            for (Seat s : screen.getSeats()) {
                seatStatus.put(s.getId(), SeatStatus.AVAILABLE);
            }
        }

        public int getId() { return id; }
        public Movie getMovie() { return movie; }
        public Screen getScreen() { return screen; }
        public Map<Integer, SeatStatus> getSeatStatus() { return seatStatus; }

        public boolean markSeatStatus(int seatId, SeatStatus expectedCurrent, SeatStatus newStatus) {
            synchronized (seatStatus) {
                SeatStatus cur = seatStatus.get(seatId);
                if (cur == expectedCurrent) {
                    seatStatus.put(seatId, newStatus);
                    return true;
                }
                return false;
            }
        }
    }

    static class Payment {
        private final int id;
        private final double amount;
        private final PaymentMethod method;
        private PaymentStatus status;
        private String transactionRef;

        public Payment(int id, double amount, PaymentMethod method) {
            this.id = id; this.amount = amount; this.method = method; this.status = PaymentStatus.INITIATED;
        }
        public int getId() { return id; }
        public double getAmount() { return amount; }
        public PaymentMethod getMethod() { return method; }
        public PaymentStatus getStatus() { return status; }
        public void setStatus(PaymentStatus status) { this.status = status; }
        public String getTransactionRef() { return transactionRef; }
        public void setTransactionRef(String transactionRef) { this.transactionRef = transactionRef; }
    }

    static class Booking {
        private final int id;
        private final User user;
        private final Show show;
        private final List<Seat> seats;
        private final double totalAmount;
        private BookingStatus status;
        private final Payment payment;

        public Booking(int id, User user, Show show, List<Seat> seats, double totalAmount, BookingStatus status, Payment payment) {
            this.id = id; this.user = user; this.show = show; this.seats = seats;
            this.totalAmount = totalAmount; this.status = status; this.payment = payment;
        }
        public int getId() { return id; }
        public User getUser() { return user; }
        public Show getShow() { return show; }
        public List<Seat> getSeats() { return seats; }
        public BookingStatus getStatus() { return status; }
        public void setStatus(BookingStatus status) { this.status = status; }
        public Payment getPayment() { return payment; }

        @Override public String toString() {
            return "Booking#" + id + " " + user.name() + " -> " + show.getMovie().getTitle() +
                " seats=" + seats + " amount=" + totalAmount + " status=" + status;
        }
    }

    // ===================== In-memory Repositories =====================
    static class UserRepository {
        private static final Map<Integer, User> users = new ConcurrentHashMap<>();
        public static void add(User u) { users.put(u.id(), u); }
        public static User get(int id) { return users.get(id); }
    }

    static class MovieRepository {
        private static final Map<Integer, Movie> movies = new ConcurrentHashMap<>();
        public static void add(Movie m) { movies.put(m.getId(), m); }
        public static Movie get(int id) { return movies.get(id); }
    }

    static class CinemaRepository {
        private static final Map<Integer, Cinema> cinemas = new ConcurrentHashMap<>();
        public static void add(Cinema c) { cinemas.put(c.getId(), c); }
        public static Cinema get(int id) { return cinemas.get(id); }
    }

    static class ScreenRepository {
        private static final Map<Integer, Screen> screens = new ConcurrentHashMap<>();
        public static void add(Screen s) { screens.put(s.getId(), s); }
        public static Screen get(int id) { return screens.get(id); }
    }

    static class ShowRepository {
        private static final Map<Integer, Show> shows = new ConcurrentHashMap<>();
        public static void add(Show s) { shows.put(s.getId(), s); }
        public static Show get(int id) { return shows.get(id); }
    }

    static class BookingRepository {
        private static final Map<Integer, Booking> bookings = new ConcurrentHashMap<>();
        private static final AtomicInteger SEQ = new AtomicInteger(1);
        public static Booking save(Booking b) {
            bookings.put(b.getId(), b);
            return b;
        }
        public static int nextId() { return SEQ.getAndIncrement(); }
        public static Booking get(int id) { return bookings.get(id); }
    }

    static class PaymentRepository {
        private static final Map<Integer, Payment> payments = new ConcurrentHashMap<>();
        private static final AtomicInteger SEQ = new AtomicInteger(1000);
        public static Payment save(Payment p) { payments.put(p.getId(), p); return p; }
        public static int nextId() { return SEQ.getAndIncrement(); }
    }

    // ===================== Seat Lock Manager (with TTL) =====================
    static class SeatLockManager {
        record LockKey(int showId, int seatId) {
            @Override
            public boolean equals(Object o) {
                if (this == o) return true;
                if (!(o instanceof LockKey k)) return false;
                return showId == k.showId && seatId == k.seatId;
            }
        }

        static class LockEntry {
            final int userId;
            long expiresAtEpochMs;
            LockEntry(int userId, long expiresAt) { this.userId = userId; this.expiresAtEpochMs = expiresAt; }
        }

        private final Map<LockKey, LockEntry> locks = new ConcurrentHashMap<>();
        private final long defaultTtlMs;

        public SeatLockManager(long defaultTtlMs) {
            this.defaultTtlMs = defaultTtlMs;
            // background cleanup. If we dont use a daemon thread, the main app won't stop until we shutdown this ses manually
            //because its daemon, it shuts down automatically when the demo ends
            ScheduledExecutorService ses = Executors.newSingleThreadScheduledExecutor(r -> {
                Thread t = new Thread(r, "SeatLock-Cleanup"); t.setDaemon(true); return t;
            });
            ses.scheduleWithFixedDelay(this::cleanupExpired, 1, 1, TimeUnit.SECONDS);
        }

        public boolean tryLock(int showId, int seatId, int userId) {
            return tryLock(showId, seatId, userId, defaultTtlMs);
        }

        public boolean tryLock(int showId, int seatId, int userId, long ttlMs) {
            LockKey key = new LockKey(showId, seatId);
            long now = System.currentTimeMillis();
            locks.compute(key, (k, existing) -> {
                if (existing == null || existing.expiresAtEpochMs <= now) {
                    return new LockEntry(userId, now + ttlMs);
                }
                if (existing.userId == userId) {
                    // refresh own lock
                    existing.expiresAtEpochMs = now + ttlMs;
                    return existing;
                }
                // locked by someone else; keep as is
                return existing;
            });
            LockEntry le = locks.get(key);
            return le != null && le.userId == userId;
        }

        public boolean isLockedByOther(int showId, int seatId, int userId) {
            LockEntry le = locks.get(new LockKey(showId, seatId));
            long now = System.currentTimeMillis();
            return le != null && le.expiresAtEpochMs > now && le.userId != userId;
        }

        public void release(int showId, int seatId, int userId) {
            LockKey key = new LockKey(showId, seatId);
            locks.computeIfPresent(key, (k, le) -> (le.userId == userId ? null : le));
        }

        public void releaseAllForUserAndShow(int showId, int userId) {
            locks.entrySet().removeIf(e -> {
                LockKey k = e.getKey(); LockEntry v = e.getValue();
                return k.showId == showId && v.userId == userId;
            });
        }

        private void cleanupExpired() {
            long now = System.currentTimeMillis();
            locks.entrySet().removeIf(e -> e.getValue().expiresAtEpochMs <= now);
        }
    }

    // ===================== Payment Service (simulated) =====================
    static class PaymentService {
        public Payment pay(double amount, PaymentMethod method) {
            int pid = PaymentRepository.nextId();
            Payment p = new Payment(pid, amount, method);
            // Simulate success
            p.setStatus(PaymentStatus.SUCCESS);
            p.setTransactionRef("TXN-" + pid + "-" + System.currentTimeMillis());
            return PaymentRepository.save(p);
        }
    }

    // ===================== Booking Service =====================
    static class BookingService {
        private final SeatLockManager lockManager;
        private final PaymentService paymentService;

        public BookingService(SeatLockManager lockManager, PaymentService paymentService) {
            this.lockManager = lockManager;
            this.paymentService = paymentService;
        }

        /**
         * Try to lock all requested seats for the user.
         * If any lock fails, releases previously locked seats and throws.
         */
        public List<Seat> selectSeats(int userId, int showId, List<Integer> seatIds, long lockTtlMs) {
            Show show = ShowRepository.get(showId);
            if (show == null) throw new IllegalArgumentException("Invalid show");

            List<Seat> result = new ArrayList<>();
            List<Integer> acquired = new ArrayList<>();

            try {
                for (int seatId : seatIds) {
                    // check if already booked
                    SeatStatus cur = show.getSeatStatus().get(seatId);
                    if (cur == SeatStatus.BOOKED) {
                        throw new IllegalStateException("Seat already booked: " + seatId);
                    }
                    // try to lock
                    if (lockManager.isLockedByOther(showId, seatId, userId)) {
                        throw new IllegalStateException("Seat locked by another user: " + seatId);
                    }
                    boolean ok = lockManager.tryLock(showId, seatId, userId, lockTtlMs);
                    if (!ok) {
                        throw new IllegalStateException("Failed to acquire lock for seat: " + seatId);
                    }
                    acquired.add(seatId);
                    // mark status as LOCKED for UI visibility (optimistic)
                    show.markSeatStatus(seatId, SeatStatus.AVAILABLE, SeatStatus.LOCKED);
                }

                // Resolve seats
                for (Seat s : show.getScreen().getSeats()) {
                    if (seatIds.contains(s.getId())) result.add(s);
                }
                return result;
            } catch (RuntimeException e) {
                // rollback locks we grabbed
                for (int sid : acquired) {
                    lockManager.release(showId, sid, userId);
                    // If we set status to LOCKED optimistically, revert if still LOCKED
                    show.getSeatStatus().computeIfPresent(sid, (k, v) -> v == SeatStatus.LOCKED ? SeatStatus.AVAILABLE : v);
                }
                throw e;
            }
        }

        /**
         * Completes booking with payment; marks seats as BOOKED if payment succeeds.
         */
        public Booking checkoutAndPay(int userId, int showId, List<Integer> seatIds, PaymentMethod method, double pricePerSeat) {
            User user = UserRepository.get(userId);
            Show show = ShowRepository.get(showId);
            if (user == null || show == null) throw new IllegalArgumentException("Invalid user/show");

            // Validate locks are held by this user and seats not booked
            for (int sid : seatIds) {
                if (lockManager.isLockedByOther(showId, sid, userId)) {
                    throw new IllegalStateException("Seat currently locked by another user: " + sid);
                }
                SeatStatus cur = show.getSeatStatus().get(sid);
                if (cur == SeatStatus.BOOKED) throw new IllegalStateException("Seat already booked: " + sid);
            }

            List<Seat> seats = new ArrayList<>();
            for (Seat s : show.getScreen().getSeats()) {
                if (seatIds.contains(s.getId())) seats.add(s);
            }
            double total = seats.size() * pricePerSeat;

            // Create payment
            Payment payment = paymentService.pay(total, method);

            int bid = BookingRepository.nextId();
            Booking booking = new Booking(bid, user, show, seats, total, BookingStatus.PENDING_PAYMENT, payment);
            BookingRepository.save(booking);

            if (payment.getStatus() == PaymentStatus.SUCCESS) {
                // Mark seats BOOKED atomically
                synchronized (show.getSeatStatus()) {
                    for (Seat seat : seats) {
                        int sid = seat.getId();
                        SeatStatus cur = show.getSeatStatus().get(sid);
                        if (cur == SeatStatus.BOOKED) {
                            throw new IllegalStateException("Race detected: seat became BOOKED: " + sid);
                        }
                        show.getSeatStatus().put(sid, SeatStatus.BOOKED);
                        // release lock since it's booked now
                        lockManager.release(showId, sid, userId);
                    }
                }
                booking.setStatus(BookingStatus.CONFIRMED);
            } else {
                booking.setStatus(BookingStatus.CANCELLED);
                // release locks + revert to AVAILABLE
                for (Seat seat : seats) {
                    int sid = seat.getId();
                    lockManager.release(showId, sid, userId);
                    show.getSeatStatus().computeIfPresent(sid, (k, v) -> v == SeatStatus.LOCKED ? SeatStatus.AVAILABLE : v);
                }
            }
            return booking;
        }
    }

    // ===================== Demo =====================
    public static void main(String[] args) throws Exception {
        // Seed data
        User u1 = new User(1, "Manish", "manish@example.com");
        User u2 = new User(2, "Asha", "asha@example.com");
        UserRepository.add(u1); UserRepository.add(u2);

        Movie m1 = new Movie(101, "Inception", 148, "English", "Sci-Fi");
        MovieRepository.add(m1);

        Cinema c1 = new Cinema(201, "PVR City Mall", "Indore");
        Screen sc1 = new Screen(301, "Screen 1");
        // Create a few seats (A1..A4)
        sc1.addSeat(new Seat(401, "A", 1, SeatType.REGULAR));
        sc1.addSeat(new Seat(402, "A", 2, SeatType.REGULAR));
        sc1.addSeat(new Seat(403, "A", 3, SeatType.PREMIUM));
        sc1.addSeat(new Seat(404, "A", 4, SeatType.RECLINER));
        c1.addScreen(sc1);

        CinemaRepository.add(c1);
        ScreenRepository.add(sc1);

        Show show = new Show(501, m1, sc1,
            LocalDateTime.now().plusHours(2),
            LocalDateTime.now().plusHours(5));
        ShowRepository.add(show);

        // Services
        SeatLockManager lockManager = new SeatLockManager(5_000); // 5s lock TTL (for demo)
        PaymentService paymentService = new PaymentService();
        BookingService bookingService = new BookingService(lockManager, paymentService);

        // ===== Demo 1: Two users attempt to grab the SAME seat (A1 / id=401) =====
        System.out.println("== Demo 1: concurrent seat selection (same seat) ==");
        List<Integer> seatA1 = List.of(401);

        // User 1 selects A1
        try {
            List<Seat> s1 = bookingService.selectSeats(u1.id(), show.getId(), seatA1, 10_000);
            System.out.println("User1 locked seats: " + s1);
        } catch (Exception e) {
            System.out.println("User1 failed to select: " + e.getMessage());
        }

        // User 2 tries A1 while it's locked by User1
        try {
            List<Seat> s2 = bookingService.selectSeats(u2.id(), show.getId(), seatA1, 10_000);
            System.out.println("User2 locked seats: " + s2);
        } catch (Exception e) {
            System.out.println("User2 failed to select: " + e.getMessage());
        }

        // User 1 pays and confirms
        try {
            Booking b1 = bookingService.checkoutAndPay(u1.id(), show.getId(), seatA1, PaymentMethod.UPI, 250.0);
            System.out.println("Booking success: " + b1);
        } catch (Exception e) {
            System.out.println("User1 booking failed: " + e.getMessage());
        }

        // User 2 retries after User1 booked
        try {
            List<Seat> s2again = bookingService.selectSeats(u2.id(), show.getId(), seatA1, 10_000);
            System.out.println("User2 locked after booking? " + s2again);
        } catch (Exception e) {
            System.out.println("User2 retry failed: " + e.getMessage());
        }

        // ===== Demo 2: Two users book DIFFERENT seats successfully =====
        System.out.println("\n== Demo 2: two users different seats ==");
        List<Integer> u1Seats = List.of(402);
        List<Integer> u2Seats = List.of(403);

        try {
            bookingService.selectSeats(u1.id(), show.getId(), u1Seats, 10_000);
            bookingService.selectSeats(u2.id(), show.getId(), u2Seats, 10_000);
            Booking b1 = bookingService.checkoutAndPay(u1.id(), show.getId(), u1Seats, PaymentMethod.CARD, 200.0);
            Booking b2 = bookingService.checkoutAndPay(u2.id(), show.getId(), u2Seats, PaymentMethod.CARD, 300.0);
            System.out.println("U1 booking: " + b1);
            System.out.println("U2 booking: " + b2);
        } catch (Exception e) {
            System.out.println("Demo2 error: " + e.getMessage());
        }

        // ===== Show final seat statuses =====
        System.out.println("\n== Final Seat Statuses for Show " + show.getId() + " ==");
        show.getScreen().getSeats().forEach(seat -> {
            SeatStatus st = show.getSeatStatus().get(seat.getId());
            System.out.println(seat.getLabel() + " -> " + st);
        });

        // Keep app alive briefly so you can see background lock cleanup (not necessary in real app)
        Thread.sleep(1500);
    }
}


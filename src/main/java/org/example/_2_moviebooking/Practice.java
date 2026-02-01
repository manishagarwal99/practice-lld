package org.example._2_moviebooking;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ScheduledThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

public class Practice {

    static class Movie {
        int id;
        String name;
    }

    static class Theatre {
        int id;
        String name;
        String location;
        List<Screen> screens;
    }

    static class Screen {
        int id;
        int number;
        List<Seat> seats;
    }

    static class Seat {
        int id;
        int number;
        String seatDescription;
        String type = "RECLINER";

        Seat() {
            this.id = UUID.randomUUID().hashCode();
        }
    }

    enum Status {AVAILABLE, LOCKED, BOOKED}

    static class Show {
        int id;
        String startTime;
        String endTime;
        Movie movie;
        Screen screen;
        final Map<Integer, Status> seatStatus = new ConcurrentHashMap<>();

        Show(Movie movie, Screen screen) {
            this.movie = movie;
            this.screen = screen;
            for (Seat seat : screen.seats) {
                seatStatus.put(seat.id, Status.AVAILABLE);
            }
        }

        boolean markSeatStatus(int id, Status expected, Status updated) {
            synchronized (seatStatus) {
                Status curStatus = seatStatus.get(id);
                if (seatStatus.containsKey(id)) {
                    if (curStatus.equals(expected)) {
                        seatStatus.put(id, updated);
                        return true;
                    }
                } else {
                    System.out.println("Seat id not present");
                    return false;
                }
                System.out.println("Seat not in expected status");
                return false;
            }
        }
    }

    static class Booking {
        int id;
        Show show;
        List<Seat> seats;
        String user;
    }

    static class Payment {
        int id;
        private Booking booking;
        private final String method = "UPI";
        int amount;
    }

    class BookingService {
        Map<Integer, BlockingQueue> bookings = new ConcurrentHashMap<>();

        public void bookShow(int showId, List<Integer> selectedSeat) {

            //check if each seat is available
            //if booked, throw error
            //check if locked by other users
            //if yes, throw error
            //try to lock it
            //put a lock on the seats with a ttl
            //make them unavailable
            //create a booking and return the booking id
            //add locked seats to a list so that in case of any error, we can release the locks
            //if lock fails, throw error

        }

        public int makePayment(int bookingId) {
            return 0;
        }
    }

    record LKey(int showId, int seatId) {
        @Override
        public boolean equals(Object o) {
            if (!(o instanceof LKey lKey)) return false;
            return showId == lKey.showId && seatId == lKey.seatId;
        }
    }

    static class LEntry {
        int userId;
        long expireAtEpochMs;

        public LEntry(int userId, long defaultTtlMs) {
            this.userId = userId;
            this.expireAtEpochMs = defaultTtlMs;
        }
    }

    static class LockManager {

        private final Map<LKey, LEntry> locks = new ConcurrentHashMap<>();
        private final long defaultTtlMs;
        LockManager(long defaultTtlMs) {
            this.defaultTtlMs = defaultTtlMs;
            cleanupExpireLocks();
        }

        boolean isLockedByOther(int showId, int seatId) {
            LKey lKey = new LKey(showId, seatId);
            LEntry contains = locks.get(lKey);
            return contains==null || contains.expireAtEpochMs <= System.currentTimeMillis();
        }

        void cleanupExpireLocks() {
            new ScheduledThreadPoolExecutor(1).schedule(() -> {
                locks.entrySet().removeIf(
                    entry ->
                        entry.getValue().expireAtEpochMs <= System.currentTimeMillis());
            }, 1, TimeUnit.SECONDS);
        }

        boolean tryLock(int showId, int seatId, int userId) {
            LKey lKey = new LKey(showId, seatId);
            LEntry lEntry = new LEntry(userId, defaultTtlMs);

            locks.compute(lKey,
                (existingkey, exitingentry) -> {
                    long now = System.currentTimeMillis();
                    if (exitingentry == null || exitingentry.expireAtEpochMs <= now) {
                        return lEntry;
                    }
                    if(exitingentry.userId == userId){
                        exitingentry.expireAtEpochMs= now+defaultTtlMs;
                    }
                    return exitingentry;
                });
            LEntry lEntry1 = locks.get(lKey);
            return lEntry1!=null && lEntry1.userId==userId;
        }
    }

}

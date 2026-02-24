package org.example._13_meeting_rooms_uber;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.PriorityQueue;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class Main {
//    The Question was a variation of meeting scheduler.
//    N rooms are given, and streams of times will be given, and we have to schedule a meeting.
//
//    After storing the meeting, we have to store audit logs for each room.
//    We have to delete audit logs after x days.
//
//    Follow-up questions were that rooms will have capacity constraints
//    so that we have to check if we can organize a meeting with given capacity.
//
//    Also, we have to minimize spillage of free time while scheduling meetings.
//    Spillage eg: if room1 is free from 9-10 am and room2 is free from 9am - 12pm and
//    if a meeting comes for 9-10 am then we should assign it to room1 as room1 will be booked for day .
//
//    Concurrency handling was expected.

    public static void main(String[] args) {

//        clarifying req
//        identify entities
//        visualise interaction flows
//        define class structure and relationships(MVC, classes, interface, etc)
//         start discussing core use cases
    }

    class Room {
        int id;
        int capacity;
        //we want to merge intervals efficiently hence using tree set
        final TreeSet<TimeSlot> availableTimes = new TreeSet<>();

        public synchronized boolean tryAndBook(int start, int end) {
            //TreeSet is not thread-safe. If Thread A is reading availableTimes in the first check while
            // Thread B is modifying it (splitting a slot), Thread A can throw a ConcurrentModificationException
            // or read corrupt state. The Fix: Just synchronize the whole method.
            // The performance cost of locking a single room object for 0.01ms is negligible compared to
            // the complexity of "double-checked locking" on a collection.

//            if (isTimeSlotAvailable(start, end)) {
//                synchronized (availableTimes) {
//                    if (isTimeSlotAvailable(start, end)) {
            for (TimeSlot timeSlot : availableTimes) {
                if (timeSlot.startTime <= start && timeSlot.endTime >= end) {
                    List<TimeSlot> newSlots = divideTimeSlot(timeSlot, start, end);
                    availableTimes.remove(timeSlot);
                    availableTimes.addAll(newSlots);
                    return true;
                }
            }

            return false;
        }

        /**
         * ATOMICALLY books a list of slots (e.g., Recurring Meetings).
         * If any single slot is unavailable, the whole operation fails.
         */
//        public synchronized boolean tryBookBatch(List<TimeSlot> requiredSlots) {
//
//            // PHASE 1: VALIDATION (Read-Only)
//            // Check if ALL slots can be satisfied.
//            // We cannot modify anything yet because if the 10th slot fails,
//            // we can't easily "undo" the previous 9 splits.
//            for (TimeSlot req : requiredSlots) {
//                TimeSlot gap = getGapFor(req.startTime, req.endTime);
//                if (gap == null) {
//                    return false; // Failed: Room is busy on at least one requested date
//                }
//            }
//
//            // PHASE 2: EXECUTION (Commit)
//            // Since we hold the lock and passed Phase 1, we are guaranteed success.
//            for (TimeSlot req : requiredSlots) {
//                // We must find the gap again because previous iterations in this loop
//                // might have modified the TreeSet (splitting intervals).
//                TimeSlot targetGap = getGapFor(req.startTime, req.endTime);
//
//                // 1. Remove the large available block
//                availableTimes.remove(targetGap);
//
//                // 2. Split it and add the remaining parts back
//                List<TimeSlot> leftovers = divideTimeSlot(targetGap, req.startTime, req.endTime);
//                availableTimes.addAll(leftovers);
//            }
//
//            return true;
//        }
        private boolean isTimeSlotAvailable(int start, int end) {
            for (TimeSlot timeSlot : availableTimes) {
                if (timeSlot.startTime <= start && timeSlot.endTime >= end) {
                    return true;
                }
            }
            return false;
        }

        private List<TimeSlot> divideTimeSlot(TimeSlot original, int bookStart, int bookEnd) {
            List<TimeSlot> res = new ArrayList<>();

            // Gap before the booking
            if (bookStart > original.startTime) {
                res.add(new TimeSlot(original.startTime, bookStart));
            }
            // Gap after the booking
            if (bookEnd < original.endTime) {
                res.add(new TimeSlot(bookEnd, original.endTime));
            }
            return res;

        }

        //we can also use Treeset on duration. but that is useful for best fit.
        // it wont help us in merging intervals efficiently
        PriorityQueue<TimeSlot> pq = new PriorityQueue<>((a, b) -> {
            int durationA = a.endTime - a.startTime;
            int durationB = b.endTime - b.startTime;
            return Integer.compare(durationA, durationB); // Min-heap: shortest duration first
        });
    }

    class TimeSlot implements Comparable<TimeSlot> {
        int startTime;
        int endTime;

        public TimeSlot(int a, int b) {
        }

        int getDuration() {
            return endTime - startTime;
        }

        @Override
        public int compareTo(TimeSlot other) {
            int cmp = Integer.compare(this.startTime, other.startTime);
            return (cmp != 0) ? cmp : Integer.compare(this.endTime, other.endTime);
        }
    }

    class AuditLog {
        UUID id;
        int roomId;
        UUID meetingId;

        //dont use Date as it is old and its mutable
        //LocalDate is immutable and more stable
//        Date date;

        //we can use this for more precision +UTC info
//        Instant instant;

        LocalDate logTime;

        public AuditLog(int roomId, UUID meetingId) {
            this.id = UUID.randomUUID();
            this.roomId = roomId;
            this.meetingId = meetingId;
            this.logTime = LocalDate.now();
        }

        public AuditLog(int roomId, UUID meetingId, LocalDate date) {
            this.id = UUID.randomUUID();
            this.roomId = roomId;
            this.meetingId = meetingId;
            this.logTime = date;
        }
    }

    class Meeting {
        private final UUID id;
        private final Room room;
        private final TimeSlot timeSlot;
        Status status;

        public Meeting(Room room, int start, int end) {
            this.id = UUID.randomUUID();
            this.room = room;
            this.timeSlot = new TimeSlot(start, end);
        }
    }

    enum Status {BOOKED, CANCELLED}

    interface BookingStrategy {
        public Optional<Room> findBestRoom(List<Room> rooms, int start, int end, int numberOfAttendees);
    }

    class LeastSpillageStrategy implements BookingStrategy {

        @Override
        public Optional<Room> findBestRoom(List<Room> rooms, int start, int end, int numberOfAttendees) {
            Room bestRoom = null;
            int minDuration = Integer.MAX_VALUE;
            for (Room room : rooms) {
                if (room.capacity < numberOfAttendees) continue;
                for (TimeSlot slot : room.availableTimes) {
                    if (slot.startTime <= start && slot.endTime >= end) {
                        int duration = slot.getDuration();
                        if (duration < minDuration) {
                            minDuration = duration;
                            bestRoom = room;
                        }
                    }
                }
            }
            return Optional.ofNullable(bestRoom);
        }

        //for multiple slots
//        @Override
//        public Optional<Room> findBestRoom(List<Room> rooms, List<TimeSlot> requiredSlots, int capacity) {
//            Room bestRoom = null;
//            int minTotalSpillage = Integer.MAX_VALUE;
//
//            for (Room room : rooms) {
//                if (room.capacity < capacity) continue;
//
//                // 1. Check if room is available for ALL slots
//                boolean isRoomValid = true;
//                int currentRoomSpillage = 0;
//
//                for (TimeSlot req : requiredSlots) {
//                    // Helper method to find the specific gap for this single slot
//                    TimeSlot availableGap = room.getGapFor(req.startTime, req.endTime);
//
//                    if (availableGap == null) {
//                        isRoomValid = false; // Room is busy on at least one Monday
//                        break;
//                    }
//
//                    // Accumulate spillage
//                    currentRoomSpillage += (availableGap.getDuration() - req.getDuration());
//                }
//
//                // 2. If valid for all dates, check if it's the best fit
//                if (isRoomValid && currentRoomSpillage < minTotalSpillage) {
//                    minTotalSpillage = currentRoomSpillage;
//                    bestRoom = room;
//                }
//            }
//            return Optional.ofNullable(bestRoom);
//        }
    }

    class AuditLogRepository {
        Map<UUID, AuditLog> auditLogMap = new ConcurrentHashMap<>();
        final TreeMap<LocalDate, List<UUID>> dateSortedAudits = new TreeMap<>();

        void save(AuditLog auditLog) {
            auditLogMap.put(auditLog.id, auditLog);
            // LOCK REQUIRED: Protect the non-thread-safe TreeMap
//            synchronized(dateSortedAudits) prevents corruption when multiple meetings happen at once.
            synchronized (dateSortedAudits) {
                dateSortedAudits.computeIfAbsent(auditLog.logTime, k -> new ArrayList<>())
                    .add(auditLog.id);
            }
        }


        public void getAndRemoveExpiredLogs(int timeToExpireInDays) {
//            LocalDate today = LocalDate.now();
//            dateSortedAudits.forEach((key, value) -> {
//                if (key.plusDays(timeToExpireInDays).isBefore(today)) {
//                    value.forEach(
//                        uuid -> auditLogMap.remove(uuid)
//                    );
//                    dateSortedAudits.remove(key); // <---  You cannot remove while iterating
//                }
//            });

            //better approach
            LocalDate cutoffDate = LocalDate.now().minusDays(timeToExpireInDays);

            synchronized (dateSortedAudits) {
                // 1. Get a view of everything OLDER than the cutoff date
                // headMap is efficient (O(log N)) to find the range
                //        headMap jumps straight to the relevant dates. If you have 5 years of logs
                //        and only delete yesterday's, you don't iterate over the other 4.9 years.
                var expiredEntries = dateSortedAudits.headMap(cutoffDate);
                for (List<UUID> ids : expiredEntries.values()) {
                    for (UUID id : ids) {
                        auditLogMap.remove(id);
                    }
                }
                // Because 'expiredEntries' is a view backed by the map,
                // clearing it removes those entries from the main 'dateSortedAudits' map!
                expiredEntries.clear();
            }
        }
    }

    class AuditService {

        private final AuditLogRepository auditLogRepository;
        private final int timeToExpireInDays;

        AuditService(AuditLogRepository repo, int timeToExpireInDays) {
            this.auditLogRepository = repo;
            this.timeToExpireInDays = timeToExpireInDays;

            ScheduledExecutorService scheduledExecutorService = Executors.newSingleThreadScheduledExecutor();
            scheduledExecutorService.scheduleWithFixedDelay(this::cleanup, 1, 24, TimeUnit.HOURS);
        }

        public void log(Meeting meeting) {
//            You cannot create an "old" log. Every time you call new AuditLog(), it creates a log for today.
//            You can't simulate a log from 30 days ago to test the deletion logic.
//            AuditLog log = new AuditLog(meeting.room.id, meeting.id);
            AuditLog log = new AuditLog(meeting.room.id, meeting.id, LocalDate.now());
            auditLogRepository.save(log);
        }

        private void cleanup() {
            try {
                auditLogRepository.getAndRemoveExpiredLogs(timeToExpireInDays);
            } catch (Exception e) {
                System.out.println("Error!");
            }
        }
    }

    class MeetingService {

        BookingStrategy bookingStrategy;
        List<Room> rooms;
        AuditService auditService;

        MeetingService(List<Room> rooms, BookingStrategy bookingstrategy) {
            this.rooms = rooms;
            this.bookingStrategy = bookingstrategy;
        }

        public void bookMeetingRoom(int start, int end, int numberOfAttendees) {
            while (true) {
                Optional<Room> bestRoom = bookingStrategy.findBestRoom(rooms, start, end, numberOfAttendees);
                if (bestRoom.isEmpty()) {
                    return;
                }
                Room room = bestRoom.get();
                if (room.tryAndBook(start, end)) {
                    Meeting meeting = new Meeting(room, start, end);
                    auditService.log(meeting);
                    return;
                }
            }

        }
    }

}

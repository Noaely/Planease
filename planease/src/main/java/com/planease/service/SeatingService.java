package com.planease.service;

import com.planease.model.Guest;
import com.planease.model.SeatTable;
import com.planease.model.SeatingPlan;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class SeatingService {

    /** mapKey = username + "::" + eventId */
    private final Map<String, SeatingPlan> plans = new ConcurrentHashMap<>();

    private String key(String username, String eventId) {
        return username + "::" + eventId;
    }

    public SeatingPlan getOrCreatePlan(String username, String eventId) {
        return plans.computeIfAbsent(key(username, eventId), k -> new SeatingPlan());
    }

    public SeatingPlan getPlan(String username, String eventId) {
        return plans.getOrDefault(key(username, eventId), new SeatingPlan());
    }

    public void deletePlan(String username, String eventId) {
        plans.remove(key(username, eventId));
    }

    // ------ שולחנות ------

    public SeatTable addTable(String username, String eventId, String name, int capacity) {
        SeatingPlan plan = getOrCreatePlan(username, eventId);
        return plan.addTable(name, capacity);
    }

    public boolean removeTable(String username, String eventId, String tableId) {
        SeatingPlan plan = getOrCreatePlan(username, eventId);
        return plan.findTable(tableId).map(t -> plan.getTables().remove(t)).orElse(false);
    }

    // ------ שיבוץ/הסרה לפי Guest אובייקט ------

    /** משבץ Guest לשולחן (מסיר אותו קודם אם היה משובץ בשולחן אחר) */
    public boolean assignGuest(String username, String eventId, Guest guest, String tableId) {
        if (guest == null || tableId == null) return false;

        SeatingPlan plan = getOrCreatePlan(username, eventId);

        // הסרה משולחן קודם אם משובץ
        plan.findGuest(guest).ifPresent(t -> t.removeGuest(guest));

        // הוספה לשולחן היעד
        return plan.findTable(tableId)
                   .map(t -> t.addGuest(guest))
                   .orElse(false);
    }

    /** מסיר Guest מכל שולחן שבו הוא משובץ */
    public boolean unassignGuest(String username, String eventId, Guest guest) {
        if (guest == null) return false;
        SeatingPlan plan = getOrCreatePlan(username, eventId);
        return plan.findGuest(guest).map(t -> t.removeGuest(guest)).orElse(false);
    }

    // ------ שיבוץ/הסרה לפי guestId (אם אין equals/hashCode על Guest) ------

    /** עוזר: מוצא אורח לפי מזהה בתוך כל השולחנות (בהשוואה לוגית) */
    private Optional<SeatTable> findTableByGuestId(SeatingPlan plan, String guestId) {
        if (guestId == null) return Optional.empty();
        return plan.getTables().stream()
                .filter(t -> t.getGuests().stream().anyMatch(g -> guestId.equals(getGuestId(g))))
                .findFirst();
    }

    private String getGuestId(Guest g) {
        // החליפי למזהה שלך: g.getId() או g.getEmail()
        // דוגמה כללית:
        try {
            var m = g.getClass().getMethod("getId");
            Object v = m.invoke(g);
            return v == null ? null : v.toString();
        } catch (Exception ignore) {
            return null;
        }
    }

    /** גרסה שמקבלת guestId ומוצאת את ה־Guest מתוך רשימת אורחים חיצונית שסיפקת */
    public boolean assignGuestById(String username, String eventId, String guestId, String tableId, List<Guest> allGuests) {
        if (guestId == null || tableId == null || allGuests == null) return false;

        Guest guest = allGuests.stream()
                .filter(g -> guestId.equals(getGuestId(g)))
                .findFirst()
                .orElse(null);
        if (guest == null) return false;

        SeatingPlan plan = getOrCreatePlan(username, eventId);
        findTableByGuestId(plan, guestId).ifPresent(t -> t.removeGuest(guest));

        return plan.findTable(tableId).map(t -> t.addGuest(guest)).orElse(false);
    }

    public boolean unassignGuestById(String username, String eventId, String guestId, List<Guest> allGuests) {
        if (guestId == null) return false;
        SeatingPlan plan = getOrCreatePlan(username, eventId);

        // נמצא Guest מהמאגר החיצוני (או נשתמש ב־equals לפי id)
        Guest stub = allGuests == null ? null :
                allGuests.stream().filter(g -> guestId.equals(getGuestId(g))).findFirst().orElse(null);

        if (stub != null) {
            return findTableByGuestId(plan, guestId).map(t -> t.removeGuest(stub)).orElse(false);
        } else {
            // fallback: נסיר לפי התאמת מזהה על כל האובייקטים בטבלה
            return findTableByGuestId(plan, guestId)
                    .map(t -> {
                        Optional<Guest> toRemove = t.getGuests().stream()
                                .filter(g -> guestId.equals(getGuestId(g)))
                                .findFirst();
                        return toRemove.map(t::removeGuest).orElse(false);
                    }).orElse(false);
        }
    }

    // ------ פעולות כוללות ------

    public void autoSeat(String username, String eventId, List<Guest> allGuests) {
        SeatingPlan plan = getOrCreatePlan(username, eventId);
        plan.autoSeat(allGuests == null ? List.of() : allGuests);
    }

    public void clearAll(String username, String eventId) {
        getOrCreatePlan(username, eventId).clearAllAssignments();
    }

    public SeatingPlan createPlan(List<Guest> guests, int seatsPerTable) {
    if (seatsPerTable <= 0) seatsPerTable = 10;

    List<Guest> safe = (guests == null) ? new ArrayList<>() : new ArrayList<>(guests);

    SeatingPlan plan = new SeatingPlan();

    int total = safe.size();
    int tablesCount = (int) Math.ceil(total / (double) seatsPerTable);
    if (tablesCount == 0) tablesCount = 1;

    List<SeatTable> tables = new ArrayList<>();
    for (int i = 1; i <= tablesCount; i++) {
        tables.add(plan.addTable("Table " + i, seatsPerTable));
    }

    // שיבוץ פשוט — ממלאים שולחן-שולחן
    int tIdx = 0;
    for (Guest g : safe) {
        boolean placed = false;
        for (int k = 0; k < tables.size(); k++) {
            SeatTable t = tables.get(tIdx);
            if (t.remaining() > 0 && t.addGuest(g)) {
                placed = true;
                tIdx = (tIdx + 1) % tables.size();
                break;
            }
            tIdx = (tIdx + 1) % tables.size();
        }
        if (!placed && !tables.isEmpty()) {
            tables.get(0).addGuest(g);
        }
    }
    return plan;
}

}

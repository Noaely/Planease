package com.planease.model;

import java.util.*;
import java.util.stream.Collectors;

public class SeatingPlan{
    private final List<SeatTable> tables=new ArrayList<>();

    public List<SeatTable> getTables() { return tables; }

     public SeatTable addTable(String name, int capacity) {
        SeatTable table = new SeatTable(name, capacity);
        tables.add(table);
        return table;
    }

    public Optional<SeatTable> findTable(String tableId)
     {
        return tables.stream()
                .filter(table -> Objects.equals(table.getId(), tableId))
                .findFirst();
    }

    public Optional<SeatTable> findGuest(Guest guest) {
        return tables.stream().filter(table -> table.getGuests().contains(guest)).findFirst();
    }

    public int totalCapacity()
    {
        return tables.stream().mapToInt(SeatTable::getCapacity).sum();
    }

    public void clearAllAssignments()
    {
        tables.forEach(SeatTable::clearTable);
    }

    public void autoSeat(List<Guest> guests) {
        clearAllAssignments();
        if (guests == null || guests.isEmpty()) return;

        List<SeatTable> sorted = tables.stream()
                .sorted(Comparator.comparingInt(SeatTable::getCapacity).reversed())
                .collect(Collectors.toList());

        Iterator<Guest> it = guests.iterator();                  
        while (it.hasNext()) {
            Guest g = it.next();
            boolean placed = false;
            for (SeatTable t : sorted) {
                if (t.remaining() > 0) {
                    placed = t.addGuest(g);                      
                    if (placed) break;
                }
            }
            if (!placed) break; 
        }
    }
}
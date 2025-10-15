package com.planease.service;

import com.planease.model.Event;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.*;

@Service
public class EventsService {

    // username -> events list (newest first)
    private final Map<String, List<Event>> store = new HashMap<>();

    public List<Event> listByUser(String username) {
        return store.computeIfAbsent(username, k -> new ArrayList<>());
    }

    public void addEvent(String username, Event event) {
        List<Event> list = listByUser(username);
        // newest at top
        list.add(0, event);
    }

    public Event getByIndex(String username, int index) {
        List<Event> list = listByUser(username);
        if (index < 0 || index >= list.size()) return null;
        return list.get(index);
    }

    public Event findNextUpcoming(String username) {
        LocalDate today = LocalDate.now();
        return listByUser(username).stream()
                .filter(e -> !e.getEvDate().isBefore(today))
                .min(Comparator.comparing(Event::getEvDate))
                .orElse(null);
    }
}

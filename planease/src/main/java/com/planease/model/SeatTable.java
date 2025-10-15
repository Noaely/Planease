package com.planease.model;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class SeatTable{
    private final String id=UUID.randomUUID().toString();
    private String name;
    private int capacity;
    private final List<Guest> guests = new ArrayList<>();
    
    public SeatTable(){}
    
    public SeatTable(String name, int capacity)
    {
        this.name=name;
        this.capacity=capacity;
    }

    public String getId(){ return id; }
    public String getName(){ return name; }
    public int getCapacity(){ return capacity; }
    public List<Guest> getGuests(){ return guests; }

    public void setName(String name){ this.name=name; }
    public void setCapacity(int capacity){ this.capacity=capacity; }

    public int remaining(){ return Math.max(0,capacity - guests.size());}

    public boolean addGuest(Guest guest)
    {
        if(guest==null) return false;
        if(guests.contains(guest)) return false;
        if(guests.size()>=capacity) return false;
        guests.add(guest);
        return true;
    }

    public boolean removeGuest(Guest guest)
    {
        if (guests.contains(guest)==false || guest==null) return false;
        return guests.remove(guest);
    }

    public void clearTable()
    {
        guests.clear();
    }
}
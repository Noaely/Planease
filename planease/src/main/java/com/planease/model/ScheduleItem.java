package com.planease.model;

import java.time.LocalTime;

public class ScheduleItem {
    private String scheduleDescription;
    private LocalTime time;

    public ScheduleItem(String scheduleDescription, LocalTime time) {
        this.scheduleDescription = scheduleDescription;
        this.time = time;
    }

    public String getScheduleDescription() { return scheduleDescription; }
    public LocalTime getTime() { return time; }

    public void setTime(LocalTime newTime) { this.time = newTime; }
    public void setDescription(String newDescription) { this.scheduleDescription = newDescription; }

    @Override
    public String toString() {
        return time + " - " + scheduleDescription;
    }
}

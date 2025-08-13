package com.example.todo2;

import java.io.Serializable;
import java.time.LocalDateTime;

public class ToDoItem implements Serializable {
    public enum Priority {LOW, MEDIUM, HIGH, CRITICAL}
    public enum Status {TODO, DOING, DONE}
    public enum RepeatInterval {FIXED, DAILY, MONTHLY, YEARLY}
    private String name;
    private String title;
    private int repeatInterval;
    private int point;
    private int id;
    private boolean isDone = false;
    private boolean isRepeat;
    private Priority priority;
    private Status status;
    private RepeatInterval repeatType;
    private LocalDateTime created;
    private LocalDateTime completed;
    private LocalDateTime deadline;

    public ToDoItem(){}

    public ToDoItem(String name, int point, Priority priority, Status status, RepeatInterval repeatType, LocalDateTime created, LocalDateTime completed, LocalDateTime deadline, boolean isRepeat, int repeatInterval) {
        this.name = name;
        this.point = point;
        this.priority = priority;
        this.status = status;
        this.repeatType = repeatType;
        this.created = created;
        this.completed = completed;
        this.deadline = deadline;
        this.isRepeat = isRepeat;
        this.repeatInterval = repeatInterval;
    }

    public ToDoItem(String title) {
        this.title = title;
    }

    public String getTitle() {
        return title;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getPoint() {
        return point;
    }

    public void setPoint(int point) {
        this.point = point;
    }

    public boolean isDone() {return isDone; }
    public void setDone(boolean done) {isDone = done;}

    public Priority getPriority() {
        return priority;
    }

    public void setPriority(Priority priority) {
        this.priority = priority;
    }

    public Status getStatus() {
        return status;
    }

    public void setStatus(Status status) {
        this.status = status;
    }

    public RepeatInterval getRepeatType() {
        return repeatType;
    }

    public void setRepeatType(RepeatInterval repeatType) {
        this.repeatType = repeatType;
    }

    public LocalDateTime getCreated() {
        return created;
    }

    public void setCreated(LocalDateTime created) {
        this.created = created;
    }

    public LocalDateTime getCompleted() {
        return completed;
    }

    public void setCompleted(LocalDateTime completed) {
        this.completed = completed;
    }

    public LocalDateTime getDeadline() {
        return deadline;
    }

    public void setDeadline(LocalDateTime deadline) {
        this.deadline = deadline;
    }
    public int getId() {return id;}

    public boolean isRepeat() {
        return isRepeat;
    }

    public void setRepeat(boolean repeat) {
        isRepeat = repeat;
    }

    public int getRepeatInterval() {
        return repeatInterval;
    }

    public void setRepeatInterval(int repeatInterval) {
        this.repeatInterval = repeatInterval;
    }

    public void setId(int id) {
        this.id = id;
    }
}

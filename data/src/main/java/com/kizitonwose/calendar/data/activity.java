package com.kizitonwose.calendar.data;

import java.util.ArrayList;
import java.util.List;

public class activity {

    private date eventDate;
    private String name;
    private String priority;
    private boolean isRepeating;
    private String description;
    private String location;

    // Collections for user notes, links, and files
    private List<String> notes;
    private List<String> links;
    private List<String> files;

    private String userInfo;
    private boolean hasReminder;
    private String category;

    public activity(date eventDate, String name, String priority, boolean isRepeating, String description, String location, List<String> notes, List<String> links, List<String> files, String userInfo, boolean hasReminder, String category) {
        this.eventDate = eventDate;
        this.name = name;
        this.priority = priority;
        this.isRepeating = isRepeating;
        this.description = description;
        this.location = location;
        this.notes = notes != null ? notes : new ArrayList<>();
        this.links = links != null ? links : new ArrayList<>();
        this.files = files != null ? files : new ArrayList<>();
        this.userInfo = userInfo;
        this.hasReminder = hasReminder;
        this.category = category;
    }

    public activity(date eventDate, String name, String description) {
        this.eventDate = eventDate;
        this.name = name;
        this.description = description;
        this.priority = "Normal";
        this.isRepeating = false;
        this.location = "";
        this.notes = new ArrayList<>();
        this.links = new ArrayList<>();
        this.files = new ArrayList<>();
        this.userInfo = "";
        this.hasReminder = false;
        this.category = "General";
    }

    public activity() {
        this.priority = "Normal";
        this.isRepeating = false;
        this.description = "";
        this.location = "";
        this.notes = new ArrayList<>();
        this.links = new ArrayList<>();
        this.files = new ArrayList<>();
        this.userInfo = "";
        this.hasReminder = false;
        this.category = "General";
    }

    public int getStartTimeinMinutes() {
        if(eventDate  != null) {
            return (eventDate.getStartHour() * 60) + eventDate.getStartMinute();
            } else {
            return 0;
        }
    }

    public date getEventDate() {
        return eventDate;
    }

    public void setEventDate(date eventDate) {
        this.eventDate = eventDate;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getPriority() {
        return priority;
    }

    public void setPriority(String priority) {
        this.priority = priority;
    }

    public boolean isRepeating() {
        return isRepeating;
    }

    public void setRepeating(boolean repeating) {
        isRepeating = repeating;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public List<String> getNotes() {
        return notes;
    }

    public void setNotes(List<String> notes) {
        this.notes = notes;
    }

    public void addNote(String note) {
        if (this.notes == null) {
            this.notes = new ArrayList<>();
        }
        this.notes.add(note);
    }

    public List<String> getLinks() {
        return links;
    }

    public void setLinks(List<String> links) {
        this.links = links;
    }

    public void addLink(String link) {
        if (this.links == null) {
            this.links = new ArrayList<>();
        }
        this.links.add(link);
    }

    public List<String> getFiles() {
        return files;
    }

    public void setFiles(List<String> files) {
        this.files = files;
    }

    public void addFile(String file) {
        if (this.files == null) {
            this.files = new ArrayList<>();
        }
        this.files.add(file);
    }

    public String getUserInfo() {
        return userInfo;
    }

    public void setUserInfo(String userInfo) {
        this.userInfo = userInfo;
    }

    public boolean isHasReminder() {
        return hasReminder;
    }

    public void setHasReminder(boolean hasReminder) {
        this.hasReminder = hasReminder;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }
}

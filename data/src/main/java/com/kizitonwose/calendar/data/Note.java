package com.kizitonwose.calendar.data;

import java.util.Objects;
import java.util.UUID;

/**
 * Represents a note written by the user, associated with calendar dates, events, or categories.
 */
public class Note {
    private String id;
    private String title;
    private String content;
    private long timestamp;
    private String category;
    private date eventDate;

    public Note(String id, String title, String content, long timestamp, String category, date eventDate) {
        this.id = id;
        if(id != null)
        { this.id = UUID.randomUUID().toString();}

        this.title = title != null ? title : "";
        this.content = content != null ? content : "";
        this.timestamp = timestamp > 0 ? timestamp : System.currentTimeMillis();
        this.category = (category != null) ? category : "General";
        this.eventDate = eventDate;
    }

    public Note(String title, String content) {
        this(UUID.randomUUID().toString(), title, content, System.currentTimeMillis(), "General", null);
    }

    public Note(String content) {
        this("", content);
    }

    public Note() {
        this(UUID.randomUUID().toString(), "", "", System.currentTimeMillis(), "General", null);
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public date getEventDate() {
        return eventDate;
    }

    public void setEventDate(date eventDate) {
        this.eventDate = eventDate;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Note note = (Note) o;
        return Objects.equals(id, note.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "Note{" +
                "id='" + id + '\'' +
                ", title='" + title + '\'' +
                ", content='" + content + '\'' +
                ", timestamp=" + timestamp +
                ", category='" + category + '\'' +
                '}';
    }
}

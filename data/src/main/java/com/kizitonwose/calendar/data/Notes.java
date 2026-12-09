package com.kizitonwose.calendar.data;

import java.util.ArrayList;
import java.util.List;

/**
 * A container class that holds and manages a collection of notes written by the user.
 */
public class Notes {
    private List<Note> userNotes;

    public Notes(List<Note> userNotes) {
        this.userNotes = userNotes != null ? userNotes : new ArrayList<>();
    }

    public Notes() {
        this.userNotes = new ArrayList<>();
    }

    public List<Note> getUserNotes() {
        return userNotes;
    }

    public void setUserNotes(List<Note> userNotes) {
        this.userNotes = userNotes != null ? userNotes : new ArrayList<>();
    }

    public void addNote(Note note) {
        if (this.userNotes == null) {
            this.userNotes = new ArrayList<>();
        }
        if (note != null) {
            this.userNotes.add(note);
        }
    }

    public void addNote(String title, String content) {
        addNote(new Note(title, content));
    }

    public void removeNote(Note note) {
        if (this.userNotes != null) {
            this.userNotes.remove(note);
        }
    }

    public void removeNoteById(String id) {
        if (this.userNotes != null) {
            this.userNotes.removeIf(note -> note.getId().equals(id));
        }
    }

    public List<Note> getNotesByCategory(String category) {
        List<Note> result = new ArrayList<>();
        if (this.userNotes != null) {
            for (Note note : this.userNotes) {
                if (category == null || category.equalsIgnoreCase(note.getCategory())) {
                    result.add(note);
                }
            }
        }
        return result;
    }

    public int size() {
        return this.userNotes != null ? this.userNotes.size() : 0;
    }

    public boolean isEmpty() {
        return this.userNotes == null || this.userNotes.isEmpty();
    }

    @Override
    public String toString() {
        return "Notes{" +
                "userNotes=" + userNotes +
                '}';
    }
}

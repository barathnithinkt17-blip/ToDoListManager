package todolist;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

public class Task implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String id;
    private String title;
    private boolean completed;
    private final String createdAt;

    public Task(String title) {
        this.id = UUID.randomUUID().toString();
        this.title = title.trim();
        this.completed = false;
        this.createdAt = LocalDateTime.now()
                .format(DateTimeFormatter.ofPattern("dd MMM, hh:mm a"));
    }

    public String getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        if (title != null && !title.trim().isEmpty()) {
            this.title = title.trim();
        }
    }

    public boolean isCompleted() {
        return completed;
    }

    public void setCompleted(boolean completed) {
        this.completed = completed;
    }

    public void toggleCompleted() {
        this.completed = !this.completed;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    @Override
    public String toString() {
        String statusPrefix = completed ? "[DONE] " : "[PENDING] ";
        return statusPrefix + title + "  (" + createdAt + ")";
    }
}

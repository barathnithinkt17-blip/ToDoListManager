package todolist;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class TaskManager {
    private final List<Task> tasks;
    private final String storageFilePath;

    public TaskManager() {
        this("tasks.dat");
    }

    public TaskManager(String storageFilePath) {
        this.storageFilePath = storageFilePath;
        this.tasks = new ArrayList<>();
        loadTasks();
    }

    public Task addTask(String title) {
        if (title == null || title.trim().isEmpty()) {
            throw new IllegalArgumentException("Task title cannot be empty.");
        }
        Task task = new Task(title);
        tasks.add(task);
        saveTasks();
        return task;
    }

    public boolean deleteTask(int index) {
        if (index < 0 || index >= tasks.size()) {
            return false;
        }
        tasks.remove(index);
        saveTasks();
        return true;
    }

    public boolean toggleTaskCompletion(int index) {
        if (index < 0 || index >= tasks.size()) {
            return false;
        }
        tasks.get(index).toggleCompleted();
        saveTasks();
        return true;
    }

    public List<Task> getTasks() {
        return Collections.unmodifiableList(tasks);
    }

    public int getTotalCount() {
        return tasks.size();
    }

    public int getCompletedCount() {
        int count = 0;
        for (Task task : tasks) {
            if (task.isCompleted()) {
                count++;
            }
        }
        return count;
    }

    public final void saveTasks() {
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(storageFilePath))) {
            out.writeObject(new ArrayList<>(tasks));
        } catch (IOException e) {
            System.err.println("Failed to save tasks: " + e.getMessage());
        }
    }

    @SuppressWarnings("unchecked")
    public final void loadTasks() {
        File file = new File(storageFilePath);
        if (!file.exists()) {
            return;
        }
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(file))) {
            Object loaded = in.readObject();
            if (loaded instanceof List<?>) {
                tasks.clear();
                for (Object item : (List<?>) loaded) {
                    if (item instanceof Task) {
                        tasks.add((Task) item);
                    }
                }
            }
        } catch (IOException | ClassNotFoundException e) {
            System.err.println("Failed to load tasks: " + e.getMessage());
        }
    }
}

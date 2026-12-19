package todolist;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Lightweight, dependency-free test harness for Task and TaskManager.
 * Each test returns an "actual" string which is compared with the expected one.
 *
 * Run:  java -cp out todolist.TaskManagerTest
 */
public class TaskManagerTest {

    @FunctionalInterface
    private interface Check {
        String run() throws Exception;
    }

    private static final List<String[]> RESULTS = new ArrayList<>();

    private static void test(String id, String description, String expected, Check body) {
        String actual;
        try {
            actual = body.run();
        } catch (Exception e) {
            actual = "Unexpected " + e.getClass().getSimpleName();
        }
        boolean pass = expected.equals(actual);
        RESULTS.add(new String[]{id, description, expected, actual, pass ? "PASS" : "FAIL"});
    }

    private static TaskManager freshManager() throws IOException {
        Path file = Files.createTempFile("tasks", ".dat");
        Files.delete(file); // start with "no file" state
        file.toFile().deleteOnExit();
        return new TaskManager(file.toString());
    }

    private static Path tempPath() throws IOException {
        Path file = Files.createTempFile("tasks", ".dat");
        file.toFile().deleteOnExit();
        return file;
    }

    public static void main(String[] args) {
        test("TC01", "Add a valid task", "count=1, title=Buy milk, completed=false", () -> {
            TaskManager m = freshManager();
            Task t = m.addTask("Buy milk");
            return "count=" + m.getTotalCount() + ", title=" + t.getTitle() + ", completed=" + t.isCompleted();
        });

        test("TC02", "Title with extra spaces is trimmed", "[Submit report]", () -> {
            TaskManager m = freshManager();
            m.addTask("   Submit report   ");
            return "[" + m.getTasks().get(0).getTitle() + "]";
        });

        test("TC03", "Add empty title is rejected", "IllegalArgumentException, count=0", () -> {
            TaskManager m = freshManager();
            try {
                m.addTask("");
                return "accepted";
            } catch (IllegalArgumentException e) {
                return "IllegalArgumentException, count=" + m.getTotalCount();
            }
        });

        test("TC04", "Add whitespace-only title is rejected", "IllegalArgumentException, count=0", () -> {
            TaskManager m = freshManager();
            try {
                m.addTask("     ");
                return "accepted";
            } catch (IllegalArgumentException e) {
                return "IllegalArgumentException, count=" + m.getTotalCount();
            }
        });

        test("TC05", "Add null title is rejected", "IllegalArgumentException, count=0", () -> {
            TaskManager m = freshManager();
            try {
                m.addTask(null);
                return "accepted";
            } catch (IllegalArgumentException e) {
                return "IllegalArgumentException, count=" + m.getTotalCount();
            }
        });

        test("TC06", "Toggle a pending task to completed", "returned=true, completed=true, completedCount=1", () -> {
            TaskManager m = freshManager();
            m.addTask("Task A");
            boolean r = m.toggleTaskCompletion(0);
            return "returned=" + r + ", completed=" + m.getTasks().get(0).isCompleted()
                    + ", completedCount=" + m.getCompletedCount();
        });

        test("TC07", "Toggle twice returns task to pending", "completed=false, completedCount=0", () -> {
            TaskManager m = freshManager();
            m.addTask("Task A");
            m.toggleTaskCompletion(0);
            m.toggleTaskCompletion(0);
            return "completed=" + m.getTasks().get(0).isCompleted() + ", completedCount=" + m.getCompletedCount();
        });

        test("TC08", "Toggle with invalid index (-1 and size)", "returned=false/false, completedCount=0", () -> {
            TaskManager m = freshManager();
            m.addTask("Task A");
            boolean a = m.toggleTaskCompletion(-1);
            boolean b = m.toggleTaskCompletion(1);
            return "returned=" + a + "/" + b + ", completedCount=" + m.getCompletedCount();
        });

        test("TC09", "Delete a task at a valid index", "returned=true, count=2, remaining=[A, C]", () -> {
            TaskManager m = freshManager();
            m.addTask("A");
            m.addTask("B");
            m.addTask("C");
            boolean r = m.deleteTask(1);
            List<String> names = new ArrayList<>();
            for (Task t : m.getTasks()) {
                names.add(t.getTitle());
            }
            return "returned=" + r + ", count=" + m.getTotalCount() + ", remaining=" + names;
        });

        test("TC10", "Delete with invalid index (-1 and size)", "returned=false/false, count=1", () -> {
            TaskManager m = freshManager();
            m.addTask("A");
            boolean a = m.deleteTask(-1);
            boolean b = m.deleteTask(1);
            return "returned=" + a + "/" + b + ", count=" + m.getTotalCount();
        });

        test("TC11", "Counts with 5 tasks, 2 completed", "total=5, completed=2, pending=3", () -> {
            TaskManager m = freshManager();
            for (int i = 1; i <= 5; i++) {
                m.addTask("Task " + i);
            }
            m.toggleTaskCompletion(0);
            m.toggleTaskCompletion(3);
            return "total=" + m.getTotalCount() + ", completed=" + m.getCompletedCount()
                    + ", pending=" + (m.getTotalCount() - m.getCompletedCount());
        });

        test("TC12", "Tasks and completion state persist across restart", "count=3, order=[A, B, C], done=[false, true, false]", () -> {
            Path file = tempPath();
            Files.delete(file);
            TaskManager first = new TaskManager(file.toString());
            first.addTask("A");
            first.addTask("B");
            first.addTask("C");
            first.toggleTaskCompletion(1);
            TaskManager second = new TaskManager(file.toString()); // simulates re-opening the app
            List<String> names = new ArrayList<>();
            List<Boolean> done = new ArrayList<>();
            for (Task t : second.getTasks()) {
                names.add(t.getTitle());
                done.add(t.isCompleted());
            }
            return "count=" + second.getTotalCount() + ", order=" + names + ", done=" + done;
        });

        test("TC13", "Deletion is persisted", "count=1, remaining=[B]", () -> {
            Path file = tempPath();
            Files.delete(file);
            TaskManager first = new TaskManager(file.toString());
            first.addTask("A");
            first.addTask("B");
            first.deleteTask(0);
            TaskManager second = new TaskManager(file.toString());
            return "count=" + second.getTotalCount() + ", remaining=[" + second.getTasks().get(0).getTitle() + "]";
        });

        test("TC14", "Missing storage file starts with an empty list", "count=0", () -> {
            TaskManager m = freshManager();
            return "count=" + m.getTotalCount();
        });

        test("TC15", "Corrupted storage file does not crash the app", "no crash, count=0", () -> {
            Path file = tempPath();
            Files.writeString(file, "this is not a serialized object");
            TaskManager m = new TaskManager(file.toString());
            return "no crash, count=" + m.getTotalCount();
        });

        test("TC16", "getTasks() returns a read-only view", "UnsupportedOperationException", () -> {
            TaskManager m = freshManager();
            try {
                m.getTasks().add(new Task("hack"));
                return "list was modified";
            } catch (UnsupportedOperationException e) {
                return "UnsupportedOperationException";
            }
        });

        test("TC17", "Task.toString() format (pending and done)", "pending=true, done=true", () -> {
            Task t = new Task("Write code");
            String pattern = "\\[%s\\] Write code  \\(\\d{2} \\w{3}, \\d{2}:\\d{2} (?i:am|pm)\\)";
            boolean pending = t.toString().matches(String.format(pattern, "PENDING"));
            t.toggleCompleted();
            boolean done = t.toString().matches(String.format(pattern, "DONE"));
            return "pending=" + pending + ", done=" + done;
        });

        test("TC18", "Every task receives a unique ID", "unique=100", () -> {
            Set<String> ids = new HashSet<>();
            for (int i = 0; i < 100; i++) {
                ids.add(new Task("t" + i).getId());
            }
            return "unique=" + ids.size();
        });

        test("TC19", "Task.setTitle ignores blank, accepts valid", "title=[Updated]", () -> {
            Task t = new Task("Original");
            t.setTitle("   ");
            t.setTitle(null);
            t.setTitle("  Updated ");
            return "title=[" + t.getTitle() + "]";
        });

        test("TC20", "Insertion order is preserved", "[First, Second, Third]", () -> {
            TaskManager m = freshManager();
            m.addTask("First");
            m.addTask("Second");
            m.addTask("Third");
            List<String> names = new ArrayList<>();
            for (Task t : m.getTasks()) {
                names.add(t.getTitle());
            }
            return names.toString();
        });

        int passed = 0;
        System.out.println("ID|Description|Expected|Actual|Result");
        for (String[] r : RESULTS) {
            System.out.println(String.join("|", r));
            if ("PASS".equals(r[4])) {
                passed++;
            }
        }
        System.out.println("SUMMARY|" + passed + " of " + RESULTS.size() + " passed");
        if (passed != RESULTS.size()) {
            System.exit(1);
        }
    }
}

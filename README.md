# To-Do List Manager

A desktop task manager written in Java (Swing) for the CSD207B Programming Paradigm assignment.
It uses object-oriented design, an event-driven GUI and lambda-based listeners.

## Features
- Add tasks (blank titles are rejected), mark them done or pending, delete them after confirmation
- Status bar with total / completed / pending counts
- Tasks are saved to `tasks.dat` after every change and reloaded at start-up

## Project structure
| File | Role |
|------|------|
| `src/main/java/todolist/Task.java` | Domain model (serializable) |
| `src/main/java/todolist/TaskManager.java` | Task logic and persistence |
| `src/main/java/todolist/ToDoFrame.java` | Swing GUI and event handling |
| `src/test/java/todolist/TaskManagerTest.java` | 20 automated test cases (no libraries needed) |

## Build and run (Java 17+)
```bash
javac -d out src/main/java/todolist/*.java
java -cp out todolist.ToDoFrame
```

## Run the tests
```bash
javac -cp out -d out src/test/java/todolist/TaskManagerTest.java
java -cp out todolist.TaskManagerTest
```

## Screenshots
See the `screenshots/` folder.

package todolist;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public class ToDoFrame extends JFrame {
    private final TaskManager taskManager;
    private final DefaultListModel<Task> listModel;
    private final JList<Task> taskList;
    private final JTextField taskInputField;
    private final JLabel statusLabel;

    public ToDoFrame() {
        this.taskManager = new TaskManager();
        this.listModel = new DefaultListModel<>();
        this.taskList = new JList<>(listModel);
        this.taskInputField = new JTextField();
        this.statusLabel = new JLabel("", SwingConstants.LEFT);

        initWindow();
        initComponents();
        refreshList();
    }

    private void initWindow() {
        setTitle("To-Do List Manager");
        setSize(620, 460);
        setMinimumSize(new Dimension(500, 360));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));
    }

    private void initComponents() {
        JPanel rootPanel = new JPanel(new BorderLayout(10, 10));
        rootPanel.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));

        // Header
        JLabel titleLabel = new JLabel("To-Do List Manager");
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 20));
        rootPanel.add(titleLabel, BorderLayout.NORTH);

        // Input bar
        JPanel topPanel = new JPanel(new BorderLayout(8, 0));
        taskInputField.setFont(new Font("SansSerif", Font.PLAIN, 14));
        taskInputField.setToolTipText("Enter a new task and press Enter or click Add");
        taskInputField.addActionListener(e -> handleAddTask());

        JButton addButton = new JButton("Add Task");
        addButton.setFont(new Font("SansSerif", Font.BOLD, 13));
        addButton.addActionListener(e -> handleAddTask());

        topPanel.add(taskInputField, BorderLayout.CENTER);
        topPanel.add(addButton, BorderLayout.EAST);

        // Task list
        taskList.setFont(new Font("SansSerif", Font.PLAIN, 14));
        taskList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        taskList.setFixedCellHeight(34);
        taskList.setCellRenderer(new TaskCellRenderer());

        JScrollPane scrollPane = new JScrollPane(taskList);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Tasks"));

        JPanel centerPanel = new JPanel(new BorderLayout(0, 10));
        centerPanel.add(topPanel, BorderLayout.NORTH);
        centerPanel.add(scrollPane, BorderLayout.CENTER);

        rootPanel.add(centerPanel, BorderLayout.CENTER);

        // Action buttons & status bar
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        JButton completeButton = new JButton("Toggle Completed");
        JButton deleteButton = new JButton("Delete Task");

        completeButton.setFont(new Font("SansSerif", Font.PLAIN, 13));
        deleteButton.setFont(new Font("SansSerif", Font.PLAIN, 13));

        completeButton.addActionListener(e -> handleToggleCompleted());
        deleteButton.addActionListener(e -> handleDeleteTask());

        buttonPanel.add(completeButton);
        buttonPanel.add(deleteButton);

        statusLabel.setFont(new Font("SansSerif", Font.ITALIC, 12));

        JPanel bottomPanel = new JPanel(new BorderLayout(10, 0));
        bottomPanel.add(statusLabel, BorderLayout.WEST);
        bottomPanel.add(buttonPanel, BorderLayout.EAST);

        rootPanel.add(bottomPanel, BorderLayout.SOUTH);

        add(rootPanel);
    }

    private void handleAddTask() {
        String text = taskInputField.getText();
        try {
            taskManager.addTask(text);
            taskInputField.setText("");
            refreshList();
            int lastIndex = listModel.getSize() - 1;
            if (lastIndex >= 0) {
                taskList.setSelectedIndex(lastIndex);
            }
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    ex.getMessage(),
                    "Input Validation",
                    JOptionPane.WARNING_MESSAGE
            );
        }
    }

    private void handleToggleCompleted() {
        int selectedIndex = taskList.getSelectedIndex();
        if (selectedIndex == -1) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please select a task first.",
                    "No Task Selected",
                    JOptionPane.INFORMATION_MESSAGE
            );
            return;
        }
        taskManager.toggleTaskCompletion(selectedIndex);
        refreshList();
        taskList.setSelectedIndex(selectedIndex);
    }

    private void handleDeleteTask() {
        int selectedIndex = taskList.getSelectedIndex();
        if (selectedIndex == -1) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please select a task to delete.",
                    "No Task Selected",
                    JOptionPane.INFORMATION_MESSAGE
            );
            return;
        }

        Task target = listModel.getElementAt(selectedIndex);
        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Delete task: \"" + target.getTitle() + "\"?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm == JOptionPane.YES_OPTION) {
            taskManager.deleteTask(selectedIndex);
            refreshList();
        }
    }

    private void refreshList() {
        listModel.clear();
        for (Task task : taskManager.getTasks()) {
            listModel.addElement(task);
        }
        int total = taskManager.getTotalCount();
        int completed = taskManager.getCompletedCount();
        statusLabel.setText("Total: " + total + " | Completed: " + completed + " | Pending: " + (total - completed));
    }

    private static class TaskCellRenderer extends DefaultListCellRenderer {
        @Override
        public Component getListCellRendererComponent(
                JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
            JLabel label = (JLabel) super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
            label.setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));

            if (value instanceof Task) {
                Task task = (Task) value;
                label.setText(task.toString());
                if (!isSelected) {
                    if (task.isCompleted()) {
                        label.setForeground(new Color(46, 125, 50));
                        label.setFont(label.getFont().deriveFont(Font.ITALIC));
                    } else {
                        label.setForeground(Color.BLACK);
                        label.setFont(label.getFont().deriveFont(Font.PLAIN));
                    }
                }
            }
            return label;
        }
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
        }

        SwingUtilities.invokeLater(() -> new ToDoFrame().setVisible(true));
    }
}

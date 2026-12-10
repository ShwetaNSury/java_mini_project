import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.io.*;
import java.util.*;

public class StudentResultProcessing extends JFrame {
    private static final String DATA_FILE = "student_results.csv";
    private static final String REPORT_FILE = "report_cards.txt";
    private static final String[] SUBJECTS = {
        "Java Programming", "Data Structures", "Computer Networks",
        "Database Management", "Mathematics"
    };

    private final JTextField nameField = new JTextField();
    private final JTextField rollField = new JTextField();
    private final JTextField[] markFields = new JTextField[SUBJECTS.length];
    private final JTextArea resultArea = new JTextArea();

    private static class Student {
        String name, roll, grade;
        int[] marks;
        int total, rank;
        double percentage, cgpa;

        Student(String name, String roll, int[] marks) {
            this.name = name;
            this.roll = roll;
            this.marks = marks;
            for (int mark : marks) total += mark;
            percentage = total / (double) marks.length;
            cgpa = Math.min(10.0, percentage / 9.5);
            grade = gradeFor(percentage);
        }
    }

    public StudentResultProcessing() {
        setTitle("Student Result Processing System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1050, 760);
        setMinimumSize(new Dimension(900, 680));
        setLocationRelativeTo(null);

        Color page = new Color(244, 247, 252);
        Color navy = new Color(25, 42, 70);
        Color blue = new Color(37, 99, 235);
        getContentPane().setBackground(page);

        JPanel root = new JPanel(new BorderLayout(0, 20));
        root.setBackground(page);
        root.setBorder(new EmptyBorder(26, 30, 22, 30));
        setContentPane(root);

        JPanel header = new JPanel();
        header.setOpaque(false);
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        JLabel title = new JLabel("Student Result Processing");
        title.setFont(new Font("Segoe UI", Font.BOLD, 28));
        title.setForeground(navy);
        JLabel subtitle = new JLabel("Manage student marks, calculate academic performance and generate report cards");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subtitle.setForeground(new Color(100, 116, 139));
        header.add(title);
        header.add(Box.createVerticalStrut(6));
        header.add(subtitle);
        root.add(header, BorderLayout.NORTH);

        JPanel content = new JPanel(new GridLayout(1, 2, 22, 0));
        content.setOpaque(false);
        root.add(content, BorderLayout.CENTER);

        JPanel inputCard = card();
        inputCard.setLayout(new BorderLayout(0, 14));
        JPanel form = new JPanel();
        form.setOpaque(false);
        form.setBorder(new EmptyBorder(2, 2, 2, 2));
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));

        section(form, "STUDENT INFORMATION");
        addField(form, "Student name", nameField);
        addField(form, "Roll number", rollField);
        form.add(Box.createVerticalStrut(8));
        section(form, "SUBJECT MARKS  •  OUT OF 100");
        for (int i = 0; i < SUBJECTS.length; i++) {
            markFields[i] = new JTextField();
            addField(form, SUBJECTS[i], markFields[i]);
        }
        JLabel hint = new JLabel("Enter whole-number marks from 0 to 100.");
        hint.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        hint.setForeground(new Color(120, 130, 145));
        hint.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(Box.createVerticalStrut(2));
        form.add(hint);

        JScrollPane formScroll = new JScrollPane(form);
        formScroll.setBorder(BorderFactory.createEmptyBorder());
        formScroll.setOpaque(false);
        formScroll.getViewport().setOpaque(false);
        formScroll.getVerticalScrollBar().setUnitIncrement(16);
        inputCard.add(formScroll, BorderLayout.CENTER);

        JButton calculate = button("Calculate Result", blue);
        JButton clear = button("Clear Form", new Color(100, 116, 139));
        JButton save = button("Save Report Card", new Color(5, 150, 105));

        JPanel actionRow = new JPanel(new GridLayout(1, 2, 10, 0));
        actionRow.setOpaque(false);
        actionRow.add(calculate);
        actionRow.add(clear);
        JPanel actions = new JPanel(new BorderLayout(0, 10));
        actions.setOpaque(false);
        actions.add(actionRow, BorderLayout.CENTER);
        actions.add(save, BorderLayout.SOUTH);
        inputCard.add(actions, BorderLayout.SOUTH);
        content.add(inputCard);

        JPanel outputCard = card();
        outputCard.setLayout(new BorderLayout(0, 14));
        JLabel outputHeading = new JLabel("RESULT SUMMARY");
        outputHeading.setFont(new Font("Segoe UI", Font.BOLD, 14));
        outputHeading.setForeground(navy);

        resultArea.setEditable(false);
        resultArea.setFont(new Font("Consolas", Font.PLAIN, 13));
        resultArea.setForeground(new Color(51, 65, 85));
        resultArea.setBackground(new Color(248, 250, 252));
        resultArea.setBorder(new EmptyBorder(18, 18, 18, 18));
        resultArea.setText("Your result will appear here.\n\n"
                + "After entering student details and marks:\n"
                + "• Click Calculate Result to view the summary.\n"
                + "• Click Save Report Card to save the record.\n\n"
                + "The class rank is calculated from saved student records.");
        resultArea.setLineWrap(false);
        JScrollPane resultScroll = new JScrollPane(resultArea);
        resultScroll.setBorder(BorderFactory.createLineBorder(new Color(226, 232, 240)));
        resultScroll.getVerticalScrollBar().setUnitIncrement(14);

        outputCard.add(outputHeading, BorderLayout.NORTH);
        outputCard.add(resultScroll, BorderLayout.CENTER);
        content.add(outputCard);

        JLabel footer = new JLabel("Student Result Processing System  |  Java Swing + File Handling");
        footer.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        footer.setForeground(new Color(125, 135, 150));
        root.add(footer, BorderLayout.SOUTH);

        calculate.addActionListener(e -> {
            Student s = readStudent();
            if (s != null) {
                s.rank = calculateRank(s);
                display(s);
            }
        });

        save.addActionListener(e -> {
            Student s = readStudent();
            if (s == null) return;
            try {
                saveStudent(s);
                s.rank = calculateRank(s);
                display(s);
                appendReport(s);
                JOptionPane.showMessageDialog(this,
                        "Report card saved successfully.\nClass rank: " + s.rank,
                        "Saved Successfully", JOptionPane.INFORMATION_MESSAGE);
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this, "Could not save the report:\n" + ex.getMessage(),
                        "File Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        clear.addActionListener(e -> {
            nameField.setText("");
            rollField.setText("");
            for (JTextField field : markFields) field.setText("");
            resultArea.setText("Your result will appear here.");
            nameField.requestFocusInWindow();
        });
    }

    private JPanel card() {
        JPanel p = new JPanel();
        p.setBackground(Color.WHITE);
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(225, 231, 239)),
                new EmptyBorder(18, 18, 18, 18)));
        return p;
    }

    private void section(JPanel panel, String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.BOLD, 11));
        label.setForeground(new Color(37, 99, 235));
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(label);
        panel.add(Box.createVerticalStrut(9));
    }

    private void addField(JPanel panel, String labelText, JTextField field) {
        JLabel label = new JLabel(labelText);
        label.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        label.setForeground(new Color(71, 85, 105));
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        field.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        field.setPreferredSize(new Dimension(300, 36));
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(203, 213, 225)),
                new EmptyBorder(5, 10, 5, 10)));
        field.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(label);
        panel.add(Box.createVerticalStrut(4));
        panel.add(field);
        panel.add(Box.createVerticalStrut(10));
    }

    private JButton button(String text, Color color) {
        JButton b = new JButton(text);
        b.setFont(new Font("Segoe UI", Font.BOLD, 13));
        b.setForeground(Color.WHITE);
        b.setBackground(color);
        b.setOpaque(true);
        b.setContentAreaFilled(true);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setBorder(new EmptyBorder(12, 14, 12, 14));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setPreferredSize(new Dimension(150, 44));
        return b;
    }

    private Student readStudent() {
        String name = nameField.getText().trim();
        String roll = rollField.getText().trim();
        if (name.isEmpty() || roll.isEmpty()) {
            error("Please enter the student name and roll number.");
            return null;
        }
        int[] marks = new int[SUBJECTS.length];
        for (int i = 0; i < SUBJECTS.length; i++) {
            try {
                marks[i] = Integer.parseInt(markFields[i].getText().trim());
                if (marks[i] < 0 || marks[i] > 100) {
                    error(SUBJECTS[i] + " marks must be between 0 and 100.");
                    return null;
                }
            } catch (NumberFormatException ex) {
                error("Please enter valid whole-number marks for " + SUBJECTS[i] + ".");
                return null;
            }
        }
        return new Student(name, roll, marks);
    }

    private void error(String message) {
        JOptionPane.showMessageDialog(this, message, "Check Input", JOptionPane.WARNING_MESSAGE);
    }

    private static String gradeFor(double p) {
        if (p >= 90) return "A+";
        if (p >= 80) return "A";
        if (p >= 70) return "B+";
        if (p >= 60) return "B";
        if (p >= 50) return "C";
        if (p >= 40) return "D";
        return "F";
    }

    private java.util.List<Student> loadStudents() throws IOException {
        java.util.List<Student> list = new ArrayList<>();
        File file = new File(DATA_FILE);
        if (!file.exists()) return list;
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] p = line.split(",", -1);
                if (p.length != 7) continue;
                try {
                    int[] m = new int[5];
                    for (int i = 0; i < 5; i++) m[i] = Integer.parseInt(p[i + 2]);
                    list.add(new Student(p[0], p[1], m));
                } catch (NumberFormatException ignored) { }
            }
        }
        return list;
    }

    private void saveStudent(Student student) throws IOException {
        java.util.List<Student> list = loadStudents();
        boolean found = false;
        for (int i = 0; i < list.size(); i++) {
            if (list.get(i).roll.equalsIgnoreCase(student.roll)) {
                list.set(i, student);
                found = true;
                break;
            }
        }
        if (!found) list.add(student);
        try (PrintWriter out = new PrintWriter(new FileWriter(DATA_FILE))) {
            for (Student s : list) {
                out.println(clean(s.name) + "," + clean(s.roll) + ","
                        + s.marks[0] + "," + s.marks[1] + "," + s.marks[2] + ","
                        + s.marks[3] + "," + s.marks[4]);
            }
        }
    }

    private String clean(String value) {
        return value.replace(",", " ").replace("\n", " ").replace("\r", " ");
    }

    private int calculateRank(Student current) {
        try {
            java.util.List<Student> list = loadStudents();
            list.sort((a, b) -> Integer.compare(b.total, a.total));
            for (int i = 0; i < list.size(); i++) {
                if (list.get(i).roll.equalsIgnoreCase(current.roll)) return i + 1;
            }
        } catch (IOException ignored) { }
        return 1;
    }

    private void display(Student s) {
        StringBuilder text = new StringBuilder();
        text.append("STUDENT RESULT REPORT\n");
        text.append("========================================\n\n");
        text.append(String.format("%-19s: %s%n", "Student Name", s.name));
        text.append(String.format("%-19s: %s%n", "Roll Number", s.roll));
        text.append("----------------------------------------\n");
        for (int i = 0; i < SUBJECTS.length; i++)
            text.append(String.format("%-25s %3d / 100%n", SUBJECTS[i], s.marks[i]));
        text.append("----------------------------------------\n");
        text.append(String.format("%-19s: %d / 500%n", "Total Marks", s.total));
        text.append(String.format("%-19s: %.2f%%%n", "Percentage", s.percentage));
        text.append(String.format("%-19s: %s%n", "Grade", s.grade));
        text.append(String.format("%-19s: %.2f / 10%n", "CGPA", s.cgpa));
        text.append(String.format("%-19s: %d%n", "Class Rank", s.rank));
        text.append("\n========================================\n");
        text.append("       Keep learning and growing!");
        resultArea.setText(text.toString());
        resultArea.setCaretPosition(0);
    }

    private void appendReport(Student s) throws IOException {
        try (PrintWriter out = new PrintWriter(new FileWriter(REPORT_FILE, true))) {
            out.println("STUDENT RESULT REPORT");
            out.println("========================================");
            out.println("Student Name : " + s.name);
            out.println("Roll Number  : " + s.roll);
            for (int i = 0; i < SUBJECTS.length; i++)
                out.printf("%-25s: %d / 100%n", SUBJECTS[i], s.marks[i]);
            out.println("----------------------------------------");
            out.println("Total Marks  : " + s.total + " / 500");
            out.printf("Percentage   : %.2f%%%n", s.percentage);
            out.println("Grade        : " + s.grade);
            out.printf("CGPA         : %.2f / 10%n", s.cgpa);
            out.println("Class Rank   : " + s.rank);
            out.println("========================================\n");
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) { }
            new StudentResultProcessing().setVisible(true);
        });
    }
}

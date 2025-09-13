package com.wipro.studentgrade.gui;

import com.wipro.studentgrade.bean.StudentBean;
import com.wipro.studentgrade.dao.StudentDAO;
import com.wipro.studentgrade.service.GradeProcessor;
import com.wipro.studentgrade.util.InvalidMarkException;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/**
 * GUI Frontend for Student Grade Generation System
 */
public class StudentGradeGUI extends JFrame {

    // GUI Components
    private JTextField nameField;
    private JTextField mark1Field, mark2Field, mark3Field, mark4Field, mark5Field;
    private JTextArea resultArea;
    private JButton calculateButton, clearButton, exitButton;

    // Service layer
    private GradeProcessor gradeProcessor;

    public StudentGradeGUI() {
        this.gradeProcessor = new GradeProcessor();
        initializeGUI();
        initializeDatabase();
    }

    private void initializeDatabase() {
        SwingUtilities.invokeLater(() -> {
            StudentDAO dao = new StudentDAO();
            dao.initializeDatabase();
        });
    }

    private void initializeGUI() {
        setTitle("Student Grade Generation System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        // Create main panel with padding
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(new EmptyBorder(20, 20, 20, 20));

        // Header
        JLabel headerLabel = new JLabel("Student Grade Generation System", JLabel.CENTER);
        headerLabel.setFont(new Font("Arial", Font.BOLD, 18));
        headerLabel.setForeground(new Color(25, 118, 210));
        mainPanel.add(headerLabel, BorderLayout.NORTH);

        // Input Panel
        JPanel inputPanel = createInputPanel();
        mainPanel.add(inputPanel, BorderLayout.CENTER);

        // Button Panel
        JPanel buttonPanel = createButtonPanel();
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(mainPanel);

        // Set window properties
        pack();
        setLocationRelativeTo(null);
        setResizable(false);

        // Set focus to name field
        SwingUtilities.invokeLater(() -> nameField.requestFocus());
    }

    private JPanel createInputPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));

        // Student details panel
        JPanel detailsPanel = new JPanel(new GridBagLayout());
        detailsPanel.setBorder(BorderFactory.createTitledBorder("Student Details"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);

        // Name field
        gbc.gridx = 0; gbc.gridy = 0; gbc.anchor = GridBagConstraints.WEST;
        detailsPanel.add(new JLabel("Student Name:"), gbc);
        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL; gbc.weightx = 1.0;
        nameField = new JTextField(20);
        detailsPanel.add(nameField, gbc);

        // Marks panel
        JPanel marksPanel = new JPanel(new GridBagLayout());
        marksPanel.setBorder(BorderFactory.createTitledBorder("Subject Marks (0-100)"));
        GridBagConstraints mgbc = new GridBagConstraints();
        mgbc.insets = new Insets(5, 5, 5, 5);

        // Create mark fields
        String[] subjects = {"Subject 1:", "Subject 2:", "Subject 3:", "Subject 4:", "Subject 5:"};
        JTextField[] markFields = new JTextField[5];

        for (int i = 0; i < 5; i++) {
            mgbc.gridx = 0; mgbc.gridy = i; mgbc.anchor = GridBagConstraints.WEST;
            marksPanel.add(new JLabel(subjects[i]), mgbc);

            mgbc.gridx = 1; mgbc.fill = GridBagConstraints.HORIZONTAL; mgbc.weightx = 1.0;
            markFields[i] = new JTextField(10);
            markFields[i].setHorizontalAlignment(JTextField.CENTER);
            marksPanel.add(markFields[i], mgbc);
        }

        // Assign to instance variables
        mark1Field = markFields[0];
        mark2Field = markFields[1];
        mark3Field = markFields[2];
        mark4Field = markFields[3];
        mark5Field = markFields[4];

        // Result area
        resultArea = new JTextArea(8, 40);
        resultArea.setEditable(false);
        resultArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        resultArea.setBackground(new Color(248, 248, 248));
        resultArea.setBorder(BorderFactory.createLoweredBevelBorder());
        JScrollPane scrollPane = new JScrollPane(resultArea);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Results"));

        panel.add(detailsPanel, BorderLayout.NORTH);
        panel.add(marksPanel, BorderLayout.CENTER);
        panel.add(scrollPane, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel createButtonPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));

        calculateButton = new JButton("Calculate Grade");
        calculateButton.setPreferredSize(new Dimension(160, 40));
        calculateButton.setFont(new Font("Arial", Font.BOLD, 14));
        calculateButton.setBackground(new Color(76, 175, 80));
        calculateButton.setForeground(Color.BLACK);
        calculateButton.setFocusPainted(false);
        calculateButton.addActionListener(new CalculateButtonListener());

        clearButton = new JButton("Clear");
        clearButton.setPreferredSize(new Dimension(120, 40));
        clearButton.setFont(new Font("Arial", Font.BOLD, 14));
        clearButton.setBackground(new Color(255, 152, 0));
        clearButton.setForeground(Color.BLACK);
        clearButton.setFocusPainted(false);
        clearButton.addActionListener(new ClearButtonListener());

        exitButton = new JButton("Exit");
        exitButton.setPreferredSize(new Dimension(120, 40));
        exitButton.setFont(new Font("Arial", Font.BOLD, 14));
        exitButton.setBackground(new Color(244, 67, 54));
        exitButton.setForeground(Color.BLACK);
        exitButton.setFocusPainted(false);
        exitButton.addActionListener(e -> System.exit(0));

        panel.add(calculateButton);
        panel.add(clearButton);
        panel.add(exitButton);

        return panel;
    }

    private class CalculateButtonListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            try {
                // Validate input
                if (nameField.getText().trim().isEmpty()) {
                    showError("Please enter student name.");
                    nameField.requestFocus();
                    return;
                }

                // Parse marks
                int mark1 = parseAndValidateMark(mark1Field.getText(), "Subject 1");
                int mark2 = parseAndValidateMark(mark2Field.getText(), "Subject 2");
                int mark3 = parseAndValidateMark(mark3Field.getText(), "Subject 3");
                int mark4 = parseAndValidateMark(mark4Field.getText(), "Subject 4");
                int mark5 = parseAndValidateMark(mark5Field.getText(), "Subject 5");

                // Validate marks range
                if (!isValidMark(mark1) || !isValidMark(mark2) || !isValidMark(mark3) || !isValidMark(mark4) || !isValidMark(mark5)) {
                    throw new InvalidMarkException("Marks must be between 0 and 100.");
                }

                // Create student bean
                StudentBean student = new StudentBean(nameField.getText().trim(),
                        mark1, mark2, mark3, mark4, mark5);

                // Process grade
                String result = gradeProcessor.generateGrade(student);

                // Display results
                displayResults(student, result);

            } catch (NumberFormatException ex) {
                showError("Please enter valid numeric marks for all subjects.");
            } catch (InvalidMarkException ex) {
                showError(ex.getMessage());
            } catch (Exception ex) {
                showError("An error occurred: " + ex.getMessage());
            }
        }

        private int parseAndValidateMark(String markText, String subject) throws NumberFormatException {
            if (markText.trim().isEmpty()) {
                throw new NumberFormatException("Empty mark for " + subject);
            }
            return Integer.parseInt(markText.trim());
        }

        private boolean isValidMark(int mark) {
            return mark >= 0 && mark <= 100;
        }
    }

    private class ClearButtonListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            nameField.setText("");
            mark1Field.setText("");
            mark2Field.setText("");
            mark3Field.setText("");
            mark4Field.setText("");
            mark5Field.setText("");
            resultArea.setText("");
            nameField.requestFocus();
        }
    }

    private void displayResults(StudentBean student, String dbResult) {
        StringBuilder result = new StringBuilder();
        result.append("=== GRADE CALCULATION RESULTS ===\n\n");
        result.append("Student Name: ").append(student.getName()).append("\n");
        result.append("Grade: ").append(student.getGrade()).append("\n");

        resultArea.setText(result.toString());
        resultArea.setCaretPosition(0);
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Input Error", JOptionPane.ERROR_MESSAGE);
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }

        SwingUtilities.invokeLater(() -> {
            new StudentGradeGUI().setVisible(true);
        });
    }
}
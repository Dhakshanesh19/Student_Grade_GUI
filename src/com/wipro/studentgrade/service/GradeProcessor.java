package com.wipro.studentgrade.service;

import com.wipro.studentgrade.bean.StudentBean;
import com.wipro.studentgrade.dao.StudentDAO;
import com.wipro.studentgrade.util.InvalidMarkException;

/**
 * Service class for processing grades and validating marks
 */
public class GradeProcessor {

    private StudentDAO studentDAO;

    public GradeProcessor() {
        this.studentDAO = new StudentDAO();
    }

    /**
     * Validates marks, calculates total, average, assigns grade
     */
    public String generateGrade(StudentBean bean) throws InvalidMarkException {
        // Validate all marks
        validateMark(bean.getMark1(), "Subject 1");
        validateMark(bean.getMark2(), "Subject 2");
        validateMark(bean.getMark3(), "Subject 3");
        validateMark(bean.getMark4(), "Subject 4");
        validateMark(bean.getMark5(), "Subject 5");

        // Calculate total
        int total = bean.getMark1() + bean.getMark2() + bean.getMark3() +
                bean.getMark4() + bean.getMark5();
        bean.setTotal(total);

        // Calculate average
        int average = total / 5;
        bean.setAverage(average);

        // Assign grade based on average
        String grade = assignGrade(average);
        bean.setGrade(grade);

        // Generate student ID
        String studentId = studentDAO.generateId(bean.getName());
        bean.setStudentId(studentId);

        // Insert into database
        String result = studentDAO.insertStudent(bean);

        return result;
    }

    /**
     * Validates individual mark to be between 0-100
     */
    private void validateMark(int mark, String subject) throws InvalidMarkException {
        if (mark < 0 || mark > 100) {
            throw new InvalidMarkException("Invalid mark for " + subject + ": " + mark +
                    ". Marks must be between 0 and 100.");
        }
    }

    /**
     * Assigns grade based on average marks
     * A: ≥90, B: ≥75, C: ≥60, D: ≥40, F: <40
     */
    private String assignGrade(int average) {
        if (average >= 90) {
            return "A";
        } else if (average >= 75) {
            return "B";
        } else if (average >= 60) {
            return "C";
        } else if (average >= 40) {
            return "D";
        } else {
            return "F";
        }
    }

    /**
     * Main method for testing
     */
    public static void main(String[] args) {
        // Initialize database
        StudentDAO dao = new StudentDAO();
        dao.initializeDatabase();

        GradeProcessor processor = new GradeProcessor();

        // Test cases
        testCase1(processor);
        testCase2(processor);
        testCase3(processor);
    }

    private static void testCase1(GradeProcessor processor) {
        System.out.println("=== Test Case 1 ===");
        StudentBean student = new StudentBean("John Doe", 95, 87, 93, 88, 91);
        try {
            String result = processor.generateGrade(student);
            System.out.println("Expected Grade: A, Actual Grade: " + student.getGrade());
            System.out.println("Result: " + result);
        } catch (InvalidMarkException e) {
            System.err.println(e.toString());
        }
        System.out.println();
    }

    private static void testCase2(GradeProcessor processor) {
        System.out.println("=== Test Case 2 ===");
        StudentBean student = new StudentBean("Jane Smith", 60, 45, 55, 65, 59);
        try {
            String result = processor.generateGrade(student);
            System.out.println("Expected Grade: C, Actual Grade: " + student.getGrade());
            System.out.println("Result: " + result);
        } catch (InvalidMarkException e) {
            System.err.println(e.toString());
        }
        System.out.println();
    }

    private static void testCase3(GradeProcessor processor) {
        System.out.println("=== Test Case 3 ===");
        StudentBean student = new StudentBean("Invalid Student", -5, 75, 80, 85, 90);
        try {
            String result = processor.generateGrade(student);
            System.out.println("Result: " + result);
        } catch (InvalidMarkException e) {
            System.out.println("Expected: Invalid Marks, Actual: " + e.toString());
        }
        System.out.println();
    }
}
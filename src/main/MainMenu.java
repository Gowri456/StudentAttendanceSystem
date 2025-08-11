package main;

import java.sql.*;
import java.util.Scanner;

public class MainMenu {

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        // Connect to DB
        try (Connection conn = DriverManager.getConnection(
        		"jdbc:mysql://localhost:3306/student_attendance?allowPublicKeyRetrieval=true&useSSL=false", 
        	    "root", "HappyLearning")) {

            while (true) {
                System.out.println("\n===== Student Attendance System =====");
                System.out.println("1. View Students");
                System.out.println("2. View Subjects");
                System.out.println("3. View Attendance");
                System.out.println("4. Mark Attendance");
                System.out.println("5. Add Student");
                System.out.println("6. Update Records");
                System.out.println("7. Delete Records");
                System.out.println("8. Exit");
                System.out.print("Enter your choice: ");

                int choice = sc.nextInt();
                sc.nextLine(); // consume newline

                switch (choice) {
                    case 1:
                        viewStudents(conn);
                        break;
                    case 2:
                        viewSubjects(conn);
                        break;
                    case 3:
                        viewAttendance(conn);
                        break;
                    case 4:
                        markAttendance(conn, sc);
                        break;
                    case 5:
                        addStudent(conn, sc);
                        break;
                    case 6:
                        updateRecord(conn, sc);
                        break;
                    case 7:
                        deleteRecord(conn, sc);
                        break;
                    case 8:
                        System.out.println("Exiting...");
                        return;
                    default:
                        System.out.println("Invalid choice!");
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static void viewStudents(Connection conn) {
        System.out.println("\n--- Students ---");
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT student_id, name, roll_number, class_name FROM students")) {

            while (rs.next()) {
                int id = rs.getInt("student_id");
                String name = rs.getString("name");
                String roll = rs.getString("roll_number");
                String className = rs.getString("class_name");
                System.out.println(id + " | " + name + " | " + roll + " | " + className);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    public static void viewSubjects(Connection conn) {
        System.out.println("\n--- Subjects ---");
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT subject_id, subject_name FROM subjects")) {

            while (rs.next()) {
                int id = rs.getInt("subject_id");
                String name = rs.getString("subject_name");
                System.out.println(id + " | " + name);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static void viewAttendance(Connection conn) {
        System.out.println("\n--- Attendance Records ---");
        String query = "SELECT a.attendance_id, s.name AS student_name, sub.subject_name, a.date, a.status " +
                       "FROM attendance a " +
                       "JOIN students s ON a.student_id = s.student_id " +
                       "JOIN subjects sub ON a.subject_id = sub.subject_id " +
                       "ORDER BY a.date DESC";

        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            while (rs.next()) {
                int attendanceId = rs.getInt("attendance_id");
                String studentName = rs.getString("student_name");
                String subjectName = rs.getString("subject_name");
                Date date = rs.getDate("date");
                String status = rs.getString("status");

                System.out.printf("%d | %s | %s | %s | %s%n", attendanceId, studentName, subjectName, date, status);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static void markAttendance(Connection conn, Scanner sc) {
        try {
            System.out.print("Enter Student ID: ");
            int studentId = sc.nextInt();
            System.out.print("Enter Subject ID: ");
            int subjectId = sc.nextInt();
            System.out.print("Enter Date (YYYY-MM-DD): ");
            String date = sc.next();
            System.out.print("Enter Status (Present/Absent): ");
            String status = sc.next();

            String query = "INSERT INTO attendance (student_id, subject_id, date, status) VALUES (?, ?, ?, ?)";
            try (PreparedStatement pstmt = conn.prepareStatement(query)) {
                pstmt.setInt(1, studentId);
                pstmt.setInt(2, subjectId);
                pstmt.setString(3, date);
                pstmt.setString(4, status);
                int rowsInserted = pstmt.executeUpdate();

                if (rowsInserted > 0) {
                    System.out.println("Attendance marked successfully!");
                } else {
                    System.out.println("Failed to mark attendance.");
                }
            }
        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("Invalid input: " + e.getMessage());
        }
    }
    public static void addStudent(Connection conn, Scanner sc) {
        try {
            System.out.print("Enter Name: ");
            String name = sc.nextLine();
            System.out.print("Enter Roll Number: ");
            String rollNumber = sc.nextLine();
            System.out.print("Enter Class Name: ");
            String className = sc.nextLine();

            String query = "INSERT INTO students (name, roll_number, class_name) VALUES (?, ?, ?)";
            try (PreparedStatement pstmt = conn.prepareStatement(query)) {
                pstmt.setString(1, name);
                pstmt.setString(2, rollNumber);
                pstmt.setString(3, className);

                int rowsInserted = pstmt.executeUpdate();
                if (rowsInserted > 0) {
                    System.out.println("Student added successfully!");
                } else {
                    System.out.println("Failed to add student.");
                }
            }
        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
    }
    public static void updateRecord(Connection conn, Scanner sc) {
        try {
            System.out.print("Enter Student ID to update: ");
            int studentId = Integer.parseInt(sc.nextLine());

            System.out.print("Enter new Name: ");
            String newName = sc.nextLine();

            System.out.print("Enter new Roll Number: ");
            String newRollNumber = sc.nextLine();

            System.out.print("Enter new Class Name: ");
            String newClassName = sc.nextLine();

            String query = "UPDATE students SET name = ?, roll_number = ?, class_name = ? WHERE student_id = ?";
            try (PreparedStatement pstmt = conn.prepareStatement(query)) {
                pstmt.setString(1, newName);
                pstmt.setString(2, newRollNumber);
                pstmt.setString(3, newClassName);
                pstmt.setInt(4, studentId);

                int rowsUpdated = pstmt.executeUpdate();
                if (rowsUpdated > 0) {
                    System.out.println("Student record updated successfully!");
                } else {
                    System.out.println("Student with ID " + studentId + " not found.");
                }
            }
        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        } catch (NumberFormatException e) {
            System.out.println("Invalid input. Please enter a valid student ID.");
        }
    }
    public static void deleteRecord(Connection conn, Scanner sc) {
        try {
            System.out.print("Enter Student ID to delete: ");
            int studentId = Integer.parseInt(sc.nextLine());

            String query = "DELETE FROM students WHERE student_id = ?";
            try (PreparedStatement pstmt = conn.prepareStatement(query)) {
                pstmt.setInt(1, studentId);
                int rowsDeleted = pstmt.executeUpdate();

                if (rowsDeleted > 0) {
                    System.out.println("Student record deleted successfully!");
                } else {
                    System.out.println("No student found with ID " + studentId);
                }
            }
        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        } catch (NumberFormatException e) {
            System.out.println("Invalid input. Please enter a valid student ID.");
        }
    }

}

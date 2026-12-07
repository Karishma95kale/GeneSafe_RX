import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Migration utility to import synthetic patient data from data/patients_project.csv
 * into MySQL database 'genesafe_rx' table 'patients'.
 */
public class PatientDataMigration {

    private static final String CSV_FILE_PATH = "data/patients_project.csv";

    private static final String CREATE_TABLE_SQL = 
        "CREATE TABLE IF NOT EXISTS patients (" +
        "  patient_id VARCHAR(50) PRIMARY KEY, " +
        "  patient_name VARCHAR(100) NOT NULL, " +
        "  age INT NOT NULL, " +
        "  gender VARCHAR(20) NOT NULL, " +
        "  weight DECIMAL(6,2) NOT NULL, " +
        "  drug VARCHAR(50) NOT NULL, " +
        "  cyp2c9 VARCHAR(20) NOT NULL, " +
        "  vkorc1 VARCHAR(20) NOT NULL, " +
        "  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP" +
        ");";

    private static final String INSERT_OR_UPDATE_SQL = 
        "INSERT INTO patients (patient_id, patient_name, age, gender, weight, drug, cyp2c9, vkorc1) " +
        "VALUES (?, ?, ?, ?, ?, ?, ?, ?) " +
        "ON DUPLICATE KEY UPDATE " +
        "  patient_name = VALUES(patient_name), " +
        "  age = VALUES(age), " +
        "  gender = VALUES(gender), " +
        "  weight = VALUES(weight), " +
        "  drug = VALUES(drug), " +
        "  cyp2c9 = VALUES(cyp2c9), " +
        "  vkorc1 = VALUES(vkorc1);";

    public static void main(String[] args) {
        System.out.println("=== PATIENT DATA MIGRATION ===");
        
        File csvFile = new File(CSV_FILE_PATH);
        if (!csvFile.exists()) {
            // Try parent path fallback if run from src
            csvFile = new File("../" + CSV_FILE_PATH);
        }

        if (!csvFile.exists()) {
            System.err.println("Migration Error: CSV file not found at " + CSV_FILE_PATH);
            return;
        }

        int totalRecords = 0;
        int successfulMigrated = 0;
        int failedRecords = 0;

        try (Connection conn = DatabaseConnection.getConnection()) {
            if (conn == null) {
                System.err.println("Migration Error: Could not establish database connection.");
                return;
            }

            // Ensure table exists
            try (Statement stmt = conn.createStatement()) {
                stmt.execute(CREATE_TABLE_SQL);
            }

            // Disable autocommit for batch efficiency
            conn.setAutoCommit(false);

            try (BufferedReader reader = new BufferedReader(new FileReader(csvFile));
                 PreparedStatement pstmt = conn.prepareStatement(INSERT_OR_UPDATE_SQL)) {

                String line = reader.readLine(); // Header
                if (line == null) {
                    System.err.println("Migration Error: CSV file is empty.");
                    return;
                }

                while ((line = reader.readLine()) != null) {
                    line = line.trim();
                    if (line.isEmpty()) {
                        continue;
                    }

                    totalRecords++;
                    String[] tokens = line.split(",", -1);
                    if (tokens.length < 8) {
                        failedRecords++;
                        continue;
                    }

                    try {
                        String patientId = tokens[0].trim();
                        String patientName = tokens[1].trim();
                        int age = Integer.parseInt(tokens[2].trim());
                        String gender = tokens[3].trim();
                        double weight = Double.parseDouble(tokens[4].trim());
                        String drug = tokens[5].trim();
                        String cyp2c9 = tokens[6].trim();
                        String vkorc1 = tokens[7].trim();

                        pstmt.setString(1, patientId);
                        pstmt.setString(2, patientName);
                        pstmt.setInt(3, age);
                        pstmt.setString(4, gender);
                        pstmt.setDouble(5, weight);
                        pstmt.setString(6, drug);
                        pstmt.setString(7, cyp2c9);
                        pstmt.setString(8, vkorc1);

                        pstmt.addBatch();
                        successfulMigrated++;

                        if (successfulMigrated % 1000 == 0) {
                            pstmt.executeBatch();
                        }
                    } catch (NumberFormatException | SQLException e) {
                        failedRecords++;
                    }
                }

                pstmt.executeBatch();
                conn.commit();

            } catch (IOException | SQLException e) {
                conn.rollback();
                System.err.println("Migration Error during data processing: " + e.getMessage());
                return;
            } finally {
                conn.setAutoCommit(true);
            }

            System.out.println("CSV records found: " + totalRecords);
            System.out.println("Successfully migrated: " + successfulMigrated);
            System.out.println("Failed: " + failedRecords);
            System.out.println("Migration completed successfully.");

            // Verification steps
            verifyDatabaseState(conn);

        } catch (SQLException e) {
            System.err.println("Migration Error: Database execution failed. " + e.getMessage());
        }
    }

    private static void verifyDatabaseState(Connection conn) {
        System.out.println("\n=== DATABASE VERIFICATION ===");
        
        // 1. Check total count
        String countSql = "SELECT COUNT(*) FROM patients;";
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(countSql)) {
            if (rs.next()) {
                int count = rs.getInt(1);
                System.out.println("Total patients in database: " + count);
            }
        } catch (SQLException e) {
            System.err.println("Verification Error (COUNT): " + e.getMessage());
        }

        // 2. Check patient PA135312261
        String querySql = "SELECT patient_id, patient_name, age, gender, weight, drug, cyp2c9, vkorc1 FROM patients WHERE patient_id = ?;";
        try (PreparedStatement pstmt = conn.prepareStatement(querySql)) {
            pstmt.setString(1, "PA135312261");
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    System.out.println("Verified Patient PA135312261:");
                    System.out.println("  Patient ID: " + rs.getString("patient_id"));
                    System.out.println("  Patient Name: " + rs.getString("patient_name"));
                    System.out.println("  Age: " + rs.getInt("age"));
                    System.out.println("  Gender: " + rs.getString("gender"));
                    System.out.println("  Weight: " + rs.getDouble("weight"));
                    System.out.println("  Drug: " + rs.getString("drug"));
                    System.out.println("  CYP2C9: " + rs.getString("cyp2c9"));
                    System.out.println("  VKORC1: " + rs.getString("vkorc1"));
                } else {
                    System.err.println("Verification Error: Patient PA135312261 not found in database.");
                }
            }
        } catch (SQLException e) {
            System.err.println("Verification Error (PA135312261 query): " + e.getMessage());
        }
    }
}

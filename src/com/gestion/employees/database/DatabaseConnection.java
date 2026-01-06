package com.gestion.employees.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseConnection {
    // MySQL connection parameters
    private static final String URL = "jdbc:mysql://localhost:3306/employees_db";
    private static final String USER = "root";
    private static final String PASSWORD = "chawi2003";
    private static Connection connection = null;
    
    public static Connection getConnection() {
        try {
            if (connection == null || connection.isClosed()) {
                // Load MySQL JDBC driver
                Class.forName("com.mysql.cj.jdbc.Driver");
                
                // Create connection
                connection = DriverManager.getConnection(URL, USER, PASSWORD);
                System.out.println("Connexion à la base de données MySQL établie!");
                
                // Create database if not exists
                createDatabaseIfNotExists();
                createTables();
            }
        } catch (ClassNotFoundException e) {
            System.err.println("Erreur: Driver MySQL JDBC non trouvé!");
            System.err.println("Assurez-vous d'avoir le fichier mysql-connector-java.jar dans votre classpath");
            e.printStackTrace();
        } catch (SQLException e) {
            System.err.println("Erreur de connexion à la base de données MySQL: " + e.getMessage());
            System.err.println("Vérifiez que:");
            System.err.println("1. MySQL est en cours d'exécution");
            System.err.println("2. Le nom d'utilisateur et le mot de passe sont corrects");
            System.err.println("3. Le port 3306 est accessible");
            e.printStackTrace();
        }
        return connection;
    }
    
    private static void createDatabaseIfNotExists() {
        try {
            // First connect without database to create it
            Connection tempConn = DriverManager.getConnection("jdbc:mysql://localhost:3306/", USER, PASSWORD);
            Statement stmt = tempConn.createStatement();
            
            // Create database if not exists
            String createDb = "CREATE DATABASE IF NOT EXISTS employees_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci";
            stmt.executeUpdate(createDb);
            System.out.println("Base de données 'employees_db' créée ou déjà existante");
            
            stmt.close();
            tempConn.close();
            
        } catch (SQLException e) {
            System.err.println("Erreur lors de la création de la base de données: " + e.getMessage());
        }
    }
    
    private static void createTables() {
        System.out.println("Création des tables...");
        
        // Use employees_db
        String useDb = "USE employees_db";
        
        // Create departments table
        String createDepartmentsTable = """
            CREATE TABLE IF NOT EXISTS departments (
                id INT PRIMARY KEY AUTO_INCREMENT,
                name VARCHAR(100) NOT NULL UNIQUE,
                description TEXT,
                created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
            ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
            """;
            
        // Create roles table
        String createRolesTable = """
            CREATE TABLE IF NOT EXISTS roles (
                id INT PRIMARY KEY AUTO_INCREMENT,
                title VARCHAR(100) NOT NULL UNIQUE,
                description TEXT,
                created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
            ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
            """;
            
        // Create employees table
        String createEmployeesTable = """
            CREATE TABLE IF NOT EXISTS employees (
                id INT PRIMARY KEY AUTO_INCREMENT,
                first_name VARCHAR(100) NOT NULL,
                last_name VARCHAR(100) NOT NULL,
                email VARCHAR(255) UNIQUE,
                phone VARCHAR(20),
                hire_date DATE NOT NULL,
                department_id INT,
                role_id INT,
                employee_code VARCHAR(50) UNIQUE NOT NULL,
                is_active BOOLEAN DEFAULT true,
                created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                FOREIGN KEY (department_id) REFERENCES departments(id) ON DELETE SET NULL,
                FOREIGN KEY (role_id) REFERENCES roles(id) ON DELETE SET NULL,
                INDEX idx_employee_code (employee_code),
                INDEX idx_department (department_id),
                INDEX idx_role (role_id),
                INDEX idx_active (is_active)
            ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
            """;
        
        try (Statement stmt = getConnection().createStatement()) {
            // Use the database
            stmt.execute(useDb);
            
            // Create tables
            stmt.execute(createDepartmentsTable);
            System.out.println("Table 'departments' créée");
            
            stmt.execute(createRolesTable);
            System.out.println("Table 'roles' créée");
            
            stmt.execute(createEmployeesTable);
            System.out.println("Table 'employees' créée");
            
            insertSampleData();
        } catch (SQLException e) {
            System.err.println("Erreur lors de la création des tables: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    private static void insertSampleData() {
        System.out.println("Insertion des données d'exemple...");
        
        // Insert departments (using INSERT IGNORE for MySQL)
        String insertDepartments = """
            INSERT IGNORE INTO departments (id, name, description) VALUES
            (1, 'IT', 'Département des Technologies de l''Information'),
            (2, 'RH', 'Département des Ressources Humaines'),
            (3, 'Finance', 'Département Financier et Comptable'),
            (4, 'Marketing', 'Département Marketing et Ventes'),
            (5, 'Production', 'Département de Production'),
            (6, 'Logistique', 'Département Logistique'),
            (7, 'Qualité', 'Département Assurance Qualité'),
            (8, 'Direction', 'Direction Générale');
            """;
            
        // Insert roles
        String insertRoles = """
            INSERT IGNORE INTO roles (id, title, description) VALUES
            (1, 'Développeur', 'Développeur Logiciel'),
            (2, 'Manager', 'Manager de Département'),
            (3, 'Spécialiste RH', 'Spécialiste en Ressources Humaines'),
            (4, 'Comptable', 'Comptable Financier'),
            (5, 'Représentant Commercial', 'Marketing et Ventes'),
            (6, 'Technicien', 'Technicien de Production'),
            (7, 'Analyste', 'Analyste Business'),
            (8, 'Directeur', 'Directeur de Département');
            """;
            
        // Insert sample employees
        String insertEmployees = """
            INSERT IGNORE INTO employees (id, first_name, last_name, email, phone, hire_date, 
                                         department_id, role_id, employee_code, is_active) VALUES
            (1, 'Jean', 'Dupont', 'jean.dupont@entreprise.com', '0612345678', '2023-01-15', 1, 1, 'EMP001', true),
            (2, 'Marie', 'Martin', 'marie.martin@entreprise.com', '0623456789', '2022-06-01', 2, 3, 'EMP002', true),
            (3, 'Pierre', 'Durand', 'pierre.durand@entreprise.com', '0634567890', '2021-03-10', 3, 4, 'EMP003', true),
            (4, 'Sophie', 'Leroy', 'sophie.leroy@entreprise.com', '0645678901', '2020-11-22', 4, 5, 'EMP004', false),
            (5, 'Thomas', 'Moreau', 'thomas.moreau@entreprise.com', '0656789012', '2023-02-28', 1, 1, 'EMP005', true),
            (6, 'Julie', 'Petit', 'julie.petit@entreprise.com', '0667890123', '2022-08-14', 2, 2, 'EMP006', true),
            (7, 'David', 'Bernard', 'david.bernard@entreprise.com', '0678901234', '2021-12-05', 3, 8, 'EMP007', true),
            (8, 'Sarah', 'Robert', 'sarah.robert@entreprise.com', '0689012345', '2020-07-30', 4, 5, 'EMP008', true),
            (9, 'Nicolas', 'Richard', 'nicolas.richard@entreprise.com', '0690123456', '2023-04-18', 5, 6, 'EMP009', false),
            (10, 'Laura', 'Simon', 'laura.simon@entreprise.com', '0601234567', '2022-09-25', 6, 6, 'EMP010', true);
            """;
        
        String checkDepartments = "SELECT COUNT(*) FROM departments";
        String checkRoles = "SELECT COUNT(*) FROM roles";
        String checkEmployees = "SELECT COUNT(*) FROM employees";
        
        try (Statement stmt = getConnection().createStatement()) {
            // Check if departments exist
            var rs1 = stmt.executeQuery(checkDepartments);
            if (rs1.next() && rs1.getInt(1) == 0) {
                stmt.execute(insertDepartments);
                System.out.println("Données des départements insérées");
            }
            
            // Check if roles exist
            var rs2 = stmt.executeQuery(checkRoles);
            if (rs2.next() && rs2.getInt(1) == 0) {
                stmt.execute(insertRoles);
                System.out.println("Données des rôles insérées");
            }
            
            // Check if employees exist
            var rs3 = stmt.executeQuery(checkEmployees);
            if (rs3.next() && rs3.getInt(1) == 0) {
                stmt.execute(insertEmployees);
                System.out.println("Données des employés insérées");
            }
            
            System.out.println("Données d'exemple prêtes!");
            
        } catch (SQLException e) {
            System.err.println("Erreur lors de l'insertion des données d'exemple: " + e.getMessage());
            // Continue even if sample data fails
        }
    }
    
    public static void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                System.out.println("Connexion à la base de données fermée");
            }
        } catch (SQLException e) {
            System.err.println("Erreur lors de la fermeture de la connexion: " + e.getMessage());
        }
    }
    
    // Test method to verify connection
    public static void testConnection() {
        try {
            Connection conn = getConnection();
            if (conn != null && !conn.isClosed()) {
                System.out.println("✓ Connexion MySQL établie avec succès!");
                
                // Test query
                Statement stmt = conn.createStatement();
                var rs = stmt.executeQuery("SELECT COUNT(*) as count FROM employees");
                if (rs.next()) {
                    System.out.println("✓ Tables créées avec succès");
                    System.out.println("✓ Nombre d'employés dans la base: " + rs.getInt("count"));
                }
                stmt.close();
            }
        } catch (SQLException e) {
            System.err.println("✗ Erreur lors du test de connexion: " + e.getMessage());
        }
    }
}
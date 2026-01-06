package com.gestion.employees.dao;

import com.gestion.employees.model.Employee;
import com.gestion.employees.database.DatabaseConnection;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class EmployeeDAO {
    
    // Ajouter un nouvel employé
    public boolean addEmployee(Employee employee) {
        String sql = "INSERT INTO employees (first_name, last_name, email, phone, hire_date, " +
                     "department_id, role_id, employee_code, is_active) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            System.out.println("Ajout d'un employé: " + employee.getFirstName() + " " + employee.getLastName());
            
            pstmt.setString(1, employee.getFirstName());
            pstmt.setString(2, employee.getLastName());
            pstmt.setString(3, employee.getEmail());
            pstmt.setString(4, employee.getPhone());
            pstmt.setDate(5, Date.valueOf(employee.getHireDate()));
            pstmt.setInt(6, employee.getDepartmentId());
            pstmt.setInt(7, employee.getRoleId());
            pstmt.setString(8, employee.getEmployeeCode());
            pstmt.setBoolean(9, employee.isActive());
            
            int rows = pstmt.executeUpdate();
            System.out.println(rows + " ligne(s) ajoutée(s)");
            
            return rows > 0;
            
        } catch (SQLException e) {
            System.err.println("Erreur lors de l'ajout de l'employé: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    
    // Récupérer tous les employés actifs
    public List<Employee> getAllEmployees() {
        List<Employee> employees = new ArrayList<>();
        String sql = "SELECT * FROM employees WHERE is_active = true ORDER BY id";
        
        System.out.println("Récupération de tous les employés actifs...");
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            System.out.println("SQL: " + sql);
            
            while (rs.next()) {
                Employee employee = new Employee();
                employee.setId(rs.getInt("id"));
                employee.setFirstName(rs.getString("first_name"));
                employee.setLastName(rs.getString("last_name"));
                employee.setEmail(rs.getString("email"));
                employee.setPhone(rs.getString("phone"));
                
                Date hireDate = rs.getDate("hire_date");
                if (hireDate != null) {
                    employee.setHireDate(hireDate.toLocalDate());
                } else {
                    employee.setHireDate(LocalDate.now());
                }
                
                employee.setDepartmentId(rs.getInt("department_id"));
                employee.setRoleId(rs.getInt("role_id"));
                employee.setEmployeeCode(rs.getString("employee_code"));
                employee.setActive(rs.getBoolean("is_active"));
                
                System.out.println("Employé chargé: " + employee.getFullName());
                employees.add(employee);
            }
            
            System.out.println(employees.size() + " employé(s) actif(s) chargé(s)");
            
        } catch (SQLException e) {
            System.err.println("Erreur lors de la récupération des employés: " + e.getMessage());
            e.printStackTrace();
        }
        
        return employees;
    }
    
    // Récupérer tous les employés inactifs
    public List<Employee> getInactiveEmployees() {
        List<Employee> employees = new ArrayList<>();
        String sql = "SELECT * FROM employees WHERE is_active = false ORDER BY id";
        
        System.out.println("Récupération de tous les employés inactifs...");
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            System.out.println("SQL: " + sql);
            
            while (rs.next()) {
                Employee employee = new Employee();
                employee.setId(rs.getInt("id"));
                employee.setFirstName(rs.getString("first_name"));
                employee.setLastName(rs.getString("last_name"));
                employee.setEmail(rs.getString("email"));
                employee.setPhone(rs.getString("phone"));
                
                Date hireDate = rs.getDate("hire_date");
                if (hireDate != null) {
                    employee.setHireDate(hireDate.toLocalDate());
                } else {
                    employee.setHireDate(LocalDate.now());
                }
                
                employee.setDepartmentId(rs.getInt("department_id"));
                employee.setRoleId(rs.getInt("role_id"));
                employee.setEmployeeCode(rs.getString("employee_code"));
                employee.setActive(rs.getBoolean("is_active"));
                
                System.out.println("Employé inactif chargé: " + employee.getFullName());
                employees.add(employee);
            }
            
            System.out.println(employees.size() + " employé(s) inactif(s) chargé(s)");
            
        } catch (SQLException e) {
            System.err.println("Erreur lors de la récupération des employés inactifs: " + e.getMessage());
            e.printStackTrace();
        }
        
        return employees;
    }
    
    // Récupérer tous les employés (actifs et inactifs)
    public List<Employee> getAllEmployeesWithStatus() {
        List<Employee> employees = new ArrayList<>();
        String sql = "SELECT * FROM employees ORDER BY is_active DESC, id";
        
        System.out.println("Récupération de tous les employés avec statut...");
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                Employee employee = new Employee();
                employee.setId(rs.getInt("id"));
                employee.setFirstName(rs.getString("first_name"));
                employee.setLastName(rs.getString("last_name"));
                employee.setEmail(rs.getString("email"));
                employee.setPhone(rs.getString("phone"));
                
                Date hireDate = rs.getDate("hire_date");
                if (hireDate != null) {
                    employee.setHireDate(hireDate.toLocalDate());
                }
                
                employee.setDepartmentId(rs.getInt("department_id"));
                employee.setRoleId(rs.getInt("role_id"));
                employee.setEmployeeCode(rs.getString("employee_code"));
                employee.setActive(rs.getBoolean("is_active"));
                
                employees.add(employee);
            }
            
            System.out.println(employees.size() + " employé(s) chargé(s) (actifs et inactifs)");
            
        } catch (SQLException e) {
            System.err.println("Erreur lors de la récupération de tous les employés: " + e.getMessage());
        }
        
        return employees;
    }
    
    // Rechercher des employés (actifs seulement)
    public List<Employee> searchEmployees(String searchTerm) {
        List<Employee> employees = new ArrayList<>();
        String sql = "SELECT e.* FROM employees e " +
                     "LEFT JOIN departments d ON e.department_id = d.id " +
                     "LEFT JOIN roles r ON e.role_id = r.id " +
                     "WHERE e.is_active = true AND " +
                     "(e.first_name LIKE ? OR e.last_name LIKE ? OR e.email LIKE ? " +
                     "OR e.employee_code LIKE ? OR d.name LIKE ? OR r.title LIKE ?) " +
                     "ORDER BY e.id";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            String likeTerm = "%" + searchTerm + "%";
            for (int i = 1; i <= 6; i++) {
                pstmt.setString(i, likeTerm);
            }
            
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                Employee employee = new Employee();
                employee.setId(rs.getInt("id"));
                employee.setFirstName(rs.getString("first_name"));
                employee.setLastName(rs.getString("last_name"));
                employee.setEmail(rs.getString("email"));
                employee.setPhone(rs.getString("phone"));
                
                Date hireDate = rs.getDate("hire_date");
                if (hireDate != null) {
                    employee.setHireDate(hireDate.toLocalDate());
                }
                
                employee.setDepartmentId(rs.getInt("department_id"));
                employee.setRoleId(rs.getInt("role_id"));
                employee.setEmployeeCode(rs.getString("employee_code"));
                employee.setActive(rs.getBoolean("is_active"));
                
                employees.add(employee);
            }
            
            System.out.println("Résultats de recherche: " + employees.size() + " employé(s)");
            
        } catch (SQLException e) {
            System.err.println("Erreur lors de la recherche d'employés: " + e.getMessage());
        }
        
        return employees;
    }
    
    // Supprimer un employé (suppression logique - le rendre inactif)
    public boolean deleteEmployee(int id) {
        String sql = "UPDATE employees SET is_active = false WHERE id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, id);
            int rows = pstmt.executeUpdate();
            
            System.out.println("Employé ID: " + id + " marqué comme inactif");
            
            return rows > 0;
            
        } catch (SQLException e) {
            System.err.println("Erreur lors de la suppression de l'employé: " + e.getMessage());
            return false;
        }
    }
    
    // Activer un employé (restaurer)
    public boolean activateEmployee(int id) {
        String sql = "UPDATE employees SET is_active = true WHERE id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, id);
            int rows = pstmt.executeUpdate();
            
            System.out.println("Employé ID: " + id + " activé");
            
            return rows > 0;
            
        } catch (SQLException e) {
            System.err.println("Erreur lors de l'activation de l'employé: " + e.getMessage());
            return false;
        }
    }
    
    // Mettre à jour un employé
    public boolean updateEmployee(Employee employee) {
        String sql = "UPDATE employees SET first_name = ?, last_name = ?, email = ?, " +
                     "phone = ?, hire_date = ?, department_id = ?, role_id = ?, " +
                     "employee_code = ?, is_active = ? WHERE id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, employee.getFirstName());
            pstmt.setString(2, employee.getLastName());
            pstmt.setString(3, employee.getEmail());
            pstmt.setString(4, employee.getPhone());
            pstmt.setDate(5, Date.valueOf(employee.getHireDate()));
            pstmt.setInt(6, employee.getDepartmentId());
            pstmt.setInt(7, employee.getRoleId());
            pstmt.setString(8, employee.getEmployeeCode());
            pstmt.setBoolean(9, employee.isActive());
            pstmt.setInt(10, employee.getId());
            
            int rows = pstmt.executeUpdate();
            System.out.println("Employé mis à jour: " + employee.getFullName());
            
            return rows > 0;
            
        } catch (SQLException e) {
            System.err.println("Erreur lors de la mise à jour de l'employé: " + e.getMessage());
            return false;
        }
    }
    
    // Compter le nombre d'employés actifs
    public int countActiveEmployees() {
        String sql = "SELECT COUNT(*) FROM employees WHERE is_active = true";
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            if (rs.next()) {
                int count = rs.getInt(1);
                System.out.println("Nombre d'employés actifs: " + count);
                return count;
            }
            
        } catch (SQLException e) {
            System.err.println("Erreur lors du comptage des employés actifs: " + e.getMessage());
        }
        
        return 0;
    }
    
    // Compter le nombre d'employés inactifs
    public int countInactiveEmployees() {
        String sql = "SELECT COUNT(*) FROM employees WHERE is_active = false";
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            if (rs.next()) {
                int count = rs.getInt(1);
                System.out.println("Nombre d'employés inactifs: " + count);
                return count;
            }
            
        } catch (SQLException e) {
            System.err.println("Erreur lors du comptage des employés inactifs: " + e.getMessage());
        }
        
        return 0;
    }
    
    // Compter le nombre total d'employés
    public int countTotalEmployees() {
        String sql = "SELECT COUNT(*) FROM employees";
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            if (rs.next()) {
                int count = rs.getInt(1);
                System.out.println("Nombre total d'employés: " + count);
                return count;
            }
            
        } catch (SQLException e) {
            System.err.println("Erreur lors du comptage total des employés: " + e.getMessage());
        }
        
        return 0;
    }
    
    // Vérifier si le code employé existe
    public boolean employeeCodeExists(String employeeCode) {
        String sql = "SELECT COUNT(*) FROM employees WHERE employee_code = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, employeeCode);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                boolean exists = rs.getInt(1) > 0;
                if (exists) {
                    System.out.println("Code employé existe déjà: " + employeeCode);
                }
                return exists;
            }
            
        } catch (SQLException e) {
            System.err.println("Erreur lors de la vérification du code employé: " + e.getMessage());
        }
        
        return false;
    }
    
    // Récupérer un employé par ID
    public Employee getEmployeeById(int id) {
        String sql = "SELECT * FROM employees WHERE id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, id);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                Employee employee = new Employee();
                employee.setId(rs.getInt("id"));
                employee.setFirstName(rs.getString("first_name"));
                employee.setLastName(rs.getString("last_name"));
                employee.setEmail(rs.getString("email"));
                employee.setPhone(rs.getString("phone"));
                
                Date hireDate = rs.getDate("hire_date");
                if (hireDate != null) {
                    employee.setHireDate(hireDate.toLocalDate());
                }
                
                employee.setDepartmentId(rs.getInt("department_id"));
                employee.setRoleId(rs.getInt("role_id"));
                employee.setEmployeeCode(rs.getString("employee_code"));
                employee.setActive(rs.getBoolean("is_active"));
                
                System.out.println("Employé récupéré: " + employee.getFullName());
                
                return employee;
            }
            
        } catch (SQLException e) {
            System.err.println("Erreur lors de la récupération de l'employé: " + e.getMessage());
        }
        
        return null;
    }
    
    // Obtenir les statistiques des employés
    public String getEmployeeStatistics() {
        int total = countTotalEmployees();
        int active = countActiveEmployees();
        int inactive = countInactiveEmployees();
        
        double activePercentage = total > 0 ? (active * 100.0 / total) : 0;
        double inactivePercentage = total > 0 ? (inactive * 100.0 / total) : 0;
        
        String stats = "=== Statistiques des Employés ===\n" +
                      "Total employés: " + total + "\n" +
                      "Employés actifs: " + active + " (" + String.format("%.1f", activePercentage) + "%)\n" +
                      "Employés inactifs: " + inactive + " (" + String.format("%.1f", inactivePercentage) + "%)\n" +
                      "==============================";
        
        System.out.println(stats);
        return stats;
    }
}
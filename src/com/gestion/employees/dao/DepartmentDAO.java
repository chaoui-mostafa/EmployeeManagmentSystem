package com.gestion.employees.dao;

import com.gestion.employees.model.Department;
import com.gestion.employees.database.DatabaseConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DepartmentDAO {
    
    public List<Department> getAllDepartments() {
        List<Department> departments = new ArrayList<>();
        String sql = "SELECT * FROM departments ORDER BY name";
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                Department department = new Department();
                department.setId(rs.getInt("id"));
                department.setName(rs.getString("name"));
                department.setDescription(rs.getString("description"));
                departments.add(department);
            }
            
        } catch (SQLException e) {
            System.err.println("Erreur lors de la récupération des départements: " + e.getMessage());
        }
        
        return departments;
    }
}
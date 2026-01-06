package com.gestion.employees.gui;

import com.gestion.employees.model.Employee;
import com.gestion.employees.dao.EmployeeDAO;
import com.gestion.employees.dao.DepartmentDAO;
import com.gestion.employees.dao.RoleDAO;
import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;

public class EmployeeForm extends JPanel {
    private MainFrame mainFrame;
    private JTextField firstNameField;
    private JTextField lastNameField;
    private JTextField emailField;
    private JTextField phoneField;
    private JTextField employeeCodeField;
    private JComboBox<String> departmentCombo;
    private JComboBox<String> roleCombo;
    private JSpinner hireDateSpinner;
    private JButton saveButton;
    private JButton cancelButton;
    private JCheckBox activeCheckBox;
    
    private EmployeeDAO employeeDAO;
    private DepartmentDAO departmentDAO;
    private RoleDAO roleDAO;
    
    // Professional colors - matching EmployeeTable
    private final Color PRIMARY_COLOR = new Color(0, 70, 140);       // Very Dark Blue
    private final Color SUCCESS_COLOR = new Color(15, 80, 30);       // Very Dark Green
    private final Color WARNING_COLOR = new Color(160, 100, 0);      // Very Dark Gold
    private final Color DANGER_COLOR = new Color(140, 20, 20);       // Very Dark Red
    private final Color INFO_COLOR = new Color(10, 80, 100);         // Very Dark Teal
    private final Color SECONDARY_COLOR = new Color(50, 60, 70);     // Very Dark Slate
    private final Color BACKGROUND_COLOR = new Color(220, 230, 240); // Light Blue Background
    private final Color TEXT_COLOR = new Color(20, 20, 30);          // Almost Black
    private final Color BUTTON_TEXT_COLOR = new Color(240, 245, 250); // Light Button Text
    private final Color BORDER_COLOR = new Color(160, 175, 190);     // Blue Gray Border
    private final Color FIELD_BG = new Color(240, 245, 250);         // Field Background
    
    private boolean isEditMode = false;
    private int currentEmployeeId = -1;
    
    public EmployeeForm(MainFrame mainFrame) {
        this.mainFrame = mainFrame;
        this.employeeDAO = new EmployeeDAO();
        this.departmentDAO = new DepartmentDAO();
        this.roleDAO = new RoleDAO();
        
        initComponents();
        layoutComponents();
        loadDepartmentsAndRoles();
    }
    
    private void initComponents() {
        firstNameField = createTextField(20);
        lastNameField = createTextField(20);
        emailField = createTextField(20);
        phoneField = createTextField(20);
        employeeCodeField = createTextField(20);
        
        departmentCombo = new JComboBox<>();
        roleCombo = new JComboBox<>();
        activeCheckBox = new JCheckBox("Actif", true);
        activeCheckBox.setForeground(TEXT_COLOR);
        activeCheckBox.setBackground(BACKGROUND_COLOR);
        
        // Style combo boxes
        departmentCombo.setBackground(FIELD_BG);
        departmentCombo.setForeground(TEXT_COLOR);
        roleCombo.setBackground(FIELD_BG);
        roleCombo.setForeground(TEXT_COLOR);
        
        // Configuration du spinner de date avec valeur par défaut
        SpinnerDateModel dateModel = new SpinnerDateModel(new Date(), null, null, java.util.Calendar.DAY_OF_MONTH);
        hireDateSpinner = new JSpinner(dateModel);
        JSpinner.DateEditor dateEditor = new JSpinner.DateEditor(hireDateSpinner, "yyyy-MM-dd");
        hireDateSpinner.setEditor(dateEditor);
        hireDateSpinner.setBackground(FIELD_BG);
        hireDateSpinner.setForeground(TEXT_COLOR);
        
        // Create dark buttons like in EmployeeTable
        saveButton = createDarkButton("Enregistrer", SUCCESS_COLOR);
        cancelButton = createDarkButton("Annuler", DANGER_COLOR);
        
        // Ajout des écouteurs d'événements
        saveButton.addActionListener(e -> saveEmployee());
        cancelButton.addActionListener(e -> {
            System.out.println("Retour au tableau principal");
            mainFrame.showTable();
        });
    }
    
    private JTextField createTextField(int columns) {
        JTextField field = new JTextField(columns);
        field.setFont(new Font("Arial", Font.PLAIN, 13));
        field.setForeground(TEXT_COLOR);
        field.setBackground(FIELD_BG);
        field.setCaretColor(TEXT_COLOR);
        field.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_COLOR, 1),
            BorderFactory.createEmptyBorder(8, 12, 8, 12)
        ));
        return field;
    }
    
    private JButton createDarkButton(String text, Color bgColor) {
        JButton button = new JButton(text);
        button.setFont(new Font("Arial", Font.BOLD, 12));
        button.setBackground(bgColor);
        button.setForeground(BUTTON_TEXT_COLOR);
        button.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(bgColor.darker().darker(), 2),
            BorderFactory.createEmptyBorder(10, 20, 10, 20)  // FIXED: changed createEmptyPadding to createEmptyBorder
        ));
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        // Force opaque to show background color
        button.setOpaque(true);
        button.setContentAreaFilled(true);
        button.setBorderPainted(true);
        
        // Add professional hover effect
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            private Color originalBg = bgColor;
            
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(originalBg.brighter());
                button.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(originalBg.darker().darker().darker(), 2),
                    BorderFactory.createEmptyBorder(10, 20, 10, 20)
                ));
            }
            
            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(originalBg);
                button.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(originalBg.darker().darker(), 2),
                    BorderFactory.createEmptyBorder(10, 20, 10, 20)
                ));
            }
        });
        
        return button;
    }
    
    private void layoutComponents() {
        setLayout(new BorderLayout(10, 10));
        setBackground(BACKGROUND_COLOR);
        
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(BACKGROUND_COLOR);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.weightx = 1.0;
        
        int row = 0;
        
        // Titre
        gbc.gridx = 0; gbc.gridy = row; gbc.gridwidth = 2;
        JLabel titleLabel = new JLabel("Formulaire Employé", JLabel.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 18));
        titleLabel.setForeground(TEXT_COLOR);
        formPanel.add(titleLabel, gbc);
        
        row++;
        // Séparateur
        gbc.gridy = row;
        JSeparator separator = new JSeparator();
        separator.setForeground(BORDER_COLOR);
        formPanel.add(separator, gbc);
        
        row++;
        // Prénom
        gbc.gridwidth = 1;
        gbc.gridx = 0; gbc.gridy = row;
        JLabel firstNameLabel = new JLabel("Prénom:");
        firstNameLabel.setFont(new Font("Arial", Font.BOLD, 13));
        firstNameLabel.setForeground(TEXT_COLOR);
        formPanel.add(firstNameLabel, gbc);
        gbc.gridx = 1;
        formPanel.add(firstNameField, gbc);
        
        row++;
        // Nom
        gbc.gridx = 0; gbc.gridy = row;
        JLabel lastNameLabel = new JLabel("Nom:");
        lastNameLabel.setFont(new Font("Arial", Font.BOLD, 13));
        lastNameLabel.setForeground(TEXT_COLOR);
        formPanel.add(lastNameLabel, gbc);
        gbc.gridx = 1;
        formPanel.add(lastNameField, gbc);
        
        row++;
        // Email
        gbc.gridx = 0; gbc.gridy = row;
        JLabel emailLabel = new JLabel("Email:");
        emailLabel.setFont(new Font("Arial", Font.BOLD, 13));
        emailLabel.setForeground(TEXT_COLOR);
        formPanel.add(emailLabel, gbc);
        gbc.gridx = 1;
        formPanel.add(emailField, gbc);
        
        row++;
        // Téléphone
        gbc.gridx = 0; gbc.gridy = row;
        JLabel phoneLabel = new JLabel("Téléphone:");
        phoneLabel.setFont(new Font("Arial", Font.BOLD, 13));
        phoneLabel.setForeground(TEXT_COLOR);
        formPanel.add(phoneLabel, gbc);
        gbc.gridx = 1;
        formPanel.add(phoneField, gbc);
        
        row++;
        // Code employé
        gbc.gridx = 0; gbc.gridy = row;
        JLabel codeLabel = new JLabel("Code employé:");
        codeLabel.setFont(new Font("Arial", Font.BOLD, 13));
        codeLabel.setForeground(TEXT_COLOR);
        formPanel.add(codeLabel, gbc);
        gbc.gridx = 1;
        formPanel.add(employeeCodeField, gbc);
        
        row++;
        // Département
        gbc.gridx = 0; gbc.gridy = row;
        JLabel deptLabel = new JLabel("Département:");
        deptLabel.setFont(new Font("Arial", Font.BOLD, 13));
        deptLabel.setForeground(TEXT_COLOR);
        formPanel.add(deptLabel, gbc);
        gbc.gridx = 1;
        formPanel.add(departmentCombo, gbc);
        
        row++;
        // Rôle
        gbc.gridx = 0; gbc.gridy = row;
        JLabel roleLabel = new JLabel("Rôle:");
        roleLabel.setFont(new Font("Arial", Font.BOLD, 13));
        roleLabel.setForeground(TEXT_COLOR);
        formPanel.add(roleLabel, gbc);
        gbc.gridx = 1;
        formPanel.add(roleCombo, gbc);
        
        row++;
        // Date d'embauche
        gbc.gridx = 0; gbc.gridy = row;
        JLabel dateLabel = new JLabel("Date d'embauche:");
        dateLabel.setFont(new Font("Arial", Font.BOLD, 13));
        dateLabel.setForeground(TEXT_COLOR);
        formPanel.add(dateLabel, gbc);
        gbc.gridx = 1;
        formPanel.add(hireDateSpinner, gbc);
        
        row++;
        // Statut (actif/inactif)
        gbc.gridx = 0; gbc.gridy = row;
        JLabel statusLabel = new JLabel("Statut:");
        statusLabel.setFont(new Font("Arial", Font.BOLD, 13));
        statusLabel.setForeground(TEXT_COLOR);
        formPanel.add(statusLabel, gbc);
        gbc.gridx = 1;
        activeCheckBox.setFont(new Font("Arial", Font.PLAIN, 12));
        formPanel.add(activeCheckBox, gbc);
        
        // Panneau des boutons
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 20));
        buttonPanel.setBackground(BACKGROUND_COLOR);
        buttonPanel.add(saveButton);
        buttonPanel.add(cancelButton);
        
        add(formPanel, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);
        
        // Bordure autour du formulaire
        setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(BORDER_COLOR, 2),
            "Informations de l'employé",
            TitledBorder.LEFT,
            TitledBorder.TOP,
            new Font("Arial", Font.BOLD, 14),
            TEXT_COLOR
        ));
    }
    
    private void loadDepartmentsAndRoles() {
        System.out.println("Chargement des départements et rôles...");
        
        // Chargement des départements
        departmentDAO.getAllDepartments().forEach(dept -> {
            departmentCombo.addItem(dept.getName());
            System.out.println("Département chargé: " + dept.getName());
        });
        
        // Chargement des rôles
        roleDAO.getAllRoles().forEach(role -> {
            roleCombo.addItem(role.getTitle());
            System.out.println("Rôle chargé: " + role.getTitle());
        });
        
        if (departmentCombo.getItemCount() > 0) {
            departmentCombo.setSelectedIndex(0);
        }
        if (roleCombo.getItemCount() > 0) {
            roleCombo.setSelectedIndex(0);
        }
        
        System.out.println(departmentCombo.getItemCount() + " département(s) et " + 
                         roleCombo.getItemCount() + " rôle(s) chargé(s)");
    }
    
    private void saveEmployee() {
        System.out.println("Enregistrement de l'employé en cours...");
        
        try {
            // Validation des champs requis
            if (firstNameField.getText().trim().isEmpty()) {
                showErrorMessage(
                    "Veuillez saisir le prénom!",
                    "Erreur de validation"
                );
                firstNameField.requestFocus();
                return;
            }
            
            if (lastNameField.getText().trim().isEmpty()) {
                showErrorMessage(
                    "Veuillez saisir le nom!",
                    "Erreur de validation"
                );
                lastNameField.requestFocus();
                return;
            }
            
            if (employeeCodeField.getText().trim().isEmpty()) {
                showErrorMessage(
                    "Veuillez saisir le code employé!",
                    "Erreur de validation"
                );
                employeeCodeField.requestFocus();
                return;
            }
            
            // Validation de l'email
            String email = emailField.getText().trim();
            if (!email.isEmpty() && !email.contains("@")) {
                showErrorMessage(
                    "Email invalide!",
                    "Erreur de validation"
                );
                emailField.requestFocus();
                return;
            }
            
            // Vérification si le code employé existe déjà
            String employeeCode = employeeCodeField.getText().trim();
            if (!isEditMode || 
                (isEditMode && employeeDAO.employeeCodeExists(employeeCode) && 
                 !getEmployeeCodeForCurrentEmployee().equals(employeeCode))) {
                if (employeeDAO.employeeCodeExists(employeeCode)) {
                    showErrorMessage(
                        "Code employé déjà utilisé!",
                        "Erreur de validation"
                    );
                    employeeCodeField.requestFocus();
                    employeeCodeField.selectAll();
                    return;
                }
            }
            
            // Création de l'objet Employee
            Employee employee = new Employee();
            
            if (isEditMode) {
                employee.setId(currentEmployeeId);
            }
            
            employee.setFirstName(firstNameField.getText().trim());
            employee.setLastName(lastNameField.getText().trim());
            employee.setEmail(email);
            employee.setPhone(phoneField.getText().trim());
            employee.setEmployeeCode(employeeCode);
            
            // Obtention de la date du Spinner
            Date date = (Date) hireDateSpinner.getValue();
            LocalDate hireDate = date.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
            employee.setHireDate(hireDate);
            
            // Obtention du département et du rôle sélectionnés
            employee.setDepartmentId(departmentCombo.getSelectedIndex() + 1);
            employee.setRoleId(roleCombo.getSelectedIndex() + 1);
            employee.setActive(activeCheckBox.isSelected());
            
            // Affichage des données de l'employé pour le journal
            printEmployeeData(employee);
            
            // Sauvegarde de l'employé dans la base de données
            boolean success;
            if (isEditMode) {
                success = employeeDAO.updateEmployee(employee);
            } else {
                success = employeeDAO.addEmployee(employee);
            }
            
            if (success) {
                System.out.println("Employé enregistré avec succès dans la base de données!");
                
                showSuccessMessage(employee);
                resetForm();
                mainFrame.showTable();
            } else {
                System.out.println("Échec de l'enregistrement de l'employé!");
                
                showErrorMessage(
                    "Erreur lors de l'enregistrement de l'employé!\n\nLe code employé est peut-être déjà utilisé.",
                    "Erreur d'enregistrement"
                );
            }
            
        } catch (Exception e) {
            System.err.println("Exception lors de l'enregistrement de l'employé: " + e.getMessage());
            e.printStackTrace();
            
            showErrorMessage(
                "Erreur inattendue:\n" + e.getMessage(),
                "Erreur système"
            );
        }
    }
    
    private void resetForm() {
        firstNameField.setText("");
        lastNameField.setText("");
        emailField.setText("");
        phoneField.setText("");
        employeeCodeField.setText("");
        hireDateSpinner.setValue(new Date());
        activeCheckBox.setSelected(true);
        
        if (departmentCombo.getItemCount() > 0) {
            departmentCombo.setSelectedIndex(0);
        }
        if (roleCombo.getItemCount() > 0) {
            roleCombo.setSelectedIndex(0);
        }
        
        isEditMode = false;
        currentEmployeeId = -1;
        saveButton.setText("Enregistrer");
        firstNameField.requestFocus();
    }
    
    // ========== Méthodes d'aide ==========
    
    private void printEmployeeData(Employee employee) {
        System.out.println("=== Données de l'employé ===");
        System.out.println("Nom complet: " + employee.getFullName());
        System.out.println("Email: " + employee.getEmail());
        System.out.println("Téléphone: " + employee.getPhone());
        System.out.println("Code employé: " + employee.getEmployeeCode());
        System.out.println("Département ID: " + employee.getDepartmentId());
        System.out.println("Rôle ID: " + employee.getRoleId());
        System.out.println("Date d'embauche: " + employee.getHireDate());
        System.out.println("Statut: " + (employee.isActive() ? "Actif" : "Inactif"));
        System.out.println("Département: " + departmentCombo.getSelectedItem());
        System.out.println("Rôle: " + roleCombo.getSelectedItem());
        System.out.println("Mode: " + (isEditMode ? "Édition" : "Ajout"));
        System.out.println("============================");
    }
    
    private void showErrorMessage(String message, String title) {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(BACKGROUND_COLOR);
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        JLabel icon = new JLabel();
        icon.setHorizontalAlignment(JLabel.CENTER);
        icon.setPreferredSize(new Dimension(48, 48));
        icon.setText("!");
        icon.setFont(new Font("Arial", Font.BOLD, 36));
        icon.setForeground(DANGER_COLOR);
        
        JTextArea messageArea = new JTextArea(message);
        messageArea.setEditable(false);
        messageArea.setFont(new Font("Arial", Font.PLAIN, 12));
        messageArea.setBackground(BACKGROUND_COLOR);
        messageArea.setForeground(TEXT_COLOR);
        messageArea.setLineWrap(true);
        messageArea.setWrapStyleWord(true);
        
        panel.add(icon, BorderLayout.WEST);
        panel.add(new JScrollPane(messageArea), BorderLayout.CENTER);
        
        JOptionPane.showMessageDialog(this,
            panel,
            title,
            JOptionPane.ERROR_MESSAGE);
    }
    
    private void showSuccessMessage(Employee employee) {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(BACKGROUND_COLOR);
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        JLabel icon = new JLabel();
        icon.setHorizontalAlignment(JLabel.CENTER);
        icon.setPreferredSize(new Dimension(48, 48));
        icon.setText("✓");
        icon.setFont(new Font("Arial", Font.BOLD, 36));
        icon.setForeground(SUCCESS_COLOR);
        
        String message = "Employé enregistré avec succès!\n\n" +
                       "Nom: " + employee.getFullName() + "\n" +
                       "Code employé: " + employee.getEmployeeCode() + "\n" +
                       "Département: " + departmentCombo.getSelectedItem() + "\n" +
                       "Rôle: " + roleCombo.getSelectedItem() + "\n" +
                       "Statut: " + (employee.isActive() ? "Actif" : "Inactif");
        
        JTextArea messageArea = new JTextArea(message);
        messageArea.setEditable(false);
        messageArea.setFont(new Font("Arial", Font.PLAIN, 12));
        messageArea.setBackground(BACKGROUND_COLOR);
        messageArea.setForeground(TEXT_COLOR);
        messageArea.setLineWrap(true);
        messageArea.setWrapStyleWord(true);
        
        panel.add(icon, BorderLayout.WEST);
        panel.add(new JScrollPane(messageArea), BorderLayout.CENTER);
        
        JOptionPane.showMessageDialog(this,
            panel,
            "Succès",
            JOptionPane.PLAIN_MESSAGE);
    }
    
    private String getEmployeeCodeForCurrentEmployee() {
        if (currentEmployeeId > 0) {
            Employee employee = employeeDAO.getEmployeeById(currentEmployeeId);
            if (employee != null) {
                return employee.getEmployeeCode();
            }
        }
        return "";
    }
    
    // ========== Méthodes publiques ==========
    
    public void loadEmployeeForEdit(Employee employee) {
        System.out.println("Chargement des données de l'employé pour modification: " + employee.getFullName());
        
        currentEmployeeId = employee.getId();
        isEditMode = true;
        
        firstNameField.setText(employee.getFirstName());
        lastNameField.setText(employee.getLastName());
        emailField.setText(employee.getEmail());
        phoneField.setText(employee.getPhone());
        employeeCodeField.setText(employee.getEmployeeCode());
        
        // Configuration de la date
        hireDateSpinner.setValue(Date.from(employee.getHireDate().atStartOfDay(ZoneId.systemDefault()).toInstant()));
        
        // Configuration du département et du rôle
        if (employee.getDepartmentId() > 0 && employee.getDepartmentId() <= departmentCombo.getItemCount()) {
            departmentCombo.setSelectedIndex(employee.getDepartmentId() - 1);
        }
        
        if (employee.getRoleId() > 0 && employee.getRoleId() <= roleCombo.getItemCount()) {
            roleCombo.setSelectedIndex(employee.getRoleId() - 1);
        }
        
        // Configuration du statut
        activeCheckBox.setSelected(employee.isActive());
        
        // Changement du texte du bouton de sauvegarde
        saveButton.setText("Mettre à jour");
    }
    
    public void resetForNewEmployee() {
        System.out.println("Réinitialisation du formulaire pour un nouvel employé");
        resetForm();
    }
}
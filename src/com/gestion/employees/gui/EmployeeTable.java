package com.gestion.employees.gui;

import com.gestion.employees.model.Employee;
import com.gestion.employees.dao.EmployeeDAO;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.util.List;

public class EmployeeTable extends JPanel {
    private MainFrame mainFrame;
    private JTable employeeTable;
    private DefaultTableModel tableModel;
    private JTextField searchField;
    private JButton searchButton;
    private JButton addButton;
    private JButton editButton;
    private JButton deleteButton;
    private JButton refreshButton;
    private JButton viewDetailsButton;
    private JButton showActiveButton;
    private JButton showInactiveButton;
    private JButton showAllButton;
    private JButton statisticsButton;
    
    private EmployeeDAO employeeDAO;
    
    // Professional colors - VERY DARK BUTTONS for maximum visibility
    private final Color PRIMARY_COLOR = new Color(0, 70, 140);       // Very Dark Blue
    private final Color SUCCESS_COLOR = new Color(15, 80, 30);       // Very Dark Green
    private final Color WARNING_COLOR = new Color(160, 100, 0);      // Very Dark Gold
    private final Color DANGER_COLOR = new Color(140, 20, 20);       // Very Dark Red
    private final Color INFO_COLOR = new Color(10, 80, 100);         // Very Dark Teal
    private final Color SECONDARY_COLOR = new Color(50, 60, 70);     // Very Dark Slate
    private final Color BACKGROUND_COLOR = new Color(220, 230, 240); // Light Blue Background
    private final Color TABLE_HEADER_BG = new Color(30, 40, 50);     // Dark Navy
    private final Color TABLE_HEADER_FG = new Color(200, 210, 220);  // Light Blue Text
    private final Color TEXT_COLOR = new Color(20, 20, 30);          // Almost Black
    private final Color BUTTON_TEXT_COLOR = new Color(240, 245, 250); // Light Button Text
    private final Color BORDER_COLOR = new Color(160, 175, 190);     // Blue Gray Border
    private final Color TABLE_GRID_COLOR = new Color(180, 190, 200); // Blue Grid
    private final Color SELECTION_COLOR = new Color(160, 190, 220);  // Blue Selection
    private final Color FIELD_BG = new Color(240, 245, 250);         // Field Background
    
    private static final int VIEW_ACTIVE = 0;
    private static final int VIEW_INACTIVE = 1;
    private static final int VIEW_ALL = 2;
    private int currentView = VIEW_ACTIVE;
    
    public EmployeeTable(MainFrame mainFrame) {
        this.mainFrame = mainFrame;
        this.employeeDAO = new EmployeeDAO();
        
        // Set UI properties to prevent system look and feel from overriding
        setCustomUISettings();
        
        initComponents();
        layoutComponents();
        loadEmployeeData();
    }
    
    private void setCustomUISettings() {
        // Force Swing to use our custom colors
        UIManager.put("Button.background", PRIMARY_COLOR);
        UIManager.put("Button.foreground", BUTTON_TEXT_COLOR);
        UIManager.put("Button.border", BorderFactory.createLineBorder(BORDER_COLOR, 1));
        UIManager.put("Button.focus", BORDER_COLOR);
        
        UIManager.put("TextField.background", FIELD_BG);
        UIManager.put("TextField.foreground", TEXT_COLOR);
        UIManager.put("TextField.border", BorderFactory.createLineBorder(BORDER_COLOR, 1));
        
        UIManager.put("Panel.background", BACKGROUND_COLOR);
        UIManager.put("Label.background", BACKGROUND_COLOR);
        UIManager.put("Label.foreground", TEXT_COLOR);
        
        UIManager.put("ScrollPane.background", BACKGROUND_COLOR);
        UIManager.put("Viewport.background", BACKGROUND_COLOR);
    }
    
    private void initComponents() {
        System.out.println("Initialisation du tableau des employés...");
        
        // Configuration du modèle de tableau
        String[] columns = {"ID", "Nom", "Email", "Téléphone", 
                           "Date d'embauche", "Code employé", "Statut"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
            
            @Override
            public Class<?> getColumnClass(int columnIndex) {
                if (columnIndex == 0) return Integer.class;
                return String.class;
            }
        };
        
        employeeTable = new JTable(tableModel) {
            @Override
            protected JTableHeader createDefaultTableHeader() {
                return new JTableHeader(columnModel) {
                    @Override
                    public void paintComponent(Graphics g) {
                        Graphics2D g2 = (Graphics2D) g.create();
                        g2.setColor(TABLE_HEADER_BG);
                        g2.fillRect(0, 0, getWidth(), getHeight());
                        
                        g2.setColor(TABLE_HEADER_FG);
                        g2.setFont(getFont());
                        FontMetrics fm = g2.getFontMetrics();
                        
                        for (int i = 0; i < getColumnModel().getColumnCount(); i++) {
                            TableColumn column = getColumnModel().getColumn(i);
                            Rectangle rect = getHeaderRect(i);
                            String text = column.getHeaderValue().toString();
                            
                            // Draw centered text
                            int textX = rect.x + (rect.width - fm.stringWidth(text)) / 2;
                            int textY = rect.y + ((rect.height - fm.getHeight()) / 2) + fm.getAscent();
                            
                            g2.drawString(text, textX, textY);
                            
                            // Draw separator line
                            g2.setColor(BORDER_COLOR);
                            g2.drawLine(rect.x + rect.width - 1, rect.y, 
                                       rect.x + rect.width - 1, rect.y + rect.height);
                        }
                        g2.dispose();
                    }
                };
            }
        };
        
        employeeTable.setRowHeight(35);
        employeeTable.setFont(new Font("Arial", Font.PLAIN, 12));
        employeeTable.setForeground(TEXT_COLOR);
        employeeTable.setBackground(BACKGROUND_COLOR);
        employeeTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        employeeTable.setGridColor(TABLE_GRID_COLOR);
        employeeTable.setShowGrid(true);
        employeeTable.setIntercellSpacing(new Dimension(1, 1));
        employeeTable.setSelectionBackground(SELECTION_COLOR);
        employeeTable.setSelectionForeground(TEXT_COLOR);
        
        // Styling the table header
        JTableHeader header = employeeTable.getTableHeader();
        header.setFont(new Font("Arial", Font.BOLD, 13));
        header.setBackground(TABLE_HEADER_BG);
        header.setForeground(TABLE_HEADER_FG);
        header.setReorderingAllowed(false);
        header.setBorder(BorderFactory.createLineBorder(BORDER_COLOR, 1));
        
        // Custom cell renderer for all cells
        DefaultTableCellRenderer cellRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                
                // Alternate row colors
                if (!isSelected) {
                    if (row % 2 == 0) {
                        c.setBackground(BACKGROUND_COLOR);
                    } else {
                        c.setBackground(new Color(210, 220, 230)); // Slightly darker blue
                    }
                }
                
                // Status column coloring
                if (column == 6 && value != null) {
                    setHorizontalAlignment(JLabel.CENTER);
                    if (value.toString().equals("ACTIF")) {
                        c.setBackground(new Color(190, 230, 190));  // Light green
                        c.setForeground(new Color(0, 80, 0));      // Dark green text
                    } else if (value.toString().equals("INACTIF")) {
                        c.setBackground(new Color(230, 190, 190));  // Light red
                        c.setForeground(new Color(120, 0, 0));      // Dark red text
                    }
                }
                
                if (isSelected) {
                    c.setBackground(SELECTION_COLOR);
                    c.setForeground(TEXT_COLOR);
                } else {
                    c.setForeground(TEXT_COLOR);
                }
                
                return c;
            }
        };
        
        // Center align ID and Status columns
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        centerRenderer.setForeground(TEXT_COLOR);
        centerRenderer.setBackground(BACKGROUND_COLOR);
        
        // Apply renderers to all columns
        for (int i = 0; i < employeeTable.getColumnCount(); i++) {
            if (i == 0 || i == 6) {
                employeeTable.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
            } else {
                employeeTable.getColumnModel().getColumn(i).setCellRenderer(cellRenderer);
            }
        }
        
        // Permettre le double-clic pour voir les détails
        employeeTable.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                if (evt.getClickCount() == 2) {
                    viewEmployeeDetails();
                }
            }
        });
        
        // Create professional buttons with VERY DARK colors
        searchField = createProfessionalTextField(25);
        searchButton = createDarkVisibleButton("Rechercher", INFO_COLOR);
        addButton = createDarkVisibleButton("Ajouter", SUCCESS_COLOR);
        editButton = createDarkVisibleButton("Modifier", WARNING_COLOR);
        deleteButton = createDarkVisibleButton("Supprimer", DANGER_COLOR);
        refreshButton = createDarkVisibleButton("Actualiser", PRIMARY_COLOR);
        viewDetailsButton = createDarkVisibleButton("Détails", INFO_COLOR);
        showActiveButton = createDarkVisibleButton("Actifs", SUCCESS_COLOR);
        showInactiveButton = createDarkVisibleButton("Inactifs", WARNING_COLOR);
        showAllButton = createDarkVisibleButton("Tous", SECONDARY_COLOR);
        statisticsButton = createDarkVisibleButton("Statistiques", PRIMARY_COLOR);
        
        // Mettre en évidence le bouton de vue actuelle
        updateViewButtons();
        
        // Ajout des écouteurs d'événements
        searchButton.addActionListener(e -> searchEmployees());
        addButton.addActionListener(e -> {
            mainFrame.showForm();
            if (mainFrame.getEmployeeForm() != null) {
                mainFrame.getEmployeeForm().resetForNewEmployee();
            }
        });
        editButton.addActionListener(e -> editEmployee());
        deleteButton.addActionListener(e -> deleteEmployee());
        refreshButton.addActionListener(e -> loadEmployeeData());
        viewDetailsButton.addActionListener(e -> viewEmployeeDetails());
        showActiveButton.addActionListener(e -> showActiveEmployees());
        showInactiveButton.addActionListener(e -> showInactiveEmployees());
        showAllButton.addActionListener(e -> showAllEmployees());
        statisticsButton.addActionListener(e -> showStatistics());
        
        // Permettre la recherche en appuyant sur Entrée
        searchField.addActionListener(e -> searchEmployees());
    }
    
    private JTextField createProfessionalTextField(int columns) {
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
    
    private JButton createDarkVisibleButton(String text, Color bgColor) {
        JButton button = new JButton(text);
        
        // Force custom styling that can't be overridden by system LAF
        button.setFont(new Font("Arial", Font.BOLD, 12));
        button.setBackground(bgColor);
        button.setForeground(BUTTON_TEXT_COLOR);
        button.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(bgColor.darker().darker(), 2),
            BorderFactory.createEmptyBorder(10, 20, 10, 20)
        ));
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        // CRITICAL: Force Java to show our colors
        button.setOpaque(true);
        button.setContentAreaFilled(true);
        button.setBorderPainted(true);
        
        // Add a custom UI delegate to prevent system LAF from overriding
        button.setUI(new javax.swing.plaf.basic.BasicButtonUI() {
            @Override
            public void paint(Graphics g, JComponent c) {
                JButton b = (JButton) c;
                b.setBackground(bgColor);
                b.setForeground(BUTTON_TEXT_COLOR);
                b.setOpaque(true);
                super.paint(g, c);
            }
        });
        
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
        
        // Main control panel
        JPanel mainControlPanel = new JPanel(new BorderLayout(10, 10));
        mainControlPanel.setBackground(BACKGROUND_COLOR);
        mainControlPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        
        // Top panel with search and actions
        JPanel topPanel = new JPanel(new BorderLayout(10, 10));
        topPanel.setBackground(BACKGROUND_COLOR);
        
        // Search panel - Left aligned
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        searchPanel.setBackground(BACKGROUND_COLOR);
        
        JLabel searchLabel = new JLabel("Recherche:");
        searchLabel.setFont(new Font("Arial", Font.BOLD, 13));
        searchLabel.setForeground(TEXT_COLOR);
        searchPanel.add(searchLabel);
        
        searchPanel.add(searchField);
        searchPanel.add(searchButton);
        searchPanel.add(Box.createHorizontalStrut(20));
        searchPanel.add(refreshButton);
        
        // Action buttons panel - Right aligned
        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actionPanel.setBackground(BACKGROUND_COLOR);
        
        // Add some spacing between action buttons
        actionPanel.add(addButton);
        actionPanel.add(Box.createHorizontalStrut(5));
        actionPanel.add(editButton);
        actionPanel.add(Box.createHorizontalStrut(5));
        actionPanel.add(deleteButton);
        actionPanel.add(Box.createHorizontalStrut(5));
        actionPanel.add(viewDetailsButton);
        
        topPanel.add(searchPanel, BorderLayout.WEST);
        topPanel.add(actionPanel, BorderLayout.EAST);
        
        // Filter panel
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        filterPanel.setBackground(BACKGROUND_COLOR);
        filterPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(1, 0, 0, 0, BORDER_COLOR),
            BorderFactory.createEmptyBorder(10, 15, 10, 15)
        ));
        
        JLabel filterLabel = new JLabel("Filtrer par:");
        filterLabel.setFont(new Font("Arial", Font.BOLD, 13));
        filterLabel.setForeground(TEXT_COLOR);
        filterPanel.add(filterLabel);
        filterPanel.add(Box.createHorizontalStrut(10));
        
        filterPanel.add(showActiveButton);
        filterPanel.add(Box.createHorizontalStrut(5));
        filterPanel.add(showInactiveButton);
        filterPanel.add(Box.createHorizontalStrut(5));
        filterPanel.add(showAllButton);
        
        // Add flexible space
        filterPanel.add(Box.createHorizontalGlue());
        
        // Add statistics button
        filterPanel.add(statisticsButton);
        
        // Combine panels
        mainControlPanel.add(topPanel, BorderLayout.NORTH);
        mainControlPanel.add(filterPanel, BorderLayout.CENTER);
        
        // Table panel
        JScrollPane scrollPane = new JScrollPane(employeeTable);
        scrollPane.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createEmptyBorder(0, 15, 15, 15),
            BorderFactory.createLineBorder(BORDER_COLOR, 1)
        ));
        scrollPane.setBackground(BACKGROUND_COLOR);
        scrollPane.getViewport().setBackground(BACKGROUND_COLOR);
        
        // Info panel
        JPanel infoPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        infoPanel.setBackground(BACKGROUND_COLOR);
        infoPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(1, 0, 0, 0, BORDER_COLOR),
            BorderFactory.createEmptyBorder(10, 15, 10, 15)
        ));
        
        JLabel infoLabel = new JLabel("Double-cliquez sur un employé pour voir les détails");
        infoLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        infoLabel.setForeground(TEXT_COLOR);
        infoPanel.add(infoLabel);
        
        // Ajout des composants au panneau principal
        add(mainControlPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(infoPanel, BorderLayout.SOUTH);
    }
    
    public void loadEmployeeData() {
        System.out.println("Chargement des données des employés...");
        
        // Effacer les anciennes données
        tableModel.setRowCount(0);
        
        // Récupérer les nouvelles données
        List<Employee> employees = getEmployeesForCurrentView();
        
        System.out.println(employees.size() + " employé(s) récupéré(s) de la base de données");
        
        // Ajouter les données au tableau
        for (Employee employee : employees) {
            Object[] row = {
                employee.getId(),
                employee.getFirstName() + " " + employee.getLastName(),
                employee.getEmail() != null ? employee.getEmail() : "",
                employee.getPhone() != null ? employee.getPhone() : "",
                employee.getHireDate().toString(),
                employee.getEmployeeCode(),
                employee.isActive() ? "ACTIF" : "INACTIF"
            };
            tableModel.addRow(row);
        }
        
        searchField.setText(""); // Effacer le champ de recherche
        
        // Mettre à jour les boutons de vue
        updateViewButtons();
        
        System.out.println(employees.size() + " employé(s) affiché(s) dans le tableau");
    }
    
    private List<Employee> getEmployeesForCurrentView() {
        switch (currentView) {
            case VIEW_ACTIVE:
                return employeeDAO.getAllEmployees();
            case VIEW_INACTIVE:
                return employeeDAO.getInactiveEmployees();
            case VIEW_ALL:
                return employeeDAO.getAllEmployeesWithStatus();
            default:
                return employeeDAO.getAllEmployees();
        }
    }
    
    private void updateViewButtons() {
        // Reset all buttons to their default state
        showActiveButton.setBackground(SUCCESS_COLOR);
        showActiveButton.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(SUCCESS_COLOR.darker().darker(), 2),
            BorderFactory.createEmptyBorder(10, 20, 10, 20)
        ));
        showActiveButton.setForeground(BUTTON_TEXT_COLOR);
        
        showInactiveButton.setBackground(WARNING_COLOR);
        showInactiveButton.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(WARNING_COLOR.darker().darker(), 2),
            BorderFactory.createEmptyBorder(10, 20, 10, 20)
        ));
        showInactiveButton.setForeground(BUTTON_TEXT_COLOR);
        
        showAllButton.setBackground(SECONDARY_COLOR);
        showAllButton.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(SECONDARY_COLOR.darker().darker(), 2),
            BorderFactory.createEmptyBorder(10, 20, 10, 20)
        ));
        showAllButton.setForeground(BUTTON_TEXT_COLOR);
        
        // Highlight the active button with brighter colors
        switch (currentView) {
            case VIEW_ACTIVE:
                showActiveButton.setBackground(new Color(30, 150, 60)); // Brighter green
                showActiveButton.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(SUCCESS_COLOR.darker().darker().darker(), 3),
                    BorderFactory.createEmptyBorder(10, 20, 10, 20)
                ));
                showActiveButton.setForeground(new Color(255, 255, 220)); // Light yellow
                break;
            case VIEW_INACTIVE:
                showInactiveButton.setBackground(new Color(220, 170, 0)); // Brighter gold
                showInactiveButton.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(WARNING_COLOR.darker().darker().darker(), 3),
                    BorderFactory.createEmptyBorder(10, 20, 10, 20)
                ));
                showInactiveButton.setForeground(new Color(255, 255, 220)); // Light yellow
                break;
            case VIEW_ALL:
                showAllButton.setBackground(new Color(80, 100, 120)); // Brighter slate
                showAllButton.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(SECONDARY_COLOR.darker().darker().darker(), 3),
                    BorderFactory.createEmptyBorder(10, 20, 10, 20)
                ));
                showAllButton.setForeground(new Color(255, 255, 220)); // Light yellow
                break;
        }
    }
    
    private void searchEmployees() {
        String searchTerm = searchField.getText().trim();
        System.out.println("Recherche de: " + searchTerm);
        
        if (searchTerm.isEmpty()) {
            loadEmployeeData();
            return;
        }
        
        // Effacer les anciennes données
        tableModel.setRowCount(0);
        
        // Rechercher les employés
        List<Employee> employees = employeeDAO.searchEmployees(searchTerm);
        
        System.out.println("Résultats de recherche: " + employees.size() + " employé(s)");
        
        // Ajouter les résultats de recherche au tableau
        for (Employee employee : employees) {
            Object[] row = {
                employee.getId(),
                employee.getFirstName() + " " + employee.getLastName(),
                employee.getEmail() != null ? employee.getEmail() : "",
                employee.getPhone() != null ? employee.getPhone() : "",
                employee.getHireDate().toString(),
                employee.getEmployeeCode(),
                employee.isActive() ? "ACTIF" : "INACTIF"
            };
            tableModel.addRow(row);
        }
    }
    
    private void showActiveEmployees() {
        currentView = VIEW_ACTIVE;
        updateViewButtons();
        loadEmployeeData();
        System.out.println("Affichage des employés actifs");
    }
    
    private void showInactiveEmployees() {
        currentView = VIEW_INACTIVE;
        updateViewButtons();
        loadEmployeeData();
        System.out.println("Affichage des employés inactifs");
    }
    
    private void showAllEmployees() {
        currentView = VIEW_ALL;
        updateViewButtons();
        loadEmployeeData();
        System.out.println("Affichage de tous les employés");
    }
    
    private void editEmployee() {
        int selectedRow = employeeTable.getSelectedRow();
        if (selectedRow == -1) {
            showMessage("Veuillez sélectionner un employé à modifier!", "Avertissement", WARNING_COLOR);
            return;
        }
        
        int employeeId = (Integer) tableModel.getValueAt(selectedRow, 0);
        String employeeName = (String) tableModel.getValueAt(selectedRow, 1);
        
        System.out.println("Chargement de l'employé pour modification: " + employeeName);
        
        // Récupérer les données de l'employé de la base de données
        Employee employee = employeeDAO.getEmployeeById(employeeId);
        
        if (employee == null) {
            showMessage("Impossible de trouver l'employé!", "Erreur", DANGER_COLOR);
            return;
        }
        
        // Afficher le formulaire de modification
        mainFrame.showForm();
        if (mainFrame.getEmployeeForm() != null) {
            mainFrame.getEmployeeForm().loadEmployeeForEdit(employee);
        }
    }
    
    private void deleteEmployee() {
        int selectedRow = employeeTable.getSelectedRow();
        if (selectedRow == -1) {
            showMessage("Veuillez sélectionner un employé à supprimer!", "Avertissement", WARNING_COLOR);
            return;
        }
        
        int employeeId = (Integer) tableModel.getValueAt(selectedRow, 0);
        String employeeName = (String) tableModel.getValueAt(selectedRow, 1);
        String employeeCode = (String) tableModel.getValueAt(selectedRow, 5);
        String status = (String) tableModel.getValueAt(selectedRow, 6);
        
        // Vérifier si l'employé est déjà inactif
        boolean isInactive = status.contains("INACTIF");
        
        String message, title;
        boolean isActivation = false;
        
        if (isInactive) {
            // Proposer d'activer l'employé
            message = "<html><div style='font-family: Arial; font-size: 12px; color: #1E8232;'>" +
                     "<h3>Activation de l'employé</h3>" +
                     "<p><b>Nom:</b> " + employeeName + "</p>" +
                     "<p><b>Code:</b> " + employeeCode + "</p>" +
                     "<p>Êtes-vous sûr de vouloir activer cet employé?</p>" +
                     "</div></html>";
            title = "Confirmation d'activation";
            isActivation = true;
        } else {
            // Proposer de désactiver l'employé
            message = "<html><div style='font-family: Arial; font-size: 12px; color: #B42828;'>" +
                     "<h3>Désactivation de l'employé</h3>" +
                     "<p><b>Nom:</b> " + employeeName + "</p>" +
                     "<p><b>Code:</b> " + employeeCode + "</p>" +
                     "<p>Êtes-vous sûr de vouloir désactiver cet employé?</p>" +
                     "<p style='font-size: 11px; color: #666;'><i>(L'employé sera désactivé au lieu d'être supprimé)</i></p>" +
                     "</div></html>";
            title = "Confirmation de désactivation";
        }
        
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(BACKGROUND_COLOR);
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        JLabel iconLabel = new JLabel();
        iconLabel.setHorizontalAlignment(JLabel.CENTER);
        iconLabel.setPreferredSize(new Dimension(64, 64));
        
        if (isActivation) {
            iconLabel.setText("✓");
            iconLabel.setFont(new Font("Arial", Font.BOLD, 48));
            iconLabel.setForeground(SUCCESS_COLOR);
        } else {
            iconLabel.setText("⚠");
            iconLabel.setFont(new Font("Arial", Font.BOLD, 48));
            iconLabel.setForeground(DANGER_COLOR);
        }
        
        JTextArea messageArea = new JTextArea(message.replaceAll("<[^>]*>", ""));
        messageArea.setEditable(false);
        messageArea.setFont(new Font("Arial", Font.PLAIN, 12));
        messageArea.setBackground(BACKGROUND_COLOR);
        messageArea.setForeground(TEXT_COLOR);
        messageArea.setLineWrap(true);
        messageArea.setWrapStyleWord(true);
        
        panel.add(iconLabel, BorderLayout.WEST);
        panel.add(new JScrollPane(messageArea), BorderLayout.CENTER);
        
        int confirm = JOptionPane.showConfirmDialog(this,
            panel,
            title,
            JOptionPane.YES_NO_OPTION,
            JOptionPane.PLAIN_MESSAGE);
        
        if (confirm == JOptionPane.YES_OPTION) {
            if (isActivation) {
                // Activer l'employé
                System.out.println("Activation de l'employé ID: " + employeeId);
                if (employeeDAO.activateEmployee(employeeId)) {
                    showMessage("Employé activé avec succès!", "Succès", SUCCESS_COLOR);
                    loadEmployeeData();
                } else {
                    showMessage("Erreur lors de l'activation de l'employé!", "Erreur", DANGER_COLOR);
                }
            } else {
                // Désactiver l'employé
                System.out.println("Désactivation de l'employé ID: " + employeeId);
                if (employeeDAO.deleteEmployee(employeeId)) {
                    showMessage("Employé désactivé avec succès! Il peut être restauré de la base de données plus tard.", 
                               "Succès", SUCCESS_COLOR);
                    loadEmployeeData();
                } else {
                    showMessage("Erreur lors de la désactivation de l'employé!", "Erreur", DANGER_COLOR);
                }
            }
        }
    }
    
    private void viewEmployeeDetails() {
        int selectedRow = employeeTable.getSelectedRow();
        if (selectedRow == -1) {
            showMessage("Veuillez sélectionner un employé pour voir les détails!", "Avertissement", WARNING_COLOR);
            return;
        }
        
        int employeeId = (Integer) tableModel.getValueAt(selectedRow, 0);
        Employee employee = employeeDAO.getEmployeeById(employeeId);
        
        if (employee == null) {
            showMessage("Impossible de trouver les détails de l'employé!", "Erreur", DANGER_COLOR);
            return;
        }
        
        // Créer la fenêtre des détails de l'employé
        String details = "=== DÉTAILS DE L'EMPLOYÉ ===\n\n" +
                        "ID: " + employee.getId() + "\n" +
                        "Nom complet: " + employee.getFullName() + "\n" +
                        "Email: " + (employee.getEmail() != null ? employee.getEmail() : "Non spécifié") + "\n" +
                        "Téléphone: " + (employee.getPhone() != null ? employee.getPhone() : "Non spécifié") + "\n" +
                        "Code employé: " + employee.getEmployeeCode() + "\n" +
                        "Date d'embauche: " + employee.getHireDate() + "\n" +
                        "ID Département: " + employee.getDepartmentId() + "\n" +
                        "ID Rôle: " + employee.getRoleId() + "\n" +
                        "Statut: " + (employee.isActive() ? "ACTIF" : "INACTIF") + "\n\n" +
                        "=============================";
        
        JTextArea textArea = new JTextArea(details);
        textArea.setEditable(false);
        textArea.setFont(new Font("Arial", Font.PLAIN, 12));
        textArea.setBackground(BACKGROUND_COLOR);
        textArea.setForeground(TEXT_COLOR);
        
        JScrollPane scrollPane = new JScrollPane(textArea);
        scrollPane.setPreferredSize(new Dimension(450, 300));
        scrollPane.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(PRIMARY_COLOR, 2),
                "Détails de l'employé",
                TitledBorder.LEFT,
                TitledBorder.TOP,
                new Font("Arial", Font.BOLD, 13),
                PRIMARY_COLOR
            ),
            BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));
        
        JOptionPane.showMessageDialog(this, scrollPane,
            "Détails de l'employé",
            JOptionPane.PLAIN_MESSAGE);
    }
    
    public void showStatistics() {
        System.out.println("Affichage des statistiques des employés...");
        
        String stats = employeeDAO.getEmployeeStatistics();
        
        JTextArea textArea = new JTextArea(stats);
        textArea.setEditable(false);
        textArea.setFont(new Font("Arial", Font.PLAIN, 12));
        textArea.setBackground(BACKGROUND_COLOR);
        textArea.setForeground(TEXT_COLOR);
        
        JScrollPane scrollPane = new JScrollPane(textArea);
        scrollPane.setPreferredSize(new Dimension(400, 200));
        scrollPane.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(INFO_COLOR, 2),
                "Statistiques des employés",
                TitledBorder.LEFT,
                TitledBorder.TOP,
                new Font("Arial", Font.BOLD, 13),
                INFO_COLOR
            ),
            BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));
        
        JOptionPane.showMessageDialog(this, scrollPane,
            "Statistiques des employés",
            JOptionPane.PLAIN_MESSAGE);
    }
    
    public void refreshTable() {
        System.out.println("Actualisation du tableau des employés...");
        loadEmployeeData();
    }
    
    // ========== Méthodes d'aide pour les messages ==========
    
    private void showMessage(String message, String title, Color color) {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(BACKGROUND_COLOR);
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        JLabel icon = new JLabel();
        icon.setHorizontalAlignment(JLabel.CENTER);
        icon.setPreferredSize(new Dimension(48, 48));
        
        if (title.equals("Erreur")) {
            icon.setText("✗");
            icon.setFont(new Font("Arial", Font.BOLD, 36));
            icon.setForeground(DANGER_COLOR);
        } else if (title.equals("Succès")) {
            icon.setText("✓");
            icon.setFont(new Font("Arial", Font.BOLD, 36));
            icon.setForeground(SUCCESS_COLOR);
        } else {
            icon.setText("⚠");
            icon.setFont(new Font("Arial", Font.BOLD, 36));
            icon.setForeground(WARNING_COLOR);
        }
        
        JTextArea messageArea = new JTextArea(message.replaceAll("<[^>]*>", ""));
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
            title.equals("Erreur") ? JOptionPane.ERROR_MESSAGE : JOptionPane.PLAIN_MESSAGE);
    }
    
    // ========== Méthodes publiques ==========
    
    public Employee getSelectedEmployee() {
        int selectedRow = employeeTable.getSelectedRow();
        if (selectedRow != -1) {
            int employeeId = (Integer) tableModel.getValueAt(selectedRow, 0);
            return employeeDAO.getEmployeeById(employeeId);
        }
        return null;
    }
    
    public void setView(int viewType) {
        if (viewType >= VIEW_ACTIVE && viewType <= VIEW_ALL) {
            currentView = viewType;
            updateViewButtons();
            loadEmployeeData();
        }
    }
}
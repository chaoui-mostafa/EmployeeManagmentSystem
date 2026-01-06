package com.gestion.employees.gui;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;

public class MainFrame extends JFrame {
    private CardLayout cardLayout;
    private JPanel mainPanel;
    private EmployeeForm employeeForm;
    private EmployeeTable employeeTable;
    
    // Colors for modern design - DARK COLORS for buttons (MADE STATIC)
    private static final Color PRIMARY_COLOR = new Color(0, 70, 140);       // Very Dark Blue
    private static final Color SUCCESS_COLOR = new Color(15, 80, 30);       // Very Dark Green
    private static final Color WARNING_COLOR = new Color(160, 100, 0);      // Very Dark Gold
    private static final Color DANGER_COLOR = new Color(140, 20, 20);       // Very Dark Red
    private static final Color INFO_COLOR = new Color(10, 80, 100);         // Very Dark Teal
    private static final Color SECONDARY_COLOR = new Color(50, 60, 70);     // Very Dark Slate
    private static final Color BACKGROUND_COLOR = new Color(220, 230, 240); // Light Blue Background
    private static final Color DARK_BG = new Color(40, 45, 50);             // Dark Menu Background
    private static final Color TEXT_COLOR = new Color(20, 20, 30);          // Dark Text
    private static final Color MENU_TEXT_COLOR = new Color(220, 230, 240);  // Light Text for Dark Menus
    
    public MainFrame() {
        setTitle("Système de Gestion des Employés - Fès Programmation Objet Java - MORAD BEN KAAB");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1100, 750);
        setLocationRelativeTo(null);
        
        System.out.println("Initialisation de la fenêtre principale...");
        
        // Configuration du layout
        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);
        mainPanel.setBackground(BACKGROUND_COLOR);
        
        // Création des composants
        System.out.println("Création des composants de l'interface...");
        employeeForm = new EmployeeForm(this);
        employeeTable = new EmployeeTable(this);
        
        // Ajout des composants au panneau principal
        mainPanel.add(employeeTable, "table");
        mainPanel.add(employeeForm, "form");
        
        // Création de la barre de menus avec dark colors
        createDarkMenuBar();
        
        // Ajout des composants au cadre
        add(mainPanel, BorderLayout.CENTER);
        
        // Afficher le tableau en premier
        cardLayout.show(mainPanel, "table");
        
        System.out.println("Fenêtre principale initialisée avec succès!");
    }
    
    private void createDarkMenuBar() {
        JMenuBar menuBar = new JMenuBar();
        menuBar.setBackground(DARK_BG);
        menuBar.setBorder(BorderFactory.createEmptyBorder(2, 0, 2, 0));
        
        // Menu Fichier
        JMenu fileMenu = createDarkMenu("Fichier");
        
        // Sous-menu Statistiques
        JMenuItem statsItem = createDarkMenuItem("Statistiques", INFO_COLOR);
        statsItem.addActionListener(e -> showStatistics());
        fileMenu.add(statsItem);
        
        fileMenu.addSeparator();
        
        // Quitter
        JMenuItem exitItem = createDarkMenuItem("Quitter", DANGER_COLOR);
        exitItem.addActionListener(e -> {
            System.out.println("Fermeture de l'application...");
            System.exit(0);
        });
        fileMenu.add(exitItem);
        
        // Menu Employés
        JMenu employeeMenu = createDarkMenu("Employés");
        
        // Afficher les employés actifs
        JMenuItem viewActiveItem = createDarkMenuItem("Voir les employés actifs", SUCCESS_COLOR);
        viewActiveItem.addActionListener(e -> {
            employeeTable.setView(0); // VIEW_ACTIVE
            showTable();
        });
        
        // Afficher les employés inactifs
        JMenuItem viewInactiveItem = createDarkMenuItem("Voir les employés inactifs", WARNING_COLOR);
        viewInactiveItem.addActionListener(e -> {
            employeeTable.setView(1); // VIEW_INACTIVE
            showTable();
        });
        
        // Afficher tous les employés
        JMenuItem viewAllItem = createDarkMenuItem("Voir tous les employés", INFO_COLOR);
        viewAllItem.addActionListener(e -> {
            employeeTable.setView(2); // VIEW_ALL
            showTable();
        });
        
        // Ajouter un employé
        JMenuItem addEmployeeItem = createDarkMenuItem("Ajouter un employé", PRIMARY_COLOR);
        addEmployeeItem.addActionListener(e -> showForm());
        
        employeeMenu.add(viewActiveItem);
        employeeMenu.add(viewInactiveItem);
        employeeMenu.add(viewAllItem);
        employeeMenu.addSeparator();
        employeeMenu.add(addEmployeeItem);
        
        // Menu Aide
        JMenu helpMenu = createDarkMenu("Aide");
        
        // Guide d'utilisation
        JMenuItem helpItem = createDarkMenuItem("Guide d'utilisation", INFO_COLOR);
        helpItem.addActionListener(e -> showHelp());
        
        // À propos
        JMenuItem aboutItem = createDarkMenuItem("À propos", PRIMARY_COLOR);
        aboutItem.addActionListener(e -> showAboutDialog());
        
        helpMenu.add(helpItem);
        helpMenu.addSeparator();
        helpMenu.add(aboutItem);
        
        // Ajouter les menus à la barre de menus
        menuBar.add(fileMenu);
        menuBar.add(employeeMenu);
        menuBar.add(helpMenu);
        
        // Ajouter un espace flexible à droite
        menuBar.add(Box.createHorizontalGlue());
        
        // Ajouter un label pour le titre de l'application
        JLabel titleLabel = new JLabel("Gestion des Employés");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 14));
        titleLabel.setForeground(MENU_TEXT_COLOR);
        titleLabel.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 20));
        menuBar.add(titleLabel);
        
        setJMenuBar(menuBar);
    }
    
    private JMenu createDarkMenu(String text) {
        JMenu menu = new JMenu(text);
        menu.setFont(new Font("Arial", Font.BOLD, 12));
        menu.setForeground(MENU_TEXT_COLOR);
        menu.setBackground(DARK_BG);
        menu.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        menu.setOpaque(true);
        return menu;
    }
    
    private JMenuItem createDarkMenuItem(String text, Color bgColor) {
        JMenuItem menuItem = new JMenuItem(text);
        menuItem.setFont(new Font("Arial", Font.PLAIN, 12));
        menuItem.setBackground(bgColor);
        menuItem.setForeground(MENU_TEXT_COLOR);
        menuItem.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));
        menuItem.setOpaque(true);
        
        // Add hover effect
        menuItem.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                menuItem.setBackground(bgColor.brighter());
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                menuItem.setBackground(bgColor);
            }
        });
        
        return menuItem;
    }
    
    private void showStatistics() {
        System.out.println("Affichage des statistiques...");
        employeeTable.showStatistics();
    }
    
    private void showHelp() {
        String helpText = "=== GUIDE D'UTILISATION ===\n\n" +
                         "1. GESTION DES EMPLOYÉS\n" +
                         "   • Voir les employés actifs\n" +
                         "   • Voir les employés inactifs\n" +
                         "   • Voir tous les employés\n" +
                         "   • Ajouter un nouvel employé\n\n" +
                         "2. ACTIONS DISPONIBLES\n" +
                         "   • Modifier: Double-clic ou bouton Modifier\n" +
                         "   • Supprimer: Désactive l'employé\n" +
                         "   • Détails: Affiche les détails complets\n\n" +
                         "3. RECHERCHE\n" +
                         "   • Utilisez le champ de recherche en haut\n" +
                         "   • Recherche par nom, email, code, etc.\n\n" +
                         "4. NAVIGATION\n" +
                         "   • Tableau → Formulaire: Ajouter/Modifier\n" +
                         "   • Formulaire → Tableau: Annuler/Enregistrer\n\n" +
                         "=== BONNE UTILISATION ===";
        
        JTextArea textArea = new JTextArea(helpText);
        textArea.setEditable(false);
        textArea.setFont(new Font("Arial", Font.PLAIN, 13));
        textArea.setBackground(BACKGROUND_COLOR);
        textArea.setForeground(TEXT_COLOR);
        
        JScrollPane scrollPane = new JScrollPane(textArea);
        scrollPane.setPreferredSize(new Dimension(500, 400));
        scrollPane.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(PRIMARY_COLOR, 2),
                "Aide & Support",
                TitledBorder.LEFT,
                TitledBorder.TOP,
                new Font("Arial", Font.BOLD, 14),
                PRIMARY_COLOR
            ),
            BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));
        
        JOptionPane.showMessageDialog(this, scrollPane,
            "Guide d'utilisation",
            JOptionPane.PLAIN_MESSAGE);
    }
    
    private void showAboutDialog() {
        JPanel aboutPanel = new JPanel(new BorderLayout(10, 10));
        aboutPanel.setBackground(BACKGROUND_COLOR);
        aboutPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        JLabel titleLabel = new JLabel("Système de Gestion des Employés", JLabel.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 16));
        titleLabel.setForeground(PRIMARY_COLOR);
        
        JTextArea infoArea = new JTextArea(
            "Projet de Programmation Orientée Objet - Java\n" +
            "Réalisé par: MORAD BEN KAAB\n" +
            "Fès - Maroc\n" +
            "Version 2.0\n\n" +
            "Ce système permet la gestion complète des employés:\n" +
            "- Ajout, modification et désactivation d'employés\n" +
            "- Recherche et filtrage avancé\n" +
            "- Statistiques détaillées\n" +
            "- Interface professionnelle"
        );
        infoArea.setEditable(false);
        infoArea.setFont(new Font("Arial", Font.PLAIN, 13));
        infoArea.setBackground(BACKGROUND_COLOR);
        infoArea.setForeground(TEXT_COLOR);
        infoArea.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        aboutPanel.add(titleLabel, BorderLayout.NORTH);
        aboutPanel.add(infoArea, BorderLayout.CENTER);
        
        JOptionPane.showMessageDialog(this, aboutPanel,
            "À propos",
            JOptionPane.PLAIN_MESSAGE);
    }
    
    public void showForm() {
        System.out.println("Passage au formulaire d'ajout d'employé");
        cardLayout.show(mainPanel, "form");
    }
    
    public void showTable() {
        System.out.println("Passage au tableau des employés");
        employeeTable.refreshTable();
        cardLayout.show(mainPanel, "table");
    }
    
    public EmployeeForm getEmployeeForm() {
        return employeeForm;
    }
    
    public EmployeeTable getEmployeeTable() {
        return employeeTable;
    }
    
    public static void main(String[] args) {
        System.out.println("Démarrage de l'application...");
        
        SwingUtilities.invokeLater(() -> {
            MainFrame frame = new MainFrame();
            frame.setVisible(true);
            System.out.println("Fenêtre visible maintenant!");
            
            // Afficher un message de bienvenue
            SwingUtilities.invokeLater(() -> {
                JPanel welcomePanel = new JPanel(new BorderLayout(10, 10));
                welcomePanel.setBackground(BACKGROUND_COLOR);
                welcomePanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
                
                JLabel titleLabel = new JLabel("Bienvenue dans le Système de Gestion des Employés", JLabel.CENTER);
                titleLabel.setFont(new Font("Arial", Font.BOLD, 16));
                titleLabel.setForeground(PRIMARY_COLOR);
                
                JTextArea featuresArea = new JTextArea(
                    "Fonctionnalités disponibles:\n\n" +
                    "• Gestion complète des employés\n" +
                    "• Affichage par statut (actif/inactif)\n" +
                    "• Recherche avancée\n" +
                    "• Statistiques détaillées\n" +
                    "• Interface professionnelle\n\n" +
                    "Utilisez le menu 'Employés' pour commencer."
                );
                featuresArea.setEditable(false);
                featuresArea.setFont(new Font("Arial", Font.PLAIN, 13));
                featuresArea.setBackground(BACKGROUND_COLOR);
                featuresArea.setForeground(TEXT_COLOR);
                featuresArea.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
                
                welcomePanel.add(titleLabel, BorderLayout.NORTH);
                welcomePanel.add(featuresArea, BorderLayout.CENTER);
                
                JOptionPane.showMessageDialog(frame, welcomePanel,
                    "Bienvenue",
                    JOptionPane.PLAIN_MESSAGE);
            });
        });
    }
}
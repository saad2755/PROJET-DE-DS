package ui;

import client.ReservationClient;
import db.DatabaseExporter;
import model.Utilisateur;

import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.awt.geom.Ellipse2D;
import java.awt.geom.RoundRectangle2D;
import java.io.File;

/**
 * Fenêtre principale au design Sidebar + Workspace moderne regroupant le Tableau de bord,
 * la Gestion des réservations et l'Administration des salles.
 */
public class MainFrame extends JFrame {
    private static final String CARD_DASHBOARD = "DASHBOARD";
    private static final String CARD_RESERVATIONS = "RESERVATIONS";
    private static final String CARD_ADMIN_SALLES = "ADMIN_SALLES";

    private final ReservationClient client;
    private final Utilisateur currentUser;

    private final DashboardPanel dashboardPanel;
    private final ReservationPanel reservationPanel;
    private final AdminSallePanel adminSallePanel;

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel cardsContainer = new JPanel(cardLayout);

    private final UiTheme.SidebarButton navDashboard = UiTheme.createSidebarButton("Tableau de bord", UiTheme.NavIcon.DASHBOARD);
    private final UiTheme.SidebarButton navReservations = UiTheme.createSidebarButton("Réservations", UiTheme.NavIcon.RESERVATIONS);
    private final UiTheme.SidebarButton navAdminSalles = UiTheme.createSidebarButton("Salles & Capacités", UiTheme.NavIcon.ROOMS);

    private final JLabel pageTitleLabel = new JLabel("Tableau de bord");
    private final JLabel pageSubtitleLabel = new JLabel("Vue d'ensemble des salles et des statistiques en temps réel");
    private final JLabel connectionBadge = new JLabel("● Connecté");
    private String activeCard = CARD_DASHBOARD;
    private boolean handlingDisconnect = false;

    public MainFrame(ReservationClient client, Utilisateur currentUser) {
        this.client = client;
        this.currentUser = currentUser;

        setTitle("RoomFlow — Gestion des Réservations | " + currentUser.getNom() + " [" + currentUser.getRole() + "]");
        setIconImage(UiTheme.createAppIconImage(64));
        setSize(1180, 760);
        setMinimumSize(new Dimension(980, 660));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        this.dashboardPanel = new DashboardPanel(client, this);
        this.reservationPanel = new ReservationPanel(client, currentUser, this);
        this.adminSallePanel = new AdminSallePanel(client, currentUser, this);

        initUi();
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                disconnectQuietly();
            }
        });

        switchCard(CARD_DASHBOARD);
        refreshAllTabs();
    }

    private void initUi() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UiTheme.BG);

        // Barre latérale sombre
        root.add(buildSidebar(), BorderLayout.WEST);

        // Zone de travail droite
        JPanel workspace = new JPanel(new BorderLayout());
        workspace.setBackground(UiTheme.BG);
        workspace.add(buildTopHeader(), BorderLayout.NORTH);

        cardsContainer.setBackground(UiTheme.BG);
        cardsContainer.add(dashboardPanel, CARD_DASHBOARD);
        cardsContainer.add(reservationPanel, CARD_RESERVATIONS);
        cardsContainer.add(adminSallePanel, CARD_ADMIN_SALLES);
        workspace.add(cardsContainer, BorderLayout.CENTER);

        workspace.add(buildBottomFooter(), BorderLayout.SOUTH);
        root.add(workspace, BorderLayout.CENTER);

        setContentPane(root);
    }

    private JPanel buildSidebar() {
        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setPreferredSize(new Dimension(246, 760));
        sidebar.setBackground(UiTheme.SIDEBAR_BG);
        sidebar.setBorder(BorderFactory.createEmptyBorder(18, 14, 16, 14));

        // Logo + Nom App
        JPanel brandBox = new JPanel(new BorderLayout(10, 0));
        brandBox.setOpaque(false);
        brandBox.setBorder(BorderFactory.createEmptyBorder(2, 6, 18, 6));

        JLabel logo = new JLabel(new ImageIcon(UiTheme.createAppIconImage(36)));
        JPanel brandText = new JPanel(new GridLayout(2, 1));
        brandText.setOpaque(false);
        JLabel appName = new JLabel("RoomFlow");
        appName.setFont(new Font("Segoe UI", Font.BOLD, 17));
        appName.setForeground(Color.WHITE);
        JLabel appTag = new JLabel("Gestion des salles");
        appTag.setFont(UiTheme.SMALL_FONT);
        appTag.setForeground(UiTheme.PRIMARY_LIGHT);
        brandText.add(appName);
        brandText.add(appTag);

        brandBox.add(logo, BorderLayout.WEST);
        brandBox.add(brandText, BorderLayout.CENTER);
        sidebar.add(brandBox, BorderLayout.NORTH);

        // Menu principal + Outils
        JPanel centerMenu = new JPanel();
        centerMenu.setOpaque(false);
        centerMenu.setLayout(new BoxLayout(centerMenu, BoxLayout.Y_AXIS));

        JLabel navLabel = createSidebarSectionLabel("NAVIGATION");
        centerMenu.add(navLabel);
        centerMenu.add(Box.createVerticalStrut(6));

        navDashboard.addActionListener(e -> switchCard(CARD_DASHBOARD));
        navReservations.addActionListener(e -> switchCard(CARD_RESERVATIONS));
        navAdminSalles.addActionListener(e -> switchCard(CARD_ADMIN_SALLES));

        centerMenu.add(navDashboard);
        centerMenu.add(Box.createVerticalStrut(4));
        centerMenu.add(navReservations);
        centerMenu.add(Box.createVerticalStrut(4));
        centerMenu.add(navAdminSalles);

        centerMenu.add(Box.createVerticalStrut(22));
        centerMenu.add(createSidebarSectionLabel("OUTILS & SESSION"));
        centerMenu.add(Box.createVerticalStrut(8));

        JButton newClientBtn = UiTheme.createStyledButton("+ Nouveau client", UiTheme.SIDEBAR_SURFACE);
        newClientBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        newClientBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        newClientBtn.addActionListener(e -> SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true)));

        JButton exportSqlBtn = UiTheme.createStyledButton("Exporter SQL DB", UiTheme.PRIMARY_DARK);
        exportSqlBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        exportSqlBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        exportSqlBtn.addActionListener(e -> exportSqlDatabase());

        JButton logoutBtn = UiTheme.createStyledButton("Déconnexion", new Color(185, 28, 28));
        logoutBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        logoutBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        logoutBtn.addActionListener(e -> logoutAndReturn());

        centerMenu.add(newClientBtn);
        centerMenu.add(Box.createVerticalStrut(8));
        centerMenu.add(exportSqlBtn);
        centerMenu.add(Box.createVerticalStrut(8));
        centerMenu.add(logoutBtn);
        centerMenu.add(Box.createVerticalGlue());

        sidebar.add(centerMenu, BorderLayout.CENTER);

        // Carte utilisateur connecté
        JPanel userCard = new JPanel(new BorderLayout(10, 0)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(UiTheme.SIDEBAR_SURFACE);
                g2.fill(new RoundRectangle2D.Double(0, 0, getWidth() - 1, getHeight() - 1, 12, 12));
                g2.dispose();
                super.paintComponent(g);
            }
        };
        userCard.setOpaque(false);
        userCard.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JComponent avatar = createAvatarCircle(getInitials(currentUser.getNom()));
        JPanel userText = new JPanel();
        userText.setOpaque(false);
        userText.setLayout(new BoxLayout(userText, BoxLayout.Y_AXIS));

        JLabel nameLbl = new JLabel(currentUser.getNom());
        nameLbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
        nameLbl.setForeground(Color.WHITE);

        JLabel emailLbl = new JLabel(currentUser.getEmail());
        emailLbl.setFont(UiTheme.SMALL_FONT);
        emailLbl.setForeground(UiTheme.SIDEBAR_MUTED);

        JLabel roleLbl = new JLabel(currentUser.getRole());
        roleLbl.setFont(new Font("Segoe UI", Font.BOLD, 10));
        roleLbl.setForeground(currentUser.isAdmin() ? new Color(253, 224, 71) : UiTheme.PRIMARY_LIGHT);
        roleLbl.setBorder(BorderFactory.createEmptyBorder(2, 0, 0, 0));

        userText.add(nameLbl);
        userText.add(emailLbl);
        userText.add(roleLbl);

        userCard.add(avatar, BorderLayout.WEST);
        userCard.add(userText, BorderLayout.CENTER);

        sidebar.add(userCard, BorderLayout.SOUTH);
        return sidebar;
    }

    private JPanel buildTopHeader() {
        JPanel topBar = new JPanel(new BorderLayout(12, 0));
        topBar.setBackground(Color.WHITE);
        topBar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, UiTheme.CARD_BORDER),
                BorderFactory.createEmptyBorder(14, 22, 14, 22)
        ));

        JPanel titleStack = new JPanel(new GridLayout(2, 1, 0, 2));
        titleStack.setOpaque(false);
        pageTitleLabel.setFont(UiTheme.TITLE_FONT);
        pageTitleLabel.setForeground(UiTheme.TEXT_PRIMARY);
        pageSubtitleLabel.setFont(UiTheme.SMALL_FONT);
        pageSubtitleLabel.setForeground(UiTheme.TEXT_MUTED);
        pageSubtitleLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 12));
        titleStack.add(pageTitleLabel);
        titleStack.add(pageSubtitleLabel);

        JPanel rightActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        rightActions.setOpaque(false);

        JPanel statusPill = new UiTheme.RoundedPanel(new FlowLayout(FlowLayout.CENTER, 8, 4), 20);
        statusPill.setBackground(UiTheme.SUCCESS_BG);
        ((UiTheme.RoundedPanel) statusPill).setBorderColor(new Color(187, 247, 208));
        connectionBadge.setForeground(UiTheme.SUCCESS_FG);
        connectionBadge.setFont(UiTheme.BADGE_FONT);
        statusPill.add(connectionBadge);

        JButton syncBtn = UiTheme.createOutlineButton("Actualiser", UiTheme.PRIMARY_DARK);
        syncBtn.addActionListener(e -> refreshActiveTab());

        rightActions.add(statusPill);
        rightActions.add(syncBtn);

        topBar.add(titleStack, BorderLayout.WEST);
        topBar.add(rightActions, BorderLayout.EAST);
        return topBar;
    }

    private JPanel buildBottomFooter() {
        JPanel footer = new JPanel(new BorderLayout());
        footer.setBackground(new Color(248, 250, 252));
        footer.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, UiTheme.CARD_BORDER),
                BorderFactory.createEmptyBorder(7, 22, 7, 22)
        ));

        JLabel leftInfo = new JLabel("Serveur TCP (" + client.getHost() + ":" + client.getPort() + ") • Base SQLite JDBC");
        leftInfo.setFont(UiTheme.SMALL_FONT);
        leftInfo.setForeground(UiTheme.TEXT_MUTED);

        JLabel credits = new JLabel("Projet Java Avancé — Réalisé par Saad Eddine Hossainy & Mouad Elkarari");
        credits.setFont(new Font("Segoe UI", Font.BOLD, 11));
        credits.setForeground(UiTheme.PRIMARY_DARK);

        footer.add(leftInfo, BorderLayout.WEST);
        footer.add(credits, BorderLayout.EAST);
        return footer;
    }

    private JLabel createSidebarSectionLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("Segoe UI", Font.BOLD, 10));
        l.setForeground(new Color(100, 116, 139));
        l.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 0));
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        return l;
    }

    private JComponent createAvatarCircle(String initials) {
        JPanel circle = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setPaint(new GradientPaint(0, 0, UiTheme.PRIMARY_LIGHT, getWidth(), getHeight(), UiTheme.PRIMARY_DARK));
                g2.fill(new Ellipse2D.Double(0, 0, getWidth() - 1, getHeight() - 1));
                g2.setColor(Color.WHITE);
                g2.setFont(new Font("Segoe UI", Font.BOLD, 13));
                FontMetrics fm = g2.getFontMetrics();
                int x = (getWidth() - fm.stringWidth(initials)) / 2;
                int y = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
                g2.drawString(initials, x, y);
                g2.dispose();
            }
        };
        circle.setOpaque(false);
        circle.setPreferredSize(new Dimension(38, 38));
        return circle;
    }

    private static String getInitials(String name) {
        if (name == null || name.isBlank()) {
            return "U";
        }
        String[] parts = name.trim().split("\\s+");
        if (parts.length == 1) {
            return parts[0].substring(0, Math.min(2, parts[0].length())).toUpperCase();
        }
        return ("" + parts[0].charAt(0) + parts[1].charAt(0)).toUpperCase();
    }

    private void switchCard(String card) {
        this.activeCard = card;
        cardLayout.show(cardsContainer, card);

        navDashboard.setActive(CARD_DASHBOARD.equals(card));
        navReservations.setActive(CARD_RESERVATIONS.equals(card));
        navAdminSalles.setActive(CARD_ADMIN_SALLES.equals(card));

        if (CARD_DASHBOARD.equals(card)) {
            pageTitleLabel.setText("Tableau de bord");
            pageSubtitleLabel.setText("Statistiques globales et taux d'occupation des salles");
            dashboardPanel.loadStatsAsync();
        } else if (CARD_RESERVATIONS.equals(card)) {
            pageTitleLabel.setText("Gestion des réservations");
            pageSubtitleLabel.setText("Planifier, rechercher, modifier et exporter les créneaux");
            reservationPanel.refreshDataAsync();
        } else if (CARD_ADMIN_SALLES.equals(card)) {
            pageTitleLabel.setText("Administration des salles");
            pageSubtitleLabel.setText("Configuration du parc de salles et gestion des disponibilités");
            adminSallePanel.refreshSallesAsync();
        }
    }

    private void refreshActiveTab() {
        if (CARD_DASHBOARD.equals(activeCard)) {
            dashboardPanel.loadStatsAsync();
        } else if (CARD_RESERVATIONS.equals(activeCard)) {
            reservationPanel.refreshDataAsync();
        } else {
            adminSallePanel.refreshSallesAsync();
        }
    }

    public void refreshDashboard() {
        dashboardPanel.loadStatsAsync();
    }

    public void refreshAllTabs() {
        dashboardPanel.loadStatsAsync();
        reservationPanel.refreshDataAsync();
        adminSallePanel.refreshSallesAsync();
    }

    private void exportSqlDatabase() {
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new File("database/ReservationDB.sql"));
        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            File target = chooser.getSelectedFile();
            SwingWorker<Void, Void> worker = new SwingWorker<>() {
                @Override
                protected Void doInBackground() throws Exception {
                    DatabaseExporter.exportToSql(target);
                    return null;
                }

                @Override
                protected void done() {
                    try {
                        get();
                        JOptionPane.showMessageDialog(MainFrame.this,
                                "Base de données exportée en SQL :\n" + target.getAbsolutePath(),
                                "Export SQL", JOptionPane.INFORMATION_MESSAGE);
                    } catch (Exception ex) {
                        JOptionPane.showMessageDialog(MainFrame.this,
                                "Erreur export SQL : " + ex.getMessage(),
                                "Erreur", JOptionPane.ERROR_MESSAGE);
                    }
                }
            };
            worker.execute();
        }
    }

    private void logoutAndReturn() {
        disconnectQuietly();
        dispose();
        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }

    private void disconnectQuietly() {
        new Thread(() -> {
            try {
                if (client.isConnected()) {
                    client.logout();
                }
            } catch (Exception ignored) {
                client.closeQuietly();
            }
        }).start();
    }

    /**
     * Gère proprement la perte de connexion avec le serveur depuis l'interface graphique.
     */
    public synchronized void handleNetworkException(Exception ex) {
        if (handlingDisconnect) {
            return;
        }
        handlingDisconnect = true;
        connectionBadge.setText("● Déconnecté");
        connectionBadge.setForeground(UiTheme.DANGER_FG);

        String details = ex.getCause() != null ? ex.getCause().getMessage() : ex.getMessage();
        int choice = JOptionPane.showOptionDialog(
                this,
                "Perte de connexion avec le serveur !\nDétail : " + details
                        + "\n\nVoulez-vous tenter une reconnexion ?",
                "Connexion perdue",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.ERROR_MESSAGE,
                null,
                new Object[]{"Reconnecter", "Retour à l'authentification"},
                "Reconnecter"
        );

        if (choice == JOptionPane.YES_OPTION) {
            SwingWorker<Boolean, Void> reconnectWorker = new SwingWorker<>() {
                @Override
                protected Boolean doInBackground() throws Exception {
                    client.connect();
                    return client.login(currentUser.getEmail(), currentUser.getMotDePasse()).isSuccess();
                }

                @Override
                protected void done() {
                    handlingDisconnect = false;
                    try {
                        if (get()) {
                            connectionBadge.setText("● Connecté");
                            connectionBadge.setForeground(UiTheme.SUCCESS_FG);
                            refreshAllTabs();
                        } else {
                            logoutAndReturn();
                        }
                    } catch (Exception e) {
                        JOptionPane.showMessageDialog(MainFrame.this,
                                "Reconnexion impossible : " + e.getMessage(),
                                "Serveur inaccessible", JOptionPane.ERROR_MESSAGE);
                        logoutAndReturn();
                    }
                }
            };
            reconnectWorker.execute();
        } else {
            handlingDisconnect = false;
            logoutAndReturn();
        }
    }
}

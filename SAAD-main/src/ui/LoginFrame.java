package ui;

import client.ReservationClient;
import model.Utilisateur;
import network.Response;
import server.ReservationServer;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.Ellipse2D;
import java.awt.geom.RoundRectangle2D;
import java.io.IOException;
import java.net.Socket;

/**
 * Fenêtre d'authentification au design split-screen moderne avec connexion asynchrone via SwingWorker.
 */
public class LoginFrame extends JFrame {
    private static ReservationServer sharedLocalServer;

    private final JTextField hostField = new JTextField("localhost", 13);
    private final JTextField portField = new JTextField("5000", 5);
    private final JTextField emailField = new JTextField("admin@ecole.ma", 22);
    private final JPasswordField passwordField = new JPasswordField("admin123", 22);
    private final JCheckBox autoStartServerCheck = new JCheckBox("Démarrer le serveur local si inactif (port 5000)", true);
    private final JButton loginButton = UiTheme.createStyledButton("Se connecter  →", UiTheme.PRIMARY);
    private final JLabel statusLabel = new JLabel(" ");

    public LoginFrame() {
        setTitle("RoomFlow - Authentification");
        setIconImage(UiTheme.createAppIconImage(64));
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(880, 540);
        setLocationRelativeTo(null);
        setResizable(false);
        initComponents();
    }

    private void initComponents() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UiTheme.CARD_BG);

        // Panneau gauche : identité visuelle et attribution
        JPanel brandPanel = createBrandPanel();
        brandPanel.setPreferredSize(new Dimension(360, 540));
        root.add(brandPanel, BorderLayout.WEST);

        // Panneau droit : formulaire de connexion
        JPanel rightContainer = new JPanel(new BorderLayout(0, 16));
        rightContainer.setBackground(UiTheme.CARD_BG);
        rightContainer.setBorder(BorderFactory.createEmptyBorder(34, 38, 28, 38));

        // En-tête formulaire
        JPanel formHeader = new JPanel();
        formHeader.setLayout(new BoxLayout(formHeader, BoxLayout.Y_AXIS));
        formHeader.setOpaque(false);

        JLabel formTitle = new JLabel("Connexion au portail");
        formTitle.setFont(UiTheme.HERO_FONT);
        formTitle.setForeground(UiTheme.TEXT_PRIMARY);

        JLabel formSub = new JLabel("Accédez à la gestion des réservations et des salles.");
        formSub.setFont(UiTheme.BODY_FONT);
        formSub.setForeground(UiTheme.TEXT_MUTED);
        formSub.setBorder(BorderFactory.createEmptyBorder(4, 0, 0, 12));

        formHeader.add(formTitle);
        formHeader.add(formSub);
        rightContainer.add(formHeader, BorderLayout.NORTH);

        // Champs du formulaire
        UiTheme.styleTextField(hostField);
        UiTheme.styleTextField(portField);
        UiTheme.styleTextField(emailField);
        UiTheme.styleTextField(passwordField);

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 0, 6, 0);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        gbc.anchor = GridBagConstraints.WEST;

        // Serveur / Port
        gbc.gridx = 0; gbc.gridy = 0;
        form.add(createFieldLabel("Serveur & Port TCP"), gbc);

        JPanel hostPortPanel = new JPanel(new BorderLayout(8, 0));
        hostPortPanel.setOpaque(false);
        hostPortPanel.add(hostField, BorderLayout.CENTER);
        portField.setPreferredSize(new Dimension(84, portField.getPreferredSize().height));
        hostPortPanel.add(portField, BorderLayout.EAST);
        gbc.gridy = 1;
        form.add(hostPortPanel, gbc);

        // Email
        gbc.gridy = 2;
        gbc.insets = new Insets(10, 0, 4, 0);
        form.add(createFieldLabel("Adresse email"), gbc);
        gbc.gridy = 3;
        gbc.insets = new Insets(0, 0, 6, 0);
        form.add(emailField, gbc);

        // Mot de passe
        gbc.gridy = 4;
        gbc.insets = new Insets(8, 0, 4, 0);
        form.add(createFieldLabel("Mot de passe"), gbc);
        gbc.gridy = 5;
        gbc.insets = new Insets(0, 0, 6, 0);
        form.add(passwordField, gbc);

        // Auto-start server checkbox
        gbc.gridy = 6;
        gbc.insets = new Insets(6, 0, 8, 0);
        autoStartServerCheck.setOpaque(false);
        autoStartServerCheck.setForeground(UiTheme.TEXT_MUTED);
        autoStartServerCheck.setFont(UiTheme.SMALL_FONT);
        form.add(autoStartServerCheck, gbc);

        // Raccourcis comptes démo
        JPanel demoBox = new UiTheme.RoundedPanel(new BorderLayout(6, 6), 10);
        demoBox.setBackground(new Color(248, 250, 252));
        demoBox.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));

        JLabel demoTitle = new JLabel("Accès rapide comptes de démonstration :");
        demoTitle.setFont(UiTheme.SMALL_FONT);
        demoTitle.setForeground(UiTheme.TEXT_MUTED);
        demoBox.add(demoTitle, BorderLayout.NORTH);

        JPanel quickPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        quickPanel.setOpaque(false);
        JButton adminQuick = UiTheme.createOutlineButton("Admin", UiTheme.PRIMARY_DARK);
        JButton saadQuick = UiTheme.createOutlineButton("Saad", UiTheme.ACCENT_INDIGO);
        JButton mouadQuick = UiTheme.createOutlineButton("Mouad", UiTheme.PRIMARY);
        JButton saraQuick = UiTheme.createOutlineButton("Sara", new Color(15, 118, 110));

        Insets compactPad = new Insets(4, 10, 4, 10);
        for (JButton b : new JButton[]{adminQuick, saadQuick, mouadQuick, saraQuick}) {
            b.setBorder(BorderFactory.createEmptyBorder(compactPad.top, compactPad.left, compactPad.bottom, compactPad.right));
            b.setFont(UiTheme.BADGE_FONT);
        }

        adminQuick.addActionListener(e -> fillCredentials("admin@ecole.ma", "admin123"));
        saadQuick.addActionListener(e -> fillCredentials("saad@ecole.ma", "pass123"));
        mouadQuick.addActionListener(e -> fillCredentials("mouad@ecole.ma", "pass123"));
        saraQuick.addActionListener(e -> fillCredentials("sara@ecole.ma", "pass123"));

        quickPanel.add(adminQuick);
        quickPanel.add(saadQuick);
        quickPanel.add(mouadQuick);
        quickPanel.add(saraQuick);
        demoBox.add(quickPanel, BorderLayout.CENTER);

        gbc.gridy = 7;
        gbc.insets = new Insets(4, 0, 0, 0);
        form.add(demoBox, gbc);

        rightContainer.add(form, BorderLayout.CENTER);

        // Pied de page du formulaire
        JPanel footer = new JPanel(new BorderLayout(10, 0));
        footer.setOpaque(false);
        statusLabel.setForeground(UiTheme.TEXT_MUTED);
        statusLabel.setFont(UiTheme.SMALL_FONT);
        footer.add(statusLabel, BorderLayout.CENTER);
        loginButton.setPreferredSize(new Dimension(165, 40));
        footer.add(loginButton, BorderLayout.EAST);
        rightContainer.add(footer, BorderLayout.SOUTH);

        root.add(rightContainer, BorderLayout.CENTER);

        loginButton.addActionListener(e -> performLogin());
        getRootPane().setDefaultButton(loginButton);
        setContentPane(root);
    }

    private JPanel createBrandPanel() {
        JPanel panel = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                GradientPaint bg = new GradientPaint(
                        0, 0, UiTheme.SIDEBAR_BG,
                        getWidth(), getHeight(), new Color(17, 94, 89)
                );
                g2.setPaint(bg);
                g2.fillRect(0, 0, getWidth(), getHeight());

                // Cercles décoratifs translucides
                g2.setColor(new Color(20, 184, 166, 30));
                g2.fill(new Ellipse2D.Double(-60, -50, 220, 220));
                g2.setColor(new Color(255, 255, 255, 16));
                g2.fill(new Ellipse2D.Double(getWidth() - 150, getHeight() - 160, 240, 240));
                g2.dispose();
            }
        };
        panel.setBorder(BorderFactory.createEmptyBorder(32, 28, 28, 28));

        // Haut : Logo + Titre
        JPanel topBrand = new JPanel();
        topBrand.setOpaque(false);
        topBrand.setLayout(new BoxLayout(topBrand, BoxLayout.Y_AXIS));

        JLabel iconLbl = new JLabel(new ImageIcon(UiTheme.createAppIconImage(48)));
        iconLbl.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel appBadge = new JLabel("ROOMFLOW • JAVA EDITION");
        appBadge.setFont(new Font("Segoe UI", Font.BOLD, 11));
        appBadge.setForeground(UiTheme.PRIMARY_LIGHT);
        appBadge.setBorder(BorderFactory.createEmptyBorder(16, 0, 4, 0));
        appBadge.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel title = new JLabel("<html>Système de<br>Réservation de Salles</html>");
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));
        title.setForeground(Color.WHITE);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel desc = new JLabel("<html>Architecture Client-Serveur TCP<br>synchronisée avec base SQLite.</html>");
        desc.setFont(UiTheme.BODY_FONT);
        desc.setForeground(new Color(203, 213, 225));
        desc.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));
        desc.setAlignmentX(Component.LEFT_ALIGNMENT);

        topBrand.add(iconLbl);
        topBrand.add(appBadge);
        topBrand.add(title);
        topBrand.add(desc);
        panel.add(topBrand, BorderLayout.NORTH);

        // Milieu : Points clés
        JPanel features = new JPanel();
        features.setOpaque(false);
        features.setLayout(new BoxLayout(features, BoxLayout.Y_AXIS));
        features.setBorder(BorderFactory.createEmptyBorder(22, 0, 16, 0));
        features.add(createFeatureRow("Clients concurrents via Sockets TCP"));
        features.add(Box.createVerticalStrut(10));
        features.add(createFeatureRow("Protection anti-chevauchement SGBD"));
        features.add(Box.createVerticalStrut(10));
        features.add(createFeatureRow("Exports CSV, SQL & Sérialisation .ser"));
        panel.add(features, BorderLayout.CENTER);

        // Bas : Carte d'attribution projet (Saad Eddine Hossainy & Mouad Elkarari)
        JPanel creditCard = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(255, 255, 255, 22));
                g2.fill(new RoundRectangle2D.Double(0, 0, getWidth() - 1, getHeight() - 1, 12, 12));
                g2.setColor(new Color(255, 255, 255, 42));
                g2.draw(new RoundRectangle2D.Double(0.5, 0.5, getWidth() - 2, getHeight() - 2, 12, 12));
                g2.dispose();
                super.paintComponent(g);
            }
        };
        creditCard.setOpaque(false);
        creditCard.setLayout(new BoxLayout(creditCard, BoxLayout.Y_AXIS));
        creditCard.setBorder(BorderFactory.createEmptyBorder(12, 14, 14, 14));

        JLabel creditTitle = new JLabel("RÉALISÉ PAR");
        creditTitle.setFont(new Font("Segoe UI", Font.BOLD, 10));
        creditTitle.setForeground(UiTheme.PRIMARY_LIGHT);

        JLabel saadName = new JLabel("Saad Eddine Hossainy");
        saadName.setFont(new Font("Segoe UI", Font.BOLD, 14));
        saadName.setForeground(Color.WHITE);
        saadName.setBorder(BorderFactory.createEmptyBorder(4, 0, 3, 4));

        JLabel mouadName = new JLabel("Mouad Elkarari");
        mouadName.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        mouadName.setForeground(new Color(226, 232, 240));
        mouadName.setBorder(BorderFactory.createEmptyBorder(0, 0, 2, 4));

        creditCard.add(creditTitle);
        creditCard.add(saadName);
        creditCard.add(mouadName);
        panel.add(creditCard, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel createFeatureRow(String text) {
        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        row.setOpaque(false);
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        row.setMaximumSize(new Dimension(320, 22));

        JComponent checkDot = new JComponent() {
            @Override
            public Dimension getPreferredSize() {
                return new Dimension(16, 16);
            }

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(20, 184, 166, 65));
                g2.fill(new Ellipse2D.Double(0, 0, 15, 15));
                g2.setColor(UiTheme.PRIMARY_LIGHT);
                g2.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.drawLine(4, 8, 7, 11);
                g2.drawLine(7, 11, 12, 5);
                g2.dispose();
            }
        };

        JLabel l = new JLabel(text);
        l.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        l.setForeground(new Color(226, 232, 240));
        l.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 6));

        row.add(checkDot);
        row.add(l);
        return row;
    }

    private JLabel createFieldLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("Segoe UI", Font.BOLD, 12));
        l.setForeground(UiTheme.TEXT_PRIMARY);
        return l;
    }

    private void fillCredentials(String email, String pass) {
        emailField.setText(email);
        passwordField.setText(pass);
    }

    private void performLogin() {
        String host = hostField.getText().trim();
        int port;
        try {
            port = Integer.parseInt(portField.getText().trim());
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Port invalide.", "Erreur", JOptionPane.ERROR_MESSAGE);
            return;
        }
        String email = emailField.getText().trim();
        String password = new String(passwordField.getPassword());

        if (email.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Veuillez saisir l'email et le mot de passe.",
                    "Champs requis", JOptionPane.WARNING_MESSAGE);
            return;
        }

        loginButton.setEnabled(false);
        statusLabel.setForeground(UiTheme.PRIMARY_DARK);
        statusLabel.setText("Connexion au serveur en cours...");

        SwingWorker<Response, Void> worker = new SwingWorker<>() {
            private ReservationClient client;

            @Override
            protected Response doInBackground() throws Exception {
                if (autoStartServerCheck.isSelected() && ("localhost".equalsIgnoreCase(host) || "127.0.0.1".equals(host))) {
                    ensureLocalServerRunning(port);
                }
                client = new ReservationClient(host, port);
                client.connect();
                return client.login(email, password);
            }

            @Override
            protected void done() {
                loginButton.setEnabled(true);
                try {
                    Response resp = get();
                    if (resp.isSuccess() && resp.getData() instanceof Utilisateur user) {
                        statusLabel.setForeground(UiTheme.SUCCESS);
                        statusLabel.setText("Connecté : " + user.getNom());
                        MainFrame mainFrame = new MainFrame(client, user);
                        mainFrame.setVisible(true);
                        dispose();
                    } else {
                        if (client != null) {
                            client.closeQuietly();
                        }
                        statusLabel.setForeground(UiTheme.DANGER);
                        statusLabel.setText(resp.getMessage());
                        JOptionPane.showMessageDialog(LoginFrame.this, resp.getMessage(),
                                "Échec d'authentification", JOptionPane.ERROR_MESSAGE);
                    }
                } catch (Exception ex) {
                    if (client != null) {
                        client.closeQuietly();
                    }
                    String msg = ex.getCause() != null ? ex.getCause().getMessage() : ex.getMessage();
                    statusLabel.setForeground(UiTheme.DANGER);
                    statusLabel.setText("Connexion impossible.");
                    JOptionPane.showMessageDialog(LoginFrame.this,
                            "Impossible de joindre le serveur (" + host + ":" + port + ").\n" + msg,
                            "Erreur réseau", JOptionPane.ERROR_MESSAGE);
                }
            }
        };
        worker.execute();
    }

    private static synchronized void ensureLocalServerRunning(int port) throws Exception {
        if (isPortOpen("127.0.0.1", port)) {
            return;
        }
        if (sharedLocalServer == null || !sharedLocalServer.isRunning()) {
            sharedLocalServer = new ReservationServer(port);
            sharedLocalServer.startInBackground();
        }
    }

    private static boolean isPortOpen(String host, int port) {
        try (Socket s = new Socket(host, port)) {
            return true;
        } catch (IOException e) {
            return false;
        }
    }
}

package ui;

import client.ReservationClient;
import model.Salle;
import model.Utilisateur;
import network.Response;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Interface administrateur au design moderne permettant d'ajouter, modifier et supprimer des salles.
 */
public class AdminSallePanel extends JPanel {
    private final ReservationClient client;
    private final Utilisateur currentUser;
    private final MainFrame mainFrame;

    private final JTextField nomField = new JTextField(16);
    private final JTextField typeField = new JTextField(14);
    private final JTextField capaciteField = new JTextField("30", 6);
    private final JCheckBox disponibleCheck = new JCheckBox("Disponible", true);

    private final DefaultTableModel tableModel = new DefaultTableModel(
            new String[]{"ID", "Nom", "Type", "Capacité", "Disponible"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(tableModel);

    private List<Salle> salles = new ArrayList<>();
    private Integer selectedSalleId = null;

    public AdminSallePanel(ReservationClient client, Utilisateur currentUser, MainFrame mainFrame) {
        this.client = client;
        this.currentUser = currentUser;
        this.mainFrame = mainFrame;

        setLayout(new BorderLayout(12, 12));
        setBackground(UiTheme.BG);
        setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));
        initUi();
    }

    private void initUi() {
        boolean isAdmin = currentUser.isAdmin();

        UiTheme.styleTextField(nomField);
        UiTheme.styleTextField(typeField);
        UiTheme.styleTextField(capaciteField);

        UiTheme.RoundedPanel formCard = new UiTheme.RoundedPanel(new BorderLayout(0, 12));
        formCard.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));
        formCard.add(UiTheme.createSectionHeader(
                "Gestion des salles (ADMIN)",
                isAdmin ? "Droits administrateur actifs" : "Mode lecture seule"), BorderLayout.NORTH);

        JPanel fieldsPanel = new JPanel(new GridBagLayout());
        fieldsPanel.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 6, 4, 12);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0;
        fieldsPanel.add(createLabel("Nom de la salle"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        fieldsPanel.add(nomField, gbc);

        gbc.gridx = 2; gbc.weightx = 0;
        fieldsPanel.add(createLabel("Type"), gbc);
        gbc.gridx = 3; gbc.weightx = 0.8;
        fieldsPanel.add(typeField, gbc);

        gbc.gridx = 4; gbc.weightx = 0;
        fieldsPanel.add(createLabel("Capacité"), gbc);
        gbc.gridx = 5; gbc.weightx = 0.4;
        fieldsPanel.add(capaciteField, gbc);

        gbc.gridx = 6; gbc.weightx = 0;
        disponibleCheck.setOpaque(false);
        disponibleCheck.setFont(new Font("Segoe UI", Font.BOLD, 12));
        disponibleCheck.setForeground(UiTheme.TEXT_PRIMARY);
        fieldsPanel.add(disponibleCheck, gbc);

        formCard.add(fieldsPanel, BorderLayout.CENTER);

        JPanel bottomBar = new JPanel(new BorderLayout(10, 8));
        bottomBar.setOpaque(false);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
        buttons.setOpaque(false);
        JButton addBtn = UiTheme.createStyledButton("+ Ajouter salle", UiTheme.SUCCESS);
        JButton updateBtn = UiTheme.createStyledButton("Modifier salle", UiTheme.PRIMARY);
        JButton deleteBtn = UiTheme.createStyledButton("Supprimer salle", UiTheme.DANGER);
        JButton clearBtn = UiTheme.createOutlineButton("Vider", UiTheme.TEXT_MUTED);
        JButton refreshBtn = UiTheme.createOutlineButton("Actualiser", UiTheme.PRIMARY_DARK);

        addBtn.setEnabled(isAdmin);
        updateBtn.setEnabled(isAdmin);
        deleteBtn.setEnabled(isAdmin);

        addBtn.addActionListener(e -> addSalleAsync());
        updateBtn.addActionListener(e -> updateSalleAsync());
        deleteBtn.addActionListener(e -> deleteSalleAsync());
        clearBtn.addActionListener(e -> clearForm());
        refreshBtn.addActionListener(e -> refreshSallesAsync());

        buttons.add(addBtn);
        buttons.add(updateBtn);
        buttons.add(deleteBtn);
        buttons.add(clearBtn);
        buttons.add(refreshBtn);
        bottomBar.add(buttons, BorderLayout.NORTH);

        if (!isAdmin) {
            UiTheme.RoundedPanel warnBanner = new UiTheme.RoundedPanel(new FlowLayout(FlowLayout.LEFT, 10, 6), 8);
            warnBanner.setBackground(UiTheme.WARNING_BG);
            warnBanner.setBorderColor(new Color(253, 230, 138));
            JLabel warn = new JLabel("Mode lecture seule : connectez-vous avec un compte ADMIN pour modifier ou supprimer des salles.");
            warn.setFont(UiTheme.SMALL_FONT);
            warn.setForeground(UiTheme.WARNING_FG);
            warnBanner.add(warn);
            bottomBar.add(warnBanner, BorderLayout.SOUTH);
        }

        formCard.add(bottomBar, BorderLayout.SOUTH);
        add(formCard, BorderLayout.NORTH);

        // Carte Tableau des salles
        UiTheme.RoundedPanel tableCard = new UiTheme.RoundedPanel(new BorderLayout(0, 10));
        tableCard.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));
        tableCard.add(UiTheme.createSectionHeader("Catalogue des salles", "Cliquez sur une ligne pour éditer"), BorderLayout.NORTH);

        UiTheme.styleTable(table);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getColumnModel().getColumn(0).setPreferredWidth(50);
        table.getColumnModel().getColumn(0).setMaxWidth(70);
        table.getColumnModel().getColumn(4).setPreferredWidth(110);
        table.getColumnModel().getColumn(4).setCellRenderer(new UiTheme.StatusBadgeRenderer());

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int row = table.getSelectedRow();
                if (row >= 0 && row < salles.size()) {
                    Salle s = salles.get(row);
                    selectedSalleId = s.getId();
                    nomField.setText(s.getNom());
                    typeField.setText(s.getType());
                    capaciteField.setText(String.valueOf(s.getCapacite()));
                    disponibleCheck.setSelected(s.isDisponible());
                }
            }
        });

        tableCard.add(UiTheme.createCleanScrollPane(table), BorderLayout.CENTER);
        add(tableCard, BorderLayout.CENTER);
    }

    private JLabel createLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("Segoe UI", Font.BOLD, 12));
        l.setForeground(UiTheme.TEXT_MUTED);
        return l;
    }

    private void clearForm() {
        selectedSalleId = null;
        table.clearSelection();
        nomField.setText("");
        typeField.setText("");
        capaciteField.setText("30");
        disponibleCheck.setSelected(true);
    }

    public void refreshSallesAsync() {
        SwingWorker<Response, Void> worker = new SwingWorker<>() {
            @Override
            protected Response doInBackground() throws Exception {
                return client.getSalles();
            }

            @Override
            @SuppressWarnings("unchecked")
            protected void done() {
                try {
                    Response resp = get();
                    if (resp.isSuccess()) {
                        salles = (List<Salle>) resp.getData();
                        tableModel.setRowCount(0);
                        for (Salle s : salles) {
                            tableModel.addRow(new Object[]{
                                    s.getId(),
                                    s.getNom(),
                                    s.getType(),
                                    s.getCapacite(),
                                    s.isDisponible() ? "Oui" : "Non"
                            });
                        }
                    }
                } catch (Exception ex) {
                    mainFrame.handleNetworkException(ex);
                }
            }
        };
        worker.execute();
    }

    private Salle buildSalleFromForm(boolean requireId) {
        if (requireId && selectedSalleId == null) {
            JOptionPane.showMessageDialog(this, "Sélectionnez une salle dans le tableau.");
            return null;
        }
        String nom = nomField.getText().trim();
        String type = typeField.getText().trim();
        int capacite;
        try {
            capacite = Integer.parseInt(capaciteField.getText().trim());
            if (capacite <= 0) {
                throw new NumberFormatException();
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Capacité invalide (> 0).");
            return null;
        }
        if (nom.isEmpty() || type.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Nom et type sont obligatoires.");
            return null;
        }
        return new Salle(requireId ? selectedSalleId : 0, nom, type, capacite, disponibleCheck.isSelected());
    }

    private void addSalleAsync() {
        Salle s = buildSalleFromForm(false);
        if (s == null) return;
        SwingWorker<Response, Void> worker = new SwingWorker<>() {
            @Override
            protected Response doInBackground() throws Exception {
                return client.addSalle(s);
            }

            @Override
            protected void done() {
                try {
                    Response resp = get();
                    JOptionPane.showMessageDialog(AdminSallePanel.this, resp.getMessage());
                    if (resp.isSuccess()) {
                        clearForm();
                        refreshSallesAsync();
                        mainFrame.refreshAllTabs();
                    }
                } catch (Exception ex) {
                    mainFrame.handleNetworkException(ex);
                }
            }
        };
        worker.execute();
    }

    private void updateSalleAsync() {
        Salle s = buildSalleFromForm(true);
        if (s == null) return;
        SwingWorker<Response, Void> worker = new SwingWorker<>() {
            @Override
            protected Response doInBackground() throws Exception {
                return client.updateSalle(s);
            }

            @Override
            protected void done() {
                try {
                    Response resp = get();
                    JOptionPane.showMessageDialog(AdminSallePanel.this, resp.getMessage());
                    if (resp.isSuccess()) {
                        refreshSallesAsync();
                        mainFrame.refreshAllTabs();
                    }
                } catch (Exception ex) {
                    mainFrame.handleNetworkException(ex);
                }
            }
        };
        worker.execute();
    }

    private void deleteSalleAsync() {
        if (selectedSalleId == null) {
            JOptionPane.showMessageDialog(this, "Sélectionnez une salle à supprimer.");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this,
                "Supprimer cette salle et ses réservations associées ?",
                "Confirmation", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }
        int id = selectedSalleId;
        SwingWorker<Response, Void> worker = new SwingWorker<>() {
            @Override
            protected Response doInBackground() throws Exception {
                return client.deleteSalle(id);
            }

            @Override
            protected void done() {
                try {
                    Response resp = get();
                    JOptionPane.showMessageDialog(AdminSallePanel.this, resp.getMessage());
                    if (resp.isSuccess()) {
                        clearForm();
                        refreshSallesAsync();
                        mainFrame.refreshAllTabs();
                    }
                } catch (Exception ex) {
                    mainFrame.handleNetworkException(ex);
                }
            }
        };
        worker.execute();
    }
}

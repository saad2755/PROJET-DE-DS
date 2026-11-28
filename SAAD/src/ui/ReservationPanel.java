package ui;

import client.ReservationClient;
import model.Reservation;
import model.Salle;
import model.Utilisateur;
import network.Response;
import util.FileManager;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;
import java.util.ArrayList;
import java.util.List;

/**
 * Interface de gestion des réservations au design en cartes arrondies :
 * ajout, modification, annulation, suppression, recherche, affichage JTable,
 * exportation CSV, sauvegarde/lecture binaire et visualisation de logs.txt.
 */
public class ReservationPanel extends JPanel {
    private final ReservationClient client;
    private final Utilisateur currentUser;
    private final MainFrame mainFrame;

    private final JComboBox<Salle> salleCombo = new JComboBox<>();
    private final JTextField dateField = new JTextField("2026-12-05", 10);
    private final JTextField heureDebutField = new JTextField("09:00", 6);
    private final JTextField heureFinField = new JTextField("11:00", 6);
    private final JTextField motifField = new JTextField(18);
    private final JComboBox<String> statutCombo = new JComboBox<>(new String[]{"CONFIRMEE", "EN_ATTENTE", "ANNULEE"});

    private final JTextField searchKeywordField = new JTextField(14);
    private final JTextField searchDateField = new JTextField(10);
    private final JComboBox<String> searchStatutCombo = new JComboBox<>(new String[]{"TOUS", "CONFIRMEE", "EN_ATTENTE", "ANNULEE"});

    private final DefaultTableModel tableModel = new DefaultTableModel(
            new String[]{"ID", "Utilisateur", "Salle", "Date", "Début", "Fin", "Motif", "Statut"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(tableModel);

    private List<Reservation> currentReservations = new ArrayList<>();
    private List<Salle> currentSalles = new ArrayList<>();
    private Integer selectedReservationId = null;

    public ReservationPanel(ReservationClient client, Utilisateur currentUser, MainFrame mainFrame) {
        this.client = client;
        this.currentUser = currentUser;
        this.mainFrame = mainFrame;

        setLayout(new BorderLayout(12, 12));
        setBackground(UiTheme.BG);
        setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));
        initUi();
    }

    private void initUi() {
        // Style des champs
        UiTheme.styleComboBox(salleCombo);
        UiTheme.styleTextField(dateField);
        UiTheme.styleTextField(heureDebutField);
        UiTheme.styleTextField(heureFinField);
        UiTheme.styleTextField(motifField);
        UiTheme.styleComboBox(statutCombo);

        UiTheme.styleTextField(searchKeywordField);
        UiTheme.styleTextField(searchDateField);
        UiTheme.styleComboBox(searchStatutCombo);

        // Carte Formulaire en haut
        UiTheme.RoundedPanel formCard = new UiTheme.RoundedPanel(new BorderLayout(0, 12));
        formCard.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));
        formCard.add(UiTheme.createSectionHeader(
                "Nouvelle réservation / Modification",
                "Sélectionnez une ligne dans la liste pour pré-remplir"), BorderLayout.NORTH);

        JPanel fieldsGrid = new JPanel(new GridBagLayout());
        fieldsGrid.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 6, 5, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0;
        fieldsGrid.add(createFormLabel("Salle"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        fieldsGrid.add(salleCombo, gbc);

        gbc.gridx = 2; gbc.weightx = 0;
        fieldsGrid.add(createFormLabel("Date (YYYY-MM-DD)"), gbc);
        gbc.gridx = 3; gbc.weightx = 0.6;
        fieldsGrid.add(dateField, gbc);

        gbc.gridx = 4; gbc.weightx = 0;
        fieldsGrid.add(createFormLabel("Statut"), gbc);
        gbc.gridx = 5; gbc.weightx = 0.6;
        fieldsGrid.add(statutCombo, gbc);

        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0;
        fieldsGrid.add(createFormLabel("Heure début (HH:mm)"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        fieldsGrid.add(heureDebutField, gbc);

        gbc.gridx = 2; gbc.weightx = 0;
        fieldsGrid.add(createFormLabel("Heure fin (HH:mm)"), gbc);
        gbc.gridx = 3; gbc.weightx = 0.6;
        fieldsGrid.add(heureFinField, gbc);

        gbc.gridx = 4; gbc.weightx = 0;
        fieldsGrid.add(createFormLabel("Motif"), gbc);
        gbc.gridx = 5; gbc.weightx = 1.2;
        fieldsGrid.add(motifField, gbc);

        formCard.add(fieldsGrid, BorderLayout.CENTER);

        JPanel actionBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
        actionBar.setOpaque(false);
        JButton addBtn = UiTheme.createStyledButton("+ Ajouter", UiTheme.SUCCESS);
        JButton updateBtn = UiTheme.createStyledButton("Modifier", UiTheme.PRIMARY);
        JButton cancelBtn = UiTheme.createStyledButton("Annuler rés.", UiTheme.WARNING);
        JButton deleteBtn = UiTheme.createStyledButton("Supprimer", UiTheme.DANGER);
        JButton clearBtn = UiTheme.createOutlineButton("Vider", UiTheme.TEXT_MUTED);

        addBtn.addActionListener(e -> addReservationAsync());
        updateBtn.addActionListener(e -> updateReservationAsync());
        cancelBtn.addActionListener(e -> cancelReservationAsync());
        deleteBtn.addActionListener(e -> deleteReservationAsync());
        clearBtn.addActionListener(e -> clearForm());

        actionBar.add(addBtn);
        actionBar.add(updateBtn);
        actionBar.add(cancelBtn);
        actionBar.add(deleteBtn);
        actionBar.add(clearBtn);
        formCard.add(actionBar, BorderLayout.SOUTH);

        add(formCard, BorderLayout.NORTH);

        // Centre : Carte Recherche + JTable
        UiTheme.RoundedPanel centerCard = new UiTheme.RoundedPanel(new BorderLayout(0, 10));
        centerCard.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));

        JPanel searchHeader = new JPanel(new BorderLayout(0, 8));
        searchHeader.setOpaque(false);
        searchHeader.add(UiTheme.createSectionHeader("Liste des réservations", "Filtres multicritères"), BorderLayout.NORTH);

        JPanel searchBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
        searchBar.setOpaque(false);
        searchBar.add(createFormLabel("Mot-clé :"));
        searchBar.add(searchKeywordField);
        searchBar.add(createFormLabel("Date :"));
        searchBar.add(searchDateField);
        searchBar.add(createFormLabel("Statut :"));
        searchBar.add(searchStatutCombo);

        JButton searchBtn = UiTheme.createStyledButton("Rechercher", UiTheme.PRIMARY);
        JButton resetBtn = UiTheme.createOutlineButton("Tout afficher", UiTheme.TEXT_MUTED);
        searchBtn.addActionListener(e -> searchReservationsAsync());
        resetBtn.addActionListener(e -> {
            searchKeywordField.setText("");
            searchDateField.setText("");
            searchStatutCombo.setSelectedIndex(0);
            refreshDataAsync();
        });
        searchBar.add(searchBtn);
        searchBar.add(resetBtn);
        searchHeader.add(searchBar, BorderLayout.CENTER);
        centerCard.add(searchHeader, BorderLayout.NORTH);

        UiTheme.styleTable(table);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getColumnModel().getColumn(0).setPreferredWidth(46);
        table.getColumnModel().getColumn(0).setMaxWidth(65);
        table.getColumnModel().getColumn(4).setPreferredWidth(68);
        table.getColumnModel().getColumn(5).setPreferredWidth(68);
        table.getColumnModel().getColumn(7).setPreferredWidth(115);
        table.getColumnModel().getColumn(7).setCellRenderer(new UiTheme.StatusBadgeRenderer());

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                populateFormFromSelectedRow();
            }
        });

        centerCard.add(UiTheme.createCleanScrollPane(table), BorderLayout.CENTER);
        add(centerCard, BorderLayout.CENTER);

        // Bas : Carte Outils & Exports
        UiTheme.RoundedPanel fileCard = new UiTheme.RoundedPanel(new BorderLayout(10, 0));
        fileCard.setBorder(BorderFactory.createEmptyBorder(10, 16, 10, 16));

        JLabel fileTitle = new JLabel("Gestion des fichiers & journaux");
        fileTitle.setFont(UiTheme.SUBTITLE_FONT);
        fileTitle.setForeground(UiTheme.TEXT_PRIMARY);
        fileCard.add(fileTitle, BorderLayout.WEST);

        JPanel fileBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        fileBar.setOpaque(false);

        JButton exportCsvBtn = UiTheme.createStyledButton("Exporter CSV", UiTheme.PRIMARY_DARK);
        JButton saveBinBtn = UiTheme.createStyledButton("Sauvegarder (.ser)", UiTheme.ACCENT_INDIGO);
        JButton loadBinBtn = UiTheme.createStyledButton("Lire (.ser)", UiTheme.ACCENT_VIOLET);
        JButton viewLogsBtn = UiTheme.createOutlineButton("Afficher logs.txt", UiTheme.TEXT_PRIMARY);

        exportCsvBtn.addActionListener(e -> exportCsv());
        saveBinBtn.addActionListener(e -> saveBinary());
        loadBinBtn.addActionListener(e -> loadBinary());
        viewLogsBtn.addActionListener(e -> showLogsDialog());

        fileBar.add(exportCsvBtn);
        fileBar.add(saveBinBtn);
        fileBar.add(loadBinBtn);
        fileBar.add(viewLogsBtn);
        fileCard.add(fileBar, BorderLayout.EAST);
        add(fileCard, BorderLayout.SOUTH);
    }

    private JLabel createFormLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("Segoe UI", Font.BOLD, 12));
        l.setForeground(UiTheme.TEXT_MUTED);
        return l;
    }

    public void refreshDataAsync() {
        SwingWorker<Void, Void> worker = new SwingWorker<>() {
            private List<Salle> salles;
            private List<Reservation> reservations;
            private Exception error;

            @Override
            @SuppressWarnings("unchecked")
            protected Void doInBackground() {
                try {
                    Response sResp = client.getSalles();
                    if (sResp.isSuccess()) {
                        salles = (List<Salle>) sResp.getData();
                    }
                    Response rResp = client.getReservations();
                    if (rResp.isSuccess()) {
                        reservations = (List<Reservation>) rResp.getData();
                    }
                } catch (Exception ex) {
                    error = ex;
                }
                return null;
            }

            @Override
            protected void done() {
                if (error != null) {
                    mainFrame.handleNetworkException(error);
                    return;
                }
                if (salles != null) {
                    currentSalles = salles;
                    Salle selected = (Salle) salleCombo.getSelectedItem();
                    salleCombo.removeAllItems();
                    for (Salle s : salles) {
                        salleCombo.addItem(s);
                    }
                    if (selected != null) {
                        selectSalleById(selected.getId());
                    }
                }
                if (reservations != null) {
                    updateTable(reservations);
                }
            }
        };
        worker.execute();
    }

    private void searchReservationsAsync() {
        String kw = searchKeywordField.getText().trim();
        String dt = searchDateField.getText().trim();
        String st = (String) searchStatutCombo.getSelectedItem();

        SwingWorker<Response, Void> worker = new SwingWorker<>() {
            @Override
            protected Response doInBackground() throws Exception {
                return client.searchReservations(kw, dt, st);
            }

            @Override
            @SuppressWarnings("unchecked")
            protected void done() {
                try {
                    Response resp = get();
                    if (resp.isSuccess()) {
                        updateTable((List<Reservation>) resp.getData());
                    } else {
                        JOptionPane.showMessageDialog(ReservationPanel.this, resp.getMessage(),
                                "Recherche", JOptionPane.ERROR_MESSAGE);
                    }
                } catch (Exception ex) {
                    mainFrame.handleNetworkException(ex);
                }
            }
        };
        worker.execute();
    }

    private void addReservationAsync() {
        Reservation r = buildReservationFromForm(false);
        if (r == null) {
            return;
        }
        SwingWorker<Response, Void> worker = new SwingWorker<>() {
            @Override
            protected Response doInBackground() throws Exception {
                return client.addReservation(r);
            }

            @Override
            protected void done() {
                try {
                    Response resp = get();
                    if (resp.isSuccess()) {
                        JOptionPane.showMessageDialog(ReservationPanel.this, resp.getMessage(),
                                "Succès", JOptionPane.INFORMATION_MESSAGE);
                        clearForm();
                        refreshDataAsync();
                        mainFrame.refreshDashboard();
                    } else {
                        JOptionPane.showMessageDialog(ReservationPanel.this, resp.getMessage(),
                                "Salle indisponible / Conflit", JOptionPane.WARNING_MESSAGE);
                    }
                } catch (Exception ex) {
                    mainFrame.handleNetworkException(ex);
                }
            }
        };
        worker.execute();
    }

    private void updateReservationAsync() {
        if (selectedReservationId == null) {
            JOptionPane.showMessageDialog(this, "Sélectionnez une réservation dans le tableau à modifier.",
                    "Information", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        Reservation r = buildReservationFromForm(true);
        if (r == null) {
            return;
        }
        SwingWorker<Response, Void> worker = new SwingWorker<>() {
            @Override
            protected Response doInBackground() throws Exception {
                return client.updateReservation(r);
            }

            @Override
            protected void done() {
                try {
                    Response resp = get();
                    if (resp.isSuccess()) {
                        JOptionPane.showMessageDialog(ReservationPanel.this, resp.getMessage(),
                                "Succès", JOptionPane.INFORMATION_MESSAGE);
                        refreshDataAsync();
                        mainFrame.refreshDashboard();
                    } else {
                        JOptionPane.showMessageDialog(ReservationPanel.this, resp.getMessage(),
                                "Modification impossible", JOptionPane.WARNING_MESSAGE);
                    }
                } catch (Exception ex) {
                    mainFrame.handleNetworkException(ex);
                }
            }
        };
        worker.execute();
    }

    private void cancelReservationAsync() {
        if (selectedReservationId == null) {
            JOptionPane.showMessageDialog(this, "Sélectionnez une réservation à annuler.",
                    "Information", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        int id = selectedReservationId;
        SwingWorker<Response, Void> worker = new SwingWorker<>() {
            @Override
            protected Response doInBackground() throws Exception {
                return client.cancelReservation(id);
            }

            @Override
            protected void done() {
                try {
                    Response resp = get();
                    JOptionPane.showMessageDialog(ReservationPanel.this, resp.getMessage(),
                            resp.isSuccess() ? "Annulation" : "Erreur",
                            resp.isSuccess() ? JOptionPane.INFORMATION_MESSAGE : JOptionPane.ERROR_MESSAGE);
                    if (resp.isSuccess()) {
                        refreshDataAsync();
                        mainFrame.refreshDashboard();
                    }
                } catch (Exception ex) {
                    mainFrame.handleNetworkException(ex);
                }
            }
        };
        worker.execute();
    }

    private void deleteReservationAsync() {
        if (selectedReservationId == null) {
            JOptionPane.showMessageDialog(this, "Sélectionnez une réservation à supprimer.",
                    "Information", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this,
                "Supprimer définitivement la réservation #" + selectedReservationId + " ?",
                "Confirmation", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }
        int id = selectedReservationId;
        SwingWorker<Response, Void> worker = new SwingWorker<>() {
            @Override
            protected Response doInBackground() throws Exception {
                return client.deleteReservation(id);
            }

            @Override
            protected void done() {
                try {
                    Response resp = get();
                    if (resp.isSuccess()) {
                        clearForm();
                        refreshDataAsync();
                        mainFrame.refreshDashboard();
                    }
                    JOptionPane.showMessageDialog(ReservationPanel.this, resp.getMessage());
                } catch (Exception ex) {
                    mainFrame.handleNetworkException(ex);
                }
            }
        };
        worker.execute();
    }

    private void exportCsv() {
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new File("reservations_export.csv"));
        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            File target = chooser.getSelectedFile();
            List<Reservation> snapshot = new ArrayList<>(currentReservations);
            SwingWorker<Void, Void> worker = new SwingWorker<>() {
                @Override
                protected Void doInBackground() throws Exception {
                    FileManager.exportReservationsToCSV(snapshot, target);
                    FileManager.log(currentUser.getEmail(), "EXPORT_CSV", "SUCCES (" + target.getName() + ")");
                    return null;
                }

                @Override
                protected void done() {
                    try {
                        get();
                        JOptionPane.showMessageDialog(ReservationPanel.this,
                                "Export CSV réussi :\n" + target.getAbsolutePath(),
                                "Export CSV", JOptionPane.INFORMATION_MESSAGE);
                    } catch (Exception ex) {
                        JOptionPane.showMessageDialog(ReservationPanel.this,
                                "Erreur export CSV : " + ex.getMessage(),
                                "Erreur", JOptionPane.ERROR_MESSAGE);
                    }
                }
            };
            worker.execute();
        }
    }

    private void saveBinary() {
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new File("reservations_backup.ser"));
        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            File target = chooser.getSelectedFile();
            List<Reservation> snapshot = new ArrayList<>(currentReservations);
            SwingWorker<Void, Void> worker = new SwingWorker<>() {
                @Override
                protected Void doInBackground() throws Exception {
                    FileManager.saveReservationsBinary(snapshot, target);
                    FileManager.log(currentUser.getEmail(), "SAVE_BINARY", "SUCCES (" + target.getName() + ")");
                    return null;
                }

                @Override
                protected void done() {
                    try {
                        get();
                        JOptionPane.showMessageDialog(ReservationPanel.this,
                                "Sauvegarde binaire réussie :\n" + target.getAbsolutePath(),
                                "Sérialisation Binaire", JOptionPane.INFORMATION_MESSAGE);
                    } catch (Exception ex) {
                        JOptionPane.showMessageDialog(ReservationPanel.this,
                                "Erreur sauvegarde binaire : " + ex.getMessage(),
                                "Erreur", JOptionPane.ERROR_MESSAGE);
                    }
                }
            };
            worker.execute();
        }
    }

    private void loadBinary() {
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new File("reservations_backup.ser"));
        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            File source = chooser.getSelectedFile();
            SwingWorker<List<Reservation>, Void> worker = new SwingWorker<>() {
                @Override
                protected List<Reservation> doInBackground() throws Exception {
                    List<Reservation> loaded = FileManager.loadReservationsBinary(source);
                    FileManager.log(currentUser.getEmail(), "LOAD_BINARY",
                            "SUCCES (" + loaded.size() + " réservations lues)");
                    return loaded;
                }

                @Override
                protected void done() {
                    try {
                        List<Reservation> loaded = get();
                        DefaultTableModel model = new DefaultTableModel(
                                new String[]{"ID", "Utilisateur", "Salle", "Date", "Début", "Fin", "Motif", "Statut"}, 0);
                        for (Reservation r : loaded) {
                            model.addRow(new Object[]{
                                    r.getId(),
                                    r.getNomUtilisateur(),
                                    r.getNomSalle(),
                                    r.getDate(),
                                    r.getHeureDebut(),
                                    r.getHeureFin(),
                                    r.getMotif(),
                                    r.getStatut()
                            });
                        }
                        JTable preview = new JTable(model);
                        UiTheme.styleTable(preview);
                        preview.getColumnModel().getColumn(7).setCellRenderer(new UiTheme.StatusBadgeRenderer());
                        JScrollPane pane = UiTheme.createCleanScrollPane(preview);
                        pane.setPreferredSize(new Dimension(780, 340));
                        JOptionPane.showMessageDialog(ReservationPanel.this, pane,
                                "Réservations lues depuis " + source.getName() + " (" + loaded.size() + ")",
                                JOptionPane.INFORMATION_MESSAGE);
                    } catch (Exception ex) {
                        JOptionPane.showMessageDialog(ReservationPanel.this,
                                "Erreur lecture fichier binaire : " + ex.getMessage(),
                                "Erreur", JOptionPane.ERROR_MESSAGE);
                    }
                }
            };
            worker.execute();
        }
    }

    private void showLogsDialog() {
        SwingWorker<String, Void> worker = new SwingWorker<>() {
            @Override
            protected String doInBackground() throws Exception {
                return FileManager.readLogs();
            }

            @Override
            protected void done() {
                try {
                    String logs = get();
                    JTextArea area = new JTextArea(logs, 20, 78);
                    area.setEditable(false);
                    area.setBackground(UiTheme.SIDEBAR_BG);
                    area.setForeground(UiTheme.SIDEBAR_TEXT);
                    area.setCaretColor(UiTheme.PRIMARY_LIGHT);
                    area.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
                    area.setFont(new Font("Consolas", Font.PLAIN, 12));
                    JOptionPane.showMessageDialog(ReservationPanel.this, new JScrollPane(area),
                            "Journal des opérations (logs.txt)", JOptionPane.INFORMATION_MESSAGE);
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(ReservationPanel.this,
                            "Erreur lecture logs.txt : " + ex.getMessage(),
                            "Erreur", JOptionPane.ERROR_MESSAGE);
                }
            }
        };
        worker.execute();
    }

    private Reservation buildReservationFromForm(boolean isUpdate) {
        Salle salle = (Salle) salleCombo.getSelectedItem();
        if (salle == null) {
            JOptionPane.showMessageDialog(this, "Veuillez sélectionner une salle.");
            return null;
        }
        String date = dateField.getText().trim();
        String debut = heureDebutField.getText().trim();
        String fin = heureFinField.getText().trim();
        String motif = motifField.getText().trim();
        String statut = (String) statutCombo.getSelectedItem();

        if (motif.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Le motif est obligatoire.");
            return null;
        }

        Reservation r = new Reservation();
        if (isUpdate && selectedReservationId != null) {
            r.setId(selectedReservationId);
        }
        r.setIdUtilisateur(currentUser.getId());
        r.setIdSalle(salle.getId());
        r.setDate(date);
        r.setHeureDebut(debut);
        r.setHeureFin(fin);
        r.setMotif(motif);
        r.setStatut(statut);
        return r;
    }

    private void updateTable(List<Reservation> reservations) {
        currentReservations = reservations != null ? reservations : new ArrayList<>();
        tableModel.setRowCount(0);
        for (Reservation r : currentReservations) {
            tableModel.addRow(new Object[]{
                    r.getId(),
                    r.getNomUtilisateur() != null ? r.getNomUtilisateur() : ("User #" + r.getIdUtilisateur()),
                    r.getNomSalle() != null ? r.getNomSalle() : ("Salle #" + r.getIdSalle()),
                    r.getDate(),
                    r.getHeureDebut(),
                    r.getHeureFin(),
                    r.getMotif(),
                    r.getStatut()
            });
        }
    }

    private void populateFormFromSelectedRow() {
        int row = table.getSelectedRow();
        if (row < 0 || row >= currentReservations.size()) {
            return;
        }
        Reservation r = currentReservations.get(row);
        selectedReservationId = r.getId();
        selectSalleById(r.getIdSalle());
        dateField.setText(r.getDate());
        heureDebutField.setText(r.getHeureDebut());
        heureFinField.setText(r.getHeureFin());
        motifField.setText(r.getMotif());
        statutCombo.setSelectedItem(r.getStatut());
    }

    private void selectSalleById(int idSalle) {
        for (int i = 0; i < currentSalles.size(); i++) {
            if (currentSalles.get(i).getId() == idSalle) {
                salleCombo.setSelectedIndex(i);
                break;
            }
        }
    }

    private void clearForm() {
        selectedReservationId = null;
        table.clearSelection();
        motifField.setText("");
        statutCombo.setSelectedIndex(0);
    }
}

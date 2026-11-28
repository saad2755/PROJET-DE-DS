package ui;

import client.ReservationClient;
import network.Response;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Tableau de bord moderne affichant les indicateurs clés, un graphique d'occupation
 * et le détail des réservations par salle.
 */
public class DashboardPanel extends JPanel {
    private final ReservationClient client;
    private final MainFrame mainFrame;

    private final JLabel lblTotalSalles = new JLabel("0");
    private final JLabel lblSallesDispo = new JLabel("0");
    private final JLabel lblTotalRes = new JLabel("0");
    private final JLabel lblConfirmees = new JLabel("0");
    private final JLabel lblEnAttente = new JLabel("0");
    private final JLabel lblAnnulees = new JLabel("0");

    private final DefaultTableModel tableModel = new DefaultTableModel(
            new String[]{"Salle", "Type", "Capacité", "Disponibilité", "Réservations actives"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final RoomUsageChartPanel chartPanel = new RoomUsageChartPanel();

    public DashboardPanel(ReservationClient client, MainFrame mainFrame) {
        this.client = client;
        this.mainFrame = mainFrame;
        setLayout(new BorderLayout(14, 14));
        setBackground(UiTheme.BG);
        setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));
        initUi();
    }

    private void initUi() {
        // Grille KPI (2 lignes x 3 colonnes)
        JPanel cardsGrid = new JPanel(new GridLayout(2, 3, 14, 14));
        cardsGrid.setOpaque(false);
        cardsGrid.add(createKpiCard("Total des salles", "Parc enregistré", lblTotalSalles, UiTheme.PRIMARY));
        cardsGrid.add(createKpiCard("Salles disponibles", "Ouvertes à la réservation", lblSallesDispo, UiTheme.SUCCESS));
        cardsGrid.add(createKpiCard("Total réservations", "Volume global", lblTotalRes, UiTheme.ACCENT_INDIGO));
        cardsGrid.add(createKpiCard("Confirmées", "Créneaux validés", lblConfirmees, UiTheme.PRIMARY_DARK));
        cardsGrid.add(createKpiCard("En attente", "En cours de validation", lblEnAttente, UiTheme.WARNING));
        cardsGrid.add(createKpiCard("Annulées", "Créneaux libérés", lblAnnulees, UiTheme.DANGER));
        add(cardsGrid, BorderLayout.NORTH);

        // Centre : Tableau à gauche + Graphique d'occupation à droite
        JPanel centerSplit = new JPanel(new GridBagLayout());
        centerSplit.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.BOTH;
        gbc.gridy = 0;
        gbc.weighty = 1.0;

        // Carte Tableau
        UiTheme.RoundedPanel tableCard = new UiTheme.RoundedPanel(new BorderLayout(0, 12));
        tableCard.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));
        tableCard.add(UiTheme.createSectionHeader("Répartition par salle", "Vue synthétique des capacités"), BorderLayout.NORTH);

        JTable statsTable = new JTable(tableModel);
        UiTheme.styleTable(statsTable);
        statsTable.getColumnModel().getColumn(0).setPreferredWidth(120);
        statsTable.getColumnModel().getColumn(1).setPreferredWidth(92);
        statsTable.getColumnModel().getColumn(2).setPreferredWidth(84);
        statsTable.getColumnModel().getColumn(3).setPreferredWidth(112);
        statsTable.getColumnModel().getColumn(3).setCellRenderer(new UiTheme.StatusBadgeRenderer());
        statsTable.getColumnModel().getColumn(4).setPreferredWidth(160);
        tableCard.add(UiTheme.createCleanScrollPane(statsTable), BorderLayout.CENTER);

        gbc.gridx = 0;
        gbc.weightx = 0.67;
        gbc.insets = new Insets(0, 0, 0, 14);
        centerSplit.add(tableCard, gbc);

        // Carte Graphique
        UiTheme.RoundedPanel chartCard = new UiTheme.RoundedPanel(new BorderLayout(0, 12));
        chartCard.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));
        chartCard.add(UiTheme.createSectionHeader("Activité par salle", "Réservations actives"), BorderLayout.NORTH);
        chartCard.add(chartPanel, BorderLayout.CENTER);

        gbc.gridx = 1;
        gbc.weightx = 0.33;
        gbc.insets = new Insets(0, 0, 0, 0);
        centerSplit.add(chartCard, gbc);

        add(centerSplit, BorderLayout.CENTER);
    }

    private JPanel createKpiCard(String titleText, String subtitleText, JLabel valueLabel, Color accent) {
        UiTheme.RoundedPanel card = new UiTheme.RoundedPanel(new BorderLayout(8, 8));
        card.setTopAccentColor(accent);
        card.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        JLabel title = new JLabel(titleText);
        title.setFont(new Font("Segoe UI", Font.BOLD, 13));
        title.setForeground(UiTheme.TEXT_PRIMARY);

        JLabel dot = new JLabel("●");
        dot.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        dot.setForeground(accent);
        top.add(title, BorderLayout.WEST);
        top.add(dot, BorderLayout.EAST);

        valueLabel.setFont(UiTheme.KPI_FONT);
        valueLabel.setForeground(accent);

        JLabel sub = new JLabel(subtitleText);
        sub.setFont(UiTheme.SMALL_FONT);
        sub.setForeground(UiTheme.TEXT_MUTED);

        card.add(top, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        card.add(sub, BorderLayout.SOUTH);
        return card;
    }

    public void loadStatsAsync() {
        SwingWorker<Response, Void> worker = new SwingWorker<>() {
            @Override
            protected Response doInBackground() throws Exception {
                return client.getStats();
            }

            @Override
            @SuppressWarnings("unchecked")
            protected void done() {
                try {
                    Response resp = get();
                    if (!resp.isSuccess()) {
                        JOptionPane.showMessageDialog(DashboardPanel.this, resp.getMessage(),
                                "Erreur", JOptionPane.ERROR_MESSAGE);
                        return;
                    }
                    Map<String, Object> stats = (Map<String, Object>) resp.getData();
                    lblTotalSalles.setText(String.valueOf(stats.getOrDefault("totalSalles", 0)));
                    lblSallesDispo.setText(String.valueOf(stats.getOrDefault("sallesDisponibles", 0)));
                    lblTotalRes.setText(String.valueOf(stats.getOrDefault("totalReservations", 0)));
                    lblConfirmees.setText(String.valueOf(stats.getOrDefault("reservationsConfirmees", 0)));
                    lblEnAttente.setText(String.valueOf(stats.getOrDefault("reservationsEnAttente", 0)));
                    lblAnnulees.setText(String.valueOf(stats.getOrDefault("reservationsAnnulees", 0)));

                    tableModel.setRowCount(0);
                    List<String[]> rows = (List<String[]>) stats.get("reservationsParSalle");
                    if (rows != null) {
                        for (String[] row : rows) {
                            tableModel.addRow(row);
                        }
                        chartPanel.setData(rows);
                    } else {
                        chartPanel.setData(new ArrayList<>());
                    }
                } catch (Exception ex) {
                    mainFrame.handleNetworkException(ex);
                }
            }
        };
        worker.execute();
    }

    /**
     * Mini-graphique à barres horizontales peint en Java2D représentant les réservations actives par salle.
     */
    private static class RoomUsageChartPanel extends JPanel {
        private List<String[]> rows = new ArrayList<>();

        RoomUsageChartPanel() {
            setOpaque(false);
        }

        void setData(List<String[]> rows) {
            this.rows = rows != null ? new ArrayList<>(rows) : new ArrayList<>();
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            if (rows.isEmpty()) {
                g2.setFont(UiTheme.BODY_FONT);
                g2.setColor(UiTheme.TEXT_MUTED);
                g2.drawString("Aucune donnée statistique.", 12, 28);
                g2.dispose();
                return;
            }

            int maxVal = 1;
            for (String[] r : rows) {
                try {
                    maxVal = Math.max(maxVal, Integer.parseInt(r[4]));
                } catch (Exception ignored) {
                }
            }

            int w = getWidth();
            int y = 6;
            int barSpacing = Math.min(42, Math.max(30, (getHeight() - 10) / Math.max(1, rows.size())));
            int maxItems = Math.min(rows.size(), Math.max(1, (getHeight() - 6) / barSpacing));
            Color[] palette = {
                    UiTheme.PRIMARY,
                    UiTheme.ACCENT_INDIGO,
                    UiTheme.PRIMARY_LIGHT,
                    UiTheme.SUCCESS,
                    UiTheme.WARNING,
                    UiTheme.ACCENT_VIOLET
            };

            for (int i = 0; i < maxItems; i++) {
                String[] r = rows.get(i);
                String name = r[0];
                int count = 0;
                try {
                    count = Integer.parseInt(r[4]);
                } catch (Exception ignored) {
                }
                boolean dispo = "Disponible".equalsIgnoreCase(r[3]);

                // Libellé salle + compteur
                g2.setFont(new Font("Segoe UI", Font.BOLD, 12));
                g2.setColor(UiTheme.TEXT_PRIMARY);
                g2.drawString(name, 2, y + 12);

                String countStr = count + (count > 1 ? " rés." : " rés.");
                g2.setFont(UiTheme.SMALL_FONT);
                g2.setColor(UiTheme.TEXT_MUTED);
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(countStr, w - fm.stringWidth(countStr) - 4, y + 12);

                // Piste de barre
                int trackY = y + 20;
                int trackW = Math.max(40, w - 6);
                int trackH = 10;
                g2.setColor(new Color(226, 232, 240));
                g2.fill(new RoundRectangle2D.Double(2, trackY, trackW, trackH, trackH, trackH));

                if (count > 0) {
                    int fillW = Math.max(12, (int) Math.round((count / (double) maxVal) * trackW));
                    Color barColor = dispo ? palette[i % palette.length] : UiTheme.TEXT_MUTED;
                    g2.setColor(barColor);
                    g2.fill(new RoundRectangle2D.Double(2, trackY, fillW, trackH, trackH, trackH));
                }

                y += barSpacing;
            }
            g2.dispose();
        }
    }
}

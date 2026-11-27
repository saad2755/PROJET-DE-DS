package ui;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableCellRenderer;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;

/**
 * Système de design moderne (palette Slate & Emerald Studio) et composants Swing personnalisés.
 */
public final class UiTheme {
    // Palette principale (Slate & Emerald)
    public static final Color SIDEBAR_BG = new Color(15, 23, 42);
    public static final Color SIDEBAR_SURFACE = new Color(30, 41, 59);
    public static final Color SIDEBAR_HOVER = new Color(51, 65, 85);
    public static final Color SIDEBAR_TEXT = new Color(241, 245, 249);
    public static final Color SIDEBAR_MUTED = new Color(148, 163, 184);

    public static final Color PRIMARY = new Color(13, 148, 136);
    public static final Color PRIMARY_DARK = new Color(15, 118, 110);
    public static final Color PRIMARY_LIGHT = new Color(20, 184, 166);
    public static final Color PRIMARY_SOFT = new Color(204, 251, 241);
    public static final Color ACCENT_INDIGO = new Color(79, 70, 229);
    public static final Color ACCENT_VIOLET = new Color(109, 40, 217);

    public static final Color BG = new Color(241, 245, 249);
    public static final Color CARD_BG = Color.WHITE;
    public static final Color CARD_BORDER = new Color(226, 232, 240);
    public static final Color INPUT_BORDER = new Color(203, 213, 225);
    public static final Color TABLE_ALT_ROW = new Color(248, 250, 252);
    public static final Color TABLE_SELECT_BG = new Color(204, 251, 241);
    public static final Color TABLE_SELECT_FG = new Color(15, 23, 42);

    public static final Color SUCCESS = new Color(22, 163, 74);
    public static final Color SUCCESS_BG = new Color(220, 252, 231);
    public static final Color SUCCESS_FG = new Color(21, 128, 61);

    public static final Color WARNING = new Color(217, 119, 6);
    public static final Color WARNING_BG = new Color(254, 243, 199);
    public static final Color WARNING_FG = new Color(180, 83, 9);

    public static final Color DANGER = new Color(220, 38, 38);
    public static final Color DANGER_BG = new Color(254, 226, 226);
    public static final Color DANGER_FG = new Color(185, 28, 28);

    public static final Color TEXT_PRIMARY = new Color(15, 23, 42);
    public static final Color TEXT_MUTED = new Color(100, 116, 139);

    // Typographie
    public static final Font HERO_FONT = new Font("Segoe UI", Font.BOLD, 22);
    public static final Font TITLE_FONT = new Font("Segoe UI", Font.BOLD, 18);
    public static final Font SUBTITLE_FONT = new Font("Segoe UI", Font.BOLD, 13);
    public static final Font BODY_FONT = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font SMALL_FONT = new Font("Segoe UI", Font.PLAIN, 11);
    public static final Font BADGE_FONT = new Font("Segoe UI", Font.BOLD, 11);
    public static final Font KPI_FONT = new Font("Segoe UI", Font.BOLD, 28);

    private UiTheme() {
    }

    public static void applyLookAndFeel() {
        System.setProperty("awt.useSystemAAFontSettings", "on");
        System.setProperty("swing.aatext", "true");
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
        }
        UIManager.put("Panel.background", BG);
        UIManager.put("OptionPane.background", CARD_BG);
        UIManager.put("OptionPane.messageFont", BODY_FONT);
        UIManager.put("OptionPane.buttonFont", SUBTITLE_FONT);
        UIManager.put("Label.font", BODY_FONT);
        UIManager.put("CheckBox.font", BODY_FONT);
        UIManager.put("TextField.font", BODY_FONT);
        UIManager.put("PasswordField.font", BODY_FONT);
        UIManager.put("ComboBox.font", BODY_FONT);
    }

    /**
     * Crée un bouton moderne avec coins arrondis, effet de survol et état désactivé propre.
     */
    public static JButton createStyledButton(String text, Color bg) {
        return new RoundedButton(text, bg, Color.WHITE, false);
    }

    /**
     * Crée un bouton secondaire contour (outline) pour les actions auxiliaires.
     */
    public static JButton createOutlineButton(String text, Color accent) {
        return new RoundedButton(text, CARD_BG, accent, true);
    }

    public enum NavIcon {
        DASHBOARD, RESERVATIONS, ROOMS
    }

    /**
     * Crée un bouton de navigation pour la barre latérale sombre avec icône vectorielle.
     */
    public static SidebarButton createSidebarButton(String text, NavIcon iconType) {
        return new SidebarButton(text, iconType);
    }

    public static void styleTextField(JTextField field) {
        field.setFont(BODY_FONT);
        field.setForeground(TEXT_PRIMARY);
        field.setBackground(Color.WHITE);
        field.setCaretColor(PRIMARY_DARK);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(INPUT_BORDER, 1, true),
                BorderFactory.createEmptyBorder(6, 10, 6, 10)
        ));
    }

    public static void styleComboBox(JComboBox<?> combo) {
        combo.setFont(BODY_FONT);
        combo.setBackground(Color.WHITE);
        combo.setForeground(TEXT_PRIMARY);
        Dimension pref = combo.getPreferredSize();
        combo.setPreferredSize(new Dimension(Math.max(pref.width, 130), 32));
    }

    /**
     * Applique un style moderne (lignes aérées, zébrage subtil, en-tête épuré) à un JTable.
     */
    public static void styleTable(JTable table) {
        table.setRowHeight(34);
        table.setFont(BODY_FONT);
        table.setForeground(TEXT_PRIMARY);
        table.setBackground(Color.WHITE);
        table.setSelectionBackground(TABLE_SELECT_BG);
        table.setSelectionForeground(TABLE_SELECT_FG);
        table.setShowVerticalLines(false);
        table.setShowHorizontalLines(true);
        table.setGridColor(CARD_BORDER);
        table.setIntercellSpacing(new Dimension(0, 1));
        table.setFillsViewportHeight(true);
        table.setRowMargin(0);

        JTableHeader header = table.getTableHeader();
        header.setFont(new Font("Segoe UI", Font.BOLD, 12));
        header.setReorderingAllowed(false);
        header.setPreferredSize(new Dimension(header.getPreferredSize().width, 38));
        header.setDefaultRenderer(new ModernHeaderRenderer(header.getDefaultRenderer()));

        table.setDefaultRenderer(Object.class, new ZebraCellRenderer());
    }

    /**
     * Crée un JScrollPane sans bordure brute pour s'intégrer dans une carte arrondie.
     */
    public static JScrollPane createCleanScrollPane(Component view) {
        JScrollPane sp = new JScrollPane(view);
        sp.setBorder(BorderFactory.createLineBorder(CARD_BORDER, 1));
        sp.getViewport().setBackground(Color.WHITE);
        return sp;
    }

    /**
     * Crée un en-tête de section interne (titre + sous-titre optionnel).
     */
    public static JPanel createSectionHeader(String title, String subtitle) {
        JPanel p = new JPanel(new BorderLayout(4, 2));
        p.setOpaque(false);
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, CARD_BORDER),
                BorderFactory.createEmptyBorder(0, 0, 10, 0)
        ));
        JLabel t = new JLabel(title);
        t.setFont(SUBTITLE_FONT);
        t.setForeground(TEXT_PRIMARY);
        p.add(t, BorderLayout.WEST);

        if (subtitle != null && !subtitle.isBlank()) {
            JLabel s = new JLabel(subtitle);
            s.setFont(SMALL_FONT);
            s.setForeground(TEXT_MUTED);
            s.setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 6));
            p.add(s, BorderLayout.EAST);
        }
        return p;
    }

    /**
     * Génère une icône vectorielle géométrique pour l'application (aucune ressource externe requise).
     */
    public static Image createAppIconImage(int size) {
        BufferedImage img = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = img.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        GradientPaint gp = new GradientPaint(0, 0, PRIMARY_LIGHT, size, size, PRIMARY_DARK);
        g2.setPaint(gp);
        g2.fill(new RoundRectangle2D.Double(0, 0, size, size, size * 0.28, size * 0.28));

        // Motif calendrier / grille de salle minimaliste
        g2.setColor(Color.WHITE);
        int pad = Math.max(4, size / 5);
        int box = size - 2 * pad;
        g2.setStroke(new BasicStroke(Math.max(1.8f, size / 14f), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.drawRoundRect(pad, pad + size / 10, box, box - size / 10, size / 8, size / 8);
        g2.drawLine(pad, pad + size / 4, pad + box, pad + size / 4);

        // Anneaux du haut
        int ringY1 = pad;
        int ringY2 = pad + size / 7;
        g2.drawLine(pad + box / 3, ringY1, pad + box / 3, ringY2);
        g2.drawLine(pad + (2 * box) / 3, ringY1, pad + (2 * box) / 3, ringY2);

        // Coche de validation
        int cx = size / 2;
        int cy = pad + (int) (box * 0.62);
        g2.drawLine(cx - box / 5, cy, cx - box / 14, cy + box / 7);
        g2.drawLine(cx - box / 14, cy + box / 7, cx + box / 4, cy - box / 7);

        g2.dispose();
        return img;
    }

    public static Color blend(Color c1, Color c2, float ratio) {
        float ir = 1f - ratio;
        int r = Math.min(255, Math.max(0, Math.round(c1.getRed() * ir + c2.getRed() * ratio)));
        int g = Math.min(255, Math.max(0, Math.round(c1.getGreen() * ir + c2.getGreen() * ratio)));
        int b = Math.min(255, Math.max(0, Math.round(c1.getBlue() * ir + c2.getBlue() * ratio)));
        return new Color(r, g, b);
    }

    // ==================== COMPOSANTS PERSONNALISÉS ====================

    /**
     * Panneau carte avec coins arrondis, ombre douce / bordure et barre d'accentuation optionnelle.
     */
    public static class RoundedPanel extends JPanel {
        private final int radius;
        private Color borderColor = CARD_BORDER;
        private Color topAccentColor = null;

        public RoundedPanel(LayoutManager layout) {
            this(layout, 14);
        }

        public RoundedPanel(LayoutManager layout, int radius) {
            super(layout);
            this.radius = radius;
            setOpaque(false);
            setBackground(CARD_BG);
        }

        public void setBorderColor(Color borderColor) {
            this.borderColor = borderColor;
            repaint();
        }

        public void setTopAccentColor(Color topAccentColor) {
            this.topAccentColor = topAccentColor;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();

            // Fond arrondi
            g2.setColor(getBackground());
            g2.fill(new RoundRectangle2D.Double(0, 0, w - 1, h - 1, radius, radius));

            // Barre d'accentuation supérieure optionnelle
            if (topAccentColor != null) {
                Shape oldClip = g2.getClip();
                g2.setClip(new RoundRectangle2D.Double(0, 0, w - 1, h - 1, radius, radius));
                g2.setColor(topAccentColor);
                g2.fillRect(0, 0, w, 4);
                g2.setClip(oldClip);
            }

            // Bordure fine
            if (borderColor != null) {
                g2.setColor(borderColor);
                g2.setStroke(new BasicStroke(1f));
                g2.draw(new RoundRectangle2D.Double(0.5, 0.5, w - 2, h - 2, radius, radius));
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    /**
     * Bouton arrondi moderne avec gestion des états hover, pressed et disabled.
     */
    private static class RoundedButton extends JButton {
        private final Color baseBg;
        private final Color baseFg;
        private final boolean outline;
        private boolean hovered = false;
        private boolean pressed = false;

        RoundedButton(String text, Color bg, Color fg, boolean outline) {
            super(text);
            this.baseBg = bg;
            this.baseFg = fg;
            this.outline = outline;

            setFont(new Font("Segoe UI", Font.BOLD, 12));
            setForeground(fg);
            setFocusPainted(false);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    hovered = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    hovered = false;
                    pressed = false;
                    repaint();
                }

                @Override
                public void mousePressed(MouseEvent e) {
                    pressed = true;
                    repaint();
                }

                @Override
                public void mouseReleased(MouseEvent e) {
                    pressed = false;
                    repaint();
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();
            Color fill;
            Color fgColor = baseFg;
            Color stroke = null;

            if (!isEnabled()) {
                fill = new Color(226, 232, 240);
                fgColor = new Color(148, 163, 184);
                if (outline) {
                    stroke = new Color(203, 213, 225);
                }
            } else if (outline) {
                fill = pressed ? blend(baseBg, baseFg, 0.16f)
                        : (hovered ? blend(baseBg, baseFg, 0.08f) : baseBg);
                stroke = pressed || hovered ? baseFg : INPUT_BORDER;
            } else {
                fill = pressed ? blend(baseBg, Color.BLACK, 0.18f)
                        : (hovered ? blend(baseBg, Color.BLACK, 0.10f) : baseBg);
            }

            g2.setColor(fill);
            g2.fill(new RoundRectangle2D.Double(0, 0, w - 1, h - 1, 10, 10));

            if (stroke != null) {
                g2.setColor(stroke);
                g2.setStroke(new BasicStroke(1.2f));
                g2.draw(new RoundRectangle2D.Double(0.5, 0.5, w - 2, h - 2, 10, 10));
            }

            setForeground(fgColor);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    /**
     * Bouton de navigation de la barre latérale avec icône Java2D vectorielle et indicateur actif en turquoise.
     */
    public static class SidebarButton extends JButton {
        private boolean active = false;
        private boolean hovered = false;
        private final NavIcon iconType;

        public SidebarButton(String text, NavIcon iconType) {
            super(text);
            this.iconType = iconType;

            setFont(new Font("Segoe UI", Font.BOLD, 13));
            setForeground(SIDEBAR_MUTED);
            setHorizontalAlignment(SwingConstants.LEFT);
            setFocusPainted(false);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setBorder(BorderFactory.createEmptyBorder(11, 44, 11, 14));
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    hovered = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    hovered = false;
                    repaint();
                }
            });
        }

        public void setActive(boolean active) {
            this.active = active;
            setForeground(active ? Color.WHITE : SIDEBAR_MUTED);
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();

            if (active) {
                g2.setColor(SIDEBAR_SURFACE);
                g2.fill(new RoundRectangle2D.Double(4, 2, w - 8, h - 4, 10, 10));
                g2.setColor(PRIMARY_LIGHT);
                g2.fill(new RoundRectangle2D.Double(4, 8, 4, h - 16, 4, 4));
                setForeground(Color.WHITE);
            } else if (hovered) {
                g2.setColor(new Color(30, 41, 59, 170));
                g2.fill(new RoundRectangle2D.Double(4, 2, w - 8, h - 4, 10, 10));
                setForeground(SIDEBAR_TEXT);
            } else {
                setForeground(SIDEBAR_MUTED);
            }

            // Dessin icône vectorielle 16x16 à gauche
            Color iconColor = active ? PRIMARY_LIGHT : (hovered ? SIDEBAR_TEXT : SIDEBAR_MUTED);
            g2.setColor(iconColor);
            g2.setStroke(new BasicStroke(1.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            int ix = 18;
            int iy = (h - 14) / 2;
            if (iconType == NavIcon.DASHBOARD) {
                g2.drawRoundRect(ix, iy, 6, 6, 2, 2);
                g2.drawRoundRect(ix + 8, iy, 6, 6, 2, 2);
                g2.drawRoundRect(ix, iy + 8, 6, 6, 2, 2);
                g2.drawRoundRect(ix + 8, iy + 8, 6, 6, 2, 2);
            } else if (iconType == NavIcon.RESERVATIONS) {
                g2.drawRoundRect(ix, iy + 1, 14, 13, 3, 3);
                g2.drawLine(ix, iy + 5, ix + 14, iy + 5);
                g2.drawLine(ix + 4, iy - 1, ix + 4, iy + 3);
                g2.drawLine(ix + 10, iy - 1, ix + 10, iy + 3);
            } else {
                g2.drawRoundRect(ix + 1, iy + 1, 12, 13, 2, 2);
                g2.drawLine(ix + 5, iy + 5, ix + 9, iy + 5);
                g2.drawLine(ix + 5, iy + 9, ix + 9, iy + 9);
            }

            g2.dispose();
            super.paintComponent(g);
        }
    }

    /**
     * En-tête de tableau moderne avec séparation basse douce.
     */
    private static class ModernHeaderRenderer implements TableCellRenderer {
        private final TableCellRenderer delegate;

        ModernHeaderRenderer(TableCellRenderer delegate) {
            this.delegate = delegate;
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                       boolean hasFocus, int row, int column) {
            Component c = delegate.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            if (c instanceof JLabel lbl) {
                lbl.setBackground(new Color(248, 250, 252));
                lbl.setForeground(new Color(71, 85, 105));
                lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
                lbl.setOpaque(true);
                lbl.setHorizontalAlignment(SwingConstants.LEFT);
                Border b = BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 0, 1, 0, INPUT_BORDER),
                        BorderFactory.createEmptyBorder(0, 10, 0, 10)
                );
                lbl.setBorder(b);
            }
            return c;
        }
    }

    /**
     * Cellule de tableau zébrée avec marge intérieure confortable.
     */
    public static class ZebraCellRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                       boolean hasFocus, int row, int column) {
            Component c = super.getTableCellRendererComponent(table, value, isSelected, false, row, column);
            if (!isSelected) {
                c.setBackground(row % 2 == 0 ? Color.WHITE : TABLE_ALT_ROW);
                c.setForeground(TEXT_PRIMARY);
            } else {
                c.setBackground(TABLE_SELECT_BG);
                c.setForeground(TABLE_SELECT_FG);
            }
            setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
            return c;
        }
    }

    /**
     * Renderer de badge/pilule colorée pour les statuts et disponibilités dans les JTable.
     */
    public static class StatusBadgeRenderer extends DefaultTableCellRenderer {
        private Color pillBg = CARD_BORDER;
        private Color pillFg = TEXT_PRIMARY;
        private boolean rowSelected = false;

        public StatusBadgeRenderer() {
            setHorizontalAlignment(SwingConstants.CENTER);
            setFont(BADGE_FONT);
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                       boolean hasFocus, int row, int column) {
            super.getTableCellRendererComponent(table, value, isSelected, false, row, column);
            this.rowSelected = isSelected;
            setBackground(isSelected ? TABLE_SELECT_BG : (row % 2 == 0 ? Color.WHITE : TABLE_ALT_ROW));

            String status = value == null ? "" : value.toString().trim();
            if ("CONFIRMEE".equalsIgnoreCase(status) || "Disponible".equalsIgnoreCase(status) || "Oui".equalsIgnoreCase(status)) {
                pillBg = SUCCESS_BG;
                pillFg = SUCCESS_FG;
            } else if ("EN_ATTENTE".equalsIgnoreCase(status)) {
                pillBg = WARNING_BG;
                pillFg = WARNING_FG;
            } else if ("ANNULEE".equalsIgnoreCase(status) || "Indisponible".equalsIgnoreCase(status) || "Non".equalsIgnoreCase(status)) {
                pillBg = DANGER_BG;
                pillFg = DANGER_FG;
            } else {
                pillBg = new Color(226, 232, 240);
                pillFg = TEXT_PRIMARY;
            }
            setForeground(pillFg);
            setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
            return this;
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            // Fond de ligne
            g2.setColor(rowSelected ? TABLE_SELECT_BG : getBackground());
            g2.fillRect(0, 0, getWidth(), getHeight());

            // Pilule centrée
            String text = getText();
            if (text != null && !text.isEmpty()) {
                FontMetrics fm = g2.getFontMetrics(getFont());
                int tw = fm.stringWidth(text);
                int pw = Math.min(getWidth() - 12, tw + 18);
                int ph = 22;
                int px = (getWidth() - pw) / 2;
                int py = (getHeight() - ph) / 2;

                g2.setColor(pillBg);
                g2.fill(new RoundRectangle2D.Double(px, py, pw, ph, ph, ph));
            }
            g2.dispose();
            setOpaque(false);
            super.paintComponent(g);
        }
    }
}

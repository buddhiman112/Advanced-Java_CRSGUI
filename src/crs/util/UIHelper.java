package crs.util;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import java.awt.*;

/**
 * Clean UI helper for consistent styling across CRS system
 */
public class UIHelper {

    //  COLORS

    public static final Color BG_COLOR = new Color(245, 245, 245);

    public static final Color TABLE_HEADER_COLOR = new Color(0, 102, 204);
    public static final Color TABLE_HEADER_TEXT = Color.WHITE;

    public static final Color TABLE_ROW_COLOR = Color.WHITE;
    public static final Color TABLE_ALT_ROW_COLOR = new Color(235, 235, 235);

    public static final Color TABLE_SELECTION_COLOR = new Color(180, 200, 240);

    public static final Color BUTTON_COLOR = new Color(220, 220, 220);
    public static final Color BUTTON_TEXT_COLOR = Color.BLACK;
    public static final Color BUTTON_BORDER_COLOR = new Color(80, 80, 80);

    // ===== FONTS =====

    public static final Font BODY_FONT = new Font("Arial", Font.PLAIN, 13);
    public static final Font LABEL_FONT = new Font("Arial", Font.BOLD, 13);
    public static final Font HEADING_FONT = new Font("Arial", Font.BOLD, 16);

    private UIHelper() {}

    // LOOK & FEEL

    public static void setLookAndFeel() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {}
    }

    //  BUTTON

    public static JButton createButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(BODY_FONT);
        btn.setBackground(BUTTON_COLOR);
        btn.setForeground(BUTTON_TEXT_COLOR);

        btn.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BUTTON_BORDER_COLOR, 1),
                BorderFactory.createEmptyBorder(5, 12, 5, 12)
        ));

        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(130, 35));

        btn.setOpaque(true);
        btn.setContentAreaFilled(true);

        return btn;
    }

    // ===== LABEL =====

    public static JLabel createLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(LABEL_FONT);
        return lbl;
    }

    // ===== TEXT FIELD =====

    public static JTextField createTextField(int columns) {
        JTextField tf = new JTextField(columns);
        tf.setFont(BODY_FONT);
        return tf;
    }

    public static JPasswordField createPasswordField(int columns) {
        JPasswordField pf = new JPasswordField(columns);
        pf.setFont(BODY_FONT);
        return pf;
    }

    // ===== TABLE STYLING (FULLY FIXED) =====

    public static void styleTable(JTable table) {

        // ===== BASE TABLE =====
        table.setFont(BODY_FONT);
        table.setRowHeight(28);
        table.setGridColor(new Color(200, 200, 200));
        table.setFillsViewportHeight(true);

        table.setForeground(Color.BLACK);
        table.setBackground(TABLE_ROW_COLOR);

        table.setSelectionBackground(TABLE_SELECTION_COLOR);
        table.setSelectionForeground(Color.BLACK);

        // ===== HEADER (FIXED PROPERLY) =====
        JTableHeader header = table.getTableHeader();
        header.setFont(LABEL_FONT);
        header.setPreferredSize(new Dimension(header.getWidth(), 32));

        header.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(
                    JTable table, Object value, boolean isSelected,
                    boolean hasFocus, int row, int column) {

                JLabel label = new JLabel(value == null ? "" : value.toString());
                label.setOpaque(true);

                label.setBackground(TABLE_HEADER_COLOR);
                label.setForeground(TABLE_HEADER_TEXT);

                label.setFont(LABEL_FONT);
                label.setHorizontalAlignment(JLabel.CENTER);

                label.setBorder(BorderFactory.createLineBorder(new Color(180, 180, 180)));

                return label;
            }
        });

        // ===== CELL RENDERER =====
        DefaultTableCellRenderer cellRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(
                    JTable t, Object value, boolean isSelected,
                    boolean hasFocus, int row, int column) {

                JLabel c = (JLabel) super.getTableCellRendererComponent(
                        t, value, isSelected, hasFocus, row, column);

                c.setForeground(Color.BLACK);
                c.setHorizontalAlignment(JLabel.CENTER);

                if (isSelected) {
                    c.setBackground(TABLE_SELECTION_COLOR);
                } else {
                    c.setBackground(row % 2 == 0
                            ? TABLE_ROW_COLOR
                            : TABLE_ALT_ROW_COLOR);
                }

                return c;
            }
        };

        table.setDefaultRenderer(Object.class, cellRenderer);

        // ===== COLUMN RESIZE =====
        table.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
    }

    // ===== PANEL =====

    public static JPanel createSectionPanel(String title) {
        JPanel panel = new JPanel();
        panel.setBackground(BG_COLOR);
        panel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createEtchedBorder(),
                title,
                0,
                0,
                LABEL_FONT
        ));
        return panel;
    }

    // ===== DIALOGS =====

    public static void showError(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Error", JOptionPane.ERROR_MESSAGE);
    }

    public static void showInfo(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Success", JOptionPane.INFORMATION_MESSAGE);
    }

    public static boolean showConfirm(Component parent, String message) {
        int result = JOptionPane.showConfirmDialog(
                parent, message, "Confirm", JOptionPane.YES_NO_OPTION);
        return result == JOptionPane.YES_OPTION;
    }
}
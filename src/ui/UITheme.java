package ui;

import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.plaf.basic.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public final class UITheme {
    public static final Color BG_NAVY = new Color(0x080E1A);
    public static final Color HEADER_BG = new Color(0x0E1729);
    public static final Color SURFACE_DARK = new Color(0x0D1628);
    public static final Color SURFACE_ALT = new Color(0x111D33);
    public static final Color SURFACE_HEADER = new Color(0x0E1729);
    public static final Color INPUT_BG = new Color(0x0D1628);
    public static final Color INPUT_BORDER = new Color(0x1E3A8A);
    public static final Color BORDER_SUBTLE = new Color(0x1E293B);
    public static final Color DIVIDER_COLOR = new Color(0x1E293B);

    public static final Color ELECTRIC_BLUE = new Color(0x0A84FF);
    public static final Color PRIMARY_BLUE = new Color(0x0A84FF);
    public static final Color PRIMARY_BLUE_HOVER = new Color(0x2563EB);
    public static final Color SECONDARY_BG = new Color(0x1E293B);
    public static final Color SECONDARY_HOVER = new Color(0x273549);
    public static final Color SECONDARY_BORDER = new Color(0x334155);

    public static final Color STATUS_RED = new Color(0xDC2626);
    public static final Color STATUS_RED_HOVER = new Color(0xB91C1C);
    public static final Color STATUS_RED_TEXT = new Color(0xF87171);
    public static final Color STATUS_GREEN = new Color(0x22C55E);
    public static final Color STATUS_GREEN_TEXT = new Color(0x4ADE80);
    public static final Color STATUS_BLUE_TEXT = new Color(0x60A5FA);
    public static final Color STATUS_AMBER = new Color(0xF59E0B);

    public static final Color ACCENT_YELLOW = new Color(0xFACC15);
    public static final Color TEXT_WHITE = Color.WHITE;
    public static final Color TEXT_LIGHT = new Color(0xE2E8F0);
    public static final Color TEXT_BODY_SOFT = new Color(0xCBD5E1);
    public static final Color TEXT_SLATE = new Color(0x94A3B8);
    public static final Color TEXT_PLACEHOLDER = new Color(0x64748B);
    public static final Color TABLE_SELECTION_BG = new Color(0x172A4D);

    public static final Font FONT_PORTAL_TITLE = new Font("Segoe UI", Font.BOLD, 26);
    public static final Font FONT_INTRO_BODY = new Font("Segoe UI", Font.PLAIN, 15);
    public static final Font FONT_METRIC_VALUE = new Font("Segoe UI", Font.BOLD, 18);
    public static final Font FONT_METRIC_LABEL = new Font("Segoe UI", Font.BOLD, 11);
    public static final Font FONT_BODY = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_BOLD = new Font("Segoe UI", Font.BOLD, 13);
    public static final Font FONT_TAB = new Font("Segoe UI", Font.BOLD, 13);
    public static final Font FONT_HELPER = new Font("Segoe UI", Font.PLAIN, 11);
    public static final Font FONT_BUTTON = new Font("Segoe UI", Font.BOLD, 12);

    public static final int DEFAULT_WINDOW_WIDTH = 1280;
    public static final int DEFAULT_WINDOW_HEIGHT = 720;
    public static final int MIN_WINDOW_WIDTH = 480;
    public static final int MIN_WINDOW_HEIGHT = 420;
    public static final int CORNER_ARC = 16;
    public static final int HEADER_LOGO_HEIGHT = 42;

    public static final String LOGIN_BG_ASSET = "/assets/login_bg.png";
    public static final String GYM_HERO_BG_ASSET = "/assets/gym_hero_bg.png";
    public static final String LOGO_HORIZONTAL_ASSET = "/assets/hussle_fitness_logo_horizontal.png";
    public static final String LOGO_STACKED_ASSET = "/assets/hussle_fitness_logo_stacked.png";

    private static final Map<String, BufferedImage> IMAGE_CACHE = new ConcurrentHashMap<>();

    private UITheme() {
    }

    public static void configureAdaptiveFrame(JFrame frame, String title) {
        configureWindow(frame, title);
    }

    public static void configureWindow(JFrame frame, String title) {
        frame.setTitle(title);
        frame.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        frame.setResizable(true);
        frame.setMinimumSize(new Dimension(MIN_WINDOW_WIDTH, MIN_WINDOW_HEIGHT));
        frame.getContentPane().setBackground(BG_NAVY);

        Rectangle maxBounds = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
        int restoredW = Math.min(DEFAULT_WINDOW_WIDTH, Math.max(MIN_WINDOW_WIDTH, (int) (maxBounds.width * 0.85)));
        int restoredH = Math.min(DEFAULT_WINDOW_HEIGHT, Math.max(MIN_WINDOW_HEIGHT, (int) (maxBounds.height * 0.85)));
        frame.setSize(restoredW, restoredH);
        frame.setLocationRelativeTo(null);
        frame.setExtendedState(JFrame.MAXIMIZED_BOTH);
    }

    public static void switchFrame(JFrame current, JFrame next) {
        if (current != null) {
            boolean maximized = (current.getExtendedState() & Frame.MAXIMIZED_BOTH) != 0;
            if (maximized) {
                next.setExtendedState(Frame.MAXIMIZED_BOTH);
            } else {
                next.setExtendedState(Frame.NORMAL);
                next.setBounds(current.getBounds());
            }
        }
        next.setVisible(true);
        if (current != null) {
            current.dispose();
        }
    }

    public static BufferedImage loadImage(Class<?> context, String resourcePath) {
        if (resourcePath == null || resourcePath.isBlank()) {
            return null;
        }
        return IMAGE_CACHE.computeIfAbsent(resourcePath, key -> {
            try {
                URL url = context != null ? context.getResource(key) : UITheme.class.getResource(key);
                if (url != null) {
                    return ImageIO.read(url);
                }
                String clean = key.startsWith("/") ? key.substring(1) : key;
                File srcFile = new File("src", clean);
                if (srcFile.isFile()) {
                    return ImageIO.read(srcFile);
                }
                File directFile = new File(clean);
                if (directFile.isFile()) {
                    return ImageIO.read(directFile);
                }
            } catch (IOException ignored) {
            }
            return null;
        });
    }

    public static JLabel createHeaderLogoLabel(Class<?> context, String assetPath, int targetHeight) {
        return createHeaderLogoLabel(context, assetPath, null, targetHeight);
    }

    public static JLabel createHeaderLogoLabel(Class<?> context, String primaryAsset, String fallbackAsset, int targetHeight) {
        BufferedImage img = loadImage(context, primaryAsset);
        if (img == null && fallbackAsset != null) {
            img = loadImage(context, fallbackAsset);
        }
        JLabel label = new JLabel();
        label.setOpaque(false);
        if (img != null && img.getHeight() > 0) {
            int scaledW = Math.max(1, (int) Math.round(img.getWidth() * (targetHeight / (double) img.getHeight())));
            Image scaled = img.getScaledInstance(scaledW, targetHeight, Image.SCALE_SMOOTH);
            label.setIcon(new ImageIcon(scaled));
        } else {
            label.setFont(new Font("Segoe UI", Font.BOLD | Font.ITALIC, 20));
            label.setText("<html><font color='#0A84FF'>HUSSLE</font> <font color='#FACC15'>FITNESS</font></html>");
        }
        return label;
    }

    public static JButton createPrimaryButton(String text) {
        return new FlatButton(text, PRIMARY_BLUE, PRIMARY_BLUE_HOVER, PRIMARY_BLUE, 150, 40);
    }

    public static JButton createPrimaryButton(String text, int width, int height) {
        return new FlatButton(text, PRIMARY_BLUE, PRIMARY_BLUE_HOVER, PRIMARY_BLUE, width, height);
    }

    public static JButton createSecondaryButton(String text) {
        return new FlatButton(text, SECONDARY_BG, SECONDARY_HOVER, SECONDARY_BORDER, 150, 40);
    }

    public static JButton createSecondaryButton(String text, int width, int height) {
        return new FlatButton(text, SECONDARY_BG, SECONDARY_HOVER, SECONDARY_BORDER, width, height);
    }

    public static JButton createDangerButton(String text) {
        return new FlatButton(text, STATUS_RED, STATUS_RED_HOVER, STATUS_RED, 150, 40);
    }

    public static JButton createDangerButton(String text, int width, int height) {
        return new FlatButton(text, STATUS_RED, STATUS_RED_HOVER, STATUS_RED, width, height);
    }

    public static JButton createLogoutButton() {
        return new FlatButton("LOGOUT", SECONDARY_BG, SECONDARY_HOVER, SECONDARY_BORDER, 112, 40);
    }

    public static void styleInput(JTextField field) {
        field.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        field.setBackground(INPUT_BG);
        field.setForeground(TEXT_WHITE);
        field.setCaretColor(ELECTRIC_BLUE);
        field.setOpaque(true);
        field.setBorder(new CompoundBorder(
                new LineBorder(INPUT_BORDER, 1, true),
                new EmptyBorder(7, 10, 7, 10)
        ));
    }

    public static void styleDarkTabbedPane(JTabbedPane tabs) {
        tabs.setOpaque(false);
        tabs.setBackground(BG_NAVY);
        tabs.setForeground(TEXT_WHITE);
        tabs.setFont(FONT_TAB);
        tabs.setUI(new DarkTabbedPaneUI());
    }

    public static void styleDarkComboBox(JComboBox<?> combo) {
        combo.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        combo.setForeground(TEXT_WHITE);
        combo.setBackground(INPUT_BG);
        combo.setOpaque(false);
        combo.setFocusable(true);
        combo.setPreferredSize(new Dimension(220, 40));
        combo.setUI(new DarkComboBoxUI());
        combo.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                JLabel lbl = (JLabel) super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                lbl.setFont(new Font("Segoe UI", Font.PLAIN, 14));
                lbl.setBorder(new EmptyBorder(6, 12, 6, 12));
                if (index == -1) {
                    lbl.setOpaque(false);
                    lbl.setForeground(TEXT_WHITE);
                } else {
                    lbl.setOpaque(true);
                    lbl.setBackground(isSelected ? TABLE_SELECTION_BG : INPUT_BG);
                    lbl.setForeground(isSelected ? TEXT_WHITE : TEXT_BODY_SOFT);
                }
                return lbl;
            }
        });
    }

    public static void styleDarkScrollPane(JScrollPane sp, boolean bordered) {
        if (sp == null) {
            return;
        }
        sp.setOpaque(false);
        sp.getViewport().setOpaque(true);
        sp.getViewport().setBackground(BG_NAVY);
        sp.setBorder(bordered ? new LineBorder(INPUT_BORDER, 1, true) : BorderFactory.createEmptyBorder());
        JScrollBar vsb = sp.getVerticalScrollBar();
        if (vsb != null) {
            vsb.setUnitIncrement(16);
            vsb.setUI(new FlatScrollBarUI());
            vsb.setPreferredSize(new Dimension(8, Integer.MAX_VALUE));
        }
        JScrollBar hsb = sp.getHorizontalScrollBar();
        if (hsb != null) {
            hsb.setUI(new FlatScrollBarUI());
            hsb.setPreferredSize(new Dimension(Integer.MAX_VALUE, 8));
        }
        JPanel corner = new JPanel();
        corner.setBackground(SURFACE_DARK);
        sp.setCorner(ScrollPaneConstants.UPPER_RIGHT_CORNER, corner);
    }

    public static void styleTransparentScrollPane(JScrollPane sp) {
        if (sp == null) {
            return;
        }
        styleDarkScrollPane(sp, false);
        sp.getViewport().setOpaque(false);
        sp.getViewport().setScrollMode(JViewport.SIMPLE_SCROLL_MODE);
        sp.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        sp.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED);
    }

    public static void styleDarkTable(JTable table, JScrollPane scrollPane, int statusColumnIndex) {
        table.setBackground(SURFACE_DARK);
        table.setForeground(TEXT_LIGHT);
        table.setFont(FONT_BODY);
        table.setRowHeight(38);
        table.setShowHorizontalLines(true);
        table.setShowVerticalLines(false);
        table.setGridColor(BORDER_SUBTLE);
        table.setIntercellSpacing(new Dimension(0, 1));
        table.setSelectionBackground(TABLE_SELECTION_BG);
        table.setSelectionForeground(TEXT_WHITE);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setFillsViewportHeight(true);

        JTableHeader header = table.getTableHeader();
        header.setReorderingAllowed(false);
        header.setPreferredSize(new Dimension(0, 40));
        header.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tbl, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                JLabel lbl = new JLabel(value != null ? value.toString().toUpperCase() : "");
                lbl.setOpaque(true);
                lbl.setBackground(SURFACE_HEADER);
                lbl.setForeground(TEXT_SLATE);
                lbl.setFont(new Font("Segoe UI", Font.BOLD, 11));
                lbl.setBorder(new CompoundBorder(
                        BorderFactory.createMatteBorder(0, 0, 1, 0, INPUT_BORDER),
                        new EmptyBorder(0, 12, 0, 12)
                ));
                return lbl;
            }
        });

        DefaultTableCellRenderer cellRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tbl, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(tbl, value, isSelected, false, row, column);
                lbl.setFont(FONT_BODY);
                lbl.setBorder(new EmptyBorder(0, 12, 0, 12));
                if (isSelected) {
                    lbl.setBackground(TABLE_SELECTION_BG);
                    lbl.setForeground(TEXT_WHITE);
                } else {
                    lbl.setBackground(row % 2 == 0 ? SURFACE_DARK : SURFACE_ALT);
                    lbl.setForeground(TEXT_LIGHT);
                }
                return lbl;
            }
        };

        for (int i = 0; i < table.getColumnCount(); i++) {
            if (i == statusColumnIndex) {
                table.getColumnModel().getColumn(i).setCellRenderer(new StatusBadgeCellRenderer());
            } else {
                table.getColumnModel().getColumn(i).setCellRenderer(cellRenderer);
            }
        }

        if (scrollPane != null) {
            styleDarkScrollPane(scrollPane, true);
            scrollPane.getViewport().setBackground(SURFACE_DARK);
        }
    }

    public static void showMessageDialog(Component parent, Object message, String title, int messageType) {
        DialogTheme.showMessage(parent, message, title, messageType);
    }

    public static int showConfirmDialog(Component parent, Object message, String title, int optionType) {
        return DialogTheme.showConfirm(parent, message, title, optionType);
    }

    public static int showConfirmDialog(Component parent, Object message, String title, int optionType, int messageType) {
        return DialogTheme.showConfirm(parent, message, title, optionType, messageType);
    }

    public static String showInputDialog(Component parent, Object message) {
        return DialogTheme.showInput(parent, message);
    }

    public static String showInputDialog(Component parent, Object message, Object initialValue) {
        return DialogTheme.showInput(parent, message, initialValue);
    }

    public static final class HeaderBarPanel extends JPanel {
        public HeaderBarPanel() {
            setBackground(HEADER_BG);
            setOpaque(true);
            setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_SUBTLE));
        }
    }

    public static class SolidCard extends JPanel {
        private final Color fillColor;
        private final Color borderColor;

        public SolidCard() {
            this(SURFACE_DARK, INPUT_BORDER);
        }

        public SolidCard(Color fillColor, Color borderColor) {
            this.fillColor = fillColor;
            this.borderColor = borderColor;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth();
            int h = getHeight();
            RoundRectangle2D shape = new RoundRectangle2D.Double(0.5, 0.5, w - 1, h - 1, CORNER_ARC, CORNER_ARC);
            g2.setColor(fillColor);
            g2.fill(shape);
            g2.setStroke(new BasicStroke(1f));
            g2.setColor(borderColor);
            g2.draw(shape);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    public static final class FlatButton extends JButton {
        private final Color fillColor;
        private final Color hoverColor;
        private final Color borderColor;
        private boolean hovered = false;

        public FlatButton(String text, Color fillColor, Color hoverColor, Color borderColor, int prefWidth, int prefHeight) {
            super(text);
            this.fillColor = fillColor;
            this.hoverColor = hoverColor;
            this.borderColor = borderColor;
            setFont(FONT_BUTTON);
            setForeground(TEXT_WHITE);
            setOpaque(false);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setPreferredSize(new Dimension(prefWidth, prefHeight));
            setMinimumSize(new Dimension(Math.min(100, prefWidth), prefHeight));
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

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();
            RoundRectangle2D shape = new RoundRectangle2D.Double(0.5, 0.5, w - 1, h - 1, CORNER_ARC, CORNER_ARC);
            g2.setColor(hovered ? hoverColor : fillColor);
            g2.fill(shape);

            g2.setStroke(new BasicStroke(1f));
            g2.setColor(borderColor);
            g2.draw(shape);

            g2.setFont(getFont());
            g2.setColor(getForeground());
            FontMetrics fm = g2.getFontMetrics();
            String text = getText() != null ? getText() : "";
            int tx = (w - fm.stringWidth(text)) / 2;
            int ty = (h - fm.getHeight()) / 2 + fm.getAscent();
            g2.drawString(text, tx, ty);
            g2.dispose();
        }
    }

    public static class DarkTextField extends JTextField {
        private final String placeholder;
        private final Border innerPadding = new EmptyBorder(7, 12, 7, 12);

        public DarkTextField(String placeholder) {
            this(placeholder, 40);
        }

        public DarkTextField(String placeholder, int height) {
            this.placeholder = placeholder != null ? placeholder : "";
            setOpaque(false);
            setForeground(TEXT_WHITE);
            setCaretColor(ELECTRIC_BLUE);
            setFont(new Font("Segoe UI", Font.PLAIN, 14));
            setPreferredSize(new Dimension(320, height));
            super.setBorder(innerPadding);
            addFocusListener(new FocusAdapter() {
                @Override
                public void focusGained(FocusEvent e) {
                    repaint();
                }

                @Override
                public void focusLost(FocusEvent e) {
                    repaint();
                }
            });
        }

        @Override
        public void setBorder(Border border) {
            super.setBorder(innerPadding);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();
            RoundRectangle2D shape = new RoundRectangle2D.Double(0.5, 0.5, w - 1, h - 1, CORNER_ARC, CORNER_ARC);
            g2.setColor(INPUT_BG);
            g2.fill(shape);

            g2.setStroke(new BasicStroke(1f));
            g2.setColor(isFocusOwner() ? ELECTRIC_BLUE : INPUT_BORDER);
            g2.draw(shape);
            g2.dispose();

            super.paintComponent(g);

            if (getText().isEmpty() && !placeholder.isEmpty() && !isFocusOwner()) {
                Graphics2D pg = (Graphics2D) g.create();
                pg.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                pg.setFont(getFont());
                pg.setColor(TEXT_PLACEHOLDER);
                Insets ins = getInsets();
                FontMetrics fm = pg.getFontMetrics();
                int ty = (h - fm.getHeight()) / 2 + fm.getAscent();
                pg.drawString(placeholder, ins.left, ty);
                pg.dispose();
            }
        }

        @Override
        protected void paintBorder(Graphics g) {
        }
    }

    public static class DarkPasswordField extends JPasswordField {
        private static final char BULLET = '\u2022';
        private final String placeholder;
        private final Border innerPadding = new EmptyBorder(7, 12, 7, 42);
        private boolean revealed = false;
        private boolean eyeHovered = false;

        public DarkPasswordField(String placeholder) {
            this(placeholder, 40);
        }

        public DarkPasswordField(String placeholder, int height) {
            this.placeholder = placeholder != null ? placeholder : "";
            setOpaque(false);
            setForeground(TEXT_WHITE);
            setCaretColor(ELECTRIC_BLUE);
            setFont(new Font("Segoe UI", Font.PLAIN, 14));
            setEchoChar(BULLET);
            setPreferredSize(new Dimension(320, height));
            super.setBorder(innerPadding);

            addFocusListener(new FocusAdapter() {
                @Override
                public void focusGained(FocusEvent e) {
                    repaint();
                }

                @Override
                public void focusLost(FocusEvent e) {
                    repaint();
                }
            });

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    if (e.getX() >= getWidth() - 38) {
                        revealed = !revealed;
                        setEchoChar(revealed ? (char) 0 : BULLET);
                        repaint();
                    }
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    if (eyeHovered) {
                        eyeHovered = false;
                        repaint();
                    }
                }
            });

            addMouseMotionListener(new MouseMotionAdapter() {
                @Override
                public void mouseMoved(MouseEvent e) {
                    boolean overEye = e.getX() >= getWidth() - 38;
                    if (overEye != eyeHovered) {
                        eyeHovered = overEye;
                        repaint();
                    }
                    setCursor(overEye
                            ? Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
                            : Cursor.getPredefinedCursor(Cursor.TEXT_CURSOR));
                }
            });
        }

        @Override
        public void setBorder(Border border) {
            super.setBorder(innerPadding);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();
            RoundRectangle2D shape = new RoundRectangle2D.Double(0.5, 0.5, w - 1, h - 1, CORNER_ARC, CORNER_ARC);
            g2.setColor(INPUT_BG);
            g2.fill(shape);

            g2.setStroke(new BasicStroke(1f));
            g2.setColor(isFocusOwner() ? ELECTRIC_BLUE : INPUT_BORDER);
            g2.draw(shape);
            g2.dispose();

            super.paintComponent(g);

            if (getPassword().length == 0 && !placeholder.isEmpty() && !isFocusOwner()) {
                Graphics2D pg = (Graphics2D) g.create();
                pg.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                pg.setFont(getFont());
                pg.setColor(TEXT_PLACEHOLDER);
                Insets ins = getInsets();
                FontMetrics fm = pg.getFontMetrics();
                int ty = (h - fm.getHeight()) / 2 + fm.getAscent();
                pg.drawString(placeholder, ins.left, ty);
                pg.dispose();
            }

            Color iconColor = (revealed || eyeHovered) ? ELECTRIC_BLUE : TEXT_SLATE;
            EyeIcon eyeIcon = new EyeIcon(revealed, iconColor);
            eyeIcon.paintIcon(this, g, w - 31, (h - eyeIcon.getIconHeight()) / 2);
        }

        @Override
        protected void paintBorder(Graphics g) {
        }
    }

    public static class DarkComboBoxUI extends BasicComboBoxUI {
        @Override
        protected JButton createArrowButton() {
            JButton btn = new JButton() {
                @Override
                protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(ELECTRIC_BLUE);
                    g2.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                    int cx = getWidth() / 2;
                    int cy = getHeight() / 2;
                    Path2D chevron = new Path2D.Double();
                    chevron.moveTo(cx - 5, cy - 2);
                    chevron.lineTo(cx, cy + 3);
                    chevron.lineTo(cx + 5, cy - 2);
                    g2.draw(chevron);
                    g2.dispose();
                }
            };
            btn.setOpaque(false);
            btn.setContentAreaFilled(false);
            btn.setBorderPainted(false);
            btn.setFocusPainted(false);
            btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            return btn;
        }

        @Override
        protected ComboPopup createPopup() {
            BasicComboPopup popup = new BasicComboPopup(comboBox) {
                @Override
                protected JScrollPane createScroller() {
                    JScrollPane scroller = super.createScroller();
                    styleDarkScrollPane(scroller, false);
                    scroller.getViewport().setBackground(INPUT_BG);
                    return scroller;
                }
            };
            popup.setBorder(new LineBorder(INPUT_BORDER, 1));
            popup.getList().setBackground(INPUT_BG);
            popup.getList().setForeground(TEXT_LIGHT);
            popup.getList().setSelectionBackground(TABLE_SELECTION_BG);
            popup.getList().setSelectionForeground(TEXT_WHITE);
            return popup;
        }

        @Override
        public void paint(Graphics g, JComponent c) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = c.getWidth();
            int h = c.getHeight();
            RoundRectangle2D shape = new RoundRectangle2D.Double(0.5, 0.5, w - 1, h - 1, CORNER_ARC, CORNER_ARC);
            g2.setColor(INPUT_BG);
            g2.fill(shape);
            g2.setStroke(new BasicStroke(1f));
            g2.setColor(comboBox.hasFocus() || isPopupVisible(comboBox) ? ELECTRIC_BLUE : INPUT_BORDER);
            g2.draw(shape);
            g2.dispose();

            Rectangle bounds = rectangleForCurrentValue();
            paintCurrentValue(g, bounds, false);
        }

        @Override
        public void paintCurrentValueBackground(Graphics g, Rectangle bounds, boolean hasFocus) {
        }
    }

    public static final class DarkTabbedPaneUI extends BasicTabbedPaneUI {
        @Override
        protected void installDefaults() {
            super.installDefaults();
            tabAreaInsets = new Insets(0, 0, 8, 0);
            contentBorderInsets = new Insets(0, 0, 0, 0);
            tabInsets = new Insets(10, 18, 10, 18);
            selectedTabPadInsets = new Insets(0, 0, 0, 0);
        }

        @Override
        protected void paintTabBackground(Graphics g, int tabPlacement, int tabIndex, int x, int y, int w, int h, boolean isSelected) {
        }

        @Override
        protected void paintTabBorder(Graphics g, int tabPlacement, int tabIndex, int x, int y, int w, int h, boolean isSelected) {
            if (isSelected) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setColor(ELECTRIC_BLUE);
                g2.fillRect(x + 8, y + h - 3, Math.max(0, w - 16), 3);
                g2.dispose();
            }
        }

        @Override
        protected void paintContentBorder(Graphics g, int tabPlacement, int selectedIndex) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setColor(BORDER_SUBTLE);
            int y = calculateTabAreaHeight(tabPlacement, runCount, maxTabHeight) - 1;
            g2.fillRect(0, y, tabPane.getWidth(), 1);
            g2.dispose();
        }

        @Override
        protected void paintFocusIndicator(Graphics g, int tabPlacement, Rectangle[] rects, int tabIndex, Rectangle iconRect, Rectangle textRect, boolean isSelected) {
        }

        @Override
        protected void paintText(Graphics g, int tabPlacement, Font font, FontMetrics metrics, int tabIndex, String title, Rectangle textRect, boolean isSelected) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g2.setFont(font);
            g2.setColor(isSelected ? TEXT_WHITE : TEXT_SLATE);
            g2.drawString(title, textRect.x, textRect.y + metrics.getAscent());
            g2.dispose();
        }
    }

    public static final class StatusBadgeCellRenderer extends DefaultTableCellRenderer {
        private String statusText = "";
        private boolean rowSelected = false;
        private int rowIndex = 0;

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
            this.statusText = value != null ? value.toString() : "";
            this.rowSelected = isSelected;
            this.rowIndex = row;
            setText("");
            setOpaque(true);
            setBackground(isSelected ? TABLE_SELECTION_BG : (row % 2 == 0 ? SURFACE_DARK : SURFACE_ALT));
            return this;
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            g2.setColor(rowSelected ? TABLE_SELECTION_BG : (rowIndex % 2 == 0 ? SURFACE_DARK : SURFACE_ALT));
            g2.fillRect(0, 0, getWidth(), getHeight());

            String lower = statusText.trim().toLowerCase();
            Color pillBg;
            Color pillBorder;
            Color pillFg;
            if (lower.startsWith("available") || "active".equals(lower) || "present".equals(lower) || "completed".equals(lower)) {
                pillBg = new Color(0x0E2A1F);
                pillBorder = STATUS_GREEN;
                pillFg = STATUS_GREEN_TEXT;
            } else if ("booked".equals(lower) || "scheduled".equals(lower)) {
                pillBg = new Color(0x0F2544);
                pillBorder = ELECTRIC_BLUE;
                pillFg = STATUS_BLUE_TEXT;
            } else if ("pending".equals(lower) || "full".equals(lower) || "expired".equals(lower)) {
                pillBg = new Color(0x2E220D);
                pillBorder = STATUS_AMBER;
                pillFg = ACCENT_YELLOW;
            } else {
                pillBg = new Color(0x2D1318);
                pillBorder = STATUS_RED;
                pillFg = STATUS_RED_TEXT;
            }

            g2.setFont(new Font("Segoe UI", Font.BOLD, 11));
            FontMetrics fm = g2.getFontMetrics();
            int pillW = Math.min(getWidth() - 16, fm.stringWidth(statusText) + 20);
            int pillH = 24;
            int px = 12;
            int py = (getHeight() - pillH) / 2;

            RoundRectangle2D pill = new RoundRectangle2D.Double(px, py, pillW, pillH, 12, 12);
            g2.setColor(pillBg);
            g2.fill(pill);
            g2.setStroke(new BasicStroke(1f));
            g2.setColor(pillBorder);
            g2.draw(pill);

            g2.setColor(pillFg);
            int tx = px + (pillW - fm.stringWidth(statusText)) / 2;
            int ty = py + (pillH - fm.getHeight()) / 2 + fm.getAscent();
            g2.drawString(statusText, tx, ty);
            g2.dispose();
        }
    }

    private static final class FlatScrollBarUI extends BasicScrollBarUI {
        @Override
        protected void configureScrollBarColors() {
            trackColor = BG_NAVY;
            thumbColor = SECONDARY_BG;
        }

        @Override
        protected JButton createDecreaseButton(int orientation) {
            return zeroButton();
        }

        @Override
        protected JButton createIncreaseButton(int orientation) {
            return zeroButton();
        }

        private JButton zeroButton() {
            JButton btn = new JButton();
            btn.setPreferredSize(new Dimension(0, 0));
            btn.setMinimumSize(new Dimension(0, 0));
            btn.setMaximumSize(new Dimension(0, 0));
            return btn;
        }

        @Override
        protected void paintTrack(Graphics g, JComponent c, Rectangle r) {
            g.setColor(BG_NAVY);
            g.fillRect(r.x, r.y, r.width, r.height);
        }

        @Override
        protected void paintThumb(Graphics g, JComponent c, Rectangle r) {
            if (r.isEmpty() || !scrollbar.isEnabled()) {
                return;
            }
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(isThumbRollover() ? SECONDARY_BORDER : SECONDARY_BG);
            g2.fillRoundRect(r.x + 1, r.y + 1, Math.max(1, r.width - 2), Math.max(1, r.height - 2), 6, 6);
            g2.dispose();
        }
    }

    public static final class BackgroundPanel extends JPanel {
        private final BufferedImage image;

        public BackgroundPanel(BufferedImage image) {
            this.image = image;
            setBackground(BG_NAVY);
            setOpaque(true);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (image == null) {
                return;
            }
            drawCoverImage(g, image, getWidth(), getHeight());
        }
    }

    public static final class HeroHeaderPanel extends JPanel {
        public static final int DEFAULT_HERO_HEIGHT = 400;
        private final BufferedImage heroImage;

        public HeroHeaderPanel(BufferedImage heroImage, int height) {
            this.heroImage = heroImage;
            setBackground(BG_NAVY);
            setOpaque(true);
            setPreferredSize(new Dimension(800, height));
            setMinimumSize(new Dimension(400, 340));
            setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_SUBTLE));
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            int w = getWidth();
            int h = getHeight();
            if (heroImage != null) {
                drawCoverImage(g, heroImage, w, h);
            }
            if (w > 0 && h > 0) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setPaint(new GradientPaint(
                        0, h, new Color(8, 14, 26, 215),
                        w * 0.48f, h * 0.36f, new Color(8, 14, 26, 0)
                ));
                g2.fillRect(0, 0, w, h);

                int fadeStartY = (int) (h * 0.52);
                g2.setPaint(new GradientPaint(
                        0, fadeStartY, new Color(8, 14, 26, 0),
                        0, h, new Color(8, 14, 26, 225)
                ));
                g2.fillRect(0, fadeStartY, w, h - fadeStartY);
                g2.dispose();
            }
        }
    }

    private static void drawCoverImage(Graphics g, BufferedImage img, int panelW, int panelH) {
        if (panelW <= 0 || panelH <= 0 || img.getWidth() <= 0 || img.getHeight() <= 0) {
            return;
        }
        double scale = Math.max(panelW / (double) img.getWidth(), panelH / (double) img.getHeight());
        int drawW = (int) Math.ceil(img.getWidth() * scale);
        int drawH = (int) Math.ceil(img.getHeight() * scale);
        int x = (panelW - drawW) / 2;
        int y = (panelH - drawH) / 2;
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g2.drawImage(img, x, y, drawW, drawH, null);
        g2.dispose();
    }

    public static final class HeroHeadlineLabel extends JLabel {
        public HeroHeadlineLabel(String accentPart, String restPart) {
            setOpaque(false);
            setFont(new Font("Segoe UI", Font.BOLD | Font.ITALIC, 44));
            setText("<html><font color='#FACC15'>" + escape(accentPart) + "</font><font color='#FFFFFF'>" + escape(restPart) + "</font></html>");
        }
    }

    public static final class HeroSubheadlineLabel extends JLabel {
        public HeroSubheadlineLabel(String text, int maxWidth) {
            setOpaque(false);
            setFont(new Font("Segoe UI", Font.PLAIN, 17));
            setForeground(TEXT_WHITE);
            setText("<html><div style='width:" + maxWidth + "px;'>" + escape(text) + "</div></html>");
        }
    }

    public static final class WrappingParagraphLabel extends JLabel {
        public WrappingParagraphLabel(String body, String accentSuffix) {
            setOpaque(false);
            setFont(FONT_INTRO_BODY);
            setForeground(TEXT_BODY_SOFT);
            setText("<html><div style='line-height:1.4;'>" + escape(body) + " <b><font color='#FACC15'>" + escape(accentSuffix) + "</font></b></div></html>");
        }
    }

    public static final class ScrollableDarkPanel extends JPanel implements Scrollable {
        private final int minTrackWidth;
        private final int minTrackHeight;
        private final boolean trackHeightWhenTall;

        public ScrollableDarkPanel() {
            this(0, 0, false, true);
        }

        public ScrollableDarkPanel(int minTrackWidth) {
            this(minTrackWidth, 0, false, true);
        }

        public ScrollableDarkPanel(int minTrackWidth, int minTrackHeight, boolean trackHeightWhenTall, boolean opaque) {
            this.minTrackWidth = minTrackWidth;
            this.minTrackHeight = minTrackHeight;
            this.trackHeightWhenTall = trackHeightWhenTall;
            setBackground(BG_NAVY);
            setOpaque(opaque);
        }

        @Override
        public Dimension getPreferredSize() {
            Dimension pref = super.getPreferredSize();
            Container parent = getParent();
            int w = pref.width;
            int h = pref.height;
            if (parent instanceof JViewport viewport) {
                int vw = viewport.getWidth();
                int vh = viewport.getHeight();
                if (vw > 0 && minTrackWidth > 0) {
                    w = Math.max(vw, minTrackWidth);
                }
                if (vh > 0 && trackHeightWhenTall) {
                    h = Math.max(vh, Math.max(minTrackHeight, pref.height));
                }
            }
            return new Dimension(w, h);
        }

        @Override
        public Dimension getPreferredScrollableViewportSize() {
            return getPreferredSize();
        }

        @Override
        public int getScrollableUnitIncrement(Rectangle visibleRect, int orientation, int direction) {
            return 24;
        }

        @Override
        public int getScrollableBlockIncrement(Rectangle visibleRect, int orientation, int direction) {
            return 120;
        }

        @Override
        public boolean getScrollableTracksViewportWidth() {
            Container parent = getParent();
            if (minTrackWidth > 0 && parent instanceof JViewport viewport && viewport.getWidth() > 0) {
                return viewport.getWidth() >= minTrackWidth;
            }
            return true;
        }

        @Override
        public boolean getScrollableTracksViewportHeight() {
            if (!trackHeightWhenTall) {
                return false;
            }
            Container parent = getParent();
            if (parent instanceof JViewport viewport && viewport.getHeight() > 0) {
                int minH = Math.max(minTrackHeight, super.getPreferredSize().height);
                return viewport.getHeight() >= minH;
            }
            return true;
        }
    }

    public static final class StatPillLabel extends JLabel {
        public StatPillLabel(String text) {
            super(text, SwingConstants.CENTER);
            setOpaque(false);
            setFont(FONT_BOLD);
            setForeground(TEXT_LIGHT);
            setBorder(new EmptyBorder(8, 16, 8, 16));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            RoundRectangle2D shape = new RoundRectangle2D.Double(0.5, 0.5, getWidth() - 1, getHeight() - 1, CORNER_ARC, CORNER_ARC);
            g2.setColor(SURFACE_DARK);
            g2.fill(shape);
            g2.setStroke(new BasicStroke(1f));
            g2.setColor(INPUT_BORDER);
            g2.draw(shape);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    public static final class DividerWithLabel extends JPanel {
        private final String label;

        public DividerWithLabel(String label) {
            this.label = label != null ? label : "";
            setOpaque(false);
            setPreferredSize(new Dimension(320, 20));
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g2.setFont(FONT_HELPER);
            FontMetrics fm = g2.getFontMetrics();
            int w = getWidth();
            int h = getHeight();
            int textW = fm.stringWidth(label);
            int cy = h / 2;
            int gap = 10;
            int leftEnd = (w - textW) / 2 - gap;
            int rightStart = (w + textW) / 2 + gap;

            g2.setColor(BORDER_SUBTLE);
            if (leftEnd > 0) {
                g2.drawLine(0, cy, leftEnd, cy);
            }
            if (rightStart < w) {
                g2.drawLine(rightStart, cy, w, cy);
            }

            g2.setColor(TEXT_SLATE);
            g2.drawString(label, (w - textW) / 2, (h - fm.getHeight()) / 2 + fm.getAscent());
            g2.dispose();
        }
    }

    public static final class StatusDotIcon implements Icon {
        private final Color color;
        private final int size;

        public StatusDotIcon(Color color, int size) {
            this.color = color != null ? color : TEXT_SLATE;
            this.size = size;
        }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.fillOval(x, y, size, size);
            g2.dispose();
        }

        @Override
        public int getIconWidth() {
            return size;
        }

        @Override
        public int getIconHeight() {
            return size;
        }
    }

    private static final class EyeIcon implements Icon {
        private final boolean revealed;
        private final Color color;

        EyeIcon(boolean revealed, Color color) {
            this.revealed = revealed;
            this.color = color;
        }

        @Override
        public int getIconWidth() {
            return 20;
        }

        @Override
        public int getIconHeight() {
            return 20;
        }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
            g2.setColor(color);
            g2.setStroke(new BasicStroke(2.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

            if (revealed) {
                g2.draw(new QuadCurve2D.Double(x + 2.4, y + 10.6, x + 10.0, y + 2.4, x + 17.6, y + 10.6));

                double pupilR = 3.45;
                double px = x + 10.0;
                double py = y + 12.0;
                Area pupil = new Area(new Ellipse2D.Double(px - pupilR, py - pupilR, pupilR * 2.0, pupilR * 2.0));
                double glintR = 0.95;
                pupil.subtract(new Area(new Ellipse2D.Double(
                        px + 1.35 - glintR,
                        py - 1.35 - glintR,
                        glintR * 2.0,
                        glintR * 2.0
                )));
                g2.fill(pupil);
            } else {
                g2.draw(new QuadCurve2D.Double(x + 2.4, y + 6.6, x + 10.0, y + 14.4, x + 17.6, y + 6.6));
                g2.draw(new Line2D.Double(x + 10.0, y + 10.7, x + 10.0, y + 13.9));
                g2.draw(new Line2D.Double(x + 5.7, y + 9.5, x + 4.2, y + 12.2));
                g2.draw(new Line2D.Double(x + 14.3, y + 9.5, x + 15.8, y + 12.2));
            }
            g2.dispose();
        }
    }

    private static String escape(String text) {
        if (text == null) {
            return "";
        }
        return text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }
}

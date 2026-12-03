package ui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;

public final class DialogTheme {
    private static final Color BG_CARD = new Color(0x0E182E);
    private static final Color BORDER_COLOR = new Color(0x1E40AF);
    private static final Color DIVIDER_COLOR = new Color(0x1E293B);
    private static final Color TEXT_TITLE = Color.WHITE;
    private static final Color TEXT_MESSAGE = new Color(0xCBD5E1);
    private static final Color BTN_PRIMARY = new Color(0x0A84FF);
    private static final Color BTN_PRIMARY_HOVER = new Color(0x2563EB);
    private static final Color BTN_DANGER = new Color(0xDC2626);
    private static final Color BTN_DANGER_HOVER = new Color(0xB91C1C);
    private static final Color BTN_SECONDARY = new Color(0x1E293B);
    private static final Color BTN_SECONDARY_HOVER = new Color(0x273549);
    private static final Color BTN_SECONDARY_BORDER = new Color(0x334155);

    private static final Font FONT_TITLE = new Font("Segoe UI", Font.BOLD, 16);
    private static final Font FONT_MESSAGE = new Font("Segoe UI", Font.PLAIN, 13);
    private static final Font FONT_BUTTON = new Font("Segoe UI", Font.BOLD, 12);

    private static final int CARD_ARC = 20;
    private static final int BTN_ARC = 16;

    private DialogTheme() {
    }

    public static void showMessage(Component parent, Object message, String title, int messageType) {
        String safeTitle = (title != null && !title.isBlank()) ? title : defaultTitle(messageType);
        boolean danger = messageType == JOptionPane.ERROR_MESSAGE;
        runDialog(
                parent,
                safeTitle,
                message,
                messageType,
                new String[]{"OK"},
                new int[]{JOptionPane.OK_OPTION},
                0,
                JOptionPane.CLOSED_OPTION,
                danger
        );
    }

    public static int showConfirm(Component parent, Object message, String title, int optionType) {
        return showConfirm(parent, message, title, optionType, JOptionPane.QUESTION_MESSAGE);
    }

    public static int showConfirm(Component parent, Object message, String title, int optionType, int messageType) {
        String safeTitle = (title != null && !title.isBlank()) ? title : "Confirm";
        String[] labels;
        int[] values;
        int defaultIdx;

        if (optionType == JOptionPane.OK_CANCEL_OPTION) {
            labels = new String[]{"CANCEL", "OK"};
            values = new int[]{JOptionPane.CANCEL_OPTION, JOptionPane.OK_OPTION};
            defaultIdx = 1;
        } else if (optionType == JOptionPane.YES_NO_CANCEL_OPTION) {
            labels = new String[]{"CANCEL", "NO", "YES"};
            values = new int[]{JOptionPane.CANCEL_OPTION, JOptionPane.NO_OPTION, JOptionPane.YES_OPTION};
            defaultIdx = 2;
        } else {
            labels = new String[]{"NO", "YES"};
            values = new int[]{JOptionPane.NO_OPTION, JOptionPane.YES_OPTION};
            defaultIdx = 1;
        }

        return runDialog(
                parent,
                safeTitle,
                message,
                messageType,
                labels,
                values,
                defaultIdx,
                JOptionPane.CLOSED_OPTION,
                false
        );
    }

    public static String showInput(Component parent, Object message) {
        return showInput(parent, message, null);
    }

    public static String showInput(Component parent, Object message, Object initialValue) {
        JPanel body = new JPanel(new BorderLayout(0, 10));
        body.setOpaque(false);

        JLabel prompt = new JLabel(message != null ? message.toString() : "Enter value:");
        prompt.setFont(FONT_MESSAGE);
        prompt.setForeground(TEXT_MESSAGE);
        body.add(prompt, BorderLayout.NORTH);

        UITheme.DarkTextField field = new UITheme.DarkTextField("", 38);
        field.setPreferredSize(new Dimension(320, 38));
        if (initialValue != null) {
            field.setText(initialValue.toString());
            field.selectAll();
        }
        body.add(field, BorderLayout.CENTER);

        int choice = showConfirm(
                parent,
                body,
                "Input",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.QUESTION_MESSAGE
        );
        return choice == JOptionPane.OK_OPTION ? field.getText() : null;
    }

    private static int runDialog(
            Component parent,
            String title,
            Object message,
            int messageType,
            String[] buttonLabels,
            int[] buttonValues,
            int defaultButtonIndex,
            int closeValue,
            boolean dangerPrimary
    ) {
        Window owner = parent != null ? SwingUtilities.getWindowAncestor(parent) : null;
        if (owner == null && parent instanceof Window w) {
            owner = w;
        }

        JDialog dialog = new JDialog(owner, title, Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setUndecorated(true);
        dialog.setBackground(new Color(0, 0, 0, 0));
        dialog.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);

        int[] result = new int[]{closeValue};

        JPanel card = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int w = getWidth();
                int h = getHeight();
                RoundRectangle2D shape = new RoundRectangle2D.Double(0.5, 0.5, w - 1, h - 1, CARD_ARC, CARD_ARC);
                g2.setColor(BG_CARD);
                g2.fill(shape);
                g2.setStroke(new BasicStroke(1f));
                g2.setColor(BORDER_COLOR);
                g2.draw(shape);
                g2.dispose();
            }
        };
        card.setOpaque(false);

        JPanel header = new JPanel(new BorderLayout(12, 0));
        header.setOpaque(false);
        header.setBorder(new EmptyBorder(16, 20, 14, 20));

        JPanel titleGroup = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        titleGroup.setOpaque(false);
        titleGroup.add(new BadgeIconLabel(messageType));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(FONT_TITLE);
        titleLabel.setForeground(TEXT_TITLE);
        titleGroup.add(titleLabel);
        header.add(titleGroup, BorderLayout.CENTER);

        JButton closeBtn = createCloseButton(dialog, result, closeValue);
        header.add(closeBtn, BorderLayout.EAST);

        enableDrag(header, dialog);

        JPanel topBlock = new JPanel(new BorderLayout());
        topBlock.setOpaque(false);
        topBlock.add(header, BorderLayout.CENTER);
        topBlock.add(createDivider(), BorderLayout.SOUTH);

        JPanel contentWrap = new JPanel(new BorderLayout());
        contentWrap.setOpaque(false);
        contentWrap.setBorder(new EmptyBorder(16, 22, 18, 22));
        contentWrap.add(buildContent(message), BorderLayout.CENTER);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        footer.setOpaque(false);
        footer.setBorder(new EmptyBorder(14, 20, 16, 20));

        JButton defaultButton = null;
        for (int i = 0; i < buttonLabels.length; i++) {
            final int val = buttonValues[i];
            boolean isPrimary = (i == defaultButtonIndex);
            Color fill;
            Color hover;
            Color border;
            if (isPrimary) {
                fill = dangerPrimary ? BTN_DANGER : BTN_PRIMARY;
                hover = dangerPrimary ? BTN_DANGER_HOVER : BTN_PRIMARY_HOVER;
                border = fill;
            } else {
                fill = BTN_SECONDARY;
                hover = BTN_SECONDARY_HOVER;
                border = BTN_SECONDARY_BORDER;
            }
            JButton btn = createDialogButton(buttonLabels[i], fill, hover, border);
            btn.addActionListener(e -> {
                result[0] = val;
                dialog.dispose();
            });
            footer.add(btn);
            if (isPrimary) {
                defaultButton = btn;
            }
        }

        JPanel bottomBlock = new JPanel(new BorderLayout());
        bottomBlock.setOpaque(false);
        bottomBlock.add(createDivider(), BorderLayout.NORTH);
        bottomBlock.add(footer, BorderLayout.CENTER);

        card.add(topBlock, BorderLayout.NORTH);
        card.add(contentWrap, BorderLayout.CENTER);
        card.add(bottomBlock, BorderLayout.SOUTH);

        dialog.setContentPane(card);
        if (defaultButton != null) {
            dialog.getRootPane().setDefaultButton(defaultButton);
        }

        dialog.getRootPane().registerKeyboardAction(
                e -> {
                    result[0] = closeValue;
                    dialog.dispose();
                },
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0),
                JComponent.WHEN_IN_FOCUSED_WINDOW
        );

        dialog.pack();
        Dimension pref = dialog.getSize();
        int minW = 380;
        int maxW = 760;
        int w = Math.max(minW, Math.min(pref.width, maxW));
        dialog.setSize(w, pref.height);
        dialog.setLocationRelativeTo(owner != null && owner.isShowing() ? owner : null);

        JTextField focusTarget = findFirstTextField(contentWrap);
        if (focusTarget != null) {
            dialog.addWindowListener(new WindowAdapter() {
                @Override
                public void windowOpened(WindowEvent e) {
                    focusTarget.requestFocusInWindow();
                }
            });
        }

        dialog.setVisible(true);
        return result[0];
    }

    private static JComponent buildContent(Object message) {
        if (message instanceof JComponent comp) {
            styleEmbeddedComponent(comp);
            return comp;
        }
        String text = message != null ? message.toString() : "";
        String[] lines = text.split("\n", -1);
        JPanel stack = new JPanel();
        stack.setLayout(new BoxLayout(stack, BoxLayout.Y_AXIS));
        stack.setOpaque(false);

        for (String line : lines) {
            if (line.isEmpty()) {
                stack.add(Box.createVerticalStrut(6));
            } else {
                String escaped = line.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
                JLabel lbl = new JLabel("<html><div style='width:340px;'>" + escaped + "</div></html>");
                lbl.setFont(FONT_MESSAGE);
                lbl.setForeground(TEXT_MESSAGE);
                lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
                stack.add(lbl);
                stack.add(Box.createVerticalStrut(2));
            }
        }
        return stack;
    }

    private static void styleEmbeddedComponent(Component comp) {
        if (comp instanceof JComponent jc && Boolean.TRUE.equals(jc.getClientProperty("dialog.preserveStyle"))) {
            return;
        }
        if (comp instanceof JLabel lbl) {
            if (lbl.getFont() == null || !lbl.getFont().getName().equals("Segoe UI")) {
                lbl.setFont(FONT_MESSAGE);
            }
            if (lbl.getForeground() == null || lbl.getForeground().equals(Color.BLACK)
                    || lbl.getForeground().equals(UIManager.getColor("Label.foreground"))) {
                lbl.setForeground(TEXT_MESSAGE);
            }
            lbl.setOpaque(false);
        } else if (comp instanceof UITheme.DarkTextField || comp instanceof UITheme.DarkPasswordField) {
            return;
        } else if (comp instanceof JTextField tf && !(comp instanceof JFormattedTextField)) {
            UITheme.styleInput(tf);
        } else if (comp instanceof JComboBox<?> combo) {
            if (!(combo.getUI() instanceof UITheme.DarkComboBoxUI)) {
                UITheme.styleDarkComboBox(combo);
            }
        } else if (comp instanceof JSpinner) {
            return;
        } else if (comp instanceof JPanel panel) {
            if (!(panel instanceof UITheme.SolidCard)) {
                panel.setOpaque(false);
            }
            for (Component child : panel.getComponents()) {
                styleEmbeddedComponent(child);
            }
        } else if (comp instanceof Container container) {
            for (Component child : container.getComponents()) {
                styleEmbeddedComponent(child);
            }
        }
    }

    private static JTextField findFirstTextField(Container root) {
        for (Component c : root.getComponents()) {
            if (c instanceof JTextField tf && tf.isEditable() && tf.isEnabled()) {
                return tf;
            }
            if (c instanceof Container sub) {
                JTextField found = findFirstTextField(sub);
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }

    private static JComponent createDivider() {
        JPanel line = new JPanel();
        line.setBackground(DIVIDER_COLOR);
        line.setPreferredSize(new Dimension(1, 1));
        line.setMinimumSize(new Dimension(1, 1));
        line.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        return line;
    }

    private static JButton createDialogButton(String label, Color fill, Color hover, Color border) {
        JButton btn = new JButton(label) {
            private boolean hovered = false;

            {
                setFont(FONT_BUTTON);
                setForeground(Color.WHITE);
                setOpaque(false);
                setContentAreaFilled(false);
                setBorderPainted(false);
                setFocusPainted(false);
                setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                setMargin(new Insets(0, 0, 0, 0));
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
            public Dimension getPreferredSize() {
                FontMetrics fm = getFontMetrics(getFont());
                return new Dimension(Math.max(88, fm.stringWidth(getText()) + 34), 36);
            }

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

                int w = getWidth();
                int h = getHeight();
                RoundRectangle2D shape = new RoundRectangle2D.Double(0.5, 0.5, w - 1, h - 1, BTN_ARC, BTN_ARC);
                g2.setColor(hovered ? hover : fill);
                g2.fill(shape);

                g2.setStroke(new BasicStroke(1f));
                g2.setColor(border);
                g2.draw(shape);

                g2.setFont(getFont());
                g2.setColor(Color.WHITE);
                FontMetrics fm = g2.getFontMetrics();
                int tx = (w - fm.stringWidth(getText())) / 2;
                int ty = (h - fm.getHeight()) / 2 + fm.getAscent();
                g2.drawString(getText(), tx, ty);
                g2.dispose();
            }
        };
        return btn;
    }

    private static JButton createCloseButton(JDialog dialog, int[] result, int closeValue) {
        JButton btn = new JButton() {
            private boolean hovered = false;

            {
                setOpaque(false);
                setContentAreaFilled(false);
                setBorderPainted(false);
                setFocusPainted(false);
                setPreferredSize(new Dimension(26, 26));
                setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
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
                addActionListener(e -> {
                    result[0] = closeValue;
                    dialog.dispose();
                });
            }

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (hovered) {
                    g2.setColor(BTN_SECONDARY);
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                }
                g2.setColor(hovered ? Color.WHITE : UITheme.TEXT_SLATE);
                g2.setStroke(new BasicStroke(1.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                int m = 8;
                g2.drawLine(m, m, getWidth() - m, getHeight() - m);
                g2.drawLine(getWidth() - m, m, m, getHeight() - m);
                g2.dispose();
            }
        };
        return btn;
    }

    private static void enableDrag(JComponent handle, JDialog dialog) {
        final Point[] offset = new Point[1];
        handle.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                offset[0] = e.getPoint();
            }
        });
        handle.addMouseMotionListener(new MouseMotionAdapter() {
            @Override
            public void mouseDragged(MouseEvent e) {
                if (offset[0] != null) {
                    Point p = e.getLocationOnScreen();
                    dialog.setLocation(p.x - offset[0].x, p.y - offset[0].y);
                }
            }
        });
    }

    private static String defaultTitle(int messageType) {
        return switch (messageType) {
            case JOptionPane.ERROR_MESSAGE -> "Error";
            case JOptionPane.WARNING_MESSAGE -> "Warning";
            case JOptionPane.QUESTION_MESSAGE -> "Confirm";
            default -> "Notice";
        };
    }

    private static final class BadgeIconLabel extends JComponent {
        private final int messageType;

        BadgeIconLabel(int messageType) {
            this.messageType = messageType;
            setPreferredSize(new Dimension(26, 26));
            setMinimumSize(new Dimension(26, 26));
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            Color accent = switch (messageType) {
                case JOptionPane.ERROR_MESSAGE -> BTN_DANGER;
                case JOptionPane.WARNING_MESSAGE -> UITheme.STATUS_AMBER;
                case JOptionPane.INFORMATION_MESSAGE -> UITheme.STATUS_GREEN;
                default -> BTN_PRIMARY;
            };
            String symbol = switch (messageType) {
                case JOptionPane.ERROR_MESSAGE -> "!";
                case JOptionPane.WARNING_MESSAGE -> "!";
                case JOptionPane.QUESTION_MESSAGE -> "?";
                default -> "i";
            };

            g2.setColor(accent);
            g2.fillOval(1, 1, 24, 24);

            g2.setFont(new Font("Segoe UI", Font.BOLD, 13));
            g2.setColor(Color.WHITE);
            FontMetrics fm = g2.getFontMetrics();
            int tx = (26 - fm.stringWidth(symbol)) / 2;
            int ty = (26 - fm.getHeight()) / 2 + fm.getAscent();
            g2.drawString(symbol, tx, ty);
            g2.dispose();
        }
    }
}

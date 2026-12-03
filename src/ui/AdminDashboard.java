package ui;

import exceptions.DuplicateUserException;
import models.*;
import services.GymSystemManager;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class AdminDashboard extends JFrame {
    private static final String[] DAY_LABELS = {"Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun"};
    private static final String[] TIME_SLOTS = buildTimeSlots();
    private static final Pattern TIME_RANGE_PATTERN = Pattern.compile(
            "(\\d{1,2}(?::\\d{2})?\\s*[APap][Mm])\\s*[-\\u2013]\\s*(\\d{1,2}(?::\\d{2})?\\s*[APap][Mm])"
    );

    private final Admin currentAdmin;
    private final GymSystemManager manager = GymSystemManager.getInstance();

    private JPanel mainPanel;
    private JPanel headerBar;
    private JLabel lblLogo;
    private JScrollPane dashboardScrollPane;
    private JPanel scrollContentPanel;
    private JLabel lblTitle;
    private JLabel lblSubtitle = new JLabel();
    private JPanel cardMembers;
    private JPanel cardTrainers;
    private JPanel cardRevenue;
    private JLabel lblMembersValue;
    private JLabel lblTrainersValue;
    private JLabel lblRevenueValue;
    private JTabbedPane tabbedPane;

    private JPanel tabMembers;
    private JScrollPane membersScrollPane;
    private JTable tblMembers;
    private JButton btnRemoveMember;
    private JButton btnToggleStatus;
    private DefaultTableModel membersModel;

    private JPanel tabTrainers;
    private JScrollPane trainersScrollPane;
    private JTable tblTrainers;
    private JButton btnRemoveTrainer;
    private JButton btnEditSchedule;
    private JButton btnAddTrainer;
    private DefaultTableModel trainersModel;

    private JPanel tabPlans;
    private JScrollPane plansScrollPane;
    private JTable tblPlans;
    private JButton btnDeletePlan;
    private JButton btnEditPrice;
    private JButton btnAddPlan;
    private DefaultTableModel plansModel;

    private JPanel tabPayments;
    private JScrollPane paymentsScrollPane;
    private JLabel lblReportSummary;
    private JTable tblPayments;
    private JButton btnGenerateReport;
    private JButton btnLogout;
    private DefaultTableModel paymentsModel;

    public AdminDashboard(Admin admin) {
        this.currentAdmin = admin;

        setContentPane(mainPanel);
        UITheme.configureAdaptiveFrame(this, "Hussle Fitness - Admin Dashboard");

        applyTheme();
        setupTables();
        setupListeners();
        populateHeader();
        reloadAll();
    }

    public AdminDashboard() {
        this(null);
    }

    private static String[] buildTimeSlots() {
        List<String> slots = new ArrayList<>();
        for (int hour24 = 5; hour24 <= 23; hour24++) {
            for (int minute = 0; minute < 60; minute += 30) {
                if (hour24 == 23 && minute > 0) {
                    break;
                }
                int hour12 = hour24 % 12;
                if (hour12 == 0) {
                    hour12 = 12;
                }
                String period = hour24 < 12 ? "AM" : "PM";
                slots.add(String.format("%d:%02d %s", hour12, minute, period));
            }
        }
        return slots.toArray(new String[0]);
    }

    private void createUIComponents() {
        headerBar = new UITheme.HeaderBarPanel();
        lblLogo = UITheme.createHeaderLogoLabel(getClass(), UITheme.LOGO_HORIZONTAL_ASSET, UITheme.HEADER_LOGO_HEIGHT);
        btnLogout = UITheme.createLogoutButton();
        scrollContentPanel = new UITheme.ScrollableDarkPanel(640, 500, true, true);

        cardMembers = new UITheme.SolidCard();
        cardTrainers = new UITheme.SolidCard();
        cardRevenue = new UITheme.SolidCard();

        tabMembers = new UITheme.SolidCard();
        tabTrainers = new UITheme.SolidCard();
        tabPlans = new UITheme.SolidCard();
        tabPayments = new UITheme.SolidCard();

        btnRemoveMember = UITheme.createDangerButton("REMOVE MEMBER", 164, 40);
        btnToggleStatus = UITheme.createSecondaryButton("TOGGLE ACTIVE / INACTIVE", 210, 40);

        btnRemoveTrainer = UITheme.createDangerButton("REMOVE TRAINER", 164, 40);
        btnEditSchedule = UITheme.createSecondaryButton("EDIT SCHEDULE", 156, 40);
        btnAddTrainer = UITheme.createPrimaryButton("ADD TRAINER", 156, 40);

        btnDeletePlan = UITheme.createDangerButton("DELETE PLAN", 156, 40);
        btnEditPrice = UITheme.createSecondaryButton("EDIT PRICE", 156, 40);
        btnAddPlan = UITheme.createPrimaryButton("ADD PLAN", 156, 40);

        btnGenerateReport = UITheme.createPrimaryButton("GENERATE SUMMARY REPORT", 230, 40);
    }

    private void applyTheme() {
        mainPanel.setBackground(UITheme.BG_NAVY);
        UITheme.styleDarkScrollPane(dashboardScrollPane, false);
        dashboardScrollPane.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_AS_NEEDED);

        lblTitle.setFont(UITheme.FONT_PORTAL_TITLE);
        lblTitle.setForeground(UITheme.TEXT_WHITE);
        lblTitle.setHorizontalAlignment(SwingConstants.CENTER);

        lblReportSummary.setFont(new Font("Segoe UI", Font.BOLD, 15));
        lblReportSummary.setForeground(UITheme.ACCENT_YELLOW);

        UITheme.styleDarkTabbedPane(tabbedPane);
    }

    private DefaultTableModel readOnlyModel(Object[] columns) {
        return new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    private void setupTables() {
        membersModel = readOnlyModel(new Object[]{"User ID", "Name", "Email", "Plan", "Expiry Date", "Status"});
        tblMembers.setModel(membersModel);
        UITheme.styleDarkTable(tblMembers, membersScrollPane, 5);

        trainersModel = readOnlyModel(new Object[]{"User ID", "Name", "Specialization", "Schedule"});
        tblTrainers.setModel(trainersModel);
        UITheme.styleDarkTable(tblTrainers, trainersScrollPane, -1);

        plansModel = readOnlyModel(new Object[]{"Plan ID", "Plan Name", "Price (PHP)", "Duration (Months)", "Description"});
        tblPlans.setModel(plansModel);
        UITheme.styleDarkTable(tblPlans, plansScrollPane, -1);
        tblPlans.getColumnModel().getColumn(0).setPreferredWidth(80);
        tblPlans.getColumnModel().getColumn(1).setPreferredWidth(160);
        tblPlans.getColumnModel().getColumn(2).setPreferredWidth(120);
        tblPlans.getColumnModel().getColumn(3).setPreferredWidth(140);
        tblPlans.getColumnModel().getColumn(4).setPreferredWidth(480);

        paymentsModel = readOnlyModel(new Object[]{"Payment ID", "Member", "Plan", "Amount (PHP)", "Method", "Date", "Status"});
        tblPayments.setModel(paymentsModel);
        UITheme.styleDarkTable(tblPayments, paymentsScrollPane, 6);
    }

    private void setupListeners() {
        btnRemoveMember.addActionListener(e -> handleRemoveMember());
        btnToggleStatus.addActionListener(e -> toggleMemberStatus());

        btnRemoveTrainer.addActionListener(e -> handleRemoveTrainer());
        btnEditSchedule.addActionListener(e -> editTrainerSchedule());
        btnAddTrainer.addActionListener(e -> handleAddTrainer());

        btnDeletePlan.addActionListener(e -> handleRemovePlan());
        btnEditPrice.addActionListener(e -> editPlanPrice());
        btnAddPlan.addActionListener(e -> handleAddPlan());

        btnGenerateReport.addActionListener(e -> DialogTheme.showMessage(
                this,
                lblReportSummary.getText()
                        + "\nMembers: " + manager.getMembers().size()
                        + "\nTrainers: " + manager.getTrainers().size()
                        + "\nPlans: " + manager.getPlans().size(),
                "System Report",
                JOptionPane.INFORMATION_MESSAGE
        ));

        btnLogout.addActionListener(e -> handleLogout());
    }

    private void populateHeader() {
        if (currentAdmin != null) {
            lblTitle.setText(currentAdmin.getDashBoardTitle());
        } else {
            lblTitle.setText("Admin Control Panel - System Admin");
        }
    }

    private void reloadAll() {
        loadMembers();
        loadTrainers();
        loadPlans();
        loadPayments();
        updateSummary();
    }

    private void loadMembers() {
        membersModel.setRowCount(0);
        for (Member m : manager.getMembers()) {
            String planName = m.getMembershipPlan() != null ? m.getMembershipPlan().getPlanName() : "None";
            membersModel.addRow(new Object[]{
                    m.getUserID(), m.getName(), m.getEmail(),
                    planName, m.getExpiryDate(), m.getStatus()
            });
        }
    }

    private void loadTrainers() {
        trainersModel.setRowCount(0);
        for (Trainer t : manager.getTrainers()) {
            trainersModel.addRow(new Object[]{
                    t.getUserID(), t.getName(),
                    t.getSpecialization(), t.getSchedule()
            });
        }
    }

    private void loadPlans() {
        plansModel.setRowCount(0);
        for (MembershipPlan p : manager.getPlans()) {
            plansModel.addRow(new Object[]{
                    p.getPlanID(), p.getPlanName(), p.getPrice(),
                    p.getDurationMonths(), p.getDescription()
            });
        }
    }

    private void loadPayments() {
        paymentsModel.setRowCount(0);
        for (Payment p : manager.getPayments()) {
            String memberName = p.getMember() != null ? p.getMember().getName() : "Unknown";
            String planName = p.getPlan() != null ? p.getPlan().getPlanName() : "Unknown";
            paymentsModel.addRow(new Object[]{
                    p.getPaymentID(), memberName, planName,
                    p.getAmount(), p.getMethod(), p.getPaymentDate(), p.getStatus()
            });
        }
    }

    private void updateSummary() {
        double total = manager.getTotalCompletedRevenue();
        String totalFmt = String.format("PHP %,.2f", total);

        int memberCount = manager.getMembers().size();
        int trainerCount = manager.getTrainers().size();

        lblMembersValue.setText(String.valueOf(memberCount));
        lblTrainersValue.setText(String.valueOf(trainerCount));
        lblRevenueValue.setText(totalFmt);

        lblSubtitle.setText("Members: " + memberCount
                + "   |   Trainers: " + trainerCount
                + "   |   Total Revenue: " + totalFmt);
        lblReportSummary.setText("Total Completed Revenue: " + totalFmt
                + "   (" + manager.getPayments().size() + " transactions)");
    }

    private boolean requireSelection(JTable table, String label) {
        if (table.getSelectedRow() == -1) {
            DialogTheme.showMessage(this, "Please select a " + label + " first.",
                    "Selection Required", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        return true;
    }

    private boolean confirmRemoval(String label) {
        return DialogTheme.showConfirm(this, "Remove selected " + label + "?",
                "Confirm Removal", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
    }

    private void handleRemoveMember() {
        if (!requireSelection(tblMembers, "member")) {
            return;
        }
        if (!confirmRemoval("member")) {
            return;
        }
        String userId = membersModel.getValueAt(tblMembers.getSelectedRow(), 0).toString();
        manager.removeMember(userId);
        reloadAll();
    }

    private void toggleMemberStatus() {
        if (!requireSelection(tblMembers, "member")) {
            return;
        }
        int row = tblMembers.getSelectedRow();
        String userId = membersModel.getValueAt(row, 0).toString();
        manager.toggleMemberStatus(userId);
        reloadAll();
        tblMembers.setRowSelectionInterval(row, row);
    }

    private void handleAddTrainer() {
        String name = DialogTheme.showInput(this, "Trainer Full Name:");
        if (name == null || name.trim().isEmpty()) {
            return;
        }
        String defaultEmail = name.trim().toLowerCase(Locale.ROOT).replaceAll("\\s+", ".") + "@gym.com";
        String email = DialogTheme.showInput(this, "Trainer Email:", defaultEmail);
        if (email == null || email.trim().isEmpty()) {
            return;
        }
        String spec = DialogTheme.showInput(this, "Specialization:", "General Fitness");
        if (spec == null || spec.trim().isEmpty()) {
            return;
        }

        String schedule = showSchedulePickerDialog("Set Trainer Schedule", "MWF 9:00 AM - 5:00 PM");
        if (schedule == null) {
            return;
        }

        try {
            String id = manager.generateUserID();
            manager.addTrainer(id, name.trim(), email.trim(), "train123", spec.trim(), schedule);
            reloadAll();
            DialogTheme.showMessage(this,
                    "Trainer added successfully!\n\nUser ID: " + id
                            + "\nEmail: " + email.trim()
                            + "\nSchedule: " + schedule
                            + "\nDefault Password: " + "train123",
                    "Trainer Added", JOptionPane.INFORMATION_MESSAGE);
        } catch (DuplicateUserException | IllegalArgumentException ex) {
            DialogTheme.showMessage(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleRemoveTrainer() {
        if (!requireSelection(tblTrainers, "trainer")) {
            return;
        }
        if (!confirmRemoval("trainer")) {
            return;
        }
        String userId = trainersModel.getValueAt(tblTrainers.getSelectedRow(), 0).toString();
        manager.removeTrainer(userId);
        reloadAll();
    }

    private void editTrainerSchedule() {
        if (!requireSelection(tblTrainers, "trainer")) {
            return;
        }
        int row = tblTrainers.getSelectedRow();
        String userId = trainersModel.getValueAt(row, 0).toString();
        User u = manager.findUserById(userId);
        if (!(u instanceof Trainer t)) {
            return;
        }

        String updated = showSchedulePickerDialog("Edit Schedule - " + t.getName(), t.getSchedule());
        if (updated != null && !updated.trim().isEmpty()) {
            manager.updateTrainerSchedule(userId, updated.trim());
            reloadAll();
            tblTrainers.setRowSelectionInterval(row, row);
        }
    }

    private String showSchedulePickerDialog(String dialogTitle, String initialSchedule) {
        ParsedSchedule parsed = parseSchedule(initialSchedule);

        boolean[] selectedDays = parsed.days.clone();
        int startIndex = parsed.startIndex;
        int endIndex = parsed.endIndex;

        while (true) {
            JPanel container = new JPanel();
            container.setLayout(new BoxLayout(container, BoxLayout.Y_AXIS));
            container.setOpaque(false);
            container.setBorder(new EmptyBorder(4, 2, 4, 2));

            JPanel daysHeader = new JPanel(new BorderLayout(12, 0));
            daysHeader.setOpaque(false);
            daysHeader.setAlignmentX(Component.LEFT_ALIGNMENT);
            daysHeader.add(new JLabel("Working Days"), BorderLayout.WEST);

            JPanel presetRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
            presetRow.setOpaque(false);
            JButton btnMwf = createPresetChip("MWF");
            JButton btnTths = createPresetChip("TThS");
            JButton btnWeekdays = createPresetChip("Mon-Fri");
            JButton btnDaily = createPresetChip("Daily");
            presetRow.add(btnMwf);
            presetRow.add(btnTths);
            presetRow.add(btnWeekdays);
            presetRow.add(btnDaily);
            daysHeader.add(presetRow, BorderLayout.EAST);

            JPanel daysGrid = new JPanel(new GridLayout(1, 7, 6, 0));
            daysGrid.setOpaque(false);
            daysGrid.setAlignmentX(Component.LEFT_ALIGNMENT);
            DayTogglePill[] dayPills = new DayTogglePill[7];
            for (int i = 0; i < 7; i++) {
                dayPills[i] = new DayTogglePill(DAY_LABELS[i], selectedDays[i]);
                daysGrid.add(dayPills[i]);
            }

            JComboBox<String> cmbStart = new JComboBox<>(TIME_SLOTS);
            UITheme.styleDarkComboBox(cmbStart);
            cmbStart.setPreferredSize(new Dimension(180, 40));
            cmbStart.setMinimumSize(new Dimension(140, 40));
            cmbStart.setSelectedIndex(startIndex);

            JComboBox<String> cmbEnd = new JComboBox<>(TIME_SLOTS);
            UITheme.styleDarkComboBox(cmbEnd);
            cmbEnd.setPreferredSize(new Dimension(180, 40));
            cmbEnd.setMinimumSize(new Dimension(140, 40));
            cmbEnd.setSelectedIndex(endIndex);

            JPanel startCol = new JPanel(new BorderLayout(0, 6));
            startCol.setOpaque(false);
            startCol.add(new JLabel("Start Time"), BorderLayout.NORTH);
            startCol.add(cmbStart, BorderLayout.CENTER);

            JPanel endCol = new JPanel(new BorderLayout(0, 6));
            endCol.setOpaque(false);
            endCol.add(new JLabel("End Time"), BorderLayout.NORTH);
            endCol.add(cmbEnd, BorderLayout.CENTER);

            JPanel timeRow = new JPanel(new GridLayout(1, 2, 16, 0));
            timeRow.setOpaque(false);
            timeRow.setAlignmentX(Component.LEFT_ALIGNMENT);
            timeRow.add(startCol);
            timeRow.add(endCol);

            SchedulePreviewBanner previewBanner = new SchedulePreviewBanner();
            previewBanner.setAlignmentX(Component.LEFT_ALIGNMENT);

            Runnable refreshPreview = () -> {
                boolean[] curDays = new boolean[7];
                boolean anyDay = false;
                for (int i = 0; i < 7; i++) {
                    curDays[i] = dayPills[i].isSelected();
                    anyDay |= curDays[i];
                }
                int sIdx = cmbStart.getSelectedIndex();
                int eIdx = cmbEnd.getSelectedIndex();
                if (!anyDay) {
                    previewBanner.setPreview("Select at least one working day", true);
                } else if (eIdx <= sIdx) {
                    previewBanner.setPreview("End time must be after start time", true);
                } else {
                    previewBanner.setPreview(
                            formatSchedule(curDays, TIME_SLOTS[sIdx], TIME_SLOTS[eIdx]),
                            false
                    );
                }
            };

            for (DayTogglePill pill : dayPills) {
                pill.addActionListener(e -> refreshPreview.run());
            }
            cmbStart.addActionListener(e -> refreshPreview.run());
            cmbEnd.addActionListener(e -> refreshPreview.run());

            btnMwf.addActionListener(e -> {
                applyPreset(dayPills, new boolean[]{true, false, true, false, true, false, false});
                refreshPreview.run();
            });
            btnTths.addActionListener(e -> {
                applyPreset(dayPills, new boolean[]{false, true, false, true, false, true, false});
                refreshPreview.run();
            });
            btnWeekdays.addActionListener(e -> {
                applyPreset(dayPills, new boolean[]{true, true, true, true, true, false, false});
                refreshPreview.run();
            });
            btnDaily.addActionListener(e -> {
                applyPreset(dayPills, new boolean[]{true, true, true, true, true, true, true});
                refreshPreview.run();
            });

            refreshPreview.run();

            container.add(daysHeader);
            container.add(Box.createVerticalStrut(8));
            container.add(daysGrid);
            container.add(Box.createVerticalStrut(14));
            container.add(timeRow);
            container.add(Box.createVerticalStrut(14));
            container.add(previewBanner);

            int choice = DialogTheme.showConfirm(
                    this,
                    container,
                    dialogTitle,
                    JOptionPane.OK_CANCEL_OPTION,
                    JOptionPane.PLAIN_MESSAGE
            );
            if (choice != JOptionPane.OK_OPTION) {
                return null;
            }

            boolean anySelected = false;
            for (int i = 0; i < 7; i++) {
                selectedDays[i] = dayPills[i].isSelected();
                anySelected |= selectedDays[i];
            }
            startIndex = cmbStart.getSelectedIndex();
            endIndex = cmbEnd.getSelectedIndex();

            if (!anySelected) {
                DialogTheme.showMessage(
                        this,
                        "Please select at least one working day.",
                        "Invalid Schedule",
                        JOptionPane.WARNING_MESSAGE
                );
                continue;
            }
            if (endIndex <= startIndex) {
                DialogTheme.showMessage(
                        this,
                        "End time must be later than start time.",
                        "Invalid Schedule",
                        JOptionPane.WARNING_MESSAGE
                );
                continue;
            }
            return formatSchedule(selectedDays, TIME_SLOTS[startIndex], TIME_SLOTS[endIndex]);
        }
    }

    private static void applyPreset(DayTogglePill[] pills, boolean[] mask) {
        for (int i = 0; i < pills.length && i < mask.length; i++) {
            pills[i].setSelected(mask[i]);
        }
    }

    private static JButton createPresetChip(String text) {
        return new JButton(text) {
            private boolean hovered = false;

            {
                setFont(new Font("Segoe UI", Font.BOLD, 11));
                setForeground(UITheme.TEXT_SLATE);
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
                return new Dimension(fm.stringWidth(getText()) + 18, 26);
            }

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

                int w = getWidth();
                int h = getHeight();
                RoundRectangle2D shape = new RoundRectangle2D.Double(0.5, 0.5, w - 1, h - 1, UITheme.CORNER_ARC, UITheme.CORNER_ARC);
                g2.setColor(hovered ? UITheme.SECONDARY_HOVER : UITheme.SECONDARY_BG);
                g2.fill(shape);
                g2.setStroke(new BasicStroke(1f));
                g2.setColor(hovered ? UITheme.ELECTRIC_BLUE : UITheme.SECONDARY_BORDER);
                g2.draw(shape);

                g2.setFont(getFont());
                g2.setColor(hovered ? UITheme.TEXT_WHITE : UITheme.TEXT_SLATE);
                FontMetrics fm = g2.getFontMetrics();
                int tx = (w - fm.stringWidth(getText())) / 2;
                int ty = (h - fm.getHeight()) / 2 + fm.getAscent();
                g2.drawString(getText(), tx, ty);
                g2.dispose();
            }
        };
    }

    private static final class DayTogglePill extends JToggleButton {
        private boolean hovered = false;

        DayTogglePill(String label, boolean initiallySelected) {
            super(label, initiallySelected);
            setFont(new Font("Segoe UI", Font.BOLD, 13));
            setOpaque(false);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setPreferredSize(new Dimension(60, 40));
            setMinimumSize(new Dimension(52, 40));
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
            RoundRectangle2D shape = new RoundRectangle2D.Double(0.5, 0.5, w - 1, h - 1, UITheme.CORNER_ARC, UITheme.CORNER_ARC);

            if (isSelected()) {
                g2.setColor(UITheme.PRIMARY_BLUE);
                g2.fill(shape);
                g2.setStroke(new BasicStroke(1f));
                g2.setColor(UITheme.PRIMARY_BLUE);
                g2.draw(shape);
            } else {
                g2.setColor(hovered ? UITheme.SECONDARY_BG : UITheme.INPUT_BG);
                g2.fill(shape);
                g2.setStroke(new BasicStroke(1f));
                g2.setColor(hovered ? UITheme.ELECTRIC_BLUE : UITheme.INPUT_BORDER);
                g2.draw(shape);
            }

            g2.setFont(getFont());
            g2.setColor(isSelected() ? UITheme.TEXT_WHITE : (hovered ? UITheme.TEXT_LIGHT : UITheme.TEXT_SLATE));
            FontMetrics fm = g2.getFontMetrics();
            int tx = (w - fm.stringWidth(getText())) / 2;
            int ty = (h - fm.getHeight()) / 2 + fm.getAscent();
            g2.drawString(getText(), tx, ty);
            g2.dispose();
        }
    }

    private static final class SchedulePreviewBanner extends UITheme.SolidCard {
        private String previewText = "";
        private boolean isError = false;

        SchedulePreviewBanner() {
            super(UITheme.BG_NAVY, UITheme.INPUT_BORDER);
            setPreferredSize(new Dimension(450, 58));
            setMinimumSize(new Dimension(360, 58));
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 58));
        }

        void setPreview(String text, boolean error) {
            this.previewText = text != null ? text : "";
            this.isError = error;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            g2.setFont(UITheme.FONT_METRIC_LABEL);
            g2.setColor(UITheme.TEXT_SLATE);
            g2.drawString("SCHEDULE PREVIEW", 16, 21);

            g2.setFont(new Font("Segoe UI", Font.BOLD, 15));
            g2.setColor(isError ? UITheme.STATUS_RED_TEXT : UITheme.ACCENT_YELLOW);
            g2.drawString(previewText, 16, 44);
            g2.dispose();
        }
    }

    private static final class ParsedSchedule {
        final boolean[] days;
        final int startIndex;
        final int endIndex;

        ParsedSchedule(boolean[] days, int startIndex, int endIndex) {
            this.days = days;
            this.startIndex = startIndex;
            this.endIndex = endIndex;
        }
    }

    private static ParsedSchedule parseSchedule(String raw) {
        boolean[] days = new boolean[7];
        int startIndex = findTimeSlotIndex("8:00 AM", 6);
        int endIndex = findTimeSlotIndex("5:00 PM", 24);

        if (raw == null || raw.isBlank()) {
            days[0] = days[2] = days[4] = true;
            return new ParsedSchedule(days, startIndex, endIndex);
        }

        String daysPart = raw;
        Matcher m = TIME_RANGE_PATTERN.matcher(raw);
        if (m.find()) {
            int parsedStart = findTimeSlotIndex(normalizeTimeToken(m.group(1)), -1);
            int parsedEnd = findTimeSlotIndex(normalizeTimeToken(m.group(2)), -1);
            if (parsedStart >= 0) {
                startIndex = parsedStart;
            }
            if (parsedEnd >= 0) {
                endIndex = parsedEnd;
            }
            daysPart = (raw.substring(0, m.start()) + " " + raw.substring(m.end())).trim();
        }

        String lower = daysPart.toLowerCase(Locale.ROOT);
        boolean matchedAnyDay = false;

        if (lower.contains("daily") || lower.contains("everyday") || lower.contains("mon-sun")) {
            for (int i = 0; i < 7; i++) {
                days[i] = true;
            }
            matchedAnyDay = true;
        } else if (lower.contains("mon-sat")) {
            for (int i = 0; i < 6; i++) {
                days[i] = true;
            }
            matchedAnyDay = true;
        } else if (lower.contains("mon-fri") || lower.contains("weekdays")) {
            for (int i = 0; i < 5; i++) {
                days[i] = true;
            }
            matchedAnyDay = true;
        } else if (lower.contains("sat-sun") || lower.contains("weekends")) {
            days[5] = days[6] = true;
            matchedAnyDay = true;
        } else {
            String[] threeLetter = {"mon", "tue", "wed", "thu", "fri", "sat", "sun"};
            for (int i = 0; i < threeLetter.length; i++) {
                if (lower.contains(threeLetter[i])) {
                    days[i] = true;
                    matchedAnyDay = true;
                }
            }
            if (!matchedAnyDay) {
                String compact = daysPart.replaceAll("[\\s,/]+", "");
                for (int i = 0; i < compact.length(); i++) {
                    String two = (i + 1 < compact.length())
                            ? compact.substring(i, i + 2).toLowerCase(Locale.ROOT)
                            : "";
                    if ("th".equals(two)) {
                        days[3] = true;
                        matchedAnyDay = true;
                        i++;
                        continue;
                    }
                    if ("su".equals(two)) {
                        days[6] = true;
                        matchedAnyDay = true;
                        i++;
                        continue;
                    }
                    char c = Character.toLowerCase(compact.charAt(i));
                    switch (c) {
                        case 'm' -> {
                            days[0] = true;
                            matchedAnyDay = true;
                        }
                        case 't' -> {
                            days[1] = true;
                            matchedAnyDay = true;
                        }
                        case 'w' -> {
                            days[2] = true;
                            matchedAnyDay = true;
                        }
                        case 'f' -> {
                            days[4] = true;
                            matchedAnyDay = true;
                        }
                        case 's' -> {
                            days[5] = true;
                            matchedAnyDay = true;
                        }
                        default -> {
                        }
                    }
                }
            }
        }

        if (!matchedAnyDay) {
            days[0] = days[2] = days[4] = true;
        }
        if (endIndex <= startIndex && startIndex + 2 < TIME_SLOTS.length) {
            endIndex = startIndex + 2;
        }
        return new ParsedSchedule(days, startIndex, endIndex);
    }

    private static String normalizeTimeToken(String token) {
        if (token == null) {
            return "";
        }
        String cleaned = token.trim().toUpperCase(Locale.ROOT).replaceAll("\\s+", "");
        String period = cleaned.endsWith("AM") ? "AM" : (cleaned.endsWith("PM") ? "PM" : "");
        if (period.isEmpty()) {
            return "";
        }
        String numPart = cleaned.substring(0, cleaned.length() - 2);
        String[] parts = numPart.split(":");
        try {
            int hour = Integer.parseInt(parts[0]);
            int minute = parts.length > 1 ? Integer.parseInt(parts[1]) : 0;
            minute = (minute >= 15 && minute < 45) ? 30 : 0;
            return String.format("%d:%02d %s", hour, minute, period);
        } catch (NumberFormatException ex) {
            return "";
        }
    }

    private static int findTimeSlotIndex(String normalized, int fallback) {
        for (int i = 0; i < TIME_SLOTS.length; i++) {
            if (TIME_SLOTS[i].equalsIgnoreCase(normalized)) {
                return i;
            }
        }
        return fallback;
    }

    private static String formatSchedule(boolean[] days, String startTime, String endTime) {
        String daysLabel;
        if (matchesMask(days, true, true, true, true, true, true, true)) {
            daysLabel = "Daily";
        } else if (matchesMask(days, true, true, true, true, true, true, false)) {
            daysLabel = "Mon-Sat";
        } else if (matchesMask(days, true, true, true, true, true, false, false)) {
            daysLabel = "Mon-Fri";
        } else if (matchesMask(days, true, false, true, false, true, false, false)) {
            daysLabel = "MWF";
        } else if (matchesMask(days, false, true, false, true, false, true, false)) {
            daysLabel = "TThS";
        } else if (matchesMask(days, false, true, false, true, false, false, false)) {
            daysLabel = "TTh";
        } else if (matchesMask(days, false, false, false, false, false, true, true)) {
            daysLabel = "Sat-Sun";
        } else {
            List<String> selected = new ArrayList<>();
            for (int i = 0; i < DAY_LABELS.length; i++) {
                if (days[i]) {
                    selected.add(DAY_LABELS[i]);
                }
            }
            daysLabel = String.join(", ", selected);
        }
        return daysLabel + " " + startTime + " - " + endTime;
    }

    private static boolean matchesMask(boolean[] days, boolean... expected) {
        if (days.length != expected.length) {
            return false;
        }
        for (int i = 0; i < expected.length; i++) {
            if (days[i] != expected[i]) {
                return false;
            }
        }
        return true;
    }

    private void handleAddPlan() {
        String name = DialogTheme.showInput(this, "Plan Name:");
        if (name == null || name.trim().isEmpty()) {
            return;
        }
        String priceStr = DialogTheme.showInput(this, "Price (PHP):", "1500");
        if (priceStr == null) {
            return;
        }
        String monthsStr = DialogTheme.showInput(this, "Duration (Months):", "1");
        if (monthsStr == null) {
            return;
        }
        String desc = DialogTheme.showInput(this, "Description:", "Custom plan");
        if (desc == null) {
            return;
        }

        try {
            double price = Double.parseDouble(priceStr.trim());
            int months = Integer.parseInt(monthsStr.trim());
            if (price < 0 || months <= 0) {
                throw new NumberFormatException();
            }

            manager.addPlan(name.trim(), price, months, desc.trim());
            reloadAll();
        } catch (IllegalArgumentException ex) {
            DialogTheme.showMessage(this,
                    "Price must be a non-negative number and duration a positive whole number.",
                    "Invalid Input", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleRemovePlan() {
        if (!requireSelection(tblPlans, "plan")) {
            return;
        }
        if (!confirmRemoval("plan")) {
            return;
        }
        int planId = Integer.parseInt(plansModel.getValueAt(tblPlans.getSelectedRow(), 0).toString());
        manager.deletePlan(planId);
        reloadAll();
    }

    private void editPlanPrice() {
        if (!requireSelection(tblPlans, "plan")) {
            return;
        }
        int row = tblPlans.getSelectedRow();
        MembershipPlan plan = manager.getPlans().get(row);
        String input = DialogTheme.showInput(this, "New Price (PHP):", plan.getPrice());

        if (input != null && !input.trim().isEmpty()) {
            try {
                double price = Double.parseDouble(input.trim());
                if (price < 0) {
                    throw new NumberFormatException();
                }

                manager.updatePlanPrice(plan.getPlanID(), price);
                reloadAll();
                tblPlans.setRowSelectionInterval(row, row);
            } catch (NumberFormatException ex) {
                DialogTheme.showMessage(this, "Please enter a valid non-negative number.",
                        "Invalid Price", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void handleLogout() {
        int confirm = DialogTheme.showConfirm(this, "Are you sure you want to logout?",
                "Confirm Logout", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            UITheme.switchFrame(this, new LoginForm());
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new AdminDashboard().setVisible(true));
    }
}

package ui;

import models.Attendance;
import models.Member;
import models.Session;
import models.Trainer;
import services.GymSystemManager;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.text.ParseException;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class TrainerDashboard extends JFrame {
    private static final DateTimeFormatter DATE_TIME_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final DateTimeFormatter TIME_12H_FMT = DateTimeFormatter.ofPattern("h:mm a", Locale.ENGLISH);
    private static final String DATE_PLACEHOLDER = "yyyy-MM-dd";

    private final Trainer currentTrainer;
    private final GymSystemManager manager = GymSystemManager.getInstance();

    private JPanel mainPanel;
    private JPanel headerBar;
    private JScrollPane dashboardScrollPane;
    private JPanel scrollContentPanel;
    private JPanel heroPanel;
    private JLabel lblLogo;
    private JLabel lblHeroHeadline;
    private JLabel lblHeroSubheadline;
    private JLabel DashboardTitle;
    private JLabel Subtitle = new JLabel();
    private JPanel welcomeCardPanel;
    private JLabel lblWelcomeBody;
    private JPanel cardTrainerId;
    private JPanel cardSpecialization;
    private JLabel lblTrainerIdValue;
    private JLabel lblSpecializationValue;
    private JTabbedPane tabbedPane1;
    private JPanel tabMySessions;
    private JScrollPane sessionsScrollPane;
    private JTable tblSessions;
    private JButton cancelSessionButton;
    private JButton markCompletedButton;
    private JButton updateScheduleButton;
    private JButton createSessionButton;
    private JPanel tabMarkAttendance;
    private JComboBox<String> cmbSessionFilter;
    private JScrollPane attendanceScrollPane;
    private JTable tblAttendance;
    private JButton markPresentButton;
    private JButton markAbsentButton;
    private JButton btnLogout;

    private DefaultTableModel sessionsModel;
    private DefaultTableModel attendanceModel;

    private List<Session> displayedSessions = new ArrayList<>();
    private List<Member> displayedAttendanceMembers = new ArrayList<>();
    private boolean updatingCombo = false;

    public TrainerDashboard(Trainer trainer) {
        this.currentTrainer = trainer;

        setContentPane(mainPanel);
        UITheme.configureAdaptiveFrame(this, "Hussle Fitness - Trainer Dashboard");

        applyTheme();
        populateHeader();
        setupTablesAndCombos();
        setupListeners();
        refreshSessions();
    }

    public TrainerDashboard() {
        this(null);
    }

    private void createUIComponents() {
        headerBar = new UITheme.HeaderBarPanel();
        lblLogo = UITheme.createHeaderLogoLabel(getClass(), UITheme.LOGO_HORIZONTAL_ASSET, UITheme.LOGO_STACKED_ASSET, UITheme.HEADER_LOGO_HEIGHT);
        btnLogout = UITheme.createLogoutButton();

        scrollContentPanel = new UITheme.ScrollableDarkPanel(820);
        heroPanel = new UITheme.HeroHeaderPanel(
                UITheme.loadImage(getClass(), UITheme.GYM_HERO_BG_ASSET),
                UITheme.HeroHeaderPanel.DEFAULT_HERO_HEIGHT
        );
        lblHeroHeadline = new UITheme.HeroHeadlineLabel("HUSS.", " HUSS. HUSS.");
        lblHeroSubheadline = new UITheme.HeroSubheadlineLabel(
                "In this town, everybody goes out partying except us. Ready to join the few?",
                520
        );

        welcomeCardPanel = new UITheme.SolidCard();
        lblWelcomeBody = new UITheme.WrappingParagraphLabel(
                "Ready to put in the work? Manage your daily schedules, coordinate training slots, and keep track of everyone on the gym floor. "
                        + "Check back here to view your active roster, update class availability, and ensure every athlete is accounted for.",
                "Huss. Huss. Huss."
        );
        cardTrainerId = new UITheme.SolidCard();
        cardSpecialization = new UITheme.SolidCard();

        tabMySessions = new UITheme.SolidCard();
        tabMarkAttendance = new UITheme.SolidCard();

        cancelSessionButton = UITheme.createDangerButton("CANCEL SESSION", 156, 40);
        markCompletedButton = UITheme.createSecondaryButton("MARK COMPLETED", 162, 40);
        updateScheduleButton = UITheme.createSecondaryButton("UPDATE SCHEDULE", 164, 40);
        createSessionButton = UITheme.createPrimaryButton("CREATE SESSION", 162, 40);
        markAbsentButton = UITheme.createDangerButton("MARK ABSENT", 156, 40);
        markPresentButton = UITheme.createPrimaryButton("MARK PRESENT", 172, 40);
    }

    private void applyTheme() {
        mainPanel.setBackground(UITheme.BG_NAVY);
        UITheme.styleDarkScrollPane(dashboardScrollPane, false);
        dashboardScrollPane.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_AS_NEEDED);

        DashboardTitle.setFont(UITheme.FONT_PORTAL_TITLE);
        DashboardTitle.setForeground(UITheme.TEXT_WHITE);
        DashboardTitle.setHorizontalAlignment(SwingConstants.CENTER);

        UITheme.styleDarkTabbedPane(tabbedPane1);
        UITheme.styleDarkComboBox(cmbSessionFilter);
    }

    private void populateHeader() {
        if (currentTrainer != null) {
            DashboardTitle.setText("Trainer Portal - " + currentTrainer.getName());

            String userIdText = currentTrainer.getUserID() != null && !currentTrainer.getUserID().isBlank()
                    ? currentTrainer.getUserID()
                    : "N/A";
            String specText = currentTrainer.getSpecialization() != null && !currentTrainer.getSpecialization().isBlank()
                    ? currentTrainer.getSpecialization()
                    : "General Fitness";

            lblTrainerIdValue.setText(userIdText);
            lblSpecializationValue.setText(specText);
            Subtitle.setText("User ID: " + userIdText + "   |   Specialization: " + specText);
        } else {
            DashboardTitle.setText("Trainer Portal - All Trainers");
            lblTrainerIdValue.setText("All Trainers");
            lblSpecializationValue.setText("All Specialties");
            Subtitle.setText("Preview Mode");
        }
    }

    private void setupTablesAndCombos() {
        sessionsModel = new DefaultTableModel(
                new Object[]{"Session ID", "Type", "Schedule Date", "Enrolled", "Status"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tblSessions.setModel(sessionsModel);
        UITheme.styleDarkTable(tblSessions, sessionsScrollPane, 4);

        attendanceModel = new DefaultTableModel(
                new Object[]{"User ID", "Member Name", "Plan", "Attendance Status"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tblAttendance.setModel(attendanceModel);
        UITheme.styleDarkTable(tblAttendance, attendanceScrollPane, 3);
    }

    private void refreshSessions() {
        int prevFilterIdx = cmbSessionFilter.getSelectedIndex();

        displayedSessions = manager.getSessionsForTrainer(currentTrainer);
        sessionsModel.setRowCount(0);

        updatingCombo = true;
        cmbSessionFilter.removeAllItems();
        for (Session s : displayedSessions) {
            String dateStr = s.getSessionDate() != null ? s.getSessionDate().format(DATE_TIME_FMT) : "";
            sessionsModel.addRow(new Object[]{
                    "SES-" + s.getSessionID(),
                    s.getType(),
                    dateStr,
                    s.getEnrolledMembers().size() + " / " + s.getMaxCapacity(),
                    s.getStatus()
            });
            cmbSessionFilter.addItem("SES-" + s.getSessionID() + " - " + s.getType());
        }
        if (prevFilterIdx >= 0 && prevFilterIdx < cmbSessionFilter.getItemCount()) {
            cmbSessionFilter.setSelectedIndex(prevFilterIdx);
        } else if (cmbSessionFilter.getItemCount() > 0) {
            cmbSessionFilter.setSelectedIndex(0);
        }
        updatingCombo = false;

        refreshAttendanceTable();
    }

    private void refreshAttendanceTable() {
        attendanceModel.setRowCount(0);
        displayedAttendanceMembers = new ArrayList<>();

        int idx = cmbSessionFilter.getSelectedIndex();
        if (idx < 0 || idx >= displayedSessions.size()) {
            return;
        }
        Session selected = displayedSessions.get(idx);
        for (Member m : selected.getEnrolledMembers()) {
            displayedAttendanceMembers.add(m);
            String planName = m.getMembershipPlan() != null ? m.getMembershipPlan().getPlanName() : "None";
            Attendance record = manager.findAttendance(m, selected);
            String status = record == null ? "Pending" : (record.isPresent() ? "Present" : "Absent");
            attendanceModel.addRow(new Object[]{
                    m.getUserID(), m.getName(), planName, status
            });
        }
    }

    private void setupListeners() {
        cmbSessionFilter.addActionListener(e -> {
            if (!updatingCombo) {
                refreshAttendanceTable();
            }
        });
        createSessionButton.addActionListener(e -> handleCreateSession());
        updateScheduleButton.addActionListener(e -> handleUpdateSchedule());
        markCompletedButton.addActionListener(e -> handleCompleteSession());
        cancelSessionButton.addActionListener(e -> handleCancelSession());
        markPresentButton.addActionListener(e -> handleMarkAttendance(true));
        markAbsentButton.addActionListener(e -> handleMarkAttendance(false));
        btnLogout.addActionListener(e -> handleLogout());
    }

    private void handleCreateSession() {
        if (currentTrainer == null) {
            DialogTheme.showMessage(this, "No trainer account is currently loaded.", "Trainer Required", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String defaultType = (currentTrainer.getSpecialization() != null && !currentTrainer.getSpecialization().isBlank())
                ? currentTrainer.getSpecialization()
                : "General Fitness";

        UITheme.DarkTextField tfType = new UITheme.DarkTextField("Session type", 40);
        tfType.setText(defaultType);
        tfType.setPreferredSize(new Dimension(210, 40));

        UITheme.DarkTextField tfDate = new UITheme.DarkTextField(DATE_PLACEHOLDER, 40);
        tfDate.setPreferredSize(new Dimension(210, 40));

        JComboBox<String> cmbTime = createTimeDropdown();
        cmbTime.setSelectedItem("9:00 AM");

        JSpinner capacitySpinner = createDarkIntegerSpinner(15, 1, 200);

        JPanel form = new JPanel(new GridLayout(0, 2, 12, 10));
        form.setOpaque(false);
        form.add(new JLabel("Trainer:"));
        form.add(new JLabel(currentTrainer.getName()));
        form.add(new JLabel("Session Type:"));
        form.add(tfType);
        form.add(new JLabel("Date:"));
        form.add(tfDate);
        form.add(new JLabel("Time:"));
        form.add(cmbTime);
        form.add(new JLabel("Max Capacity:"));
        form.add(capacitySpinner);

        int result = DialogTheme.showConfirm(
                this,
                form,
                "Create Training Session",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        );
        if (result != JOptionPane.OK_OPTION) {
            return;
        }

        try {
            capacitySpinner.commitEdit();

            String type = tfType.getText().trim();
            if (type.isEmpty()) {
                throw new IllegalArgumentException("Session type cannot be empty.");
            }
            String dateText = tfDate.getText().trim();
            if (dateText.isEmpty() || DATE_PLACEHOLDER.equalsIgnoreCase(dateText)) {
                DialogTheme.showMessage(
                        this,
                        "Please enter a valid date using yyyy-MM-dd format.",
                        "Invalid Date",
                        JOptionPane.ERROR_MESSAGE
                );
                return;
            }
            LocalDate date = LocalDate.parse(dateText, DATE_FMT);
            String selectedTime = (String) cmbTime.getSelectedItem();
            LocalTime time = LocalTime.parse(selectedTime, TIME_12H_FMT);
            LocalDateTime dateTime = LocalDateTime.of(date, time);
            if (!dateTime.isAfter(LocalDateTime.now())) {
                throw new IllegalArgumentException("Session date and time must be in the future.");
            }
            int capacity = ((Number) capacitySpinner.getValue()).intValue();

            Session created = manager.createSession(currentTrainer, dateTime, type, capacity);
            refreshSessions();
            DialogTheme.showMessage(
                    this,
                    "Created session SES-" + created.getSessionID()
                            + "\nType: " + created.getType()
                            + "\nSchedule: " + created.getSessionDate().format(DATE_TIME_FMT)
                            + "\nMax Capacity: " + created.getMaxCapacity(),
                    "Session Created",
                    JOptionPane.INFORMATION_MESSAGE
            );
        } catch (DateTimeParseException ex) {
            DialogTheme.showMessage(
                    this,
                    "Invalid date format. Use yyyy-MM-dd.",
                    "Invalid Date",
                    JOptionPane.ERROR_MESSAGE
            );
        } catch (ParseException ex) {
            DialogTheme.showMessage(
                    this,
                    "Please enter a valid capacity.",
                    "Invalid Input",
                    JOptionPane.ERROR_MESSAGE
            );
        } catch (IllegalArgumentException ex) {
            DialogTheme.showMessage(this, ex.getMessage(), "Invalid Input", JOptionPane.ERROR_MESSAGE);
        }
    }

    private static String[] build12HourTimeSlots() {
        String[] slots = new String[16];
        for (int i = 0; i < slots.length; i++) {
            slots[i] = LocalTime.of(6 + i, 0).format(TIME_12H_FMT);
        }
        return slots;
    }

    private static JComboBox<String> createTimeDropdown() {
        JComboBox<String> combo = new JComboBox<>(build12HourTimeSlots());
        UITheme.styleDarkComboBox(combo);
        combo.setPreferredSize(new Dimension(210, 40));
        combo.setMinimumSize(new Dimension(180, 40));
        return combo;
    }

    private void handleUpdateSchedule() {
        int row = tblSessions.getSelectedRow();
        if (row == -1 || row >= displayedSessions.size()) {
            DialogTheme.showMessage(this, "Please select a session first.", "Selection Required", JOptionPane.WARNING_MESSAGE);
            return;
        }
        Session session = displayedSessions.get(row);
        if ("Cancelled".equalsIgnoreCase(session.getStatus())) {
            DialogTheme.showMessage(this, "Cancelled sessions cannot be rescheduled.", "Cannot Reschedule", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if ("Completed".equalsIgnoreCase(session.getStatus())) {
            DialogTheme.showMessage(this, "Completed sessions cannot be rescheduled.", "Cannot Reschedule", JOptionPane.WARNING_MESSAGE);
            return;
        }

        LocalDateTime initial = session.getSessionDate() != null
                ? session.getSessionDate()
                : LocalDate.now().plusDays(1).atTime(9, 0);
        JSpinner dateSpinner = createDarkDateTimeSpinner(initial);

        JPanel form = new JPanel(new GridLayout(0, 2, 12, 10));
        form.setOpaque(false);
        form.add(new JLabel("Session:"));
        form.add(new JLabel("SES-" + session.getSessionID() + " - " + session.getType()));
        form.add(new JLabel("New Date & Time:"));
        form.add(dateSpinner);

        int result = DialogTheme.showConfirm(
                this,
                form,
                "Update Session Schedule",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        );
        if (result != JOptionPane.OK_OPTION) {
            return;
        }

        try {
            dateSpinner.commitEdit();
            LocalDateTime newDate = toLocalDateTime((Date) dateSpinner.getValue());
            if (!newDate.isAfter(LocalDateTime.now())) {
                DialogTheme.showMessage(
                        this,
                        "New session schedule must be in the future.",
                        "Invalid Date",
                        JOptionPane.WARNING_MESSAGE
                );
                return;
            }
            manager.updateSessionDate(session.getSessionID(), newDate);
            refreshSessions();
            DialogTheme.showMessage(this, "Session schedule updated.", "Updated", JOptionPane.INFORMATION_MESSAGE);
        } catch (ParseException ex) {
            DialogTheme.showMessage(
                    this,
                    "Invalid format. Use yyyy-MM-dd HH:mm (e.g. 2026-12-10 09:00).",
                    "Invalid Date",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void handleCompleteSession() {
        int row = tblSessions.getSelectedRow();
        if (row == -1 || row >= displayedSessions.size()) {
            DialogTheme.showMessage(this, "Please select a session to mark as completed.", "Selection Required", JOptionPane.WARNING_MESSAGE);
            return;
        }
        Session session = displayedSessions.get(row);
        if ("Completed".equalsIgnoreCase(session.getStatus())) {
            DialogTheme.showMessage(this, "This session is already marked as completed.", "Already Completed", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if ("Cancelled".equalsIgnoreCase(session.getStatus())) {
            DialogTheme.showMessage(this, "Cancelled sessions cannot be marked as completed.", "Cannot Complete", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int confirm = DialogTheme.showConfirm(
                this,
                "Mark session SES-" + session.getSessionID() + " as completed?",
                "Confirm Completion",
                JOptionPane.YES_NO_OPTION
        );
        if (confirm == JOptionPane.YES_OPTION) {
            manager.completeSession(session.getSessionID());
            refreshSessions();
        }
    }

    private void handleCancelSession() {
        int row = tblSessions.getSelectedRow();
        if (row == -1 || row >= displayedSessions.size()) {
            DialogTheme.showMessage(this, "Please select a session to cancel.", "Selection Required", JOptionPane.WARNING_MESSAGE);
            return;
        }
        Session session = displayedSessions.get(row);
        if ("Cancelled".equalsIgnoreCase(session.getStatus())) {
            DialogTheme.showMessage(this, "This session is already cancelled.", "Already Cancelled", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if ("Completed".equalsIgnoreCase(session.getStatus())) {
            DialogTheme.showMessage(this, "Completed sessions cannot be cancelled.", "Cannot Cancel", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int confirm = DialogTheme.showConfirm(this, "Cancel session SES-" + session.getSessionID() + "?", "Confirm Cancel", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            manager.cancelSession(session.getSessionID());
            refreshSessions();
        }
    }

    private void handleMarkAttendance(boolean present) {
        int sessionIdx = cmbSessionFilter.getSelectedIndex();
        if (sessionIdx < 0 || sessionIdx >= displayedSessions.size()) {
            DialogTheme.showMessage(this, "Please select a session first.", "Selection Required", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int row = tblAttendance.getSelectedRow();
        if (row == -1 || row >= displayedAttendanceMembers.size()) {
            DialogTheme.showMessage(this, "Please select a member first.", "Selection Required", JOptionPane.WARNING_MESSAGE);
            return;
        }
        Session session = displayedSessions.get(sessionIdx);
        Member member = displayedAttendanceMembers.get(row);
        manager.markAttendance(member, session, present);
        refreshAttendanceTable();
    }

    private void handleLogout() {
        int confirm = DialogTheme.showConfirm(this, "Are you sure you want to logout?", "Confirm Logout", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            UITheme.switchFrame(this, new LoginForm());
        }
    }

    private static JSpinner createDarkDateTimeSpinner(LocalDateTime initial) {
        Date initialDate = Date.from(initial.atZone(ZoneId.systemDefault()).toInstant());
        SpinnerDateModel model = new SpinnerDateModel(initialDate, null, null, Calendar.MINUTE);
        JSpinner spinner = new JSpinner(model);
        JSpinner.DateEditor editor = new JSpinner.DateEditor(spinner, "yyyy-MM-dd HH:mm");
        spinner.setEditor(editor);
        styleDarkSpinner(spinner);
        return spinner;
    }

    private static JSpinner createDarkIntegerSpinner(int value, int min, int max) {
        JSpinner spinner = new JSpinner(new SpinnerNumberModel(value, min, max, 1));
        styleDarkSpinner(spinner);
        return spinner;
    }

    private static void styleDarkSpinner(JSpinner spinner) {
        spinner.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        spinner.setBackground(UITheme.INPUT_BG);
        spinner.setForeground(UITheme.TEXT_WHITE);
        spinner.setBorder(new LineBorder(UITheme.INPUT_BORDER, 1, true));
        spinner.setPreferredSize(new Dimension(210, 40));

        JComponent editor = spinner.getEditor();
        if (editor != null) {
            editor.setBackground(UITheme.INPUT_BG);
            editor.setForeground(UITheme.TEXT_WHITE);
            if (editor instanceof JSpinner.DefaultEditor defaultEditor) {
                JFormattedTextField tf = defaultEditor.getTextField();
                tf.setFont(new Font("Segoe UI", Font.PLAIN, 14));
                tf.setBackground(UITheme.INPUT_BG);
                tf.setForeground(UITheme.TEXT_WHITE);
                tf.setCaretColor(UITheme.ELECTRIC_BLUE);
                tf.setBorder(new EmptyBorder(6, 10, 6, 10));
                tf.setHorizontalAlignment(SwingConstants.LEFT);
            }
        }

        for (Component c : spinner.getComponents()) {
            if (c instanceof JButton btn) {
                btn.setBackground(UITheme.SECONDARY_BG);
                btn.setForeground(UITheme.TEXT_LIGHT);
                btn.setBorder(new LineBorder(UITheme.SECONDARY_BORDER, 1));
                btn.setFocusPainted(false);
                btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            }
        }
    }

    private static LocalDateTime toLocalDateTime(Date date) {
        return Instant.ofEpochMilli(date.getTime())
                .atZone(ZoneId.systemDefault())
                .toLocalDateTime()
                .withSecond(0)
                .withNano(0);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new TrainerDashboard().setVisible(true));
    }
}

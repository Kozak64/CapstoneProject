package ui;

import exceptions.SessionFullException;
import models.*;
import services.GymSystemManager;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class MemberDashboard extends JFrame {
    private static final DateTimeFormatter DATE_TIME_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private JPanel mainPanel;
    private JPanel headerBar;
    private JScrollPane dashboardScrollPane;
    private JPanel scrollContentPanel;
    private JPanel heroPanel;
    private JLabel lblLogo;
    private JLabel lblHeroHeadline;
    private JLabel lblHeroSubheadline;

    private JLabel lblDashboardTitle;
    private JPanel welcomeCardPanel;
    private JLabel lblWelcomeBody;
    private JPanel cardCurrentPlan;
    private JPanel cardExpiryDate;
    private JPanel cardStatus;
    private JLabel lblPlanValue;
    private JLabel lblExpiryValue;
    private JLabel lblStatusValue;

    private JTabbedPane tabbedPane;

    private JPanel tabBookSession;
    private JScrollPane sessionsScrollPane;
    private JTable tblSessions;
    private JButton btnBookSession;
    private JButton btnCancelSession;

    private JPanel tabRenewPlan;
    private JComboBox<String> cmbPlans;
    private JComboBox<String> cmbPaymentMethod;
    private JPanel priceCardPanel;
    private JLabel lblPlanPrice;
    private JLabel lblPlanDescription;
    private JButton btnRenewPay;

    private JPanel tabAttendance;
    private JScrollPane attendanceScrollPane;
    private JTable tblAttendance;

    private JButton btnLogout;

    private final Member currentMember;
    private final GymSystemManager manager = GymSystemManager.getInstance();

    private DefaultTableModel sessionModel;
    private DefaultTableModel attendanceModel;
    private List<Session> displayedSessions = new ArrayList<>();
    private List<MembershipPlan> availablePlans = new ArrayList<>();

    public MemberDashboard(Member member) {
        this.currentMember = member;

        setContentPane(mainPanel);
        UITheme.configureAdaptiveFrame(this, "Hussle Fitness - Member Dashboard");

        applyTheme();
        populateMemberHeader();
        setupTablesAndCombos();
        setupListeners();
        refreshAll();
    }

    public MemberDashboard() {
        this(null);
    }

    private void createUIComponents() {
        headerBar = new UITheme.HeaderBarPanel();
        lblLogo = UITheme.createHeaderLogoLabel(getClass(), UITheme.LOGO_HORIZONTAL_ASSET, UITheme.LOGO_STACKED_ASSET, UITheme.HEADER_LOGO_HEIGHT);
        btnLogout = UITheme.createLogoutButton();

        scrollContentPanel = new UITheme.ScrollableDarkPanel(640);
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
                "Built for the ones who show up when it counts. "
                        + "Lock in your next class, hit the floor with our coaches, and track your attendance as you outwork yesterday and level up rep by rep.",
                "Huss. Huss. Huss."
        );
        cardCurrentPlan = new UITheme.SolidCard();
        cardExpiryDate = new UITheme.SolidCard();
        cardStatus = new UITheme.SolidCard();

        tabBookSession = new UITheme.SolidCard();
        tabRenewPlan = new UITheme.SolidCard();
        tabAttendance = new UITheme.SolidCard();
        priceCardPanel = new UITheme.SolidCard(UITheme.BG_NAVY, UITheme.INPUT_BORDER);

        btnCancelSession = UITheme.createDangerButton("CANCEL SESSION", 164, 40);
        btnBookSession = UITheme.createPrimaryButton("BOOK SELECTED SESSION", 220, 40);
        btnRenewPay = UITheme.createPrimaryButton("PROCESS PAYMENT / RENEW", 260, 42);
    }

    private void applyTheme() {
        mainPanel.setBackground(UITheme.BG_NAVY);
        UITheme.styleDarkScrollPane(dashboardScrollPane, false);
        dashboardScrollPane.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_AS_NEEDED);

        lblDashboardTitle.setFont(UITheme.FONT_PORTAL_TITLE);
        lblDashboardTitle.setForeground(UITheme.TEXT_WHITE);
        lblDashboardTitle.setHorizontalAlignment(SwingConstants.CENTER);

        lblPlanPrice.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblPlanPrice.setForeground(UITheme.ACCENT_YELLOW);

        lblPlanDescription.setFont(UITheme.FONT_BODY);
        lblPlanDescription.setForeground(UITheme.TEXT_BODY_SOFT);
        lblPlanDescription.setHorizontalAlignment(SwingConstants.CENTER);

        UITheme.styleDarkTabbedPane(tabbedPane);
        UITheme.styleDarkComboBox(cmbPlans);
        UITheme.styleDarkComboBox(cmbPaymentMethod);
    }

    private void populateMemberHeader() {
        if (currentMember != null) {
            lblDashboardTitle.setText(currentMember.getDashBoardTitle());

            String planName = (currentMember.getMembershipPlan() != null)
                    ? currentMember.getMembershipPlan().getPlanName()
                    : "No Active Plan";
            String expiryText = (currentMember.getExpiryDate() != null)
                    ? currentMember.getExpiryDate().toString()
                    : "N/A";
            String statusText = currentMember.getStatus() != null ? currentMember.getStatus() : "Inactive";

            lblPlanValue.setText(planName);
            lblExpiryValue.setText(expiryText);
            lblStatusValue.setText(statusText);
            lblStatusValue.setIcon(new UITheme.StatusDotIcon(resolveStatusColor(statusText), 12));
        } else {
            lblDashboardTitle.setText("Member Portal - Guest Member");
            lblPlanValue.setText("No Active Plan");
            lblExpiryValue.setText("N/A");
            lblStatusValue.setText("Preview Mode");
            lblStatusValue.setIcon(new UITheme.StatusDotIcon(UITheme.STATUS_AMBER, 12));
        }
    }

    private Color resolveStatusColor(String statusText) {
        if (statusText == null) {
            return UITheme.TEXT_SLATE;
        }
        String lower = statusText.trim().toLowerCase();
        if ("active".equals(lower)) {
            return UITheme.STATUS_GREEN;
        }
        if ("expired".equals(lower) || "pending".equals(lower)) {
            return UITheme.STATUS_AMBER;
        }
        return UITheme.STATUS_RED;
    }

    private void setupTablesAndCombos() {
        sessionModel = new DefaultTableModel(
                new Object[]{"Session ID", "Type", "Trainer", "Schedule Date", "Status"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tblSessions.setModel(sessionModel);
        UITheme.styleDarkTable(tblSessions, sessionsScrollPane, 4);
        tblSessions.getColumnModel().getColumn(0).setPreferredWidth(110);
        tblSessions.getColumnModel().getColumn(1).setPreferredWidth(180);
        tblSessions.getColumnModel().getColumn(2).setPreferredWidth(180);
        tblSessions.getColumnModel().getColumn(3).setPreferredWidth(160);
        tblSessions.getColumnModel().getColumn(4).setPreferredWidth(170);

        attendanceModel = new DefaultTableModel(
                new Object[]{"Attendance ID", "Session Date", "Session Type", "Status"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tblAttendance.setModel(attendanceModel);
        UITheme.styleDarkTable(tblAttendance, attendanceScrollPane, 3);
        tblAttendance.getColumnModel().getColumn(0).setPreferredWidth(140);
        tblAttendance.getColumnModel().getColumn(1).setPreferredWidth(190);
        tblAttendance.getColumnModel().getColumn(2).setPreferredWidth(260);
        tblAttendance.getColumnModel().getColumn(3).setPreferredWidth(150);

        availablePlans = manager.getPlans();
        cmbPlans.removeAllItems();
        for (MembershipPlan plan : availablePlans) {
            cmbPlans.addItem(plan.getPlanName() + " (" + plan.getDurationMonths() + " mo)");
        }

        cmbPaymentMethod.removeAllItems();
        cmbPaymentMethod.addItem("Cash");
        cmbPaymentMethod.addItem("GCash");
        cmbPaymentMethod.addItem("Credit/Debit Card");

        updatePriceDisplay();
    }

    private void refreshAll() {
        populateMemberHeader();
        refreshSessionsTable();
        refreshAttendanceTable();
    }

    private void refreshSessionsTable() {
        sessionModel.setRowCount(0);
        displayedSessions = manager.getSessions();
        for (Session s : displayedSessions) {
            String trainerName = s.getTrainer() != null ? s.getTrainer().getName() : "TBA";
            String dateStr = s.getSessionDate() != null ? s.getSessionDate().format(DATE_TIME_FMT) : "";
            String displayStatus;
            if ("Cancelled".equalsIgnoreCase(s.getStatus())) {
                displayStatus = "Cancelled";
            } else if ("Completed".equalsIgnoreCase(s.getStatus())) {
                displayStatus = "Completed";
            } else if (currentMember != null && s.getEnrolledMembers().contains(currentMember)) {
                displayStatus = "Booked";
            } else if (s.getEnrolledMembers().size() >= s.getMaxCapacity()) {
                displayStatus = "Full";
            } else {
                displayStatus = "Available (" + s.getEnrolledMembers().size() + "/" + s.getMaxCapacity() + ")";
            }
            sessionModel.addRow(new Object[]{
                    "SES-" + s.getSessionID(), s.getType(), trainerName, dateStr, displayStatus
            });
        }
    }

    private void refreshAttendanceTable() {
        attendanceModel.setRowCount(0);
        if (currentMember == null) {
            return;
        }
        for (Attendance a : manager.getAttendanceForMember(currentMember)) {
            String dateStr = a.getCheckInTime() != null ? a.getCheckInTime().format(DATE_TIME_FMT) : "";
            String sessionType = a.getSession() != null ? a.getSession().getType() : "General Gym Check-In";
            attendanceModel.addRow(new Object[]{
                    "ATT-" + a.getAttendanceID(), dateStr, sessionType, a.isPresent() ? "Present" : "Absent"
            });
        }
    }

    private void updatePriceDisplay() {
        int index = cmbPlans.getSelectedIndex();
        if (index >= 0 && index < availablePlans.size()) {
            MembershipPlan plan = availablePlans.get(index);
            lblPlanPrice.setText(String.format("Amount Due: PHP %,.2f", plan.getPrice()));
            String desc = resolvePlanDescription(plan);
            lblPlanDescription.setText("<html><div style='width:280px; text-align:center;'>" + escapeHtml(desc) + "</div></html>");
        } else {
            lblPlanPrice.setText("Amount Due: PHP 0.00");
            lblPlanDescription.setText("<html><div style='width:280px; text-align:center;'>No description available.</div></html>");
        }
        if (priceCardPanel != null) {
            priceCardPanel.revalidate();
            priceCardPanel.repaint();
        }
    }

    private static String resolvePlanDescription(MembershipPlan plan) {
        if (plan == null || plan.getDescription() == null || plan.getDescription().trim().isEmpty()) {
            return "No description available.";
        }
        return plan.getDescription().trim();
    }

    private static String escapeHtml(String text) {
        return text.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;");
    }

    private void setupListeners() {
        cmbPlans.addActionListener(e -> updatePriceDisplay());
        btnBookSession.addActionListener(e -> handleBookSession());
        btnCancelSession.addActionListener(e -> handleCancelSession());
        btnRenewPay.addActionListener(e -> handleRenewPayment());
        btnLogout.addActionListener(e -> handleLogout());
    }

    private void handleBookSession() {
        if (currentMember == null) {
            DialogTheme.showMessage(this, "No member account is currently loaded.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        int row = tblSessions.getSelectedRow();
        if (row == -1 || row >= displayedSessions.size()) {
            DialogTheme.showMessage(
                    this, "Please select a session from the table first.", "Selection Required", JOptionPane.WARNING_MESSAGE
            );
            return;
        }
        Session session = displayedSessions.get(row);
        try {
            manager.bookSession(currentMember, session.getSessionID());
            refreshSessionsTable();
            DialogTheme.showMessage(
                    this,
                    "Session SES-" + session.getSessionID() + " booked successfully!",
                    "Booking Confirmed",
                    JOptionPane.INFORMATION_MESSAGE
            );
        } catch (SessionFullException | IllegalStateException | IllegalArgumentException ex) {
            refreshSessionsTable();
            DialogTheme.showMessage(this, ex.getMessage(), "Cannot Book Session", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void handleCancelSession() {
        if (currentMember == null) {
            DialogTheme.showMessage(this, "No member account is currently loaded.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        int row = tblSessions.getSelectedRow();
        if (row == -1 || row >= displayedSessions.size()) {
            DialogTheme.showMessage(this, "Please select a booked session to cancel.", "Selection Required", JOptionPane.WARNING_MESSAGE);
            return;
        }
        Session session = displayedSessions.get(row);
        if ("Completed".equalsIgnoreCase(session.getStatus())) {
            DialogTheme.showMessage(this, "Cannot cancel a completed session.", "Session Completed", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if ("Cancelled".equalsIgnoreCase(session.getStatus())) {
            DialogTheme.showMessage(this, "This session is already cancelled.", "Already Cancelled", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!session.getEnrolledMembers().contains(currentMember)) {
            DialogTheme.showMessage(this, "You are not booked in this session.", "Not Booked", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int confirm = DialogTheme.showConfirm(
                this,
                "Are you sure you want to cancel session SES-" + session.getSessionID() + "?",
                "Confirm Cancel Session",
                JOptionPane.YES_NO_OPTION
        );
        if (confirm == JOptionPane.YES_OPTION) {
            manager.cancelBooking(currentMember, session.getSessionID());
            refreshSessionsTable();
            DialogTheme.showMessage(this, "Session SES-" + session.getSessionID() + " has been cancelled.", "Session Cancelled", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void handleRenewPayment() {
        if (currentMember == null) {
            DialogTheme.showMessage(
                    this, "No member account is currently loaded.", "Error", JOptionPane.ERROR_MESSAGE
            );
            return;
        }

        int selectedIndex = cmbPlans.getSelectedIndex();
        String method = (String) cmbPaymentMethod.getSelectedItem();

        if (selectedIndex < 0 || selectedIndex >= availablePlans.size() || method == null) {
            DialogTheme.showMessage(
                    this, "Please select a membership plan and payment method.", "Selection Required", JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        MembershipPlan selectedPlan = availablePlans.get(selectedIndex);
        String planDescription = resolvePlanDescription(selectedPlan);

        UITheme.DarkTextField tfAmount = new UITheme.DarkTextField("", 38);
        tfAmount.setText(String.format("%.2f", selectedPlan.getPrice()));
        tfAmount.setPreferredSize(new Dimension(220, 38));

        JPanel confirmPanel = new JPanel(new GridBagLayout());
        addConfirmRow(confirmPanel, 0, "Plan:", new JLabel(selectedPlan.getPlanName()));
        addConfirmRow(confirmPanel, 1, "Description:",
                new JLabel("<html><div style='width:220px;'>" + escapeHtml(planDescription) + "</div></html>"));
        addConfirmRow(confirmPanel, 2, "Required Price:", new JLabel(String.format("PHP %.2f", selectedPlan.getPrice())));
        addConfirmRow(confirmPanel, 3, "Duration:", new JLabel(selectedPlan.getDurationMonths() + " month(s)"));
        addConfirmRow(confirmPanel, 4, "Payment Method:", new JLabel(method));
        addConfirmRow(confirmPanel, 5, "Amount Paid (PHP):", tfAmount);

        int confirm = DialogTheme.showConfirm(
                this,
                confirmPanel,
                "Confirm Payment",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        );

        if (confirm != JOptionPane.OK_OPTION) {
            return;
        }

        try {
            double amountPaid = Double.parseDouble(tfAmount.getText().trim());
            Payment payment = manager.processPayment(currentMember, selectedPlan, method, amountPaid);
            refreshAll();

            DialogTheme.showMessage(
                    this,
                    "PAYMENT RECEIPT\n\n"
                            + "Payment ID: #" + payment.getPaymentID() + "\n"
                            + "Member: " + currentMember.getName() + "\n"
                            + "Plan: " + selectedPlan.getPlanName() + "\n"
                            + "Amount: PHP " + String.format("%.2f", payment.getAmount()) + "\n"
                            + "Duration: " + selectedPlan.getDurationMonths() + " month(s)\n"
                            + "Payment Method: " + payment.getMethod() + "\n"
                            + "Payment Date: " + payment.getPaymentDate() + "\n"
                            + "Expiry Date: " + currentMember.getExpiryDate() + "\n"
                            + "Status: " + currentMember.getStatus(),
                    "Payment Successful",
                    JOptionPane.INFORMATION_MESSAGE
            );
        } catch (NumberFormatException ex) {
            DialogTheme.showMessage(
                    this, "Please enter a valid numeric payment amount.", "Payment Failed", JOptionPane.ERROR_MESSAGE
            );
        } catch (Exception ex) {
            DialogTheme.showMessage(
                    this, "Payment failed: " + ex.getMessage(), "Payment Error", JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private static void addConfirmRow(JPanel panel, int row, String labelText, JComponent valueComp) {
        GridBagConstraints gbcLabel = new GridBagConstraints();
        gbcLabel.gridx = 0;
        gbcLabel.gridy = row;
        gbcLabel.anchor = GridBagConstraints.NORTHWEST;
        gbcLabel.insets = new Insets(4, 0, 4, 14);
        panel.add(new JLabel(labelText), gbcLabel);

        GridBagConstraints gbcVal = new GridBagConstraints();
        gbcVal.gridx = 1;
        gbcVal.gridy = row;
        gbcVal.weightx = 1.0;
        gbcVal.fill = GridBagConstraints.HORIZONTAL;
        gbcVal.anchor = GridBagConstraints.NORTHWEST;
        gbcVal.insets = new Insets(4, 0, 4, 0);
        panel.add(valueComp, gbcVal);
    }

    private void handleLogout() {
        int confirm = DialogTheme.showConfirm(
                this, "Are you sure you want to logout?", "Confirm Logout", JOptionPane.YES_NO_OPTION
        );
        if (confirm == JOptionPane.YES_OPTION) {
            UITheme.switchFrame(this, new LoginForm());
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new MemberDashboard().setVisible(true));
    }
}

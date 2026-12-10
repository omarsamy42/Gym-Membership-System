package gui;

import java.awt.*;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.List;
import java.util.function.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import model.*;
import service.*;
import storage.*;
import util.PasswordUtil;

/** Swing front end. Uses the same services and CSV files as the console app. */
public class GymGui {
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final DataStore store = new DataStore();
    private final AuthService auth;
    private final MemberService members;
    private final TrainerService trainers;
    private final PlanService plans;
    private final MembershipService memberships;
    private final SessionService sessions;
    private final ReportService reports;
    private final List<Runnable> refreshers = new ArrayList<>();
    private JFrame frame;
    private boolean admin;

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new GymGui().login());
    }

    private GymGui() {
        FileManager files = new FileManager("data");
        files.loadAll(store);
        store.setSaver(() -> files.saveAll(store));
        if (store.getUsers().isEmpty()) {
            store.getUsers().add(new User(1, "admin", PasswordUtil.hash("admin123"),
                    Role.ADMIN, "System Admin", "", ""));
            store.save();
        }
        auth = new AuthService(store);
        members = new MemberService(store);
        trainers = new TrainerService(store);
        plans = new PlanService(store);
        memberships = new MembershipService(store);
        sessions = new SessionService(store);
        reports = new ReportService(store);
    }

    private void login() {
        JTextField name = new JTextField(15);
        JPasswordField pass = new JPasswordField(15);
        Object[] form = {"Username", name, "Password", pass};
        while (JOptionPane.showConfirmDialog(null, form, "Gym login",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) == JOptionPane.OK_OPTION) {
            User user = auth.login(name.getText().trim(), new String(pass.getPassword()));
            if (user != null) { open(user); return; }
            JOptionPane.showMessageDialog(null, "Wrong username or password.");
        }
    }

    private void open(User user) {
        refreshers.clear();
        frame = new JFrame("Gym Management - " + user.getUsername() + " (" + user.getRole() + ")");
        JTabbedPane tabs = new JTabbedPane();
        Role role = user.getRole();
        admin = role == Role.ADMIN;

        if (role.canAccess(Feature.MEMBERS)) {
            tabs.add("Members", table("ID,Name,Phone,Email,Joined",
                () -> rows(members.getAllMembers(), m -> new Object[]{m.getId(), m.getName(), m.getPhone(), m.getEmail(), m.getJoinDate()}),
                button("Add", id -> form(v -> filled(members.addMember(v[0], v[1], v[2])), "Name", "Phone", "Email")),
                button("Edit", id -> { Member m = members.findMemberById(need(id));
                    form(v -> members.updateMember(m.getId(), v[0], v[1], v[2]), "Name=" + m.getName(), "Phone=" + m.getPhone(), "Email=" + m.getEmail()); }),
                button("Delete", id -> { if (sure(need(id))) members.deleteMember(id); })));
            tabs.add("Trainers", table("ID,Name,Specialty,Phone",
                () -> rows(trainers.getAllTrainers(), t -> new Object[]{t.getId(), t.getName(), t.getSpecialty(), t.getPhone()}),
                button("Add", id -> form(v -> filled(trainers.addTrainer(v[0], v[1], v[2])), "Name", "Specialty", "Phone")),
                button("Edit", id -> { Trainer t = trainers.findTrainerById(need(id));
                    form(v -> { if (v[0].isBlank() || v[1].isBlank() || v[2].isBlank()) filled(null);
                        trainers.updateTrainer(t.getId(), v[0], v[1], v[2]); }, "Name=" + t.getName(), "Specialty=" + t.getSpecialty(), "Phone=" + t.getPhone()); }),
                button("Delete", id -> { if (sure(need(id))) trainers.deleteTrainer(id); })));
            tabs.add("Plans", table("ID,Name,Price,Days",
                () -> rows(plans.getAllPlans(), p -> new Object[]{p.getId(), p.getName(), p.getPrice(), p.getDurationDays()}),
                button("Add", id -> form(v -> filled(plans.createPlan(v[0], Double.parseDouble(v[1]), num(v[2]))), "Name", "Price", "Days")),
                button("Edit", id -> { MembershipPlan p = plans.findPlanById(need(id));
                    form(v -> plans.updatePlan(p.getId(), v[0], Double.parseDouble(v[1]), num(v[2])), "Name=" + p.getName(), "Price=" + p.getPrice(), "Days=" + p.getDurationDays()); })));
        }
        if (role.canAccess(Feature.MEMBERSHIPS)) {
            tabs.add("Memberships", table("ID,Member ID,Plan ID,Start,End,Status",
                () -> rows(memberships.listAllMemberships(), m -> new Object[]{m.getId(), m.getMemberId(), m.getPlanId(), m.getStartDate(), m.getEndDate(), m.getEffectiveStatus()}),
                button("Register", id -> form(v -> memberships.registerMembership(num(v[0]), num(v[1])), "Member ID", "Plan ID")),
                button("Renew", id -> { int m = need(id); form(v -> memberships.renewMembership(m, num(v[0])), "Plan ID"); }),
                button("Cancel membership", id -> { if (sure(need(id))) memberships.cancelMembership(id); })));
        }
        tabs.add("Sessions", table("ID,Member ID,Trainer ID,Start,End,Status",
            () -> rows(sessions.getAllSessions(), s -> new Object[]{s.getId(), s.getMemberId(), s.getTrainerId(), s.getStart().format(TIME), s.getEnd().format(TIME), s.getStatus()}),
            button("Book", id -> form(v -> sessions.bookSession(num(v[0]), num(v[1]), time(v[2]), time(v[3])),
                "Member ID", "Trainer ID", "Start (yyyy-MM-dd HH:mm)", "End (yyyy-MM-dd HH:mm)")),
            button("Reschedule", id -> { TrainingSession s = sessions.findSessionById(need(id));
                form(v -> sessions.updateSession(s.getId(), num(v[0]), time(v[1]), time(v[2])),
                    "Trainer ID=" + s.getTrainerId(), "Start=" + s.getStart().format(TIME), "End=" + s.getEnd().format(TIME)); }),
            button("Cancel session", id -> { if (sure(need(id))) sessions.cancelSession(id); })));

        if (role.canAccess(Feature.REPORTS)) tabs.add("Reports", reportPanel());
        if (role == Role.ADMIN) {
            tabs.add("Users", table("ID,Username,Role,Full name",
                () -> rows(auth.getAllUsers(), u -> new Object[]{u.getId(), u.getUsername(), u.getRole(), u.getFullName()}),
                button("Add", id -> form(v -> auth.addUser(v[0], v[1], Role.valueOf(v[2].toUpperCase()), v[3], "", ""),
                    "Username", "Password", "Role (ADMIN, STAFF, TRAINER)", "Full name")),
                button("Delete", id -> { if (sure(need(id))) auth.deleteUser(user, id); })));
        }

        JButton password = new JButton("Change password");
        password.addActionListener(e -> run(() -> form(v -> auth.changePassword(user, v[0], v[1]), "Current password", "New password")));
        JButton logout = new JButton("Log out");
        logout.addActionListener(e -> { frame.dispose(); login(); });
        JPanel top = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        top.add(password);
        top.add(logout);

        frame.add(top, BorderLayout.NORTH);
        frame.add(tabs);
        frame.setSize(800, 500);
        frame.setLocationRelativeTo(null);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setVisible(true);
    }

    private JPanel reportPanel() {
        JTextArea out = new JTextArea();
        out.setEditable(false);
        out.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        JPanel bar = new JPanel();
        BiConsumer<String, Supplier<List<String>>> add = (label, report) -> {
            JButton b = new JButton(label);
            b.addActionListener(e -> run(() -> out.setText(String.join("\n", report.get()))));
            bar.add(b);
        };
        add.accept("Memberships", () -> reports.membershipReport(null));
        add.accept("All payments", () -> reports.paymentReport(LocalDate.of(2000, 1, 1), LocalDate.now()));
        add.accept("Training sessions", reports::trainingSessionReport);
        JPanel panel = new JPanel(new BorderLayout());
        panel.add(bar, BorderLayout.NORTH);
        panel.add(new JScrollPane(out));
        return panel;
    }

    // ---- shared helpers ----
    private record Action(String label, Consumer<Integer> job) {}

    private static Action button(String label, Consumer<Integer> job) { return new Action(label, job); }

    private JPanel table(String columns, Supplier<List<Object[]>> data, Action... actions) {
        DefaultTableModel model = new DefaultTableModel(columns.split(","), 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = new JTable(model);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setRowHeight(24);
        Runnable refresh = () -> { model.setRowCount(0); data.get().forEach(model::addRow); };
        refreshers.add(refresh);
        refresh.run();
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        boolean locked = !admin && List.of("ID,Name,Phone,Email,Joined", "ID,Name,Specialty,Phone", "ID,Name,Price,Days").contains(columns);
        for (Action a : locked ? new Action[0] : actions) {
            JButton b = new JButton(a.label());
            b.addActionListener(e -> {
                int row = table.getSelectedRow();
                Integer id = row < 0 ? null : (Integer) model.getValueAt(row, 0);
                run(() -> a.job().accept(id));
                store.save();
                refreshers.forEach(Runnable::run);
            });
            bar.add(b);
        }
        JPanel panel = new JPanel(new BorderLayout());
        panel.add(new JScrollPane(table));
        panel.add(bar, BorderLayout.SOUTH);
        return panel;
    }

    /** Each label may carry a starting value: "Name=Ali". Reopens after an error. */
    private void form(Consumer<String[]> submit, String... labels) {
        JTextField[] fields = new JTextField[labels.length];
        List<Object> parts = new ArrayList<>();
        for (int i = 0; i < labels.length; i++) {
            String[] p = labels[i].split("=", 2);
            fields[i] = p[0].toLowerCase().contains("password") ? new JPasswordField(18) : new JTextField(p.length > 1 ? p[1] : "", 18);
            parts.add(p[0]);
            parts.add(fields[i]);
        }
        while (JOptionPane.showConfirmDialog(frame, parts.toArray(), "Enter details",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) == JOptionPane.OK_OPTION) {
            String[] values = Arrays.stream(fields).map(f -> f.getText().trim()).toArray(String[]::new);
            if (run(() -> submit.accept(values))) return;
        }
    }

    private boolean run(Runnable job) {
        try {
            job.run();
            return true;
        } catch (RuntimeException e) {
            JOptionPane.showMessageDialog(frame, e.getMessage(), "Could not do that", JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }

    private static <T> List<Object[]> rows(List<T> list, Function<T, Object[]> map) { return list.stream().map(map).toList(); }
    private static int need(Integer id) {
        if (id == null) throw new IllegalArgumentException("Select a row first.");
        return id;
    }
    private boolean sure(int id) {
        return JOptionPane.showConfirmDialog(frame, "Are you sure? (ID " + id + ")", "Confirm", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
    }
    private static void filled(Object created) {
        if (created == null) throw new IllegalArgumentException("Fill every field. Price and days must be above 0.");
    }
    private static int num(String s) { return Integer.parseInt(s); }
    private static LocalDateTime time(String s) { return LocalDateTime.parse(s, TIME); }
}

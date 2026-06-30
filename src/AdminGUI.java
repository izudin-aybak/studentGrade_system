import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.util.List;
import java.util.stream.Collectors;

public class AdminGUI extends JFrame {

    private final Color BG_MAIN      = new Color(18, 18, 24);
    private final Color BG_CARD      = new Color(28, 28, 36);
    private final Color BG_ROW_ALT   = new Color(32, 32, 42);
    private final Color ACCENT       = new Color(99, 102, 241);
    private final Color ACCENT_DARK  = new Color(79, 82, 210);
    private final Color TEXT_PRIMARY = new Color(240, 240, 255);
    private final Color TEXT_MUTED   = new Color(140, 140, 165);
    private final Color BORDER_COLOR = new Color(55, 55, 70);
    private final Color DANGER       = new Color(248, 113, 113);
    private final Color DANGER_DARK  = new Color(220, 80, 80);
    private final Color SUCCESS      = new Color(52, 211, 153);

    private JTable table;
    private DefaultTableModel tableModel;
    private JTextField txtSearch;
    private List<Student> allRecords;

    private final String[] COLS = {
            "Student Name", "Student ID", "Added By",
            "Java II", "ADA", "Statistics",
            "Soft Eng", "POM", "Mobile App",
            "Total", "Average", "Grade", "Result"
    };

    public AdminGUI() {
        setTitle("Admin Panel");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setResizable(true);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(BG_MAIN);
        setContentPane(root);

        root.add(buildHeader(), BorderLayout.NORTH);
        root.add(buildCenter(), BorderLayout.CENTER);
        root.add(buildFooter(), BorderLayout.SOUTH);

        loadTable("");
        setVisible(true);
    }

    // ── Header ───────────────────────────────────────────────────
    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(24, 24, 32));
        header.setBorder(new EmptyBorder(18, 32, 18, 32));

        JPanel left = new JPanel();
        left.setOpaque(false);
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("Admin Panel");
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(TEXT_PRIMARY);

        JLabel sub = new JLabel("All student records across all users");
        sub.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        sub.setForeground(TEXT_MUTED);

        left.add(title);
        left.add(Box.createVerticalStrut(3));
        left.add(sub);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        right.setOpaque(false);

        txtSearch = new JTextField(22);
        txtSearch.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        txtSearch.setForeground(TEXT_PRIMARY);
        txtSearch.setBackground(new Color(38, 38, 50));
        txtSearch.setCaretColor(TEXT_PRIMARY);
        txtSearch.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(BORDER_COLOR, 1, true),
                new EmptyBorder(8, 12, 8, 12)
        ));
        txtSearch.setPreferredSize(new Dimension(240, 38));
        txtSearch.addKeyListener(new KeyAdapter() {
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER)
                    loadTable(txtSearch.getText().trim());
            }
        });

        JButton btnSearch  = headerBtn("Search",  Color.WHITE, ACCENT, ACCENT_DARK);
        JButton btnReset   = headerBtn("Reset",   TEXT_MUTED,  new Color(38,38,50), new Color(50,50,65));
        JButton btnLogout  = headerBtn("Logout",  ACCENT,      new Color(38,38,58), new Color(50,50,75));

        btnSearch.addActionListener(e -> loadTable(txtSearch.getText().trim()));
        btnReset.addActionListener(e -> { txtSearch.setText(""); loadTable(""); });
        btnLogout.addActionListener(e -> { dispose(); new LoginGUI(); });

        right.add(txtSearch);
        right.add(btnSearch);
        right.add(btnReset);
        right.add(Box.createHorizontalStrut(16));
        right.add(btnLogout);

        header.add(left, BorderLayout.WEST);
        header.add(right, BorderLayout.EAST);
        return header;
    }

    // ── Table ─────────────────────────────────────────────────────
    private JPanel buildCenter() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(BG_MAIN);
        panel.setBorder(new EmptyBorder(24, 32, 10, 32));

        tableModel = new DefaultTableModel(COLS, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };

        table = new JTable(tableModel);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        table.setRowHeight(36);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setBackground(BG_CARD);
        table.setForeground(TEXT_PRIMARY);
        table.setSelectionBackground(new Color(55, 55, 80));
        table.setSelectionForeground(TEXT_PRIMARY);

        JTableHeader th = table.getTableHeader();
        th.setFont(new Font("Segoe UI", Font.BOLD, 13));
        th.setBackground(new Color(32, 32, 44));
        th.setForeground(TEXT_MUTED);
        th.setBorder(new LineBorder(BORDER_COLOR, 1));
        th.setPreferredSize(new Dimension(0, 40));

        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object val,
                                                           boolean sel, boolean foc, int row, int col) {
                Component c = super.getTableCellRendererComponent(t, val, sel, foc, row, col);
                if (!sel) {
                    c.setBackground(row % 2 == 0 ? BG_CARD : BG_ROW_ALT);
                }
                if (col == 12) {
                    String v = val != null ? val.toString() : "";
                    c.setForeground(v.equals("PASS") ? SUCCESS : DANGER);
                    ((JLabel) c).setFont(new Font("Segoe UI", Font.BOLD, 14));
                } else {
                    c.setForeground(TEXT_PRIMARY);
                    ((JLabel) c).setFont(new Font("Segoe UI", Font.PLAIN, 14));
                }
                setBorder(new EmptyBorder(0, 12, 0, 12));
                return c;
            }
        });

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(new LineBorder(BORDER_COLOR, 1, true));
        scroll.getViewport().setBackground(BG_CARD);
        scroll.setBackground(BG_MAIN);

        panel.add(scroll, BorderLayout.CENTER);
        return panel;
    }

    // ── Footer ───────────────────────────────────────────────────
    private JPanel buildFooter() {
        JPanel footer = new JPanel(new BorderLayout());
        footer.setBackground(BG_MAIN);
        footer.setBorder(new EmptyBorder(8, 32, 20, 32));

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        left.setOpaque(false);

        JButton btnDelete  = footerBtn("Delete selected", Color.WHITE, DANGER, DANGER_DARK);
        JButton btnRefresh = footerBtn("Refresh",         TEXT_MUTED, new Color(38,38,50), new Color(50,50,65));

        btnDelete.addActionListener(e -> deleteSelected());
        btnRefresh.addActionListener(e -> loadTable(txtSearch.getText().trim()));

        left.add(btnDelete);
        left.add(btnRefresh);
        footer.add(left, BorderLayout.WEST);
        return footer;
    }

    // ── Load / Filter ─────────────────────────────────────────────
    private void loadTable(String search) {
        allRecords = Database.loadStudents();
        if (!search.isEmpty()) {
            String q = search.toLowerCase();
            allRecords = allRecords.stream()
                    .filter(s -> s.getName().toLowerCase().contains(q)
                            || s.getId().toLowerCase().contains(q)
                            || s.getOwner().toLowerCase().contains(q))
                    .collect(Collectors.toList());
        }
        tableModel.setRowCount(0);
        for (Student s : allRecords) {
            GradeCalculator c = new GradeCalculator(s);
            int[] m = s.getMarks();
            tableModel.addRow(new Object[]{
                    s.getName(), s.getId(), s.getOwner(),
                    m[0], m[1], m[2], m[3], m[4], m[5],
                    c.calculateTotal(),
                    String.format("%.1f", c.calculateAverage()),
                    c.calculateGrade(),
                    c.calculateResult()
            });
        }
    }

    // ── Delete ────────────────────────────────────────────────────
    private void deleteSelected() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this,
                    "Select a record first.", "Nothing selected",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }
        String name  = tableModel.getValueAt(row, 0).toString();
        String id    = tableModel.getValueAt(row, 1).toString();
        String owner = tableModel.getValueAt(row, 2).toString();

        int confirm = JOptionPane.showConfirmDialog(this,
                "Delete record for " + name + " (ID: " + id + ") by " + owner + "?",
                "Confirm delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            Database.deleteStudent(allRecords.get(row));
            loadTable(txtSearch.getText().trim());
            JOptionPane.showMessageDialog(this,
                    "Record deleted.", "Done", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    // ── Button Helpers ────────────────────────────────────────────
    private JButton headerBtn(String text, Color fg, Color bg, Color hover) {
        JButton btn = makeBtn(text, fg, bg, hover);
        btn.setPreferredSize(new Dimension(100, 38));
        return btn;
    }

    private JButton footerBtn(String text, Color fg, Color bg, Color hover) {
        JButton btn = makeBtn(text, fg, bg, hover);
        btn.setPreferredSize(new Dimension(160, 40));
        return btn;
    }

    private JButton makeBtn(String text, Color fg, Color bg, Color hover) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setForeground(fg);
        btn.setBackground(bg);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setOpaque(true);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { btn.setBackground(hover); }
            public void mouseExited(MouseEvent e)  { btn.setBackground(bg); }
        });
        return btn;
    }
}
import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.util.List;

public class StudentGradeGUI extends JFrame implements ActionListener {

    private boolean darkMode = true;

    private Color BG_MAIN, BG_CARD, BG_CELL, TEXT_PRIMARY, TEXT_MUTED, BORDER_COLOR, INPUT_BG, HEADER_BG;
    private final Color ACCENT      = new Color(99, 102, 241);
    private final Color ACCENT_DARK = new Color(79, 82, 210);
    private final Color SUCCESS     = new Color(52, 211, 153);
    private final Color DANGER      = new Color(248, 113, 113);

    private User loggedInUser;

    private JTextField txtName, txtId;
    private JTextField[] subjectFields = new JTextField[6];

    private JButton btnCalculate, btnClear, btnHistory, btnLogout, btnTheme;

    private JLabel lblTotal, lblAverage, lblPercentage, lblHighest, lblLowest, lblGrade, lblResult, lblRemarks;

    private Student lastCalculated = null;
    private BarChartPanel chartPanel;

    public StudentGradeGUI(User user) {
        this.loggedInUser = user;

        setTitle("Student Grade Calculator");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setResizable(true);

        rebuildEverything();
        setVisible(true);
    }

    private void rebuildEverything() {

        if (darkMode) {
            BG_MAIN      = new Color(18, 18, 24);
            BG_CARD      = new Color(28, 28, 36);
            BG_CELL      = new Color(34, 34, 44);
            TEXT_PRIMARY = new Color(240, 240, 255);
            TEXT_MUTED   = new Color(140, 140, 165);
            BORDER_COLOR = new Color(55, 55, 70);
            INPUT_BG     = new Color(38, 38, 50);
            HEADER_BG    = new Color(24, 24, 32);
        } else {
            BG_MAIN      = new Color(246, 247, 250);
            BG_CARD      = Color.WHITE;
            BG_CELL      = new Color(248, 249, 252);
            TEXT_PRIMARY = new Color(24, 24, 32);
            TEXT_MUTED   = new Color(110, 112, 130);
            BORDER_COLOR = new Color(222, 224, 232);
            INPUT_BG     = Color.WHITE;
            HEADER_BG    = Color.WHITE;
        }

        String savedName = (txtName != null) ? txtName.getText() : "";
        String savedId   = (txtId != null) ? txtId.getText() : "";
        String[] savedMarks = new String[6];
        for (int i = 0; i < 6; i++) {
            savedMarks[i] = (subjectFields[i] != null) ? subjectFields[i].getText() : "";
        }

        txtName = new JTextField(savedName);
        txtId   = new JTextField(savedId);
        for (int i = 0; i < 6; i++) {
            subjectFields[i] = new JTextField(savedMarks[i]);
        }

        btnCalculate = new JButton("Calculate");
        btnClear     = new JButton("Clear");
        btnHistory   = new JButton("My Records");
        btnLogout    = new JButton("Logout");
        btnTheme     = new JButton(darkMode ? "Light mode" : "Dark mode");

        btnCalculate.setActionCommand("CALCULATE");
        btnClear.setActionCommand("CLEAR");
        btnHistory.setActionCommand("HISTORY");
        btnLogout.setActionCommand("LOGOUT");
        btnTheme.setActionCommand("THEME");

        btnCalculate.addActionListener(this);
        btnClear.addActionListener(this);
        btnHistory.addActionListener(this);
        btnLogout.addActionListener(this);
        btnTheme.addActionListener(this);

        lblTotal      = new JLabel("\u2014");
        lblAverage    = new JLabel("\u2014");
        lblPercentage = new JLabel("\u2014");
        lblHighest    = new JLabel("\u2014");
        lblLowest     = new JLabel("\u2014");
        lblGrade      = new JLabel("\u2014");
        lblResult     = new JLabel("\u2014");
        lblRemarks    = new JLabel("\u2014");

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(BG_MAIN);
        setContentPane(root);

        root.add(buildHeader(), BorderLayout.NORTH);

        JPanel center = new JPanel();
        center.setBackground(BG_MAIN);
        center.setLayout(new BoxLayout(center, BoxLayout.Y_AXIS));
        center.setBorder(new EmptyBorder(24, 48, 24, 48));

        center.add(makeCard("Student information", buildStudentPanel()));
        center.add(Box.createVerticalStrut(16));
        center.add(makeCard("Subject marks  (out of 100)", buildMarksPanel()));
        center.add(Box.createVerticalStrut(16));
        center.add(buildButtonPanel());
        center.add(Box.createVerticalStrut(16));
        center.add(makeCard("Results", buildResultPanel()));
        center.add(Box.createVerticalStrut(16));

        chartPanel = new BarChartPanel();
        if (lastCalculated != null) {
            chartPanel.setMarks(lastCalculated.getMarks(), Student.SUBJECTS);
        }
        center.add(makeCard("Marks overview", chartPanel));

        JScrollPane scroll = new JScrollPane(center);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        root.add(scroll, BorderLayout.CENTER);

        setupFieldNavigation();

        if (lastCalculated != null) {
            displayResults(lastCalculated);
        }

        revalidate();
        repaint();
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        String cmd = e.getActionCommand();
        switch (cmd) {
            case "CALCULATE":
                calculateGrades();
                break;
            case "CLEAR":
                clearFields();
                break;
            case "HISTORY":
                showHistory();
                break;
            case "LOGOUT":
                logout();
                break;
            case "THEME":
                darkMode = !darkMode;
                rebuildEverything();
                break;
        }
    }

    private void setupFieldNavigation() {
        JTextField[] allFields = {
                txtName, txtId,
                subjectFields[0], subjectFields[1], subjectFields[2],
                subjectFields[3], subjectFields[4], subjectFields[5]
        };
        for (int i = 0; i < allFields.length; i++) {
            final int next = i + 1;
            final JTextField[] all = allFields;
            allFields[i].addKeyListener(new KeyAdapter() {
                public void keyPressed(KeyEvent e) {
                    if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                        if (next < all.length) all[next].requestFocus();
                        else calculateGrades();
                    }
                }
            });
        }
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(HEADER_BG);
        header.setBorder(BorderFactory.createCompoundBorder(
                new MatteBorder(0, 0, 1, 0, BORDER_COLOR),
                new EmptyBorder(18, 32, 18, 32)
        ));

        JPanel left = new JPanel();
        left.setOpaque(false);
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("Grade Calculator");
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(TEXT_PRIMARY);

        JLabel userLabel = new JLabel("Logged in as: " + loggedInUser.getUsername());
        userLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        userLabel.setForeground(TEXT_MUTED);

        left.add(title);
        left.add(Box.createVerticalStrut(3));
        left.add(userLabel);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        right.setOpaque(false);

        Color navBase  = darkMode ? new Color(38, 38, 58) : new Color(238, 238, 250);
        Color navHover = darkMode ? new Color(50, 50, 75) : new Color(225, 225, 245);

        styleSimpleButton(btnTheme, TEXT_PRIMARY, navBase, navHover, 120, 38);
        styleSimpleButton(btnLogout, ACCENT, navBase, navHover, 100, 38);

        right.add(btnTheme);
        right.add(btnLogout);

        header.add(left, BorderLayout.WEST);
        header.add(right, BorderLayout.EAST);
        return header;
    }

    private JPanel buildStudentPanel() {
        JPanel p = new JPanel(new GridLayout(2, 2, 14, 12));
        p.setOpaque(false);
        p.add(makeLabel("Student name")); p.add(styleField(txtName));
        p.add(makeLabel("Student ID"));   p.add(styleField(txtId));
        return p;
    }

    private JPanel buildMarksPanel() {
        JPanel p = new JPanel(new GridLayout(6, 2, 14, 12));
        p.setOpaque(false);
        for (int i = 0; i < 6; i++) {
            p.add(makeLabel(Student.SUBJECTS[i]));
            p.add(styleField(subjectFields[i]));
        }
        return p;
    }

    private JPanel buildButtonPanel() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.CENTER, 14, 0));
        p.setOpaque(false);
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 54));

        styleSimpleButton(btnCalculate, Color.WHITE, ACCENT, ACCENT_DARK, 140, 42);

        Color clearBase  = darkMode ? new Color(38, 38, 50) : new Color(238, 239, 243);
        Color clearHover = darkMode ? new Color(50, 50, 65) : new Color(225, 226, 232);
        styleSimpleButton(btnClear, TEXT_MUTED, clearBase, clearHover, 140, 42);

        Color navBase  = darkMode ? new Color(38, 38, 58) : new Color(238, 238, 250);
        Color navHover = darkMode ? new Color(50, 50, 75) : new Color(225, 225, 245);
        styleSimpleButton(btnHistory, TEXT_PRIMARY, navBase, navHover, 140, 42);

        p.add(btnCalculate);
        p.add(btnClear);
        p.add(btnHistory);
        return p;
    }

    private JPanel buildResultPanel() {
        JPanel grid = new JPanel(new GridLayout(4, 2, 14, 14));
        grid.setOpaque(false);

        String[] keys = {"Total", "Average", "Percentage", "Highest",
                "Lowest", "Grade", "Result", "Remarks"};
        JLabel[] vals = {lblTotal, lblAverage, lblPercentage, lblHighest,
                lblLowest, lblGrade, lblResult, lblRemarks};

        for (int i = 0; i < keys.length; i++) {
            JPanel cell = new JPanel(new BorderLayout(0, 6));
            cell.setBackground(BG_CELL);
            cell.setBorder(BorderFactory.createCompoundBorder(
                    new LineBorder(BORDER_COLOR, 1, true),
                    new EmptyBorder(14, 16, 14, 16)
            ));
            JLabel key = new JLabel(keys[i].toUpperCase());
            key.setFont(new Font("Segoe UI", Font.BOLD, 11));
            key.setForeground(TEXT_MUTED);
            vals[i].setFont(new Font("Segoe UI", Font.BOLD, 22));
            vals[i].setForeground(TEXT_PRIMARY);
            cell.add(key, BorderLayout.NORTH);
            cell.add(vals[i], BorderLayout.CENTER);
            grid.add(cell);
        }
        return grid;
    }

    private void calculateGrades() {
        try {
            String name = txtName.getText().trim();
            String id   = txtId.getText().trim();

            if (name.isEmpty() || id.isEmpty()) {
                warn("Please enter student name and ID."); return;
            }

            int[] marks = new int[6];
            for (int i = 0; i < 6; i++) {
                String raw = subjectFields[i].getText().trim();
                marks[i] = Integer.parseInt(raw);
                if (marks[i] < 0 || marks[i] > 100) {
                    warn("Marks must be between 0 and 100."); return;
                }
            }

            Student student = new Student(name, id, loggedInUser.getUsername(), marks);
            Database.saveStudent(student);
            lastCalculated = student;

            displayResults(student);

            JOptionPane.showMessageDialog(this,
                    "Results calculated and saved!", "Saved",
                    JOptionPane.INFORMATION_MESSAGE);

        } catch (NumberFormatException ex) {
            warn("Please enter valid numbers for all subject marks.");
        }
    }

    private void displayResults(Student student) {
        GradeCalculator c = new GradeCalculator(student);

        lblTotal.setText(String.valueOf(c.calculateTotal()));
        lblAverage.setText(String.format("%.2f", c.calculateAverage()));
        lblPercentage.setText(String.format("%.2f%%", c.calculatePercentage()));
        lblHighest.setText(String.valueOf(c.highestMark()));
        lblLowest.setText(String.valueOf(c.lowestMark()));
        lblGrade.setText(c.calculateGrade());
        lblResult.setText(c.calculateResult());
        lblRemarks.setText(c.remarks());

        lblResult.setForeground(c.calculateResult().equals("PASS") ? SUCCESS : DANGER);
        lblGrade.setForeground(ACCENT);

        chartPanel.setMarks(student.getMarks(), Student.SUBJECTS);
        chartPanel.repaint();
    }

    private void showHistory() {
        List<Student> records = Database.getStudentsForUser(loggedInUser.getUsername());

        if (records.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "No records yet. Calculate your grades first!",
                    "My Records", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        String[] cols = {"Name", "ID", "Java II", "ADA", "Stats",
                "Soft Eng", "POM", "Mobile", "Avg", "Grade", "Result"};
        Object[][] data = new Object[records.size()][cols.length];

        for (int i = 0; i < records.size(); i++) {
            Student s = records.get(i);
            GradeCalculator c = new GradeCalculator(s);
            int[] m = s.getMarks();
            data[i] = new Object[]{
                    s.getName(), s.getId(),
                    m[0], m[1], m[2], m[3], m[4], m[5],
                    String.format("%.1f", c.calculateAverage()),
                    c.calculateGrade(), c.calculateResult()
            };
        }

        JTable table = new JTable(data, cols);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.setRowHeight(30);
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        table.setEnabled(false);

        JScrollPane sp = new JScrollPane(table);
        sp.setPreferredSize(new Dimension(920, 350));

        JOptionPane.showMessageDialog(this, sp,
                loggedInUser.getUsername() + "'s records",
                JOptionPane.PLAIN_MESSAGE);
    }

    private void clearFields() {
        txtName.setText("");
        txtId.setText("");
        for (JTextField f : subjectFields) f.setText("");
        for (JLabel l : new JLabel[]{lblTotal, lblAverage, lblPercentage,
                lblHighest, lblLowest, lblGrade, lblResult, lblRemarks}) {
            l.setText("\u2014");
            l.setForeground(TEXT_PRIMARY);
        }
        lastCalculated = null;
        chartPanel.clearChart();
        chartPanel.repaint();
        txtName.requestFocus();
    }

    private void logout() {
        int choice = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to logout?", "Logout",
                JOptionPane.YES_NO_OPTION);
        if (choice == JOptionPane.YES_OPTION) {
            dispose();
            new LoginGUI();
        }
    }

    private JPanel makeCard(String title, JComponent content) {
        JPanel card = new JPanel(new BorderLayout(0, 12));
        card.setBackground(BG_CARD);
        card.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(BORDER_COLOR, 1, true),
                new EmptyBorder(18, 20, 20, 20)
        ));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));
        JLabel lbl = new JLabel(title);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lbl.setForeground(TEXT_MUTED);
        lbl.setBorder(new EmptyBorder(0, 0, 4, 0));
        card.add(lbl, BorderLayout.NORTH);
        card.add(content, BorderLayout.CENTER);
        return card;
    }

    private JLabel makeLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        l.setForeground(TEXT_MUTED);
        return l;
    }

    private JTextField styleField(JTextField f) {
        f.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        f.setForeground(TEXT_PRIMARY);
        f.setBackground(INPUT_BG);
        f.setCaretColor(TEXT_PRIMARY);
        f.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(BORDER_COLOR, 1, true),
                new EmptyBorder(9, 12, 9, 12)
        ));
        return f;
    }

    private void styleSimpleButton(JButton btn, Color fg, Color bg, Color hover, int w, int h) {
        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btn.setForeground(fg);
        btn.setBackground(bg);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setOpaque(true);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(w, h));
        btn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { btn.setBackground(hover); }
            public void mouseExited(MouseEvent e)  { btn.setBackground(bg); }
        });
    }

    private void warn(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Warning", JOptionPane.WARNING_MESSAGE);
    }

    private class BarChartPanel extends JPanel {
        private int[] marks = null;
        private String[] labels = null;

        public BarChartPanel() {
            setOpaque(false);
            setPreferredSize(new Dimension(100, 220));
        }

        public void setMarks(int[] marks, String[] labels) {
            this.marks = marks;
            this.labels = labels;
        }

        public void clearChart() {
            this.marks = null;
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();
            int padBottom = 36;
            int padTop = 10;
            int chartH = h - padBottom - padTop;

            if (marks == null) {
                g2.setColor(TEXT_MUTED);
                g2.setFont(new Font("Segoe UI", Font.PLAIN, 13));
                String msg = "Calculate your grades to see the chart";
                FontMetrics fm = g2.getFontMetrics();
                int tw = fm.stringWidth(msg);
                g2.drawString(msg, (w - tw) / 2, h / 2);
                return;
            }

            int n = marks.length;
            int gap = 24;
            int barW = (w - gap * (n + 1)) / n;

            g2.setColor(BORDER_COLOR);
            g2.drawLine(gap / 2, padTop, w - gap / 2, padTop);

            for (int i = 0; i < n; i++) {
                int x = gap + i * (barW + gap);
                int barH = (int) (((double) marks[i] / 100) * chartH);
                int y = padTop + chartH - barH;

                Color barColor = marks[i] >= 60 ? SUCCESS : DANGER;
                g2.setColor(barColor);
                g2.fillRoundRect(x, y, barW, barH, 6, 6);

                g2.setColor(TEXT_PRIMARY);
                g2.setFont(new Font("Segoe UI", Font.BOLD, 13));
                String val = String.valueOf(marks[i]);
                FontMetrics fmv = g2.getFontMetrics();
                int vw = fmv.stringWidth(val);
                g2.drawString(val, x + (barW - vw) / 2, y - 6);

                g2.setColor(TEXT_MUTED);
                g2.setFont(new Font("Segoe UI", Font.PLAIN, 11));
                String label = labels[i].length() > 9 ? labels[i].substring(0, 9) : labels[i];
                FontMetrics fml = g2.getFontMetrics();
                int lw = fml.stringWidth(label);
                g2.drawString(label, x + (barW - lw) / 2, h - 14);
            }
        }
    }
}
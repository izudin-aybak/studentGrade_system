import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;

public class LoginGUI extends JFrame {

    private final Color BG     = new Color(18, 18, 24);
    private final Color CARD   = new Color(28, 28, 36);
    private final Color ACCENT = new Color(99, 102, 241);
    private final Color ACCENT_H = new Color(79, 82, 210);
    private final Color TEXT   = new Color(240, 240, 255);
    private final Color MUTED  = new Color(140, 140, 165);
    private final Color BORDER = new Color(55, 55, 70);
    private final Color INPUT  = new Color(38, 38, 50);

    private JTextField     txtUsername        = new JTextField();
    private JPasswordField txtPassword        = new JPasswordField();
    private JTextField     txtSignUpUsername  = new JTextField();
    private JPasswordField txtSignUpPassword  = new JPasswordField();
    private JPasswordField txtConfirmPassword = new JPasswordField();

    private JPanel     cardPanel;
    private CardLayout cardLayout;

    public LoginGUI() {
        setTitle("Student Grade System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setResizable(true);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(BG);
        setContentPane(root);

        cardLayout = new CardLayout();
        cardPanel  = new JPanel(cardLayout);
        cardPanel.setBackground(BG);
        cardPanel.add(buildSignInPanel(), "signin");
        cardPanel.add(buildSignUpPanel(), "signup");

        root.add(cardPanel, BorderLayout.CENTER);
        cardLayout.show(cardPanel, "signin");
        setVisible(true);
    }

    private JPanel buildSignInPanel() {
        JPanel outer = centeredCard();

        outer.add(makeIcon("🎓"));
        outer.add(Box.createVerticalStrut(12));
        outer.add(makeHeading("Welcome back"));
        outer.add(makeSub("Sign in to your account"));
        outer.add(Box.createVerticalStrut(24));
        outer.add(labeledField("Username", txtUsername));
        outer.add(Box.createVerticalStrut(14));
        outer.add(labeledField("Password", txtPassword));
        outer.add(Box.createVerticalStrut(22));

        JButton btnSignIn = makeButton("Sign In", Color.WHITE, ACCENT, ACCENT_H);
        btnSignIn.addActionListener(e -> handleSignIn());
        outer.add(btnSignIn);
        outer.add(Box.createVerticalStrut(18));

        JPanel switchRow = switchRow("Don't have an account?", "Sign Up",
                e -> cardLayout.show(cardPanel, "signup"));
        outer.add(switchRow);

        return wrapCenter(outer);
    }

    private JPanel buildSignUpPanel() {
        JPanel outer = centeredCard();

        outer.add(makeIcon("📝"));
        outer.add(Box.createVerticalStrut(12));
        outer.add(makeHeading("Create account"));
        outer.add(makeSub("Register to get started"));
        outer.add(Box.createVerticalStrut(24));
        outer.add(labeledField("Username", txtSignUpUsername));
        outer.add(Box.createVerticalStrut(14));
        outer.add(labeledField("Password", txtSignUpPassword));
        outer.add(Box.createVerticalStrut(14));
        outer.add(labeledField("Confirm password", txtConfirmPassword));
        outer.add(Box.createVerticalStrut(22));

        JButton btnSignUp = makeButton("Create Account", Color.WHITE, ACCENT, ACCENT_H);
        btnSignUp.addActionListener(e -> handleSignUp());
        outer.add(btnSignUp);
        outer.add(Box.createVerticalStrut(18));

        JPanel switchRow = switchRow("Already have an account?", "Sign In",
                e -> cardLayout.show(cardPanel, "signin"));
        outer.add(switchRow);

        return wrapCenter(outer);
    }

    private void handleSignIn() {
        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword());

        if (username.isEmpty() || password.isEmpty()) {
            msg("Please fill in all fields.", "Missing Info", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (username.equals("admin") && password.equals("admin123")) {
            dispose();
            new AdminGUI();
            return;
        }
        User user = Database.findUser(username, password);
        if (user == null) {
            msg("Invalid username or password.", "Login Failed", JOptionPane.ERROR_MESSAGE);
            return;
        }
        dispose();
        new StudentGradeGUI(user);
    }

    private void handleSignUp() {
        String username = txtSignUpUsername.getText().trim();
        String password = new String(txtSignUpPassword.getPassword());
        String confirm  = new String(txtConfirmPassword.getPassword());

        if (username.isEmpty() || password.isEmpty() || confirm.isEmpty()) {
            msg("Please fill in all fields.", "Missing Info", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!password.equals(confirm)) {
            msg("Passwords do not match.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (password.length() < 6) {
            msg("Password must be at least 6 characters.", "Weak Password", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (username.equalsIgnoreCase("admin")) {
            msg("That username is reserved.", "Taken", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (Database.userExists(username)) {
            msg("Username already taken.", "Taken", JOptionPane.WARNING_MESSAGE);
            return;
        }
        Database.saveUser(new User(username, password));
        msg("Account created! You can now sign in.", "Success", JOptionPane.INFORMATION_MESSAGE);
        cardLayout.show(cardPanel, "signin");
    }

    // ── Helpers ──────────────────────────────────────────────────
    private JPanel centeredCard() {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBackground(CARD);
        p.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(BORDER, 1, true),
                new EmptyBorder(40, 48, 40, 48)
        ));
        p.setMaximumSize(new Dimension(440, 800));
        p.setAlignmentX(Component.CENTER_ALIGNMENT);
        return p;
    }

    private JPanel wrapCenter(JPanel card) {
        JPanel wrap = new JPanel(new GridBagLayout());
        wrap.setBackground(BG);
        wrap.add(card);
        return wrap;
    }

    private JLabel makeIcon(String emoji) {
        JLabel l = new JLabel(emoji, SwingConstants.CENTER);
        l.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 52));
        l.setAlignmentX(Component.CENTER_ALIGNMENT);
        return l;
    }

    private JLabel makeHeading(String text) {
        JLabel l = new JLabel(text, SwingConstants.CENTER);
        l.setFont(new Font("Segoe UI", Font.BOLD, 24));
        l.setForeground(TEXT);
        l.setAlignmentX(Component.CENTER_ALIGNMENT);
        return l;
    }

    private JLabel makeSub(String text) {
        JLabel l = new JLabel(text, SwingConstants.CENTER);
        l.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        l.setForeground(MUTED);
        l.setAlignmentX(Component.CENTER_ALIGNMENT);
        return l;
    }

    private JPanel labeledField(String label, JTextField field) {
        JPanel p = new JPanel(new BorderLayout(0, 7));
        p.setOpaque(false);
        JLabel lbl = new JLabel(label);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lbl.setForeground(MUTED);
        field.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        field.setForeground(TEXT);
        field.setBackground(INPUT);
        field.setCaretColor(TEXT);
        field.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(BORDER, 1, true),
                new EmptyBorder(10, 14, 10, 14)
        ));
        // ✅ Enter key moves to next field
        field.addKeyListener(new KeyAdapter() {
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    e.getComponent().transferFocus();
                }
            }
        });
        p.add(lbl, BorderLayout.NORTH);
        p.add(field, BorderLayout.CENTER);
        return p;
    }

    private JButton makeButton(String text, Color fg, Color bg, Color hover) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 15));
        btn.setForeground(fg);
        btn.setBackground(bg);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setOpaque(true);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        btn.setAlignmentX(Component.CENTER_ALIGNMENT);
        btn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { btn.setBackground(hover); }
            public void mouseExited(MouseEvent e)  { btn.setBackground(bg); }
        });
        return btn;
    }

    private JButton linkButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setForeground(ACCENT);
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private JPanel switchRow(String labelText, String btnText, ActionListener action) {
        JPanel row = new JPanel(new FlowLayout(FlowLayout.CENTER, 4, 0));
        row.setOpaque(false);
        JLabel lbl = new JLabel(labelText);
        lbl.setForeground(MUTED);
        lbl.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        JButton btn = linkButton(btnText);
        btn.addActionListener(action);
        row.add(lbl);
        row.add(btn);
        return row;
    }

    private void msg(String message, String title, int type) {
        JOptionPane.showMessageDialog(this, message, title, type);
    }
}
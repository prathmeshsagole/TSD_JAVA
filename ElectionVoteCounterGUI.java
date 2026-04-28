import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
// import java.awt.event.*;
import java.util.*;
import java.util.List;
import javax.swing.Timer;

public class ElectionVoteCounterGUI extends JFrame {

    // ── Colors ─────────────────────────────────────────────────────
    private static final Color BG_DARK      = new Color(13, 17, 27);
    private static final Color BG_CARD      = new Color(22, 29, 46);
    private static final Color BG_INPUT     = new Color(30, 39, 60);
    private static final Color ACCENT_BLUE  = new Color(56, 139, 253);
    private static final Color ACCENT_GREEN = new Color(46, 213, 115);
    private static final Color ACCENT_RED   = new Color(255, 95, 95);
    private static final Color ACCENT_AMBER = new Color(255, 181, 56);
    private static final Color ACCENT_GOLD  = new Color(255, 215, 0);
    private static final Color TEXT_PRIMARY = new Color(230, 237, 255);
    private static final Color TEXT_MUTED   = new Color(110, 130, 170);
    private static final Color BORDER_COLOR = new Color(40, 55, 85);
    private static final Color TABLE_ALT    = new Color(18, 24, 38);

    // ── Fonts ──────────────────────────────────────────────────────
    private static final Font FONT_TITLE  = new Font("Segoe UI", Font.BOLD, 20);
    private static final Font FONT_LABEL  = new Font("Segoe UI", Font.BOLD, 12);
    private static final Font FONT_INPUT  = new Font("Segoe UI", Font.PLAIN, 13);
    private static final Font FONT_BUTTON = new Font("Segoe UI", Font.BOLD, 12);
    private static final Font FONT_TABLE  = new Font("Segoe UI", Font.PLAIN, 13);
    private static final Font FONT_HEADER = new Font("Segoe UI", Font.BOLD, 13);

    // ── Data ───────────────────────────────────────────────────────
    private final Map<String, Integer> voteCounts = new LinkedHashMap<>();
    private DefaultTableModel tableModel;
    private JTable table;

    // ── Form Fields ────────────────────────────────────────────────
    private JTextField tfContestant;
    private JComboBox<String> cbVoteTarget;
    private JLabel lblWinner;
    private JLabel lblTotalVotes;
    private JLabel lblTotalContestants;

    public ElectionVoteCounterGUI() {
        super("Election Vote Counter");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1100, 700);
        setMinimumSize(new Dimension(900, 600));
        setLocationRelativeTo(null);
        getContentPane().setBackground(BG_DARK);
        buildUI();
        setVisible(true);
    }

    // ── UI Builder ─────────────────────────────────────────────────
    private void buildUI() {
        setLayout(new BorderLayout(0, 0));
        add(buildHeader(), BorderLayout.NORTH);

        JPanel leftPanel = buildLeftPanel();
        JScrollPane leftScroll = new JScrollPane(leftPanel);
        leftScroll.setBorder(new MatteBorder(0, 0, 0, 1, BORDER_COLOR));
        leftScroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        leftScroll.getViewport().setBackground(BG_CARD);
        leftScroll.setPreferredSize(new Dimension(300, 0));

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT,
                leftScroll, buildRightPanel());
        split.setDividerLocation(300);
        split.setDividerSize(1);
        split.setBorder(null);
        split.setBackground(BG_DARK);
        add(split, BorderLayout.CENTER);
    }

    // ── Header ─────────────────────────────────────────────────────
    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(BG_CARD);
        header.setBorder(new CompoundBorder(
                new MatteBorder(0, 0, 1, 0, BORDER_COLOR),
                new EmptyBorder(14, 24, 14, 24)));

        JLabel title = new JLabel("🗳️  Election Vote Counter");
        title.setFont(FONT_TITLE);
        title.setForeground(TEXT_PRIMARY);

        JLabel subtitle = new JLabel("Register contestants, cast votes, and view live results");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        subtitle.setForeground(TEXT_MUTED);

        JPanel left = new JPanel();
        left.setOpaque(false);
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
        left.add(title);
        left.add(Box.createVerticalStrut(2));
        left.add(subtitle);
        header.add(left, BorderLayout.WEST);

        // Stats on right side of header
        JPanel statsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 20, 0));
        statsPanel.setOpaque(false);

        lblTotalContestants = statLabel("0", "Contestants");
        lblTotalVotes       = statLabel("0", "Total Votes");
        lblWinner           = statLabel("—", "Current Leader");

        statsPanel.add(statBox(lblTotalContestants, "Contestants"));
        statsPanel.add(statBox(lblTotalVotes, "Total Votes"));
        statsPanel.add(statBox(lblWinner, "🏆 Leader"));
        header.add(statsPanel, BorderLayout.EAST);

        return header;
    }

    private JLabel statLabel(String val, String key) {
        JLabel l = new JLabel(val, SwingConstants.CENTER);
        l.setFont(new Font("Segoe UI", Font.BOLD, 18));
        l.setForeground(ACCENT_BLUE);
        return l;
    }

    private JPanel statBox(JLabel valLabel, String key) {
        JPanel box = new JPanel();
        box.setLayout(new BoxLayout(box, BoxLayout.Y_AXIS));
        box.setOpaque(false);

        valLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel keyLabel = new JLabel(key, SwingConstants.CENTER);
        keyLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        keyLabel.setForeground(TEXT_MUTED);
        keyLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        box.add(valLabel);
        box.add(keyLabel);
        return box;
    }

    // ── Left Panel ─────────────────────────────────────────────────
    private JPanel buildLeftPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(BG_CARD);
        panel.setBorder(new EmptyBorder(16, 16, 16, 16));

        // ── Section: Add Contestant ──
        JLabel sec1 = sectionLabel("Add Contestant");
        panel.add(sec1);
        panel.add(Box.createVerticalStrut(10));

        tfContestant = styledField("e.g. Alice Johnson");
        panel.add(formRow("Contestant Name", tfContestant));
        panel.add(Box.createVerticalStrut(10));

        JButton btnAdd = accentButton(" Add Contestant", ACCENT_GREEN);
        btnAdd.addActionListener(e -> addContestant());
        panel.add(fullWidth(btnAdd));

        panel.add(Box.createVerticalStrut(20));
        panel.add(separator());
        panel.add(Box.createVerticalStrut(20));

        // ── Section: Cast Vote ──
        JLabel sec2 = sectionLabel("Cast a Vote");
        panel.add(sec2);
        panel.add(Box.createVerticalStrut(10));

        cbVoteTarget = styledCombo(new String[]{"— Select Contestant —"});
        panel.add(formRow("Vote For", cbVoteTarget));
        panel.add(Box.createVerticalStrut(10));

        JButton btnVote = accentButton("✔  Cast Vote", ACCENT_BLUE);
        btnVote.addActionListener(e -> castVote());
        panel.add(fullWidth(btnVote));

        panel.add(Box.createVerticalStrut(20));
        panel.add(separator());
        panel.add(Box.createVerticalStrut(20));

        // ── Section: Actions ──
        JLabel sec3 = sectionLabel("Actions");
        panel.add(sec3);
        panel.add(Box.createVerticalStrut(10));

        JButton btnReset = accentButton("Reset All Data", ACCENT_RED);
        btnReset.addActionListener(e -> resetAll());
        panel.add(fullWidth(btnReset));

        panel.add(Box.createVerticalStrut(8));

        JButton btnResult = accentButton("📊  Show Final Result", ACCENT_AMBER);
        btnResult.addActionListener(e -> showFinalResult());
        panel.add(fullWidth(btnResult));

        return panel;
    }

    // ── Right Panel ────────────────────────────────────────────────
    private JPanel buildRightPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 0));
        panel.setBackground(BG_DARK);

        // Table header bar
        JPanel topBar = new JPanel(new BorderLayout(10, 0));
        topBar.setBackground(BG_DARK);
        topBar.setBorder(new EmptyBorder(14, 14, 10, 14));

        JLabel tableTitle = new JLabel("📋  Live Vote Tally");
        tableTitle.setFont(new Font("Segoe UI", Font.BOLD, 14));
        tableTitle.setForeground(TEXT_PRIMARY);
        topBar.add(tableTitle, BorderLayout.WEST);

        JLabel hint = new JLabel("Votes update in real-time");
        hint.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        hint.setForeground(TEXT_MUTED);
        topBar.add(hint, BorderLayout.EAST);

        panel.add(topBar, BorderLayout.NORTH);

        // Table
        String[] cols = {"Rank", "Contestant", "Votes", "Percentage", "Bar"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };

        table = new JTable(tableModel);
        styleTable(table);

        // Custom bar renderer
        table.getColumnModel().getColumn(4).setCellRenderer(new BarRenderer());

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(BG_DARK);
        panel.add(scroll, BorderLayout.CENTER);

        return panel;
    }

    // ── CRUD Actions ───────────────────────────────────────────────
    private void addContestant() {
        String name = tfContestant.getText().trim();
        if (name.isEmpty() || name.equals("e.g. Alice Johnson")) {
            toast("Please enter a contestant name.", ACCENT_AMBER); return;
        }
        if (voteCounts.containsKey(name)) {
            toast("'" + name + "' is already registered!", ACCENT_RED); return;
        }
        voteCounts.put(name, 0);
        updateCombo();
        refreshTable();
        tfContestant.setText("");
        toast("✔ Contestant '" + name + "' added!", ACCENT_GREEN);
    }

    private void castVote() {
        if (voteCounts.isEmpty()) {
            toast("Add contestants first!", ACCENT_AMBER); return;
        }
        String selected = (String) cbVoteTarget.getSelectedItem();
        if (selected == null || selected.startsWith("—")) {
            toast("Please select a contestant to vote for.", ACCENT_AMBER); return;
        }
        voteCounts.put(selected, voteCounts.get(selected) + 1);
        refreshTable();
        toast("🗳️ Vote cast for " + selected + "!", ACCENT_BLUE);
    }

    private void resetAll() {
        int confirm = JOptionPane.showConfirmDialog(this,
                "Reset all contestants and votes?", "Confirm Reset",
                JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirm == JOptionPane.YES_OPTION) {
            voteCounts.clear();
            updateCombo();
            refreshTable();
            toast("All data reset.", ACCENT_RED);
        }
    }

    private void showFinalResult() {
        if (voteCounts.isEmpty()) {
            toast("No data to show.", ACCENT_AMBER); return;
        }
        int total = voteCounts.values().stream().mapToInt(i -> i).sum();
        if (total == 0) {
            toast("No votes have been cast yet.", ACCENT_AMBER); return;
        }

        String winner = null;
        int maxVotes = -1;
        boolean tie = false;
        List<String> tiedList = new ArrayList<>();

        for (Map.Entry<String, Integer> e : voteCounts.entrySet()) {
            if (e.getValue() > maxVotes) {
                maxVotes = e.getValue();
                winner = e.getKey();
                tie = false;
                tiedList.clear();
                tiedList.add(winner);
            } else if (e.getValue() == maxVotes) {
                tie = true;
                tiedList.add(e.getKey());
            }
        }

        StringBuilder sb = new StringBuilder();
        sb.append("═══════════════════════════\n");
        sb.append("      FINAL ELECTION RESULT\n");
        sb.append("═══════════════════════════\n\n");

        for (Map.Entry<String, Integer> e : voteCounts.entrySet()) {
            double pct = e.getValue() * 100.0 / total;
            sb.append(String.format("%-20s : %3d votes (%.1f%%)\n",
                    e.getKey(), e.getValue(), pct));
        }

        sb.append("\nTotal Votes Cast : ").append(total).append("\n\n");

        if (tie) {
            sb.append("🤝 RESULT: TIE between:\n");
            tiedList.forEach(n -> sb.append("   • ").append(n).append("\n"));
            sb.append("Each has ").append(maxVotes).append(" vote(s).");
        } else {
            sb.append("🏆 WINNER: ").append(winner).append("\n");
            sb.append("   with ").append(maxVotes).append(" vote(s)!");
        }

        JTextArea ta = new JTextArea(sb.toString());
        ta.setFont(new Font("Monospaced", Font.PLAIN, 13));
        ta.setEditable(false);
        ta.setBackground(BG_CARD);
        ta.setForeground(TEXT_PRIMARY);
        ta.setBorder(new EmptyBorder(10, 10, 10, 10));

        JOptionPane.showMessageDialog(this, new JScrollPane(ta),
                "Final Election Result", JOptionPane.INFORMATION_MESSAGE);
    }

    // ── Helpers ────────────────────────────────────────────────────
    private void refreshTable() {
        tableModel.setRowCount(0);
        int total = voteCounts.values().stream().mapToInt(i -> i).sum();

        // Sort by votes descending
        List<Map.Entry<String, Integer>> sorted = new ArrayList<>(voteCounts.entrySet());
        sorted.sort((a, b) -> b.getValue() - a.getValue());

        int rank = 1;
        String leader = "—";
        for (Map.Entry<String, Integer> entry : sorted) {
            double pct = total > 0 ? entry.getValue() * 100.0 / total : 0;
            String rankStr = rank == 1 && entry.getValue() > 0 ? "🥇 1" :
                             rank == 2 ? "🥈 2" :
                             rank == 3 ? "🥉 3" : "   " + rank;
            tableModel.addRow(new Object[]{
                    rankStr,
                    entry.getKey(),
                    entry.getValue(),
                    String.format("%.1f%%", pct),
                    pct
            });
            if (rank == 1 && entry.getValue() > 0) leader = entry.getKey();
            rank++;
        }

        // Update stats
        lblTotalContestants.setText(String.valueOf(voteCounts.size()));
        lblTotalVotes.setText(String.valueOf(total));
        lblWinner.setText(leader);
        lblWinner.setForeground(leader.equals("—") ? TEXT_MUTED : ACCENT_GOLD);
    }

    private void updateCombo() {
        cbVoteTarget.removeAllItems();
        cbVoteTarget.addItem("— Select Contestant —");
        voteCounts.keySet().forEach(cbVoteTarget::addItem);
    }

    // ── Style Helpers ──────────────────────────────────────────────
    private JLabel sectionLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("Segoe UI", Font.BOLD, 14));
        l.setForeground(ACCENT_BLUE);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        return l;
    }

    private JSeparator separator() {
        JSeparator sep = new JSeparator();
        sep.setForeground(BORDER_COLOR);
        sep.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        return sep;
    }

    private JTextField styledField(String placeholder) {
        JTextField f = new JTextField() {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (getText().isEmpty() && !hasFocus()) {
                    g.setColor(TEXT_MUTED);
                    g.setFont(getFont().deriveFont(Font.ITALIC));
                    g.drawString(placeholder, 10, getHeight() / 2 + 5);
                }
            }
        };
        f.setBackground(BG_INPUT);
        f.setForeground(TEXT_PRIMARY);
        f.setCaretColor(ACCENT_BLUE);
        f.setFont(FONT_INPUT);
        f.setBorder(new CompoundBorder(
                new LineBorder(BORDER_COLOR, 1, true),
                new EmptyBorder(7, 10, 7, 10)));
        return f;
    }

    private JComboBox<String> styledCombo(String[] items) {
        JComboBox<String> cb = new JComboBox<>(items);
        cb.setBackground(BG_INPUT);
        cb.setForeground(TEXT_PRIMARY);
        cb.setFont(FONT_INPUT);
        cb.setBorder(new LineBorder(BORDER_COLOR, 1, true));
        cb.setRenderer(new DefaultListCellRenderer() {
            @Override public Component getListCellRendererComponent(
                    JList<?> list, Object value, int index,
                    boolean isSelected, boolean cellHasFocus) {
                JLabel lbl = (JLabel) super.getListCellRendererComponent(
                        list, value, index, isSelected, cellHasFocus);
                lbl.setBackground(isSelected ? ACCENT_BLUE.darker() : BG_INPUT);
                lbl.setForeground(TEXT_PRIMARY);
                lbl.setFont(FONT_INPUT);
                lbl.setBorder(new EmptyBorder(6, 10, 6, 10));
                lbl.setOpaque(true);
                return lbl;
            }
        });
        return cb;
    }

    private JButton accentButton(String text, Color bg) {
        JButton b = new JButton(text) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                                    RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getModel().isPressed()  ? bg.darker()   :
                            getModel().isRollover() ? bg.brighter() : bg);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        b.setFont(FONT_BUTTON);
        b.setForeground(Color.WHITE);
        b.setOpaque(false);
        b.setContentAreaFilled(false);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setBorder(new EmptyBorder(9, 14, 9, 14));
        return b;
    }

    private JPanel formRow(String label, JComponent field) {
        JPanel row = new JPanel();
        row.setLayout(new BoxLayout(row, BoxLayout.Y_AXIS));
        row.setOpaque(false);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 65));

        JLabel lbl = new JLabel(label);
        lbl.setFont(FONT_LABEL);
        lbl.setForeground(TEXT_MUTED);
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);

        field.setAlignmentX(Component.LEFT_ALIGNMENT);
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));

        row.add(lbl);
        row.add(Box.createVerticalStrut(3));
        row.add(field);
        return row;
    }

    private JPanel fullWidth(JButton btn) {
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        p.add(btn, BorderLayout.CENTER);
        return p;
    }

    private void styleTable(JTable t) {
        t.setBackground(BG_DARK);
        t.setForeground(TEXT_PRIMARY);
        t.setFont(FONT_TABLE);
        t.setRowHeight(38);
        t.setShowGrid(false);
        t.setIntercellSpacing(new Dimension(0, 0));
        t.setSelectionBackground(ACCENT_BLUE.darker());
        t.setSelectionForeground(Color.WHITE);
        t.setFillsViewportHeight(true);

        JTableHeader header = t.getTableHeader();
        header.setBackground(BG_CARD);
        header.setForeground(TEXT_MUTED);
        header.setFont(FONT_HEADER);
        header.setBorder(new MatteBorder(0, 0, 1, 0, BORDER_COLOR));
        header.setReorderingAllowed(false);

        int[] widths = {70, 200, 80, 100, 200};
        for (int i = 0; i < widths.length; i++)
            t.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);

        t.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(
                    JTable tbl, Object val, boolean sel,
                    boolean focus, int row, int col) {
                super.getTableCellRendererComponent(tbl, val, sel, focus, row, col);
                setOpaque(true);
                setBorder(new EmptyBorder(0, 12, 0, 12));
                if (sel) {
                    setBackground(ACCENT_BLUE.darker());
                    setForeground(Color.WHITE);
                } else {
                    setBackground(row % 2 == 0 ? BG_DARK : TABLE_ALT);
                    setForeground(row == 0 ? ACCENT_GOLD : TEXT_PRIMARY);
                    setFont(row == 0 ? FONT_TABLE.deriveFont(Font.BOLD) : FONT_TABLE);
                }
                return this;
            }
        });
    }

    private void toast(String msg, Color color) {
        JDialog toast = new JDialog(this, false);
        toast.setUndecorated(true);
        JLabel lbl = new JLabel("  " + msg + "  ", SwingConstants.CENTER);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lbl.setForeground(Color.WHITE);
        lbl.setOpaque(true);
        lbl.setBackground(color.darker());
        lbl.setBorder(new EmptyBorder(10, 20, 10, 20));
        toast.add(lbl);
        toast.pack();
        Point loc = getLocationOnScreen();
        toast.setLocation(loc.x + getWidth() / 2 - toast.getWidth() / 2,
                          loc.y + getHeight() - 80);
        toast.setVisible(true);
        new Timer(2200, e -> toast.dispose()) {{ setRepeats(false); start(); }};
    }

    // ── Bar Renderer ───────────────────────────────────────────────
    static class BarRenderer extends JPanel implements TableCellRenderer {
        private double value = 0;
        private static final Color BAR_COLOR = new Color(56, 139, 253, 180);

        BarRenderer() { setOpaque(true); }

        @Override public Component getTableCellRendererComponent(
                JTable table, Object val, boolean isSelected,
                boolean hasFocus, int row, int col) {
            value = val instanceof Number ? ((Number) val).doubleValue() : 0;
            setBackground(isSelected ? new Color(56, 139, 253, 60) :
                          row % 2 == 0 ? new Color(13, 17, 27) : new Color(18, 24, 38));
            return this;
        }

        @Override protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (value > 0) {
                int barWidth = (int) (getWidth() * value / 100.0);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                                    RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(BAR_COLOR);
                g2.fillRoundRect(6, getHeight() / 2 - 6, barWidth - 12, 12, 6, 6);
                g2.dispose();
            }
        }
    }

    // ── Main ───────────────────────────────────────────────────────
    public static void main(String[] args) {
        try { UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName()); }
        catch (Exception ignored) {}
        SwingUtilities.invokeLater(ElectionVoteCounterGUI::new);
    }
}
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class TypingSpeedTestApp extends JFrame {

    private final Color BG = new Color(20, 22, 36);
    private final Color PANEL = new Color(31, 34, 54);
    private final Color PANEL_2 = new Color(40, 43, 66);
    private final Color TEXT = new Color(242, 244, 255);
    private final Color MUTED = new Color(163, 168, 196);
    private final Color ORANGE = new Color(255, 145, 77);
    private final Color CYAN = new Color(77, 208, 225);
    private final Color RED = new Color(255, 103, 103);
    private final Color GREEN = new Color(102, 220, 153);

    private final String[] EASY_TEXTS = {
            "Technology helps people solve problems and communicate more effectively.",
            "Practice every day to improve your typing speed and accuracy.",
            "Learning new skills becomes easier when you stay focused and consistent."
    };

    private final String[] MEDIUM_TEXTS = {
            "Software development combines logical thinking, creativity, testing, and continuous improvement.",
            "Modern computer systems depend on reliable networks, secure applications, and efficient data processing.",
            "Good typing accuracy is more important than speed because correct work saves time during editing."
    };

    private final String[] HARD_TEXTS = {
            "A well-designed information system should be efficient, user-friendly, maintainable, secure, and capable of supporting future requirements.",
            "Developers often improve software quality by combining version control, automated testing, careful debugging, and clear documentation.",
            "Digital transformation requires organizations to integrate technology, people, processes, and data into a consistent working environment."
    };

    private JTextArea sampleArea;
    private JTextArea typingArea;
    private JLabel timerValue;
    private JLabel wpmValue;
    private JLabel accuracyValue;
    private JLabel errorsValue;
    private JLabel statusLabel;
    private JComboBox<String> difficultyBox;
    private DefaultListModel<String> historyModel;

    private Timer timer;
    private int secondsLeft = 60;
    private int totalSeconds = 60;
    private boolean running = false;
    private String targetText = "";

    public TypingSpeedTestApp() {
        setTitle("TypeFlow - Typing Speed Test");
        setSize(1050, 720);
        setMinimumSize(new Dimension(920, 640));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(BG);
        root.setBorder(new EmptyBorder(18, 22, 18, 22));
        setContentPane(root);

        root.add(createHeader(), BorderLayout.NORTH);
        root.add(createMainContent(), BorderLayout.CENTER);

        loadNewText();
        setupTimer();
    }

    private JPanel createHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.setBorder(new EmptyBorder(0, 0, 16, 0));

        JPanel left = new JPanel();
        left.setOpaque(false);
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("TypeFlow");
        title.setForeground(TEXT);
        title.setFont(new Font("SansSerif", Font.BOLD, 30));

        JLabel subtitle = new JLabel("Java Desktop Typing Speed Test");
        subtitle.setForeground(MUTED);
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 13));

        left.add(title);
        left.add(Box.createVerticalStrut(2));
        left.add(subtitle);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        right.setOpaque(false);

        JLabel diffLabel = new JLabel("Difficulty");
        diffLabel.setForeground(MUTED);

        difficultyBox = new JComboBox<>(new String[]{"Easy", "Medium", "Hard"});
        difficultyBox.setBackground(PANEL);
        difficultyBox.setForeground(TEXT);
        difficultyBox.setFocusable(false);
        difficultyBox.addActionListener(e -> {
            if (!running) loadNewText();
        });

        JButton newTextButton = makeButton("New Text", CYAN, BG);
        newTextButton.addActionListener(e -> {
            if (running) resetTest();
            loadNewText();
        });

        right.add(diffLabel);
        right.add(difficultyBox);
        right.add(newTextButton);

        header.add(left, BorderLayout.WEST);
        header.add(right, BorderLayout.EAST);

        return header;
    }

    private JPanel createMainContent() {
        JPanel main = new JPanel(new BorderLayout(14, 14));
        main.setOpaque(false);

        main.add(createStatsPanel(), BorderLayout.NORTH);

        JPanel center = new JPanel(new GridLayout(1, 2, 14, 0));
        center.setOpaque(false);

        center.add(createTypingPanel());
        center.add(createHistoryPanel());

        main.add(center, BorderLayout.CENTER);

        return main;
    }

    private JPanel createStatsPanel() {
        JPanel stats = new JPanel(new GridLayout(1, 4, 12, 0));
        stats.setOpaque(false);

        timerValue = new JLabel("60s");
        wpmValue = new JLabel("0");
        accuracyValue = new JLabel("100%");
        errorsValue = new JLabel("0");

        stats.add(statCard("TIME", timerValue, ORANGE));
        stats.add(statCard("WPM", wpmValue, CYAN));
        stats.add(statCard("ACCURACY", accuracyValue, GREEN));
        stats.add(statCard("ERRORS", errorsValue, RED));

        return stats;
    }

    private JPanel statCard(String label, JLabel value, Color accent) {
        JPanel card = new JPanel();
        card.setBackground(PANEL);
        card.setBorder(new EmptyBorder(14, 16, 14, 16));
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));

        JLabel l = new JLabel(label);
        l.setForeground(MUTED);
        l.setFont(new Font("SansSerif", Font.BOLD, 11));

        value.setForeground(accent);
        value.setFont(new Font("SansSerif", Font.BOLD, 28));

        card.add(l);
        card.add(Box.createVerticalStrut(5));
        card.add(value);

        return card;
    }

    private JPanel createTypingPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 12));
        panel.setBackground(PANEL);
        panel.setBorder(new EmptyBorder(18, 18, 18, 18));

        JPanel top = new JPanel();
        top.setOpaque(false);
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));

        JLabel sampleTitle = new JLabel("Text to Type");
        sampleTitle.setForeground(TEXT);
        sampleTitle.setFont(new Font("SansSerif", Font.BOLD, 16));

        sampleArea = new JTextArea();
        sampleArea.setLineWrap(true);
        sampleArea.setWrapStyleWord(true);
        sampleArea.setEditable(false);
        sampleArea.setFocusable(false);
        sampleArea.setBackground(PANEL_2);
        sampleArea.setForeground(new Color(218, 222, 241));
        sampleArea.setFont(new Font("Monospaced", Font.PLAIN, 16));
        sampleArea.setBorder(new EmptyBorder(14, 14, 14, 14));
        sampleArea.setRows(6);

        top.add(sampleTitle);
        top.add(Box.createVerticalStrut(8));
        top.add(sampleArea);

        JPanel typingBlock = new JPanel(new BorderLayout(0, 8));
        typingBlock.setOpaque(false);

        JLabel typeTitle = new JLabel("Your Typing");
        typeTitle.setForeground(TEXT);
        typeTitle.setFont(new Font("SansSerif", Font.BOLD, 16));

        typingArea = new JTextArea();
        typingArea.setLineWrap(true);
        typingArea.setWrapStyleWord(true);
        typingArea.setBackground(new Color(22, 24, 39));
        typingArea.setForeground(TEXT);
        typingArea.setCaretColor(ORANGE);
        typingArea.setFont(new Font("Monospaced", Font.PLAIN, 16));
        typingArea.setBorder(new EmptyBorder(14, 14, 14, 14));
        typingArea.setRows(7);

        typingArea.addKeyListener(new KeyAdapter() {
            @Override
            public void keyTyped(KeyEvent e) {
                if (!running) {
                    startTest();
                }
                SwingUtilities.invokeLater(() -> updateLiveStats());
            }
        });

        typingBlock.add(typeTitle, BorderLayout.NORTH);
        typingBlock.add(new JScrollPane(typingArea), BorderLayout.CENTER);

        JPanel controls = new JPanel(new BorderLayout());
        controls.setOpaque(false);

        statusLabel = new JLabel("Start typing to begin the test.");
        statusLabel.setForeground(MUTED);
        statusLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        buttons.setOpaque(false);

        JButton reset = makeButton("Reset", new Color(74, 78, 107), TEXT);
        reset.addActionListener(e -> resetTest());

        JButton finish = makeButton("Finish Test", ORANGE, BG);
        finish.addActionListener(e -> finishTest());

        buttons.add(reset);
        buttons.add(finish);

        controls.add(statusLabel, BorderLayout.WEST);
        controls.add(buttons, BorderLayout.EAST);

        panel.add(top, BorderLayout.NORTH);
        panel.add(typingBlock, BorderLayout.CENTER);
        panel.add(controls, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel createHistoryPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 12));
        panel.setBackground(PANEL);
        panel.setBorder(new EmptyBorder(18, 18, 18, 18));

        JPanel titlePanel = new JPanel();
        titlePanel.setOpaque(false);
        titlePanel.setLayout(new BoxLayout(titlePanel, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("Recent Results");
        title.setForeground(TEXT);
        title.setFont(new Font("SansSerif", Font.BOLD, 18));

        JLabel sub = new JLabel("Your completed typing tests");
        sub.setForeground(MUTED);
        sub.setFont(new Font("SansSerif", Font.PLAIN, 12));

        titlePanel.add(title);
        titlePanel.add(Box.createVerticalStrut(2));
        titlePanel.add(sub);

        historyModel = new DefaultListModel<>();
        JList<String> historyList = new JList<>(historyModel);
        historyList.setBackground(new Color(22, 24, 39));
        historyList.setForeground(TEXT);
        historyList.setFont(new Font("SansSerif", Font.PLAIN, 13));
        historyList.setFixedCellHeight(42);
        historyList.setBorder(new EmptyBorder(10, 10, 10, 10));

        JPanel guide = new JPanel();
        guide.setBackground(PANEL_2);
        guide.setBorder(new EmptyBorder(14, 14, 14, 14));
        guide.setLayout(new BoxLayout(guide, BoxLayout.Y_AXIS));

        JLabel gTitle = new JLabel("How it works");
        gTitle.setForeground(CYAN);
        gTitle.setFont(new Font("SansSerif", Font.BOLD, 14));

        JLabel g1 = guideLine("1. Choose a difficulty level.");
        JLabel g2 = guideLine("2. Start typing the displayed text.");
        JLabel g3 = guideLine("3. Your WPM and accuracy update live.");
        JLabel g4 = guideLine("4. Finish or wait until the timer ends.");

        guide.add(gTitle);
        guide.add(Box.createVerticalStrut(10));
        guide.add(g1);
        guide.add(Box.createVerticalStrut(6));
        guide.add(g2);
        guide.add(Box.createVerticalStrut(6));
        guide.add(g3);
        guide.add(Box.createVerticalStrut(6));
        guide.add(g4);

        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setOpaque(false);
        bottom.add(guide, BorderLayout.CENTER);

        panel.add(titlePanel, BorderLayout.NORTH);
        panel.add(new JScrollPane(historyList), BorderLayout.CENTER);
        panel.add(bottom, BorderLayout.SOUTH);

        return panel;
    }

    private JLabel guideLine(String text) {
        JLabel label = new JLabel(text);
        label.setForeground(new Color(210, 214, 235));
        label.setFont(new Font("SansSerif", Font.PLAIN, 12));
        return label;
    }

    private JButton makeButton(String text, Color bg, Color fg) {
        JButton button = new JButton(text);
        button.setBackground(bg);
        button.setForeground(fg);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setFont(new Font("SansSerif", Font.BOLD, 12));
        button.setBorder(new EmptyBorder(10, 14, 10, 14));
        return button;
    }

    private void loadNewText() {
        Random random = new Random();
        String level = (String) difficultyBox.getSelectedItem();

        if ("Easy".equals(level)) {
            targetText = EASY_TEXTS[random.nextInt(EASY_TEXTS.length)];
            totalSeconds = 60;
        } else if ("Medium".equals(level)) {
            targetText = MEDIUM_TEXTS[random.nextInt(MEDIUM_TEXTS.length)];
            totalSeconds = 75;
        } else {
            targetText = HARD_TEXTS[random.nextInt(HARD_TEXTS.length)];
            totalSeconds = 90;
        }

        secondsLeft = totalSeconds;
        sampleArea.setText(targetText);
        timerValue.setText(secondsLeft + "s");
        typingArea.setText("");
        wpmValue.setText("0");
        accuracyValue.setText("100%");
        errorsValue.setText("0");
        statusLabel.setText("Start typing to begin the test.");
    }

    private void setupTimer() {
        timer = new Timer(1000, e -> {
            if (secondsLeft > 0) {
                secondsLeft--;
                timerValue.setText(secondsLeft + "s");
                updateLiveStats();
            } else {
                finishTest();
            }
        });
    }

    private void startTest() {
        running = true;
        timer.start();
        statusLabel.setText("Test in progress...");
    }

    private void resetTest() {
        timer.stop();
        running = false;
        secondsLeft = totalSeconds;
        typingArea.setText("");
        timerValue.setText(secondsLeft + "s");
        wpmValue.setText("0");
        accuracyValue.setText("100%");
        errorsValue.setText("0");
        statusLabel.setText("Test reset. Start typing when ready.");
        typingArea.requestFocusInWindow();
    }

    private void updateLiveStats() {
        String typed = typingArea.getText();

        int elapsed = Math.max(1, totalSeconds - secondsLeft);
        int words = typed.trim().isEmpty() ? 0 : typed.trim().split("\\s+").length;
        int wpm = (int) Math.round(words / (elapsed / 60.0));

        int errors = calculateErrors(typed, targetText);
        int compared = Math.max(typed.length(), 1);
        double accuracy = Math.max(0, 100.0 - ((errors * 100.0) / compared));

        wpmValue.setText(String.valueOf(wpm));
        accuracyValue.setText(String.format("%.0f%%", accuracy));
        errorsValue.setText(String.valueOf(errors));

        if (typed.equals(targetText)) {
            finishTest();
        }
    }

    private int calculateErrors(String typed, String target) {
        int min = Math.min(typed.length(), target.length());
        int errors = 0;

        for (int i = 0; i < min; i++) {
            if (typed.charAt(i) != target.charAt(i)) {
                errors++;
            }
        }

        if (typed.length() > target.length()) {
            errors += typed.length() - target.length();
        }

        return errors;
    }

    private void finishTest() {
        if (!running && typingArea.getText().trim().isEmpty()) {
            statusLabel.setText("Type something before finishing the test.");
            return;
        }

        timer.stop();
        running = false;
        updateLiveStats();

        String time = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd MMM HH:mm"));
        String result = time + "   |   " +
                wpmValue.getText() + " WPM   |   " +
                accuracyValue.getText() + " accuracy";

        historyModel.add(0, result);
        if (historyModel.size() > 8) {
            historyModel.removeElementAt(historyModel.size() - 1);
        }

        statusLabel.setText("Test completed. Great work!");

        JOptionPane.showMessageDialog(
                this,
                "Typing Test Completed!\n\n" +
                        "WPM: " + wpmValue.getText() + "\n" +
                        "Accuracy: " + accuracyValue.getText() + "\n" +
                        "Errors: " + errorsValue.getText(),
                "Result",
                JOptionPane.INFORMATION_MESSAGE
        );
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {}

            TypingSpeedTestApp app = new TypingSpeedTestApp();
            app.setVisible(true);
        });
    }
}

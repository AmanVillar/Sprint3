package solitaire;
 
import javax.swing.*;
import java.awt.*;
 
public class main extends JFrame implements gameListener {
    private final gameController controller;
    private final BoardPanel boardPanel;
 
    private JLabel statusLabel;
    private JLabel pegCountLabel;
    private JSpinner sizeSpinner;
    private JComboBox<String> boardTypeCombo;
    private JRadioButton manualRadio;
    private JRadioButton autoplayRadio;
    private JButton autoplayBtn;
    private JButton randomizeBtn;
 
    public main() {
        controller = new gameController();
        controller.setListener(this);
        boardPanel = new BoardPanel(controller);
 
        setTitle("Peg Solitaire");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);
        buildUI();
        pack();
        setLocationRelativeTo(null);
    }
    //ui
    private void buildUI() {
        JPanel root = new JPanel(new BorderLayout(8, 8));
        root.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        root.setBackground(new Color(60, 45, 30));
        root.add(buildTopPanel(), BorderLayout.NORTH);
        root.add(boardPanel, BorderLayout.CENTER);
        root.add(buildBottomPanel(), BorderLayout.SOUTH);
        add(root);
    }
 
    private JPanel buildTopPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        panel.setOpaque(false);
        panel.add(styledLabel("Size:")); //board size
        SpinnerNumberModel mdl = new SpinnerNumberModel(7, 3, 15, 2);
        sizeSpinner = new JSpinner(mdl);
        sizeSpinner.setPreferredSize(new Dimension(52, 26));
        panel.add(sizeSpinner);
        //board type
        panel.add(styledLabel("Type:"));
        boardTypeCombo = new JComboBox<>(new String[]{"English", "Hexagon", "Diamond"});
        panel.add(boardTypeCombo);
        //game mode
        panel.add(styledLabel("Mode:"));
        manualRadio   = new JRadioButton("Manual");
        autoplayRadio = new JRadioButton("Autoplay");
        manualRadio.setOpaque(false);
        autoplayRadio.setOpaque(false);
        manualRadio.setForeground(Color.WHITE);
        autoplayRadio.setForeground(Color.WHITE);
        manualRadio.setSelected(true);
        ButtonGroup modeGroup = new ButtonGroup();
        modeGroup.add(manualRadio);
        modeGroup.add(autoplayRadio);
        panel.add(manualRadio);
        panel.add(autoplayRadio);
        //buttons
        JButton newGameBtn = new JButton("New Game");
        newGameBtn.setFont(new Font("Arial", Font.BOLD, 13));
        newGameBtn.addActionListener(e -> startNewGame());
        panel.add(newGameBtn);
 
        autoplayBtn = new JButton("Play");
        autoplayBtn.setBackground(new Color(50, 150, 50));
        autoplayBtn.setForeground(Color.BLACK);
        autoplayBtn.setFont(new Font("Arial", Font.BOLD, 13));
        autoplayBtn.addActionListener(e -> toggleAutoplay());
        autoplayBtn.setEnabled(false);
        panel.add(autoplayBtn);
 
        randomizeBtn = new JButton("Randomize");
        randomizeBtn.setBackground(new Color(180, 100, 20));
        randomizeBtn.setForeground(Color.BLACK);
        randomizeBtn.setFont(new Font("Arial", Font.BOLD, 13));
        randomizeBtn.addActionListener(e -> controller.randomise());
        panel.add(randomizeBtn);
 
        return panel;
    }
 
    private JPanel buildBottomPanel() {
        JPanel panel = new JPanel(new BorderLayout(6, 4));
        panel.setOpaque(false);
 
        statusLabel   = new JLabel("Choose settings and click New Game.");
        pegCountLabel = new JLabel("Pegs: --");
 
        statusLabel.setForeground(Color.WHITE);
        statusLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        pegCountLabel.setForeground(new Color(255, 220, 100));
        pegCountLabel.setFont(new Font("Arial", Font.BOLD, 13));
 
        panel.add(statusLabel,   BorderLayout.CENTER);
        panel.add(pegCountLabel, BorderLayout.EAST);
        return panel;
    }
 
    private JLabel styledLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setForeground(Color.WHITE);
        lbl.setFont(new Font("Arial", Font.PLAIN, 13));
        return lbl;
    }
 
    private void startNewGame() {
        controller.stopAutoplay();
        autoplayBtn.setText("Play");
        
        int    size = (Integer) sizeSpinner.getValue();
        String type = (String)  boardTypeCombo.getSelectedItem();
        gameMode mode = autoplayRadio.isSelected() ? gameMode.AUTOPLAY : gameMode.MANUAL;
 
        if ("Diamond".equals(type)) {
            JOptionPane.showMessageDialog(this,
                "Diamond board is not yet ready", "Not available", JOptionPane.INFORMATION_MESSAGE);
            boardTypeCombo.setSelectedIndex(0);
            return;
        }
        controller.setBoardSize(size);
        controller.setBoardType(BoardType.fromDisplayName(type));
        controller.setGameMode(mode);
        controller.newGame();
 
        boolean isAutoplay = (mode == gameMode.AUTOPLAY);
        autoplayBtn.setEnabled(isAutoplay);
        randomizeBtn.setEnabled(!isAutoplay);
 
        statusLabel.setText(isAutoplay ? "Autoplay ready. Press Play to start" : "New game started. Click a peg to select");
 
        boardPanel.revalidate();
        pack();
        setLocationRelativeTo(null);
    }
 
    private void toggleAutoplay() {
        if (controller.isGameOver()) return;
        if (autoplayBtn.getText().equals("Play")) {
            controller.startAutoplay();
            autoplayBtn.setText("Pause");
        } else {
            controller.stopAutoplay();
            autoplayBtn.setText("Play");
        }
    }
    //callbacks
    @Override
    public void onBoardChanged() {
        pegCountLabel.setText("Pegs: " + controller.getBoard().getPegCount());
        if (controller.getGameMode() == gameMode.MANUAL) {
            if (controller.hasSelection()) {
                int r = controller.getSelectedRow(), c = controller.getSelectedCol();
                statusLabel.setText(String.format("Selected (%d,%d). Click a green cell to move", r, c));
            } else {
                statusLabel.setText("Click a peg to select");
            }
        } else {
            statusLabel.setText("Autoplay running... pegs: " + controller.getBoard().getPegCount());
        }
        boardPanel.repaint();
    }
 
    @Override
    public void onGameOver(int pegsLeft) {
        controller.stopAutoplay();
        autoplayBtn.setText("Play");
        boardPanel.repaint();
        pegCountLabel.setText("Pegs: " + pegsLeft);
        statusLabel.setText("Game Over Pegs remaining: " + pegsLeft);
        JOptionPane.showMessageDialog(this,
            "Game Over\nPegs remaining: " + pegsLeft +
            "\nGame log saved",
            "Game Over", JOptionPane.INFORMATION_MESSAGE);
    }
 
    @Override
    public void onInvalidMove() {
        statusLabel.setText("Invalid move");
    }
 
    @Override
    public void onAutoplayStep() {
    }
    
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new main().setVisible(true));
    }
}
import javax.swing.*;
import java.awt.*;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(Main::createAndShowGui);
    }

    private static void createAndShowGui() {
        World world = new World(120, 70);
        SimulationEngine engine = new SimulationEngine(world, null);
        SimulationPanel panel = new SimulationPanel(engine);
        engine.setPanel(panel);

        JFrame frame = new JFrame("Ant Adaptation – Simulácia kolónií mravcov");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLayout(new BorderLayout());

        // Horný stavový panel
        JLabel statusLabel = new JLabel("", SwingConstants.CENTER);
        statusLabel.setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));
        statusLabel.setFont(new Font("SansSerif", Font.BOLD, 13));

        Runnable updateStatus = () -> statusLabel.setText(String.format(
                "Tik: %d   |   Modrí: %d mravcov, %d hniezd, %.0f jedla   |   Červení: %d mravcov, %d hniezd, %.0f jedla   |   Kvety: %d",
                world.getTicks(),
                engine.countAnts(Team.BLUE), engine.countNests(Team.BLUE), engine.getTotalFood(Team.BLUE),
                engine.countAnts(Team.RED), engine.countNests(Team.RED), engine.getTotalFood(Team.RED),
                engine.countFlowers()
        ));
        engine.setOnTickListener(updateStatus);

        // Spodný ovládací panel
        JPanel controls = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 6));

        JButton btnToggle = new JButton("Pauza");
        JButton btnStep = new JButton("Krok");
        JButton btnReset = new JButton("Nová hra");

        btnToggle.addActionListener(e -> {
            engine.toggleRunning();
            btnToggle.setText(engine.isRunning() ? "Pauza" : "Štart");
        });

        btnStep.addActionListener(e -> {
            if (engine.isRunning()) {
                engine.stop();
                btnToggle.setText("Štart");
            }
            engine.go();
        });

        btnReset.addActionListener(e -> engine.setup());

        // Nástroje pre klikanie/ťahanie myšou
        JRadioButton rbChem = new JRadioButton("Feromón", true);
        JRadioButton rbFlower = new JRadioButton("Kvet");
        JRadioButton rbVinegar = new JRadioButton("Ocot");
        ButtonGroup toolGroup = new ButtonGroup();
        toolGroup.add(rbChem);
        toolGroup.add(rbFlower);
        toolGroup.add(rbVinegar);

        rbChem.addActionListener(e -> panel.setCurrentTool("Chemical"));
        rbFlower.addActionListener(e -> panel.setCurrentTool("Flower"));
        rbVinegar.addActionListener(e -> panel.setCurrentTool("Vinegar"));

        // Posuvníky agresie a vyparovania
        JSlider blueAggr = new JSlider(0, 100, (int) world.getBlueAggression());
        blueAggr.setPreferredSize(new Dimension(85, 22));
        blueAggr.addChangeListener(e -> world.setBlueAggression(blueAggr.getValue()));

        JSlider redAggr = new JSlider(0, 100, (int) world.getRedAggression());
        redAggr.setPreferredSize(new Dimension(85, 22));
        redAggr.addChangeListener(e -> world.setRedAggression(redAggr.getValue()));

        JSlider evap = new JSlider(0, 20, (int) world.getEvaporationRate());
        evap.setPreferredSize(new Dimension(75, 22));
        evap.addChangeListener(e -> world.setEvaporationRate(evap.getValue()));

        controls.add(btnToggle);
        controls.add(btnStep);
        controls.add(btnReset);
        controls.add(new JSeparator(SwingConstants.VERTICAL));
        controls.add(new JLabel("Nástroj:"));
        controls.add(rbChem);
        controls.add(rbFlower);
        controls.add(rbVinegar);
        controls.add(new JSeparator(SwingConstants.VERTICAL));
        controls.add(new JLabel("Agresia M:"));
        controls.add(blueAggr);
        controls.add(new JLabel("Č:"));
        controls.add(redAggr);
        controls.add(new JLabel("Odpar:"));
        controls.add(evap);

        frame.add(statusLabel, BorderLayout.NORTH);
        frame.add(panel, BorderLayout.CENTER);
        frame.add(controls, BorderLayout.SOUTH);

        engine.setup();
        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
        engine.start();
    }
}

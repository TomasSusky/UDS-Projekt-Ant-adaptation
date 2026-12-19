import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;

/**
 * Trieda zodpovedná za grafické zobrazenie simulácie a používateľské rozhranie.
 * Vykresľuje aktuálny stav sveta na obrazovku a spracováva vstupy používateľa
 * (napr. ovládacie tlačidlá), pričom volá metódy triedy SimulationEngine.
 */
public class SimulationPanel extends JPanel {
    private SimulationEngine simulationEngine;

    public SimulationPanel(SimulationEngine simulationEngine) {
        this.simulationEngine = simulationEngine;
        setBackground(Color.WHITE);

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                SimulationPanel.this.mouseClicked(e);
            }
        });
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        if (simulationEngine == null || simulationEngine.getWorld() == null) {
            return;
        }

        World world = simulationEngine.getWorld();
        Patch[][] patches = world.getPatches();
        int width = patches.length;
        int height = patches[0].length;

        double cellWidth = (double) getWidth() / width;
        double cellHeight = (double) getHeight() / height;

        // 1. Vykreslenie políčok (patches) a feromónov
        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                double pheromone = patches[x][y].getPheromone();
                if (pheromone > 0) {
                    int intensity = (int) Math.min(255, pheromone * 255);
                    g.setColor(new Color(255 - intensity, 255, 255 - intensity));
                } else {
                    g.setColor(new Color(245, 245, 240));
                }
                g.fillRect(
                    (int) (x * cellWidth),
                    (int) (y * cellHeight),
                    (int) Math.ceil(cellWidth),
                    (int) Math.ceil(cellHeight)
                );
            }
        }

        // 2. Vykreslenie agentov (kópia zoznamu kvôli bezpečnosti pri vlákne/prekreslení)
        List<Agent> agents = new ArrayList<>(world.getAgents());
        for (Agent a : agents) {
            int px = (int) (a.getX() * cellWidth);
            int py = (int) (a.getY() * cellHeight);

            if (a instanceof Nest) {
                g.setColor(new Color(139, 69, 19)); // hnedá
                g.fillRect(px - 8, py - 8, 16, 16);
            } else if (a instanceof Flower) {
                Flower f = (Flower) a;
                g.setColor(f.getNectarAmount() > 0 ? Color.ORANGE : Color.LIGHT_GRAY);
                g.fillOval(px - 5, py - 5, 10, 10);
            } else if (a instanceof Ant) {
                Ant ant = (Ant) a;
                g.setColor(ant.isCarryingFood() ? Color.RED : Color.BLACK);
                g.fillOval(px - 3, py - 3, 6, 6);
            } else if (a instanceof QueenMale) {
                g.setColor(new Color(128, 0, 128)); // fialová
                g.fillOval(px - 5, py - 5, 10, 10);
            }
        }
    }

    public void mouseClicked(MouseEvent e) {
        if (simulationEngine == null || simulationEngine.getWorld() == null) {
            return;
        }

        World world = simulationEngine.getWorld();
        Patch[][] patches = world.getPatches();
        int width = patches.length;
        int height = patches[0].length;

        double worldX = (double) e.getX() / getWidth() * width;
        double worldY = (double) e.getY() / getHeight() * height;

        // Ľavé kliknutie pridá nový kvet, pravé kliknutie pridá feromón na políčko
        if (e.getButton() == MouseEvent.BUTTON1) {
            world.getAgents().add(new Flower(worldX, worldY, 10.0, world));
        } else if (e.getButton() == MouseEvent.BUTTON3) {
            Patch p = world.getPatch((int) worldX, (int) worldY);
            if (p != null) {
                p.setPheromone(1.0);
            }
        }

        repaint();
    }

    public void setSimulationEngine(SimulationEngine simulationEngine) {
        this.simulationEngine = simulationEngine;
    }

    public SimulationEngine getSimulationEngine() {
        return simulationEngine;
    }
}
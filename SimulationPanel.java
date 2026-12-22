import javax.swing.JPanel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;

public class SimulationPanel extends JPanel {
    private SimulationEngine simulationEngine;
    private String currentTool = "Chemical";

    public SimulationPanel(SimulationEngine simulationEngine) {
        this.simulationEngine = simulationEngine;
        World world = simulationEngine.getWorld();
        setPreferredSize(new Dimension(world.getWidth() * 8, world.getHeight() * 8));
        setBackground(new Color(46, 125, 50));

        MouseAdapter adapter = new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                SimulationPanel.this.mouseClicked(e);
            }

            @Override
            public void mousePressed(MouseEvent e) {
                handleTouch(e);
            }

            @Override
            public void mouseDragged(MouseEvent e) {
                handleTouch(e);
            }
        };
        addMouseListener(adapter);
        addMouseMotionListener(adapter);
    }

    public void mouseClicked(MouseEvent e) {
        handleTouch(e);
    }

    private void handleTouch(MouseEvent e) {
        if (simulationEngine == null) {
            return;
        }
        World world = simulationEngine.getWorld();
        if (world == null || getWidth() <= 0 || getHeight() <= 0) {
            return;
        }

        int px = (int) (e.getX() / (getWidth() / (double) world.getWidth()));
        int py = (int) (e.getY() / (getHeight() / (double) world.getHeight()));
        if (!world.isInside(px, py)) {
            return;
        }

        switch (currentTool) {
            case "Chemical" -> {
                for (int dx = -1; dx <= 1; dx++) {
                    for (int dy = -1; dy <= 1; dy++) {
                        Patch p = world.getPatch(px + dx, py + dy);
                        if (p != null) {
                            p.addChemical(60.0);
                        }
                    }
                }
            }
            case "Flower" -> {
                boolean hasFlowerNearby = false;
                for (Agent a : world.getAgentsInRadius(px, py, 3.0)) {
                    if (a instanceof Flower && a.isAlive()) {
                        hasFlowerNearby = true;
                        break;
                    }
                }
                if (!hasFlowerNearby) {
                    world.addAgent(new Flower(px, py, 8, world));
                    world.setFoodArea(px, py, true);
                }
            }
            case "Vinegar" -> {
                for (int dx = -1; dx <= 1; dx++) {
                    for (int dy = -1; dy <= 1; dy++) {
                        Patch p = world.getPatch(px + dx, py + dy);
                        if (p != null) {
                            p.setPheromone(0.0);
                        }
                    }
                }
            }
            default -> { }
        }
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (simulationEngine == null || simulationEngine.getWorld() == null) {
            return;
        }

        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        World world = simulationEngine.getWorld();
        int w = world.getWidth();
        int h = world.getHeight();
        double cellW = getWidth() / (double) w;
        double cellH = getHeight() / (double) h;

        // 1. Tráva a feromóny
        g2.setColor(new Color(46, 125, 50));
        g2.fillRect(0, 0, getWidth(), getHeight());

        Patch[][] patches = world.getPatches();
        for (int x = 0; x < w; x++) {
            for (int y = 0; y < h; y++) {
                double chem = patches[x][y].getChemical();
                if (chem > 2.0) {
                    int alpha = (int) Math.min(220, chem * 3.0);
                    g2.setColor(new Color(255, 105, 180, alpha));
                    int rx = (int) Math.floor(x * cellW);
                    int ry = (int) Math.floor(y * cellH);
                    g2.fillRect(rx, ry, (int) Math.ceil(cellW), (int) Math.ceil(cellH));
                }
            }
        }

        List<Agent> snapshot = new ArrayList<>(world.getAgents());

        // 2. Kvety
        for (Agent a : snapshot) {
            if (a instanceof Flower flower && flower.isAlive()) {
                double sx = flower.getX() * cellW;
                double sy = flower.getY() * cellH;
                int petals = flower.getFoodAmount();
                int r = (int) Math.max(4, cellW * 0.55);

                g2.setColor(Color.YELLOW);
                for (int i = 0; i < petals; i++) {
                    double angle = (2.0 * Math.PI * i) / flower.getMaxFoodAmount();
                    int px = (int) Math.round(sx + Math.cos(angle) * r);
                    int py = (int) Math.round(sy + Math.sin(angle) * r);
                    g2.fillOval(px - 3, py - 3, 6, 6);
                }
                g2.setColor(new Color(255, 165, 0));
                g2.fillOval((int) sx - 3, (int) sy - 3, 6, 6);
            }
        }

        // 3. Hniezda
        for (Agent a : snapshot) {
            if (a instanceof Nest nest && nest.isAlive()) {
                int sx = (int) Math.round(nest.getX() * cellW);
                int sy = (int) Math.round(nest.getY() * cellH);
                int outer = (int) Math.max(24, cellW * 3.2);
                int inner = (int) Math.max(12, cellW * 1.6);

                g2.setColor(new Color(93, 64, 55));
                g2.fillOval(sx - outer / 2, sy - outer / 2, outer, outer);

                g2.setColor(nest.getTeam().color);
                g2.fillOval(sx - inner / 2, sy - inner / 2, inner, inner);

                g2.setColor(Color.WHITE);
                g2.setFont(new Font("SansSerif", Font.BOLD, 12));
                String label = String.format("Jedlo: %.0f", Math.max(0.0, nest.getFoodStore()));
                int tw = g2.getFontMetrics().stringWidth(label);
                g2.drawString(label, sx - tw / 2, sy + outer / 2 + 14);
            }
        }

        // 4. Mravce, kráľovné a samce
        for (Agent a : snapshot) {
            if (!a.isAlive()) {
                continue;
            }
            double sx = a.getX() * cellW;
            double sy = a.getY() * cellH;

            if (a instanceof Ant ant) {
                // Skrytie mravca v hniezde (podľa NetLogo go-into-nest)
                if (!ant.hasFood() && isNearAnyNest(world, ant.getX(), ant.getY(), 3.0)) {
                    continue;
                }

                Graphics2D ga = (Graphics2D) g2.create();
                ga.translate(sx, sy);
                ga.rotate(Math.toRadians(ant.getHeading()));

                int bodyLen = (int) Math.max(7, ant.getSize() * 3.5);
                int bodyWid = (int) Math.max(4, ant.getSize() * 2.0);

                if (ant.isFighting()) {
                    ga.setColor(new Color(255, 193, 7, 160));
                    ga.drawOval(-bodyLen, -bodyLen, bodyLen * 2, bodyLen * 2);
                }

                ga.setColor(ant.getTeam().color);
                ga.fillOval(-bodyLen / 2, -bodyWid / 2, bodyLen, bodyWid);

                if (ant.hasFood()) {
                    ga.setColor(Color.YELLOW);
                    ga.fillOval(bodyLen / 2 - 1, -2, 5, 5);
                }
                ga.dispose();
            } else if (a instanceof Queen || a instanceof Male) {
                Graphics2D gw = (Graphics2D) g2.create();
                gw.translate(sx, sy);
                gw.rotate(Math.toRadians(a.getHeading()));
                int size = (a instanceof Queen) ? 10 : 7;

                gw.setColor(new Color(255, 255, 255, 190));
                gw.fillOval(-size / 2, -size, size, size);
                gw.fillOval(-size / 2, 0, size, size);

                gw.setColor(a.getTeam().color);
                gw.fillOval(-size / 2, -size / 3, size, (int) (size * 0.66));
                gw.dispose();
            }
        }

        // 5. Oznámenie víťaza
        String winner = simulationEngine.getWinnerMessage();
        if (winner != null) {
            g2.setColor(new Color(0, 0, 0, 170));
            int bw = 360;
            int bh = 46;
            int bx = (getWidth() - bw) / 2;
            int by = 16;
            g2.fillRoundRect(bx, by, bw, bh, 12, 12);

            g2.setColor(Color.WHITE);
            g2.setFont(new Font("SansSerif", Font.BOLD, 18));
            int tw = g2.getFontMetrics().stringWidth(winner);
            g2.drawString(winner, (getWidth() - tw) / 2, by + 30);
        }
    }

    private boolean isNearAnyNest(World world, double x, double y, double radius) {
        for (Agent a : world.getAgentsInRadius(x, y, radius)) {
            if (a instanceof Nest && a.isAlive()) {
                return true;
            }
        }
        return false;
    }

    public void setCurrentTool(String currentTool) {
        this.currentTool = currentTool;
    }

    public String getCurrentTool() {
        return currentTool;
    }

    public SimulationEngine getSimulationEngine() {
        return simulationEngine;
    }

    public void setSimulationEngine(SimulationEngine simulationEngine) {
        this.simulationEngine = simulationEngine;
    }
}

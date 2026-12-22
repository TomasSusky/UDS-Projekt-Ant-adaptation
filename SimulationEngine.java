import javax.swing.Timer;
import java.util.ArrayList;
import java.util.List;

public class SimulationEngine {
    private World world;
    private SimulationPanel panel;
    private final Timer timer;
    private String winnerMessage;
    private Runnable onTickListener;

    public SimulationEngine(World world, SimulationPanel panel) {
        this.world = world;
        this.panel = panel;
        this.timer = new Timer(33, e -> go());
    }

    public void setup() {
        winnerMessage = null;
        world.clear();

        int width = world.getWidth();
        int height = world.getHeight();

        // Počiatočné kvety (45 kvetov po mape)
        world.flowering(45, 1.0);

        // Modrá kolónia vľavo a červená vpravo
        Nest blueNest = new Nest(width * 0.25, height * 0.5, Team.BLUE, 0.0, world);
        Nest redNest = new Nest(width * 0.75, height * 0.5, Team.RED, 0.0, world);
        world.addAgent(blueNest);
        world.addAgent(redNest);

        blueNest.hatchAnts(10);
        redNest.hatchAnts(10);

        if (panel != null) {
            panel.repaint();
        }
        if (onTickListener != null) {
            onTickListener.run();
        }
    }

    public void go() {
        if (world == null) {
            return;
        }

        world.incrementTicks();

        // Kópia zoznamu zabráni ConcurrentModificationException pri pridávaní/mazaní agentov počas kroku
        List<Agent> currentAgents = new ArrayList<>(world.getAgents());
        for (Agent a : currentAgents) {
            if (a.isAlive()) {
                a.step(world);
            }
        }

        // Odstránenie prázdnych hniezd (bez živých robotníc)
        for (Agent a : currentAgents) {
            if (a instanceof Nest nest && nest.isAlive() && nest.isEmpty()) {
                nest.setAlive(false);
            }
        }

        world.removeDeadAgents();

        // Difúzia a vyparovanie feromónov
        world.updatePatches(world.getEvaporationRate());

        // Občasný rast nového kvetu
        world.flowering(1, 0.05);

        checkWinner();

        if (panel != null) {
            panel.repaint();
        }
        if (onTickListener != null) {
            onTickListener.run();
        }
    }

    private void checkWinner() {
        if (winnerMessage != null || world.getTicks() < 10) {
            return;
        }
        boolean blueAlive = countNests(Team.BLUE) > 0 || countAnts(Team.BLUE) > 0;
        boolean redAlive = countNests(Team.RED) > 0 || countAnts(Team.RED) > 0;

        if (!blueAlive && !redAlive) {
            winnerMessage = "Remíza – obe kolónie vyhynuli!";
        } else if (!redAlive) {
            winnerMessage = "Vyhral Modrý tím!";
        } else if (!blueAlive) {
            winnerMessage = "Vyhral Červený tím!";
        }
    }

    public void start() {
        timer.start();
    }

    public void stop() {
        timer.stop();
    }

    public boolean isRunning() {
        return timer.isRunning();
    }

    public void toggleRunning() {
        if (timer.isRunning()) {
            timer.stop();
        } else {
            timer.start();
        }
    }

    public int countAnts(Team team) {
        int count = 0;
        for (Agent a : world.getAgents()) {
            if (a instanceof Ant && a.isAlive() && a.getTeam() == team) {
                count++;
            }
        }
        return count;
    }

    public int countNests(Team team) {
        int count = 0;
        for (Agent a : world.getAgents()) {
            if (a instanceof Nest && a.isAlive() && a.getTeam() == team) {
                count++;
            }
        }
        return count;
    }

    public double getTotalFood(Team team) {
        double sum = 0.0;
        for (Agent a : world.getAgents()) {
            if (a instanceof Nest nest && nest.isAlive() && nest.getTeam() == team) {
                sum += Math.max(0.0, nest.getFoodStore());
            }
        }
        return sum;
    }

    public int countFlowers() {
        int count = 0;
        for (Agent a : world.getAgents()) {
            if (a instanceof Flower && a.isAlive()) {
                count++;
            }
        }
        return count;
    }

    public World getWorld() {
        return world;
    }

    public SimulationPanel getPanel() {
        return panel;
    }

    public void setPanel(SimulationPanel panel) {
        this.panel = panel;
    }

    public String getWinnerMessage() {
        return winnerMessage;
    }

    public void setOnTickListener(Runnable onTickListener) {
        this.onTickListener = onTickListener;
    }
}

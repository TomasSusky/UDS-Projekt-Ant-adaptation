import java.util.ArrayList;
import java.util.List;

/**
 * Trieda zodpovedná za logiku a riadenie priebehu simulácie.
 * Udržuje aktuálny stav simulácie, spravuje časovanie krokov
 * a komunikuje s herným svetom (World) a mravcami.
 */
public class SimulationEngine {
    private World world;
    private SimulationPanel panel;

    public SimulationEngine(World world, SimulationPanel panel) {
        this.world = world;
        this.panel = panel;
    }

    public void setup() {
        List<Agent> agents = world.getAgents();
        agents.clear();

        Patch[][] patches = world.getPatches();
        int width = patches.length;
        int height = patches[0].length;

        // Vynulovanie feromónov na všetkých políčkach
        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                patches[x][y].setPheromone(0.0);
            }
        }

        // Hniezdo v strede sveta
        double nestX = width / 2.0;
        double nestY = height / 2.0;
        agents.add(new Nest(nestX, nestY, world));

        // Počiatočné mravce pri hniezde s náhodným smerom
        int initialAnts = 20;
        for (int i = 0; i < initialAnts; i++) {
            double heading = Math.random() * 2 * Math.PI;
            agents.add(new Ant(nestX, nestY, heading, world));
        }

        // Počiatočné kvety (100% pravdepodobnosť, napr. 10 kvetov)
        world.flowering(10, 1.0);

        if (panel != null) {
            panel.repaint();
        }
    }

    public void go() {
        // Kópia zoznamu zabráni ConcurrentModificationException pri pridávaní/mazaní agentov počas kroku
        List<Agent> currentAgents = new ArrayList<>(world.getAgents());
        for (Agent a : currentAgents) {
            a.step(world);
        }

        Patch[][] patches = world.getPatches();
        for (int x = 0; x < patches.length; x++) {
            for (int y = 0; y < patches[0].length; y++) {
                patches[x][y].diffuseAndEvaporate();
            }
        }

        // Občasné vyrastenie nového kvetu
        world.flowering(1, 0.02);

        if (panel != null) {
            panel.repaint();
        }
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
}
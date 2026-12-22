import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class World {
    private final int width;
    private final int height;
    private final Patch[][] patches;
    private final List<Agent> agents;
    private final Random random;

    public World(int width, int height) {
        this.width = width;
        this.height = height;
        this.patches = new Patch[width][height];
        this.agents = new ArrayList<>();
        this.random = new Random();

        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                this.patches[x][y] = new Patch();
            }
        }
    }

    /**
     * Vráti políčko na súradniciach (x, y), alebo null, ak sú súradnice mimo sveta.
     */
    public Patch getPatch(int x, int y) {
        if (x < 0 || x >= width || y < 0 || y >= height) {
            return null;
        }
        return patches[x][y];
    }

    /**
     * Vráti zoznam agentov, ktorí sa nachádzajú v danom polomere od bodu (x, y).
     * Poznámka: názov metódy presne kopíruje UML diagram (getAgentIsInRadius).
     */
    public List<Agent> getAgentIsInRadius(double x, double y, double radius) {
        List<Agent> result = new ArrayList<>();
        double radiusSquared = radius * radius;

        for (Agent agent : agents) {
            // Predpokladá sa, že abstraktná trieda Agent má metódy getX() a getY()
            double dx = agent.getX() - x;
            double dy = agent.getY() - y;
            if (dx * dx + dy * dy <= radiusSquared) {
                result.add(agent);
            }
        }
        return result;
    }

    /**
     * S pravdepodobnosťou prob pridá na náhodné pozície najviac count nových kvetov (Flower).
     */
    public void flowering(int count, double prob) {
        for (int i = 0; i < count; i++) {
            if (random.nextDouble() < prob) {
                double fx = random.nextDouble() * width;
                double fy = random.nextDouble() * height;
                // Prispôsobte konštruktor podľa vašej implementácie triedy Flower
                agents.add(new Flower(fx, fy));
            }
        }
    }

    // --- Pomocné metódy pre simuláciu ---

    public void addAgent(Agent agent) {
        agents.add(agent);
    }

    public List<Agent> getAgents() {
        return agents;
    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }

    /**
     * Vykoná difúziu feromónov do 8 okolitých susedov a následné odparenie pre všetky políčka.
     */
    public void updatePatches() {
        double diffusionRate = 0.25;

        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                Patch current = patches[x][y];
                double currentPheromone = current.getPheromone();
                if (currentPheromone <= 0) {
                    continue;
                }

                double share = (currentPheromone * diffusionRate) / 8.0;
                int neighbors = 0;

                for (int dx = -1; dx <= 1; dx++) {
                    for (int dy = -1; dy <= 1; dy++) {
                        if (dx == 0 && dy == 0) {
                            continue;
                        }
                        Patch neighbor = getPatch(x + dx, y + dy);
                        if (neighbor != null) {
                            neighbor.addToNextPheromone(share);
                            neighbors++;
                        }
                    }
                }
                current.setPheromone(currentPheromone - share * neighbors);
            }
        }

        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                patches[x][y].diffuseAndEvaporate();
            }
        }
    }
}

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class World {
    private final int width;
    private final int height;
    private final Patch[][] patches;
    private final List<Agent> agents;
    private final Random random;

    private long ticks = 0;

    // Globálne parametre simulácie (ovládané posuvníkmi v GUI)
    private double redAggression = 50.0;
    private double blueAggression = 50.0;
    private double redSize = 2.0;
    private double blueSize = 2.0;
    private double redStartEnergy = 1000.0;
    private double blueStartEnergy = 1000.0;
    private double evaporationRate = 2.0;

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

    public void clear() {
        agents.clear();
        ticks = 0;
        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                patches[x][y].reset();
            }
        }
    }

    public boolean isInside(double x, double y) {
        return x >= 0.0 && x <= width - 1.0 && y >= 0.0 && y <= height - 1.0;
    }

    public Patch getPatch(int x, int y) {
        if (x < 0 || x >= width || y < 0 || y >= height) {
            return null;
        }
        return patches[x][y];
    }

    public Patch[][] getPatches() {
        return patches;
    }

    public List<Agent> getAgentsInRadius(double x, double y, double radius) {
        List<Agent> result = new ArrayList<>();
        double radiusSquared = radius * radius;

        for (Agent agent : agents) {
            if (!agent.isAlive()) {
                continue;
            }
            double dx = agent.getX() - x;
            double dy = agent.getY() - y;
            if (dx * dx + dy * dy <= radiusSquared) {
                result.add(agent);
            }
        }
        return result;
    }

    public void flowering(int count, double prob) {
        for (int i = 0; i < count; i++) {
            if (random.nextDouble() < prob) {
                double fx = 2 + random.nextDouble() * Math.max(1, width - 5);
                double fy = 2 + random.nextDouble() * Math.max(1, height - 5);
                Flower flower = new Flower(fx, fy, 8, this);
                addAgent(flower);
                setFoodArea(fx, fy, true);
            }
        }
    }

    public void setFoodArea(double x, double y, boolean isFood) {
        int cx = (int) Math.round(x);
        int cy = (int) Math.round(y);
        for (int dx = -1; dx <= 1; dx++) {
            for (int dy = -1; dy <= 1; dy++) {
                Patch p = getPatch(cx + dx, cy + dy);
                if (p != null) {
                    p.setFood(isFood);
                }
            }
        }
    }

    public void setNestArea(double x, double y, boolean isNest) {
        int cx = (int) Math.round(x);
        int cy = (int) Math.round(y);
        for (int dx = -1; dx <= 1; dx++) {
            for (int dy = -1; dy <= 1; dy++) {
                Patch p = getPatch(cx + dx, cy + dy);
                if (p != null) {
                    p.setNest(isNest);
                }
            }
        }
    }

    public void rebuildFoodFlags() {
        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                patches[x][y].setFood(false);
            }
        }
        for (Agent a : agents) {
            if (a instanceof Flower && a.isAlive()) {
                setFoodArea(a.getX(), a.getY(), true);
            }
        }
    }

    public void rebuildNestFlags() {
        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                patches[x][y].setNest(false);
            }
        }
        for (Agent a : agents) {
            if (a instanceof Nest && a.isAlive()) {
                setNestArea(a.getX(), a.getY(), true);
            }
        }
    }

    public void addAgent(Agent agent) {
        if (agent == null) {
            return;
        }
        if (agent.getWorld() == null) {
            agent.setWorld(this);
        }
        agents.add(agent);
    }

    public void removeDeadAgents() {
        boolean flowerRemoved = false;
        boolean nestRemoved = false;

        for (int i = agents.size() - 1; i >= 0; i--) {
            Agent a = agents.get(i);
            if (!a.isAlive()) {
                if (a instanceof Flower) {
                    flowerRemoved = true;
                } else if (a instanceof Nest) {
                    nestRemoved = true;
                }
                agents.remove(i);
            }
        }

        if (flowerRemoved) {
            rebuildFoodFlags();
        }
        if (nestRemoved) {
            rebuildNestFlags();
        }
    }

    public void updatePatches() {
        updatePatches(this.evaporationRate);
    }

    public void updatePatches(double evaporationRate) {
        double diffusionRate = 0.20;

        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                Patch current = patches[x][y];
                double currentPheromone = current.getPheromone();
                if (currentPheromone <= 0.0) {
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
                patches[x][y].diffuseAndEvaporate(evaporationRate);
            }
        }
    }

    public double getBlueBuildCost() {
        return blueSize / 2.0 + (blueAggression / 15.0) + (blueStartEnergy / 1000.0);
    }

    public double getRedBuildCost() {
        return redSize / 2.0 + (redAggression / 15.0) + (redStartEnergy / 1000.0);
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

    public long getTicks() {
        return ticks;
    }

    public void incrementTicks() {
        this.ticks++;
    }

    public double getRedAggression() {
        return redAggression;
    }

    public void setRedAggression(double redAggression) {
        this.redAggression = redAggression;
    }

    public double getBlueAggression() {
        return blueAggression;
    }

    public void setBlueAggression(double blueAggression) {
        this.blueAggression = blueAggression;
    }

    public double getRedSize() {
        return redSize;
    }

    public void setRedSize(double redSize) {
        this.redSize = redSize;
    }

    public double getBlueSize() {
        return blueSize;
    }

    public void setBlueSize(double blueSize) {
        this.blueSize = blueSize;
    }

    public double getRedStartEnergy() {
        return redStartEnergy;
    }

    public void setRedStartEnergy(double redStartEnergy) {
        this.redStartEnergy = redStartEnergy;
    }

    public double getBlueStartEnergy() {
        return blueStartEnergy;
    }

    public void setBlueStartEnergy(double blueStartEnergy) {
        this.blueStartEnergy = blueStartEnergy;
    }

    public double getEvaporationRate() {
        return evaporationRate;
    }

    public void setEvaporationRate(double evaporationRate) {
        this.evaporationRate = evaporationRate;
    }
}

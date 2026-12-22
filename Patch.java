public class Patch {
    private double pheromone;
    private double nextPheromone;
    private boolean nest;
    private boolean food;

    public Patch() {
        reset();
    }

    public void reset() {
        this.pheromone = 0.0;
        this.nextPheromone = 0.0;
        this.nest = false;
        this.food = false;
    }

    public void diffuseAndEvaporate() {
        diffuseAndEvaporate(2.0);
    }

    public void diffuseAndEvaporate(double evaporationRate) {
        double clampedRate = Math.max(0.0, Math.min(100.0, evaporationRate));
        this.pheromone = (this.pheromone + this.nextPheromone) * (100.0 - clampedRate) / 100.0;
        this.nextPheromone = 0.0;
        if (this.pheromone < 1.0) {
            this.pheromone = 0.0;
        }
    }

    public double getPheromone() {
        return pheromone;
    }

    public double getChemical() {
        return pheromone;
    }

    public void setPheromone(double pheromone) {
        this.pheromone = Math.max(0.0, pheromone);
    }

    public void setChemical(double chemical) {
        setPheromone(chemical);
    }

    public void addChemical(double amount) {
        this.pheromone = Math.max(0.0, this.pheromone + amount);
    }

    public void addToNextPheromone(double amount) {
        this.nextPheromone += amount;
    }

    public boolean isNest() {
        return nest;
    }

    public void setNest(boolean nest) {
        this.nest = nest;
    }

    public boolean isFood() {
        return food;
    }

    public void setFood(boolean food) {
        this.food = food;
    }
}

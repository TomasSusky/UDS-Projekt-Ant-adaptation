public class Nest extends Agent {
    private double foodStore;
    private Nest mother;

    public Nest(double x, double y, World world) {
        this(x, y, Team.BLUE, 0.0, world);
    }

    public Nest(double x, double y, Team team) {
        this(x, y, team, 0.0, null);
    }

    public Nest(double x, double y, Team team, double initialFood, World world) {
        super(x, y, team, world);
        this.foodStore = initialFood;
        this.mother = this;
        if (world != null) {
            world.setNestArea(x, y, true);
        }
    }

    public void addFood(double amount) {
        if (amount > 0) {
            this.foodStore += amount;
        }
    }

    public void hatchAnts(int count) {
        if (world == null) {
            return;
        }
        double startEnergy = (team == Team.RED) ? world.getRedStartEnergy() : world.getBlueStartEnergy();
        double size = (team == Team.RED) ? world.getRedSize() : world.getBlueSize();
        double aggression = (team == Team.RED) ? world.getRedAggression() : world.getBlueAggression();

        for (int i = 0; i < count; i++) {
            Ant ant = new Ant(x, y, team, this, startEnergy, size, aggression, world);
            world.addAgent(ant);
        }
    }

    public void birth() {
        if (world == null || !alive) {
            return;
        }
        double cost = (team == Team.RED) ? world.getRedBuildCost() : world.getBlueBuildCost();
        if (foodStore <= cost) {
            return;
        }

        if (world.getTicks() > 1 && world.getTicks() % 100 == 1 && foodStore >= 50.0 + cost) {
            world.addAgent(new Male(x, y, team, world));
            world.addAgent(new Queen(x, y, team, 50.0, world));
            foodStore -= 50.0;
        } else {
            hatchAnts(1);
        }
        foodStore -= cost;
    }

    public boolean isEmpty() {
        return getAntCount() == 0;
    }

    public int getAntCount() {
        if (world == null) {
            return 0;
        }
        int count = 0;
        for (Agent a : world.getAgents()) {
            if (a instanceof Ant ant && ant.isAlive() && ant.getMother() == this) {
                count++;
            }
        }
        return count;
    }

    public double getFoodStore() {
        return foodStore;
    }

    public Nest getMother() {
        return mother;
    }

    @Override
    public void step(World world) {
        this.world = world;
        if (!alive || world == null) {
            return;
        }
        this.age++;
        this.foodStore -= 0.001;
        if (this.foodStore < -100.0) {
            this.alive = false;
            return;
        }
        birth();
    }
}

import java.util.List;

public class Queen extends Agent {
    private double foodStore;

    public Queen(double x, double y, Team team, double foodStore) {
        this(x, y, team, foodStore, null);
    }

    public Queen(double x, double y, Team team, double foodStore, World world) {
        super(x, y, team, world);
        this.foodStore = foodStore;
        this.age = 0;
    }

    @Override
    public void step(World world) {
        this.world = world;
        if (!alive || world == null) {
            return;
        }

        this.age++;
        if (this.age > 600) {
            this.alive = false;
            return;
        }

        wiggle();
        forward(1.0);

        if (!isNearNest(5.0)) {
            tryMate();
        }
    }

    public void tryMate() {
        if (!alive || world == null) {
            return;
        }

        List<Agent> nearby = world.getAgentsInRadius(x, y, 7.0);
        for (Agent a : nearby) {
            if (a instanceof Male mate && mate.isAlive() && mate.getTeam() != this.team) {
                Nest newNest = new Nest(this.x, this.y, mate.getTeam(), 0.0, world);
                world.addAgent(newNest);
                newNest.hatchAnts(4);

                mate.setAlive(false);
                this.alive = false;
                break;
            }
        }
    }

    private boolean isNearNest(double radius) {
        List<Agent> nearby = world.getAgentsInRadius(x, y, radius);
        for (Agent a : nearby) {
            if (a instanceof Nest && a.isAlive()) {
                return true;
            }
        }
        return false;
    }

    public double getFoodStore() {
        return foodStore;
    }
}

public class Male extends Agent {
    public Male(double x, double y, Team team) {
        this(x, y, team, null);
    }

    public Male(double x, double y, Team team, World world) {
        super(x, y, team, world);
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
    }
}

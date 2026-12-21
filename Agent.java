import java.util.Random;

/**
 * Abstraktná základná trieda pre všetkých agentov v simulácii.
 * Uchováva polohu, smer pohybu, príslušnosť k tímu a stav agenta,
 * pričom konkrétne správanie v kroku definujú potomkovia.
 */
public abstract class Agent {
    protected double x;
    protected double y;
    protected double heading;
    protected int age;
    protected Team team;
    protected World world;
    protected boolean alive = true;

    protected static final Random random = new Random();

    public Agent(double x, double y, Team team) {
        this(x, y, random.nextDouble() * 360.0, team, null);
    }

    public Agent(double x, double y, World world) {
        this(x, y, random.nextDouble() * 360.0, null, world);
    }

    public Agent(double x, double y, double heading, World world) {
        this(x, y, heading, null, world);
    }

    public Agent(double x, double y, Team team, World world) {
        this(x, y, random.nextDouble() * 360.0, team, world);
    }

    public Agent(double x, double y, double heading, Team team, World world) {
        this.x = x;
        this.y = y;
        this.heading = heading;
        this.team = team;
        this.world = world;
    }

    public abstract void step(World world);

    public void wiggle() {
        heading = (heading + (random.nextDouble() - 0.5) * 30.0 + 360.0) % 360.0;
    }

    public void forward(double distance) {
        double rad = Math.toRadians(heading);
        x += Math.cos(rad) * distance;
        y += Math.sin(rad) * distance;
    }

    public void face(Agent target) {
        if (target == null) {
            return;
        }
        double angle = Math.toDegrees(Math.atan2(target.y - this.y, target.x - this.x));
        this.heading = (angle + 360.0) % 360.0;
    }

    public double getX() {
        return x;
    }

    public void setX(double x) {
        this.x = x;
    }

    public double getY() {
        return y;
    }

    public void setY(double y) {
        this.y = y;
    }

    public double getHeading() {
        return heading;
    }

    public void setHeading(double heading) {
        this.heading = heading;
    }

    public Team getTeam() {
        return team;
    }

    public void setTeam(Team team) {
        this.team = team;
    }

    public World getWorld() {
        return world;
    }

    public boolean isAlive() {
        return alive;
    }

    public void setAlive(boolean alive) {
        this.alive = alive;
    }
}
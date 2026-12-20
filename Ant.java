import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public class Ant extends Agent {
    private double energy;
    private boolean hasFood;
    private boolean fighting;
    private Nest mother;
    private double size;
    private double aggression;
    private World world;

    public Ant(double x, double y, Team team, Nest mother,
               double startEnergy, double size, double aggression) {
        super(x, y, team);
        this.mother = mother;
        this.energy = startEnergy;
        this.size = size;
        this.aggression = aggression;
        this.hasFood = false;
        this.fighting = false;
        this.age = 0;
    }

    @Override
    public void step(World world) {
        this.world = world;
        if (!alive || world == null) {
            return;
        }

        if (!fighting) {
            checkForEnemies();
            if (!hasFood) {
                lookForFood();
            } else {
                returnToNest();
            }
            wiggle();
            forward(1.0);
        } else {
            fight();
        }
    }

    public void lookForFood() {
        if (world == null) {
            return;
        }

        Patch currentPatch = world.getPatch((int) Math.round(x), (int) Math.round(y));
        if (currentPatch == null) {
            return;
        }

        if (currentPatch.isFood()) {
            energy += 1000.0;
            heading = (heading + 180.0) % 360.0;
            pickupFoodHere();
        }

        if (currentPatch.getChemical() >= 0.05) {
            uphillChemical();
        }
    }

    public void returnToNest() {
        if (world == null) {
            return;
        }

        Patch currentPatch = world.getPatch((int) Math.round(x), (int) Math.round(y));
        if (currentPatch == null) {
            return;
        }

        if (currentPatch.isNest()) {
            List<Agent> nearby = world.getAgentsInRadius(x, y, 2.0);
            for (Agent a : nearby) {
                if (a instanceof Nest nest && nest.isAlive()) {
                    nest.addFood(1.0);
                    hasFood = false;
                    heading = (heading + 180.0) % 360.0;
                    break;
                }
            }
        } else {
            currentPatch.addChemical(60.0);
            if (mother != null && mother.isAlive()) {
                face(mother);
            }
        }
    }

    public void fight() {
        if (world == null) {
            return;
        }

        ThreadLocalRandom rand = ThreadLocalRandom.current();
        Ant enemy = findEnemyInRadius(1.0);

        if (enemy != null) {
            enemy.face(this);
            Patch enemyPatch = world.getPatch((int) Math.round(enemy.x), (int) Math.round(enemy.y));
            if (enemyPatch != null) {
                enemyPatch.addChemical(60.0);
            }

            if (rand.nextDouble() * 100.0 < aggression) {
                if (rand.nextBoolean()) {
                    enemy.forward(-3.0);
                    enemy.heading = (enemy.heading + 90.0) % 360.0;
                    enemy.fighting = false;
                    if (rand.nextDouble() * enemy.size < rand.nextDouble() * this.size) {
                        enemy.alive = false;
                    }
                } else {
                    enemy.fighting = false;
                }
            }
        }

        wiggle();
        forward(1.0);

        Patch currentPatch = world.getPatch((int) Math.round(x), (int) Math.round(y));
        if (currentPatch != null) {
            currentPatch.addChemical(15.0);
        }

        Ant remainingEnemy = findEnemyInRadius(1.0);
        if (remainingEnemy != null) {
            face(remainingEnemy);
        } else {
            fighting = false;
        }

        if (rand.nextInt(100) < 1) {
            fighting = false;
        }
    }

    private void pickupFoodHere() {
        if (hasFood) {
            return;
        }

        List<Agent> nearby = world.getAgentsInRadius(x, y, 2.0);
        for (Agent a : nearby) {
            if (a instanceof Flower flower && flower.isAlive()) {
                flower.harvest();
                hasFood = true;
                break;
            }
        }
    }

    private void checkForEnemies() {
        fighting = (findEnemyInRadius(1.0) != null);
    }

    private Ant findEnemyInRadius(double radius) {
        List<Agent> nearby = world.getAgentsInRadius(x, y, radius);
        for (Agent a : nearby) {
            if (a instanceof Ant other && other != this && other.isAlive() && other.team != this.team) {
                return other;
            }
        }
        return null;
    }

    private void uphillChemical() {
        double ahead = scentAtAngle(0.0);
        double right = scentAtAngle(45.0);
        double left = scentAtAngle(-45.0);

        if (right > ahead || left > ahead) {
            heading = (heading + (right > left ? 45.0 : -45.0) + 360.0) % 360.0;
        }
    }

    private double scentAtAngle(double angleOffset) {
        double rad = Math.toRadians(heading + angleOffset);
        int px = (int) Math.round(x + Math.cos(rad));
        int py = (int) Math.round(y + Math.sin(rad));
        Patch p = world.getPatch(px, py);
        return (p != null) ? p.getChemical() : 0.0;
    }

    public boolean hasFood() {
        return hasFood;
    }

    public boolean isFighting() {
        return fighting;
    }

    public Nest getMother() {
        return mother;
    }

    public double getEnergy() {
        return energy;
    }

    public void updateEnergy(double drain) {
        energy -= drain;
        if (energy - age <= 0) {
            alive = false;
        }
    }
}
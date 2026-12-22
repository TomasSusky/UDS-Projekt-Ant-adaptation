public class Flower extends Agent {
    private int foodAmount;
    private final int maxFoodAmount;

    public Flower() {
        this(0.0, 0.0, 8, null);
    }

    public Flower(int foodAmount) {
        this(0.0, 0.0, foodAmount, null);
    }

    public Flower(double x, double y) {
        this(x, y, 8, null);
    }

    public Flower(double x, double y, int foodAmount, World world) {
        super(x, y, Team.NONE, world);
        this.foodAmount = Math.max(0, foodAmount);
        this.maxFoodAmount = Math.max(1, this.foodAmount);
        this.alive = this.foodAmount > 0;
    }

    public void harvest() {
        if (this.foodAmount > 0) {
            this.foodAmount--;
        }
        if (this.foodAmount <= 0) {
            this.foodAmount = 0;
            this.alive = false;
            if (world != null) {
                world.rebuildFoodFlags();
            }
        }
    }

    public boolean isDepleted() {
        return this.foodAmount <= 0;
    }

    public int getFoodAmount() {
        return this.foodAmount;
    }

    public int getMaxFoodAmount() {
        return this.maxFoodAmount;
    }

    @Override
    public void step(World world) {
        this.world = world;
        if (this.foodAmount <= 0) {
            this.foodAmount = 0;
            this.alive = false;
        }
    }
}

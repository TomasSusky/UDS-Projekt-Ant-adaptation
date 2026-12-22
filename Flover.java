public class Flower extends Agent {
    private int foodAmount;

    public Flower() {
        this(10);
    }

    public Flower(int foodAmount) {
        this.foodAmount = Math.max(0, foodAmount);
    }

    public void harvest() {
        if (this.foodAmount > 0) {
            this.foodAmount--;
        }
    }

    public boolean isDepleted() {
        return this.foodAmount <= 0;
    }

    public int getFoodAmount() {
        return this.foodAmount;
    }

    @Override
    public void step(World world) {
        if (this.foodAmount < 0) {
            this.foodAmount = 0;
        }
    }
}
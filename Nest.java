public class Nest extends Agent {
    private int antCount;
    private int foodStorage;

    public Nest() {
        this(5, 10);
    }

    public Nest(int antCount, int foodStorage) {
        this.antCount = Math.max(0, antCount);
        this.foodStorage = Math.max(0, foodStorage);
    }

    public void addFood(int amount) {
        if (amount > 0) {
            this.foodStorage += amount;
        }
    }

    public void birth() {
        if (this.foodStorage > 0) {
            this.foodStorage--;
            this.antCount++;
        }
    }

    public boolean isEmpty() {
        return this.antCount == 0;
    }

    public int getAntCount() {
        return this.antCount;
    }

    public int getFoodStorage() {
        return this.foodStorage;
    }

    @Override
    public void step(World world) {
        if (this.foodStorage > 0) {
            this.birth();
        }
    }
}
/**
 * Reprezentuje mravenisko (hniezdo) v simulácii.
 */
public class Nest extends Agent {
    private int antCount;
    private int foodStorage;

    /**
     * Vytvorí nové mravenisko s predvolenými hodnotami (5 mravcov, 10 potravy).
     */
    public Nest() {
        this(5, 10);
    }

    /**
     * Vytvorí nové mravenisko so zadaným počtom mravcov a zásobou potravy.
     *
     * @param antCount    počiatočný počet mravcov
     * @param foodStorage počiatočné množstvo potravy v zásobe
     */
    public Nest(int antCount, int foodStorage) {
        this.antCount = Math.max(0, antCount);
        this.foodStorage = Math.max(0, foodStorage);
    }

    /**
     * Pridá potravu do zásoby mraveniska.
     *
     * @param amount množstvo pridanej potravy
     */
    public void addFood(int amount) {
        if (amount > 0) {
            this.foodStorage += amount;
        }
    }

    /**
     * Ak je v mravenisku dostatok potravy (aspoň 1), spotrebuje ju a vytvorí nového mravca.
     */
    public void birth() {
        if (this.foodStorage > 0) {
            this.foodStorage--;
            this.antCount++;
        }
    }

    /**
     * Zistí, či je mravenisko prázdne (nemá žiadnych mravcov).
     *
     * @return true, ak je počet mravcov 0
     */
    public boolean isEmpty() {
        return this.antCount == 0;
    }

    /**
     * Vráti aktuálny počet mravcov v mravenisku.
     *
     * @return počet mravcov
     */
    public int getAntCount() {
        return this.antCount;
    }

    /**
     * Vráti aktuálnu zásobu potravy v mravenisku.
     *
     * @return množstvo potravy
     */
    public int getFoodStorage() {
        return this.foodStorage;
    }

    /**
     * Vykoná jeden krok simulácie pre mravenisko.
     * Ak je v zásobe potrava, narodí sa nový mravec.
     *
     * @param world referencia na svet simulácie
     */
    @Override
    public void step(World world) {
        if (this.foodStorage > 0) {
            this.birth();
        }
    }
}
/**
 * Reprezentuje kvet ako zdroj potravy v simulácii.
 */
public class Flower extends Agent {
    private int foodAmount;

    /**
     * Vytvorí nový kvet s predvoleným množstvom potravy (10).
     */
    public Flower() {
        this(10);
    }

    /**
     * Vytvorí nový kvet so zadaným množstvom potravy.
     *
     * @param foodAmount počiatočné množstvo potravy (ak je záporné, nastaví sa 0)
     */
    public Flower(int foodAmount) {
        this.foodAmount = Math.max(0, foodAmount);
    }

    /**
     * Odoberie jednu jednotku potravy z kvetu, ak ešte obsahuje potravu.
     */
    public void harvest() {
        if (this.foodAmount > 0) {
            this.foodAmount--;
        }
    }

    /**
     * Zistí, či je kvet už prázdny (bez potravy).
     *
     * @return true, ak v kvete nezostala žiadna potrava
     */
    public boolean isDepleted() {
        return this.foodAmount <= 0;
    }

    /**
     * Vráti aktuálne množstvo potravy v kvete.
     *
     * @return množstvo potravy
     */
    public int getFoodAmount() {
        return this.foodAmount;
    }

    /**
     * Vykoná jeden krok simulácie pre kvet.
     *
     * @param world referencia na svet simulácie
     */
    @Override
    public void step(World world) {
        if (this.foodAmount < 0) {
            this.foodAmount = 0;
        }
    }
}
package Help;

import java.util.*;
import itumulator.world.Location;

/**
 * The WolfPack class represents a pack of wolves in the simulation.
 * It contains a list of Wolf objects and provides methods to manage the pack.
 * It implements the Entity interface.
 */
public class WolfPack implements Entity {
    Wolf wolf;
    protected int amount;
    protected ArrayList<Wolf> wolves;
    protected int energy = 40;
    protected int max_age = 50;
    protected int max_steps_without_food = 60;
    Random random = new Random();
    protected int pack_id;
    protected WolfDen den;

    /**
     * Constructs a WolfPack with the specified number of wolves.
     * Each wolf is created and added to the pack.
     * @param amount The number of wolves in the pack.
     */
    public WolfPack(int amount) {
        this.amount = amount;
        this.pack_id = random.nextInt(500000);
        this.wolves = new ArrayList<Wolf>();
        for(int i = 0; i < amount; i++) {
            createWolf();
        }
    }

    /**
     * Gets the list of wolves in the pack.
     * @return List of Wolf objects in the pack.
     */
    public List<Wolf> getWolfPack() {
        return wolves;
    }

    /**
     * Gets the alpha wolf of the pack, which is the first wolf in the list.
     * @return The alpha Wolf object of the pack.
     */
    public Wolf getAlphaWolfFromPack() {
        return wolves.get(0);
    }

    /**
     * Feeds the entire pack of wolves with the specified amount of food energy.
     * Each wolf in the pack receives the same amount of energy.
     * @param food_energy The amount of energy to feed each wolf in the pack.
     */
    public void feedPack(int food_energy) {
        for (Wolf w : wolves) {
            w.energy += food_energy;
        }
    }

    /**
     * Creates a new Wolf object and adds it to the pack.
     * The new wolf is initialized with the pack's energy, maximum age, and maximum steps without food.
     * @return The newly created Wolf object.
     */
    public Wolf createWolf() {
        Wolf wolfie = new Wolf(energy, max_age, max_steps_without_food, this);
        wolves.add(wolfie); 
        return wolfie;
    }

    /**
     * Gets the WolfDen associated with the wolf pack.
     * @return The WolfDen object associated with the pack.
     */
    public WolfDen getDen() { 
        return den; 
    }

    /**
     * Sets the WolfDen for the wolf pack.
     * @param den The WolfDen object to associate with the pack.
     */
    public void setDen(WolfDen den) { 
        this.den = den; 
    }

    /**
     * Returns the non-blocking status of the wolf pack, indicating whether it can be interacted with in the simulation.
     * @return false, indicating that the wolf pack is blocking.
     * @see Entity#getNonBlockingStatus()
     */
    @Override 
    public boolean getNonBlockingStatus() {
        return false;
    }
}
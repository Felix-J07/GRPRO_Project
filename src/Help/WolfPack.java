package Help;

import java.util.*;
import itumulator.world.Location;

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

    public WolfPack(int amount) {
        this.amount = amount;
        this.pack_id = random.nextInt(500000);
        this.wolves = new ArrayList<Wolf>();
        for(int i = 0; i < amount; i++) {
            createWolf();
        }
    }

    public List<Wolf> getWolfPack() {
        return wolves;
    }

    public Wolf getAlphaWolfFromPack() {
        return wolves.get(0);
    }

    @Override 
    public boolean getNonBlockingStatus() {
        return false;
    }

    public void feedPack(int food_energy) {
        for (Wolf w : wolves) {
            w.energy += food_energy;
        }
    }

    public Wolf createWolf() {
        Wolf wolfie = new Wolf(energy, max_age, max_steps_without_food, this);
        wolves.add(wolfie); 
        return wolfie;
    }

    public WolfDen getDen() { 
        return den; 
    }
    public void setDen(WolfDen den) { 
        this.den = den; 
    }
}
package Help;
import java.util.*;
import java.awt.Color;

import itumulator.executable.DisplayInformation;
import itumulator.executable.DynamicDisplayInformationProvider;
import itumulator.simulator.Actor;
import itumulator.world.World;
import itumulator.world.Location;

public class Fungus implements Actor, DynamicDisplayInformationProvider, Entity {
private int spore_radius = 2;
private int infect_chance = 30;
private int life_left;
private Random random = new Random();
    

    public void release(World world, Location location, int carcassSize) {
        life_left = carcassSize / 5;
        world.setTile(location, this);
    }

    @Override 
    public void act(World world) {
        if(!world.contains(this)) return;
        Location here = world.getLocation(this);
        boolean carcassNearby = false;
        for(Location tile : world.getSurroundingTiles(here, spore_radius)) {
            Object object = world.getTile(tile);
            if(object instanceof Carcass) {
                carcassNearby = true;
                Carcass carcass = (Carcass) object;
                if(!carcass.hasFungus() && random.nextInt(100) < infect_chance) {
                    carcass.infect();
                }
            }
        }
        if (!carcassNearby) {
            life_left--;
            if(life_left < 1) world.delete(this);
        }
    }


    @Override 
    public DisplayInformation getInformation() {
        String key = life_left > 10 ? "fungi" : "fungi-small";
        return new DisplayInformation(Color.ORANGE, key);
    }

    @Override 
    public boolean getNonBlockingStatus() { return false;}
}

package Help;
import java.util.*;
import java.awt.Color;

import itumulator.executable.DisplayInformation;
import itumulator.executable.DynamicDisplayInformationProvider;
import itumulator.simulator.Actor;
import itumulator.world.World;
import itumulator.world.Location;

/**
 * Fungus class that represents a fungus entity in the world.
 * It can infect carcasses and has a limited lifespan.
 */
public class Fungus implements Actor, DynamicDisplayInformationProvider, Entity {
    private int spore_radius = 2;
    private int infect_chance = 30;
    private int life_left;
    private Random random = new Random();

    /**
     * The act method defines the behavior of the fungus in the world.
     * It checks for nearby carcasses to infect and decreases its lifespan if no carcasses are nearby.
     *
     * @param world The world in which the fungus exists.
     */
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

    /**
     * Releases the fungus into the world at a specific location from a given carcass size.
     * The life left of the fungus is determined by the carcass size.
     *
     * @param world The world in which to release the fungus.
     * @param location The location where the fungus will be placed.
     * @param carcassSize The size of the carcass that determines the lifespan of the fungus.
     */
    public void release(World world, Location location, int carcassSize) {
        life_left = (int) Math.ceil(carcassSize / 5.0);
        world.setTile(location, this);
    }

    /**
     * Provides display information for the fungus, including its color and display key.
     * Small fungi are displayed with a different key than larger fungi.
     * @return DisplayInformation object containing the color and key for the fungus.
     */
    @Override 
    public DisplayInformation getInformation() {
        String key = life_left > 10 ? "fungi" : "fungi-small";
        return new DisplayInformation(Color.ORANGE, key);
    }

    /**
     * Returns the non-blocking status of the entity.
     * This method is used to determine if the entity is non-blocking.
     * @return false, as fungus is a blocking entity in the simulation.
     * @see Entity#getNonBlockingStatus()
     */
    @Override 
    public boolean getNonBlockingStatus() { 
        return false;
    }
}

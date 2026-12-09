package Help;

import java.awt.Color;

import itumulator.executable.DisplayInformation;
import itumulator.executable.DynamicDisplayInformationProvider;
import itumulator.simulator.Actor;
import itumulator.world.World;
import java.util.*;
import itumulator.world.Location;

/**
 * The Carcass class represents a carcass in the simulation.
 * It contains information about the amount of meat left and how long it will last before decomposing.
 * It implements the Actor, DynamicDisplayInformationProvider, and Entity interfaces.
 */
public class Carcass implements Actor, DynamicDisplayInformationProvider, Entity {
    public static final int DEFAULT_MEAT = 50;
    private Fungus fungus;
    private Random random = new Random();
    private int meat;        // hvor meget kød der er tilbage
    private int stepsLeft;   // hvor mange steps før ådslet er rådnet helt væk
    private int size; // hvor meget kød der OPRINDELIGT var

    /**
     * Initializes a new Carcass object with the specified amount of meat.
     * The carcass will last for twice the total day duration (40 steps) before decomposing.
     * @param meat The initial amount of meat in the carcass.
     */
    public Carcass(int meat) {
        this.meat = meat;
        this.stepsLeft = 2 * World.getTotalDayDuration();
        this.size = meat;
    }

    /**
     * Initializes a new Carcass object with the specified amount of meat and fungus presence.
     * The carcass will last for twice the total day duration (40 steps) before decomposing.
     * @param meat The initial amount of meat in the carcass.
     * @param hasFungus A boolean indicating whether the carcass has fungus or not.
     */
    public Carcass(int meat, boolean hasFungus) {
        this(meat);
        if (hasFungus) this.fungus = new Fungus();
    }

    /**
     * The act method is called on each simulation step.
     * It decreases the number of steps left before the carcass decomposes.
     * If the carcass is no longer in the world, it returns immediately.
     * If the steps left are less than or equal to 0, it deletes the carcass.
     * @param world The world in which the carcass exists.
     */
    @Override
    public void act(World world) {
        // Ådslet kan allerede være spist op i dette step
        if (!world.contains(this)) return;

        if(fungus == null && random.nextInt(100) < 2) fungus = new Fungus();
        stepsLeft -= (fungus != null) ? 2:1; // If includes fungi, it rots faster
        if (stepsLeft <= 0) {
            dissapear(world); // Rotted away
        }
    }

    /**
     * The eat method allows an animal to eat from the carcass.
     * It reduces the amount of meat in the carcass by the specified bite size.
     * If the carcass is completely eaten, it is deleted from the world.
     * @param world The world in which the carcass exists.
     * @param bite The amount of meat the animal wants to eat.
     * @return The actual amount of meat eaten by the animal.
     */
    public int eat(World world, int bite) {
        int eaten = Math.min(bite, meat);
        meat -= eaten;

        if (meat <= 0) {
            dissapear(world);
        }
        return eaten;
    }

    /**
     * The dissapear method removes the carcass from the world.
     * If the carcass has fungus, it releases the fungus into the world at the carcass's location.
     * @param world The world in which the carcass exists.
     */
    public void dissapear(World world) {
        Location location = world.getLocation(this);
        world.delete(this);
        if(fungus != null) fungus.release(world, location, size);
    }

    /**
     * Checks if the carcass has fungus.
     * @return true if the carcass has fungus, false otherwise.
     */
    public boolean hasFungus() {
        return fungus != null;
    }

    /**
     * Infects the carcass with fungus if it is not already infected.
     */
    public void infect() {
        if(fungus == null) fungus = new Fungus();
    }

    /**
     * Gets the amount of meat (energy) left in the carcass.
     * @return The amount of meat left in the carcass.
     */
    public int getCarcassEnergy() {
        return meat;
    }

    /**
     * Returns the non-blocking status of the carcass.
     * This method is used to determine if the carcass is non-blocking.
     * @return false, as carcasses are blocking entities in the simulation.
     * @see Entity#getNonBlockingStatus()
     */
    @Override
    public boolean getNonBlockingStatus() {
        return false;
    }

    /**
     * Returns the display information for the carcass.
     * The image key changes based on the amount of meat left.
     * @return A DisplayInformation object containing the color and image key of the carcass.
     */
    @Override
    public DisplayInformation getInformation() {
        String image_key;
        if (meat >= 50) {
            image_key = "carcass";
        } else {
            image_key = "carcass-small";
        }
        return new DisplayInformation(Color.DARK_GRAY, image_key);
    }
}
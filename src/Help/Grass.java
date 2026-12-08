package Help;
import itumulator.world.World;
import itumulator.simulator.Actor;
import itumulator.world.Location;
import java.util.*;
import itumulator.world.NonBlocking;

/**
 * The Grass class represents a grass entity in the simulation.
 * It implements the NonBlocking, Actor, and Entity interfaces.
 */
public class Grass implements NonBlocking, Actor, Entity {
    /**
     * The act method defines the behavior of the grass entity in the simulation.
     * It randomly decides whether to spread or remove itself based on the time of day.
     * @param world The world in which the grass exists.
     */
    @Override 
    public void act(World world) {
        Random random = new Random();
        if(random.nextInt(50) > 45 && world.isDay()) {
            spread(world);
        } else if(random.nextInt(50) > 46 && world.isNight()) { // Two different Randoms. There is hereby a slightly higher chance to spread than to delete. Grass spreads during the day and dies at night.
            removeGrass(world);
        }
    } 

    /**
     * Spreads the grass to a random empty surrounding non-blocking location in the world.
     * If a suitable location is found, a new Grass object is created and placed there.
     * @param world The world in which the grass exists.
     * @return The newly created Grass object if spreading was successful, null otherwise.
     */
    public Grass spread(World world) {
        Location empty_tile = Helpers.getRandomEmptySurroundingNonBlockingLocation(world, world.getLocation(this));
        if (empty_tile != null) {
            Grass grass_new = new Grass();
            world.setTile(empty_tile, grass_new);
            return grass_new;
        }
        return null;
    }

    /**
     * Removes the grass entity from the world.
     * This method is called when the grass decides to die or be removed from the simulation.
     * @param world The world in which the grass exists.
     */
    public void removeGrass(World world) {
        world.delete(this);
    }
        
    /**
     * Returns the non-blocking status of the entity.
     * This method is used to determine if the entity is non-blocking, 
     * @return true as grass implements the NonBlocking interface.
     * @see itumulator.simulator.Actor#getNonBlockingStatus()
     */
    @Override
    public boolean getNonBlockingStatus() {
        return true;
    }
 }


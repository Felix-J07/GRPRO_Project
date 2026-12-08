package Help;

import java.awt.Color;
import java.util.*;
import itumulator.world.*;
import itumulator.executable.DisplayInformation;
import itumulator.executable.DynamicDisplayInformationProvider;

/**
 * The WolfDen class represents a den for wolves in the simulation.
 * It implements the NonBlocking interface.
 */
public class WolfDen implements NonBlocking {
    private final WolfPack pack;
    private final Location location;
    private final List<Wolf> inside = new ArrayList<>();
    private boolean bredTonight = false;

    /**
     * Initializes a new WolfDen object with the given pack and location.
     * @param pack The WolfPack associated with this den.
     * @param location The location of the den in the world.
     */
    public WolfDen(WolfPack pack, Location location) {
        this.pack = pack;
        this.location = location;
    }

    /**
     * Allows a wolf to enter the den, removing it from the world and adding it to the inside list.
     * If the den is empty, it resets the bredTonight flag to false.
     * @param world The world in which the wolf exists.
     * @param wolf The wolf that is entering the den.
     */
    public void enter(World world, Wolf wolf) {
        if(inside.isEmpty()) bredTonight = false; // Reset breeding status with the first wolf entering the den at night
        inside.add(wolf);
        world.remove(wolf);
    }

    /**
     * Allows a wolf to leave the den, placing it in a random empty surrounding tile in the world.
     * If no empty surrounding tile is available, it attempts to find an empty tile within a wider radius.
     * @param world The world in which the wolf will be placed.
     * @param wolf The wolf that is leaving the den.
     */
    public void leave(World world, Wolf wolf) {
        Location exit = Helpers.getRandomEmptySurroundingTile(world, location);   

        if (exit == null) {                                                         
            List<Location> wider = new ArrayList<>(world.getEmptySurroundingTiles(location, 2));
            if (wider.isEmpty()) return;                                           
            exit = wider.get(new Random().nextInt(wider.size()));               
        }

        world.setTile(exit, wolf);
        inside.remove(wolf);
    }
    
    /**
     * Breeds two wolves inside the den, creating two new pups and adding them to the world.
     * This method can only be called if there are at least two wolves inside the den and they haven't bred tonight.
     * @param world The world in which the new pups will be added.
     */
    public void boomBoomPow(World world) {
        if(inside.size() < 2 || bredTonight) return;
        bredTonight = true;
        for(int i = 0; i < 2; i++) {
            Wolf pup = pack.createWolf();
            world.add(pup);
            inside.add(pup);
        }
    }

    /**
     * Gets the location of the WolfDen in the world.
     * @return The Location object representing the den's position in the world.
     */
    public Location getLocation() {
        return location;
    }
    
    /**
     * Removes a wolf from the inside list of the den.
     * @param wolf The wolf to be removed from the den.
     */
    public void removeWolf(Wolf wolf) {
        inside.remove(wolf);   
    }

    /**
     * Gets the list of wolves currently inside the den.
     * @return List of Wolf objects inside the den.
     */
    public List<Wolf> getWolvesInside() {
        return inside;
    }
}
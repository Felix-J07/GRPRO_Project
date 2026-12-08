package Help;

import itumulator.world.World;

import java.awt.Color;
import java.util.*;

import itumulator.executable.DisplayInformation;
import itumulator.world.Location;

/**
 * The Rabbit class represents a rabbit entity in the simulation world.
 * It extends the Animal class and implements specific behaviors for rabbits, including movement, eating, reproduction, and interaction with burrows.
 */
public class Rabbit extends Animal {
    private final int chance_of_reproduction = 20;
    private Burrow burrow;
    private Queue<Location> queue;
    private boolean movedDuringNight;
    private boolean sleeping;

    private boolean isNight;

    /**
     * Constructs a new Rabbit object with default parameters.
     * Initializes the rabbit's energy, age, and other attributes.
     */
    public Rabbit() {
        super(100, 5*itumulator.world.World.getTotalDayDuration(), itumulator.world.World.getTotalDayDuration(), 30);
        this.movedDuringNight = false;
        this.queue = new LinkedList<>();
        this.sleeping = false;
    }

    /**
     * Constructs a new Rabbit object with a specified burrow.
     * Initializes the rabbit's energy, age, and other attributes, and associates it with the given burrow.
     * @param burrow The burrow associated with this rabbit.
     */
    public Rabbit(Burrow burrow) {
        this();
        this.burrow = burrow;
    }

    /**
     * The act method defines the behavior of the rabbit in the simulation world.
     * It handles movement, eating, reproduction, and interaction with burrows based on the time of day and the rabbit's state.
     * @param world The simulation world in which the rabbit exists.
     */
    @Override 
    public void act(World world) {
        isNight = world.isNight();

        // If the rabbit has a queue of locations to move to, it will move to the next location in the queue.
        Location next_queue_item = queue.poll();
        if (next_queue_item != null) {
            world.move(this, next_queue_item);
            act(world);
            return;
        }

        if (world.isNight()) {
            if (!sleeping) {
                if (burrow == null) {
                    findNewBurrow(world);
                    act(world);
                    return;
                } else if (world.getLocation(this).equals(world.getLocation(burrow))) {
                    // Removing rabbit from world to burrow
                    world.remove(this);
                } else {
                    if (!movedDuringNight) {
                        moveToBurrow(world);
                        act(world);
                        return;
                    }
                }
                sleeping = true;
            }
        } else { // It is day
            sleeping = false;
            movedDuringNight = false;

            // If the rabbit is not on the map (e.g., in a burrow), it will try to move to an empty tile on the map.
            if (!world.isOnTile(this)) {
                if (!moveFromBurrowToWorldTiles(world)) return;
                act(world);
                return;
            }

            if (energy <= getting_hungry) { // If the rabbit is hungry, it will try to eat grass if available.
                if (eatObject(world, Grass.class)) energy += 20;
            } else { // If the rabbit is not hungry, it will try to reproduce if conditions are met, or move to a random empty tile.
                Location current = world.getLocation(this);
                Location nearby_rabbit = Helpers.getRandomNearbyOfType(world, current, Rabbit.class, false, false);
                Location empty_tile = Helpers.getRandomEmptySurroundingTile(world, current);

                if (nearby_rabbit != null && empty_tile != null && energy > getting_hungry && random.nextInt(100) < chance_of_reproduction) {
                    rabbitReproduce(world, empty_tile);
                } else {
                    moveToLocation(world, empty_tile);
                }
            }
        }

        animalAging(world);
    }

    /**
     * Determines the maximum number of moves the rabbit can make in a single step based on its age.
     * @return The maximum number of moves per step.
     */
    private int getMaxMovesPerStep() {
        if (age > max_age*0.1) return 3;
        return 2;
    }

    /**
     * Finds a new burrow for the rabbit. If no burrow is nearby, it creates a new one at the rabbit's current location.
     * @param world The simulation world in which the rabbit exists.
     */
    private void findNewBurrow(World world) {
        Location current = world.getLocation(this);
        Location new_burrow_location = world.getNonBlocking(current) instanceof Burrow ? current : Helpers.getRandomNearbyOfType(world, world.getLocation(this), Burrow.class, true, true);

        // If no burrow is in vicinity
        if (new_burrow_location == null) {
            // Removes grass
            Object non_blocking_object = world.getNonBlocking(current);
            if (non_blocking_object != null) world.delete(world.getNonBlocking(current));
            burrow = new Burrow();
            world.setTile(current, burrow);
        } else {
            burrow = (Burrow) world.getNonBlocking(new_burrow_location);
            world.move(this, new_burrow_location);
        }
    }

    /**
     * Moves the rabbit to its associated burrow, calculating a route to the burrow's location.
     * @param world The simulation world in which the rabbit exists.
     */
    private void moveToBurrow(World world) {
        queue = Helpers.getRoute(world, world.getLocation(this), world.getLocation(burrow), getMaxMovesPerStep());
        movedDuringNight = true;
    }

    /**
     * Moves the rabbit from its burrow to an empty tile in the world.
     * If the burrow's location is empty, the rabbit is placed there; otherwise, it looks for a surrounding empty tile or a random empty tile in the world.
     * @param world The simulation world in which the rabbit exists.
     * @return true if the rabbit was successfully moved to an empty tile, false if no empty tile was available.
     */
    private boolean moveFromBurrowToWorldTiles(World world) {
        Location burrow_location = world.getLocation(burrow);
        if (world.isTileEmpty(burrow_location)) {
            world.setTile(world.getLocation(burrow), this);
        } else {
            Location surrounding_location = Helpers.getRandomEmptySurroundingTile(world, world.getLocation(burrow));
            if (surrounding_location == null) {
                Location empty_tile = Helpers.getRandomEmptyTile(world, false);
                if (empty_tile == null) return false;
                world.setTile(empty_tile, this);
            }
            else world.setTile(surrounding_location, this);
        }
        return true;
    }

    /**
     * Reproduces a new rabbit at the specified empty tile location in the world.
     * @param world The simulation world in which the rabbit exists.
     * @param empty_tile The location where the new rabbit will be placed.
     */
    private void rabbitReproduce(World world, Location empty_tile) {
        world.setTile(empty_tile, new Rabbit(burrow));
    }

    /**
     * Provides display information for the rabbit, including its color and image representation based on whether it is night or day.
     * The rabbit's appearance changes based on the time of day.
     * @return DisplayInformation containing the color and image key for the rabbit.
     * @see itumulator.executable.DynamicDisplayInformationProvider#getInformation()
     */
    @Override 
    public DisplayInformation getInformation() {
        String image_key;
        if (isNight) {
            image_key = "rabbit-small-sleeping";
        } else {
            image_key = "rabbit-small";
        }
        return new DisplayInformation(Color.GRAY, image_key);
    }
}
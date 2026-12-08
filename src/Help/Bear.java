package Help;

import java.awt.Color;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import itumulator.executable.DisplayInformation;
import itumulator.world.Location;
import itumulator.world.World;

/**
 * The bear class is a subclass of the animal class that contains and makes the stuffing 
 * for a basic bear's information and functionality.
 */
public class Bear extends Animal {
    private boolean isNight;
    private Location center;
    private final int reproduction_chance = 5;
    private boolean tired;
    private final int energy_from_other_animal = 100;
    private final int bite_size = 50;

    /**
     * Initializes a new bear object with the given parameters.
     * @param center The center location of the bear's territory.
     */
    public Bear(Location center) {
        super(200, 10*itumulator.world.World.getTotalDayDuration(), 5*itumulator.world.World.getTotalDayDuration(), 100);
        if (center == null) throw new RuntimeException("Bear teritorium center not defined");
        this.center = center;
        // Tired when getting born
        this.tired = true;
    }

    /**
     * Performs the bear's actions in the world.
     * @param world The world in which the bear exists.
     * @see itumulator.simulator.Actor#act(itumulator.world.World)
     */
    @Override 
    public void act(World world) {
        isNight = world.isNight();
        if (!animalAging(world)) return;
        Location current = world.getLocation(this);

        if (tired) {
            if (!inTerritory(world)) {
                Location next = Helpers.getNextTile(world, current, center);
                if (next == null) return;
                world.move(this, next);
                return;
            }
            sleeping = true;
            tired = false;
            return;
        }

        if (sleeping) {
            sleeping = false;
            return;
        }

        if (!isNight) {
            if (!inTerritory(world)) {
                Location next = Helpers.getNextTile(world, current, center);
                if (next != null) {
                    world.move(this, next);
                    return;
                }
            }

            Location intruder_location = checkTerritory(world, current);
            if (intruder_location != null) {
                int distance = Helpers.getDistance(current, intruder_location);
                if (distance >= 2) {
                    Location next = Helpers.getNextTile(world, current, intruder_location);
                    if (next == null || !inTerritory(world, next)) return;
                    world.move(this, next);
                    return;
                }
                handleIntruder(world, intruder_location);
                return;
            }

            Location nearby_bear = Helpers.getNearestOfType(world, current, getClass(), false, false, 3);
            if (nearby_bear != null && !tired && random.nextInt(100) < reproduction_chance) {
                int distance = Helpers.getDistance(current, nearby_bear);
                if (distance > 1) {
                    Location next_tile = Helpers.getNextTile(world, current, nearby_bear);
                    if (next_tile != null && inTerritory(world, next_tile)) {
                        world.move(this, next_tile);
                        return;
                    }
                } else {
                    reproduction(world, nearby_bear);
                    tired = true;
                    return;
                }
            }

            if (energy < 150) {
                if (getFood(world)) return;
            }
            randomMove(world);
        }
    
        return;
    }

    /**
     * Checks if there are any intruders in the bear's territory.
     * An intruder is an animal that is not a bear and is within the bear's territory.
     * @param world The world in which the bear exists.
     * @param current The current location of the bear.
     * @return The location of the nearest intruder, or null if there are no intruders.
     */
    private Location checkTerritory(World world, Location current) {
        if (!inTerritory(world)) return null;
        Set<Location> terrirory = new HashSet<>(world.getSurroundingTiles(current, 3));
        terrirory.add(center);
        List<Location> nearestAnimals = new ArrayList<>();
        int nearestDistance = Integer.MAX_VALUE;
        for (Location tile : terrirory) {
            if (tile.equals(current) || !(world.getTile(tile) instanceof Animal)) continue;
            int distance = Helpers.getDistance(current, tile);
            
            if (distance > 1 && !inTerritory(world, tile)) continue;
            
            if (distance < nearestDistance) {
                nearestAnimals.clear();
                nearestDistance = distance;
            }
            
            if (distance == nearestDistance) nearestAnimals.add(tile);
        }
        if (nearestAnimals.isEmpty()) return null;

        return nearestAnimals.get(random.nextInt(nearestAnimals.size()));
    }

    /**
     * Checks if the bear is within its territory.
     * @param world The world in which the bear exists.
     * @return true if the bear is within its territory, false otherwise.
     */
    private boolean inTerritory(World world) {
        return inTerritory(world, world.getLocation(this));
    }

    /**
     * Checks if a given location is within the bear's territory.
     * @param world The world in which the bear exists.
     * @param l The location to check.
     * @return true if the location is within the bear's territory, false otherwise.
     */
    private boolean inTerritory(World world, Location l) {
        return Helpers.getDistance(l, center) <= 1;
    }

    /**
     * Handles the interaction with an intruder in the bear's territory.
     * If the intruder is another bear, it will either reproduce or fight.
     * If the intruder is an animal, it will be eaten.
     * @param world The world in which the bear exists.
     * @param intruder_location The location of the intruder.
     */
    private void handleIntruder(World world, Location intruder_location) {
        if (Helpers.getDistance(world.getLocation(this), intruder_location) > 1) throw new IllegalArgumentException("Distance to intruder is greater than 1");

        Object intruder = world.getTile(intruder_location);
        if (intruder instanceof Bear) {
            if (random.nextBoolean()) {
                reproduction(world, intruder_location);
                tired = true;
                return;
            } else {
                ((Bear) intruder).hurt(world);
                tired = true;
            }
        } else if (intruder instanceof Animal) {
            // The animal is killed and leaves a carcass, which the bear eats from
            ((Animal) intruder).death(world);
            energy += eatFromCarcass(world, intruder_location, bite_size);
            return;
        }

        if (world.isTileEmpty(intruder_location)) world.move(this, intruder_location);
        energy += energy_from_other_animal;
    }

    /**
     * Handles the reproduction process between two bears.
     * A new bear is created at a random empty location that is not adjacent to either parent.
     * @param world The world in which the bears exist.
     * @param nearby_bear_location The location of the nearby bear to reproduce with.
     */
    private void reproduction(World world, Location nearby_bear_location) {
        if (Helpers.getDistance(world.getLocation(this), nearby_bear_location) > 1) throw new IllegalArgumentException("Distance to partner is greater than 1");

        Object nearby_bear_object = world.getTile(nearby_bear_location);
        if (!(nearby_bear_object instanceof Bear)) throw new IllegalArgumentException("Location for bear does not contain bear");

        Bear partner = (Bear) nearby_bear_object;
        List<Location> available_locations = new ArrayList<>();
        for (Location location : Helpers.getAllTiles(world)) {
            if (world.isTileEmpty(location) && Helpers.getDistance(center, location) > 1 && Helpers.getDistance(partner.center, location) > 1) {
                available_locations.add(location);
            }
        }
        if (available_locations.isEmpty()) return;

        Location new_bear_location = available_locations.get(random.nextInt(available_locations.size()));
        world.setTile(new_bear_location, new Bear(new_bear_location));
    }

    /**
     * Tries to find food for the bear in its vicinity.
     * The bear prioritizes eating from carcasses over berries.
     * @param world The world in which the bear exists.
     * @return true if the bear found and consumed food, false otherwise.
     */
    private boolean getFood(World world) {
        Location current = world.getLocation(this);

        // Carcasses are prioritized over berries
        Location carcass_location = Helpers.getRandomNearbyOfType(world, current, Carcass.class, false, false);
        
        if (carcass_location != null) {
            energy += eatFromCarcass(world, carcass_location, bite_size);
            return true;
        }

        List<Berry> bushes_with_berries = new ArrayList<>();

        for (Location tile : world.getSurroundingTiles(current)) {
            Object object = world.getTile(tile);
            if (object instanceof Berry && ((Berry) object).hasBerries()) {
                bushes_with_berries.add((Berry) object);
            }
        }

        if (bushes_with_berries.isEmpty()) return false;

        Berry chosen = bushes_with_berries.get(random.nextInt(bushes_with_berries.size()));
        energy += chosen.eatBerries();
        return true;
    }

    /**
     * Moves the bear to a random empty tile within its territory.
     * The bear will attempt to move to a random empty surrounding tile up to 5 times.
     * If no suitable tile is found, it will move to a random empty tile within a radius of 1 from its territory center.
     * @param world The world in which the bear exists.
     */
    private void randomMove(World world) {
        for (int i = 0; i < 5; i++) {
            Location next = Helpers.getRandomEmptySurroundingTile(world, world.getLocation(this));
            if (next != null && inTerritory(world, next)) {
                world.move(this, next);
                return;
            }
        }

        Location next = Helpers.getRandomEmptyTileInRadiusIncludingCenter(world, center, 1);
        if (next == null) return;

        world.move(this, next);
    }

    /**
     * Reduces the bear's energy by 50 due to being hurt.
     * If the bear's energy drops to 0 or below, it dies.
     * If the bear survives, it will attempt to move towards its territory center.
     * @param world The world in which the bear exists.
     */
    public void hurt(World world) {
        energy -= 50;
        if (energy <= 0) {
            death(world);
            return;
        }
        Location next = Helpers.getNextTile(world, world.getLocation(this), center);
        if (next != null) world.move(this, next);
    }

    /**
     * Getter method for the center location of the bear's territory.
     * @return The center location of the bear's territory.
     */
    public Location getCenter() {
        return center;
    }

    /**
     * Provides the display information for the bear, including its color and image key.
     * The display information changes based on whether it is night or if the bear is sleeping.
     * @return DisplayInformation containing the color and image key for the bear.
     * @see itumulator.executable.DynamicDisplayInformationProvider#getInformation()
     */
    @Override 
    public DisplayInformation getInformation() {
        String image_key;
        if (isNight || sleeping) {
            image_key = "bear-sleeping";
        } else {
            image_key = "bear";
        }
        return new DisplayInformation(Color.BLUE, image_key);
    }
}
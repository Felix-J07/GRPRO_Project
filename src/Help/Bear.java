package Help;

import java.awt.Color;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import itumulator.executable.DisplayInformation;
import itumulator.world.Location;
import itumulator.world.World;

public class Bear extends Animal {
    private boolean isNight;
    private Location center;
    private final int reproduction_chance = 5;
    private boolean tired;
    private final int energy_from_other_animal = 100;
    private final int bite_size = 50;

    public Bear(Location center) {
        super(200, 10*itumulator.world.World.getTotalDayDuration(), 5*itumulator.world.World.getTotalDayDuration(), 100);
        if (center == null) throw new RuntimeException("Bear teritorium center not defined");
        this.center = center;
        // Tired when getting born
        this.tired = true;
    }

    @Override 
    public void act(World world) {
        isNight = world.isNight();
        if (!animalAging(world)) return;
        Location current = world.getCurrentLocation();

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

            Location intruder_location = checkTerritory(world);
            if (intruder_location != null) {
                int distance = Helpers.getDistance(current, intruder_location);
                if (distance >= 2) {
                    Location next = Helpers.getNextTile(world, current, intruder_location);
                    if (next == null) return;
                    world.move(this, next);
                    return;
                }
                handleIntruder(world, intruder_location);
                return;
            }

            Location nearby_bear = Helpers.getNearestOfType(world, current, getClass(), false, true, 3);
            if (nearby_bear != null && !tired && random.nextInt() < reproduction_chance) {
                int distance = Helpers.getDistance(current, nearby_bear);
                Location next_tile = Helpers.getNextTile(world, current, nearby_bear);
                if (next_tile != null) {
                    if (distance >= 2) {
                        world.move(this, next_tile);
                        return;
                    }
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

    // Kun dyr tæller som indtrængere - buske og andre objekter ignoreres
    private Location checkTerritory(World world) {
        if (!inTerritory(world)) return null;
        Set<Location> territory = new HashSet<>(world.getSurroundingTiles());
        territory.add(center);
        List<Location> list = new ArrayList<>();
        for (Location tile : territory) {
            if (tile.equals(world.getCurrentLocation())) continue;

            Object object = world.getTile(tile);
            if (object instanceof Animal) list.add(tile);
        }
        if (list.isEmpty()) return null;

        return list.get(random.nextInt(list.size()));
    }

    private boolean inTerritory(World world) {
        return inTerritory(world, world.getCurrentLocation());
    }

    private boolean inTerritory(World world, Location l) {
        return Helpers.getDistance(l, center) <= 1;
    }

    private void handleIntruder(World world, Location intruder_location) {
        if (Helpers.getDistance(world.getCurrentLocation(), intruder_location) > 1) throw new IllegalArgumentException("Distance to intruder is greater than 1");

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
            // Dyret dræbes og efterlader et ådsel, som bjørnen spiser af
            ((Animal) intruder).death(world);
            energy += eatFromCarcass(world, intruder_location, bite_size);
            return;
        }

        if (world.isTileEmpty(intruder_location)) world.move(this, intruder_location);
        energy = energy_from_other_animal;
    }

    private void reproduction(World world, Location nearby_bear_location) {
        if (Helpers.getDistance(world.getCurrentLocation(), nearby_bear_location) > 1) throw new IllegalArgumentException("Distance to partner is greater than 1");

        Object nearby_bear_object = world.getTile(nearby_bear_location);
        if (!(nearby_bear_object instanceof Bear)) throw new IllegalArgumentException("Location for bear does not contain bear");

        Location new_bear_location;
        do {
            new_bear_location = Helpers.getRandomEmptyTile(world, false);
        } while (new_bear_location != null && (Helpers.getDistance(this.center, new_bear_location) <= 1 || Helpers.getDistance(nearby_bear_location, ((Bear) nearby_bear_object).getCenter()) <= 1));

        world.setTile(new_bear_location, new Bear(new_bear_location));
    }

    // Spiser fra en busk på et af de 8 omkringliggende felter (bjørnen flytter sig ikke, og busken slettes ikke).
    // Hvis flere buske med bær er i nærheden, vælges en tilfældig.
    private boolean getFood(World world) {
        Location current = world.getCurrentLocation();

        // Ådsler spises før bær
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

    private void randomMove(World world) {
        for (int i = 0; i < 5; i++) {
            Location next = Helpers.getRandomEmptySurroundingTile(world, world.getCurrentLocation());
            if (next != null && inTerritory(world, next)) {
                world.move(this, next);
                return;
            }
        }

        Location next = Helpers.getRandomEmptyTileInRadiusIncludingCenter(world, center, 1);
        if (next == null) return;

        world.move(this, next);
    }

    public void hurt(World world) {
        energy--;
        if (energy <= 0) {
            death(world);
            return;
        }
        Location next = Helpers.getNextTile(world, world.getLocation(this), center);
        if (next != null) world.move(this, next);
    }

    public Location getCenter() {
        return center;
    }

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
package Help;
import java.util.*;
import itumulator.world.World;
import itumulator.executable.DisplayInformation;
import java.awt.Color;
import itumulator.world.Location;

/**
 * The Wolf class represents a wolf in the simulation.
 * It extends the Animal class and provides specific behaviors for wolves, such as hunting, fighting, and interacting with their pack.
 */
public class Wolf extends Animal {
    private boolean isNight;
    private Random random = new Random();
    private WolfPack pack;
    private final int bite_size = 30;

    /**
     * Initializes a new Wolf object with the given parameters.
     * @param energy The initial energy of the wolf.
     * @param max_age The maximum age of the wolf.
     * @param max_steps_without_food The maximum number of steps a wolf can go without eating.
     * @param pack The WolfPack to which this wolf belongs.
     */
    public Wolf(int energy, int max_age, int max_steps_without_food, WolfPack pack) {
        super(energy, max_age, max_steps_without_food, 60);
        this.pack = pack;
    }

    /**
     * The act method defines the behavior of the wolf in each simulation step.
     * It handles aging, hunting, moving towards the alpha wolf, and interacting with the den.
     * @param world The world in which the wolf exists.
     */
    @Override 
    public void act(World world) {
        isNight = world.isNight();
        animalAging(world);

        if(!world.contains(this)) return; // tjekker om ulven døde efter animalAging

        if(!world.isOnTile(this)) { //wolf er i hulen være i hulen
            actInDen(world);
            return;
        }

        if(isFighting(world)) return;

        if(isAlpha() && pack.getDen() == null) { // ingen hule er lavet endnu
            buildDen(world);
        }

        if(isNight){
            goToDen(world);
        } else if (isAlpha()) {
            huntFood(world);
        } else {
            moveTowardAlpha(world);
        }

        return;
    }

    /**
     * Gets the location of the alpha wolf in the pack.
     * @param world The world in which the wolf exists.
     * @return The Location of the alpha wolf, or null if there is no alpha wolf.
     */
    public Location getAlphaWolfLocation(World world) {
        Wolf randomWolf = pack.getAlphaWolfFromPack();
        Location location = world.getLocation(randomWolf);

        return location;
    }

    /**
     * Moves the wolf towards the alpha wolf in the pack.
     * If the wolf is already within 3 tiles of the alpha, it does not move.
     * @param world The world in which the wolf exists.
     */
    public void moveTowardAlpha(World world) {
        Wolf alpha = pack.getAlphaWolfFromPack();
        if (!world.isOnTile(alpha)) return;          // alfaen er  i hulen 

        Location here = world.getLocation(this);
        Location alphaLocation = world.getLocation(alpha);
        if (Helpers.getDistance(here, alphaLocation) < 3) return;
        stepToward(world, here, alphaLocation);
    }


    /**
     * Checks if the wolf is the alpha wolf in the pack.
     * @return true if the wolf is the alpha, false otherwise.
     */
    private boolean isAlpha() {
        return this == pack.getAlphaWolfFromPack();
    }

    /**
     * Kills a rabbit at the specified location.
     * @param world The world in which the wolf exists.
     * @param rabbit_location The location of a nearby rabbit, if any.
     */
    public void killRabbit(World world, Location rabbit_location) {
        Object prey = world.getTile(rabbit_location);
        if (prey instanceof Rabbit) {
            ((Rabbit) prey).death(world);
            world.move(this, rabbit_location);
            pack.feedPack(((Rabbit) prey).getCarcassEnergy());
        }
    }

    /**
     * Eats a carcass at the specified location, consuming energy and feeding the pack.
     * @param world The world in which the wolf exists.
     * @param carcass_location The location of the carcass to eat from.
     */
    public void eatCarcass(World world, Location carcass_location) {
        int eaten = eatFromCarcass(world, carcass_location, bite_size);
        pack.feedPack(eaten);
    }

    /**
     * Hunts for food, prioritizing nearby carcasses and then rabbits within a 3-tile radius.
     * If no food is found, the wolf moves to a random empty surrounding tile.
     * @param world The world in which the wolf exists.
     */
    public void huntFood(World world) {
        Location here = world.getLocation(this);

        // 1. Carcass within 3 tiles is prioritized
        Location carcassLocation = Helpers.getNearestOfType(world, here, Carcass.class, false, false, 3);
        if (carcassLocation != null) {
            if (Helpers.getDistance(here, carcassLocation) == 1) {
                eatCarcass(world, carcassLocation);
            } else {
                stepToward(world, here, carcassLocation);
            }
            return;
        }

        // 2. If no carcass is found, look for a rabbit within 3 tiles
        Location rabbitLocation = Helpers.getNearestOfType(world, here, Rabbit.class, false, false, 3);
        if (rabbitLocation == null) { // No rabbit found, move to a random empty surrounding tile
            moveToLocation(world, Helpers.getRandomEmptySurroundingTile(world, here));
        } else if (Helpers.getDistance(here, rabbitLocation) == 1) { // If a rabbit is found and is adjacent, kill it
            killRabbit(world, rabbitLocation);
        } else { // If a rabbit is found but not adjacent, step toward it
            stepToward(world, here, rabbitLocation);
        }
    }

    /**
     * Steps toward a target location, moving to the best available empty surrounding tile.
     * @param world The world in which the wolf exists.
     * @param here The current location of the wolf.
     * @param target The target location to move toward.
     */
    public void stepToward(World world, Location here, Location target) {
        Location best = null;
        int bestDistance = Integer.MAX_VALUE;

        for(Location option : world.getEmptySurroundingTiles(here)) {
            int distance = Helpers.getDistance(option, target);
                if(distance < bestDistance) {

                bestDistance = distance;
                best = option;
            }
        }
        moveToLocation(world, best);
    }

    /**
     * Acts within the wolf's den, either reproducing or leaving depending on the time of day.
     * @param world The world in which the wolf exists.
     */
    public void actInDen(World world) {
        WolfDen den = pack.getDen();
        if(isNight) den.boomBoomPow(world);
        else den.leave(world, this);
    }

    /**
     * Builds a den for the wolf's pack.
     * @param world The world in which the wolf exists.
     */
    public void buildDen(World world) {
        Location here = world.getLocation(this);
        Object ground = world.getNonBlocking(here);
        if(ground instanceof Grass) world.delete(ground);
        else if (ground != null) return; // != null i dette tilfælde kan for eksempel være kaninhule

        WolfDen den = new WolfDen(pack, here);
        world.setTile(here, den);
        pack.setDen(den);

    }

    /**
     * Moves the wolf to its den.
     * @param world The world in which the wolf exists.
     */
    public void goToDen(World world) {
        WolfDen den = pack.getDen();
        if(den == null) return;
        Location here = world.getLocation(this);
        if(Helpers.getDistance(here, den.getLocation()) <2) den.enter(world, this);
        else stepToward(world, here, den.getLocation());
    }

    /**
     * Checks if the wolf is currently needing to fight another wolf.
     * If a nearby wolf from a different pack is found, the wolf will engage in a fight.
     * @param world The world in which the wolf exists.
     * @return true if the wolf is fighting, false otherwise.
     */
    public boolean isFighting(World world) {
        Location here = world.getLocation(this);

        for(Location tile : world.getSurroundingTiles(here)) {
            Object object = world.getTile(tile);
            if(object instanceof Wolf) {
                Wolf enemy = (Wolf) object;
                if(enemy.pack != this.pack) {
                    fight(world, enemy);
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * Handles the fight between this wolf and an enemy wolf.
     * The wolf with higher energy wins, and the loser dies.
     * If both wolves have equal energy, a random winner is chosen.
     * @param world The world in which the wolves exist.
     * @param enemy The enemy wolf to fight against.
     */
    private void fight(World world, Wolf enemy) {
        Wolf winner;
        if(this.energy == enemy.energy) {
            winner = random.nextBoolean() ? this : enemy;
        } else if(this.energy > enemy.energy) {
            winner = this;
        } else {
            winner = enemy;
        }

        Wolf loser = (winner == this) ? enemy : this; // hvis winner == this, så sæt loser til enemy. Ellers enemy = this.
        loser.death(world);
    }

    /**
     * Gets the current energy level of the wolf.
     * @return The current energy of the wolf.
     */
    public int getEnergy() {
        return energy;
    }

    /**
     * Sets the energy level of the wolf.
     * @param energy The new energy level to set for the wolf.
     */
    public void setEnergy(int energy) {
        this.energy = energy;
    }

    /**
     * Gets the WolfPack to which this wolf belongs.
     * @return The WolfPack of the wolf.
     */
    public WolfPack getPack() {
        return pack;
    }

    /**
     * Handles the death of the wolf, removing it from its pack and the den if applicable.
     * @param world The world in which the wolf is dying.
     */
    @Override
    public void death(World world) {
        pack.wolves.remove(this);
        if (pack.getDen() != null) pack.getDen().removeWolf(this);  
        super.death(world);
    }

    /**
     * Provides display information for the wolf, including its color and image based on the time of day.
     * @return DisplayInformation object containing the color and image key for the wolf.
     */
    @Override 
    public DisplayInformation getInformation() {
        String image_key;
        if (isNight) {
            image_key = "wolf-small-sleeping";
        } else {
            image_key = "wolf-small";
        }
        return new DisplayInformation(Color.RED, image_key);
    }
}
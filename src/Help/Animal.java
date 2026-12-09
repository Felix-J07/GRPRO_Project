package Help;

import java.util.Random;

import itumulator.executable.DynamicDisplayInformationProvider;
import itumulator.simulator.Actor;
import itumulator.world.Location;
import itumulator.world.World;

/**
 * The animal class is an abstract class that contains and makes the stuffing 
 * for a basic animals information and functionality.
 * It provides a foundation for different types of animals to inherit from.
 * It implements the Actor, DynamicDisplayInformationProvider, and Entity interfaces.
 */
public abstract class Animal implements Actor, DynamicDisplayInformationProvider, Entity {
    protected int energy;
    protected int start_energy;
    protected int max_age;
    protected int age;
    protected int max_steps_without_food;
    protected int carcass_Energy;
    protected int getting_hungry;
    protected boolean sleeping;
    protected int energy_use_per_day;
    protected Random random;

    /**
     * Initializing a new animal object with the given parameters.
     * @param energy The initial energy of the animal.
     * @param max_age The maximum age of the animal.
     * @param max_steps_without_food The maximum number of steps an animal can go without eating.
     * @param carcass_Energy The energy contained in a carcass.
     */
    public Animal(int energy, int max_age, int max_steps_without_food, int carcass_Energy) {
        this.energy = energy;
        this.start_energy = energy;
        this.max_age = max_age;
        this.max_steps_without_food = max_steps_without_food;
        this.carcass_Energy = carcass_Energy;
        this.sleeping = false;
        this.age = 0;
        this.energy_use_per_day = energy/max_steps_without_food;
        this.getting_hungry = 3*energy_use_per_day;
        this.random = new Random();
    }

    /**
     * Aging the animal by increasing its age and decreasing its energy. 
     * If the animal's energy drops to zero or it reaches its maximum age, it dies.
     * @param world The world in which the animal exists.
     * @return true if the animal is still alive, false otherwise.
     */
    protected boolean animalAging(World world) {
        age++;
        energy -= energy_use_per_day;
        if (energy <= 0 || age >= max_age) {
            death(world);
            return false;
        }
        return true;
    }

    /**
     * Tries to eat an object of the given type.
     * @param world The world in which the animal exists.
     * @param type The type of object to eat.
     * @return true if the animal successfully ate an object, false otherwise.
     */
    protected boolean eatObject(World world, Class<?> type) {
        Location current = world.getLocation(this);
        Location nearby_object = Helpers.getRandomNearbyOfType(world, current, type, true, true);

        if (nearby_object != null && world.isTileEmpty(nearby_object)) {
            world.move(this, nearby_object);
            world.delete(world.getNonBlocking(nearby_object));
            return true;
        } else {
            Location empty_tile = Helpers.getRandomEmptySurroundingTile(world, current);
            moveToLocation(world, empty_tile);
            return false;
        }
    }

    /**
     * Tries to eat from a carcass at the given location.
     * @param world The world in which the animal exists.
     * @param carcass_location The location of the carcass to eat from.
     * @param bite The amount of energy to consume from the carcass.
     * @return The amount of energy actually consumed from the carcass, or 0 if there is no carcass at the location.
     */
    protected int eatFromCarcass(World world, Location carcass_location, int bite) {
        Object object = world.getTile(carcass_location);
        if (!(object instanceof Carcass)) return 0;

        Carcass carcass = (Carcass) object;
        return carcass.eat(world, bite);
    }

    /**
     * Moves the animal to the specified location.
     * @param world The world in which the animal exists.
     * @param empty_tile The location to move the animal to.
     */
    protected void moveToLocation(World world, Location empty_tile) {
        if (empty_tile != null) world.move(this, empty_tile);
    }

    /**
     * When an animal dies, it leaves a carcass on the tile it was on.
     * Animals that are not on the map (e.g., in a cave or hole) leave no carcass.
     * @param world The world in which the animal exists.
     */
    protected void death(World world) {
        if (!world.isOnTile(this)) {
            world.delete(this);
            return;
        }

        Location location = world.getLocation(this);
        world.delete(this);

        if (world.isTileEmpty(location)) {
            world.setTile(location, new Carcass(getCarcassEnergy()));
        }
    }

    /**
     * Gets the energy to be placed in a carcass.
     * This value is calculated based on the animal's current energy, maximum age, and energy usage per day.
     * @return The energy value of the carcass.
     */
    public int getCarcassEnergy() {
        return (int) Math.round(carcass_Energy * Math.max((double) this.energy / this.start_energy, 0.1));
    }

    /**
     * Gets the current energy level of the animal.
     * @return The current energy of the animal.
     */
    public int getEnergy() {
        return energy;
    }

    /**
     * Returns the non-blocking status of the entity.
     * This method is used to determine if the entity is non-blocking.
     * @return false, as animals are blocking entities in the simulation.
     * @see Entity#getNonBlockingStatus()
     */
    @Override
    public boolean getNonBlockingStatus() {
        return false;
    }
}
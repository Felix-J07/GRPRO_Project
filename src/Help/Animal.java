package Help;

import java.util.Random;

import itumulator.executable.DynamicDisplayInformationProvider;
import itumulator.simulator.Actor;
import itumulator.world.Location;
import itumulator.world.World;

public abstract class Animal implements Actor, DynamicDisplayInformationProvider, Entity {
    protected int energy;
    protected int max_age;
    protected int age;
    protected int max_steps_without_food;
    protected int carcass_Energy;
    protected int getting_hungry;
    protected boolean sleeping;
    protected int energy_use_per_day;
    protected Random random;

    public Animal(int energy, int max_age, int max_steps_without_food, int carcass_Energy) {
        this.energy = energy;
        this.max_age = max_age;
        this.max_steps_without_food = max_steps_without_food;
        this.carcass_Energy = carcass_Energy;
        this.sleeping = false;
        this.age = 0;
        this.energy_use_per_day = energy/max_steps_without_food;
        this.getting_hungry = 3*energy_use_per_day;
        this.random = new Random();
    }

    protected boolean animalAging(World world) {
        age++;
        energy -= energy_use_per_day;
        if (energy <= 0 || age >= max_age) {
            death(world);
            return false;
        }
        return true;
    }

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

    // Spiser et bid af et ådsel på den givne placering. Returnerer den energi der blev spist (0 hvis der ikke er et ådsel).
    protected int eatFromCarcass(World world, Location carcass_location, int bite) {
        Object object = world.getTile(carcass_location);
        if (!(object instanceof Carcass)) return 0;

        Carcass carcass = (Carcass) object;
        return carcass.eat(world, bite);
    }

    protected void moveToLocation(World world, Location empty_tile) {
        if (empty_tile != null) world.move(this, empty_tile);
    }

    // Når et dyr dør, efterlader det et ådsel på det felt det stod på.
    // Dyr der ikke står på kortet (fx i en hule eller et hul) efterlader intet.
    protected void death(World world) {
        if (!world.isOnTile(this)) {
            world.delete(this);
            return;
        }

        Location location = world.getLocation(this);
        world.delete(this);

        if (world.isTileEmpty(location)) {
            world.setTile(location, new Carcass(carcass_Energy));
        }
    }

    @Override
    public boolean getNonBlockingStatus() {
        return false;
    }
}
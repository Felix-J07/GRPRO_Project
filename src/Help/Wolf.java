package Help;
import java.util.*;
import itumulator.world.World;
import itumulator.executable.DisplayInformation;
import java.awt.Color;
import itumulator.world.Location;

public class Wolf extends Animal{
    private boolean isNight;
    private Random random = new Random();
    private WolfPack pack;
    public Wolf(int energy, int max_age, int max_steps_without_food, WolfPack pack) {
        super(energy, max_age, max_steps_without_food);
        this.pack = pack;
    }


    @Override 
    public void act(World world) {
        isNight = world.isNight();
        animalAging(world);
        if(!world.isOnTile(this)) return; // tjekker om ulven døde efter animalAging

        if(isAlpha()) {
            huntRabbit(world);
        } else {
            moveTowardAlpha(world.getLocation(this), world);

        }


        return;
    }

    public Location getAlphaWolfLocation(World world) {
        Wolf randomWolf = pack.getAlphaWolfFromPack();
        Location location = world.getLocation(randomWolf);

        return location;
    }

    public void moveTowardAlpha(Location currentLocation, World world) {
        Location here = world.getLocation(this);
        Location alphaLocation = getAlphaWolfLocation(world);
        if(Helpers.getDistance(here, getAlphaWolfLocation(world)) <3) return; //hvis distance = 2 eller mindre, skal den ikke bevæge sig tættere på. Ellers risikerer vi at indespærre alpha.
        
        stepToward(world, currentLocation, alphaLocation); 
    }

    private boolean isAlpha() {
        return this == pack.getAlphaWolfFromPack();
    }

    /* public void moveAlpha(World world) {
        Boolean isAlpha = this == pack.wolves.get(0);

        Location empty_tile = Helpers.getRandomEmptySurroundingNonBlockingLocation(world, world.getLocation(this));
        
        if(isAlpha && empty_tile != null) {
            Location nearby_rabbit = Helpers.getNearestOfType(world, getAlphaWolfLocation(world), Rabbit.class, false, false, 3);

            if(Helpers.getDistance(getAlphaWolfLocation(world), nearby_rabbit) > 1 && nearby_rabbit != null) {
                Location moveTo = Helpers.getNextTile(world, getAlphaWolfLocation(world), nearby_rabbit);

                if(moveTo != null) world.move(this, moveTo);

            } else {
                eatObject(world, Rabbit.class);
            }
            world.move(this, empty_tile);
        } else { 
            return;
        }

    } */

    public void eatRabbit(World world, Location rabbit_location) {
        Object prey = world.getTile(rabbit_location);
        if(prey instanceof Rabbit) {
            world.delete(prey);
            world.move(this, rabbit_location);
            pack.feedPack(30);
        }
    }

    public void huntRabbit(World world) {
        Location here = world.getLocation(this);
        Location rabbitLocation = Helpers.getNearestOfType(world, here, Rabbit.class, false, false, 3);
        
        //Skal være indenfor 3 tiles væk, ellers bevæger den sig bare til nearby empty tile
        if(rabbitLocation == null) { 
            moveToLocation(world, Helpers.getRandomEmptySurroundingTile(world, here));
        } else if (Helpers.getDistance(here, rabbitLocation) == 1) {
            eatRabbit(world, rabbitLocation);
        } else {
            stepToward(world, here, rabbitLocation);
        }

    }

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
    
    @Override 
    public DisplayInformation getInformation() {
        String image_key;
        if (isNight) {
            image_key = "wolf-small-sleeping";
        } else {
            image_key = "wolf-small";
        }
        return new DisplayInformation(Color.GRAY, image_key);
    }

    @Override 
    public void death(World world) {
        pack.wolves.remove(this);
        super.death(world);
    }
}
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
    private final int bite_size = 30;
    public Wolf(int energy, int max_age, int max_steps_without_food, WolfPack pack) {
        super(energy, max_age, max_steps_without_food, 60);
        this.pack = pack;
    }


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

    public Location getAlphaWolfLocation(World world) {
        Wolf randomWolf = pack.getAlphaWolfFromPack();
        Location location = world.getLocation(randomWolf);

        return location;
    }

    public void moveTowardAlpha(World world) {
        Wolf alpha = pack.getAlphaWolfFromPack();
        if (!world.isOnTile(alpha)) return;          // alfaen er  i hulen 

        Location here = world.getLocation(this);
        Location alphaLocation = world.getLocation(alpha);
        if (Helpers.getDistance(here, alphaLocation) < 3) return;
        stepToward(world, here, alphaLocation);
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

    // Ulven dræber kaninen. Kaninen efterlader et ådsel, som ulven spiser af senere.
    public void killRabbit(World world, Location rabbit_location) {
        Object prey = world.getTile(rabbit_location);
        if (prey instanceof Rabbit) {
            ((Rabbit) prey).death(world);
        }
    }

    // Ulven spiser af ådslet, og hele flokken får energien.
    public void eatCarcass(World world, Location carcass_location) {
        int eaten = eatFromCarcass(world, carcass_location, bite_size);
        pack.feedPack(eaten);
    }

    public void huntFood(World world) {
        Location here = world.getLocation(this);

        // 1. Ådsler i nærheden spises først
        Location carcassLocation = Helpers.getNearestOfType(world, here, Carcass.class, false, false, 3);
        if (carcassLocation != null) {
            if (Helpers.getDistance(here, carcassLocation) == 1) {
                eatCarcass(world, carcassLocation);
            } else {
                stepToward(world, here, carcassLocation);
            }
            return;
        }

        // 2. Ellers jagtes en kanin inden for 3 felter
        Location rabbitLocation = Helpers.getNearestOfType(world, here, Rabbit.class, false, false, 3);
        if (rabbitLocation == null) {
            moveToLocation(world, Helpers.getRandomEmptySurroundingTile(world, here));
        } else if (Helpers.getDistance(here, rabbitLocation) == 1) {
            killRabbit(world, rabbitLocation);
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
        return new DisplayInformation(Color.RED, image_key);
    }

    @Override
    public void death(World world) {
        pack.wolves.remove(this);
        if (pack.getDen() != null) pack.getDen().removeWolf(this);  
        super.death(world);
    }

    public void actInDen(World world) {
        WolfDen den = pack.getDen();
        if(isNight) den.boomBoomPow(world);
        else den.leave(world, this);
    }

    public void buildDen(World world) {
        Location here = world.getLocation(this);
        Object ground = world.getNonBlocking(here);
        if(ground instanceof Grass) world.delete(ground);
        else if (ground != null) return; // != null i dette tilfælde kan for eksempel være kaninhule

        WolfDen den = new WolfDen(pack, here);
        world.setTile(here, den);
        pack.setDen(den);

    }

    public void goToDen(World world) {
        WolfDen den = pack.getDen();
        if(den == null) return;
        Location here = world.getLocation(this);
        if(Helpers.getDistance(here, den.getLocation()) <2) den.enter(world, this);
        else stepToward(world, here, den.getLocation());
    }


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

    public int getEnergy() {
        return energy;
    }

    public void setEnergy(int energy) {
        this.energy = energy;
    }

    public WolfPack getPack() {
        return pack;
    }
}
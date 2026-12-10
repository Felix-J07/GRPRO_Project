//Hvad vil vi teste?
// følger non-alpha-ulve alphaen i packen?
// Bevæger alphaen sig mod e

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import Help.Grass;
import Help.Helpers;
import itumulator.world.World;
import itumulator.world.Location;
import Help.Wolf;
import Help.WolfDen;
import Help.WolfPack;
import Help.Rabbit;

import static org.junit.jupiter.api.Assertions.*;
import java.util.*;

import org.junit.jupiter.api.*;
public class WolfTest {
    WolfPack pack;
    Rabbit rabbit;
    Location startLocationWolf1;
    Location startLocationWolf2;
    Location startLocationWolf3;
    Location startLocationWolf4;
    Location startLocationWolfDen;
    Location startLocationRabbit;
    World world;
    List<Wolf> wolves;

    @BeforeEach 
    public void setUp() {
        world = new World(11);
        rabbit = new Rabbit();
        startLocationWolf1 = new Location(1,1);
        startLocationWolf2 = new Location(4,1);     
        startLocationWolf3 = new Location(1,4);
        startLocationWolf4 = new Location(8,8);
        startLocationRabbit = new Location(9,2);

        pack = new WolfPack(4);
        wolves = pack.getWolfPack();
        world.setTile(startLocationWolf1, wolves.get(0));
        world.setTile(startLocationWolf2, wolves.get(1));
        world.setTile(startLocationWolf3, wolves.get(2));
        world.setTile(startLocationWolf4, wolves.get(3));
        world.setTile(startLocationRabbit, rabbit);
    }



    @Test 
    public void death() {
        Wolf w = wolves.get(wolves.size() -1);
        int sizeBeforeDeath = wolves.size();
        Location locationBeforeDeath = world.getLocation(w);

        assertTrue(world.isOnTile(w));
        
        w.death(world);
        List<Wolf> wolvesAfterDeath = pack.getWolfPack();
        int sifeAfterDeath = wolvesAfterDeath.size();

        assertNotEquals(sizeBeforeDeath, sifeAfterDeath);
        assertNotNull(locationBeforeDeath);
        assertFalse(world.contains(w));
    }

    @Test
    public void movesTowardAlpha() {
        Wolf alpha = pack.getAlphaWolfFromPack();
        Wolf follower = wolves.get(3);
        int distaneceBefore = Helpers.getDistance(world.getLocation(follower), world.getLocation(alpha));

        follower.moveTowardAlpha(world);

        int distanceAfter = Helpers.getDistance(world.getLocation(follower), world.getLocation(alpha));

        assertTrue(distaneceBefore > distanceAfter);
    }

    @Test
    public void movesTowardDenAtNight() {
        Wolf wolfie = wolves.get(3);
        wolfie.buildDen(world); //bygger Den hvor wolfie står, så efter dette vil jeg have ham til at gå væk fra Den, så vi senere kan tracke at han går MOD Den.
        world.setDay();
        wolfie.act(world);
        wolfie.act(world);
        wolfie.act(world);
        wolfie.act(world);
        wolfie.act(world);
        wolfie.act(world);
        wolfie.act(world);


        Location locationBefore = world.getLocation(wolfie);
        int distanceFromDen = Helpers.getDistance(locationBefore, world.getLocation(pack.getDen()));

        world.setNight();

        wolfie.act(world);
        Location locationAfter1Move = world.getLocation(wolfie);
        int distanceFromDenAfter1Move = Helpers.getDistance(locationAfter1Move, world.getLocation(pack.getDen()));


        wolfie.act(world);
        Location locationAfter2Moves = world.getLocation(wolfie);
        int distanceFromDenAfter2Moves = Helpers.getDistance(locationAfter2Moves, world.getLocation(pack.getDen()));

        assertTrue(distanceFromDen > distanceFromDenAfter1Move);
        assertTrue(distanceFromDenAfter1Move > distanceFromDenAfter2Moves);
        assertTrue(distanceFromDen > distanceFromDenAfter2Moves);
    }

    @Test 
    public void goesIntoDenAtNight() {
        Wolf wolfie = wolves.get(3);
        wolfie.buildDen(world);

        WolfDen Den = pack.getDen();
        List<Wolf> inside = Den.getWolvesInside();
        int insideSize = inside.size();

        assertTrue(world.isOnTile(wolfie));
        world.setNight();

        wolfie.act(world);

        int insideSizeAfterAct = inside.size();
        assertFalse(world.isOnTile(wolfie));
        assertNotEquals(insideSize, insideSizeAfterAct);
    }


    @Test
    public void alphaEatsRabbit() {
        Wolf wolfie = pack.getAlphaWolfFromPack();
        world.setDay();

        Location here = world.getLocation(wolfie);
        Location rightOfWolf = new Location(here.getX() + 1, here.getY());
        world.move(rabbit, rightOfWolf);

        int energyBefore = wolfie.getEnergy();
        Wolf wolfieOther = wolves.get(3);
        int energyBeforeForAnotherWolf = wolfieOther.getEnergy();

        wolfie.act(world);

        assertFalse(world.contains(rabbit));
        assertTrue(world.contains(wolfie));
        assertTrue(energyBefore < wolfie.getEnergy());
        assertTrue(energyBeforeForAnotherWolf < wolfieOther.getEnergy());
    }

    @Test 
    public void WolvesReproduce() {
        Wolf wolfie = wolves.get(2);
        wolfie.buildDen(world);
        int wolvesSizeBefore = wolves.size();

        world.setNight();
        for(Wolf w : new ArrayList<>(wolves)) { //vil have alle ulvene til at gå imod hulen og gå ind i den. Skulle oprette en ny ArrayList da den thrower error når man looper over en liste der bliver ændret i loopet.
            w.act(world); 
            w.act(world); 
            w.act(world); 
            w.act(world); 
        }
        
        world.setDay();
        assertTrue(wolvesSizeBefore < wolves.size());

    }

    @Test
    public void wolvesFight() {
        Wolf wolfie = pack.getAlphaWolfFromPack();

        for (Wolf w : new ArrayList<>(wolves)) {
            if (w != wolfie) w.death(world);
        }

        WolfPack enemyPack = new WolfPack(1);
        Wolf enemyWolf = enemyPack.getAlphaWolfFromPack();
        Location nextToWolf = Helpers.getRandomEmptySurroundingTile(world, world.getLocation(wolfie));
        world.setTile(nextToWolf, enemyWolf);

        enemyWolf.setEnergy(20);
        wolfie.setEnergy(50);

        wolfie.act(world);

        assertFalse(world.contains(enemyWolf));
        assertTrue(world.contains(wolfie));
    }

    @Test
    public void alphaWolfHuntsRabbit() {
        Wolf alpha = pack.getAlphaWolfFromPack();
        world.setDay();

        Location alphaLocation = world.getLocation(alpha);
        int rabbitX = alphaLocation.getX() + 2;
        if (rabbitX >= world.getSize()) rabbitX = alphaLocation.getX() - 2;
        Location rabbitLocation = new Location(rabbitX, alphaLocation.getY());
        world.move(rabbit, rabbitLocation);

        int distanceBefore = Helpers.getDistance(alphaLocation, rabbitLocation);

        alpha.act(world);

        int distanceAfterStep = Helpers.getDistance(world.getLocation(alpha), rabbitLocation);
        assertTrue(world.contains(rabbit));
        assertTrue(distanceAfterStep < distanceBefore);
        assertEquals(1, distanceAfterStep);

        int energyBeforeKill = alpha.getEnergy();
        alpha.act(world);

        assertFalse(world.contains(rabbit));
        assertTrue(world.contains(alpha));
        assertTrue(alpha.getEnergy() > energyBeforeKill);
    }

}
import Help.Bear;
import Help.Berry;
import Help.Helpers;
import Help.Input;
import Help.Rabbit;
import Help.Wolf;
import Help.WolfPack;
import itumulator.world.Location;
import itumulator.world.World;
import org.junit.jupiter.api.Test;

import java.io.FileNotFoundException;
import java.util.*;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

public class Tema2Tests {
    // K2-1a
    @Test
    void inputPlacesWolfiesOnMap() throws FileNotFoundException {
        Input input = new Input("t2-1ab.txt");
        input.readFromFile();

        World world = new World(input.getWorldSize());
        input.loadEntities(world);

        long wolfCount = world.getEntities().keySet().stream()
                .filter(Wolf.class::isInstance)
                .count();

        assertEquals(1, wolfCount);
        for (Map.Entry<Object, Location> entry : world.getEntities().entrySet()) {
            if (entry.getKey() instanceof Wolf) {
                assertNotNull(entry.getValue(), "Loaded wolfs should be placed on the map");
            }
        }
    }

    // K2-1b
    @Test 
    void wolfCanDie() {
        World w = new World(1);
        WolfPack pack = new WolfPack(1);
        Wolf wolfie = pack.getAlphaWolfFromPack();
        Location l = new Location(0, 0);
        w.setTile(l, wolfie);

        wolfie.death(w);
        assertInstanceOf(Help.Carcass.class, w.getTile(l));
        assertFalse(w.contains(wolfie));
    }

    // K2-1c
    @Test
    void wolfHunt() {
        World world = new World(2);
        Location wolf_location = new Location(0, 0);
        Location rabbit_location = new Location(1, 0);
        Rabbit rabbit = new Rabbit();
        WolfPack wolfies = new WolfPack(1);
        Wolf wolf = wolfies.getAlphaWolfFromPack();

        world.setTile(wolf_location, wolf);
        world.setTile(rabbit_location, rabbit);

        wolf.act(world);

        assertFalse(world.contains(rabbit));
        assertTrue(rabbit_location.equals(world.getLocation(wolf)));
    }

    // K2-2a (1)
    @Test
    void wolfPackInput1() throws FileNotFoundException{
        Input input = new Input("t2-2a.txt");
        input.readFromFile();

        World world = new World(input.getWorldSize());
        input.loadEntities(world);

        WolfPack wolf_pack = null;
        for (Object object : world.getEntities().keySet()) {
            if (object instanceof Wolf) {
                WolfPack pack = ((Wolf) object).getPack();
                if (wolf_pack == null) wolf_pack = pack;
                else assertTrue(wolf_pack == pack);
            }
        }
    }

    // K2-2a (2)
    @Test
    void wolfPackInput2() throws FileNotFoundException {
        Input input = new Input("t2-3a.txt");
        input.readFromFile();

        World world = new World(input.getWorldSize());
        input.loadEntities(world);

        WolfPack wolf_pack_1 = null;
        WolfPack wolf_pack_2 = null;
        for (Object object : world.getEntities().keySet()) {
            if (object instanceof Wolf) {
                WolfPack pack = ((Wolf) object).getPack();
                if (wolf_pack_1 == null) wolf_pack_1 = pack;
                else if (wolf_pack_2 == null && pack != wolf_pack_1) wolf_pack_2 = pack;
                else assertTrue(wolf_pack_1 == pack || wolf_pack_2 == pack);
            }
        }

        assertTrue(wolf_pack_1.getWolfPack().size() == 3 && wolf_pack_2.getWolfPack().size() == 3);
    }

    // K2-3a (1)
    @Test
    void wolfDenAndReproduction() {
        World world = new World(2);
        Location[] wolf_location = {new Location(0, 0), new Location(1, 0)};
        WolfPack pack = new WolfPack(2);

        List<Wolf> list = pack.getWolfPack();
        for (int i = 0; i < list.size(); i++) {
            world.setTile(wolf_location[i], list.get(i));
        }
        pack.getAlphaWolfFromPack().buildDen(world);
        world.setNight();

        for (int i = 0; i < list.size(); i++) {
            list.get(i).act(world);
            assertFalse(world.isOnTile(list.get(i)));
        }

        list.get(0).act(world);
        long wolfCount = world.getEntities().keySet().stream()
                .filter(Wolf.class::isInstance)
                .count();

        assertEquals(4, wolfCount); // Der bliver lavet 2 ulve ad gangen
    }

    // K2-3a (2)
    @Test
    void wolfPacksFight1() {
        World world = new World(2);
        Location location_1 = new Location(0, 0); 
        Location location_2 = new Location(1, 0);
        WolfPack pack_1 = new WolfPack(1);
        WolfPack pack_2 = new WolfPack(1);

        Wolf wolf_1 = pack_1.getAlphaWolfFromPack();
        Wolf wolf_2 = pack_2.getAlphaWolfFromPack();

        world.setTile(location_1, wolf_1);
        world.setTile(location_2, wolf_2);

        wolf_1.act(world);

        long wolfCount = world.getEntities().keySet().stream()
                .filter(Wolf.class::isInstance)
                .count();

        assertEquals(1, wolfCount);
    }

    // K2-3a (3)
    @Test
    void wolfPacksFight2() {
        World world = new World(2);
        Location location_1 = new Location(0, 0); 
        Location location_2 = new Location(1, 0);
        WolfPack pack_1 = new WolfPack(1);
        WolfPack pack_2 = new WolfPack(1);

        Wolf wolf_1 = pack_1.getAlphaWolfFromPack();
        Wolf wolf_2 = pack_2.getAlphaWolfFromPack();

        world.setTile(location_1, wolf_1);
        world.setTile(location_2, wolf_2);

        wolf_1.setEnergy(10);
        wolf_1.act(world);

        assertFalse(world.contains(wolf_1));
        assertTrue(world.contains(wolf_2));
    }

    // K2-4a
    @Test
    void inputPlacesBearOnMap() throws FileNotFoundException {
        Input input = new Input("t2-4a.txt");
        input.readFromFile();

        World world = new World(input.getWorldSize());
        input.loadEntities(world);

        long bearCount = world.getEntities().keySet().stream()
                .filter(Bear.class::isInstance)
                .count();

        assertEquals(1, bearCount);
        for (Map.Entry<Object, Location> entry : world.getEntities().entrySet()) {
            if (entry.getKey() instanceof Bear) {
                assertNotNull(entry.getValue(), "Loaded rabbits should be placed on the map");
                
            }
        }
        assertTrue(world.getTile(new Location(3, 5)) instanceof Bear);
    }

    // K2-4b (1)
    @Test 
    void bearHuntingWolf() {
        World world = new World(3);
        Location bear_location = new Location(1, 1);
        Bear bear = new Bear(new Location(0, 0));
        Location wolf_location = new Location(2, 2);
        WolfPack pack = new WolfPack(1);
        Wolf wolf = pack.getAlphaWolfFromPack();
        world.setTile(bear_location, bear);
        world.setTile(wolf_location, wolf);

        bear.act(world); // Tired to sleeping
        bear.act(world); // Sleeping to awake
        bear.act(world); // Hunt
        assertFalse(world.contains(wolf));
    }

    // K2-4b (2)
    @Test 
    void bearHuntingRabbit() {
        World world = new World(3);
        Location bear_location = new Location(1, 1);
        Bear bear = new Bear(new Location(0, 0));
        Location rabbit_location = new Location(2, 2);
        Rabbit rabbit = new Rabbit();
        world.setTile(bear_location, bear);
        world.setTile(rabbit_location, rabbit);

        bear.act(world); // Tired to sleeping
        bear.act(world); // Sleeping to awake
        bear.act(world); // Hunt
        assertFalse(world.contains(rabbit));
    }

    // K2-4b (3)
    @Test
    void bearMovesTowardPreyInsideItsTerritory() {
        World world = new World(4);
        Location bearLocation = new Location(0, 0);
        Location center = new Location(1, 0);
        Location rabbitLocation = new Location(2, 0);
        Bear bear = new Bear(center);
        Rabbit rabbit = new Rabbit();
        world.setTile(bearLocation, bear);
        world.setTile(rabbitLocation, rabbit);
        world.setDay();

        bear.act(world);
        bear.act(world);
        bear.act(world);

        assertTrue(world.contains(rabbit));
        assertEquals(center, world.getLocation(bear));

        bear.act(world);

        assertFalse(world.contains(rabbit));
        assertEquals(rabbitLocation, world.getLocation(bear));
    }

    // K2-5a
    @Test 
    void bearTerritorial() {
        World world = new World(5);
        Bear bear = new Bear(new Location(2, 2));
        world.setTile(new Location(1, 1), bear);

        bear.act(world); // Tired to sleeping
        bear.act(world); // Sleeping to awake

        int counter_outside_territory = 0;
        for (int i = 0; i < 90; i++) { // Dies of hunger at i = 97
            bear.act(world);
            if (Helpers.getDistance(bear.getCenter(), world.getLocation(bear)) > 1) counter_outside_territory++;
        }

        assertTrue(counter_outside_territory == 0);
    }

    // K2-6a (1)
    @Test 
    void bearEatBerry() {
        World world = new World(3);
        Bear bear = new Bear(new Location(0, 0));
        Location bear_location = new Location(1, 1);
        world.setTile(bear_location, bear);

        // Bear dies without food
        for (int i = 0; i < 100; i++) {
            bear.act(world);
        }
        assertFalse(world.contains(bear));
        
        if (!world.isTileEmpty(bear_location)) world.delete(world.getTile(bear_location));

        Bear berryBear = new Bear(new Location(0, 0));
        world.setTile(bear_location, berryBear);
        Berry berry = new Berry();
        world.setTile(new Location(2,2), berry);

        berryBear.act(world); // Tired to sleeping
        berryBear.act(world); // Sleeping to awake

        // Bear gets food but dies at i = 197 from old age
        for (int i = 0; i < 190; i++) { // Dies of old age at i = 198
            assertDoesNotThrow(() -> berryBear.act(world));
            berry.act(world);
        }
    }

    // K2-6a (2)
    @Test 
    void berryGrowTimeAfterEaten() {
        World world = new World(2);
        Location l = new Location(0, 0);
        Berry berry = new Berry();
        world.setTile(l, berry);

        assertTrue(berry.hasBerries());
        assertEquals(50, berry.eatBerries());
        assertFalse(berry.hasBerries());
        assertEquals(0, berry.eatBerries());
        berry.act(world);
        assertFalse(berry.hasBerries());
        berry.act(world);
        assertFalse(berry.hasBerries());
        berry.act(world);
        assertFalse(berry.hasBerries());
        berry.act(world);
        assertFalse(berry.hasBerries());
        assertEquals(0, berry.eatBerries());
        berry.act(world);
        assertTrue(berry.hasBerries());
        assertEquals(50, berry.eatBerries());
        assertFalse(berry.hasBerries());
    }
}
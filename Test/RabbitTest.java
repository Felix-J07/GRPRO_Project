import Help.Burrow;
import Help.Grass;
import Help.Input;
import Help.Rabbit;
import itumulator.world.Location;
import itumulator.world.World;
import org.junit.jupiter.api.Test;

import java.io.FileNotFoundException;
import java.util.Map;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

public class RabbitTest {
    // K1-2a
    @Test
    void inputPlacesRabbitsOnMap() throws FileNotFoundException {
        Input input = new Input("t1-2a.txt");
        input.readFromFile();

        World world = new World(input.getWorldSize());
        input.loadEntities(world);

        long rabbitCount = world.getEntities().keySet().stream()
                .filter(Rabbit.class::isInstance)
                .count();

        assertEquals(1, rabbitCount);
        for (Map.Entry<Object, Location> entry : world.getEntities().entrySet()) {
            if (entry.getKey() instanceof Rabbit) {
                assertNotNull(entry.getValue(), "Loaded rabbits should be placed on the map");
                assertSame(entry.getKey(), world.getTile(entry.getValue()));
            }
        }
    }

    // K1-2b
    @Test
    void rabbitDiesWhenItRunsOutOfEnergy() {
        World world = new World(1);
        Rabbit rabbit = new Rabbit();
        Location location = new Location(0, 0);
        world.setTile(location, rabbit);

        for (int i = 0; i < 20; i++) {
            world.setDay();
            world.setCurrentLocation(location);
            rabbit.act(world);
        }

        assertFalse(world.contains(rabbit), "A rabbit with no food should eventually die");
        assertNull(world.getTile(location));
    }

    // K1-2c
    @Test
    void rabbitEatsNearbyGrassWhenHungry() {
        World world = new World(3);
        Rabbit rabbit = new TestRabbit();
        Grass grass = new Grass();
        Location rabbitLocation = new Location(1, 1);
        Location grassLocation = new Location(1, 2);
        world.setTile(rabbitLocation, rabbit);
        world.setTile(grassLocation, grass);
        ((TestRabbit) rabbit).setEnergy(3);
        world.setDay();
        world.setCurrentLocation(rabbitLocation);

        rabbit.act(world);

        assertFalse(world.contains(grass), "The rabbit should consume the nearby grass");
    }

    //K1-2d
    @Test
    void rabbitEnergyDecreasesAsItAges() {
        World world = new World(1);
        TestRabbit rabbit = new TestRabbit();
        Location location = new Location(0, 0);
        world.setTile(location, rabbit);
        world.setDay();

        world.setCurrentLocation(location);
        rabbit.act(world);

        assertEquals(1, rabbit.age());
        assertEquals(95, rabbit.energy());
    }

    @Test
    void rabbitsCanReproduce() {
        World world = new World(5);
        TestRabbit rabbit = new TestRabbit();
        Rabbit mate = new Rabbit();
        Location rabbitLocation = new Location(2, 2);
        world.setTile(rabbitLocation, rabbit);
        world.setTile(new Location(2, 3), mate);
        rabbit.setRandomSeed(2);
        world.setDay();
        world.setCurrentLocation(rabbitLocation);

        rabbit.act(world);

        long rabbitCount = world.getEntities().keySet().stream()
                .filter(Rabbit.class::isInstance)
                .count();
        assertEquals(3, rabbitCount);
    }

    @Test
    void rabbitsCanDigAndShareBurrows() {
        World diggingWorld = new World(3);
        Rabbit diggingRabbit = new Rabbit();
        Location diggingLocation = new Location(1, 1);
        diggingWorld.setTile(diggingLocation, diggingRabbit);
        diggingWorld.setNight();
        diggingWorld.setCurrentLocation(diggingLocation);

        diggingRabbit.act(diggingWorld);

        assertInstanceOf(Burrow.class, diggingWorld.getNonBlocking(diggingLocation));
        assertTrue(diggingWorld.contains(diggingRabbit));
        assertFalse(diggingWorld.isOnTile(diggingRabbit),
                "The rabbit should sleep inside the burrow without being deleted");

        World sharedWorld = new World(4);
        Burrow burrow = new Burrow();
        Rabbit firstRabbit = new Rabbit();
        Rabbit secondRabbit = new Rabbit();
        Location burrowLocation = new Location(1, 1);
        sharedWorld.setTile(burrowLocation, burrow);
        sharedWorld.setTile(new Location(1, 2), firstRabbit);
        sharedWorld.setTile(new Location(2, 1), secondRabbit);
        sharedWorld.setNight();

        sharedWorld.setCurrentLocation(new Location(1, 2));
        firstRabbit.act(sharedWorld);
        sharedWorld.setCurrentLocation(new Location(2, 1));
        secondRabbit.act(sharedWorld);

        assertTrue(sharedWorld.contains(firstRabbit));
        assertTrue(sharedWorld.contains(secondRabbit));
        assertFalse(sharedWorld.isOnTile(firstRabbit));
        assertFalse(sharedWorld.isOnTile(secondRabbit));
        assertSame(burrow, sharedWorld.getNonBlocking(burrowLocation));
        assertEquals(1, sharedWorld.getEntities().keySet().stream()
                .filter(Burrow.class::isInstance)
                .count(), "Both rabbits should share the existing burrow");
    }

    @Test
    void rabbitSeeksNearbyBurrowAtNightAndSleepsThere() {
        World world = new World(5);
        Burrow burrow = new Burrow();
        Rabbit rabbit = new Rabbit();
        Location burrowLocation = new Location(2, 2);
        Location rabbitLocation = new Location(1, 1);
        world.setTile(burrowLocation, burrow);
        world.setTile(rabbitLocation, rabbit);
        world.setNight();
        world.setCurrentLocation(rabbitLocation);

        rabbit.act(world);

        assertTrue(world.contains(rabbit));
        assertFalse(world.isOnTile(rabbit),
                "A rabbit that reaches its burrow should be hidden there for the night");
        assertSame(burrow, world.getNonBlocking(burrowLocation));
    }

    private static class TestRabbit extends Rabbit {
        int age() {
            return age;
        }

        int energy() {
            return energy;
        }

        void setEnergy(int energy) {
            this.energy = energy;
        }

        void setRandomSeed(long seed) {
            random = new Random(seed);
        }
    }
}

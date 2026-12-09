import Help.*;

import static org.junit.jupiter.api.Assertions.*;

import java.io.File;
import java.io.FileNotFoundException;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import itumulator.world.Location;
import itumulator.world.World;

public class CarcassTest {
    private World world;

    @BeforeEach
    void setUp() {
        world = new World(5);
    }

    private int countCarcasses() {
        int count = 0;
        for (Object entity : world.getEntities().keySet()) {
            if (entity instanceof Carcass) count++;
        }
        return count;
    }

    // ---------- K3-1a ----------

    @Test
    void carcassesFromInputFileArePlacedOnMap() throws FileNotFoundException {
        Input input = new Input("t3-1a.txt");
        input.readFromFile();

        world = new World(input.getWorldSize());
        input.loadEntities(world);

        int carcasses = countCarcasses();
        assertTrue(carcasses >= 2 && carcasses <= 5);
    }

    // ---------- K3-1b ----------

    @Test
    void deadAnimalLeavesCarcassOnItsTile() {
        Location location = new Location(2, 2);
        TestRabbit rabbit = new TestRabbit();
        world.setTile(location, rabbit);

        rabbit.death(world);

        assertFalse(world.contains(rabbit));
        assertTrue(world.getTile(location) instanceof Carcass);
    }

    @Test
    void wolfKillsRabbitFirstAndEatsCarcass() {
        Location wolfLocation = new Location(2, 2);
        Location rabbitLocation = new Location(2, 3);

        Wolf wolf = new WolfPack(1).getAlphaWolfFromPack();
        world.setTile(wolfLocation, wolf);
        world.setTile(rabbitLocation, new Rabbit());
        int energyBefore = wolf.getEnergy();

        wolf.huntFood(world);
        assertTrue(energyBefore < wolf.getEnergy());
        assertTrue(!(world.getTile(rabbitLocation) instanceof Carcass));
    }

    @Test
    void bearEatsCarcass() {
        Location bearLocation = new Location(2, 2);
        Location carcassLocation = new Location(2, 3);

        TestBear bear = new TestBear(bearLocation);
        world.setTile(bearLocation, bear);
        world.setTile(carcassLocation, new Carcass(50));

        // Bjørnen får energien tilbage og lægger den selv til sin energi
        int eaten = bear.eatFromCarcass(world, carcassLocation, 10);
        assertEquals(10, eaten);

        // Ådslet er blevet mindre: der er kun 40 tilbage af de oprindelige 50
        int remaining = ((Carcass) world.getTile(carcassLocation)).eat(world, 1000);
        assertEquals(40, remaining);
    }

    // ---------- K3-1c ----------

    @Test
    void carcassDecaysAndDisappearsEvenIfNotEaten() {
        Location location = new Location(2, 2);
        Carcass carcass = new Carcass(50);
        world.setTile(location, carcass);

        carcass.act(world);
        assertTrue(world.contains(carcass));

        for (int i = 1; i < 2 * World.getTotalDayDuration(); i++) {
            carcass.act(world);
        }

        assertFalse(world.contains(carcass));
        Object tile = world.getTile(location);
        assertTrue(tile == null || tile instanceof Fungus);
    }

    @Test
    void carcassDisappearsWhenCompletelyEaten() {
        Location location = new Location(2, 2);
        Carcass carcass = new Carcass(50);
        world.setTile(location, carcass);

        assertEquals(30, carcass.eat(world, 30));
        assertTrue(world.contains(carcass));

        assertEquals(20, carcass.eat(world, 30)); // kun 20 tilbage
        assertFalse(world.contains(carcass));
    }

    private static class TestRabbit extends Rabbit {
        @Override
        public void death(World world) {
            super.death(world);
        }
    }

    private static class TestBear extends Bear {
        public TestBear(Location location) {
            super(location);
        }

        @Override
        public int eatFromCarcass(World world, Location carcass_location, int bite) {
            return super.eatFromCarcass(world, carcass_location, bite);
        }
    }
}
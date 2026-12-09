import Help.*;

import static org.junit.jupiter.api.Assertions.*;

import java.io.File;
import java.io.FileNotFoundException;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import itumulator.world.Location;
import itumulator.world.World;

public class Tema3Tests {
    // K3-1a
    @Test
    public void testCarcassesFromInputFileArePlacedOnMap() throws FileNotFoundException {
        Input input = new Input("t3-1a.txt");
        input.readFromFile();

        World world = new World(input.getWorldSize());
        input.loadEntities(world);

        int carcasses = 0;
        for (Object entity : world.getEntities().keySet()) {
            if (entity instanceof Carcass) carcasses++;
        }

        assertTrue(carcasses >= 2 && carcasses <= 5);
    }

    // K3-1b (1)
    @Test
    public void testDeadAnimalLeavesCarcassOnItsTile() {
        World world = new World(1);
        Location location = new Location(0, 0);
        TestRabbit rabbit = new TestRabbit();
        world.setTile(location, rabbit);

        rabbit.death(world);
        Object tile = world.getTile(location);
        assertFalse(world.contains(rabbit));
        assertTrue(tile instanceof Carcass);
        
        World world2 = new World(1);
        TestRabbit rabbit2 = new TestRabbit();
        world2.setTile(location, rabbit2);
        rabbit2.setEnergy(1);
        rabbit2.death(world2);
        Object tile2 = world2.getTile(location);
        assertFalse(world2.contains(rabbit2));
        assertTrue(tile2 instanceof Carcass);

        assertTrue(((Carcass) tile).getCarcassEnergy() > ((Carcass) tile2).getCarcassEnergy());
    }

    // K3-1b (2)
    @Test
    public void animalEatsCarcassAndCarcassDisappearsWhenEaten() {
        World world = new World(2);
        Location location_rabbit = new Location(0, 0);
        Location location_carcass = new Location(1, 0);
        TestRabbit rabbit = new TestRabbit();
        world.setTile(location_rabbit, rabbit);
        Carcass carcass = new Carcass(20);
        world.setTile(location_carcass, carcass);

        int biteSize = 5;
        int eaten = rabbit.eatFromCarcass(world, location_carcass, biteSize);

        assertEquals(biteSize, eaten);
        assertTrue(world.contains(carcass));
        assertEquals(15, ((Carcass) world.getTile(location_carcass)).getCarcassEnergy());

        // Eat the remaining meat
        eaten = rabbit.eatFromCarcass(world, location_carcass, 50); // Try to eat more than available
        assertEquals(15, eaten);
        assertFalse(world.contains(carcass));
    }

    // K3-1c
    @Test
    public void carcassesBreakDownOverTimeAndCanBeInfectedByFungus() {
        World world = new World(1);
        Location location = new Location(0, 0);
        Carcass carcass = new Carcass(10);
        world.setTile(location, carcass);

        // Simulate steps until the carcass disappears
        for (int i = 0; i < 2 * World.getTotalDayDuration(); i++) {
            carcass.act(world);
        }

        assertFalse(world.contains(carcass));
    }

    // K3-2a (1)
    @Test
    public void testCarcassWithFungus() {
        World world = new World(1);
        Location location = new Location(0, 0);
        Carcass carcass = new Carcass(10, true); // Create a carcass with fungus
        world.setTile(location, carcass);

        carcass.dissapear(world);

        assertFalse(world.contains(carcass));

        assertTrue(world.getTile(location) instanceof Fungus);
    }

    // K3-2a (2)
    @Test
    public void testInputFileWithCarcassAndFungus() throws FileNotFoundException {
        Input input = new Input("t3-2ab.txt");
        input.readFromFile();

        World world = new World(input.getWorldSize());
        input.loadEntities(world);

        int carcassesWithFungus = 0;
        int carcassesWithoutFungus = 0;
        for (Object entity : world.getEntities().keySet()) {
            if (entity instanceof Carcass) {
                Carcass carcass = (Carcass) entity;
                if (carcass.hasFungus()) {
                    carcassesWithFungus++;
                } else {
                    carcassesWithoutFungus++;
                }
            }
        }

        assertTrue(5 <= carcassesWithFungus && carcassesWithFungus <= 10);
        assertTrue(carcassesWithoutFungus == 4);
    }

    // K3-2b (1)
    /*K3-2b. Svampe kan kun overleve, hvis der er andre ådsler den kan sprede sig til i
nærheden. Er dette ikke tilfældet, vil svampen også dø efter lidt tid. Desto større ådslet
er, desto længere vil svampen leve efter ådslet er væk. Da svampen kan udsende
sporer, kan den række lidt længere end kun de omkringliggende pladser. */
    @Test
    public void testFungiLivesLongerInBiggerCarcass() {
        World world = new World(2);
        Location location_1 = new Location(0, 0);
        Location location_2 = new Location(1, 0);
        Carcass smallCarcass = new Carcass(5, true); // Small carcass with fungus
        Carcass largeCarcass = new Carcass(20, true); // Large carcass with fungus

        world.setTile(location_1, smallCarcass);
        smallCarcass.dissapear(world);
        assertTrue(world.getTile(location_1) instanceof Fungus);
        Fungus fungusFromSmallCarcass = (Fungus) world.getTile(location_1);

        world.setTile(location_2, largeCarcass);
        largeCarcass.dissapear(world);
        assertTrue(world.getTile(location_2) instanceof Fungus);
        Fungus fungusFromLargeCarcass = (Fungus) world.getTile(location_2);

        int stepsToDieSmall = 0;
        while (world.contains(fungusFromSmallCarcass)) {
            fungusFromSmallCarcass.act(world);
            stepsToDieSmall++;
        }

        int stepsToDieLarge = 0;
        while (world.contains(fungusFromLargeCarcass)) {
            fungusFromLargeCarcass.act(world);
            stepsToDieLarge++;
        }

        assertTrue(stepsToDieLarge > stepsToDieSmall);
    }

    // K3-2b (2)
    @Test
    public void testFungiCanInfectNearbyCarcass() {
        World world = new World(3);
        Location location_carcass = new Location(1, 1);
        Location location_nearby_carcass = new Location(1, 2);
        Carcass carcass = new Carcass(40, true); // Carcass with fungus
        Carcass nearbyCarcass = new Carcass(10); // Nearby carcass without fungus

        world.setTile(location_carcass, carcass);
        world.setTile(location_nearby_carcass, nearbyCarcass);

        carcass.dissapear(world); // This will leave fungus on the tile

        if (world.getTile(location_carcass) instanceof Fungus) {
            Fungus fungus = (Fungus) world.getTile(location_carcass);
            while (world.contains(fungus) && !nearbyCarcass.hasFungus()) {
                fungus.act(world); // This should attempt to infect the nearby carcass
            }
        }

        assertTrue(nearbyCarcass.hasFungus());

        nearbyCarcass.dissapear(world);

        assertTrue(world.getTile(location_nearby_carcass) instanceof Fungus);
    }


    public static class TestRabbit extends Rabbit {
        @Override
        public void death(World world) {
            super.death(world);
        }

        public void setEnergy(int energy) {
            this.energy = energy;
        }

        @Override
        public int eatFromCarcass(World world, Location carcass_location, int bite) {
            return super.eatFromCarcass(world, carcass_location, bite);
        }
    }
}
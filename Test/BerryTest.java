import Help.Berry;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import itumulator.world.World;

public class BerryTest {
    private Berry berry;
    private World world;

    @BeforeEach
    void setUp() {
        berry = new Berry();
        world = new World(15); // Fra t2-6a.txt
    }

    @Test
    void eatingGivesEnergyAndRemovesBerries() {
       int energy = berry.eatBerries();
       assertFalse(berry.hasBerries());
       assertEquals(50, energy);
    }

    @Test
    void eatingFromEmptyBushGivesNoEnergy() {
        berry.eatBerries();
        //Eat from same bush again
        assertEquals(0, berry.eatBerries());
    }

    @Test
    void berriesDoNotRegrowImmediately() {
        berry.eatBerries();
        berry.act(world);
        assertFalse(berry.hasBerries());
    }

    @Test
    void berriesRegrowAfterRegrowTime() {
        berry.eatBerries();
        assertFalse(berry.hasBerries());
        for (int i = 0; i < 5; i++) {
            berry.act(world);
        }
        assertTrue(berry.hasBerries());
    }

    @Test
    void bushCanBeEatenFromAgainAfterRegrowth() {
        berry.eatBerries();
        for (int i = 0; i < 5; i++) {
            berry.act(world);
        }
        assertEquals(50, berry.eatBerries());
    }
}
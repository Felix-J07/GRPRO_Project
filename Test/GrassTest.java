import Help.Grass;
import Help.Helpers;
import Help.Input;
import Help.Rabbit;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

import java.io.FileNotFoundException;
import java.util.Map;

import org.junit.jupiter.api.*;
import itumulator.world.*;

public class GrassTest {
    // K1-1a
    @Test 
    public void inputPlacesGrassOnTheMap() throws FileNotFoundException {
        Input input = new Input("t1-1a.txt");
        input.readFromFile();

        World world = new World(input.getWorldSize());
        input.loadEntities(world);

        long grassCount = world.getEntities().keySet().stream()
                .filter(Grass.class::isInstance)
                .count();

        assertEquals(3, grassCount);

        for (Map.Entry<Object, Location> entry : world.getEntities().entrySet()) {
            if (entry.getKey() instanceof Grass) {
                assertNotNull(entry.getValue(), "Loaded grass should be placed on the map");
            }
        }
    }
    
    // K1-1b
    @Test 
    public void spreadTest() {
        World w = new World(2);
        Grass g = new Grass();
        Location startLocation = new Location(1,1);
        w.setTile(startLocation, g);

        Grass new_grass = g.spread(w);
        if(Help.Helpers.getRandomEmptySurroundingNonBlockingLocation(w, startLocation) != null) {
            Location newLocation = w.getLocation(new_grass);
            assertFalse(startLocation.equals(newLocation));
        } else {
            assertNull(new_grass);
        }

    }

    // K1-1c
    @Test 
    public void grassIsNonBlocking() {
        World w = new World(1);
        Grass g = new Grass();
        Location l = new Location(0,0);
        w.setTile(l, g);

        Rabbit r = new Rabbit();
        assertDoesNotThrow(() -> w.setTile(l, r));
    }

    @Test
    public void grassSpreadWhenNoEmptySurroundingTiles() {
        World w = new World(1);
        Grass g = new Grass();
        Location l = new Location(0,0);
        w.setTile(l, g);

        Grass new_grass = g.spread(w);
        assertNull(new_grass);
    }
}

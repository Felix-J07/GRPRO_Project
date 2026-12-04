import Help.Burrow;
import Help.Input;
import Help.Rabbit;

import static org.junit.jupiter.api.Assertions.*;

import java.io.FileNotFoundException;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import itumulator.world.Location;
import itumulator.world.World;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

//assertTrue kontrollerer om en condition er true
//assertDoesNotThrow kontrollerer om der bliver kastet en exception eller ej
//assertEqual tjekker om det ene værdi og det andet værdi er ens

//Test af krav K1-3b og K1-3a: Dyr kan stå på et kaninhul uden der sker noget.
public class BurrowTest {
    // K1-3a
    @Test
    void burrowsArePlacedRandomly() throws FileNotFoundException {

        Input input = new Input("t1-3a.txt");
        input.readFromFile();

        World world = new World(input.getWorldSize());
        input.loadEntities(world);

        long burrowCount = world.getEntities().keySet().stream()
                .filter(Burrow.class::isInstance)
                .count();

        assertEquals(1, burrowCount);
        for (Map.Entry<Object, Location> entry : world.getEntities().entrySet()) {
            if (entry.getKey() instanceof Burrow) {
                assertNotNull(entry.getValue(), "Loaded burrows should be placed on the map");
            }
        }
    }

    // K1-3b
    @Test
    void animalCanStandOnBurrow() {
        World world = new World(1);
        Burrow burrow = new Burrow();
        Rabbit rabbit = new Rabbit();
        Location location = new Location(0,0);

        world.setTile(location, burrow);

        //Må ikke kaste en exception
        assertDoesNotThrow(() -> world.setTile(location, rabbit));
    }
}

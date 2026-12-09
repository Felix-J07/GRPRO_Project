package Help;

import java.io.File;
import java.io.FileNotFoundException;
import java.util.Random;
import java.util.Scanner;
import java.util.List;
import java.util.ArrayList;

import itumulator.world.Location;
import itumulator.world.World;

/**
 * The Input class is responsible for reading and parsing input files that define the initial state of the simulation world.
 * It provides methods to read from a file, parse entity information, and load entities into the world.
 */
public class Input {
    private String[] file_names = {
        "t1-1a.txt", 
        "t1-1b.txt", 
        "t1-1c.txt", 
        "t1-2a.txt", 
        "t1-2b.txt", 
        "t1-2cde.txt", 
        "t1-2fg.txt", 
        "t1-3a.txt", 
        "t1-3b.txt", 
        "tf1-1.txt",
        "t2-1ab.txt",
        "t2-1c.txt",
        "t2-2a.txt",
        "t2-3a.txt",
        "t2-4a.txt",
        "t2-4b.txt",
        "t2-5a.txt",
        "t2-6a.txt",
        "tf2-1.txt",
        "tf2-2.txt",
        "tf2-4.txt",
        "t3-1a.txt",
        "t3-1b.txt",
        "t3-1c.txt",
        "t3-2ab.txt",
        "tf3-1a.txt",
        "tf3-2a.txt",
        "tf3-3ab.txt"
    };
    private String input_file;

    private int world_size;

    private record Entry(String name, int amount, Location center, String dead_type) {}
    private List<Entry> entities;

    private Random random = new Random();

    /**
     * Constructs an Input object that randomly selects an input file from the predefined list of file names.
     * The selected input file is printed to the console.
     */
    public Input() {
        input_file = file_names[random.nextInt(file_names.length)];
        System.out.println(input_file);
    }

    /**
     * Constructs an Input object with a specific input file.
     * @param input_file The name of the input file to use.
     */
    public Input(String input_file) {
        this.input_file = input_file;
    }

    /**
     * Reads the input file and parses the world size and entity information.
     * The entities are stored in a list for later loading into the world.
     * @throws FileNotFoundException if the input file cannot be found.
     */
    public void readFromFile() throws FileNotFoundException {
        File file = new File("./data/" + input_file);
        Scanner s;
        s = new Scanner(file);

        world_size = s.nextInt();
        s.nextLine();
        entities = new ArrayList<>();
        while(s.hasNext()) {
            String[] line = s.nextLine().trim().split(" ");
            Location centerLocation = null;
            if (line[0].equals("bear") && line.length == 3) {
                centerLocation = parseCoordinates(line[2]);
            }
            String dead_type = null;
            String amount_string = line[1];
            if ((line[0].equals("carcass") || line[0].equals("cordyceps")) && line.length == 3) {
                dead_type = line[1].toLowerCase();
                amount_string = line[2];
            }
            entities.add(new Entry(line[0].toLowerCase(), parseAmount(amount_string), centerLocation, dead_type));
        }
        s.close();
    }

    /**
     * Getter method for the world size.
     * @return The size of the world.
     */
    public int getWorldSize() {
        return world_size;
    }

    /**
     * Parses a string representing an amount, which can be a single number or a range (e.g., "5" or "3-7").
     * If a range is provided, a random number within that range is returned.
     * @param amount The string representing the amount.
     * @return The parsed amount as an integer.
     */
    private int parseAmount(String amount) {
        String[] amounts = amount.split("-");
        if (amounts.length > 1) {
            try {
                int min = Integer.parseInt(amounts[0]);
                int max = Integer.parseInt(amounts[1]);
                return random.nextInt(min, max+1);
            } catch (NumberFormatException e) {
                System.out.println(e.getMessage());
                return 0;
            }
        }
        else return Integer.parseInt(amounts[0]);
    }

    /**
     * Parses a string representing coordinates in the format "(x,y)" and returns a Location object.
     * @param coordinate_string The string representing the coordinates.
     * @return A Location object with the parsed x and y values, or null if parsing fails.
     */
    private Location parseCoordinates(String coordinate_string) {
        coordinate_string = coordinate_string.substring(1, coordinate_string.length()-1);
        String[] coordinate_string_split = coordinate_string.split(",");
        try {
            return new Location(Integer.parseInt(coordinate_string_split[0]), Integer.parseInt(coordinate_string_split[1]));
        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
        return null;
    }

    /**
     * Loads the parsed entities into the given world.
     * Each entity is placed in a random empty tile, or in a specified center location if provided.
     * Special handling is done for wolf packs, which are loaded as a group.
     * @param world The world into which the entities will be loaded.
     */
    public void loadEntities(World world) {
        for (Entry entry : entities) {
            if (entry.name.equals("wolf")) {
                loadWolfPack(world, entry.amount);
                continue;
            }

            for (int i = 0; i < entry.amount; i++) {
                Entity entity = entityNameToObject(world, entry.name, entry.center, entry.amount, entry.dead_type); 
                if (entity == null) continue; // Skip if the entity is a cordyceps
                Location tile;
                if (entity instanceof Bear) {
                    tile = ((Bear) entity).getCenter();
                    if (world.getTile(tile) != null) tile = Helpers.getRandomEmptyTile(world, entity.getNonBlockingStatus());
                }
                else {
                    tile = Helpers.getRandomEmptyTile(world, entity.getNonBlockingStatus());
                }
                
                if (tile == null) throw new RuntimeException("More entities in file than space on map");
                world.setTile(tile, entity);
            }
        }
    }

    /**
     * Loads a wolf pack into the world, placing each wolf in a random empty tile.
     * @param world The world into which the wolf pack will be loaded.
     * @param amount The number of wolves in the pack.
     */
    private void loadWolfPack(World world, int amount) {
        WolfPack pack = new WolfPack(amount);
        for (Wolf wolf : pack.getWolfPack()) {
            Location empty_tile = Helpers.getRandomEmptyTile(world, false);
            if (empty_tile == null) throw new RuntimeException("More entities in file than space on map");
            world.setTile(empty_tile, wolf);
        }
    }

    /**
     * Converts an entity string name to its corresponding object.
     * @param world The world in which the entity will exist.
     * @param name The name of the entity.
     * @param center The center location for entities that require it (e.g., bears).
     * @param amount The amount of the entity to create (used for wolf packs).
     * @param dead_type The type of the dead entity (used for carcasses and cordyceps).
     * @return An instance of the corresponding entity object.
     * @throws IllegalArgumentException if the entity name is not recognized.
     */
    private Entity entityNameToObject(World world, String name, Location center, int amount, String dead_type) {
        switch (name) {
            case "rabbit":
                return new Rabbit();
            case "grass":
                return new Grass();
            case "burrow":
                return new Burrow();
            case "bear":
                if (center == null) center = Helpers.getRandomEmptyTile(world, false);
                return new Bear(center);
            case "berry":
                return new Berry();
            case "carcass":
                return new Carcass(Carcass.DEFAULT_MEAT, "fungi".equals(dead_type));
            case "cordyceps":
                return null; // Placeholder for Cordyceps entity
            default:
                throw new IllegalArgumentException("Entity name " + name + " not recognised");
        }
    }
}
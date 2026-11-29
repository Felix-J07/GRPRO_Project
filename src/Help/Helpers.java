package Help;
import itumulator.world.World;
import itumulator.world.Location;
import itumulator.executable.Program;
import itumulator.world.Location;
import java.util.*;

public class Helpers {
    public static Set<Location> getAllTiles(int worldSize) {
        Set<Location> tile = new HashSet<>();
        for(int x = 0; x < worldSize; x++) {
            for(int y=0; y < worldSize; y++) {
                tile.add(new Location(x,y));
            }
        }
        return tile;
    }

    public static Location getRandomEmptyTile(World w, boolean non_blocking) {
        int worldSize = w.getSize();
        int worldSizeSquared = worldSize*worldSize;

        Random r = new Random();

        Location location;
        do {
            if (w.getEntities().size() >= worldSizeSquared) return null;
            int randomTileX = r.nextInt(0,worldSize);
            int randomTileY = r.nextInt(0,worldSize);
            location = new Location(randomTileX, randomTileY);
        }
        while((non_blocking && w.containsNonBlocking(location)) || (!non_blocking && !w.isTileEmpty(location)));
        return location;
    }

    public static Location getRandomEmptySurroundingTile(World w, Location l) {
        Random r = new Random();
        Set<Location> neighbours = w.getEmptySurroundingTiles(l);
        List<Location> list = new ArrayList<>(neighbours);
        if (list.size() == 0) return null;
        return list.get(r.nextInt(list.size()));
    }

    public static Location getRandomEmptyTileInRadiusIncludingCenter(World w, Location l, int radius) {
        Random r = new Random();
        Set<Location> neighbours = w.getEmptySurroundingTiles(l, radius);
        neighbours.add(l);
        List<Location> list = new ArrayList<>(neighbours);
        if (list.size() == 0) return null;
        return list.get(r.nextInt(list.size()));
    }
    
    public static Queue<Location> getRoute(World world, Location from, Location to, int steps) {
        Queue<Location> route = new LinkedList<>();
        if (from.equals(to)) return route;
        Location next = new Location(from.getX(), from.getY());
        // int to_x = to.getX();
        // int to_y = to.getY();
        
        for (int i = 0; i < steps && (next.getX() != to.getX() || next.getY() != to.getY()); i++) {
            /*
            int x_distance = to_x - next.getX();
            int y_distance = to_y - next.getY();
            
            int tmp_x = 0;
            int tmp_y = 0;
            if (x_distance < 0) tmp_x = -1;
            else if (x_distance > 0) tmp_x = 1;

            if (y_distance < 0) tmp_y = -1;
            else if (y_distance > 0) tmp_y = 1;

            Location tmp = new Location(tmp_x + next.getX(), tmp_y + next.getY());
            if (!world.isTileEmpty(tmp)) return route;
            */
            Location tmp = getNextTile(world, next, to);
            if (tmp == null) return route;

            next = tmp;
            route.add(next);

            if (to.equals(tmp)) return route;
        }

        return route;
    }

    public static Location getNextTile(World world, Location from, Location to) {
        int x_distance = to.getX() - from.getX();
            int y_distance = to.getY() - from.getY();
            
            int tmp_x = 0;
            int tmp_y = 0;
            if (x_distance < 0) tmp_x = -1;
            else if (x_distance > 0) tmp_x = 1;

            if (y_distance < 0) tmp_y = -1;
            else if (y_distance > 0) tmp_y = 1;

            Location tmp = new Location(tmp_x + from.getX(), tmp_y + from.getY());
            if (!world.isTileEmpty(tmp)) return null;

            return tmp;
    }

    public static Location getRandomNearbyOfType(World world, Location location, Class<?> type, boolean non_blocking, boolean want_empty_tile, int radius) {
        Set<Location> neighbours = world.getSurroundingTiles(location, radius);
        List<Location> list = new ArrayList<>();
        for (Location current : neighbours) {
            if (want_empty_tile && !world.isTileEmpty(current)) continue;
            if (non_blocking) {
                if (type.isInstance(world.getNonBlocking(current))) list.add(current);
            } else {
                if (type.isInstance(world.getTile(current))) list.add(current);
            }
        }
        if (list.isEmpty()) return null;
        Random random = new Random();
        Location item = list.get(random.nextInt(list.size()));
        
        return item;
    }

    public static Location getRandomNearbyOfType(World world, Location location, Class<?> type, boolean non_blocking, boolean want_empty_tile) {
        return getRandomNearbyOfType(world, location, type, non_blocking, want_empty_tile, 1);
    }

    // Not very optimized
    public static Location getNearestOfType(World world, Location location, Class<?> type, boolean non_blocking, boolean want_empty_tile, int max_radius) {
        for (int radius = 1; radius <= max_radius; radius++) {
            Location object_location = getRandomNearbyOfType(world, location, type, non_blocking, want_empty_tile, radius);
            if (object_location != null) return object_location;
        }
        return null;
    }

    public static Location getRandomEmptySurroundingNonBlockingLocation(World world, Location location) {
        Set<Location> neighbours = world.getSurroundingTiles(location);
        List<Location> list = new ArrayList<>(neighbours);
        
        Location neighbour = null;
        Random random = new Random();
        for (int i = 0; i < 20; i++) {
            neighbour = list.get(random.nextInt(list.size()));
            if (!world.containsNonBlocking(neighbour)) return neighbour;
        }
        return null;
    }

    public static int getDistance(Location from, Location to) {
        if (from == null || to == null) {
            throw new IllegalArgumentException("Locations cannot be null");
        }

        int x_difference = Math.abs(to.getX() - from.getX());
        int y_difference = Math.abs(to.getY() - from.getY());

        return Math.max(x_difference, y_difference);
    }
}

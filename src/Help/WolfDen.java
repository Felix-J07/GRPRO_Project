package Help;

import java.awt.Color;
import java.util.*;
import itumulator.world.*;
import itumulator.executable.DisplayInformation;
import itumulator.executable.DynamicDisplayInformationProvider;

public class WolfDen implements NonBlocking, DynamicDisplayInformationProvider {
    private final WolfPack pack;
    private final Location location;
    private final List<Wolf> inside = new ArrayList<>();
    private boolean bredTonight = false;

    public WolfDen(WolfPack pack, Location location) {
        this.pack = pack;
        this.location = location;
    }

    public void enter(World world, Wolf wolf) {
        if(inside.isEmpty()) bredTonight = false; // hvis hulen er tom, må det være ny nat, og bredTonight resettes.. Hvis alle pladser omkring hulen er optaget, når en ulv ikke ud, og han kan blive inde til det er nat igen. i dette tilfælde vil "bred tonight" ikke nulstilles, hvilket jeg synes er fint pga overpopulation (ulven kunne jo ikke komme ud. Population control nødvendigt).
        inside.add(wolf);
        world.remove(wolf);
    }

    public void leave(World world, Wolf wolf) {
        Location exit = Helpers.getRandomEmptySurroundingTile(world, location);   

        if (exit == null) {                                                         
            List<Location> wider = new ArrayList<>(world.getEmptySurroundingTiles(location, 2));
            if (wider.isEmpty()) return;                                           
            exit = wider.get(new Random().nextInt(wider.size()));               
        }

        world.setTile(exit, wolf);
        inside.remove(wolf);
    }
    

    public void boomBoomPow(World world) {
        if(inside.size() < 2 || bredTonight) return;
        bredTonight = true;
        for(int i = 0; i < 2; i++) {
            Wolf pup = pack.createWolf();
            world.add(pup);
            inside.add(pup);
        }
    }

    public Location getLocation() {
        return location;
    }
    
    public void removeWolf(Wolf wolf) {
        inside.remove(wolf);   
    }

    public List<Wolf> getWolvesInside() {
        return inside;
    }



     @Override
    public DisplayInformation getInformation() {
        return new DisplayInformation(Color.YELLOW, "hole");   
    }
}
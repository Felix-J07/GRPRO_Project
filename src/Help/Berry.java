package Help;

import itumulator.executable.DisplayInformation;
import itumulator.executable.DynamicDisplayInformationProvider;
import itumulator.simulator.Actor;
import itumulator.world.World;
import java.util.Random;

import java.awt.Color;

/**
 * The Berry class represents a bush that can have berries. 
 * It implements the Actor, DynamicDisplayInformationProvider, and Entity interfaces.
 */
public class Berry implements Actor, DynamicDisplayInformationProvider, Entity {
    private boolean hasBerries;
    private int stepsSinceEaten;
    private int regrowTime;
    private int energyValue;

    /**
     * Initializes a new Berry object with default values.
     * The bush starts with berries, and it takes 5 steps for the berries to regrow after being eaten.
     * The energy value of the berries is set to 50.
     */
    public Berry() {
        Random r = new Random();
        this.hasBerries = true;
        this.stepsSinceEaten = 0;
        this.regrowTime = 5;
        this.energyValue = 50;
    }

    /**
     * The act method is called on each simulation step.
     * It checks if the bush has berries. If not, it increments the stepsSinceEaten counter.
     * Once the counter reaches the regrowTime, the bush regrows its berries.
     * @param world The world in which the bush exists.
     */
    @Override
    public void act(World world) {
        if (!hasBerries) {
            stepsSinceEaten++;
            if (stepsSinceEaten >= regrowTime) {
                hasBerries = true;
                stepsSinceEaten = 0;
            }
        }
    }

    /**
     * Removes berries from the bush (if it has berries) and returns the energy value.
     * @return The energy value of the berries, or 0 if the bush has no berries.
     */
    public int eatBerries() {
        if (!hasBerries) {
            return 0;
        } else {
            hasBerries = false;
            stepsSinceEaten = 0;
            return energyValue;
        }
    }

    /**
     * Getter method for checking if the bush has berries.
     * @return true if the bush has berries, false otherwise.
     */
    public boolean hasBerries() {
        return hasBerries;
    }

    /**
     * Returns the non-blocking status of the entity.
     * This method is used to determine if the entity is non-blocking.
     * @return false, as bushes are blocking entities in the simulation.
     * @see itumulator.simulator.Actor#getNonBlockingStatus()
     */
    @Override 
    public boolean getNonBlockingStatus() {
        return false;
    }

    /**
     * Provides display information for the bush, including its color and image key.
     * The image key changes based on whether the bush has berries or not.
     * @return A DisplayInformation object containing the color and image key of the bush.
     */
    @Override
    public DisplayInformation getInformation() {
        String image_key;
        if (hasBerries) {
            image_key = "bush-berries";
        } else {
            image_key = "bush";
        }
        return new DisplayInformation(Color.PINK, image_key);
    }
}
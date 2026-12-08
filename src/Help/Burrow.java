package Help;

import itumulator.world.NonBlocking;

/**
 * The Burrow class represents a burrow in the simulation.
 * It implements the NonBlocking and Entity interfaces.
 */
public class Burrow implements NonBlocking, Entity {
    /**
     * Returns the non-blocking status of the entity.
     * This method is used to determine if the entity is non-blocking.
     * @return true as burrows implement the NonBlocking interface.
     * @see itumulator.simulator.Actor#getNonBlockingStatus()
     */
    @Override
    public boolean getNonBlockingStatus() {
        return true;
    }
}

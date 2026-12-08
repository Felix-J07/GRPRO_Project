package Help;

/**
 * The Entity interface represents a basic entity in the simulation.
 * It provides a method to determine if the entity is non-blocking, 
 * to determine if it does or does not obstruct movement in the simulation.
 */
public interface Entity {
    /**
     * Returns the non-blocking status of the entity.
     * This method is used to determine if the entity is non-blocking.
     * @return true if the entity is non-blocking, false otherwise.
     */
    public boolean getNonBlockingStatus();
}

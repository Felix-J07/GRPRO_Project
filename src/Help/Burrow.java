package Help;

import itumulator.world.NonBlocking;

public class Burrow implements NonBlocking, Entity {
    @Override
    public boolean getNonBlockingStatus() {
        return false;
    }
}

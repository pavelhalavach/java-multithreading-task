package org.example.logistics.state;

import org.example.logistics.entity.Van;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class FinishedState implements VanState {

    private static final Logger LOGGER = LogManager.getLogger(FinishedState.class);

    @Override
    public void handle(Van van) {
        LOGGER.info("Van {} ({} {}) finished and left the base",
                van.getId(), van.getCargoType(), van.getOperationType());
    }

    @Override
    public boolean isFinal() {
        return true;
    }
}

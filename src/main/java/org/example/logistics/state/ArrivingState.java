package org.example.logistics.state;

import org.example.logistics.entity.Van;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.concurrent.TimeUnit;

public class ArrivingState implements VanState {

    private static final Logger LOGGER = LogManager.getLogger(ArrivingState.class);

    @Override
    public void handle(Van van) throws InterruptedException {
        TimeUnit.MILLISECONDS.sleep(van.getArrivalDelayMs());
        LOGGER.info("Van {} ({} {}, {} units) arrived at the base",
                van.getId(), van.getCargoType(), van.getOperationType(), van.getVolume());
        van.changeState(new WaitingState());
    }

    @Override
    public boolean isFinal() {
        return false;
    }
}

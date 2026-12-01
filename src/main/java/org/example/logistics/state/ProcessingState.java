package org.example.logistics.state;

import org.example.logistics.base.LogisticsBase;
import org.example.logistics.entity.Van;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.concurrent.TimeUnit;

public class ProcessingState implements VanState {

    private static final Logger LOGGER = LogManager.getLogger(ProcessingState.class);
    private static final long TIME_PER_UNIT_MS = 50;

    @Override
    public void handle(Van van) throws InterruptedException {
        LogisticsBase base = LogisticsBase.getInstance();
        long durationMs = van.getVolume() * TIME_PER_UNIT_MS;
        try {
            LOGGER.info("Van {} started {} of {} units ({}), takes {} ms",
                    van.getId(), van.getOperationType(), van.getVolume(), van.getCargoType(), durationMs);
            TimeUnit.MILLISECONDS.sleep(durationMs);
        } finally {
            base.leave();
        }
        van.changeState(new FinishedState());
    }

    @Override
    public boolean isFinal() {
        return false;
    }
}

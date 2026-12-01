package org.example.logistics.entity;

import org.example.logistics.state.ArrivingState;
import org.example.logistics.state.VanState;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.concurrent.Callable;

public class Van implements Callable<Integer> {

    private static final Logger LOGGER = LogManager.getLogger(Van.class);

    private final int id;
    private final OperationType operationType;
    private final CargoType cargoType;
    private final int volume;
    private final long arrivalDelayMs;

    private VanState state = new ArrivingState();

    public Van(int id, OperationType operationType, CargoType cargoType, int volume, long arrivalDelayMs) {
        this.id = id;
        this.operationType = operationType;
        this.cargoType = cargoType;
        this.volume = volume;
        this.arrivalDelayMs = arrivalDelayMs;
    }

    @Override
    public Integer call() throws InterruptedException {
        String originalThreadName = Thread.currentThread().getName();
        Thread.currentThread().setName("van-" + id);
        try {
            VanState current;
            do {
                current = state;
                current.handle(this);
            } while (!current.isFinal());
            return id;
        } finally {
            Thread.currentThread().setName(originalThreadName);
        }
    }

    public void changeState(VanState newState) {
        VanState old = state;
        state = newState;
        LOGGER.debug("Van {} state: {} -> {}",
                id, old.getClass().getSimpleName(), newState.getClass().getSimpleName());
    }

    public int getId() {
        return id;
    }

    public OperationType getOperationType() {
        return operationType;
    }

    public CargoType getCargoType() {
        return cargoType;
    }

    public boolean isUrgent() {
        return cargoType == CargoType.URGENT;
    }

    public int getVolume() {
        return volume;
    }

    public long getArrivalDelayMs() {
        return arrivalDelayMs;
    }
}

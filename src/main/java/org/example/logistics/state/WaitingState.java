package org.example.logistics.state;

import org.example.logistics.base.LogisticsBase;
import org.example.logistics.entity.Van;

public class WaitingState implements VanState {

    @Override
    public void handle(Van van) throws InterruptedException {
        LogisticsBase.getInstance().enter(van.getId(), van.isUrgent());
        van.changeState(new ProcessingState());
    }

    @Override
    public boolean isFinal() {
        return false;
    }
}

package com.logistics.state;

import com.logistics.base.LogisticsBase;
import com.logistics.entity.Van;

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

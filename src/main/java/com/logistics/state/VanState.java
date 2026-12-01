package com.logistics.state;

import com.logistics.entity.Van;

public interface VanState {

    void handle(Van van) throws InterruptedException;

    boolean isFinal();
}

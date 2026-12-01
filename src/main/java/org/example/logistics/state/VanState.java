package org.example.logistics.state;

import org.example.logistics.entity.Van;

public interface VanState {

    void handle(Van van) throws InterruptedException;

    boolean isFinal();
}

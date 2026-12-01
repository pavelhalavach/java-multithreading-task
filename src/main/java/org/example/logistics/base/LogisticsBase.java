package org.example.logistics.base;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.concurrent.atomic.AtomicReference;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.ReentrantLock;

public final class LogisticsBase {

    private static final Logger LOGGER = LogManager.getLogger(LogisticsBase.class);
    private static final int TERMINAL_COUNT = 10;

    private static final AtomicReference<LogisticsBase> INSTANCE = new AtomicReference<>();
    private static final ReentrantLock INSTANCE_LOCK = new ReentrantLock();

    private final ReentrantLock lock = new ReentrantLock();
    private final Condition urgentQueue = lock.newCondition();
    private final Condition regularQueue = lock.newCondition();
    private final int terminalCount;
    private int freeTerminals;
    private int urgentWaiting;

    LogisticsBase(int terminalCount) {
        this.terminalCount = terminalCount;
        this.freeTerminals = terminalCount;
        LOGGER.info("Logistics base created: {} terminals", terminalCount);
    }

    public static LogisticsBase getInstance() {
        LogisticsBase base = INSTANCE.get();
        if (base == null) {
            INSTANCE_LOCK.lock();
            try {
                base = INSTANCE.get();
                if (base == null) {
                    base = new LogisticsBase(TERMINAL_COUNT);
                    INSTANCE.set(base);
                }
            } finally {
                INSTANCE_LOCK.unlock();
            }
        }
        return base;
    }

    public int getTerminalCount() {
        return terminalCount;
    }

    public void enter(int vanId, boolean urgent) throws InterruptedException {
        lock.lock();
        try {
            if (urgent) {
                waitAsUrgent(vanId);
            } else {
                waitAsRegular(vanId);
            }
            freeTerminals--;
            LOGGER.info("Van {} ({}) entered the base", vanId, label(urgent));
        } finally {
            lock.unlock();
        }
    }

    public void leave() {
        lock.lock();
        try {
            if (freeTerminals >= terminalCount) {
                LOGGER.warn("All terminals are already free, duplicate release ignored");
                return;
            }
            freeTerminals++;
            LOGGER.debug("Terminal released");
            wakeNext();
        } finally {
            lock.unlock();
        }
    }

    private void waitAsUrgent(int vanId) throws InterruptedException {
        urgentWaiting++;
        try {
            if (freeTerminals == 0) {
                LOGGER.info("Van {} ({}) waits outside", vanId, label(true));
            }
            while (freeTerminals == 0) {
                urgentQueue.await();
            }
        } catch (InterruptedException e) {
            LOGGER.error("Van {} was interrupted while waiting", vanId);
            throw e;
        } finally {
            urgentWaiting--;
            wakeNext();
        }
    }

    private void waitAsRegular(int vanId) throws InterruptedException {
        if (freeTerminals == 0 || urgentWaiting > 0) {
            LOGGER.info("Van {} ({}) waits outside", vanId, label(false));
        }
        try {
            while (freeTerminals == 0 || urgentWaiting > 0) {
                regularQueue.await();
            }
        } catch (InterruptedException e) {
            LOGGER.error("Van {} was interrupted while waiting", vanId);
            wakeNext();
            throw e;
        }
    }

    private void wakeNext() {
        if (freeTerminals == 0) {
            return;
        }
        if (urgentWaiting > 0) {
            urgentQueue.signal();
        } else {
            regularQueue.signal();
        }
    }

    private static String label(boolean urgent) {
        return urgent ? "URGENT" : "REGULAR";
    }
}

package org.example.logistics;

import org.example.logistics.base.LogisticsBase;
import org.example.logistics.entity.Van;
import org.example.logistics.parser.VanParser;
import org.example.logistics.parser.impl.VanParserImpl;
import org.example.logistics.reader.TextReader;
import org.example.logistics.reader.impl.TextReaderImpl;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

public final class Main {

    private static final Logger LOGGER = LogManager.getLogger(Main.class);
    private static final String VANS_FILE = "vans500.txt";
    private static final long VAN_TIMEOUT_SECONDS = 60;

    private Main() {
    }

    public static void main(String[] args) {
        TextReader reader = new TextReaderImpl();
        VanParser parser = new VanParserImpl();

        LogisticsBase base;
        List<Van> vans;
        try {
            base = LogisticsBase.getInstance();
            vans = parser.parse(reader.readLines(VANS_FILE));
        } catch (IOException | RuntimeException e) {
            LOGGER.error("Cannot start simulation", e);
            return;
        }
        if (vans.isEmpty()) {
            LOGGER.warn("No vans in the data file, nothing to do");
            return;
        }
        LOGGER.info("Starting simulation: {} vans, {} terminals", vans.size(), base.getTerminalCount());

        ExecutorService executor = Executors.newFixedThreadPool(vans.size());
        List<Future<Integer>> futures = new ArrayList<>();
        for (Van van : vans) {
            futures.add(executor.submit(van));
        }
        executor.shutdown();

        int served = 0;
        for (Future<Integer> future : futures) {
            try {
                int vanId = future.get(VAN_TIMEOUT_SECONDS, TimeUnit.SECONDS);
                LOGGER.info("Van {} served", vanId);
                served++;
            } catch (ExecutionException e) {
                LOGGER.error("Van failed", e.getCause());
            } catch (TimeoutException e) {
                LOGGER.error("A van did not finish in {} s, stopping all vans", VAN_TIMEOUT_SECONDS);
                executor.shutdownNow();
                break;
            } catch (InterruptedException e) {
                LOGGER.error("Main thread was interrupted, stopping all vans", e);
                executor.shutdownNow();
                Thread.currentThread().interrupt();
                break;
            }
        }

        if (served == vans.size()) {
            LOGGER.info("All {} vans were served", served);
        } else {
            LOGGER.error("Not all vans were served: {} of {}", served, vans.size());
        }
    }
}

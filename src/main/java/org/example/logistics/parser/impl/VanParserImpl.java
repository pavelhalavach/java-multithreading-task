package org.example.logistics.parser.impl;

import org.example.logistics.entity.CargoType;
import org.example.logistics.entity.OperationType;
import org.example.logistics.entity.Van;
import org.example.logistics.parser.VanParser;

import java.util.ArrayList;
import java.util.List;

public class VanParserImpl implements VanParser {

    @Override
    public List<Van> parse(List<String> lines) {
        List<Van> vans = new ArrayList<>();
        for (String rawLine : lines) {
            String line = rawLine.trim();
            if (line.isBlank()  ) {
                continue;
            }
            String[] parts = line.split(";");
            vans.add(new Van(
                    Integer.parseInt(parts[0].trim()),
                    OperationType.valueOf(parts[1].trim()),
                    CargoType.valueOf(parts[2].trim()),
                    Integer.parseInt(parts[3].trim()),
                    Long.parseLong(parts[4].trim())));
        }
        return vans;
    }
}

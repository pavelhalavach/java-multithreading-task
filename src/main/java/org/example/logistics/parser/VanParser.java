package org.example.logistics.parser;

import org.example.logistics.entity.Van;

import java.util.List;

public interface VanParser {

    List<Van> parse(List<String> lines);
}

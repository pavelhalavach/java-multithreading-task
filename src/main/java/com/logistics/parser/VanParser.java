package com.logistics.parser;

import com.logistics.entity.Van;

import java.util.List;

public interface VanParser {

    List<Van> parse(List<String> lines);
}

package com.demo.bankdiscount.util;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.ThreadLocalRandom;

public final class OrderNoGenerator {

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");

    private OrderNoGenerator() {
    }

    public static String generate() {
        return FORMATTER.format(LocalDateTime.now()) + ThreadLocalRandom.current().nextInt(100000, 999999);
    }
}

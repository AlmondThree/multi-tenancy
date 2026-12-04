package com.multitenancy.systems.util.date;

import java.time.DateTimeException;
import java.time.LocalDateTime;

public class DateTransform {
    public DateTransform() {}

    public LocalDateTime addHour(Long amount) throws DateTimeException {
        return LocalDateTime
                .now()
                .plusHours(amount);
    }
}

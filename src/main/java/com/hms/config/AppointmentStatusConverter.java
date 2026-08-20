package com.hms.config;

import java.util.Locale;
import com.hms.entity.AppointmentStatus;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter
public class AppointmentStatusConverter implements AttributeConverter<AppointmentStatus, String> {
    @Override
    public String convertToDatabaseColumn(AppointmentStatus status) {
        return status == null ? AppointmentStatus.PENDING.name() : status.name();
    }

    @Override
    public AppointmentStatus convertToEntityAttribute(String value) {
        if (value == null || value.isBlank()) return AppointmentStatus.PENDING;
        return AppointmentStatus.valueOf(value.trim().replace(' ', '_').toUpperCase(Locale.ROOT));
    }
}

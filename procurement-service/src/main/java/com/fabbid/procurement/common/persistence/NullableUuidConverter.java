package com.fabbid.procurement.common.persistence;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import java.util.UUID;

/**
 * EclipseLink 4.0.5's default UUID converter cannot read SQL NULL; PostgreSQL returns native UUID values.
 */
@Converter
public class NullableUuidConverter implements AttributeConverter<UUID, UUID> {
  public UUID convertToDatabaseColumn(UUID value) {
    return value;
  }

  public UUID convertToEntityAttribute(UUID value) {
    return value;
  }
}

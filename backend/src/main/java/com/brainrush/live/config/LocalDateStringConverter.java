package com.brainrush.live.config;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import java.time.LocalDate;
import java.time.Instant;
import java.time.ZoneOffset;

@Converter(autoApply=true)
public class LocalDateStringConverter implements AttributeConverter<LocalDate,String> {
    @Override public String convertToDatabaseColumn(LocalDate value){return value==null?null:value.toString();}
    @Override public LocalDate convertToEntityAttribute(String value){
        if(value==null||value.isBlank())return null;
        try{return LocalDate.parse(value);}catch(Exception ignored){return Instant.ofEpochMilli(Long.parseLong(value)).atZone(ZoneOffset.UTC).toLocalDate();}
    }
}

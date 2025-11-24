//package com.spandev.dating.enums;
//
//import jakarta.persistence.AttributeConverter;
//import jakarta.persistence.Converter;
//
//@Converter(autoApply = true)
//public class SmokeConverter implements AttributeConverter<Smoke, String> {
//
//    @Override
//    public String convertToDatabaseColumn(Smoke attr) {
//
//        return attr == null ? null : attr.getCode();
//    }
//
//    @Override
//    public Smoke convertToEntityAttribute(String dbData) {
//
//        return dbData == null ? null : Smoke.fromCode(dbData);
//    }
//}

//package com.spandev.dating.enums;
//
//import jakarta.persistence.AttributeConverter;
//import jakarta.persistence.Converter;
//
//@Converter(autoApply = true)
//public class SportsConverter implements AttributeConverter<Sports, Integer> {
//
//    @Override
//    public Integer convertToDatabaseColumn(Sports attribute) {
//
//        if (attribute == null) {
//            return null;
//        }
//        return attribute.getId();
//    }
//
//    @Override
//    public Sports convertToEntityAttribute(Integer dbData) {
//
//        if (dbData == null) {
//            return null;
//        }
//        return Sports.fromId(dbData);
//    }
//}

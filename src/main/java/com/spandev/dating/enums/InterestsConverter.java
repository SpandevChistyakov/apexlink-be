//package com.spandev.dating.enums;
//
//import jakarta.persistence.AttributeConverter;
//import jakarta.persistence.Converter;
//
//@Converter(autoApply = true)
//public class InterestsConverter implements AttributeConverter<Interests, Integer> {
//
//    @Override
//    public Integer convertToDatabaseColumn(Interests attribute) {
//
//        if (attribute == null) {
//            return null;
//        }
//        return attribute.getId();
//    }
//
//    @Override
//    public Interests convertToEntityAttribute(Integer dbData) {
//
//        if (dbData == null) {
//            return null;
//        }
//        return Interests.fromId(dbData);
//    }
//}
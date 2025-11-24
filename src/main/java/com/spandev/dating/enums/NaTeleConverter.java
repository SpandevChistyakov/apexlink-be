//package com.spandev.dating.enums;
//
//import jakarta.persistence.AttributeConverter;
//import jakarta.persistence.Converter;
//
//@Converter(autoApply = true)
//public class NaTeleConverter implements AttributeConverter<NaTele, String> {
//
//    @Override
//    public String convertToDatabaseColumn(NaTele attr) {
//
//        return attr == null ? null : attr.getCode();
//    }
//
//    @Override
//    public NaTele convertToEntityAttribute(String dbData) {
//
//        return dbData == null ? null : NaTele.fromCode(dbData);
//    }
//}

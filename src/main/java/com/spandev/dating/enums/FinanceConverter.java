//package com.spandev.dating.enums;
//
//import jakarta.persistence.AttributeConverter;
//import jakarta.persistence.Converter;
//
//@Converter(autoApply = true)
//public class FinanceConverter implements AttributeConverter<Finance, String> {
//
//    @Override
//    public String convertToDatabaseColumn(Finance attr) {
//
//        return attr == null ? null : attr.getCode();
//    }
//
//    @Override
//    public Finance convertToEntityAttribute(String dbData) {
//
//        return dbData == null ? null : Finance.fromCode(dbData);
//    }
//}

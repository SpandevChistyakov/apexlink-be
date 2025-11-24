//package com.spandev.dating.enums;
//
//import com.fasterxml.jackson.annotation.JsonCreator;
//import com.fasterxml.jackson.annotation.JsonValue;
//
//public enum Finance {
//
//    LOW("LOW"),
//    LOWMIDDLE("LOWMIDDLE"),
//    MIDDLE("MIDDLE"),
//    HIMIDDLE("HIMIDDLE"),
//    HIGH("HIGH");
//
//    private final String code;
//
//    Finance(String code) {
//
//        this.code = code;
//    }
//
//    @JsonValue
//    public String getCode() {
//
//        return code;
//    }
//
//    @JsonCreator
//    public static Finance fromCode(String code) {
//
//        if (code == null) return null;
//        for (Finance l : values()) {
//            if (l.code.equalsIgnoreCase(code)) return l;
//        }
//        throw new IllegalArgumentException("Неизвестный Finance code: " + code);
//    }
//
//    @Override
//    public String toString() {
//
//        return code;
//    }
//
//}

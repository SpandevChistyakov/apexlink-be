//package com.spandev.dating.enums;
//
//import com.fasterxml.jackson.annotation.JsonCreator;
//import com.fasterxml.jackson.annotation.JsonValue;
//
//public enum Smoke {
//
//    AGAINST("AGAINST"),
//    DONTSMOKEDONTMIND("DONTSMOKEDONTMIND"),
//    SMOKESOMETIMES("SMOKESOMETIMES"),
//    SMOKEELECTRO("SMOKEELECTRO"),
//    SMOKEREGULARY("SMOKEREGULARY");
//
//    private final String code;
//
//    Smoke(String code) {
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
//    public static Smoke fromCode(String code) {
//
//        if (code == null) return null;
//        for (Smoke l : values()) {
//            if (l.code.equalsIgnoreCase(code)) return l;
//        }
//        throw new IllegalArgumentException("Неизвестный Smoke code: " + code);
//    }
//
//    @Override
//    public String toString() {
//
//        return code;
//    }
//
//}

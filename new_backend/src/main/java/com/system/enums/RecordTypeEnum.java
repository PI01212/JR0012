package com.system.enums;

import lombok.Getter;

@Getter
public enum RecordTypeEnum {

    BASIC("BASIC", "基础档案"),
    REGULAR("REGULAR", "定期记录"),
    TREATMENT("TREATMENT", "治疗记录"),
    FOLLOWUP("FOLLOWUP", "随访记录");

    private final String code;
    private final String name;

    RecordTypeEnum(String code, String name) {
        this.code = code;
        this.name = name;
    }

    /**
     * 根据code获取枚举
     */
    public static RecordTypeEnum getByCode(String code) {
        if (code == null) {
            return null;
        }
        for (RecordTypeEnum type : values()) {
            if (type.code.equalsIgnoreCase(code)) {
                return type;
            }
        }
        return null;
    }

    /**
     * 根据code获取名称
     */
    public static String getNameByCode(String code) {
        RecordTypeEnum type = getByCode(code);
        return type != null ? type.getName() : code;
    }
}
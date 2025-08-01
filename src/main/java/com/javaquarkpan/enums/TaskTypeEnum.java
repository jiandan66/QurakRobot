package com.javaquarkpan.enums;


/**
 * 返任务状态枚举
 *
 * @author huwenkang
 */
public enum TaskTypeEnum {
    /**
     * 保存
     */
    Save(1),
    /**
     * 删除
     */
    Del(2),
    /**
     * 分享
     */
    Share(0);
    private int value;

    TaskTypeEnum(int value) {
        this.value = value;
    }

    public int getValue() {
        return value;
    }
}

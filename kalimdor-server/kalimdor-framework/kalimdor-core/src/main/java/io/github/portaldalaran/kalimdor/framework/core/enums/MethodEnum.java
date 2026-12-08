package io.github.portaldalaran.kalimdor.framework.core.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import io.github.portaldalaran.kalimdor.framework.core.annotation.AccessLog;
import io.github.portaldalaran.kalimdor.framework.core.constant.MethodTypeConstants;
import io.github.portaldalaran.kalimdor.framework.core.pojo.BaseEnum;

import java.util.Arrays;

/**
 * 系统功能Enum
 * 与 {@link AccessLog}
 *
 * @author aohee@163.com
 */
public enum MethodEnum implements BaseEnum<Integer, String> {
    /**
     * 其它 other
     */
    OTHER(0, "其它"),
    GET(100, "查看"),
    PAGE(101, "分页查询"),
    LIST(102, "列表查询"),
    LIST_SIMPLE(103, "精简列表查询"),
    STATISTIC(104, "统计查询"),
    SAVE(200, ",保存"),
    SAVE_BATCH(201, "批量保存"),
    CREATE(200, ",新增"),
    CREATE_BATCH(201, "批量新增"),
    MODIFY(210, "修改"),
    MODIFY_BATCH(211, "批量修改"),
    UPDATE(210, "修改"),
    UPDATE_BATCH(211, "批量修改"),
    VERIFY(220, "校验"),
    CHECK(221, "核对"),
    GRANT(222, "授权"),
    AUDIT(223, "审批"),
    SYNC(224, "同步"),
    TRIGGER(225, "触发任务"),
    REMOVE(250, "删除"),
    REMOVE_BATCH(251, "批量删除"),
    DELETE(250, "删除"),
    DELETE_BATCH(251, "批量删除"),
    UPLOAD(300, "上传"),
    EXCEL_IMPORT(310, "导入Excel"),
    EXPORT_EXCEL(311, "导出Excel"),
    EXPORT_WORD(311, "导出Word"),
    EXPORT_PDF(311, "导出PDF"),
    LOGIN(410, "登录"),
    LOGOUT(411, "退出"),
    FORGET(412, "忘记密码");

    @EnumValue
    private final Integer code;
    private final String desc;

    MethodEnum(Integer code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    @Override
    public Integer code() {
        return this.code;
    }

    @Override
    public String desc() {
        return this.desc;
    }

    @Override
    public String getName() {
        return name();
    }

    @Override
    public Integer[] array() {
        return Arrays.stream(values()).map(MethodEnum::code).toArray(Integer[]::new);
    }
}

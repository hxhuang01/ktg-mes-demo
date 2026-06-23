package com.ktg.mes.plc.domain;

import java.io.Serializable;
import java.util.Date;

/**
 * PLC 一次采集结果(用于推送 WebSocket / MQTT)。
 *
 * @author ktg-mes
 */
public class PlcDataPoint implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 单元号(节点号) */
    private String unitNo;

    /** 命令码 */
    private String command;

    /** 起始地址 */
    private String address;

    /** 原始数据段(十六进制 ASCII) */
    private String rawValue;

    /** 解析后的数值 */
    private Long value;

    /** 采集时间 */
    private Date collectTime;

    /** 是否成功 */
    private boolean success;

    /** 错误信息(失败时) */
    private String error;

    public String getUnitNo() {
        return unitNo;
    }

    public void setUnitNo(String unitNo) {
        this.unitNo = unitNo;
    }

    public String getCommand() {
        return command;
    }

    public void setCommand(String command) {
        this.command = command;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getRawValue() {
        return rawValue;
    }

    public void setRawValue(String rawValue) {
        this.rawValue = rawValue;
    }

    public Long getValue() {
        return value;
    }

    public void setValue(Long value) {
        this.value = value;
    }

    public Date getCollectTime() {
        return collectTime;
    }

    public void setCollectTime(Date collectTime) {
        this.collectTime = collectTime;
    }

    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public String getError() {
        return error;
    }

    public void setError(String error) {
        this.error = error;
    }
}

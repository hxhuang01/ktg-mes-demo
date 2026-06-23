package com.ktg.mes.plc.service;

import com.ktg.mes.plc.domain.PlcDataPoint;

/**
 * PLC 数据采集服务。
 *
 * @author ktg-mes
 */
public interface IPlcCollectService {

    /**
     * 按默认配置执行一次采集，并推送到 WebSocket 与 MQTT。
     *
     * @return 采集结果
     */
    PlcDataPoint collectOnce();

    /**
     * 指定地址执行一次读取采集。
     *
     * @param command   命令码，如 RD
     * @param address   起始地址(4位)
     * @param wordCount 读取字数(4位)
     * @return 采集结果
     */
    PlcDataPoint collect(String command, String address, String wordCount);

    /**
     * 获取最近一次采集结果。
     *
     * @return 最近采集结果，可能为 null
     */
    PlcDataPoint getLatest();
}

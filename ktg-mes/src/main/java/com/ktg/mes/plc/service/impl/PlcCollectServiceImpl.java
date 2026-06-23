package com.ktg.mes.plc.service.impl;

import com.alibaba.fastjson.JSON;
import com.ktg.mes.plc.config.PlcMqttProperties;
import com.ktg.mes.plc.config.PlcSerialProperties;
import com.ktg.mes.plc.domain.PlcDataPoint;
import com.ktg.mes.plc.protocol.HostLinkFrame;
import com.ktg.mes.plc.protocol.HostLinkProtocol;
import com.ktg.mes.plc.serial.PlcSerialClient;
import com.ktg.mes.plc.service.IPlcCollectService;
import com.ktg.mes.websocket.MesWebSocket;
import org.eclipse.paho.client.mqttv3.MqttClient;
import org.eclipse.paho.client.mqttv3.MqttMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.util.Date;

/**
 * PLC 数据采集服务实现：
 * 组帧 → 串口收发 → 解析 → 推送 WebSocket + MQTT。
 *
 * @author ktg-mes
 */
@Service
public class PlcCollectServiceImpl implements IPlcCollectService {

    private static final Logger log = LoggerFactory.getLogger(PlcCollectServiceImpl.class);

    @Autowired
    private PlcSerialProperties serialProperties;

    @Autowired
    private PlcMqttProperties mqttProperties;

    @Autowired
    private HostLinkProtocol protocol;

    @Autowired
    private PlcSerialClient serialClient;

    @Autowired(required = false)
    private MqttClient mqttClient;

    /** 最近一次采集结果 */
    private volatile PlcDataPoint latest;

    @Override
    public PlcDataPoint collectOnce() {
        return collect(serialProperties.getReadCommand(),
                serialProperties.getReadAddress(),
                serialProperties.getReadWordCount());
    }

    @Override
    public PlcDataPoint collect(String command, String address, String wordCount) {
        PlcDataPoint point = new PlcDataPoint();
        point.setUnitNo(serialProperties.getUnitNo());
        point.setCommand(command);
        point.setAddress(address);
        point.setCollectTime(new Date());
        try {
            String frame = protocol.buildReadCommand(
                    serialProperties.getUnitNo(), command, address, wordCount);
            String response = serialClient.sendAndReceive(frame);
            HostLinkFrame parsed = protocol.parseResponse(response);

            point.setRawValue(parsed.getText());
            point.setValue(parseHexValue(parsed.getText()));
            point.setSuccess(true);
        } catch (Exception e) {
            point.setSuccess(false);
            point.setError(e.getMessage());
            log.warn("PLC 采集失败: {}", e.getMessage());
        }

        this.latest = point;
        push(point);
        return point;
    }

    @Override
    public PlcDataPoint getLatest() {
        return latest;
    }

    /**
     * 推送到 WebSocket 与 MQTT。
     */
    private void push(PlcDataPoint point) {
        String json = JSON.toJSONString(point);
        // 1. WebSocket 实时推送(复用现有 MesWebSocket)
        try {
            MesWebSocket.pushData(json);
        } catch (Exception e) {
            log.warn("WebSocket 推送失败: {}", e.getMessage());
        }
        // 2. MQTT 推送
        if (mqttProperties.isEnabled() && mqttClient != null && mqttClient.isConnected()) {
            try {
                MqttMessage message = new MqttMessage(json.getBytes(StandardCharsets.UTF_8));
                message.setQos(mqttProperties.getQos());
                mqttClient.publish(mqttProperties.getTopic(), message);
            } catch (Exception e) {
                log.warn("MQTT 推送失败: {}", e.getMessage());
            }
        }
    }

    /**
     * 把十六进制 ASCII 数据段转为数值。欧姆龙 RD 应答数据为十六进制字符。
     */
    private Long parseHexValue(String hexText) {
        if (hexText == null || hexText.trim().isEmpty()) {
            return null;
        }
        try {
            return Long.parseLong(hexText.trim(), 16);
        } catch (NumberFormatException e) {
            return null;
        }
    }
}

package com.ktg.mes.plc.config;

import org.eclipse.paho.client.mqttv3.MqttClient;
import org.eclipse.paho.client.mqttv3.MqttConnectOptions;
import org.eclipse.paho.client.mqttv3.persist.MemoryPersistence;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * MQTT 客户端配置。
 * 连接失败时仅告警、不阻断应用启动（返回未连接的 client，采集端会跳过推送）。
 *
 * @author ktg-mes
 */
@Configuration
public class MqttConfig {

    private static final Logger log = LoggerFactory.getLogger(MqttConfig.class);

    private final PlcMqttProperties properties;

    public MqttConfig(PlcMqttProperties properties) {
        this.properties = properties;
    }

    @Bean(destroyMethod = "close")
    public MqttClient mqttClient() {
        MqttClient client = null;
        try {
            client = new MqttClient(properties.getBroker(), properties.getClientId(), new MemoryPersistence());
            if (properties.isEnabled()) {
                MqttConnectOptions options = new MqttConnectOptions();
                options.setCleanSession(true);
                options.setAutomaticReconnect(true);
                options.setConnectionTimeout(10);
                options.setKeepAliveInterval(30);
                if (properties.getUsername() != null && !properties.getUsername().isEmpty()) {
                    options.setUserName(properties.getUsername());
                    options.setPassword(properties.getPassword().toCharArray());
                }
                client.connect(options);
                log.info("MQTT 已连接到 broker: {}", properties.getBroker());
            } else {
                log.info("MQTT 未启用(plc.mqtt.enabled=false)，跳过连接");
            }
        } catch (Exception e) {
            log.warn("MQTT 连接失败，将跳过 MQTT 推送：{}", e.getMessage());
        }
        return client;
    }
}

package com.ktg.mes.plc.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * MQTT 配置
 *
 * @author ktg-mes
 */
@Component
@ConfigurationProperties(prefix = "plc.mqtt")
public class PlcMqttProperties {

    /** 是否启用 MQTT 推送 */
    private boolean enabled = false;

    /** broker 地址，如 tcp://127.0.0.1:1883 */
    private String broker = "tcp://127.0.0.1:1883";

    /** 客户端ID */
    private String clientId = "ktg-mes-plc";

    /** 发布主题 */
    private String topic = "mes/plc/data";

    /** QoS 0/1/2 */
    private int qos = 1;

    /** 用户名 */
    private String username = "";

    /** 密码 */
    private String password = "";

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public String getBroker() {
        return broker;
    }

    public void setBroker(String broker) {
        this.broker = broker;
    }

    public String getClientId() {
        return clientId;
    }

    public void setClientId(String clientId) {
        this.clientId = clientId;
    }

    public String getTopic() {
        return topic;
    }

    public void setTopic(String topic) {
        this.topic = topic;
    }

    public int getQos() {
        return qos;
    }

    public void setQos(int qos) {
        this.qos = qos;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}

package com.ktg.mes.plc.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * PLC 串口参数配置
 * 对应原 .NET ComDll 的 ComSet：ComPortName/BaudRate/Parity/DataBits/StopBits
 * 默认值取自原系统 SerConfig.wjs： COM3 / 2400 / EVEN / 8 / 1
 *
 * @author ktg-mes
 */
@Component
@ConfigurationProperties(prefix = "plc.serial")
public class PlcSerialProperties {

    /** 是否启用串口采集 */
    private boolean enabled = false;

    /** 串口名，如 COM3 (Windows) 或 /dev/ttyUSB0 (Linux) */
    private String portName = "COM3";

    /** 波特率 */
    private int baudRate = 2400;

    /** 数据位 */
    private int dataBits = 8;

    /** 停止位 1 或 2 */
    private int stopBits = 1;

    /** 校验位 NONE/ODD/EVEN */
    private String parity = "EVEN";

    /** PLC 单元号(节点号)，Host Link 帧 @ 后两位 */
    private String unitNo = "00";

    /** 读取超时(ms)，替代原系统的 Thread.Sleep 硬等待 */
    private int readTimeout = 1000;

    /** 轮询周期(ms) */
    private long pollInterval = 5000;

    /** 默认读取的存储区，如 DM 区用 RD */
    private String readCommand = "RD";

    /** 默认读取起始地址(4位) */
    private String readAddress = "0000";

    /** 默认读取字数(4位)，欧姆龙以字为单位 */
    private String readWordCount = "0001";

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public String getPortName() {
        return portName;
    }

    public void setPortName(String portName) {
        this.portName = portName;
    }

    public int getBaudRate() {
        return baudRate;
    }

    public void setBaudRate(int baudRate) {
        this.baudRate = baudRate;
    }

    public int getDataBits() {
        return dataBits;
    }

    public void setDataBits(int dataBits) {
        this.dataBits = dataBits;
    }

    public int getStopBits() {
        return stopBits;
    }

    public void setStopBits(int stopBits) {
        this.stopBits = stopBits;
    }

    public String getParity() {
        return parity;
    }

    public void setParity(String parity) {
        this.parity = parity;
    }

    public String getUnitNo() {
        return unitNo;
    }

    public void setUnitNo(String unitNo) {
        this.unitNo = unitNo;
    }

    public int getReadTimeout() {
        return readTimeout;
    }

    public void setReadTimeout(int readTimeout) {
        this.readTimeout = readTimeout;
    }

    public long getPollInterval() {
        return pollInterval;
    }

    public void setPollInterval(long pollInterval) {
        this.pollInterval = pollInterval;
    }

    public String getReadCommand() {
        return readCommand;
    }

    public void setReadCommand(String readCommand) {
        this.readCommand = readCommand;
    }

    public String getReadAddress() {
        return readAddress;
    }

    public void setReadAddress(String readAddress) {
        this.readAddress = readAddress;
    }

    public String getReadWordCount() {
        return readWordCount;
    }

    public void setReadWordCount(String readWordCount) {
        this.readWordCount = readWordCount;
    }
}

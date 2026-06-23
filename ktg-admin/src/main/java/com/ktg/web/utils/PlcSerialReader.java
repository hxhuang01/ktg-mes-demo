package com.ktg.web.utils;

import com.fazecast.jSerialComm.SerialPort;
import com.fazecast.jSerialComm.SerialPortDataListener;
import com.fazecast.jSerialComm.SerialPortEvent;

public class PlcSerialReader {

    private SerialPort serialPort;

    /**
     * 初始化串口连接
     */
    public void connect(String portName) {
        // 1. 获取串口（如 COM3）
        serialPort = SerialPort.getCommPort(portName);

        // 2. 配置串口参数（必须与PLC端完全一致）
        serialPort.setBaudRate(9600);       // 波特率
        serialPort.setNumDataBits(8);       // 数据位：标准8位
        serialPort.setNumStopBits(1);       // 停止位：1位
        serialPort.setParity(SerialPort.NO_PARITY); // 校验位：无

        // 3. 设置读取超时（毫秒）
        serialPort.setComPortTimeouts(
                SerialPort.TIMEOUT_READ_SEMI_BLOCKING, 1000, 0
        );

        // 4. 打开串口
        if (serialPort.openPort()) {
            System.out.println("串口 " + portName + " 连接成功");
        } else {
            System.err.println("串口 " + portName + " 连接失败");
            return;
        }

        // 5. 注册数据监听器
        serialPort.addDataListener(new SerialPortDataListener() {
            @Override
            public int getListeningEvents() {
                return SerialPort.LISTENING_EVENT_DATA_AVAILABLE;
            }

            @Override
            public void serialEvent(SerialPortEvent event) {
                if (event.getEventType() != SerialPort.LISTENING_EVENT_DATA_AVAILABLE) {
                    return;
                }

                byte[] buffer = new byte[serialPort.bytesAvailable()];
                serialPort.readBytes(buffer, buffer.length);
                processData(buffer);
            }
        });
    }

    /**
     * 解析13字节数据帧
     * 帧格式示例：帧头(1B) + 数据(13B) + 校验(2B)
     */
    private void processData(byte[] raw) {
        // 打印原始十六进制数据（调试用）
        System.out.println("原始数据: " + bytesToHex(raw));

        // 校验帧长度（至少16字节：1帧头 + 13数据 + 2校验）
        if (raw.length < 16) {
            System.err.println("数据帧长度不足，丢弃");
            return;
        }

        // 校验帧头（假设帧头为 0xAA）
        if (raw[0] != (byte) 0xAA) {
            System.err.println("帧头不匹配，丢弃");
            return;
        }

        // 提取13字节有效数据
        byte[] data = new byte[13];
        System.arraycopy(raw, 1, data, 0, 13);

        // 校验（示例：CRC16校验，根据实际协议调整）
        int receivedCrc = ((raw[14] & 0xFF) << 8) | (raw[15] & 0xFF);
        int calculatedCrc = calculateCRC16(data);
        if (receivedCrc != calculatedCrc) {
            System.err.println("CRC校验失败，丢弃");
            return;
        }

        // 解析具体业务字段（根据实际协议定义）
        parseFields(data);
    }

    /**
     * 解析13字节中的业务字段（示例）
     */
    private void parseFields(byte[] data) {
        // 示例：前2字节为设备编号（大端）
        int deviceId = ((data[0] & 0xFF) << 8) | (data[1] & 0xFF);

        // 示例：第3~6字节为生产计数（大端32位）
        long produceCount = ((long)(data[2] & 0xFF) << 24)
                | ((long)(data[3] & 0xFF) << 16)
                | ((long)(data[4] & 0xFF) << 8)
                | (data[5] & 0xFF);

        // 示例：第7~8字节为温度值（需除以10还原小数）
        int temperature = ((data[6] & 0xFF) << 8) | (data[7] & 0xFF);
        double tempCelsius = temperature / 10.0;

        System.out.printf("设备ID: %d, 生产计数: %d, 温度: %.1f°C%n",
                deviceId, produceCount, tempCelsius);
    }

    /**
     * CRC16校验（Modbus标准，根据实际协议调整）
     */
    private int calculateCRC16(byte[] data) {
        int crc = 0xFFFF;
        for (byte b : data) {
            crc ^= (b & 0xFF);
            for (int i = 0; i < 8; i++) {
                if ((crc & 0x0001) != 0) {
                    crc >>= 1;
                    crc ^= 0xA001;
                } else {
                    crc >>= 1;
                }
            }
        }
        return crc;
    }

    /**
     * 字节数组转十六进制字符串（调试用）
     */
    private String bytesToHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder();
        for (byte b : bytes) {
            sb.append(String.format("%02X ", b));
        }
        return sb.toString().trim();
    }

    /**
     * 关闭串口
     */
    public void disconnect() {
        if (serialPort != null && serialPort.isOpen()) {
            serialPort.closePort();
            System.out.println("串口已关闭");
        }
    }

    // ========== 测试入口 ==========
    public static void main(String[] args) throws InterruptedException {
        // 列出所有可用串口
        SerialPort[] ports = SerialPort.getCommPorts();
        System.out.println("可用串口列表：");
        for (int i = 0; i < ports.length; i++) {
            System.out.printf("  [%d] %s (%s)%n", i,
                    ports[i].getSystemPortName(),
                    ports[i].getDescriptivePortName());
        }

        // 连接串口（根据实际情况修改COM口号）
        PlcSerialReader reader = new PlcSerialReader();
        reader.connect("COM3");

        // 保持主线程运行，持续监听数据
        Thread.currentThread().join();

        // 程序退出时关闭串口
        reader.disconnect();
    }
}

package com.ktg.mes.plc.serial;

import com.fazecast.jSerialComm.SerialPort;
import com.ktg.mes.plc.config.PlcSerialProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

/**
 * PLC 串口客户端，基于 jSerialComm 封装。
 *
 * <p>对应原 .NET ComDll.SerialFunction 的 OpenSerialPort / SendSerialPort / DataReceived：
 * <ul>
 *   <li>open(): 按配置打开串口，使能 RTS/DTR (原代码 set_RtsEnable / set_DtrEnable)</li>
 *   <li>sendAndReceive(): 清缓冲 → 写帧 → 按超时读取应答 (用读超时替代原 Thread.Sleep 硬等待)</li>
 * </ul>
 *
 * @author ktg-mes
 */
@Component
public class PlcSerialClient {

    private static final Logger log = LoggerFactory.getLogger(PlcSerialClient.class);

    private final PlcSerialProperties properties;

    private volatile SerialPort serialPort;

    public PlcSerialClient(PlcSerialProperties properties) {
        this.properties = properties;
    }

    /**
     * 打开串口。
     */
    public synchronized void open() {
        if (serialPort != null && serialPort.isOpen()) {
            return;
        }
        SerialPort port = SerialPort.getCommPort(properties.getPortName());
        port.setComPortParameters(
                properties.getBaudRate(),
                properties.getDataBits(),
                mapStopBits(properties.getStopBits()),
                mapParity(properties.getParity()));
        // 读超时：等待数据最长 readTimeout 毫秒，替代原系统的 Thread.Sleep 硬等待
        port.setComPortTimeouts(
                SerialPort.TIMEOUT_READ_SEMI_BLOCKING,
                properties.getReadTimeout(),
                properties.getReadTimeout());
        // 使能 RTS / DTR (对应原 set_RtsEnable / set_DtrEnable)
        if (!port.openPort()) {
            throw new PlcSerialException("无法打开串口 " + properties.getPortName());
        }
        port.setRTS();
        port.setDTR();
        this.serialPort = port;
        log.info("串口已打开 {} {},{},{},{}", properties.getPortName(), properties.getBaudRate(),
                properties.getDataBits(), properties.getParity(), properties.getStopBits());
    }

    /**
     * 关闭串口(对应原 CloseSerialPort)。
     */
    public synchronized void close() {
        if (serialPort != null && serialPort.isOpen()) {
            serialPort.closePort();
            log.info("串口已关闭 {}", properties.getPortName());
        }
        serialPort = null;
    }

    public boolean isOpen() {
        return serialPort != null && serialPort.isOpen();
    }

    /**
     * 发送一帧并读取应答(ASCII)。
     *
     * @param frame 完整帧字符串(含 FCS 与 *CR)
     * @return PLC 应答字符串
     */
    public synchronized String sendAndReceive(String frame) {
        if (!isOpen()) {
            open();
        }
        try {
            // 清空收发缓冲(对应原 DiscardInBuffer / DiscardOutBuffer)
            serialPort.flushIOBuffers();

            OutputStream out = serialPort.getOutputStream();
            byte[] data = frame.getBytes(StandardCharsets.US_ASCII);
            out.write(data);
            out.flush();
            log.debug("PLC 发送: {}", frame.replace("\r", "\\r"));

            return readResponse();
        } catch (IOException e) {
            // 出错时关闭，下次重连(对应原 Ilink_err / Icomm_err 处理)
            close();
            throw new PlcSerialException("串口收发失败: " + e.getMessage(), e);
        }
    }

    /**
     * 读取应答，直到遇到帧终止符 '\r' 或读超时。
     */
    private String readResponse() throws IOException {
        InputStream in = serialPort.getInputStream();
        StringBuilder sb = new StringBuilder();
        long deadline = System.currentTimeMillis() + properties.getReadTimeout() + 500L;
        byte[] buf = new byte[256];
        while (System.currentTimeMillis() < deadline) {
            int n = in.read(buf);
            if (n > 0) {
                String chunk = new String(buf, 0, n, StandardCharsets.US_ASCII);
                sb.append(chunk);
                // Host Link 应答以 CR(\r) 结束
                if (chunk.indexOf('\r') >= 0) {
                    break;
                }
            } else if (n < 0) {
                break;
            }
        }
        String resp = sb.toString();
        log.debug("PLC 应答: {}", resp.replace("\r", "\\r"));
        if (resp.isEmpty()) {
            throw new PlcSerialException("读取应答超时(无数据返回)");
        }
        return resp;
    }

    private int mapStopBits(int stopBits) {
        if (stopBits == 2) {
            return SerialPort.TWO_STOP_BITS;
        }
        return SerialPort.ONE_STOP_BIT;
    }

    private int mapParity(String parity) {
        if (parity == null) {
            return SerialPort.NO_PARITY;
        }
        switch (parity.trim().toUpperCase()) {
            case "ODD":
                return SerialPort.ODD_PARITY;
            case "EVEN":
                return SerialPort.EVEN_PARITY;
            case "NONE":
            default:
                return SerialPort.NO_PARITY;
        }
    }
}

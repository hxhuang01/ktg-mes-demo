package com.ktg.mes.plc.protocol;

import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;

/**
 * 欧姆龙 Host Link 协议处理。
 *
 * <p>还原自原 .NET ComDll.SerialFunction：
 * <ul>
 *   <li>发送帧： @ + 单元号 + 命令码 + 正文 + FCS + *CR ，例如 {@code @00RD0000001354*\r}</li>
 *   <li>FCS：从帧首字符 '@' 到 FCS 之前的所有字符逐字节异或(XOR)，取一个字节，转 2 位大写十六进制
 *       (原 Fcs 方法 IL 中确认为 xor 循环)</li>
 *   <li>应答帧： @ + 单元号 + 命令码 + 结束码(2) + 数据 + FCS + *CR</li>
 * </ul>
 *
 * @author ktg-mes
 */
@Component
public class HostLinkProtocol {

    /** 帧起始符 */
    public static final char SOH = '@';

    /** 帧结束符(终止符 + 回车) */
    public static final String TERMINATOR = "*\r";

    /**
     * 计算 FCS：对给定字符串(应从 '@' 开始，到 FCS 之前的全部字符)逐字节异或。
     *
     * @param frameWithoutFcs 不含 FCS 与终止符的帧文本，如 "@00RD0000001354"
     * @return 2 位大写十六进制 FCS
     */
    public String calcFcs(String frameWithoutFcs) {
        byte[] bytes = frameWithoutFcs.getBytes(StandardCharsets.US_ASCII);
        int fcs = 0;
        for (byte b : bytes) {
            fcs ^= (b & 0xFF);
        }
        return String.format("%02X", fcs & 0xFF);
    }

    /**
     * 构造读取命令帧(默认 RD 读 DM 区)。
     *
     * @param unitNo    单元号，如 "00"
     * @param command   命令码，如 "RD"
     * @param address   起始地址(4位)，如 "0000"
     * @param wordCount 读取字数(4位)，如 "0001"
     * @return 完整帧字符串，含 FCS 与终止符
     */
    public String buildReadCommand(String unitNo, String command, String address, String wordCount) {
        String body = SOH + unitNo + command + address + wordCount;
        String fcs = calcFcs(body);
        return body + fcs + TERMINATOR;
    }

    /**
     * 构造状态控制命令帧(SC)。
     *
     * @param unitNo    单元号
     * @param statusCode 状态码正文
     * @return 完整帧字符串
     */
    public String buildStatusCommand(String unitNo, String statusCode) {
        String body = SOH + unitNo + "SC" + statusCode;
        String fcs = calcFcs(body);
        return body + fcs + TERMINATOR;
    }

    /**
     * 构造任意命令帧。
     *
     * @param unitNo  单元号
     * @param command 命令码
     * @param text    正文
     * @return 完整帧字符串
     */
    public String buildCommand(String unitNo, String command, String text) {
        String body = SOH + unitNo + command + (text == null ? "" : text);
        String fcs = calcFcs(body);
        return body + fcs + TERMINATOR;
    }

    /**
     * 解析应答帧并校验 FCS。
     *
     * <p>应答格式： @ + 单元号(2) + 命令码(2) + 结束码(2) + 数据 + FCS(2) + *CR
     *
     * @param response 串口读回的原始字符串
     * @return 解析后的帧对象
     * @throws PlcProtocolException 帧格式错误 / FCS 不匹配 / 结束码非 00
     */
    public HostLinkFrame parseResponse(String response) {
        if (response == null || response.isEmpty()) {
            throw new PlcProtocolException("应答为空");
        }
        // 去掉首尾空白与终止符
        String resp = response.trim();
        int starIdx = resp.indexOf('*');
        if (resp.charAt(0) != SOH || starIdx < 0) {
            throw new PlcProtocolException("应答帧格式错误(缺少 @ 或 *)：" + resp);
        }
        // @ ... FCS *
        String frameNoTerm = resp.substring(0, starIdx); // 含 @、单元号、命令、结束码、数据、FCS
        if (frameNoTerm.length() < 7) {
            // @ + 2(unit) + 2(header) + 2(fcs) 至少 7
            throw new PlcProtocolException("应答帧过短：" + resp);
        }
        String fcsRecv = frameNoTerm.substring(frameNoTerm.length() - 2);
        String bodyForFcs = frameNoTerm.substring(0, frameNoTerm.length() - 2);
        String fcsCalc = calcFcs(bodyForFcs);
        if (!fcsCalc.equalsIgnoreCase(fcsRecv)) {
            throw new PlcProtocolException("FCS 校验失败，期望 " + fcsCalc + " 实际 " + fcsRecv + "：" + resp);
        }

        HostLinkFrame frame = new HostLinkFrame();
        // bodyForFcs = @ + unit(2) + header(2) + endCode(2) + data
        frame.setUnitNo(bodyForFcs.substring(1, 3));
        frame.setHeader(bodyForFcs.substring(3, 5));
        String rest = bodyForFcs.substring(5);
        if (rest.length() >= 2) {
            frame.setEndCode(rest.substring(0, 2));
            frame.setText(rest.substring(2));
        } else {
            frame.setEndCode(rest);
            frame.setText("");
        }
        frame.setFcs(fcsRecv);

        if (frame.getEndCode() != null && !"00".equals(frame.getEndCode())) {
            throw new PlcProtocolException("PLC 返回错误结束码：" + frame.getEndCode() + "，原始帧：" + resp);
        }
        return frame;
    }
}

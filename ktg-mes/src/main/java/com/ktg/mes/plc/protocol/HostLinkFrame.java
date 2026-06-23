package com.ktg.mes.plc.protocol;

/**
 * 欧姆龙 Host Link 帧对象。
 * 帧结构： @ + 单元号(2) + 命令码(2) + 正文 + FCS(2) + *CR
 *
 * @author ktg-mes
 */
public class HostLinkFrame {

    /** 单元号(节点号)，如 "00" */
    private String unitNo;

    /** 命令码，如 RD/SC */
    private String header;

    /** 正文(命令码之后、FCS 之前的数据) */
    private String text;

    /** FCS 校验码(2位大写十六进制) */
    private String fcs;

    /** 应答中的结束码(End Code)，正常为 "00" */
    private String endCode;

    public HostLinkFrame() {
    }

    public HostLinkFrame(String unitNo, String header, String text) {
        this.unitNo = unitNo;
        this.header = header;
        this.text = text;
    }

    public String getUnitNo() {
        return unitNo;
    }

    public void setUnitNo(String unitNo) {
        this.unitNo = unitNo;
    }

    public String getHeader() {
        return header;
    }

    public void setHeader(String header) {
        this.header = header;
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }

    public String getFcs() {
        return fcs;
    }

    public void setFcs(String fcs) {
        this.fcs = fcs;
    }

    public String getEndCode() {
        return endCode;
    }

    public void setEndCode(String endCode) {
        this.endCode = endCode;
    }

    @Override
    public String toString() {
        return "HostLinkFrame{" +
                "unitNo='" + unitNo + '\'' +
                ", header='" + header + '\'' +
                ", text='" + text + '\'' +
                ", fcs='" + fcs + '\'' +
                ", endCode='" + endCode + '\'' +
                '}';
    }
}

package com.example.nids.detect.dto;

import java.util.List;

public class RealtimeDetectRequest {
    private String streamId;
    private String scenario;
    private List<RealtimePacketInput> packets;

    public String getStreamId() {
        return streamId;
    }

    public void setStreamId(String streamId) {
        this.streamId = streamId;
    }

    public String getScenario() {
        return scenario;
    }

    public void setScenario(String scenario) {
        this.scenario = scenario;
    }

    public List<RealtimePacketInput> getPackets() {
        return packets;
    }

    public void setPackets(List<RealtimePacketInput> packets) {
        this.packets = packets;
    }
}

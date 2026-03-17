package com.example.nids.detect.service;

import com.example.nids.detect.dto.PredictRequest;
import com.example.nids.detect.dto.RealtimeDetectRequest;
import com.example.nids.detect.dto.RealtimePacketInput;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class RealtimeFeatureService {

    public PredictRequest buildPredictRequest(RealtimeDetectRequest request) {
        List<RealtimePacketInput> packets = request.getPackets();
        if (packets == null || packets.isEmpty()) {
            throw new IllegalArgumentException("实时检测数据不能为空");
        }

        packets.sort(Comparator.comparingLong(packet -> packet.getTimestamp() == null ? 0L : packet.getTimestamp()));

        long start = packets.get(0).getTimestamp() == null ? System.currentTimeMillis() : packets.get(0).getTimestamp();
        long end = packets.get(packets.size() - 1).getTimestamp() == null ? start : packets.get(packets.size() - 1).getTimestamp();
        long duration = Math.max(end - start, 1L);

        int forwardPackets = 0;
        int backwardPackets = 0;
        long totalBytes = 0L;
        String srcIp = packets.get(0).getSrcIp() == null ? "unknown" : packets.get(0).getSrcIp();

        for (RealtimePacketInput packet : packets) {
            int size = packet.getPacketSize() == null ? 0 : Math.max(packet.getPacketSize(), 0);
            totalBytes += size;

            String direction = packet.getDirection() == null ? "forward" : packet.getDirection().toLowerCase();
            if ("backward".equals(direction)) {
                backwardPackets++;
            } else {
                forwardPackets++;
            }
        }

        double seconds = Math.max(duration / 1000.0, 1.0);
        double flowBytesPerSecond = totalBytes / seconds;
        double flowPacketsPerSecond = packets.size() / seconds;

        Map<String, Object> features = new HashMap<>();
        features.put("Flow Duration", duration);
        features.put("Total Fwd Packets", forwardPackets);
        features.put("Total Backward Packets", backwardPackets);
        features.put("Flow Bytes/s", flowBytesPerSecond);
        features.put("Flow Packets/s", flowPacketsPerSecond);
        features.put("src_ip", srcIp);

        PredictRequest predictRequest = new PredictRequest();
        predictRequest.setFeatures(features);
        return predictRequest;
    }
}

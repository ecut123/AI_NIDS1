package com.example.nids.detect.service;

import com.example.nids.detect.dto.RealtimeDetectRequest;
import com.example.nids.detect.dto.RealtimeDetectResponse;
import com.example.nids.detect.dto.RealtimePacketInput;
import com.example.nids.detect.dto.RealtimeTaskStartRequest;
import com.example.nids.detect.dto.RealtimeTaskStatusResponse;
import com.example.nids.detect.ws.RealtimeDetectWebSocketHandler;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.annotation.PreDestroy;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class RealtimeDetectTaskService {

    private static final long DEFAULT_INTERVAL_MS = 3000L;
    private static final long MIN_INTERVAL_MS = 1000L;
    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final DetectService detectService;
    private final RealtimeDetectWebSocketHandler realtimeWebSocketHandler;
    private final ObjectMapper objectMapper;
    private final ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(2);
    private final Map<String, TaskContext> tasks = new ConcurrentHashMap<>();

    public RealtimeDetectTaskService(
            DetectService detectService,
            RealtimeDetectWebSocketHandler realtimeWebSocketHandler,
            ObjectMapper objectMapper
    ) {
        this.detectService = detectService;
        this.realtimeWebSocketHandler = realtimeWebSocketHandler;
        this.objectMapper = objectMapper;
    }

    public RealtimeTaskStatusResponse start(RealtimeTaskStartRequest request) {
        String streamId = normalizeStreamId(request.getStreamId());
        String scenario = normalizeScenario(request.getScenario());
        long intervalMs = normalizeInterval(request.getIntervalMs());

        stop(streamId);

        TaskContext context = new TaskContext(streamId, scenario, intervalMs);
        ScheduledFuture<?> future = scheduler.scheduleAtFixedRate(
                () -> executeTask(context),
                0L,
                intervalMs,
                TimeUnit.MILLISECONDS
        );
        context.setFuture(future);
        tasks.put(streamId, context);

        pushEvent("started", streamId, context.toStatusResponse(), null);
        return context.toStatusResponse();
    }

    public RealtimeTaskStatusResponse stop(String streamId) {
        TaskContext context = tasks.remove(streamId);
        if (context == null) {
            RealtimeTaskStatusResponse response = new RealtimeTaskStatusResponse();
            response.setStreamId(streamId);
            response.setRunning(false);
            response.setRunCount(0L);
            return response;
        }

        ScheduledFuture<?> future = context.getFuture();
        if (future != null) {
            future.cancel(true);
        }

        RealtimeTaskStatusResponse response = context.toStatusResponse();
        response.setRunning(false);
        pushEvent("stopped", streamId, response, null);
        return response;
    }

    public RealtimeTaskStatusResponse status(String streamId) {
        TaskContext context = tasks.get(streamId);
        if (context == null) {
            RealtimeTaskStatusResponse response = new RealtimeTaskStatusResponse();
            response.setStreamId(streamId);
            response.setRunning(false);
            response.setRunCount(0L);
            return response;
        }
        return context.toStatusResponse();
    }

    private void executeTask(TaskContext context) {
        try {
            RealtimeDetectRequest request = buildRealtimeRequest(context);
            RealtimeDetectResponse response = detectService.runRealtime(request);
            context.markExecuted();
            pushEvent("result", context.getStreamId(), response, null);
        } catch (Exception ex) {
            pushEvent("error", context.getStreamId(), null, ex.getMessage());
        }
    }

    private RealtimeDetectRequest buildRealtimeRequest(TaskContext context) {
        RealtimeDetectRequest request = new RealtimeDetectRequest();
        request.setStreamId(context.getStreamId());
        request.setScenario(context.getScenario());
        request.setPackets(buildPackets(context));
        return request;
    }

    private List<RealtimePacketInput> buildPackets(TaskContext context) {
        List<RealtimePacketInput> packets = new ArrayList<>();
        boolean attack = "attack".equalsIgnoreCase(context.getScenario());
        int packetCount = attack ? 42 : 12;
        String srcIp = attack ? "192.168.1.66" : "10.0.0.8";
        String dstIp = "172.16.0.20";

        for (int i = 0; i < packetCount; i++) {
            RealtimePacketInput packet = new RealtimePacketInput();
            packet.setSrcIp(srcIp);
            packet.setDstIp(dstIp);
            packet.setPacketSize(attack ? 1200 + (i % 6) * 50 : 180 + (i % 4) * 20);
            packet.setDirection(i % 4 == 0 ? "backward" : "forward");
            packet.setTimestamp(context.nextTimestamp(attack ? 20L : 120L));
            packets.add(packet);
        }

        return packets;
    }

    private void pushEvent(String event, String streamId, Object payload, String errorMessage) {
        Map<String, Object> message = new HashMap<>();
        message.put("event", event);
        message.put("streamId", streamId);
        message.put("timestamp", LocalDateTime.now().format(TIME_FORMATTER));
        if (payload != null) {
            message.put("data", payload);
        }
        if (errorMessage != null && !errorMessage.isBlank()) {
            message.put("message", errorMessage);
        }

        try {
            realtimeWebSocketHandler.broadcast(objectMapper.writeValueAsString(message));
        } catch (JsonProcessingException ignored) {
        }
    }

    private String normalizeStreamId(String streamId) {
        if (streamId == null || streamId.isBlank()) {
            return "realtime-" + UUID.randomUUID();
        }
        return streamId.trim();
    }

    private String normalizeScenario(String scenario) {
        return "attack".equalsIgnoreCase(scenario) ? "attack" : "normal";
    }

    private long normalizeInterval(Long intervalMs) {
        if (intervalMs == null) {
            return DEFAULT_INTERVAL_MS;
        }
        return Math.max(intervalMs, MIN_INTERVAL_MS);
    }

    @PreDestroy
    public void shutdown() {
        for (TaskContext context : tasks.values()) {
            ScheduledFuture<?> future = context.getFuture();
            if (future != null) {
                future.cancel(true);
            }
        }
        scheduler.shutdownNow();
        tasks.clear();
    }

    private static class TaskContext {
        private final String streamId;
        private final String scenario;
        private final long intervalMs;
        private final AtomicLong runCount = new AtomicLong(0);
        private volatile ScheduledFuture<?> future;
        private volatile LocalDateTime lastRunTime;
        private volatile long currentTimestamp = System.currentTimeMillis();

        private TaskContext(String streamId, String scenario, long intervalMs) {
            this.streamId = streamId;
            this.scenario = scenario;
            this.intervalMs = intervalMs;
        }

        public String getStreamId() {
            return streamId;
        }

        public String getScenario() {
            return scenario;
        }

        public ScheduledFuture<?> getFuture() {
            return future;
        }

        public void setFuture(ScheduledFuture<?> future) {
            this.future = future;
        }

        public long nextTimestamp(long stepMs) {
            currentTimestamp += stepMs;
            return currentTimestamp;
        }

        public void markExecuted() {
            runCount.incrementAndGet();
            lastRunTime = LocalDateTime.now();
        }

        public RealtimeTaskStatusResponse toStatusResponse() {
            RealtimeTaskStatusResponse response = new RealtimeTaskStatusResponse();
            response.setStreamId(streamId);
            response.setScenario(scenario);
            response.setIntervalMs(intervalMs);
            response.setRunning(future != null && !future.isCancelled());
            response.setRunCount(runCount.get());
            response.setLastRunTime(lastRunTime == null ? null : lastRunTime.format(TIME_FORMATTER));
            return response;
        }
    }
}

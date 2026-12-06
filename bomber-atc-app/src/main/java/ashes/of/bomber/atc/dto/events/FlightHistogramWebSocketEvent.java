package ashes.of.bomber.atc.dto.events;

import ashes.of.bomber.carrier.dto.events.HistogramPointDto;

import java.util.List;

public record FlightHistogramWebSocketEvent(List<HistogramPointDto> points) implements WebSocketEvent {

    public WebSocketEventType type() {
        return WebSocketEventType.ACTIVE_FLIGHT_HISTOGRAM;
    }
}

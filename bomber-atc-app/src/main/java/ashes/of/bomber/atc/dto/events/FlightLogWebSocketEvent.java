package ashes.of.bomber.atc.dto.events;

import ashes.of.bomber.carrier.dto.events.SinkEvent;

public record FlightLogWebSocketEvent(SinkEvent event) implements WebSocketEvent {

    public WebSocketEventType type() {
        return WebSocketEventType.ACTIVE_FLIGHT_LOG;
    }
}

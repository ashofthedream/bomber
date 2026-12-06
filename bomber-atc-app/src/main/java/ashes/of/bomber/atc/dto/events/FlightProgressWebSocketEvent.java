package ashes.of.bomber.atc.dto.events;

import ashes.of.bomber.atc.models.FlightProgress;

public record FlightProgressWebSocketEvent(FlightProgress progress) implements WebSocketEvent {

    @Override
    public WebSocketEventType type() {
        return WebSocketEventType.ACTIVE_FLIGHT_PROGRESS;
    }
}

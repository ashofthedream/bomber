package ashes.of.bomber.atc.dto.events;

import ashes.of.bomber.carrier.dto.carrier.CarrierDto;

import java.util.List;

public record ActiveCarriersWebSocketEvent(List<CarrierDto> carriers) implements WebSocketEvent {

    @Override
    public WebSocketEventType type() {
        return WebSocketEventType.ACTIVE_CARRIERS;
    }
}

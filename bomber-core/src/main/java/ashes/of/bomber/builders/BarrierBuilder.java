package ashes.of.bomber.builders;

import ashes.of.bomber.configuration.Builder;
import ashes.of.bomber.squad.Barrier;
import ashes.of.bomber.squad.LocalCascadeBarrier;
import ashes.of.bomber.squad.NoBarrier;

public class BarrierBuilder implements Builder<Barrier> {

    private boolean enabled;

    public static Barrier noBarrier() {
        return new NoBarrier();
    }

    public BarrierBuilder enabled(boolean enabled) {
        this.enabled = true;
        return this;
    }

    @Override
    public Barrier build() {
        return enabled ? new LocalCascadeBarrier() : new NoBarrier();
    }
}

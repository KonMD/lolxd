package pro.cyrent.anticheat.impl.positions;

import pro.cyrent.anticheat.impl.positions.PositionUpdate;

public interface PositionCheck {
    void handle(final PositionUpdate update);
}

package hotelhub.ui;

import java.time.Clock;

public interface SystemFactory {
    HotelSystem create(Clock clock);
}
package com.observability.logging;

import org.slf4j.Marker;
import org.slf4j.MarkerFactory;

public class LogMarkers {
    public static final Marker API_START = MarkerFactory.getMarker("API_START");
    public static final Marker API_END = MarkerFactory.getMarker("API_END");
    public static final Marker OUTBOUND_START = MarkerFactory.getMarker("OUTBOUND_START");
    public static final Marker OUTBOUND_END = MarkerFactory.getMarker("OUTBOUND_END");
}

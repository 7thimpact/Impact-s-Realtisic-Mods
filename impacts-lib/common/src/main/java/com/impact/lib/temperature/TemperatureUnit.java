package com.impact.lib.temperature;

/** How a Thermometer's readings are shown (Lib's client config {@code temperature.units}). Every Impact mod works in °F inside. */
public enum TemperatureUnit {
    FAHRENHEIT("°F"),
    CELSIUS("°C");

    private static final double FREEZING_FAHRENHEIT = 32.0;
    private static final double FAHRENHEIT_PER_CELSIUS = 1.8;

    public final String symbol;

    TemperatureUnit(String symbol) {
        this.symbol = symbol;
    }

    public double fromFahrenheit(double fahrenheit) {
        return this == FAHRENHEIT ? fahrenheit : (fahrenheit - FREEZING_FAHRENHEIT) / FAHRENHEIT_PER_CELSIUS;
    }

    /** A rounded reading with its symbol, such as {@code 48°F}. */
    public String format(double fahrenheit) {
        return Math.round(fromFahrenheit(fahrenheit)) + symbol;
    }
}

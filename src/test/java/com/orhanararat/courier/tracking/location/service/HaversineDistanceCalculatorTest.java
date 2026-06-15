package com.orhanararat.courier.tracking.location.service;

import com.orhanararat.courier.tracking.location.util.HaversineDistanceCalculator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

class HaversineDistanceCalculatorTest {

    private HaversineDistanceCalculator calculator;

    @BeforeEach
    void setUp() {
        calculator = new HaversineDistanceCalculator();
    }

    @Test
    @DisplayName("Same point → distance should be 0")
    void samePoint_returnsZero() {
        double distance = calculator.calculate(40.9923307, 29.1244229, 40.9923307, 29.1244229);
        assertThat(distance).isCloseTo(0.0, within(0.001));
    }

    @Test
    @DisplayName("Courier 50m from Ataşehir store → within 100m radius")
    void courierNearAtasehir_withinRadius() {
        double storeLat = 40.9923307, storeLng = 29.1244229;

        double courierLat = 40.9927800, courierLng = 29.1244229;

        double distance = calculator.calculate(courierLat, courierLng, storeLat, storeLng);
        assertThat(distance).isLessThan(100.0);
    }

    @Test
    @DisplayName("Courier 200m from Ataşehir store → outside 100m radius")
    void courierFarFromAtasehir_outsideRadius() {
        double storeLat = 40.9923307, storeLng = 29.1244229;

        double courierLat = 40.9941300, courierLng = 29.1244229;

        double distance = calculator.calculate(courierLat, courierLng, storeLat, storeLng);
        assertThat(distance).isGreaterThan(100.0);
    }

    @Test
    @DisplayName("Known distance between Ataşehir and Novada stores ~800m")
    void knownDistanceBetweenStores() {
        double distance = calculator.calculate(40.9923307, 29.1244229, 40.986106, 29.1161293);
        assertThat(distance).isBetween(700.0, 1000.0);
    }

    @Test
    void symmetry() {
        double lat1 = 40.9923307, lng1 = 29.1244229;
        double lat2 = 41.055783, lng2 = 29.0210292;

        double ab = calculator.calculate(lat1, lng1, lat2, lng2);
        double ba = calculator.calculate(lat2, lng2, lat1, lng1);

        assertThat(ab).isCloseTo(ba, within(0.001));
    }
}

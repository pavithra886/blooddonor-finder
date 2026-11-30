<?php
/**
 * Geospatial Calculations & Haversine Distance Helper
 * Blood Donor Finder
 */

class Geo {
    public const EARTH_RADIUS_KM = 6371.0;

    /**
     * Calculates great-circle distance between two coordinates in kilometers.
     */
    public static function distance(float $lat1, float $lon1, float $lat2, float $lon2): float {
        $lat1Rad = deg2rad($lat1);
        $lon1Rad = deg2rad($lon1);
        $lat2Rad = deg2rad($lat2);
        $lon2Rad = deg2rad($lon2);

        $deltaLat = $lat2Rad - $lat1Rad;
        $deltaLon = $lon2Rad - $lon1Rad;

        $a = sin($deltaLat / 2) * sin($deltaLat / 2) +
             cos($lat1Rad) * cos($lat2Rad) *
             sin($deltaLon / 2) * sin($deltaLon / 2);

        $c = 2 * atan2(sqrt($a), sqrt(1 - $a));

        return round(self::EARTH_RADIUS_KM * $c, 2);
    }

    /**
     * Alias for distance() for callers expecting Geo::haversine().
     */
    public static function haversine(float $lat1, float $lon1, float $lat2, float $lon2): float {
        return self::distance($lat1, $lon1, $lat2, $lon2);
    }

    /**
     * Computes bounding box (min_lat, max_lat, min_lng, max_lng) for fast index prefiltering.
     */
    public static function boundingBox(float $lat, float $lng, float $radiusKm): array {
        // 1 deg latitude ≈ 111.045 km
        $deltaLat = $radiusKm / 111.045;
        // 1 deg longitude ≈ 111.045 * cos(lat) km
        $deltaLng = $radiusKm / (111.045 * cos(deg2rad($lat)));

        return [
            'min_lat' => $lat - $deltaLat,
            'max_lat' => $lat + $deltaLat,
            'min_lng' => $lng - $deltaLng,
            'max_lng' => $lng + $deltaLng
        ];
    }

    /**
     * Returns MySQL Haversine SQL formula string for dynamic distance calculation.
     */
    public static function getHaversineSql(float $originLat, float $originLng, string $targetLatCol = 'lat', string $targetLngCol = 'lng'): string {
        return "ROUND(6371 * ACOS(LEAST(1.0, GREATEST(-1.0, " .
               "COS(RADIANS({$originLat})) * COS(RADIANS({$targetLatCol})) * " .
               "COS(RADIANS({$targetLngCol}) - RADIANS({$originLng})) + " .
               "SIN(RADIANS({$originLat})) * SIN(RADIANS({$targetLatCol}))" .
               "))), 2)";
    }
}


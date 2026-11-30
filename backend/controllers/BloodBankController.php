<?php
/**
 * Blood Banks & Hospitals Controller
 * Blood Donor Finder (Screen 31 & Nearby Search)
 */

require_once __DIR__ . '/../models/BloodBank.php';
require_once __DIR__ . '/../core/Response.php';

class BloodBankController {
    private BloodBank $model;

    public function __construct() {
        $this->model = new BloodBank();
    }

    /**
     * GET /blood-banks?lat=&lng=&q=&category=
     */
    public function list(): void {
        $lat = isset($_GET['lat']) ? floatval($_GET['lat']) : 13.0827;
        $lng = isset($_GET['lng']) ? floatval($_GET['lng']) : 80.2707;
        $q = $_GET['query'] ?? $_GET['q'] ?? null;
        $category = $_GET['category'] ?? null;

        $hospitals = $this->model->search($lat, $lng, $q, $category);
        Response::success('Blood banks and hospitals retrieved', [
            'count' => count($hospitals),
            'hospitals' => $hospitals
        ]);
    }
}

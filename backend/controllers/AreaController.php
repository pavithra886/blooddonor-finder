<?php
/**
 * Area Autocomplete Controller
 * Blood Donor Finder
 */

require_once __DIR__ . '/../models/Area.php';
require_once __DIR__ . '/../core/Response.php';

class AreaController {
    private Area $model;

    public function __construct() {
        $this->model = new Area();
    }

    /**
     * GET /areas?q=
     */
    public function search(): void {
        $query = trim($_GET['q'] ?? '');
        if (strlen($query) < 1) {
            $areas = $this->model->search('', 15);
        } else {
            $areas = $this->model->search($query, 15);
        }

        Response::success('Areas retrieved', [
            'count' => count($areas),
            'areas' => $areas
        ]);
    }
}


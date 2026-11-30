<?php
/**
 * Compatibility Controller
 * Blood Donor Finder (Screen 15)
 */

require_once __DIR__ . '/../models/Compatibility.php';
require_once __DIR__ . '/../core/Response.php';

class CompatibilityController {
    private Compatibility $model;

    public function __construct() {
        $this->model = new Compatibility();
    }

    /**
     * GET /compatibility/{group}
     */
    public function getMatrix(array $params): void {
        $group = $params['group'] ?? 'B+';
        $matrix = $this->model->getMatrixForGroup($group);
        Response::success('Compatibility chart data', $matrix);
    }
}


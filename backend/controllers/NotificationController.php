<?php
/**
 * Notifications Controller
 * Blood Donor Finder (Screen 30)
 */

require_once __DIR__ . '/../models/Notification.php';
require_once __DIR__ . '/../core/Response.php';
require_once __DIR__ . '/../core/AuthMiddleware.php';

class NotificationController {
    private NotificationModel $model;

    public function __construct() {
        $this->model = new NotificationModel();
    }

    /**
     * GET /notifications
     */
    public function list(): void {
        $auth = AuthMiddleware::authenticate();
        $notifications = $this->model->getForUser((int)$auth['id']);
        $unreadCount = count(array_filter($notifications, fn($n) => !$n['isRead']));

        Response::success('Notifications retrieved', [
            'unreadCount' => $unreadCount,
            'notifications' => $notifications
        ]);
    }

    /**
     * POST /notifications/read-all
     */
    public function markAllRead(): void {
        $auth = AuthMiddleware::authenticate();
        $this->model->markAllAsRead((int)$auth['id']);
        Response::success('All notifications marked as read');
    }

    /**
     * POST /notifications/{id}/read
     */
    public function markRead(array $params): void {
        $auth = AuthMiddleware::authenticate();
        $id = $params['id'] ?? '';
        $this->model->markAsRead((int)$auth['id'], $id);
        Response::success('Notification marked as read');
    }
}


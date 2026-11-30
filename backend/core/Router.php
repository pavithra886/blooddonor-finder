<?php
/**
 * REST API Router
 * Blood Donor Finder
 */

require_once __DIR__ . '/Response.php';

class Router {
    private array $routes = [];

    public function get(string $path, callable|array $handler): void {
        $this->addRoute('GET', $path, $handler);
    }

    public function post(string $path, callable|array $handler): void {
        $this->addRoute('POST', $path, $handler);
    }

    public function put(string $path, callable|array $handler): void {
        $this->addRoute('PUT', $path, $handler);
    }

    public function delete(string $path, callable|array $handler): void {
        $this->addRoute('DELETE', $path, $handler);
    }

    private function addRoute(string $method, string $path, callable|array $handler): void {
        $this->routes[] = [
            'method' => strtoupper($method),
            'pattern' => $this->convertPathToRegex($path),
            'originalPath' => $path,
            'handler' => $handler
        ];
    }

    private function convertPathToRegex(string $path): string {
        // Normalize
        $trimmed = trim($path, '/');
        if ($trimmed === '') {
            return '#^/?$#';
        }
        // Convert {param} to named regex (?P<param>[^/]+)
        $pattern = preg_replace('/\{([a-zA-Z0-9_]+)\}/', '(?P<$1>[^/]+)', $trimmed);
        return '#^' . $pattern . '/?$#';
    }

    public function dispatch(): void {
        $method = $_SERVER['REQUEST_METHOD'] ?? 'GET';
        if ($method === 'OPTIONS') {
            Response::success('Preflight OK');
        }

        $uri = parse_url($_SERVER['REQUEST_URI'] ?? '/', PHP_URL_PATH);

        // Strip project prefix (e.g. /blooddonorfinder3/backend/public or /api or /backend)
        $prefixes = [
            '/blooddonorfinder3/backend/public/api',
            '/blooddonorfinder3/backend/public',
            '/blooddonorfinder3/backend/api',
            '/blooddonorfinder3/backend',
            '/api',
            '/public'
        ];

        foreach ($prefixes as $prefix) {
            if (str_starts_with($uri, $prefix)) {
                $uri = substr($uri, strlen($prefix));
                break;
            }
        }

        $trimmedUri = trim($uri, '/');

        foreach ($this->routes as $route) {
            if ($route['method'] !== $method) {
                continue;
            }

            if (preg_match($route['pattern'], $trimmedUri, $matches)) {
                // Extract params
                $params = [];
                foreach ($matches as $key => $val) {
                    if (!is_numeric($key)) {
                        $params[$key] = urldecode($val);
                    }
                }

                $handler = $route['handler'];
                try {
                    if (is_callable($handler)) {
                        call_user_func_array($handler, [$params]);
                    } elseif (is_array($handler) && count($handler) === 2) {
                        [$class, $action] = $handler;
                        $instance = new $class();
                        call_user_func_array([$instance, $action], [$params]);
                    }
                    return;
                } catch (Throwable $e) {
                    Response::error('Internal Server Error: ' . $e->getMessage(), 500);
                }
            }
        }

        Response::notFound("Endpoint not found: {$method} /{$trimmedUri}");
    }
}


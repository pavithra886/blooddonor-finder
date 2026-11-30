<?php
/**
 * Request Validator and Sanitizer
 * Blood Donor Finder
 */

class Validator {
    private array $errors = [];
    private array $data;

    public function __construct(array $data) {
        $this->data = $data;
    }

    public static function make(array $data): self {
        return new self($data);
    }

    public static function getJsonBody(): array {
        $raw = file_get_contents('php://input');
        if (empty($raw)) {
            return $_POST ?: [];
        }
        $json = json_decode($raw, true);
        return is_array($json) ? $json : ($_POST ?: []);
    }

    public function required(string $field, ?string $customMessage = null): self {
        if (!isset($this->data[$field]) || trim((string)$this->data[$field]) === '') {
            $this->errors[$field][] = $customMessage ?: "The {$field} field is required.";
        }
        return $this;
    }

    public function email(string $field, ?string $customMessage = null): self {
        if (isset($this->data[$field]) && trim((string)$this->data[$field]) !== '') {
            if (!filter_var($this->data[$field], FILTER_VALIDATE_EMAIL)) {
                $this->errors[$field][] = $customMessage ?: "The {$field} must be a valid email address.";
            }
        }
        return $this;
    }

    public function phone(string $field, ?string $customMessage = null): self {
        if (isset($this->data[$field])) {
            $cleaned = preg_replace('/[^0-9]/', '', (string)$this->data[$field]);
            if (strlen($cleaned) < 10) {
                $this->errors[$field][] = $customMessage ?: "Please provide a valid phone number (at least 10 digits).";
            }
        }
        return $this;
    }

    public function bloodGroup(string $field, ?string $customMessage = null): self {
        $valid = ['A+', 'A-', 'B+', 'B-', 'AB+', 'AB-', 'O+', 'O-'];
        if (isset($this->data[$field]) && !in_array(strtoupper(trim((string)$this->data[$field])), $valid, true)) {
            $this->errors[$field][] = $customMessage ?: "Invalid blood group. Must be one of: " . implode(', ', $valid);
        }
        return $this;
    }

    public function integer(string $field, ?int $min = null, ?int $max = null, ?string $customMessage = null): self {
        if (isset($this->data[$field])) {
            $val = filter_var($this->data[$field], FILTER_VALIDATE_INT);
            if ($val === false) {
                $this->errors[$field][] = $customMessage ?: "The {$field} must be an integer.";
            } else {
                if ($min !== null && $val < $min) {
                    $this->errors[$field][] = $customMessage ?: "The {$field} must be at least {$min}.";
                }
                if ($max !== null && $val > $max) {
                    $this->errors[$field][] = $customMessage ?: "The {$field} cannot exceed {$max}.";
                }
            }
        }
        return $this;
    }

    public function numeric(string $field, ?float $min = null, ?float $max = null): self {
        if (isset($this->data[$field])) {
            $val = filter_var($this->data[$field], FILTER_VALIDATE_FLOAT);
            if ($val === false) {
                $this->errors[$field][] = "The {$field} must be a valid number.";
            } else {
                if ($min !== null && $val < $min) {
                    $this->errors[$field][] = "The {$field} must be at least {$min}.";
                }
                if ($max !== null && $val > $max) {
                    $this->errors[$field][] = "The {$field} cannot exceed {$max}.";
                }
            }
        }
        return $this;
    }

    public function in(string $field, array $values, ?string $customMessage = null): self {
        if (isset($this->data[$field]) && !in_array($this->data[$field], $values, true)) {
            $this->errors[$field][] = $customMessage ?: "The {$field} must be one of: " . implode(', ', $values);
        }
        return $this;
    }

    public function passes(): bool {
        return empty($this->errors);
    }

    public function fails(): bool {
        return !empty($this->errors);
    }

    public function getFirstError(): string {
        foreach ($this->errors as $fieldErrors) {
            if (!empty($fieldErrors)) {
                return $fieldErrors[0];
            }
        }
        return 'Validation failed.';
    }

    public function getErrors(): array {
        return $this->errors;
    }

    public static function sanitizeString(?string $str): string {
        return htmlspecialchars(trim((string)$str), ENT_QUOTES, 'UTF-8');
    }
}

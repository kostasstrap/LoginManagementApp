<?php
ini_set('display_errors', 1);
error_reporting(E_ALL);

header("Access-Control-Allow-Origin: *");
header("Access-Control-Allow-Methods: POST, OPTIONS");
header("Access-Control-Allow-Headers: Content-Type, Authorization");
header("Content-Type: application/json; charset=UTF-8");

if ($_SERVER['REQUEST_METHOD'] === 'OPTIONS') {
    http_response_code(200);
    exit;
}

if ($_SERVER['REQUEST_METHOD'] !== 'POST') {
    http_response_code(405);
    echo json_encode([
        "success" => false,
        "message" => "Method not allowed. Use POST.",
        "data" => null,
        "errors" => [
            [
                "field" => "request_method",
                "reason" => "invalid_method"
            ]
        ]
    ], JSON_UNESCAPED_UNICODE);
    exit;
}

require_once dirname(__DIR__) . '/wp-load.php';

/**
 * Read Authorization header safely
 */
$headers = function_exists('getallheaders') ? getallheaders() : [];
$authHeader = $headers['Authorization'] ?? $headers['authorization'] ?? '';

if (!$authHeader && isset($_SERVER['HTTP_AUTHORIZATION'])) {
    $authHeader = $_SERVER['HTTP_AUTHORIZATION'];
}

if (!$authHeader || !preg_match('/Bearer\s+(\S+)/', $authHeader, $matches)) {
    http_response_code(401);
    echo json_encode([
        "success" => false,
        "message" => "Missing or invalid authorization token.",
        "data" => null,
        "errors" => [
            [
                "field" => "authorization",
                "reason" => "missing_or_invalid"
            ]
        ]
    ], JSON_UNESCAPED_UNICODE);
    exit;
}

$token = trim($matches[1]);

$users = get_users([
    'meta_key' => 'mobile_auth_token',
    'meta_value' => $token,
    'number' => 1,
    'count_total' => false
]);

if (empty($users)) {
    http_response_code(401);
    echo json_encode([
        "success" => false,
        "message" => "Unauthorized. Invalid token.",
        "data" => null,
        "errors" => [
            [
                "field" => "token",
                "reason" => "invalid"
            ]
        ]
    ], JSON_UNESCAPED_UNICODE);
    exit;
}

$user = $users[0];

// Invalidate token on server
delete_user_meta($user->ID, 'mobile_auth_token');
delete_user_meta($user->ID, 'mobile_auth_token_created_at');

http_response_code(200);
echo json_encode([
    "success" => true,
    "message" => "Logout successful.",
    "data" => [
        "logged_out" => true
    ],
    "errors" => []
], JSON_UNESCAPED_UNICODE);
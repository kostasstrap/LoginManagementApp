<?php
ini_set('display_errors', 1);
error_reporting(E_ALL);

header("Access-Control-Allow-Origin: *");
header("Access-Control-Allow-Methods: POST, OPTIONS");
header("Access-Control-Allow-Headers: Content-Type, Authorization, X-Auth-Token");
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
        "errors" => []
    ], JSON_UNESCAPED_UNICODE);
    exit;
}

require_once dirname(__DIR__) . '/wp-load.php';

global $wpdb;

$headers = getallheaders();
$token = $headers['X-Auth-Token'] ?? $headers['x-auth-token'] ?? '';

if (!$token) {
    $authHeader = $headers['Authorization'] ?? $headers['authorization'] ?? '';

    if ($authHeader && preg_match('/Bearer\s(\S+)/', $authHeader, $matches)) {
        $token = $matches[1];
    }
}

if (!$token) {
    http_response_code(401);
    echo json_encode([
        "success" => false,
        "message" => "Missing authorization token.",
        "data" => null,
        "errors" => []
    ], JSON_UNESCAPED_UNICODE);
    exit;
}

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
        "message" => "Unauthorized.",
        "data" => null,
        "errors" => []
    ], JSON_UNESCAPED_UNICODE);
    exit;
}

$user = $users[0];
$user_id = (int) $user->ID;

$rawBody = file_get_contents("php://input");
$body = json_decode($rawBody, true);

$qr_code = $body['qr_code'] ?? '';
$scan_type = $body['scan_type'] ?? 'profile_qr_shared';
$device_info = $body['device_info'] ?? '';

if (!$qr_code) {
    http_response_code(400);
    echo json_encode([
        "success" => false,
        "message" => "Missing qr_code.",
        "data" => null,
        "errors" => []
    ], JSON_UNESCAPED_UNICODE);
    exit;
}

$table_name = $wpdb->prefix . "mobile_qr_history";

$inserted = $wpdb->insert(
    $table_name,
    [
        'user_id' => $user_id,
        'qr_code' => $qr_code,
        'scan_type' => $scan_type,
        'device_info' => $device_info
    ],
    [
        '%d',
        '%s',
        '%s',
        '%s'
    ]
);

if ($inserted === false) {
    http_response_code(500);
    echo json_encode([
        "success" => false,
        "message" => "Failed to save QR history.",
        "data" => null,
        "errors" => [
            [
                "field" => "database",
                "reason" => $wpdb->last_error
            ]
        ]
    ], JSON_UNESCAPED_UNICODE);
    exit;
}

http_response_code(200);
echo json_encode([
    "success" => true,
    "message" => "QR history saved successfully.",
    "data" => [
        "history_id" => $wpdb->insert_id
    ],
    "errors" => []
], JSON_UNESCAPED_UNICODE);
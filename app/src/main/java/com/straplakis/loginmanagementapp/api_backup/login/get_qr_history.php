<?php
ini_set('display_errors', 1);
error_reporting(E_ALL);

header("Access-Control-Allow-Origin: *");
header("Access-Control-Allow-Methods: GET, OPTIONS");
header("Access-Control-Allow-Headers: Content-Type, Authorization, X-Auth-Token");
header("Content-Type: application/json; charset=UTF-8");

if ($_SERVER['REQUEST_METHOD'] === 'OPTIONS') {
    http_response_code(200);
    exit;
}

if ($_SERVER['REQUEST_METHOD'] !== 'GET') {
    http_response_code(405);
    echo json_encode([
        "success" => false,
        "message" => "Method not allowed. Use GET.",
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

$user_id = (int) $users[0]->ID;
$table_name = $wpdb->prefix . "mobile_qr_history";

$rows = $wpdb->get_results(
    $wpdb->prepare(
        "SELECT id, scan_type, device_info, scanned_at
         FROM $table_name
         WHERE user_id = %d
         ORDER BY scanned_at DESC
         LIMIT 20",
        $user_id
    ),
    ARRAY_A
);

http_response_code(200);
echo json_encode([
    "success" => true,
    "message" => "QR history fetched successfully.",
    "data" => [
        "history" => $rows ?: []
    ],
    "errors" => []
], JSON_UNESCAPED_UNICODE);
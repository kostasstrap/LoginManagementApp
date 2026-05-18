<?php
ini_set('display_errors', 1);
error_reporting(E_ALL);

header("Access-Control-Allow-Origin: *");
header("Access-Control-Allow-Methods: GET, OPTIONS");
header("Access-Control-Allow-Headers: Content-Type, Authorization");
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

$headers = getallheaders();
$authHeader = $headers['Authorization'] ?? $headers['authorization'] ?? '';

if (!$authHeader || !preg_match('/Bearer\s(\S+)/', $authHeader, $matches)) {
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

$token = $matches[1];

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

$first_name = get_user_meta($user->ID, 'first_name', true) ?: "";
$last_name = get_user_meta($user->ID, 'last_name', true) ?: "";
$roles = is_array($user->roles) ? $user->roles : [];
$role = $roles[0] ?? "customer";
$profile_picture = get_avatar_url($user->ID);

http_response_code(200);
echo json_encode([
    "success" => true,
    "message" => "Profile fetched successfully.",
    "data" => [
        "user" => [
            "id" => (int) $user->ID,
            "username" => $user->user_login,
            "email" => $user->user_email,
            "firstname" => $first_name,
            "lastname" => $last_name,
            "display_name" => $user->display_name,
            "role" => $role,
            "profile_picture" => $profile_picture
        ]
    ],
    "errors" => []
], JSON_UNESCAPED_UNICODE);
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

$input = json_decode(file_get_contents("php://input"), true);

$username = '';
$password = '';

if (is_array($input) && !empty($input)) {
    $username = trim($input['username'] ?? '');
    $password = trim($input['password'] ?? '');
} else {
    $username = trim($_POST['username'] ?? '');
    $password = trim($_POST['password'] ?? '');
}

if ($username === '' || $password === '') {
    $errors = [];

    if ($username === '') {
        $errors[] = [
            "field" => "username",
            "reason" => "required"
        ];
    }

    if ($password === '') {
        $errors[] = [
            "field" => "password",
            "reason" => "required"
        ];
    }

    http_response_code(400);
    echo json_encode([
        "success" => false,
        "message" => "Missing required fields.",
        "data" => null,
        "errors" => $errors
    ], JSON_UNESCAPED_UNICODE);
    exit;
}

$user = wp_authenticate($username, $password);

if (is_wp_error($user)) {
    http_response_code(401);
    echo json_encode([
        "success" => false,
        "message" => "Invalid username or password.",
        "data" => null,
        "errors" => [
            [
                "field" => "credentials",
                "reason" => "invalid"
            ]
        ]
    ], JSON_UNESCAPED_UNICODE);
    exit;
}

$first_name = get_user_meta($user->ID, 'first_name', true) ?: "";
$last_name = get_user_meta($user->ID, 'last_name', true) ?: "";
$roles = is_array($user->roles) ? $user->roles : [];
$role = $roles[0] ?? "customer";
$profile_picture = get_avatar_url($user->ID);

/* Generate one active token per user */
$token = bin2hex(random_bytes(32));

update_user_meta($user->ID, 'mobile_auth_token', $token);
update_user_meta($user->ID, 'mobile_auth_token_created_at', current_time('mysql'));

http_response_code(200);
echo json_encode([
    "success" => true,
    "message" => "Login successful.",
    "data" => [
        "token" => $token,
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
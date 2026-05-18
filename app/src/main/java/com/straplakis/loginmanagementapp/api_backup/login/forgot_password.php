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
require_once ABSPATH . 'wp-includes/user.php';
require_once ABSPATH . 'wp-includes/pluggable.php';

$input = json_decode(file_get_contents("php://input"), true);
$user_input = '';

if (is_array($input) && !empty($input)) {
    $user_input = trim($input['user_input'] ?? '');
} else {
    $user_input = trim($_POST['user_input'] ?? '');
}

if ($user_input === '') {
    http_response_code(400);
    echo json_encode([
        "success" => false,
        "message" => "Username or email is required.",
        "data" => null,
        "errors" => [
            [
                "field" => "user_input",
                "reason" => "required"
            ]
        ]
    ], JSON_UNESCAPED_UNICODE);
    exit;
}

$user = null;

if (is_email($user_input)) {
    $user = get_user_by('email', $user_input);
} else {
    $user = get_user_by('login', $user_input);
}

if (!$user) {
    http_response_code(404);
    echo json_encode([
        "success" => false,
        "message" => "No user found with that username or email.",
        "data" => null,
        "errors" => [
            [
                "field" => "user_input",
                "reason" => "not_found"
            ]
        ]
    ], JSON_UNESCAPED_UNICODE);
    exit;
}

$reset_key = get_password_reset_key($user);

if (is_wp_error($reset_key)) {
    http_response_code(500);
    echo json_encode([
        "success" => false,
        "message" => "Could not generate reset key.",
        "data" => null,
        "errors" => [
            [
                "field" => "reset_key",
                "reason" => "generation_failed"
            ]
        ]
    ], JSON_UNESCAPED_UNICODE);
    exit;
}

$reset_url = site_url("wp-login.php?action=rp&key={$reset_key}&login=" . rawurlencode($user->user_login), 'login');

http_response_code(200);
echo json_encode([
    "success" => true,
    "message" => "Password reset link generated successfully.",
    "data" => [
        "reset_url" => $reset_url,
        "username" => $user->user_login,
        "email" => $user->user_email
    ],
    "errors" => []
], JSON_UNESCAPED_UNICODE);
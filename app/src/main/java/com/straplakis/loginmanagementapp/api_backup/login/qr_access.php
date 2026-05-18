<?php
ini_set('display_errors', 1);
error_reporting(E_ALL);

header("Content-Type: application/json");

require_once dirname(__DIR__) . '/wp-load.php';

/*
|--------------------------------------------------------------------------
| TEMP TESTING SUPPORT
|--------------------------------------------------------------------------
| First try token from GET for browser testing:
|   qr_access.php?token=...
| Then fallback to custom header:
|   X-Auth-Token: ...
|--------------------------------------------------------------------------
*/
$token = $_GET['token'] ?? ($_SERVER['HTTP_X_AUTH_TOKEN'] ?? '');

if (!$token) {
    echo json_encode([
        "success" => false,
        "message" => "Missing or invalid authorization token.",
        "data" => null
    ]);
    exit;
}

$users = get_users([
    'meta_key'   => 'mobile_auth_token',
    'meta_value' => $token,
    'number'     => 1
]);

if (empty($users)) {
    echo json_encode([
        "success" => false,
        "message" => "Invalid token.",
        "data" => null
    ]);
    exit;
}

$user = $users[0];
$user_id = (int) $user->ID;
$roles = is_array($user->roles) ? $user->roles : [];
$role = $roles[0] ?? 'customer';

/*
|--------------------------------------------------------------------------
| ADMIN -> ACCESS ALL CLASSES
|--------------------------------------------------------------------------
*/
if ($role === 'administrator') {
    echo json_encode([
        "success" => true,
        "data" => [
            "user_id"     => $user_id,
            "role"        => $role,
            "access_type" => "all_classes",
            "class_ids"   => []
        ]
    ]);
    exit;
}

/*
|--------------------------------------------------------------------------
| STUDENT -> ONLY ENROLLED CLASSES
|--------------------------------------------------------------------------
*/
$products = get_posts([
    'post_type'   => 'product',
    'numberposts' => -1
]);

$enrolled_class_ids = [];

foreach ($products as $product) {
    $students = get_post_meta($product->ID, '_course_students', true);

    if (!empty($students) && is_array($students) && in_array($user_id, $students)) {
        $enrolled_class_ids[] = (int) $product->ID;
    }
}

echo json_encode([
    "success" => true,
    "data" => [
        "user_id"     => $user_id,
        "role"        => $role,
        "access_type" => "selected_classes",
        "class_ids"   => $enrolled_class_ids
    ]
]);
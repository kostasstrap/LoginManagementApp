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
        "data" => null
    ], JSON_UNESCAPED_UNICODE);
    exit;
}

require_once dirname(__DIR__) . '/wp-load.php';

function format_course_date($date) {
    if (!$date) {
        return '';
    }

    if (preg_match('/^\d{8}$/', $date)) {
        return substr($date, 0, 4) . '-' . substr($date, 4, 2) . '-' . substr($date, 6, 2);
    }

    return $date;
}

$headers = getallheaders();
$authHeader = $headers['Authorization'] ?? $headers['authorization'] ?? '';

if (!$authHeader || !preg_match('/Bearer\s(\S+)/', $authHeader, $matches)) {
    http_response_code(401);
    echo json_encode([
        "success" => false,
        "message" => "Missing or invalid authorization token.",
        "data" => null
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
        "message" => "Unauthorized.",
        "data" => null
    ], JSON_UNESCAPED_UNICODE);
    exit;
}

$user = $users[0];
$user_id = (int) $user->ID;

if (!function_exists('wc_get_orders')) {
    http_response_code(500);
    echo json_encode([
        "success" => false,
        "message" => "WooCommerce is not available.",
        "data" => null
    ], JSON_UNESCAPED_UNICODE);
    exit;
}

$orders = wc_get_orders([
    'customer_id' => $user_id,
    'status' => ['completed', 'processing', 'on-hold'],
    'limit' => -1,
    'orderby' => 'date',
    'order' => 'DESC'
]);

$lessons = [];

foreach ($orders as $order) {
    foreach ($order->get_items() as $item) {
        $product = $item->get_product();

        if (!$product) {
            continue;
        }

        $product_id = $product->get_id();

        $schedule = get_post_meta($product_id, 'course_days', true) ?: '';
        $start_date = get_post_meta($product_id, 'course_start_date', true) ?: '';
        $end_date = get_post_meta($product_id, 'course_end_date', true) ?: '';
        $start_time = get_post_meta($product_id, 'course_start_time', true) ?: '';
        $end_time = get_post_meta($product_id, 'course_end_time', true) ?: '';

        $lessons[] = [
            "product_id" => $product_id,
            "title" => $product->get_name(),
            "schedule" => $schedule,
            "start_date" => format_course_date($start_date),
            "end_date" => format_course_date($end_date),
            "start_time" => $start_time,
            "end_time" => $end_time,
            "order_id" => $order->get_id(),
            "status" => $order->get_status()
        ];
    }
}

http_response_code(200);
echo json_encode([
    "success" => true,
    "message" => "Calendar fetched successfully.",
    "data" => [
        "lessons" => $lessons
    ]
], JSON_UNESCAPED_UNICODE);
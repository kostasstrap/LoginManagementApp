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

function format_course_date($date) {
    if (!$date) {
        return '';
    }

    if (preg_match('/^\d{8}$/', $date)) {
        return substr($date, 0, 4) . '-' . substr($date, 4, 2) . '-' . substr($date, 6, 2);
    }

    return $date;
}

function get_lesson_teacher_name($product_id) {
    $teacher = '';

    if (function_exists('get_field')) {
        $teacher = get_field('teacher', $product_id) ?: '';
    }

    if (!$teacher) {
        $teacher = get_post_meta($product_id, 'teacher_name', true) ?: '';
    }
    if (!$teacher) {
        $teacher = get_post_meta($product_id, 'teacher', true) ?: '';
    }
    if (!$teacher) {
        $teacher = get_post_meta($product_id, 'teaching', true) ?: '';
    }
    if (is_array($teacher)) {
        $teacher = reset($teacher);
    }
    if (!$teacher) {
        $teacher = get_post_meta($product_id, '_teacher', true) ?: '';
    }

    return is_string($teacher) ? trim($teacher) : '';
}

function normalize_teacher_name($name) {
    return mb_strtolower(trim(wp_strip_all_tags($name)), 'UTF-8');
}

function get_teacher_details_by_name($teacher_name) {
    if (!$teacher_name) {
        return [
            "name" => "",
            "specialty" => "",
            "short_bio" => "",
            "bio" => "",
            "icon" => ""
        ];
    }

    $normalized_teacher_name = normalize_teacher_name($teacher_name);

    $teacher_pages = get_posts([
        'post_type' => 'page',
        'post_status' => 'publish',
        'numberposts' => -1,
        'category_name' => 'teacher'
    ]);

    foreach ($teacher_pages as $teacher_page) {
        $page_id = $teacher_page->ID;

        $acf_name = get_post_meta($page_id, 'name', true) ?: '';
        $page_title = $teacher_page->post_title ?: '';

        $possible_name = $acf_name ?: $page_title;

        if (normalize_teacher_name($possible_name) === $normalized_teacher_name) {
            $specialty = get_post_meta($page_id, 'specialty', true) ?: '';
            $short_bio = get_post_meta($page_id, 'short_bio', true) ?: '';
            $bio = get_post_meta($page_id, 'bio', true) ?: '';
            $icon_id = get_post_meta($page_id, 'teacher_icon', true) ?: '';

            $icon_url = '';
            if ($icon_id) {
                $icon_url = wp_get_attachment_image_url((int) $icon_id, 'full') ?: '';
            }

            return [
                "name" => wp_strip_all_tags($possible_name),
                "specialty" => wp_strip_all_tags($specialty),
                "short_bio" => wp_strip_all_tags($short_bio),
                "bio" => wp_strip_all_tags($bio),
                "icon" => $icon_url
            ];
        }
    }

    return [
        "name" => $teacher_name,
        "specialty" => "",
        "short_bio" => "",
        "bio" => "",
        "icon" => ""
    ];
}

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
$user_id = (int) $user->ID;

if (!function_exists('wc_get_orders')) {
    http_response_code(500);
    echo json_encode([
        "success" => false,
        "message" => "WooCommerce is not available.",
        "data" => null,
        "errors" => []
    ], JSON_UNESCAPED_UNICODE);
    exit;
}

$wc_orders = wc_get_orders([
    'customer_id' => $user_id,
    'limit' => -1,
    'orderby' => 'date',
    'order' => 'DESC'
]);

$result_orders = [];

foreach ($wc_orders as $order) {
    $items = $order->get_items();

    foreach ($items as $item) {
        $product = $item->get_product();

        if (!$product) {
            continue;
        }

        $product_id = $product->get_id();

        $image_id = $product->get_image_id();
        $image_url = $image_id ? wp_get_attachment_image_url($image_id, 'full') : '';

        $teacher_name = get_lesson_teacher_name($product_id);
        $teacher_details = get_teacher_details_by_name($teacher_name);

        $schedule = get_post_meta($product_id, 'course_days', true) ?: '';
        $start_date = get_post_meta($product_id, 'course_start_date', true) ?: '';
        $end_date = get_post_meta($product_id, 'course_end_date', true) ?: '';
        $start_time = get_post_meta($product_id, 'course_start_time', true) ?: '';
        $end_time = get_post_meta($product_id, 'course_end_time', true) ?: '';

        $result_orders[] = [
            "order_id" => $order->get_id(),
            "date" => $order->get_date_created() ? $order->get_date_created()->date('d/m/Y') : '',
            "status" => $order->get_status(),
            "total" => wc_format_decimal($order->get_total(), 2),
            "currency" => $order->get_currency(),
            "lesson" => [
                "product_id" => $product_id,
                "title" => $product->get_name(),
                "image" => $image_url ?: '',
                "price" => wc_format_decimal($product->get_price(), 2),
                "teacher_name" => $teacher_name ?: '',
                "teacher_details" => $teacher_details,
                "schedule" => $schedule,
                "start_date" => format_course_date($start_date),
                "end_date" => format_course_date($end_date),
                "start_time" => $start_time,
                "end_time" => $end_time
            ]
        ];
    }
}

http_response_code(200);
echo json_encode([
    "success" => true,
    "message" => "Orders fetched successfully.",
    "data" => [
        "orders" => $result_orders
    ],
    "errors" => []
], JSON_UNESCAPED_UNICODE);
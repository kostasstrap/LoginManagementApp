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
        "errors" => []
    ], JSON_UNESCAPED_UNICODE);
    exit;
}

require_once dirname(__DIR__) . '/wp-load.php';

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
        "errors" => []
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
        "errors" => []
    ], JSON_UNESCAPED_UNICODE);
    exit;
}

$product_id = isset($_GET['product_id']) ? (int) $_GET['product_id'] : 0;

if ($product_id <= 0) {
    http_response_code(400);
    echo json_encode([
        "success" => false,
        "message" => "Missing or invalid product_id.",
        "data" => null,
        "errors" => []
    ], JSON_UNESCAPED_UNICODE);
    exit;
}

if (!function_exists('wc_get_product')) {
    http_response_code(500);
    echo json_encode([
        "success" => false,
        "message" => "WooCommerce is not available.",
        "data" => null,
        "errors" => []
    ], JSON_UNESCAPED_UNICODE);
    exit;
}

$product = wc_get_product($product_id);

if (!$product) {
    http_response_code(404);
    echo json_encode([
        "success" => false,
        "message" => "Subscription not found.",
        "data" => null,
        "errors" => []
    ], JSON_UNESCAPED_UNICODE);
    exit;
}

$post = get_post($product_id);
$image_id = $product->get_image_id();
$image_url = $image_id ? wp_get_attachment_image_url($image_id, 'full') : '';

$description = '';

if ($post) {
    if (!empty($post->post_excerpt)) {
        $description = wp_strip_all_tags($post->post_excerpt);
    } else {
        $description = wp_trim_words(
            wp_strip_all_tags($post->post_content),
            40,
            '...'
        );
    }
}

$teacher = '';
$prerequisites = '';

if (function_exists('get_field')) {
    $teacher = get_field('teacher', $product_id) ?: '';
    $prerequisites = get_field('prerequisites', $product_id) ?: '';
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

if (!$prerequisites) {
    $prerequisites = get_post_meta($product_id, 'prerequisites', true) ?: '';
}
if (!$prerequisites) {
    $prerequisites = get_post_meta($product_id, '_prerequisites', true) ?: '';
}
if (is_array($prerequisites)) {
    $prerequisites = reset($prerequisites);
}

$teacher = is_string($teacher) ? trim($teacher) : '';
$prerequisites = is_string($prerequisites) ? trim($prerequisites) : '';

$teacher_details = get_teacher_details_by_name($teacher);

$schedule = get_post_meta($product_id, '_course_schedule', true) ?: '';
$start_date = get_post_meta($product_id, '_course_start_date', true) ?: '';
$end_date = get_post_meta($product_id, '_course_end_date', true) ?: '';
$start_time = get_post_meta($product_id, '_course_start_time', true) ?: '';
$end_time = get_post_meta($product_id, '_course_end_time', true) ?: '';

http_response_code(200);
echo json_encode([
    "success" => true,
    "message" => "Subscription details fetched successfully.",
    "data" => [
        "product_id" => $product->get_id(),
        "title" => $product->get_name(),
        "image" => $image_url ?: '',
        "price" => wc_format_decimal($product->get_price(), 2),
        "description" => $description,
        "teacher" => $teacher,
        "teacher_details" => $teacher_details,
        "prerequisites" => $prerequisites,
        "schedule" => $schedule,
        "start_date" => $start_date,
        "end_date" => $end_date,
        "start_time" => $start_time,
        "end_time" => $end_time
    ],
    "errors" => []
], JSON_UNESCAPED_UNICODE);
<?php
$host = '127.0.0.1';
$user = 'root';
$pass = '';
$db   = 'apotek';

$conn = new mysqli($host, $user, $pass, $db);
if ($conn->connect_error) {
    http_response_code(500);
    header('Content-Type: application/json');
    echo json_encode([
        'success' => false,
        'message' => 'Koneksi database gagal',
        'error' => $conn->connect_error,
    ]);
    exit;
}

$conn->set_charset('utf8mb4');

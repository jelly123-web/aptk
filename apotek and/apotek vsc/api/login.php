<?php
header('Content-Type: application/json');
require_once __DIR__ . '/config.php';

function json_response(array $payload, int $statusCode = 200): void {
    http_response_code($statusCode);
    echo json_encode($payload);
    exit;
}

$username = trim($_POST['username'] ?? '');
$password = trim($_POST['password'] ?? '');
$remember = filter_var($_POST['remember_me'] ?? false, FILTER_VALIDATE_BOOLEAN) ? 1 : 0;

if ($username === '' || $password === '') {
    json_response([
        'success' => false,
        'status' => 'error',
        'message' => 'Username dan password wajib diisi'
    ], 422);
}

$stmt = $conn->prepare('SELECT id, username, password, level FROM users WHERE username = ? LIMIT 1');
$stmt->bind_param('s', $username);
$stmt->execute();
$result = $stmt->get_result();
$user = $result ? $result->fetch_assoc() : null;

if (!$user || $user['password'] !== $password) {
    json_response([
        'success' => false,
        'status' => 'error',
        'message' => 'Login gagal. Username atau password salah'
    ], 401);
}

$update = $conn->prepare('UPDATE users SET remember_me = ? WHERE id = ?');
$update->bind_param('is', $remember, $user['id']);
$update->execute();

json_response([
    'success' => true,
    'status' => 'success',
    'message' => 'Login berhasil',
    'role' => $user['level'],
    'level' => $user['level'],
    'username' => $user['username']
]);

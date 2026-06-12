<?php
header('Content-Type: application/json');
require_once __DIR__ . '/../config.php';

$action = $_GET['action'] ?? 'get';

function respond(array $payload, int $statusCode = 200): void {
    http_response_code($statusCode);
    echo json_encode($payload);
    exit;
}

if ($action === 'get') {
    $result = $conn->query('SELECT id, username, password, level FROM users ORDER BY id ASC');
    $data = [];
    while ($row = $result->fetch_assoc()) {
        $data[] = $row;
    }
    echo json_encode($data);
    exit;
}

$id = trim($_POST['id'] ?? '');
$username = trim($_POST['username'] ?? '');
$password = trim($_POST['password'] ?? '');
$level = trim($_POST['level'] ?? 'peminjam');

if ($action === 'add') {
    if ($id === '' || $username === '' || $password === '') {
        respond(['status' => 'error', 'message' => 'Data user wajib lengkap'], 422);
    }
    $stmt = $conn->prepare('INSERT INTO users (id, username, password, level) VALUES (?, ?, ?, ?)');
    $stmt->bind_param('ssss', $id, $username, $password, $level);
    $stmt->execute();
    respond(['status' => 'success', 'message' => 'User berhasil ditambahkan']);
}

if ($action === 'update') {
    if ($id === '' || $username === '' || $password === '') {
        respond(['status' => 'error', 'message' => 'Data user wajib lengkap'], 422);
    }
    $stmt = $conn->prepare('UPDATE users SET username = ?, password = ?, level = ? WHERE id = ?');
    $stmt->bind_param('ssss', $username, $password, $level, $id);
    $stmt->execute();
    respond(['status' => 'success', 'message' => 'User berhasil diperbarui']);
}

if ($action === 'delete') {
    if ($id === '') {
        respond(['status' => 'error', 'message' => 'ID user wajib diisi'], 422);
    }
    $stmt = $conn->prepare('DELETE FROM users WHERE id = ?');
    $stmt->bind_param('s', $id);
    $stmt->execute();
    respond(['status' => 'success', 'message' => 'User berhasil dihapus']);
}

respond(['status' => 'error', 'message' => 'Action tidak dikenali'], 400);

<?php
header('Content-Type: application/json');
require_once __DIR__ . '/config.php';

$sql = 'SELECT id, nama_obat, jenis, stok, harga FROM obat ORDER BY id DESC';
$result = $conn->query($sql);

if (!$result) {
    http_response_code(500);
    echo json_encode([
        'success' => false,
        'message' => 'Query gagal dijalankan',
        'error' => $conn->error,
    ]);
    $conn->close();
    exit;
}

$data = [];
while ($row = $result->fetch_assoc()) {
    $data[] = $row;
}

echo json_encode([
    'success' => true,
    'message' => 'Data obat berhasil diambil',
    'data' => $data,
]);

$conn->close();

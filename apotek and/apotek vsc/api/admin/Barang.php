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
    $result = $conn->query('SELECT id AS id_barang, nama_obat AS nama_barang, stok FROM obat ORDER BY id DESC');
    $data = [];
    while ($row = $result->fetch_assoc()) {
        $data[] = $row;
    }
    echo json_encode($data);
    exit;
}

$namaBarang = trim($_POST['nama_barang'] ?? '');
$stok = (int) ($_POST['stok'] ?? 0);
$idBarang = (int) ($_POST['id_barang'] ?? 0);

if ($action === 'add') {
    if ($namaBarang === '') {
        respond(['status' => 'error', 'message' => 'Nama obat wajib diisi'], 422);
    }
    $stmt = $conn->prepare('INSERT INTO obat (nama_obat, jenis, stok, harga) VALUES (?, ?, ?, ?)');
    $jenis = 'Umum';
    $harga = 0;
    $stmt->bind_param('ssid', $namaBarang, $jenis, $stok, $harga);
    $stmt->execute();
    respond(['status' => 'success', 'message' => 'Data obat berhasil ditambahkan']);
}

if ($action === 'update') {
    if ($idBarang < 1 || $namaBarang === '') {
        respond(['status' => 'error', 'message' => 'Data obat tidak lengkap'], 422);
    }
    $stmt = $conn->prepare('UPDATE obat SET nama_obat = ?, stok = ? WHERE id = ?');
    $stmt->bind_param('sii', $namaBarang, $stok, $idBarang);
    $stmt->execute();
    respond(['status' => 'success', 'message' => 'Data obat berhasil diperbarui']);
}

if ($action === 'delete') {
    if ($idBarang < 1) {
        respond(['status' => 'error', 'message' => 'ID obat tidak valid'], 422);
    }
    $stmt = $conn->prepare('DELETE FROM obat WHERE id = ?');
    $stmt->bind_param('i', $idBarang);
    $stmt->execute();
    respond(['status' => 'success', 'message' => 'Data obat berhasil dihapus']);
}

respond(['status' => 'error', 'message' => 'Action tidak dikenali'], 400);

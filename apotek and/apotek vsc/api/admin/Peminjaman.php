<?php
header('Content-Type: application/json');
require_once __DIR__ . '/../config.php';

$action = $_GET['action'] ?? '';

function respond(array $payload, int $statusCode = 200): void {
    http_response_code($statusCode);
    echo json_encode($payload);
    exit;
}

if ($action === 'add') {
    $username = trim($_POST['username'] ?? '');
    $idBarang = (int) ($_POST['id_barang'] ?? 0);
    $jumlah = (int) ($_POST['jumlah'] ?? 0);

    if ($username === '' || $idBarang < 1 || $jumlah < 1) {
        respond(['status' => 'error', 'message' => 'Data transaksi tidak lengkap'], 422);
    }

    $cek = $conn->prepare('SELECT stok FROM obat WHERE id = ? LIMIT 1');
    $cek->bind_param('i', $idBarang);
    $cek->execute();
    $result = $cek->get_result();
    $obat = $result ? $result->fetch_assoc() : null;

    if (!$obat) {
        respond(['status' => 'error', 'message' => 'Data obat tidak ditemukan'], 404);
    }

    if ((int) $obat['stok'] < $jumlah) {
        respond(['status' => 'error', 'message' => 'Stok obat tidak mencukupi'], 422);
    }

    $stmt = $conn->prepare('INSERT INTO peminjaman (username, id_barang, jumlah, status) VALUES (?, ?, ?, ?)');
    $status = 'Menunggu Validasi';
    $stmt->bind_param('siis', $username, $idBarang, $jumlah, $status);
    $stmt->execute();
    respond(['status' => 'success', 'message' => 'Permintaan berhasil disimpan']);
}

if ($action === 'list') {
    $status = trim($_GET['status'] ?? '');
    if ($status === '') {
        $status = 'Menunggu Validasi';
    }
    $stmt = $conn->prepare('SELECT p.id_peminjaman, p.username, o.nama_obat AS nama_barang, p.jumlah, DATE_FORMAT(p.tanggal_pinjam, "%Y-%m-%d %H:%i:%s") AS tanggal_pinjam, p.status FROM peminjaman p JOIN obat o ON o.id = p.id_barang WHERE p.status = ? ORDER BY p.id_peminjaman DESC');
    $stmt->bind_param('s', $status);
    $stmt->execute();
    $result = $stmt->get_result();
    $data = [];
    while ($row = $result->fetch_assoc()) {
        $data[] = $row;
    }
    echo json_encode($data);
    exit;
}

if ($action === 'history') {
    $username = trim($_GET['username'] ?? '');
    $stmt = $conn->prepare('SELECT p.id_peminjaman, p.username, o.nama_obat AS nama_barang, p.jumlah, DATE_FORMAT(p.tanggal_pinjam, "%Y-%m-%d %H:%i:%s") AS tanggal_pinjam, p.status FROM peminjaman p JOIN obat o ON o.id = p.id_barang WHERE p.username = ? ORDER BY p.id_peminjaman DESC');
    $stmt->bind_param('s', $username);
    $stmt->execute();
    $result = $stmt->get_result();
    $data = [];
    while ($row = $result->fetch_assoc()) {
        $data[] = $row;
    }
    echo json_encode($data);
    exit;
}

if ($action === 'validate') {
    $id = (int) ($_POST['id_peminjaman'] ?? 0);
    if ($id < 1) {
        respond(['status' => 'error', 'message' => 'ID transaksi tidak valid'], 422);
    }

    $cek = $conn->prepare('SELECT id_barang, jumlah, status FROM peminjaman WHERE id_peminjaman = ? LIMIT 1');
    $cek->bind_param('i', $id);
    $cek->execute();
    $transaksi = $cek->get_result()->fetch_assoc();

    if (!$transaksi) {
        respond(['status' => 'error', 'message' => 'Data transaksi tidak ditemukan'], 404);
    }

    if ($transaksi['status'] !== 'Menunggu Validasi') {
        respond(['status' => 'error', 'message' => 'Transaksi sudah diproses'], 422);
    }

    $updateStok = $conn->prepare('UPDATE obat SET stok = stok - ? WHERE id = ? AND stok >= ?');
    $updateStok->bind_param('iii', $transaksi['jumlah'], $transaksi['id_barang'], $transaksi['jumlah']);
    $updateStok->execute();

    if ($updateStok->affected_rows < 1) {
        respond(['status' => 'error', 'message' => 'Stok obat tidak mencukupi'], 422);
    }

    $update = $conn->prepare('UPDATE peminjaman SET status = ? WHERE id_peminjaman = ?');
    $status = 'Dipinjam';
    $update->bind_param('si', $status, $id);
    $update->execute();
    respond(['status' => 'success', 'message' => 'Transaksi berhasil divalidasi']);
}

if ($action === 'return') {
    $id = (int) ($_POST['id_peminjaman'] ?? 0);
    if ($id < 1) {
        respond(['status' => 'error', 'message' => 'ID transaksi tidak valid'], 422);
    }

    $cek = $conn->prepare('SELECT id_barang, jumlah, status FROM peminjaman WHERE id_peminjaman = ? LIMIT 1');
    $cek->bind_param('i', $id);
    $cek->execute();
    $transaksi = $cek->get_result()->fetch_assoc();

    if (!$transaksi) {
        respond(['status' => 'error', 'message' => 'Data transaksi tidak ditemukan'], 404);
    }

    if ($transaksi['status'] !== 'Dipinjam') {
        respond(['status' => 'error', 'message' => 'Transaksi belum bisa dikembalikan'], 422);
    }

    $updateStok = $conn->prepare('UPDATE obat SET stok = stok + ? WHERE id = ?');
    $updateStok->bind_param('ii', $transaksi['jumlah'], $transaksi['id_barang']);
    $updateStok->execute();

    $update = $conn->prepare('UPDATE peminjaman SET status = ? WHERE id_peminjaman = ?');
    $status = 'Dikembalikan';
    $update->bind_param('si', $status, $id);
    $update->execute();
    respond(['status' => 'success', 'message' => 'Pengembalian berhasil diproses']);
}

if ($action === 'report') {
    $totalDipinjam = 0;
    $resultDipinjam = $conn->query("SELECT COALESCE(SUM(jumlah), 0) AS total FROM peminjaman WHERE status = 'Dipinjam'");
    if ($resultDipinjam) {
        $row = $resultDipinjam->fetch_assoc();
        $totalDipinjam = $row['total'] ?? 0;
    }

    $totalTersedia = 0;
    $resultTersedia = $conn->query('SELECT COALESCE(SUM(stok), 0) AS total FROM obat');
    if ($resultTersedia) {
        $row = $resultTersedia->fetch_assoc();
        $totalTersedia = $row['total'] ?? 0;
    }

    $detail = [];
    $result = $conn->query('SELECT p.id_peminjaman, p.username, o.nama_obat AS nama_barang, p.jumlah, DATE_FORMAT(p.tanggal_pinjam, "%Y-%m-%d %H:%i:%s") AS tanggal_pinjam, p.status FROM peminjaman p JOIN obat o ON o.id = p.id_barang ORDER BY p.id_peminjaman DESC');
    while ($row = $result->fetch_assoc()) {
        $detail[] = $row;
    }

    echo json_encode([
        'total_dipinjam' => (string) $totalDipinjam,
        'total_tersedia' => (string) $totalTersedia,
        'data' => $detail,
    ]);
    exit;
}

respond(['status' => 'error', 'message' => 'Action tidak dikenali'], 400);

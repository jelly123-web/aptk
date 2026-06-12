<?php
header("Content-Type: application/json");
require_once "koneksi.php";

if ($_SERVER["REQUEST_METHOD"] !== "POST") {
    http_response_code(405);
    echo json_encode([
        "success" => false,
        "message" => "Method tidak diizinkan"
    ]);
    exit;
}

$username = trim($_POST["username"] ?? "");
$password = trim($_POST["password"] ?? "");

if ($username === "" || $password === "") {
    http_response_code(400);
    echo json_encode([
        "success" => false,
        "message" => "Username dan password wajib diisi"
    ]);
    exit;
}

/*
 Sesuaikan nama tabel dan kolom jika di database Anda berbeda.
 Contoh default di sini:
 - tabel: users
 - kolom: id, username, password, nama
*/
$sql = "SELECT id, username, password, nama FROM users WHERE username = ? LIMIT 1";
$stmt = mysqli_prepare($conn, $sql);

if (!$stmt) {
    http_response_code(500);
    echo json_encode([
        "success" => false,
        "message" => "Query gagal disiapkan"
    ]);
    exit;
}

mysqli_stmt_bind_param($stmt, "s", $username);
mysqli_stmt_execute($stmt);
$result = mysqli_stmt_get_result($stmt);
$user = mysqli_fetch_assoc($result);

if (!$user) {
    echo json_encode([
        "success" => false,
        "message" => "Username tidak ditemukan"
    ]);
    exit;
}

$passwordValid = $password === $user["password"];

if (!$passwordValid) {
    echo json_encode([
        "success" => false,
        "message" => "Password salah"
    ]);
    exit;
}

echo json_encode([
    "success" => true,
    "message" => "Login berhasil",
    "data" => [
        "id" => $user["id"],
        "username" => $user["username"],
        "nama" => $user["nama"]
    ]
]);
?>

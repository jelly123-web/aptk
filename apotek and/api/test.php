<?php
header("Content-Type: application/json");
echo json_encode([
    "status" => "ok",
    "message" => "PHP berjalan!",
    "document_root" => $_SERVER['DOCUMENT_ROOT']
]);
?>
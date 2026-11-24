<?php
require __DIR__ . '/config.php';

$total = (int)$pdo->query('SELECT COUNT(*) FROM eventos_catalogo')->fetchColumn();
$version = $pdo->query('SELECT VERSION()')->fetchColumn();

$pdo->beginTransaction();
$pdo->exec("INSERT INTO eventos_catalogo (nombre, tipo, fecha, lugar, cupos)
            VALUES ('__ping__', 'test', CURDATE(), 'test', 0)");
$escrituraOk = $pdo->lastInsertId() > 0;
$pdo->rollBack();

responder([
    'ok'          => true,
    'base'        => DB_NAME,
    'mysql'       => $version,
    'eventos'     => $total,
    'escritura'   => $escrituraOk,
    'hora_server' => date('Y-m-d H:i:s'),
]);

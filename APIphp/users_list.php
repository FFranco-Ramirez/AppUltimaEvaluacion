<?php
// Controlador de API para Usuarios: maneja listar, actualizar estado y eliminar.
header('Content-Type: application/json; charset=utf-8');
header('Access-Control-Allow-Origin: *');

require __DIR__ . '/db.php';

function respond($payload, $status = 200) {
    http_response_code($status);
    echo json_encode($payload, JSON_UNESCAPED_UNICODE);
    exit;
}

$method = $_SERVER['REQUEST_METHOD'];

// Si es GET, listamos los usuarios (lógica original)
if ($method === 'GET') {
    $departmentId = isset($_GET['department_id']) ? trim($_GET['department_id']) : null;
    if (!$departmentId || !ctype_digit($departmentId)) {
        respond(['ok' => false, 'error' => 'department_id requerido y debe ser numérico'], 400);
    }

    $sql = 'SELECT id_usuario, nombre, email, rol, estado, department_id FROM usuarios WHERE department_id = ? ORDER BY nombre ASC';

    try {
        $stmt = $pdo->prepare($sql);
        $stmt->execute([$departmentId]);
        $users = $stmt->fetchAll(PDO::FETCH_ASSOC);
        respond(['ok' => true, 'users' => $users]);
    } catch (Throwable $e) {
        respond(['ok' => false, 'error' => 'db_error', 'message' => $e->getMessage()], 500);
    }
}

// Si es POST, manejamos las acciones de actualizar o eliminar
if ($method === 'POST') {
    $input = json_decode(file_get_contents('php://input'), true);
    if (!$input || !isset($input['action'])) {
        respond(['ok' => false, 'error' => 'Acción no especificada en la solicitud POST.'], 400);
    }

    $action = $input['action'];

    try {
        switch ($action) {
            case 'update_status':
                if (!isset($input['user_id'], $input['status'])) {
                    respond(['ok' => false, 'error' => 'Campos requeridos: user_id, status'], 400);
                }
                $userId = (int)$input['user_id'];
                $status = strtoupper(trim($input['status']));
                if (!in_array($status, ['ACTIVO', 'INACTIVO'])) {
                    respond(['ok' => false, 'error' => 'Estado no válido.'], 400);
                }
                $stmt = $pdo->prepare('UPDATE usuarios SET estado = ? WHERE id_usuario = ?');
                $stmt->execute([$status, $userId]);
                respond(['ok' => $stmt->rowCount() > 0]);
                break;

            case 'delete':
                if (!isset($input['user_id'])) {
                    respond(['ok' => false, 'error' => 'Campo requerido: user_id'], 400);
                }
                $userId = (int)$input['user_id'];
                $stmt = $pdo->prepare('DELETE FROM usuarios WHERE id_usuario = ?');
                $stmt->execute([$userId]);
                respond(['ok' => $stmt->rowCount() > 0]);
                break;

            default:
                respond(['ok' => false, 'error' => 'Acción no reconocida.'], 400);
                break;
        }
    } catch (Throwable $e) {
        respond(['ok' => false, 'error' => 'db_error', 'message' => $e->getMessage()], 500);
    }
}

// Si el método no es GET ni POST
respond(['ok' => false, 'error' => 'Método no permitido.'], 405);
?>
"""Verifica la API de un servidor iniciado con MySQL usando cuentas ficticias."""
import base64
import json
import sys
import uuid
from urllib.request import Request, urlopen
from urllib.error import HTTPError
from concurrent.futures import ThreadPoolExecutor

BASE = (sys.argv[1] if len(sys.argv) > 1 else "http://localhost:8080").rstrip("/")
ADMIN = ("propietaria@aleyleo.local", "Artesania2026!")

def peticion(metodo, ruta, datos=None, cuenta=None, esperado=200):
    headers = {"Content-Type": "application/json"}
    if cuenta:
        headers["Authorization"] = "Basic " + base64.b64encode(":".join(cuenta).encode()).decode()
    req = Request(BASE + ruta, data=json.dumps(datos).encode() if datos is not None else None,
                  headers=headers, method=metodo)
    try:
        with urlopen(req, timeout=30) as respuesta:
            estado, cuerpo = respuesta.status, respuesta.read()
    except HTTPError as error:
        estado, cuerpo = error.code, error.read()
    assert estado == esperado, (metodo, ruta, estado, cuerpo.decode())
    return json.loads(cuerpo) if cuerpo else None

def ejecutar():
    cliente = ("prueba" + uuid.uuid4().hex + "@example.com", "Cliente2026!")
    otro = ("prueba" + uuid.uuid4().hex + "@example.com", "Cliente2026!")
    for cuenta in (cliente, otro):
        peticion("POST", "/api/auth/registro", {"nombre": "Camila Rojas", "mail": cuenta[0],
                 "direccion": "Los Robles 123", "pass": cuenta[1]}, esperado=201)
    peticion("GET", "/api/auth/me", cuenta=cliente)
    ficha = {"nombre": "Cuenco Brisa", "descripcion": "Pieza de cerámica elaborada a mano",
             "material": "Cerámica esmaltada", "categoria": "Cerámica", "precio": 12900,
             "stock": 1, "imagen": "cuenco"}
    producto = peticion("POST", "/api/admin/productos", ficha, ADMIN, 201)
    pid = producto["id"]
    peticion("DELETE", f"/api/admin/productos/{pid}", cuenta=cliente, esperado=403)
    solicitud = {"direccion": "Los Robles 123", "notas": "Timbre azul",
                 "lineas": [{"productoId": pid, "cantidad": 1}], "clave": str(uuid.uuid4())}
    # Dos conexiones independientes compiten por la última unidad.
    def comprar(cuenta):
        datos = dict(solicitud, clave=str(uuid.uuid4()))
        try:
            return peticion("POST", "/api/pedidos", datos, cuenta, 201)
        except AssertionError as error:
            assert error.args[0][2] == 400, str(error)
            return None
    with ThreadPoolExecutor(max_workers=2) as pool:
        resultados = list(pool.map(comprar, (cliente, otro)))
    assert sum(p is not None for p in resultados) == 1
    ganador = 0 if resultados[0] else 1
    pedido = resultados[ganador]
    cuenta = (cliente, otro)[ganador]
    ajena = (cliente, otro)[1 - ganador]
    assert pedido["total"] == 12900
    solicitud["clave"] = pedido["clave"]
    repetido = peticion("POST", "/api/pedidos", solicitud, cuenta, 201)
    assert repetido["id"] == pedido["id"]
    assert peticion("GET", f"/api/productos/{pid}")["stock"] == 0
    peticion("GET", f'/api/pedidos/{pedido["id"]}', cuenta=ajena, esperado=404)
    peticion("DELETE", f"/api/admin/productos/{pid}", cuenta=ADMIN, esperado=400)
    for estado in ("EN PREPARACIÓN", "FINALIZADA"):
        peticion("PATCH", f'/api/admin/pedidos/{pedido["id"]}/estado', {"estado": estado}, ADMIN)
    peticion("DELETE", f"/api/admin/productos/{pid}", cuenta=ADMIN, esperado=204)
    historial = peticion("GET", f'/api/pedidos/{pedido["id"]}', cuenta=cuenta)
    assert historial["estado"] == "FINALIZADA"
    assert historial["detalles"][0]["nombre"] == "Cuenco Brisa"
    peticion("GET", f"/api/productos/{pid}", esperado=404)
    print("Correcto: MySQL, cuentas, permisos, concurrencia de stock, reintento sin duplicados, estados, eliminación e historial.")

if __name__ == "__main__":
    ejecutar()

from unittest.mock import MagicMock

import pytest
from fastapi.testclient import TestClient
from firebase_admin import auth, exceptions, messaging
from google.api_core import exceptions as gexc

import main

ALERT = {
    "id": "1765800000000",
    "title": "Fuera de la zona segura",
    "description": "Lleva 20 minutos fuera de la zona.",
    "riskLevel": "HIGH",
    "method": "rules",
    "detectedAt": 1765800000000,
}
AUTH = {"Authorization": "Bearer token-valido"}


def doc(data, exists=True):
    d = MagicMock()
    d.exists = exists
    d.get.side_effect = lambda k: data.get(k)
    d.to_dict.return_value = data
    return d


class FakeDb:
    def __init__(self, links=(), users=None, error=None):
        self.links = [doc(l) for l in links]
        self.users = users or {}
        self.error = error
        self.field_paths = None

    def collection(self, name):
        col = MagicMock()
        if name == "links":
            query = MagicMock()
            query.get.side_effect = self._links
            col.where.return_value = query
        else:
            col.document.side_effect = lambda uid: uid
        return col

    def _links(self, timeout=None):
        if self.error:
            raise self.error
        return self.links

    def get_all(self, refs, field_paths=None, timeout=None):
        self.field_paths = field_paths
        for uid in refs:
            data = self.users.get(uid)
            yield doc(data or {}, exists=data is not None)


@pytest.fixture
def client(monkeypatch):
    monkeypatch.setattr(main.auth, "verify_id_token", lambda t: {"uid": "senior1"})
    sent = []
    monkeypatch.setattr(main.messaging, "send", lambda m: sent.append(m) or "ok")
    monkeypatch.setattr(main, "db", FakeDb())
    c = TestClient(main.app)  # sin "with": no inicializa Firebase de verdad
    c.sent = sent
    return c


def linked(monkeypatch, fid="fid-1"):
    db = FakeDb(
        links=[{"seniorUid": "senior1", "caregiverUid": "care1"}],
        users={"care1": {"fcmFid": fid} if fid else {}},
    )
    monkeypatch.setattr(main, "db", db)
    return db


def test_200_envia_data_con_prioridad_alta(client, monkeypatch):
    db = linked(monkeypatch)
    r = client.post("/alerts", json=ALERT, headers=AUTH)
    assert r.status_code == 200
    assert db.field_paths == ["fcmFid"]
    [m] = client.sent
    assert m.fid == "fid-1" and m.notification is None
    assert m.android.priority == "high"
    assert set(m.data) == {*ALERT, "sentAt"}
    assert all(isinstance(v, str) for v in m.data.values())


@pytest.mark.parametrize("headers", [{}, {"Authorization": "Basic x"}, {"Authorization": "Bearer "}])
def test_401_sin_token(client, headers):
    assert client.post("/alerts", json=ALERT, headers=headers).status_code == 401


def test_401_sin_token_antes_que_422(client):
    assert client.post("/alerts", json={}).status_code == 401


@pytest.mark.parametrize(
    "error",
    [
        ValueError("vacío"),
        auth.InvalidIdTokenError("mal"),
        auth.ExpiredIdTokenError("caducado", None),
    ],
)
def test_401_token_no_valido(client, monkeypatch, error):
    def fail(_):
        raise error

    monkeypatch.setattr(main.auth, "verify_id_token", fail)
    assert client.post("/alerts", json=ALERT, headers=AUTH).status_code == 401


def test_503_si_no_hay_certificados(client, monkeypatch):
    def fail(_):
        raise auth.CertificateFetchError("sin red", None)

    monkeypatch.setattr(main.auth, "verify_id_token", fail)
    assert client.post("/alerts", json=ALERT, headers=AUTH).status_code == 503


def test_404_sin_cuidador(client):
    r = client.post("/alerts", json=ALERT, headers=AUTH)
    assert r.status_code == 404 and r.json()["detail"] == "no_caregiver"


def test_409_cuidador_sin_fid(client, monkeypatch):
    linked(monkeypatch, fid=None)
    r = client.post("/alerts", json=ALERT, headers=AUTH)
    assert r.status_code == 409 and r.json()["detail"] == "no_device"


def test_409_fid_que_ya_no_existe(client, monkeypatch):
    linked(monkeypatch)

    def fail(_):
        raise messaging.UnregisteredError("no existe")

    monkeypatch.setattr(main.messaging, "send", fail)
    r = client.post("/alerts", json=ALERT, headers=AUTH)
    assert r.status_code == 409 and r.json()["detail"] == "no_device"


@pytest.mark.parametrize(
    "body",
    [
        {**ALERT, "title": "x" * 101},
        {**ALERT, "description": "x" * 501},
        {**ALERT, "riskLevel": "x" * 31},
        {**ALERT, "detectedAt": "1765800000000"},
        {k: v for k, v in ALERT.items() if k != "id"},
    ],
)
def test_422_cuerpo_no_valido(client, monkeypatch, body):
    linked(monkeypatch)
    assert client.post("/alerts", json=body, headers=AUTH).status_code == 422
    assert client.sent == []


def test_503_fallo_de_fcm(client, monkeypatch):
    linked(monkeypatch)

    def fail(_):
        raise exceptions.UnavailableError("caído")

    monkeypatch.setattr(main.messaging, "send", fail)
    assert client.post("/alerts", json=ALERT, headers=AUTH).status_code == 503


def test_503_fallo_de_firestore(client, monkeypatch):
    monkeypatch.setattr(main, "db", FakeDb(error=gexc.ServiceUnavailable("caído")))
    assert client.post("/alerts", json=ALERT, headers=AUTH).status_code == 503


def test_health_no_consulta_firebase(client, monkeypatch):
    monkeypatch.setattr(main, "db", None)
    assert client.get("/health").status_code == 200


@pytest.mark.parametrize("path", ["/docs", "/redoc", "/openapi.json"])
def test_sin_documentacion(client, path):
    assert client.get(path).status_code == 404


def test_log_sin_datos_sensibles(client, monkeypatch, caplog):
    linked(monkeypatch, fid="fid-secreto")
    caplog.set_level("INFO")
    client.post("/alerts", json=ALERT, headers={"Authorization": "Bearer token-secreto"})
    text = caplog.text
    assert ALERT["id"] in text
    for secret in ("token-secreto", "fid-secreto", ALERT["description"], "senior1"):
        assert secret not in text

"""evalrisk-notifier: recibe las alertas del Senior y las reenvía por FCM al Cuidador.

No guarda nada. Solo lee de Firestore los vínculos (`links`) y el `fcmFid` del Cuidador.
"""

import logging
import time
from contextlib import asynccontextmanager

import firebase_admin
from fastapi import Depends, FastAPI, Header, HTTPException, Request
from firebase_admin import auth, exceptions, firestore, messaging
from google.api_core import exceptions as gexc
from google.cloud.firestore_v1.base_query import FieldFilter
from pydantic import BaseModel, ConfigDict, Field

log = logging.getLogger("notifier")
logging.basicConfig(level=logging.INFO, format="%(asctime)s %(levelname)s %(message)s")

FIRESTORE_TIMEOUT_S = 10
db = None


def init_firebase():
    """Inicializa Firebase con la cuenta de servicio de GOOGLE_APPLICATION_CREDENTIALS."""
    global db
    if not firebase_admin._apps:
        firebase_admin.initialize_app(options={"httpTimeout": 10})
    db = firestore.client()


@asynccontextmanager
async def lifespan(_app):
    init_firebase()
    yield


app = FastAPI(lifespan=lifespan, docs_url=None, redoc_url=None, openapi_url=None)


class Alert(BaseModel):
    model_config = ConfigDict(strict=True)

    id: str = Field(min_length=1, max_length=30)
    title: str = Field(min_length=1, max_length=100)
    description: str = Field(max_length=500)
    riskLevel: str = Field(min_length=1, max_length=30)
    method: str = Field(min_length=1, max_length=30)
    detectedAt: int = Field(ge=0)


class DeliveryError(Exception):
    def __init__(self, status: int, code: str):
        super().__init__(code)
        self.status = status
        self.code = code


def senior_uid(authorization: str | None = Header(default=None)) -> str:
    scheme, _, token = (authorization or "").partition(" ")
    if scheme.lower() != "bearer" or not token.strip():
        raise HTTPException(401, "unauthorized", headers={"WWW-Authenticate": "Bearer"})
    try:
        return auth.verify_id_token(token.strip())["uid"]
    except auth.CertificateFetchError:
        log.warning("no se han podido descargar los certificados de Google")
        raise HTTPException(503, "unavailable")
    except (ValueError, auth.InvalidIdTokenError, auth.UserDisabledError):
        raise HTTPException(401, "unauthorized", headers={"WWW-Authenticate": "Bearer"})


def caregiver_fids(uid: str) -> list[str]:
    try:
        links = db.collection("links").where(filter=FieldFilter("seniorUid", "==", uid)).get(
            timeout=FIRESTORE_TIMEOUT_S
        )
        caregivers = {d.get("caregiverUid") for d in links} - {None}
        if not caregivers:
            raise DeliveryError(404, "no_caregiver")

        refs = [db.collection("users").document(c) for c in sorted(caregivers)]
        docs = db.get_all(refs, field_paths=["fcmFid"], timeout=FIRESTORE_TIMEOUT_S)
        fids = set()
        for doc in docs:
            fid = (doc.to_dict() or {}).get("fcmFid") if doc.exists else None
            if isinstance(fid, str) and fid:
                fids.add(fid)
    except gexc.GoogleAPICallError as e:
        log.warning("error de Firestore: %s", type(e).__name__)
        raise DeliveryError(503, "unavailable")
    if not fids:
        raise DeliveryError(409, "no_device")
    return sorted(fids)


def deliver(uid: str, alert: Alert) -> int:
    data = {
        "id": alert.id,
        "title": alert.title,
        "description": alert.description,
        "riskLevel": alert.riskLevel,
        "method": alert.method,
        "detectedAt": str(alert.detectedAt),
        "sentAt": str(int(time.time() * 1000)),
    }
    sent, transient = 0, False
    for fid in caregiver_fids(uid):
        message = messaging.Message(
            fid=fid, data=data, android=messaging.AndroidConfig(priority="high")
        )
        try:
            messaging.send(message)
            sent += 1
        except (messaging.UnregisteredError, messaging.SenderIdMismatchError):
            pass  # ese móvil ya no existe: cuenta como Cuidador sin móvil
        except exceptions.FirebaseError as e:
            log.warning("error de FCM: %s", type(e).__name__)
            transient = True
    if sent:
        return sent
    if transient:
        raise DeliveryError(503, "unavailable")
    raise DeliveryError(409, "no_device")


@app.middleware("http")
async def access_log(request: Request, call_next):
    start = time.monotonic()
    response = await call_next(request)
    if request.url.path != "/health":
        ms = (time.monotonic() - start) * 1000
        log.info("%s %s -> %d (%.0f ms)", request.method, request.url.path, response.status_code, ms)
    return response


@app.get("/health")
def health():
    return {"status": "ok"}


@app.post("/alerts")
def post_alert(alert: Alert, uid: str = Depends(senior_uid)):
    try:
        sent = deliver(uid, alert)
    except DeliveryError as e:
        log.info("alerta %s -> %d %s", alert.id, e.status, e.code)
        raise HTTPException(e.status, e.code)
    log.info("alerta %s -> 200 (%d envíos)", alert.id, sent)
    return {"status": "sent", "sent": sent}

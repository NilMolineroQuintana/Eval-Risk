"""Envía una alerta de prueba a los Cuidadores de un Senior, sin pasar por HTTP.

Uso: docker compose exec notifier python send_test.py <seniorUid>
"""

import sys
import time

import main


def run(uid: str) -> int:
    main.init_firebase()
    now = int(time.time() * 1000)
    alert = main.Alert(
        id=str(now),
        title="Alerta de prueba",
        description="Enviada con send_test.py desde el servidor.",
        riskLevel="TEST",
        method="send_test",
        detectedAt=now,
    )
    try:
        sent = main.deliver(uid, alert)
    except main.DeliveryError as e:
        print(f"{e.status} {e.code}")
        return 1
    print(f"200 enviada a {sent} móvil(es), id={alert.id}")
    return 0


if __name__ == "__main__":
    if len(sys.argv) != 2:
        sys.exit("Uso: python send_test.py <seniorUid>")
    sys.exit(run(sys.argv[1]))

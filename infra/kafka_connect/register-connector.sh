#!/usr/bin/env sh
set -eu

CONNECT_URL="${CONNECT_URL:-http://kafka-connect:8083}"

ORDERS_CONNECTOR_NAME="orders-outbox-connector"
PAYMENTS_CONNECTOR_NAME="payments-outbox-connector"

ORDERS_CONFIG="/config/orders-outbox-connector.json"
PAYMENTS_CONFIG="/config/payments-outbox-connector.json"

echo "Waiting for Kafka Connect at ${CONNECT_URL}..."

until curl -fsS "${CONNECT_URL}/connector-plugins" >/dev/null; do
  sleep 2
done

echo "Kafka Connect is ready."

echo "Registering ${ORDERS_CONNECTOR_NAME}..."
curl -fsS -X PUT \
  -H "Content-Type: application/json" \
  "${CONNECT_URL}/connectors/${ORDERS_CONNECTOR_NAME}/config" \
  --data @"${ORDERS_CONFIG}"

echo "Registering ${PAYMENTS_CONNECTOR_NAME}..."
curl -fsS -X PUT \
  -H "Content-Type: application/json" \
  "${CONNECT_URL}/connectors/${PAYMENTS_CONNECTOR_NAME}/config" \
  --data @"${PAYMENTS_CONFIG}"

echo "Connector registration completed."

echo "Current connectors:"
curl -s "${CONNECT_URL}/connectors"
echo
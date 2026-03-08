plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}
rootProject.name = "orders-payments-outbox"

include("orders_service")
include("payment_service")
include("contracts")
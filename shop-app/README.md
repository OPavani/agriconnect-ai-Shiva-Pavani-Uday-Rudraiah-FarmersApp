# AgriConnect AI — Shop Mobile Application (Phase 4)

Separate Flutter retailer application planned for Phase 4.

Will integrate with:
- Shop registration & licence upload (`/api/v1/shops/**`)
- Product catalogue, pricing & inventory management (`/api/v1/shops/{shopId}/products`, `/api/v1/shop-products/**`)
- Order fulfillment & shop-managed delivery batches (`/api/v1/shop/orders/**`, `/api/v1/shop/delivery-slots`, `/api/v1/shop/deliveries`)

Database schema for all shop, inventory, order, and delivery tables is already provisioned in `backend/src/main/resources/db/migration/V6__marketplace_order_delivery_communication_domain.sql`.

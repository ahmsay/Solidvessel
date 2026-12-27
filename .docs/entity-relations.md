# Entity Relationships

```mermaid
erDiagram
    keycloak_user["keycloak.user"] {
        varchar id PK
    }

    address["account.address"] {
        bigint id PK
        varchar customer_id
        varchar name
        varchar country
        varchar city
        varchar zip_code
        boolean is_primary
    }

    product["inventory.product"] {
        bigint id PK
        varchar name
        text description
        varchar brand
        varchar manufacturer
        numeric price
        varchar category
        varchar subcategory
        boolean is_available_in_region
    }
    product_attribute["inventory.product_attribute"] {
        bigint product_id PK, FK
        int attribute_order PK
        varchar key
        text value
    }
    warehouse["inventory.warehouse"] {
        bigint id PK
        varchar name
        varchar country
        varchar city
        varchar zip_code
    }
    stock["inventory.stock"] {
        bigint id PK
        bigint product_id FK
        bigint warehouse_id FK
        int quantity
    }

    customer["payment.customer"] {
        varchar id PK
        varchar address
    }
    cart["payment.cart"] {
        bigint id PK
        varchar customer_id
    }
    cart_product["payment.cart_product"] {
        bigint cart_id FK
        bigint product_id
        varchar name
        numeric price
        varchar category
        varchar subcategory
        int quantity
    }
    payment["payment.payment"] {
        bigint id PK
        varchar customer_id
        numeric total_price
        varchar status
    }
    payment_product["payment.payment_product"] {
        bigint payment_id FK
        bigint product_id
        varchar name
        numeric price
        varchar category
        varchar subcategory
        int quantity
    }

    orders["order.orders"] {
        bigint id PK
        varchar customer_id
        bigint payment_id
        varchar status
        varchar address
        varchar cancellation_reason
        varchar cancellation_explanation
        varchar recipient
    }

    product ||--o{ product_attribute : has
    product ||--o{ stock : "is stored as"
    warehouse ||--o{ stock : holds
    cart ||--o{ cart_product : contains
    payment ||--o{ payment_product : contains

    keycloak_user ||..o{ address : has
    keycloak_user ||..o| customer : "is copied to"
    keycloak_user ||..o| cart : has
    keycloak_user ||..o{ payment : makes
    keycloak_user ||..o{ orders : places
    product ||..o{ cart_product : "is copied to"
    product ||..o{ payment_product : "is copied to"
    payment ||..o| orders : creates
```

The entity relationships are shown above. Tables are named as `service.table`.

- Solid lines are foreign keys inside a database. Dashed lines are references between services, which only hold the id. There is no
actual db-to-db relation, so nothing enforces them.
- The `created_date`, `last_modified_date` and `version` columns that most tables have are left out.
- keycloak.user refers to the user table that is managed by Keycloak. Every user signed up into the system is treated as a customer,
and the `customer_id` columns hold the id of that user.
- payment.customer only holds the address of the customer, so that the payment service doesn't need to ask the account service for it.
- cart_product and payment_product tables hold their own copy of the product information along with the quantity in the cart or payment.
- A stock row holds the quantity of a product in a warehouse, so a product can be stored in many warehouses and a warehouse can store
many products. There is at most one stock row per product and warehouse. The quantity of a product is the sum of its stocks.
- When products are bought, the quantity is taken from the warehouse with the most stock first, and it's split between warehouses only
if none of them can cover it alone.
- A warehouse can't be deleted while it has products in stock. Deleting a product deletes its stocks.

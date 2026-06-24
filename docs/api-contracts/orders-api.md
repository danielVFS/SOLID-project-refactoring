# Orders API Contract

This document describes the API contract for Stage 1: the intentionally non-SOLID orders API.

Base URL:

```text
http://localhost:8080
```

## Domain Values

Payment methods:

- `CREDIT_CARD`
- `PIX`
- `BOLETO`

Order statuses:

- `PAYMENT_APPROVED`
- `WAITING_PAYMENT`

## Create Order

Creates an order with customer data, payment method, and one or more items.

```http
POST /orders
Content-Type: application/json
```

### Request Body

```json
{
  "customerName": "Ada Lovelace",
  "customerEmail": "ada@example.com",
  "paymentMethod": "PIX",
  "items": [
    {
      "productName": "SOLID Workshop",
      "quantity": 2,
      "unitPrice": 149.90
    }
  ]
}
```

### Request Fields

| Field | Type | Required | Notes |
| --- | --- | --- | --- |
| `customerName` | `string` | Yes | Must not be blank. |
| `customerEmail` | `string` | Yes | Must not be blank and must contain `@`. |
| `paymentMethod` | `string` | Yes | Accepted values: `CREDIT_CARD`, `PIX`, `BOLETO`. |
| `items` | `array` | Yes | Must contain at least one item. |
| `items[].productName` | `string` | Yes | Must not be blank. |
| `items[].quantity` | `number` | Yes | Must be greater than zero. |
| `items[].unitPrice` | `number` | Yes | Must be greater than zero. |

### Success Response

Status:

```http
201 Created
```

Body:

```json
{
  "id": 1,
  "customerName": "Ada Lovelace",
  "customerEmail": "ada@example.com",
  "paymentMethod": "PIX",
  "status": "PAYMENT_APPROVED",
  "total": 299.80,
  "paymentAuthorizationCode": "PIX-550e8400-e29b-41d4-a716-446655440000",
  "createdAt": "2026-06-23T23:50:00.000000Z",
  "items": [
    {
      "id": 1,
      "productName": "SOLID Workshop",
      "quantity": 2,
      "unitPrice": 149.90,
      "subtotal": 299.80
    }
  ]
}
```

### Response Fields

| Field | Type | Notes |
| --- | --- | --- |
| `id` | `number` | Generated order identifier. |
| `customerName` | `string` | Customer name from the request. |
| `customerEmail` | `string` | Customer email from the request. |
| `paymentMethod` | `string` | Payment method used for the order. |
| `status` | `string` | `PAYMENT_APPROVED` for `CREDIT_CARD` and `PIX`; `WAITING_PAYMENT` for `BOLETO`. |
| `total` | `number` | Sum of all item subtotals. |
| `paymentAuthorizationCode` | `string` | Simulated payment authorization code. |
| `createdAt` | `string` | Order creation timestamp in ISO-8601 format. |
| `items` | `array` | Persisted order items. |
| `items[].id` | `number` | Generated item identifier. |
| `items[].productName` | `string` | Product name from the request. |
| `items[].quantity` | `number` | Quantity from the request. |
| `items[].unitPrice` | `number` | Unit price from the request. |
| `items[].subtotal` | `number` | `quantity * unitPrice`. |

### Error Responses

Status:

```http
400 Bad Request
```

Possible validation failures:

- Missing request body.
- Blank customer name.
- Invalid customer email.
- Empty item list.
- Blank product name.
- Quantity less than or equal to zero.
- Unit price less than or equal to zero.
- Unknown payment method.

## Get Order By ID

Retrieves a single order by its identifier.

```http
GET /orders/{id}
```

### Path Parameters

| Parameter | Type | Required | Notes |
| --- | --- | --- | --- |
| `id` | `number` | Yes | Existing order identifier. |

### Success Response

Status:

```http
200 OK
```

Body:

```json
{
  "id": 1,
  "customerName": "Ada Lovelace",
  "customerEmail": "ada@example.com",
  "paymentMethod": "PIX",
  "status": "PAYMENT_APPROVED",
  "total": 299.80,
  "paymentAuthorizationCode": "PIX-550e8400-e29b-41d4-a716-446655440000",
  "createdAt": "2026-06-23T23:50:00.000000Z",
  "items": [
    {
      "id": 1,
      "productName": "SOLID Workshop",
      "quantity": 2,
      "unitPrice": 149.90,
      "subtotal": 299.80
    }
  ]
}
```

The response body has the same shape as the create order response.

### Error Responses

Status:

```http
404 Not Found
```

Returned when no order exists for the provided `id`.

## Example Requests

Create an order:

```bash
curl -X POST http://localhost:8080/orders \
  -H 'Content-Type: application/json' \
  -d '{
    "customerName": "Ada Lovelace",
    "customerEmail": "ada@example.com",
    "paymentMethod": "PIX",
    "items": [
      {
        "productName": "SOLID Workshop",
        "quantity": 2,
        "unitPrice": 149.90
      }
    ]
  }'
```

Get an order by ID:

```bash
curl http://localhost:8080/orders/1
```

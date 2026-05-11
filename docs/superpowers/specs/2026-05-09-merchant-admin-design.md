# Merchant Admin System Design Spec

**Date**: 2026-05-09
**Status**: Approved

## Overview

Multi-tenant SaaS backend management system for retail goods merchants. Merchants manage products, promotions, packages, and revenue in one place.

## Tech Stack

| Layer | Choice |
|-------|--------|
| Frontend | Vue 3 + Element Plus + Pinia + Axios |
| Backend | Spring Boot + MyBatis-Plus |
| Database | MySQL |
| Auth | JWT (localStorage + Axios interceptor) |

## Architecture

Monolithic application with tenant isolation via `merchant_id` column. MyBatis-Plus tenant interceptor auto-injects `WHERE merchant_id = ?` into all business queries. Merchants share the same database; tenant isolation is at the row level.

```
Vue 3 + Element Plus  →  Axios (JWT)  →  Spring Boot REST API  →  MySQL
```

## Database Core Tables

### Merchant & User
- **merchant**: id, name, phone, status, created_at
- **user**: id, merchant_id, username, password, role(ADMIN/OPERATOR), status

### Product
- **category**: id, merchant_id, name, parent_id, sort
- **product**: id, merchant_id, category_id, name, description, cover_image, status(ON_SHELF/OFF_SHELF), original_price, selling_price, cost_price, stock, unit, sales_volume, sort
- **sku**: id, product_id, merchant_id, spec_name, spec_value, price, stock

### Promotion
- **promotion**: id, merchant_id, name, type(FULL_REDUCTION/FULL_DISCOUNT/GIFT/FLASH_SALE/COUPON), rule_config(JSON), start_time, end_time, status, priority
- **promotion_product**: id, promotion_id, product_id
- **coupon**: id, merchant_id, name, type(REDUCTION/DISCOUNT), rule_config, total_count, received_count, used_count, start_time, end_time

### Package
- **package**: id, merchant_id, name, type(COMBO/TIER), combo_config(JSON), tier_config(JSON), combo_price, status

### Revenue
- **revenue_record**: id, merchant_id, order_no, product_id, product_name(snapshot), quantity, unit_price, total_amount, cost, profit, source(MANUAL/SYNC/SYSTEM), record_time
- **daily_revenue**: id, merchant_id, record_date, total_amount, total_cost, total_profit, order_count

Design principles:
- All business tables have `merchant_id` for tenant isolation
- Promotion rules use JSON columns for flexible configuration
- `product_name` in revenue_record is a snapshot to prevent data distortion after product rename
- `daily_revenue` is a materialized summary for dashboard performance

## API Design

### Auth
- `POST /api/auth/login` — returns JWT

### Products
- `GET /api/products` — paginated list (filter by category/status/keyword)
- `GET /api/products/{id}` — detail
- `POST /api/products` — create
- `PUT /api/products/{id}` — update
- `PATCH /api/products/{id}/status` — toggle on/off shelf
- `PATCH /api/products/{id}/price` — adjust price
- `DELETE /api/products/{id}` — delete

### Categories
- `GET /api/categories` — tree
- `POST /api/categories` — create
- `PUT /api/categories/{id}` — update
- `DELETE /api/categories/{id}` — delete

### SKUs
- `POST /api/products/{id}/skus` — add
- `PUT /api/skus/{id}` — update
- `DELETE /api/skus/{id}` — delete

### Promotions
- `GET /api/promotions` — list
- `GET /api/promotions/{id}` — detail
- `POST /api/promotions` — create
- `PUT /api/promotions/{id}` — update
- `PUT /api/promotions/{id}/end` — end early
- `DELETE /api/promotions/{id}` — delete (only not-started)

### Coupons
- `GET /api/coupons` — list
- `POST /api/coupons` — create template
- `PUT /api/coupons/{id}` — update
- `DELETE /api/coupons/{id}` — delete

### Packages
- `GET /api/packages` — list
- `GET /api/packages/{id}` — detail
- `POST /api/packages` — create
- `PUT /api/packages/{id}` — update
- `DELETE /api/packages/{id}` — delete

### Revenue
- `GET /api/revenue/records` — paginated, date filterable
- `POST /api/revenue/records` — manual entry
- `GET /api/revenue/daily-summary` — by date range
- `GET /api/revenue/stats` — today/week/month summary
- `POST /api/revenue/sync` — external sync (API Key auth)

## Frontend Routes

```
/login                         Login page
/                              Main layout (sidebar + topbar + content)
├── /products                  → redirect to /products/list
│   ├── /products/list         Product list
│   ├── /products/create       Create product (page)
│   ├── /products/:id/edit     Edit product (page)
│   └── /categories            Category management
├── /promotions
│   ├── /promotions/list       Activity list
│   ├── /promotions/create     Create promotion (page)
│   ├── /promotions/:id/edit   Edit promotion (page)
│   └── /coupons               Coupon list
│       ├── /coupons/create    Create coupon (page)
│       └── /coupons/:id/edit  Edit coupon (page)
├── /packages
│   ├── /packages/list         Package list
│   ├── /packages/create       Create package (page)
│   └── /packages/:id/edit     Edit package (page)
└── /revenue
    ├── /revenue/records       Revenue details
    ├── /revenue/summary       Daily summary
    └── /revenue/dashboard     Dashboard (charts)
```

Simple forms use Element Plus Dialog; complex forms (promotion rules, package config) use dedicated pages.

## UI Style

- Layout: sidebar navigation (left) + content area (right)
- Sidebar style: light background (#fafafa), brand color (#1890ff) left border on active item, grouped with section labels
- Follows Element Plus default theme

## Pinia Stores

- `auth` — token, user info, merchant_id
- `product` — product list, category tree, current editing product
- `promotion` — activity list, coupon list, current editing item
- `package` — package list, current editing package
- `revenue` — revenue records, daily summaries, dashboard data
- `app` — sidebar collapsed, global loading

## Backend Package Structure

```
com.merchant.admin
├── config/        WebConfig, MyBatisPlusConfig, TenantInterceptor
├── security/      JwtFilter, JwtUtil
├── controller/    ProductController, PromotionController, PackageController, RevenueController, AuthController
├── service/       interfaces + impl
├── mapper/        MyBatis Mapper
├── entity/        DO entities
├── dto/           Request/Response DTOs
├── common/        Result, PageResult, BizException, GlobalExceptionHandler
└── enums/         Status enums
```

## Error Handling

- Backend: unified `Result<T>` response `{ code, message, data }`, `GlobalExceptionHandler` catches business and validation exceptions
- Frontend: Axios response interceptor handles 401 (redirect login), 403 (permission denied), 500 (server error); individual pages handle remaining errors
- Validation: Element Plus Form rules + `@Valid` on backend (dual validation)

## Key Page Designs

### Promotion Create/Edit Page
- Basic info section: name, type selector, start/end time
- Rule section: dynamic rule entries (add/remove), each rule = condition + effect
- Applicable products: default "store-wide" or select specific products
- Save with validation

### Package Create/Edit Page
- Basic info: name, type (COMBO/TIER)
- COMBO mode: dynamic product rows (select product + quantity), auto-sum original prices, set combo price
- TIER mode: tier rules table (min_qty → discount %)
- Save with validation

### Revenue Dashboard
- Top stat cards: today revenue, today orders, week revenue, month profit
- 7-day revenue trend chart (bar/line chart, using ECharts or Element Plus compatible)
- Top 5 products sales ranking
- Date range filter + export button

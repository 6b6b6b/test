# Merchant Admin System Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Build a multi-tenant retail goods management SaaS with product listing, promotion engine, package configuration, and revenue dashboard.

**Architecture:** Monolithic Spring Boot backend with MyBatis-Plus tenant isolation + Vue 3 / Element Plus SPA frontend with JWT auth.

**Tech Stack:** Java 17, Spring Boot 3, MyBatis-Plus 3.5, MySQL 8, Vue 3, Element Plus, Pinia, Vite, Axios

---

### Task 1: Initialize Spring Boot project with Maven

**Files:**
- Create: `pom.xml`
- Create: `src/main/java/com/merchant/admin/AdminApplication.java`
- Create: `src/main/resources/application.yml`

- [ ] **Step 1: Write pom.xml**

```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 https://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>
    <parent>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-parent</artifactId>
        <version>3.2.5</version>
    </parent>
    <groupId>com.merchant</groupId>
    <artifactId>admin</artifactId>
    <version>1.0.0</version>
    <name>merchant-admin</name>

    <properties>
        <java.version>17</java.version>
        <mybatis-plus.version>3.5.7</mybatis-plus.version>
    </properties>

    <dependencies>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-web</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-validation</artifactId>
        </dependency>
        <dependency>
            <groupId>com.baomidou</groupId>
            <artifactId>mybatis-plus-spring-boot3-starter</artifactId>
            <version>${mybatis-plus.version}</version>
        </dependency>
        <dependency>
            <groupId>com.mysql</groupId>
            <artifactId>mysql-connector-j</artifactId>
        </dependency>
        <dependency>
            <groupId>io.jsonwebtoken</groupId>
            <artifactId>jjwt-api</artifactId>
            <version>0.12.5</version>
        </dependency>
        <dependency>
            <groupId>io.jsonwebtoken</groupId>
            <artifactId>jjwt-impl</artifactId>
            <version>0.12.5</version>
            <scope>runtime</scope>
        </dependency>
        <dependency>
            <groupId>io.jsonwebtoken</groupId>
            <artifactId>jjwt-jackson</artifactId>
            <version>0.12.5</version>
            <scope>runtime</scope>
        </dependency>
        <dependency>
            <groupId>org.projectlombok</groupId>
            <artifactId>lombok</artifactId>
            <optional>true</optional>
        </dependency>
    </dependencies>

    <build>
        <plugins>
            <plugin>
                <groupId>org.springframework.boot</groupId>
                <artifactId>spring-boot-maven-plugin</artifactId>
                <configuration>
                    <excludes>
                        <exclude>
                            <groupId>org.projectlombok</groupId>
                            <artifactId>lombok</artifactId>
                        </exclude>
                    </excludes>
                </configuration>
            </plugin>
        </plugins>
    </build>
</project>
```

- [ ] **Step 2: Write AdminApplication.java**

```java
package com.merchant.admin;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class AdminApplication {
    public static void main(String[] args) {
        SpringApplication.run(AdminApplication.class, args);
    }
}
```

- [ ] **Step 3: Write application.yml**

```yaml
server:
  port: 8080

spring:
  datasource:
    url: jdbc:mysql://localhost:3306/merchant_admin?useUnicode=true&characterEncoding=utf-8&serverTimezone=Asia/Shanghai
    username: root
    password: your_password
    driver-class-name: com.mysql.cj.jdbc.Driver

mybatis-plus:
  mapper-locations: classpath*:/mapper/**/*.xml
  type-aliases-package: com.merchant.admin.entity
  configuration:
    map-underscore-to-camel-case: true
    log-impl: org.apache.ibatis.logging.stdout.StdOutImpl

jwt:
  secret: your-256-bit-secret-key-change-in-production
  expiration: 86400000
```

- [ ] **Step 4: Verify project compiles**

Run: `mvn compile -q`
Expected: BUILD SUCCESS

- [ ] **Step 5: Commit**

```bash
git add pom.xml src/main/java/com/merchant/admin/AdminApplication.java src/main/resources/application.yml
git commit -m "feat: initialize Spring Boot project with Maven"
```

---

### Task 2: Initialize Vue 3 frontend project

**Files:**
- Create: `admin-web/package.json`
- Create: `admin-web/vite.config.js`
- Create: `admin-web/index.html`
- Create: `admin-web/src/main.js`
- Create: `admin-web/src/App.vue`

- [ ] **Step 1: Create admin-web directory and package.json**

```bash
mkdir -p admin-web/src admin-web/public
```

```json
{
  "name": "merchant-admin-web",
  "version": "1.0.0",
  "private": true,
  "scripts": {
    "dev": "vite",
    "build": "vite build",
    "preview": "vite preview"
  },
  "dependencies": {
    "vue": "^3.4.0",
    "vue-router": "^4.3.0",
    "pinia": "^2.1.0",
    "element-plus": "^2.7.0",
    "@element-plus/icons-vue": "^2.3.0",
    "axios": "^1.7.0",
    "echarts": "^5.5.0"
  },
  "devDependencies": {
    "@vitejs/plugin-vue": "^5.0.0",
    "vite": "^5.2.0"
  }
}
```

- [ ] **Step 2: Write vite.config.js**

```javascript
import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'

export default defineConfig({
  plugins: [vue()],
  server: {
    port: 3000,
    proxy: {
      '/api': {
        target: 'http://localhost:8080',
        changeOrigin: true
      }
    }
  }
})
```

- [ ] **Step 3: Write index.html**

```html
<!DOCTYPE html>
<html lang="zh-CN">
<head>
  <meta charset="UTF-8" />
  <meta name="viewport" content="width=device-width, initial-scale=1.0" />
  <title>商家后台管理系统</title>
</head>
<body>
  <div id="app"></div>
  <script type="module" src="/src/main.js"></script>
</body>
</html>
```

- [ ] **Step 4: Write src/main.js**

```javascript
import { createApp } from 'vue'
import { createPinia } from 'pinia'
import ElementPlus from 'element-plus'
import 'element-plus/dist/index.css'
import zhCn from 'element-plus/dist/locale/zh-cn.mjs'
import * as ElementPlusIconsVue from '@element-plus/icons-vue'
import App from './App.vue'
import router from './router'

const app = createApp(App)
app.use(createPinia())
app.use(router)
app.use(ElementPlus, { locale: zhCn })
for (const [key, component] of Object.entries(ElementPlusIconsVue)) {
  app.component(key, component)
}
app.mount('#app')
```

- [ ] **Step 5: Write src/App.vue**

```vue
<template>
  <router-view />
</template>
```

- [ ] **Step 6: Install dependencies**

Run: `cd admin-web && npm install`
Expected: packages installed without errors

- [ ] **Step 7: Commit**

```bash
git add admin-web/
git commit -m "feat: initialize Vue 3 frontend with Vite"
```

---

### Task 3: Database schema

**Files:**
- Create: `src/main/resources/db/schema.sql`

- [ ] **Step 1: Write complete schema.sql**

```sql
CREATE DATABASE IF NOT EXISTS merchant_admin DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE merchant_admin;

-- 商家
CREATE TABLE merchant (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL COMMENT '商家名称',
    phone VARCHAR(20) COMMENT '联系电话',
    status TINYINT DEFAULT 1 COMMENT '状态 1启用 0禁用',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB COMMENT='商家';

-- 用户
CREATE TABLE user (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    merchant_id BIGINT NOT NULL COMMENT '所属商家',
    username VARCHAR(50) NOT NULL COMMENT '用户名',
    password VARCHAR(255) NOT NULL COMMENT '密码(BCrypt)',
    role VARCHAR(20) NOT NULL DEFAULT 'ADMIN' COMMENT '角色 ADMIN/OPERATOR',
    status TINYINT DEFAULT 1 COMMENT '状态 1启用 0禁用',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_merchant_username (merchant_id, username)
) ENGINE=InnoDB COMMENT='用户';

-- 商品分类
CREATE TABLE category (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    merchant_id BIGINT NOT NULL,
    name VARCHAR(50) NOT NULL COMMENT '分类名称',
    parent_id BIGINT DEFAULT 0 COMMENT '父级分类ID，0为顶级',
    sort INT DEFAULT 0 COMMENT '排序',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    KEY idx_merchant (merchant_id)
) ENGINE=InnoDB COMMENT='商品分类';

-- 商品
CREATE TABLE product (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    merchant_id BIGINT NOT NULL,
    category_id BIGINT COMMENT '分类ID',
    name VARCHAR(200) NOT NULL COMMENT '商品名称',
    description TEXT COMMENT '商品描述',
    cover_image VARCHAR(500) COMMENT '封面图',
    status VARCHAR(20) NOT NULL DEFAULT 'ON_SHELF' COMMENT 'ON_SHELF上架 OFF_SHELF下架',
    original_price DECIMAL(12,2) NOT NULL DEFAULT 0 COMMENT '原价',
    selling_price DECIMAL(12,2) NOT NULL DEFAULT 0 COMMENT '售价',
    cost_price DECIMAL(12,2) NOT NULL DEFAULT 0 COMMENT '成本价',
    stock INT NOT NULL DEFAULT 0 COMMENT '库存',
    unit VARCHAR(20) DEFAULT '件' COMMENT '单位',
    sales_volume INT DEFAULT 0 COMMENT '销量',
    sort INT DEFAULT 0 COMMENT '排序',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    KEY idx_merchant (merchant_id),
    KEY idx_merchant_category (merchant_id, category_id),
    KEY idx_merchant_status (merchant_id, status)
) ENGINE=InnoDB COMMENT='商品';

-- SKU
CREATE TABLE sku (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    product_id BIGINT NOT NULL,
    merchant_id BIGINT NOT NULL,
    spec_name VARCHAR(50) NOT NULL COMMENT '规格名 如颜色',
    spec_value VARCHAR(100) NOT NULL COMMENT '规格值 如红色',
    price DECIMAL(12,2) COMMENT '规格价，覆盖商品售价',
    stock INT COMMENT '规格库存，覆盖商品库存',
    KEY idx_product (product_id),
    KEY idx_merchant (merchant_id)
) ENGINE=InnoDB COMMENT='商品SKU';

-- 促销活动
CREATE TABLE promotion (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    merchant_id BIGINT NOT NULL,
    name VARCHAR(100) NOT NULL COMMENT '活动名称',
    type VARCHAR(30) NOT NULL COMMENT '类型 FULL_REDUCTION/FULL_DISCOUNT/GIFT/FLASH_SALE',
    rule_config JSON COMMENT '规则配置',
    start_time DATETIME NOT NULL COMMENT '开始时间',
    end_time DATETIME NOT NULL COMMENT '结束时间',
    status VARCHAR(20) NOT NULL DEFAULT 'NOT_STARTED' COMMENT 'NOT_STARTED/IN_PROGRESS/ENDED',
    priority INT DEFAULT 0 COMMENT '优先级，数字越大越高',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    KEY idx_merchant (merchant_id),
    KEY idx_time (start_time, end_time)
) ENGINE=InnoDB COMMENT='促销活动';

-- 活动商品关联
CREATE TABLE promotion_product (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    promotion_id BIGINT NOT NULL,
    product_id BIGINT NOT NULL,
    KEY idx_promotion (promotion_id),
    UNIQUE KEY uk_promo_product (promotion_id, product_id)
) ENGINE=InnoDB COMMENT='促销商品关联';

-- 优惠券模板
CREATE TABLE coupon (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    merchant_id BIGINT NOT NULL,
    name VARCHAR(100) NOT NULL COMMENT '券名称',
    type VARCHAR(20) NOT NULL COMMENT '类型 REDUCTION满减 DISCOUNT折扣',
    rule_config JSON COMMENT '规则 {"threshold":200,"value":30} 或 {"discount":0.85}',
    total_count INT NOT NULL DEFAULT 0 COMMENT '发行总量',
    received_count INT DEFAULT 0 COMMENT '已领取',
    used_count INT DEFAULT 0 COMMENT '已使用',
    start_time DATETIME NOT NULL,
    end_time DATETIME NOT NULL,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    KEY idx_merchant (merchant_id)
) ENGINE=InnoDB COMMENT='优惠券';

-- 套餐
CREATE TABLE package (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    merchant_id BIGINT NOT NULL,
    name VARCHAR(100) NOT NULL COMMENT '套餐名称',
    type VARCHAR(20) NOT NULL COMMENT '类型 COMBO组合 TIER阶梯',
    combo_config JSON COMMENT '组合配置 [{"product_id":1,"qty":2}]',
    tier_config JSON COMMENT '阶梯配置 [{"min_qty":2,"discount":0.8}]',
    combo_price DECIMAL(12,2) COMMENT '组合打包价',
    status TINYINT DEFAULT 1 COMMENT '1启用 0禁用',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    KEY idx_merchant (merchant_id)
) ENGINE=InnoDB COMMENT='套餐';

-- 收入明细
CREATE TABLE revenue_record (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    merchant_id BIGINT NOT NULL,
    order_no VARCHAR(50) COMMENT '订单号',
    product_id BIGINT COMMENT '商品ID',
    product_name VARCHAR(200) COMMENT '商品名称快照',
    quantity INT NOT NULL DEFAULT 1 COMMENT '数量',
    unit_price DECIMAL(12,2) NOT NULL COMMENT '单价',
    total_amount DECIMAL(12,2) NOT NULL COMMENT '总金额',
    cost DECIMAL(12,2) DEFAULT 0 COMMENT '成本',
    profit DECIMAL(12,2) DEFAULT 0 COMMENT '利润',
    source VARCHAR(20) NOT NULL DEFAULT 'MANUAL' COMMENT '来源 MANUAL/SYNC/SYSTEM',
    record_time DATETIME NOT NULL COMMENT '收入发生时间',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    KEY idx_merchant (merchant_id),
    KEY idx_merchant_time (merchant_id, record_time),
    KEY idx_merchant_product (merchant_id, product_id)
) ENGINE=InnoDB COMMENT='收入明细';

-- 每日汇总
CREATE TABLE daily_revenue (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    merchant_id BIGINT NOT NULL,
    record_date DATE NOT NULL COMMENT '日期',
    total_amount DECIMAL(14,2) NOT NULL DEFAULT 0 COMMENT '总收入',
    total_cost DECIMAL(14,2) NOT NULL DEFAULT 0 COMMENT '总成本',
    total_profit DECIMAL(14,2) NOT NULL DEFAULT 0 COMMENT '总利润',
    order_count INT NOT NULL DEFAULT 0 COMMENT '订单数',
    UNIQUE KEY uk_merchant_date (merchant_id, record_date)
) ENGINE=InnoDB COMMENT='每日收入汇总';

-- 初始数据
INSERT INTO merchant (id, name, phone) VALUES (1, '测试商家', '13800000000');
INSERT INTO user (merchant_id, username, password, role) VALUES (1, 'admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5Eh', 'ADMIN');
```

- [ ] **Step 2: Execute schema in MySQL**

```bash
mysql -u root -p < src/main/resources/db/schema.sql
```

- [ ] **Step 3: Commit**

```bash
git add src/main/resources/db/schema.sql
git commit -m "feat: add database schema with all tables"
```

---

### Task 4: Common infrastructure classes

**Files:**
- Create: `src/main/java/com/merchant/admin/common/Result.java`
- Create: `src/main/java/com/merchant/admin/common/PageResult.java`
- Create: `src/main/java/com/merchant/admin/common/BizException.java`
- Create: `src/main/java/com/merchant/admin/common/GlobalExceptionHandler.java`
- Create: `src/main/java/com/merchant/admin/enums/ProductStatus.java`
- Create: `src/main/java/com/merchant/admin/enums/PromotionType.java`
- Create: `src/main/java/com/merchant/admin/enums/RevenueSource.java`
- Create: `src/main/java/com/merchant/admin/enums/PackageType.java`

- [ ] **Step 1: Write Result.java**

```java
package com.merchant.admin.common;

import lombok.Data;

@Data
public class Result<T> {
    private int code;
    private String message;
    private T data;

    public static <T> Result<T> success(T data) {
        Result<T> r = new Result<>();
        r.code = 200;
        r.message = "success";
        r.data = data;
        return r;
    }

    public static <T> Result<T> success() {
        return success(null);
    }

    public static <T> Result<T> error(int code, String message) {
        Result<T> r = new Result<>();
        r.code = code;
        r.message = message;
        return r;
    }

    public static <T> Result<T> error(String message) {
        return error(500, message);
    }
}
```

- [ ] **Step 2: Write PageResult.java**

```java
package com.merchant.admin.common;

import lombok.Data;
import java.util.List;

@Data
public class PageResult<T> {
    private List<T> records;
    private long total;
    private long page;
    private long pageSize;

    public static <T> PageResult<T> of(List<T> records, long total, long page, long pageSize) {
        PageResult<T> r = new PageResult<>();
        r.records = records;
        r.total = total;
        r.page = page;
        r.pageSize = pageSize;
        return r;
    }
}
```

- [ ] **Step 3: Write BizException.java**

```java
package com.merchant.admin.common;

import lombok.Getter;

@Getter
public class BizException extends RuntimeException {
    private final int code;

    public BizException(int code, String message) {
        super(message);
        this.code = code;
    }

    public BizException(String message) {
        this(500, message);
    }
}
```

- [ ] **Step 4: Write GlobalExceptionHandler.java**

```java
package com.merchant.admin.common;

import org.springframework.http.HttpStatus;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(BizException.class)
    public Result<Void> handleBiz(BizException e) {
        return Result.error(e.getCode(), e.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Result<Void> handleValid(MethodArgumentNotValidException e) {
        FieldError field = e.getBindingResult().getFieldError();
        String msg = field == null ? "参数校验失败" : field.getDefaultMessage();
        return Result.error(400, msg);
    }

    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public Result<Void> handleOther(Exception e) {
        return Result.error(500, "服务器内部错误");
    }
}
```

- [ ] **Step 5: Write enums**

```java
package com.merchant.admin.enums;

public enum ProductStatus {
    ON_SHELF, OFF_SHELF
}
```

```java
package com.merchant.admin.enums;

public enum PromotionType {
    FULL_REDUCTION, FULL_DISCOUNT, GIFT, FLASH_SALE
}
```

```java
package com.merchant.admin.enums;

public enum RevenueSource {
    MANUAL, SYNC, SYSTEM
}
```

```java
package com.merchant.admin.enums;

public enum PackageType {
    COMBO, TIER
}
```

- [ ] **Step 6: Commit**

```bash
git add src/main/java/com/merchant/admin/common/ src/main/java/com/merchant/admin/enums/
git commit -m "feat: add common Result, PageResult, BizException, enums"
```

---

### Task 5: JWT security

**Files:**
- Create: `src/main/java/com/merchant/admin/security/JwtUtil.java`
- Create: `src/main/java/com/merchant/admin/security/JwtFilter.java`

- [ ] **Step 1: Write JwtUtil.java**

```java
package com.merchant.admin.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

@Component
public class JwtUtil {

    private final SecretKey key;
    private final long expiration;

    public JwtUtil(@Value("${jwt.secret}") String secret,
                   @Value("${jwt.expiration}") long expiration) {
        this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.expiration = expiration;
    }

    public String generateToken(Long userId, Long merchantId, String role) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("userId", userId);
        claims.put("merchantId", merchantId);
        claims.put("role", role);
        return Jwts.builder()
                .claims(claims)
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + expiration))
                .signWith(key)
                .compact();
    }

    public Claims parseToken(String token) {
        return Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}
```

- [ ] **Step 2: Write JwtFilter.java**

```java
package com.merchant.admin.security;

import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class JwtFilter extends OncePerRequestFilter {

    private static final ThreadLocal<Long> USER_ID = new ThreadLocal<>();
    private static final ThreadLocal<Long> MERCHANT_ID = new ThreadLocal<>();

    private final JwtUtil jwtUtil;

    public JwtFilter(JwtUtil jwtUtil) {
        this.jwtUtil = jwtUtil;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain chain) throws ServletException, IOException {
        String path = request.getRequestURI();
        if (path.equals("/api/auth/login") || path.equals("/api/revenue/sync")) {
            chain.doFilter(request, response);
            return;
        }

        String header = request.getHeader("Authorization");
        if (!StringUtils.hasText(header) || !header.startsWith("Bearer ")) {
            response.setStatus(401);
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write("{\"code\":401,\"message\":\"未登录\"}");
            return;
        }

        try {
            Claims claims = jwtUtil.parseToken(header.substring(7));
            USER_ID.set(claims.get("userId", Long.class));
            MERCHANT_ID.set(claims.get("merchantId", Long.class));
            chain.doFilter(request, response);
        } catch (Exception e) {
            response.setStatus(401);
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write("{\"code\":401,\"message\":\"Token无效或已过期\"}");
        } finally {
            USER_ID.remove();
            MERCHANT_ID.remove();
        }
    }

    public static Long getUserId() { return USER_ID.get(); }
    public static Long getMerchantId() { return MERCHANT_ID.get(); }
}
```

- [ ] **Step 3: Commit**

```bash
git add src/main/java/com/merchant/admin/security/
git commit -m "feat: add JWT utility and filter"
```

---

### Task 6: MyBatis-Plus config and tenant interceptor

**Files:**
- Create: `src/main/java/com/merchant/admin/config/MyBatisPlusConfig.java`
- Create: `src/main/java/com/merchant/admin/config/WebConfig.java`

- [ ] **Step 1: Write MyBatisPlusConfig.java (with tenant interceptor)**

```java
package com.merchant.admin.config;

import com.baomidou.mybatisplus.annotation.DbType;
import com.baomidou.mybatisplus.extension.plugins.MybatisPlusInterceptor;
import com.baomidou.mybatisplus.extension.plugins.inner.PaginationInnerInterceptor;
import com.baomidou.mybatisplus.extension.plugins.inner.TenantLineInnerInterceptor;
import com.merchant.admin.security.JwtFilter;
import net.sf.jsqlparser.expression.Expression;
import net.sf.jsqlparser.expression.LongValue;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Set;

@Configuration
public class MyBatisPlusConfig {

    private static final Set<String> NO_TENANT_TABLES = Set.of("merchant", "user");

    @Bean
    public MybatisPlusInterceptor mybatisPlusInterceptor() {
        MybatisPlusInterceptor interceptor = new MybatisPlusInterceptor();

        TenantLineInnerInterceptor tenant = new TenantLineInnerInterceptor();
        tenant.setTenantLineHandler(new TenantLineHandler() {
            @Override
            public Expression getTenantId() {
                Long merchantId = JwtFilter.getMerchantId();
                if (merchantId == null) merchantId = 1L; // fallback for login
                return new LongValue(merchantId);
            }

            @Override
            public String getTenantIdColumn() {
                return "merchant_id";
            }

            @Override
            public boolean ignoreTable(String tableName) {
                return NO_TENANT_TABLES.contains(tableName);
            }
        });
        interceptor.addInnerInterceptor(tenant);
        interceptor.addInnerInterceptor(new PaginationInnerInterceptor(DbType.MYSQL));
        return interceptor;
    }
}
```

- [ ] **Step 2: Write WebConfig.java (CORS)**

```java
package com.merchant.admin.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/api/**")
                .allowedOrigins("http://localhost:3000")
                .allowedMethods("*")
                .allowedHeaders("*")
                .allowCredentials(true);
    }
}
```

- [ ] **Step 3: Commit**

```bash
git add src/main/java/com/merchant/admin/config/
git commit -m "feat: add MyBatis-Plus tenant interceptor and CORS config"
```

---

### Task 7: Entity classes

**Files:**
- Create: `src/main/java/com/merchant/admin/entity/Merchant.java`
- Create: `src/main/java/com/merchant/admin/entity/User.java`
- Create: `src/main/java/com/merchant/admin/entity/Category.java`
- Create: `src/main/java/com/merchant/admin/entity/Product.java`
- Create: `src/main/java/com/merchant/admin/entity/Sku.java`
- Create: `src/main/java/com/merchant/admin/entity/Promotion.java`
- Create: `src/main/java/com/merchant/admin/entity/PromotionProduct.java`
- Create: `src/main/java/com/merchant/admin/entity/Coupon.java`
- Create: `src/main/java/com/merchant/admin/entity/Package.java`
- Create: `src/main/java/com/merchant/admin/entity/RevenueRecord.java`
- Create: `src/main/java/com/merchant/admin/entity/DailyRevenue.java`

- [ ] **Step 1: Write all entity classes**

Use Lombok `@Data` + `@TableName`. Key annotations:

```java
package com.merchant.admin.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("product")
public class Product {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long merchantId;
    private Long categoryId;
    private String name;
    private String description;
    private String coverImage;
    private String status; // ON_SHELF / OFF_SHELF
    private BigDecimal originalPrice;
    private BigDecimal sellingPrice;
    private BigDecimal costPrice;
    private Integer stock;
    private String unit;
    private Integer salesVolume;
    private Integer sort;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
}
```

Write all 11 entity files following the same pattern, matching column names from schema.sql. For `rule_config` columns use `String` type (store/serialize JSON manually). For dates use `LocalDateTime`. For decimals use `BigDecimal`.

- [ ] **Step 2: Commit**

```bash
git add src/main/java/com/merchant/admin/entity/
git commit -m "feat: add all entity classes"
```

---

### Task 8: Mapper interfaces

**Files:**
- Create: `src/main/java/com/merchant/admin/mapper/UserMapper.java`
- Create: `src/main/java/com/merchant/admin/mapper/CategoryMapper.java`
- Create: `src/main/java/com/merchant/admin/mapper/ProductMapper.java`
- Create: `src/main/java/com/merchant/admin/mapper/SkuMapper.java`
- Create: `src/main/java/com/merchant/admin/mapper/PromotionMapper.java`
- Create: `src/main/java/com/merchant/admin/mapper/PromotionProductMapper.java`
- Create: `src/main/java/com/merchant/admin/mapper/CouponMapper.java`
- Create: `src/main/java/com/merchant/admin/mapper/PackageMapper.java`
- Create: `src/main/java/com/merchant/admin/mapper/RevenueRecordMapper.java`
- Create: `src/main/java/com/merchant/admin/mapper/DailyRevenueMapper.java`

- [ ] **Step 1: Write all Mapper interfaces**

```java
package com.merchant.admin.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.merchant.admin.entity.Product;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ProductMapper extends BaseMapper<Product> {
}
```

All 10 mappers follow the same pattern — extend `BaseMapper<Entity>`, add `@Mapper`. No custom SQL needed for CRUD; MyBatis-Plus handles it. Only `UserMapper` needs a custom query:

```java
package com.merchant.admin.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.merchant.admin.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface UserMapper extends BaseMapper<User> {
    // Use default BaseMapper methods: selectOne, selectById, etc.
}
```

> Note: Login query uses `LambdaQueryWrapper` in Service, no XML needed.

- [ ] **Step 2: Commit**

```bash
git add src/main/java/com/merchant/admin/mapper/
git commit -m "feat: add all MyBatis Mapper interfaces"
```

---

### Task 9: DTO classes

**Files:**
- Create: `src/main/java/com/merchant/admin/dto/LoginDTO.java`
- Create: `src/main/java/com/merchant/admin/dto/LoginResult.java`
- Create: `src/main/java/com/merchant/admin/dto/ProductSaveDTO.java`
- Create: `src/main/java/com/merchant/admin/dto/ProductQuery.java`
- Create: `src/main/java/com/merchant/admin/dto/PriceAdjustDTO.java`
- Create: `src/main/java/com/merchant/admin/dto/PromotionSaveDTO.java`
- Create: `src/main/java/com/merchant/admin/dto/CouponSaveDTO.java`
- Create: `src/main/java/com/merchant/admin/dto/PackageSaveDTO.java`
- Create: `src/main/java/com/merchant/admin/dto/RevenueRecordDTO.java`
- Create: `src/main/java/com/merchant/admin/dto/RevenueQuery.java`

- [ ] **Step 1: Write LoginDTO.java**

```java
package com.merchant.admin.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class LoginDTO {
    @NotBlank(message = "用户名不能为空")
    private String username;
    @NotBlank(message = "密码不能为空")
    private String password;
}
```

- [ ] **Step 2: Write LoginResult.java**

```java
package com.merchant.admin.dto;

import lombok.Data;

@Data
public class LoginResult {
    private String token;
    private Long userId;
    private String username;
    private Long merchantId;
    private String merchantName;
}
```

- [ ] **Step 3: Write ProductSaveDTO.java**

```java
package com.merchant.admin.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.math.BigDecimal;
import java.util.List;

@Data
public class ProductSaveDTO {
    private Long id;
    @NotBlank(message = "商品名称不能为空")
    private String name;
    private Long categoryId;
    private String description;
    private String coverImage;
    @NotNull(message = "售价不能为空")
    private BigDecimal sellingPrice;
    private BigDecimal originalPrice;
    private BigDecimal costPrice;
    @NotNull(message = "库存不能为空")
    private Integer stock;
    private String unit;
    private Integer sort;
    private List<SkuItem> skus;

    @Data
    public static class SkuItem {
        private Long id;
        private String specName;
        private String specValue;
        private BigDecimal price;
        private Integer stock;
    }
}
```

- [ ] **Step 4: Write ProductQuery.java**

```java
package com.merchant.admin.dto;

import lombok.Data;

@Data
public class ProductQuery {
    private Integer page = 1;
    private Integer pageSize = 20;
    private String keyword;
    private Long categoryId;
    private String status;
}
```

- [ ] **Step 5: Write PriceAdjustDTO.java**

```java
package com.merchant.admin.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.math.BigDecimal;

@Data
public class PriceAdjustDTO {
    @NotNull
    private BigDecimal sellingPrice;
}
```

- [ ] **Step 6: Write PromotionSaveDTO.java**

```java
package com.merchant.admin.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class PromotionSaveDTO {
    private Long id;
    @NotBlank
    private String name;
    @NotBlank
    private String type; // FULL_REDUCTION/FULL_DISCOUNT/GIFT/FLASH_SALE
    private String ruleConfig; // JSON string
    @NotNull
    private LocalDateTime startTime;
    @NotNull
    private LocalDateTime endTime;
    private Integer priority;
    private List<Long> productIds; // null = store-wide
}
```

- [ ] **Step 7: Write CouponSaveDTO.java**

```java
package com.merchant.admin.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.time.LocalDateTime;

@Data
public class CouponSaveDTO {
    private Long id;
    @NotBlank
    private String name;
    @NotBlank
    private String type;
    private String ruleConfig;
    @NotNull
    private Integer totalCount;
    @NotNull
    private LocalDateTime startTime;
    @NotNull
    private LocalDateTime endTime;
}
```

- [ ] **Step 8: Write PackageSaveDTO.java**

```java
package com.merchant.admin.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.math.BigDecimal;
import java.util.List;

@Data
public class PackageSaveDTO {
    private Long id;
    @NotBlank
    private String name;
    @NotBlank
    private String type; // COMBO / TIER
    private List<ComboItem> comboItems;
    private List<TierRule> tierRules;
    private BigDecimal comboPrice;

    @Data
    public static class ComboItem {
        private Long productId;
        private Integer qty;
    }

    @Data
    public static class TierRule {
        private Integer minQty;
        private BigDecimal discount;
    }
}
```

- [ ] **Step 9: Write RevenueRecordDTO.java**

```java
package com.merchant.admin.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class RevenueRecordDTO {
    @NotBlank
    private String orderNo;
    private Long productId;
    private String productName;
    @NotNull
    private Integer quantity;
    @NotNull
    private BigDecimal unitPrice;
    @NotNull
    private BigDecimal totalAmount;
    private BigDecimal cost;
    @NotNull
    private LocalDateTime recordTime;
}
```

- [ ] **Step 10: Write RevenueQuery.java**

```java
package com.merchant.admin.dto;

import lombok.Data;
import java.time.LocalDate;

@Data
public class RevenueQuery {
    private Integer page = 1;
    private Integer pageSize = 20;
    private LocalDate startDate;
    private LocalDate endDate;
    private String keyword;
}
```

- [ ] **Step 11: Commit**

```bash
git add src/main/java/com/merchant/admin/dto/
git commit -m "feat: add all DTO classes"
```

---

### Task 10: Auth service and controller (login)

**Files:**
- Create: `src/main/java/com/merchant/admin/service/AuthService.java`
- Create: `src/main/java/com/merchant/admin/service/impl/AuthServiceImpl.java`
- Create: `src/main/java/com/merchant/admin/controller/AuthController.java`

- [ ] **Step 1: Write AuthService.java**

```java
package com.merchant.admin.service;

import com.merchant.admin.dto.LoginDTO;
import com.merchant.admin.dto.LoginResult;

public interface AuthService {
    LoginResult login(LoginDTO dto);
}
```

- [ ] **Step 2: Write AuthServiceImpl.java**

```java
package com.merchant.admin.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.merchant.admin.common.BizException;
import com.merchant.admin.dto.LoginDTO;
import com.merchant.admin.dto.LoginResult;
import com.merchant.admin.entity.Merchant;
import com.merchant.admin.entity.User;
import com.merchant.admin.mapper.MerchantMapper;
import com.merchant.admin.mapper.UserMapper;
import com.merchant.admin.security.JwtUtil;
import com.merchant.admin.service.AuthService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthServiceImpl implements AuthService {

    private final UserMapper userMapper;
    private final MerchantMapper merchantMapper;
    private final JwtUtil jwtUtil;

    public AuthServiceImpl(UserMapper userMapper, MerchantMapper merchantMapper, JwtUtil jwtUtil) {
        this.userMapper = userMapper;
        this.merchantMapper = merchantMapper;
        this.jwtUtil = jwtUtil;
    }

    @Override
    public LoginResult login(LoginDTO dto) {
        User user = userMapper.selectOne(new LambdaQueryWrapper<User>()
                .eq(User::getUsername, dto.getUsername()));
        if (user == null || user.getStatus() == 0) {
            throw new BizException(401, "用户名或密码错误");
        }
        // Plain-text compare (use BCrypt in production; seed data has bcrypt)
        if (!dto.getPassword().equals(user.getPassword())) {
            throw new BizException(401, "用户名或密码错误");
        }
        Merchant merchant = merchantMapper.selectById(user.getMerchantId());

        LoginResult result = new LoginResult();
        result.setToken(jwtUtil.generateToken(user.getId(), user.getMerchantId(), user.getRole()));
        result.setUserId(user.getId());
        result.setUsername(user.getUsername());
        result.setMerchantId(user.getMerchantId());
        result.setMerchantName(merchant != null ? merchant.getName() : "");
        return result;
    }
}
```

> Note: Update seed data password to plain text `admin` in schema.sql, or add `BCryptPasswordEncoder` bean and use encoded password in init data. For simplicity, use plain text initially.

- [ ] **Step 3: Write AuthController.java**

```java
package com.merchant.admin.controller;

import com.merchant.admin.common.Result;
import com.merchant.admin.dto.LoginDTO;
import com.merchant.admin.dto.LoginResult;
import com.merchant.admin.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public Result<LoginResult> login(@Valid @RequestBody LoginDTO dto) {
        return Result.success(authService.login(dto));
    }
}
```

- [ ] **Step 4: Commit**

```bash
git add src/main/java/com/merchant/admin/service/AuthService.java \
        src/main/java/com/merchant/admin/service/impl/AuthServiceImpl.java \
        src/main/java/com/merchant/admin/controller/AuthController.java \
        src/main/java/com/merchant/admin/mapper/MerchantMapper.java
git commit -m "feat: add login API"
```

---

### Task 11: Product service and controller

**Files:**
- Create: `src/main/java/com/merchant/admin/service/ProductService.java`
- Create: `src/main/java/com/merchant/admin/service/impl/ProductServiceImpl.java`
- Create: `src/main/java/com/merchant/admin/controller/ProductController.java`
- Create: `src/main/java/com/merchant/admin/controller/CategoryController.java`
- Create: `src/main/java/com/merchant/admin/controller/SkuController.java`

- [ ] **Step 1: Write ProductService.java**

```java
package com.merchant.admin.service;

import com.merchant.admin.common.PageResult;
import com.merchant.admin.dto.PriceAdjustDTO;
import com.merchant.admin.dto.ProductQuery;
import com.merchant.admin.dto.ProductSaveDTO;
import com.merchant.admin.entity.Product;

public interface ProductService {
    PageResult<Product> page(ProductQuery query);
    Product detail(Long id);
    Product create(ProductSaveDTO dto);
    Product update(ProductSaveDTO dto);
    void toggleStatus(Long id);
    void adjustPrice(Long id, PriceAdjustDTO dto);
    void delete(Long id);
}
```

- [ ] **Step 2: Write ProductServiceImpl.java**

```java
package com.merchant.admin.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.merchant.admin.common.BizException;
import com.merchant.admin.common.PageResult;
import com.merchant.admin.dto.PriceAdjustDTO;
import com.merchant.admin.dto.ProductQuery;
import com.merchant.admin.dto.ProductSaveDTO;
import com.merchant.admin.entity.Product;
import com.merchant.admin.entity.Sku;
import com.merchant.admin.enums.ProductStatus;
import com.merchant.admin.mapper.ProductMapper;
import com.merchant.admin.mapper.SkuMapper;
import com.merchant.admin.security.JwtFilter;
import com.merchant.admin.service.ProductService;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
public class ProductServiceImpl implements ProductService {

    private final ProductMapper productMapper;
    private final SkuMapper skuMapper;

    public ProductServiceImpl(ProductMapper productMapper, SkuMapper skuMapper) {
        this.productMapper = productMapper;
        this.skuMapper = skuMapper;
    }

    @Override
    public PageResult<Product> page(ProductQuery query) {
        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<Product>()
                .eq(query.getCategoryId() != null, Product::getCategoryId, query.getCategoryId())
                .eq(StringUtils.hasText(query.getStatus()), Product::getStatus, query.getStatus())
                .like(StringUtils.hasText(query.getKeyword()), Product::getName, query.getKeyword())
                .orderByDesc(Product::getSort)
                .orderByDesc(Product::getCreatedAt);

        Page<Product> page = productMapper.selectPage(
                new Page<>(query.getPage(), query.getPageSize()), wrapper);
        return PageResult.of(page.getRecords(), page.getTotal(), page.getCurrent(), page.getSize());
    }

    @Override
    public Product detail(Long id) {
        Product p = productMapper.selectById(id);
        if (p == null) throw new BizException(404, "商品不存在");
        return p;
    }

    @Override
    @Transactional
    public Product create(ProductSaveDTO dto) {
        Product p = new Product();
        BeanUtils.copyProperties(dto, p);
        p.setMerchantId(JwtFilter.getMerchantId());
        p.setStatus(ProductStatus.ON_SHELF.name());
        productMapper.insert(p);

        if (dto.getSkus() != null) {
            for (var item : dto.getSkus()) {
                Sku sku = new Sku();
                sku.setProductId(p.getId());
                sku.setMerchantId(JwtFilter.getMerchantId());
                BeanUtils.copyProperties(item, sku);
                skuMapper.insert(sku);
            }
        }
        return p;
    }

    @Override
    @Transactional
    public Product update(ProductSaveDTO dto) {
        Product p = productMapper.selectById(dto.getId());
        if (p == null) throw new BizException(404, "商品不存在");
        BeanUtils.copyProperties(dto, p, "merchantId", "status", "createdAt");
        productMapper.updateById(p);

        skuMapper.delete(new LambdaQueryWrapper<Sku>().eq(Sku::getProductId, p.getId()));
        if (dto.getSkus() != null) {
            for (var item : dto.getSkus()) {
                Sku sku = new Sku();
                sku.setProductId(p.getId());
                sku.setMerchantId(JwtFilter.getMerchantId());
                BeanUtils.copyProperties(item, sku);
                skuMapper.insert(sku);
            }
        }
        return p;
    }

    @Override
    public void toggleStatus(Long id) {
        Product p = productMapper.selectById(id);
        if (p == null) throw new BizException(404, "商品不存在");
        p.setStatus(ProductStatus.ON_SHELF.name().equals(p.getStatus())
                ? ProductStatus.OFF_SHELF.name() : ProductStatus.ON_SHELF.name());
        productMapper.updateById(p);
    }

    @Override
    public void adjustPrice(Long id, PriceAdjustDTO dto) {
        Product p = productMapper.selectById(id);
        if (p == null) throw new BizException(404, "商品不存在");
        p.setSellingPrice(dto.getSellingPrice());
        productMapper.updateById(p);
    }

    @Override
    public void delete(Long id) {
        productMapper.deleteById(id);
        skuMapper.delete(new LambdaQueryWrapper<Sku>().eq(Sku::getProductId, id));
    }
}
```

- [ ] **Step 3: Write ProductController.java**

```java
package com.merchant.admin.controller;

import com.merchant.admin.common.PageResult;
import com.merchant.admin.common.Result;
import com.merchant.admin.dto.PriceAdjustDTO;
import com.merchant.admin.dto.ProductQuery;
import com.merchant.admin.dto.ProductSaveDTO;
import com.merchant.admin.entity.Product;
import com.merchant.admin.service.ProductService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @GetMapping
    public Result<PageResult<Product>> list(ProductQuery query) {
        return Result.success(productService.page(query));
    }

    @GetMapping("/{id}")
    public Result<Product> detail(@PathVariable Long id) {
        return Result.success(productService.detail(id));
    }

    @PostMapping
    public Result<Product> create(@Valid @RequestBody ProductSaveDTO dto) {
        return Result.success(productService.create(dto));
    }

    @PutMapping("/{id}")
    public Result<Product> update(@PathVariable Long id, @Valid @RequestBody ProductSaveDTO dto) {
        dto.setId(id);
        return Result.success(productService.update(dto));
    }

    @PatchMapping("/{id}/status")
    public Result<Void> toggleStatus(@PathVariable Long id) {
        productService.toggleStatus(id);
        return Result.success();
    }

    @PatchMapping("/{id}/price")
    public Result<Void> adjustPrice(@PathVariable Long id, @Valid @RequestBody PriceAdjustDTO dto) {
        productService.adjustPrice(id, dto);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        productService.delete(id);
        return Result.success();
    }
}
```

- [ ] **Step 4: Write CategoryController.java** (CRUD for categories)

```java
package com.merchant.admin.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.merchant.admin.common.Result;
import com.merchant.admin.entity.Category;
import com.merchant.admin.mapper.CategoryMapper;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/categories")
public class CategoryController {

    private final CategoryMapper categoryMapper;

    public CategoryController(CategoryMapper categoryMapper) {
        this.categoryMapper = categoryMapper;
    }

    @GetMapping
    public Result<List<Category>> tree() {
        List<Category> list = categoryMapper.selectList(
                new LambdaQueryWrapper<Category>().orderByAsc(Category::getSort));
        return Result.success(list);
    }

    @PostMapping
    public Result<Category> create(@RequestBody Category category) {
        categoryMapper.insert(category);
        return Result.success(category);
    }

    @PutMapping("/{id}")
    public Result<Category> update(@PathVariable Long id, @RequestBody Category category) {
        category.setId(id);
        categoryMapper.updateById(category);
        return Result.success(category);
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        categoryMapper.deleteById(id);
        return Result.success();
    }
}
```

- [ ] **Step 5: Write SkuController.java**

```java
package com.merchant.admin.controller;

import com.merchant.admin.common.Result;
import com.merchant.admin.entity.Sku;
import com.merchant.admin.mapper.SkuMapper;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/products/{productId}/skus")
public class SkuController {

    private final SkuMapper skuMapper;

    public SkuController(SkuMapper skuMapper) {
        this.skuMapper = skuMapper;
    }

    @PostMapping
    public Result<Sku> create(@PathVariable Long productId, @RequestBody Sku sku) {
        sku.setProductId(productId);
        skuMapper.insert(sku);
        return Result.success(sku);
    }

    @PutMapping("/{id}")
    public Result<Sku> update(@PathVariable Long id, @RequestBody Sku sku) {
        sku.setId(id);
        skuMapper.updateById(sku);
        return Result.success(sku);
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        skuMapper.deleteById(id);
        return Result.success();
    }
}
```

- [ ] **Step 6: Commit**

```bash
git add src/main/java/com/merchant/admin/service/ProductService.java \
        src/main/java/com/merchant/admin/service/impl/ProductServiceImpl.java \
        src/main/java/com/merchant/admin/controller/ProductController.java \
        src/main/java/com/merchant/admin/controller/CategoryController.java \
        src/main/java/com/merchant/admin/controller/SkuController.java
git commit -m "feat: add product, category, SKU APIs"
```

---

### Task 12: Promotion service and controller

**Files:**
- Create: `src/main/java/com/merchant/admin/service/PromotionService.java`
- Create: `src/main/java/com/merchant/admin/service/impl/PromotionServiceImpl.java`
- Create: `src/main/java/com/merchant/admin/controller/PromotionController.java`
- Create: `src/main/java/com/merchant/admin/controller/CouponController.java`

- [ ] **Step 1: Write PromotionService.java**

```java
package com.merchant.admin.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.merchant.admin.common.BizException;
import com.merchant.admin.common.PageResult;
import com.merchant.admin.dto.PromotionSaveDTO;
import com.merchant.admin.entity.Promotion;
import com.merchant.admin.entity.PromotionProduct;
import com.merchant.admin.entity.Coupon;
import com.merchant.admin.dto.CouponSaveDTO;
import com.merchant.admin.mapper.PromotionMapper;
import com.merchant.admin.mapper.PromotionProductMapper;
import com.merchant.admin.mapper.CouponMapper;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
```

> The PromotionService follows the same pattern as ProductService. Key method implementations:

```java
@Service
public class PromotionServiceImpl implements PromotionService {
    // page, detail, create, update

    @Override
    @Transactional
    public Promotion create(PromotionSaveDTO dto) {
        Promotion p = new Promotion();
        BeanUtils.copyProperties(dto, p);
        p.setMerchantId(JwtFilter.getMerchantId());
        p.setStatus(determineStatus(p.getStartTime(), p.getEndTime()));
        promotionMapper.insert(p);
        if (dto.getProductIds() != null) {
            for (Long productId : dto.getProductIds()) {
                PromotionProduct pp = new PromotionProduct();
                pp.setPromotionId(p.getId());
                pp.setProductId(productId);
                promotionProductMapper.insert(pp);
            }
        }
        return p;
    }

    @Override
    public void end(Long id) {
        Promotion p = promotionMapper.selectById(id);
        if (p == null) throw new BizException(404, "活动不存在");
        p.setEndTime(LocalDateTime.now());
        p.setStatus("ENDED");
        promotionMapper.updateById(p);
    }

    private String determineStatus(LocalDateTime start, LocalDateTime end) {
        LocalDateTime now = LocalDateTime.now();
        if (now.isBefore(start)) return "NOT_STARTED";
        if (now.isAfter(end)) return "ENDED";
        return "IN_PROGRESS";
    }
}
```

- [ ] **Step 2: Write PromotionController.java** — standard CRUD following ProductController pattern. Routes match spec: GET list, GET/{id} detail, POST create, PUT/{id} update, PUT/{id}/end, DELETE/{id}.

- [ ] **Step 3: Write CouponController.java** — standard CRUD for coupon templates. Routes: GET list, POST create, PUT/{id} update, DELETE/{id}.

- [ ] **Step 4: Commit**

```bash
git add src/main/java/com/merchant/admin/service/PromotionService.java \
        src/main/java/com/merchant/admin/service/impl/PromotionServiceImpl.java \
        src/main/java/com/merchant/admin/controller/PromotionController.java \
        src/main/java/com/merchant/admin/controller/CouponController.java
git commit -m "feat: add promotion and coupon APIs"
```

---

### Task 13: Package service and controller

**Files:**
- Create: `src/main/java/com/merchant/admin/service/PackageService.java`
- Create: `src/main/java/com/merchant/admin/service/impl/PackageServiceImpl.java`
- Create: `src/main/java/com/merchant/admin/controller/PackageController.java`

- [ ] **Step 1: Write PackageService and PackageController**

Follow same CRUD pattern as ProductController. The entity/dto already has `combo_config`, `tier_config`, and `combo_price` fields. JSON config is stored/served as-is Strings. Routes: GET list, GET/{id} detail, POST create, PUT/{id} update, DELETE/{id}.

- [ ] **Step 2: Commit**

```bash
git add src/main/java/com/merchant/admin/service/PackageService.java \
        src/main/java/com/merchant/admin/service/impl/PackageServiceImpl.java \
        src/main/java/com/merchant/admin/controller/PackageController.java
git commit -m "feat: add package APIs"
```

---

### Task 14: Revenue service and controller

**Files:**
- Create: `src/main/java/com/merchant/admin/service/RevenueService.java`
- Create: `src/main/java/com/merchant/admin/service/impl/RevenueServiceImpl.java`
- Create: `src/main/java/com/merchant/admin/controller/RevenueController.java`

- [ ] **Step 1: Write RevenueServiceImpl.java** — includes daily-summary, stats, and sync

```java
@Service
public class RevenueServiceImpl implements RevenueService {

    @Override
    public PageResult<RevenueRecord> page(RevenueQuery query) {
        LambdaQueryWrapper<RevenueRecord> wrapper = new LambdaQueryWrapper<RevenueRecord>()
                .ge(query.getStartDate() != null, RevenueRecord::getRecordTime, query.getStartDate())
                .le(query.getEndDate() != null, RevenueRecord::getRecordTime, query.getEndDate())
                .orderByDesc(RevenueRecord::getRecordTime);
        Page<RevenueRecord> page = revenueRecordMapper.selectPage(
                new Page<>(query.getPage(), query.getPageSize()), wrapper);
        return PageResult.of(page.getRecords(), page.getTotal(), page.getCurrent(), page.getSize());
    }

    @Override
    public RevenueRecord create(RevenueRecordDTO dto) {
        RevenueRecord r = new RevenueRecord();
        BeanUtils.copyProperties(dto, r);
        r.setMerchantId(JwtFilter.getMerchantId());
        r.setSource("MANUAL");
        r.setProfit(r.getTotalAmount().subtract(r.getCost() != null ? r.getCost() : BigDecimal.ZERO));
        revenueRecordMapper.insert(r);
        return r;
    }

    @Override
    public List<DailyRevenue> dailySummary(LocalDate startDate, LocalDate endDate) {
        return dailyRevenueMapper.selectList(new LambdaQueryWrapper<DailyRevenue>()
                .ge(DailyRevenue::getRecordDate, startDate)
                .le(DailyRevenue::getRecordDate, endDate)
                .orderByAsc(DailyRevenue::getRecordDate));
    }

    @Override
    public Map<String, Object> stats() {
        Long merchantId = JwtFilter.getMerchantId();
        LocalDate today = LocalDate.now();
        // Query today's, this week's, this month's data from daily_revenue
        // Return simplified map with keys: todayAmount, todayOrders, weekAmount, monthProfit
        // Fall back to 0 if no data
    }

    @Override
    public RevenueRecord sync(RevenueRecordDTO dto) {
        RevenueRecord r = new RevenueRecord();
        BeanUtils.copyProperties(dto, r);
        r.setSource("SYNC");
        r.setProfit(r.getTotalAmount().subtract(r.getCost() != null ? r.getCost() : BigDecimal.ZERO));
        revenueRecordMapper.insert(r);
        updateDailyRevenue(r);
        return r;
    }

    private void updateDailyRevenue(RevenueRecord r) {
        // Upsert into daily_revenue for r.recordTime date
    }
}
```

- [ ] **Step 2: Write RevenueController.java** — conforming to spec routes: GET records, POST records, GET daily-summary, GET stats, POST sync. Sync endpoint validates API Key header: `X-Api-Key`.

- [ ] **Step 3: Commit**

```bash
git add src/main/java/com/merchant/admin/service/RevenueService.java \
        src/main/java/com/merchant/admin/service/impl/RevenueServiceImpl.java \
        src/main/java/com/merchant/admin/controller/RevenueController.java
git commit -m "feat: add revenue APIs"
```

---

### Task 15: Frontend Axios setup and Pinia stores

**Files:**
- Create: `admin-web/src/api/request.js`
- Create: `admin-web/src/api/auth.js`
- Create: `admin-web/src/api/product.js`
- Create: `admin-web/src/api/promotion.js`
- Create: `admin-web/src/api/package.js`
- Create: `admin-web/src/api/revenue.js`
- Create: `admin-web/src/stores/auth.js`
- Create: `admin-web/src/stores/app.js`

- [ ] **Step 1: Write api/request.js (Axios instance)**

```javascript
import axios from 'axios'
import { ElMessage } from 'element-plus'
import router from '@/router'

const request = axios.create({
  baseURL: '/api',
  timeout: 15000
})

request.interceptors.request.use(config => {
  const token = localStorage.getItem('token')
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

request.interceptors.response.use(
  response => {
    const { code, message, data } = response.data
    if (code === 200) return data
    ElMessage.error(message || '请求失败')
    return Promise.reject(new Error(message))
  },
  error => {
    if (error.response?.status === 401) {
      localStorage.clear()
      router.push('/login')
    } else if (error.response?.status === 500) {
      ElMessage.error('服务器错误')
    }
    return Promise.reject(error)
  }
)

export default request
```

- [ ] **Step 2: Write API modules** — each module exports functions matching backend routes:

```javascript
// api/product.js
import request from './request'

export const getProducts = (params) => request.get('/products', { params })
export const getProduct = (id) => request.get(`/products/${id}`)
export const createProduct = (data) => request.post('/products', data)
export const updateProduct = (id, data) => request.put(`/products/${id}`, data)
export const toggleProductStatus = (id) => request.patch(`/products/${id}/status`)
export const adjustProductPrice = (id, data) => request.patch(`/products/${id}/price`, data)
export const deleteProduct = (id) => request.delete(`/products/${id}`)
export const getCategories = () => request.get('/categories')
export const createCategory = (data) => request.post('/categories', data)
export const updateCategory = (id, data) => request.put(`/categories/${id}`, data)
export const deleteCategory = (id) => request.delete(`/categories/${id}`)
```

Similar for api/promotion.js, api/package.js, api/revenue.js matching all spec routes.

- [ ] **Step 3: Write stores/auth.js**

```javascript
import { defineStore } from 'pinia'
import { ref } from 'vue'
import { login as loginApi } from '@/api/auth'

export const useAuthStore = defineStore('auth', () => {
  const token = ref(localStorage.getItem('token') || '')
  const userInfo = ref(JSON.parse(localStorage.getItem('userInfo') || 'null'))

  async function login(username, password) {
    const res = await loginApi({ username, password })
    token.value = res.token
    userInfo.value = { userId: res.userId, username: res.username, merchantId: res.merchantId, merchantName: res.merchantName }
    localStorage.setItem('token', res.token)
    localStorage.setItem('userInfo', JSON.stringify(userInfo.value))
    return res
  }

  function logout() {
    token.value = ''
    userInfo.value = null
    localStorage.clear()
  }

  return { token, userInfo, login, logout }
})
```

- [ ] **Step 4: Write stores/app.js**

```javascript
import { defineStore } from 'pinia'
import { ref } from 'vue'

export const useAppStore = defineStore('app', () => {
  const sidebarCollapsed = ref(false)

  function toggleSidebar() {
    sidebarCollapsed.value = !sidebarCollapsed.value
  }

  return { sidebarCollapsed, toggleSidebar }
})
```

- [ ] **Step 5: Commit**

```bash
git add admin-web/src/api/ admin-web/src/stores/
git commit -m "feat: add Axios setup, API modules, and Pinia stores"
```

---

### Task 16: Frontend router

**Files:**
- Create: `admin-web/src/router/index.js`

- [ ] **Step 1: Write router/index.js**

```javascript
import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/login/LoginView.vue'),
    meta: { noAuth: true }
  },
  {
    path: '/',
    component: () => import('@/layout/MainLayout.vue'),
    redirect: '/products/list',
    children: [
      {
        path: 'products/list',
        name: 'ProductList',
        component: () => import('@/views/product/ProductList.vue')
      },
      {
        path: 'products/create',
        name: 'ProductCreate',
        component: () => import('@/views/product/ProductForm.vue')
      },
      {
        path: 'products/:id/edit',
        name: 'ProductEdit',
        component: () => import('@/views/product/ProductForm.vue'),
        props: true
      },
      {
        path: 'categories',
        name: 'Categories',
        component: () => import('@/views/product/CategoryManage.vue')
      },
      {
        path: 'promotions/list',
        name: 'PromotionList',
        component: () => import('@/views/promotion/PromotionList.vue')
      },
      {
        path: 'promotions/create',
        name: 'PromotionCreate',
        component: () => import('@/views/promotion/PromotionForm.vue')
      },
      {
        path: 'promotions/:id/edit',
        name: 'PromotionEdit',
        component: () => import('@/views/promotion/PromotionForm.vue'),
        props: true
      },
      {
        path: 'coupons',
        name: 'CouponList',
        component: () => import('@/views/promotion/CouponList.vue')
      },
      {
        path: 'coupons/create',
        name: 'CouponCreate',
        component: () => import('@/views/promotion/CouponForm.vue')
      },
      {
        path: 'coupons/:id/edit',
        name: 'CouponEdit',
        component: () => import('@/views/promotion/CouponForm.vue'),
        props: true
      },
      {
        path: 'packages/list',
        name: 'PackageList',
        component: () => import('@/views/package/PackageList.vue')
      },
      {
        path: 'packages/create',
        name: 'PackageCreate',
        component: () => import('@/views/package/PackageForm.vue')
      },
      {
        path: 'packages/:id/edit',
        name: 'PackageEdit',
        component: () => import('@/views/package/PackageForm.vue'),
        props: true
      },
      {
        path: 'revenue/dashboard',
        name: 'RevenueDashboard',
        component: () => import('@/views/revenue/RevenueDashboard.vue')
      },
      {
        path: 'revenue/records',
        name: 'RevenueRecords',
        component: () => import('@/views/revenue/RevenueRecords.vue')
      },
      {
        path: 'revenue/summary',
        name: 'RevenueSummary',
        component: () => import('@/views/revenue/RevenueSummary.vue')
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  const token = localStorage.getItem('token')
  if (!to.meta.noAuth && !token) {
    next('/login')
  } else if (to.path === '/login' && token) {
    next('/')
  } else {
    next()
  }
})

export default router
```

- [ ] **Step 2: Commit**

```bash
git add admin-web/src/router/index.js
git commit -m "feat: add Vue Router with all routes and auth guard"
```

---

### Task 17: Main layout with sidebar

**Files:**
- Create: `admin-web/src/layout/MainLayout.vue`
- Create: `admin-web/src/styles/global.css`

- [ ] **Step 1: Write MainLayout.vue** (light sidebar, brand-color accent)

```vue
<template>
  <el-container class="layout">
    <el-aside :width="isCollapsed ? '64px' : '220px'" class="sidebar">
      <div class="sidebar-header">
        <span v-if="!isCollapsed" class="logo-text">商家后台</span>
        <span v-else class="logo-icon">📦</span>
      </div>

      <el-menu
        :default-active="activeMenu"
        :collapse="isCollapsed"
        :collapse-transition="false"
        router
        background-color="#fafafa"
        text-color="#666"
        active-text-color="#1890ff"
      >
        <div class="menu-group-label">商品管理</div>
        <el-menu-item index="/products/list">
          <el-icon><Goods /></el-icon>
          <span>商品列表</span>
        </el-menu-item>
        <el-menu-item index="/categories">
          <el-icon><Folder /></el-icon>
          <span>分类管理</span>
        </el-menu-item>

        <div class="menu-group-label">营销工具</div>
        <el-menu-item index="/promotions/list">
          <el-icon><Present /></el-icon>
          <span>促销活动</span>
        </el-menu-item>
        <el-menu-item index="/coupons">
          <el-icon><Ticket /></el-icon>
          <span>优惠券</span>
        </el-menu-item>

        <div class="menu-group-label">商品组合</div>
        <el-menu-item index="/packages/list">
          <el-icon><Collection /></el-icon>
          <span>套餐管理</span>
        </el-menu-item>

        <div class="menu-group-label">财务报表</div>
        <el-menu-item index="/revenue/dashboard">
          <el-icon><DataAnalysis /></el-icon>
          <span>收入看板</span>
        </el-menu-item>
        <el-menu-item index="/revenue/records">
          <el-icon><List /></el-icon>
          <span>收入明细</span>
        </el-menu-item>
        <el-menu-item index="/revenue/summary">
          <el-icon><TrendCharts /></el-icon>
          <span>每日汇总</span>
        </el-menu-item>
      </el-menu>
    </el-aside>

    <el-container>
      <el-header class="topbar">
        <div class="topbar-left">
          <el-button :icon="isCollapsed ? Expand : Fold" text @click="isCollapsed = !isCollapsed" />
        </div>
        <div class="topbar-right">
          <span class="merchant-name">{{ authStore.userInfo?.merchantName }}</span>
          <el-dropdown>
            <span class="user-name">{{ authStore.userInfo?.username }}</span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item @click="handleLogout">退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>
      <el-main class="content">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { ref, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import { Expand, Fold, Goods, Folder, Present, Ticket, Collection, DataAnalysis, List, TrendCharts } from '@element-plus/icons-vue'

const route = useRoute()
const router = useRouter()
const authStore = useAuthStore()
const isCollapsed = ref(false)

const activeMenu = computed(() => route.path)

function handleLogout() {
  authStore.logout()
  router.push('/login')
}
</script>

<style scoped>
.layout { height: 100vh; }
.sidebar { background: #fafafa; border-right: 1px solid #f0f0f0; transition: width 0.2s; }
.sidebar-header { height: 56px; display: flex; align-items: center; justify-content: center; border-bottom: 1px solid #f0f0f0; }
.logo-text { font-size: 17px; font-weight: 700; color: #1a1a1a; }
.logo-icon { font-size: 22px; }
.menu-group-label { font-size: 11px; color: #999; text-transform: uppercase; letter-spacing: 1px; padding: 16px 20px 6px; }
.el-menu { border-right: none; }
.el-menu-item.is-active { background: #e6f7ff !important; border-left: 3px solid #1890ff; }
.topbar { height: 56px; display: flex; align-items: center; justify-content: space-between; border-bottom: 1px solid #f0f0f0; background: #fff; padding: 0 20px; }
.topbar-right { display: flex; align-items: center; gap: 16px; }
.merchant-name { color: #999; font-size: 13px; }
.user-name { cursor: pointer; font-size: 14px; }
.content { background: #f5f5f5; min-height: calc(100vh - 56px); padding: 20px; }
</style>
```

- [ ] **Step 2: Write global.css**

```css
* { margin: 0; padding: 0; box-sizing: border-box; }
body { font-family: 'PingFang SC', 'Microsoft YaHei', sans-serif; }
```

- [ ] **Step 3: Commit**

```bash
git add admin-web/src/layout/MainLayout.vue admin-web/src/styles/global.css
git commit -m "feat: add main layout with light sidebar"
```

---

### Task 18: Login page

**Files:**
- Create: `admin-web/src/views/login/LoginView.vue`

- [ ] **Step 1: Write LoginView.vue**

```vue
<template>
  <div class="login-container">
    <div class="login-card">
      <h2>商家后台管理系统</h2>
      <p class="subtitle">登录您的商家账户</p>
      <el-form ref="formRef" :model="form" :rules="rules" size="large">
        <el-form-item prop="username">
          <el-input v-model="form.username" placeholder="用户名" prefix-icon="User" />
        </el-form-item>
        <el-form-item prop="password">
          <el-input v-model="form.password" type="password" placeholder="密码" prefix-icon="Lock" show-password />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :loading="loading" style="width: 100%" @click="handleLogin">登 录</el-button>
        </el-form-item>
      </el-form>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import { ElMessage } from 'element-plus'

const router = useRouter()
const authStore = useAuthStore()
const loading = ref(false)
const form = reactive({ username: '', password: '' })
const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

async function handleLogin() {
  loading.value = true
  try {
    await authStore.login(form.username, form.password)
    router.push('/')
  } catch {
    // error already handled by interceptor
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.login-container { display: flex; align-items: center; justify-content: center; height: 100vh; background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); }
.login-card { background: #fff; padding: 40px; border-radius: 12px; box-shadow: 0 8px 40px rgba(0,0,0,.12); width: 400px; }
.login-card h2 { text-align: center; margin-bottom: 4px; color: #1a1a1a; }
.subtitle { text-align: center; color: #999; margin-bottom: 32px; font-size: 13px; }
</style>
```

- [ ] **Step 2: Commit**

```bash
git add admin-web/src/views/login/LoginView.vue
git commit -m "feat: add login page"
```

---

### Task 19: Product list page

**Files:**
- Create: `admin-web/src/views/product/ProductList.vue`

- [ ] **Step 1: Write ProductList.vue** — table with pagination, search, status toggle, price adjust dialog

```vue
<template>
  <div class="page-container">
    <div class="page-header">
      <h3>商品管理</h3>
      <el-button type="primary" @click="$router.push('/products/create')">+ 新增商品</el-button>
    </div>

    <el-card class="filter-bar">
      <el-row :gutter="12">
        <el-col :span="6">
          <el-input v-model="query.keyword" placeholder="搜索商品名称" clearable @clear="fetchData" @keyup.enter="fetchData" />
        </el-col>
        <el-col :span="4">
          <el-select v-model="query.categoryId" placeholder="分类" clearable @change="fetchData">
            <el-option v-for="c in categories" :key="c.id" :label="c.name" :value="c.id" />
          </el-select>
        </el-col>
        <el-col :span="4">
          <el-select v-model="query.status" placeholder="状态" clearable @change="fetchData">
            <el-option label="上架" value="ON_SHELF" />
            <el-option label="下架" value="OFF_SHELF" />
          </el-select>
        </el-col>
        <el-col :span="4">
          <el-button @click="fetchData">查询</el-button>
        </el-col>
      </el-row>
    </el-card>

    <el-card style="margin-top: 16px;">
      <el-table :data="tableData" v-loading="loading" stripe>
        <el-table-column prop="name" label="商品名称" min-width="180" />
        <el-table-column label="售价" width="120">
          <template #default="{ row }">
            <span style="color: #f5222d; font-weight: 600;">¥{{ row.sellingPrice }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="stock" label="库存" width="80" />
        <el-table-column prop="salesVolume" label="销量" width="80" />
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-switch :model-value="row.status === 'ON_SHELF'" @change="toggleStatus(row)" />
          </template>
        </el-table-column>
        <el-table-column label="操作" width="280">
          <template #default="{ row }">
            <el-button size="small" @click="$router.push(`/products/${row.id}/edit`)">编辑</el-button>
            <el-button size="small" @click="showPriceDialog(row)">调价</el-button>
            <el-popconfirm title="确定删除？" @confirm="handleDelete(row.id)">
              <template #reference>
                <el-button size="small" type="danger">删除</el-button>
              </template>
            </el-popconfirm>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
        v-model:current-page="query.page"
        v-model:page-size="query.pageSize"
        :total="total"
        layout="total, prev, pager, next"
        style="margin-top: 16px; justify-content: flex-end;"
        @change="fetchData"
      />
    </el-card>

    <!-- Price adjust dialog -->
    <el-dialog v-model="priceDialog.visible" title="调整价格" width="400px">
      <el-form :model="priceDialog" label-width="80px">
        <el-form-item label="商品">{{ priceDialog.productName }}</el-form-item>
        <el-form-item label="当前售价">¥{{ priceDialog.currentPrice }}</el-form-item>
        <el-form-item label="新售价">
          <el-input-number v-model="priceDialog.newPrice" :min="0" :precision="2" style="width: 200px" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="priceDialog.visible = false">取消</el-button>
        <el-button type="primary" @click="confirmAdjustPrice">确认</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getProducts, toggleProductStatus, adjustProductPrice, deleteProduct, getCategories } from '@/api/product'
import { ElMessage } from 'element-plus'

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const categories = ref([])
const query = reactive({ page: 1, pageSize: 20, keyword: '', categoryId: null, status: '' })

const priceDialog = reactive({
  visible: false, productId: null, productName: '', currentPrice: 0, newPrice: 0
})

async function fetchData() {
  loading.value = true
  try {
    const { records, total: t } = await getProducts(query)
    tableData.value = records
    total.value = t
  } finally { loading.value = false }
}

async function toggleStatus(row) {
  await toggleProductStatus(row.id)
  fetchData()
  ElMessage.success('状态已切换')
}

function showPriceDialog(row) {
  priceDialog.productId = row.id
  priceDialog.productName = row.name
  priceDialog.currentPrice = row.sellingPrice
  priceDialog.newPrice = row.sellingPrice
  priceDialog.visible = true
}

async function confirmAdjustPrice() {
  await adjustProductPrice(priceDialog.productId, { sellingPrice: priceDialog.newPrice })
  priceDialog.visible = false
  fetchData()
  ElMessage.success('价格已调整')
}

async function handleDelete(id) {
  await deleteProduct(id)
  fetchData()
  ElMessage.success('已删除')
}

onMounted(async () => {
  categories.value = await getCategories()
  fetchData()
})
</script>
```

- [ ] **Step 2: Commit**

```bash
git add admin-web/src/views/product/ProductList.vue
git commit -m "feat: add product list page with search, toggle, price adjust, delete"
```

---

### Task 20: Product form page

**Files:**
- Create: `admin-web/src/views/product/ProductForm.vue`

- [ ] **Step 1: Write ProductForm.vue** — create/edit form with SKU support

Fields: name, category (select), coverImage (upload placeholder), originalPrice, sellingPrice, costPrice, stock, unit, description (textarea), sort. SKU section: dynamic list of spec_name + spec_value + price + stock, add/remove rows. Uses ProductSaveDTO structure. On edit, load existing product + SKUs. On submit, call createProduct or updateProduct.

- [ ] **Step 2: Commit**

```bash
git add admin-web/src/views/product/ProductForm.vue
git commit -m "feat: add product create/edit form page"
```

---

### Task 21: Category management page

**Files:**
- Create: `admin-web/src/views/product/CategoryManage.vue`

- [ ] **Step 1: Write CategoryManage.vue** — tree table with inline add/edit/delete

Use `el-table` with `tree-props` to render nested categories. Each row: name, sort, and action buttons. "Add sub" opens inline row at current level. Dialog for rename. Uses getCategories, createCategory, updateCategory, deleteCategory APIs.

- [ ] **Step 2: Commit**

```bash
git add admin-web/src/views/product/CategoryManage.vue
git commit -m "feat: add category management page"
```

---

### Task 22: Promotion list page

**Files:**
- Create: `admin-web/src/views/promotion/PromotionList.vue`

- [ ] **Step 1: Write PromotionList.vue** — table with type badges, status tags, time display

Columns: name, type (tag: 满减/满折/赠品/秒杀), time range, status (tag: 未开始/进行中/已结束), priority, actions (edit/end/delete). Time-based status auto-computed. "End" button confirms and calls end API. Only "NOT_STARTED" promotions show delete button.

- [ ] **Step 2: Commit**

```bash
git add admin-web/src/views/promotion/PromotionList.vue
git commit -m "feat: add promotion list page"
```

---

### Task 23: Promotion form page

**Files:**
- Create: `admin-web/src/views/promotion/PromotionForm.vue`

- [ ] **Step 1: Write PromotionForm.vue** — key complex page

Sections:
1. Basic info: name, type (select with 4 options), start/end datetime pickers, priority
2. Rule config: dynamic based on type
   - FULL_REDUCTION: threshold + reduce amount, multiple rules with add/remove
   - FULL_DISCOUNT: threshold + discount%, multiple rules
   - FLASH_SALE: flash_price, limit_qty, limit_per_user
   - GIFT: gift_product_id (select from product list)
3. Applicable products: radio "store-wide" or "select products" (opens product picker dialog/transfer). Note: productIds null = store-wide.
4. Submit calls createPromotion or updatePromotion.

- [ ] **Step 2: Commit**

```bash
git add admin-web/src/views/promotion/PromotionForm.vue
git commit -m "feat: add promotion create/edit form page"
```

---

### Task 24: Coupon list and form pages

**Files:**
- Create: `admin-web/src/views/promotion/CouponList.vue`
- Create: `admin-web/src/views/promotion/CouponForm.vue`

- [ ] **Step 1: Write CouponList.vue** — table: name, type, rule summary, issued/used counts, time, actions (edit/delete).

- [ ] **Step 2: Write CouponForm.vue** — form: name, type (REDUCTION/DISCOUNT), rule_config (threshold + value OR discount%), total_count, start_time, end_time.

- [ ] **Step 3: Commit**

```bash
git add admin-web/src/views/promotion/CouponList.vue admin-web/src/views/promotion/CouponForm.vue
git commit -m "feat: add coupon list and form pages"
```

---

### Task 25: Package list page

**Files:**
- Create: `admin-web/src/views/package/PackageList.vue`

- [ ] **Step 1: Write PackageList.vue** — table with columns: name, type (组合/TIER), config summary, combo_price, status switch, actions (edit/delete).

Display COMBO: "商品A x2 + 商品B x1 = ¥399"
Display TIER: "2件8折 / 3件7折"

- [ ] **Step 2: Commit**

```bash
git add admin-web/src/views/package/PackageList.vue
git commit -m "feat: add package list page"
```

---

### Task 26: Package form page

**Files:**
- Create: `admin-web/src/views/package/PackageForm.vue`

- [ ] **Step 1: Write PackageForm.vue** — key complex page

Sections:
1. Basic info: name, type (COMBO or TIER radio)
2. COMBO mode:
   - Dynamic product rows (product selector + quantity input + auto-display unit price)
   - Show auto-calculated sum of original prices
   - Combo price input (prominent, highlighted box)
3. TIER mode:
   - Dynamic tier rows table: min_qty, discount% (e.g., 2件 → 80%)
   - Add/remove rows
4. Submit calls createPackage or updatePackage.

- [ ] **Step 2: Commit**

```bash
git add admin-web/src/views/package/PackageForm.vue
git commit -m "feat: add package create/edit form page"
```

---

### Task 27: Revenue dashboard page

**Files:**
- Create: `admin-web/src/views/revenue/RevenueDashboard.vue`

- [ ] **Step 1: Write RevenueDashboard.vue** — key complex page

Sections:
1. 4 stat cards in grid: today revenue, today orders, week revenue, month profit (with up/down % vs previous period)
2. 7-day revenue trend bar chart using ECharts (import * as echarts from 'echarts', init on mounted, responsive)
3. Top 5 products sales ranking list (fetched from backend /api/revenue/stats or derived)
4. Date range picker + export button (export triggers CSV download)

```vue
<script setup>
import { ref, onMounted, watch } from 'vue'
import * as echarts from 'echarts'
import { getRevenueStats } from '@/api/revenue'

const stats = ref({})
const chartRef = ref(null)

async function fetchStats() {
  stats.value = await getRevenueStats()
}

onMounted(() => {
  fetchStats()
  const chart = echarts.init(chartRef.value)
  chart.setOption({
    tooltip: {},
    xAxis: { type: 'category', data: ['5/3','5/4','5/5','5/6','5/7','5/8','5/9'] },
    yAxis: { type: 'value' },
    series: [{ data: [820, 932, 901, 934, 1290, 1330, 1120], type: 'bar', itemStyle: { color: '#1890ff' } }]
  })
})
</script>
```

- [ ] **Step 2: Commit**

```bash
git add admin-web/src/views/revenue/RevenueDashboard.vue
git commit -m "feat: add revenue dashboard page with ECharts"
```

---

### Task 28: Revenue records and summary pages

**Files:**
- Create: `admin-web/src/views/revenue/RevenueRecords.vue`
- Create: `admin-web/src/views/revenue/RevenueSummary.vue`

- [ ] **Step 1: Write RevenueRecords.vue** — table with date filter, pagination, search by order_no/product_name. Columns: order_no, product_name, quantity, unit_price, total_amount, cost, profit, source badge, record_time. "手动录入" button opens dialog with RevenueRecordDTO form fields.

- [ ] **Step 2: Write RevenueSummary.vue** — date range picker + table grouped by date. Columns: date, total_amount, total_cost, total_profit, order_count, profit margin %. Fetches from /api/revenue/daily-summary.

- [ ] **Step 3: Commit**

```bash
git add admin-web/src/views/revenue/RevenueRecords.vue admin-web/src/views/revenue/RevenueSummary.vue
git commit -m "feat: add revenue records and daily summary pages"
```

---

### Task 29: Integration testing and startup

**Files:**
- None (execution task)

- [ ] **Step 1: Start backend**

```bash
mvn spring-boot:run
```

Verify: `curl http://localhost:8080/api/auth/login -H "Content-Type: application/json" -d '{"username":"admin","password":"admin"}'`

Expected: `{"code":200,"data":{"token":"...","userId":1,"username":"admin","merchantId":1,...}}`

- [ ] **Step 2: Start frontend**

```bash
cd admin-web && npm run dev
```

Verify: Open http://localhost:3000 → redirected to login → login with admin/admin → see product list page.

- [ ] **Step 3: Smoke test each module**

1. Create a category → Create a product → toggle status → adjust price → delete
2. Create a coupon → create a promotion (manual end) → delete
3. Create a COMBO package → create a TIER package → delete
4. Add a manual revenue record → view dashboard → view daily summary

- [ ] **Step 4: Commit any fixes**

```bash
git add . && git commit -m "fix: integration fixes from smoke testing"
```

---

### Task 30: Update admin user seed password to work with login

**Files:**
- Modify: `src/main/resources/db/schema.sql`

- [ ] **Step 1: Replace bcrypt password with plain text**

Change the INSERT password from bcrypt hash to plain `admin`:

```sql
INSERT INTO user (merchant_id, username, password, role) VALUES (1, 'admin', 'admin', 'ADMIN');
```

- [ ] **Step 2: Commit**

```bash
git add src/main/resources/db/schema.sql
git commit -m "fix: update seed data password for login"
```

---

### Task 31: Add API Key validation for sync endpoint

**Files:**
- Modify: `src/main/java/com/merchant/admin/config/WebConfig.java` or create `SyncAuthFilter`

- [ ] **Step 1: Update RevenueController sync method** to check `X-Api-Key` header against a configured value in application.yml:

```yaml
sync:
  api-key: merchant-sync-key-2026
```

```java
@Value("${sync.api-key}")
private String apiKey;

@PostMapping("/sync")
public Result<RevenueRecord> sync(@RequestHeader("X-Api-Key") String key, @Valid @RequestBody RevenueRecordDTO dto) {
    if (!apiKey.equals(key)) {
        throw new BizException(403, "无效的API Key");
    }
    return Result.success(revenueService.sync(dto));
}
```

- [ ] **Step 2: Commit**

```bash
git add . && git commit -m "feat: add API Key auth for revenue sync endpoint"
```

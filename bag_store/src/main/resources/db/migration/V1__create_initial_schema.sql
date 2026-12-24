CREATE TABLE users (
                       id BIGSERIAL PRIMARY KEY,
                       created_at TIMESTAMP(6) NOT NULL,
                       updated_at TIMESTAMP(6) NOT NULL,
                       first_name VARCHAR(50) NOT NULL,
                       last_name VARCHAR(50) NOT NULL,
                       email VARCHAR(150) NOT NULL,
                       phone VARCHAR(20),
                       password VARCHAR(255) NOT NULL,
                       role VARCHAR(20) NOT NULL,
                       enabled BOOLEAN NOT NULL,
                       CONSTRAINT uk_user_email UNIQUE (email),
                       CONSTRAINT uk_user_phone UNIQUE (phone)
);


CREATE TABLE categories (
                            id BIGSERIAL PRIMARY KEY,
                            created_at TIMESTAMP(6) NOT NULL,
                            updated_at TIMESTAMP(6) NOT NULL,
                            name VARCHAR(100) NOT NULL,
                            slug VARCHAR(120) NOT NULL,
                            description VARCHAR(500),
                            image_url VARCHAR(500),
                            parent_id BIGINT,
                            active BOOLEAN NOT NULL,

                            CONSTRAINT uk_category_slug UNIQUE (slug),

                            CONSTRAINT fk_category_parent
                                FOREIGN KEY (parent_id)
                                    REFERENCES categories(id)
);


CREATE TABLE products (
                          id BIGSERIAL PRIMARY KEY,
                          created_at TIMESTAMP(6) NOT NULL,
                          updated_at TIMESTAMP(6) NOT NULL,
                          name VARCHAR(200) NOT NULL,
                          slug VARCHAR(220) NOT NULL,
                          description TEXT,
                          price NUMERIC(15,2) NOT NULL,
                          discounted_price NUMERIC(15,2),
                          active BOOLEAN NOT NULL,
                          featured BOOLEAN NOT NULL,
                          category_id BIGINT NOT NULL,
                          brand VARCHAR(100),
                          material VARCHAR(100),
                          color VARCHAR(50),
                          dimensions VARCHAR(100),
                          weight DOUBLE PRECISION,
                          average_rating DOUBLE PRECISION,
                          review_count INTEGER NOT NULL,

                          CONSTRAINT uk_product_slug UNIQUE (slug),

                          CONSTRAINT fk_product_category
                              FOREIGN KEY (category_id)
                                  REFERENCES categories(id)
);


CREATE TABLE product_images (
                                id BIGSERIAL PRIMARY KEY,
                                created_at TIMESTAMP(6) NOT NULL,
                                updated_at TIMESTAMP(6) NOT NULL,
                                image_url VARCHAR(500) NOT NULL,
                                display_order INTEGER NOT NULL,
                                main_image BOOLEAN NOT NULL,
                                product_id BIGINT NOT NULL,

                                CONSTRAINT fk_product_image_product
                                    FOREIGN KEY (product_id)
                                        REFERENCES products(id)
                                        ON DELETE CASCADE
);


CREATE TABLE product_variants (
                                  id BIGSERIAL PRIMARY KEY,
                                  created_at TIMESTAMP(6) NOT NULL,
                                  updated_at TIMESTAMP(6) NOT NULL,
                                  sku VARCHAR(100) NOT NULL,
                                  color VARCHAR(50),
                                  size VARCHAR(50),
                                  additional_price NUMERIC(15,2),
                                  stock INTEGER NOT NULL,
                                  active BOOLEAN NOT NULL,
                                  product_id BIGINT NOT NULL,

                                  CONSTRAINT uk_variant_sku UNIQUE (sku),

                                  CONSTRAINT fk_variant_product
                                      FOREIGN KEY (product_id)
                                          REFERENCES products(id)
                                          ON DELETE CASCADE
);


CREATE TABLE addresses (
                           id BIGSERIAL PRIMARY KEY,
                           created_at TIMESTAMP(6) NOT NULL,
                           updated_at TIMESTAMP(6) NOT NULL,
                           title VARCHAR(100) NOT NULL,
                           province VARCHAR(100) NOT NULL,
                           city VARCHAR(100) NOT NULL,
                           address VARCHAR(500) NOT NULL,
                           postal_code VARCHAR(20) NOT NULL,
                           building_number VARCHAR(50),
                           unit VARCHAR(50),
                           default_address BOOLEAN NOT NULL,
                           user_id BIGINT NOT NULL,

                           CONSTRAINT fk_address_user
                               FOREIGN KEY (user_id)
                                   REFERENCES users(id)
                                   ON DELETE CASCADE
);


CREATE TABLE carts (
                       id BIGSERIAL PRIMARY KEY,
                       created_at TIMESTAMP(6) NOT NULL,
                       updated_at TIMESTAMP(6) NOT NULL,
                       user_id BIGINT NOT NULL,

                       CONSTRAINT uk_cart_user UNIQUE (user_id),

                       CONSTRAINT fk_cart_user
                           FOREIGN KEY (user_id)
                               REFERENCES users(id)
                               ON DELETE CASCADE
);


CREATE TABLE cart_items (
                            id BIGSERIAL PRIMARY KEY,
                            created_at TIMESTAMP(6) NOT NULL,
                            updated_at TIMESTAMP(6) NOT NULL,
                            quantity INTEGER NOT NULL,
                            cart_id BIGINT NOT NULL,
                            variant_id BIGINT NOT NULL,

                            CONSTRAINT fk_cart_item_cart
                                FOREIGN KEY (cart_id)
                                    REFERENCES carts(id)
                                    ON DELETE CASCADE,

                            CONSTRAINT fk_cart_item_variant
                                FOREIGN KEY (variant_id)
                                    REFERENCES product_variants(id)
);


CREATE TABLE wishlists (
                           id BIGSERIAL PRIMARY KEY,
                           created_at TIMESTAMP(6) NOT NULL,
                           updated_at TIMESTAMP(6) NOT NULL,
                           user_id BIGINT NOT NULL,

                           CONSTRAINT uk_wishlist_user UNIQUE (user_id),

                           CONSTRAINT fk_wishlist_user
                               FOREIGN KEY (user_id)
                                   REFERENCES users(id)
                                   ON DELETE CASCADE
);


CREATE TABLE wishlist_items (
                                id BIGSERIAL PRIMARY KEY,
                                created_at TIMESTAMP(6) NOT NULL,
                                updated_at TIMESTAMP(6) NOT NULL,
                                wishlist_id BIGINT NOT NULL,
                                product_id BIGINT NOT NULL,

                                CONSTRAINT uk_wishlist_product
                                    UNIQUE (wishlist_id, product_id),

                                CONSTRAINT fk_wishlist_item_wishlist
                                    FOREIGN KEY (wishlist_id)
                                        REFERENCES wishlists(id)
                                        ON DELETE CASCADE,

                                CONSTRAINT fk_wishlist_item_product
                                    FOREIGN KEY (product_id)
                                        REFERENCES products(id)
);


CREATE TABLE orders (
                        id BIGSERIAL PRIMARY KEY,
                        created_at TIMESTAMP(6) NOT NULL,
                        updated_at TIMESTAMP(6) NOT NULL,
                        order_number VARCHAR(50) NOT NULL,
                        status VARCHAR(30) NOT NULL,
                        subtotal NUMERIC(15,2) NOT NULL,
                        shipping_cost NUMERIC(15,2) NOT NULL,
                        discount_amount NUMERIC(15,2) NOT NULL,
                        total_amount NUMERIC(15,2) NOT NULL,
                        shipping_province VARCHAR(100) NOT NULL,
                        shipping_city VARCHAR(100) NOT NULL,
                        shipping_address VARCHAR(500) NOT NULL,
                        shipping_postal_code VARCHAR(20) NOT NULL,
                        shipping_building_number VARCHAR(50),
                        shipping_unit VARCHAR(50),
                        recipient_phone VARCHAR(20),
                        coupon_code VARCHAR(50),
                        user_id BIGINT NOT NULL,

                        CONSTRAINT uk_order_number
                            UNIQUE (order_number),

                        CONSTRAINT fk_order_user
                            FOREIGN KEY (user_id)
                                REFERENCES users(id)
);


CREATE TABLE order_items (
                             id BIGSERIAL PRIMARY KEY,
                             created_at TIMESTAMP(6) NOT NULL,
                             updated_at TIMESTAMP(6) NOT NULL,
                             product_name VARCHAR(200) NOT NULL,
                             sku VARCHAR(100) NOT NULL,
                             quantity INTEGER NOT NULL,
                             unit_price NUMERIC(15,2) NOT NULL,
                             total_price NUMERIC(15,2) NOT NULL,
                             order_id BIGINT NOT NULL,
                             variant_id BIGINT,

                             CONSTRAINT fk_order_item_order
                                 FOREIGN KEY (order_id)
                                     REFERENCES orders(id)
                                     ON DELETE CASCADE,

                             CONSTRAINT fk_order_item_variant
                                 FOREIGN KEY (variant_id)
                                     REFERENCES product_variants(id)
);


CREATE TABLE reviews (
                         id BIGSERIAL PRIMARY KEY,
                         created_at TIMESTAMP(6) NOT NULL,
                         updated_at TIMESTAMP(6) NOT NULL,
                         rating INTEGER NOT NULL,
                         title VARCHAR(150),
                         comment TEXT NOT NULL,
                         verified_purchase BOOLEAN NOT NULL,
                         approved BOOLEAN NOT NULL,
                         user_id BIGINT NOT NULL,
                         product_id BIGINT NOT NULL,

                         CONSTRAINT uk_review_user_product
                             UNIQUE (user_id, product_id),

                         CONSTRAINT fk_review_user
                             FOREIGN KEY (user_id)
                                 REFERENCES users(id),

                         CONSTRAINT fk_review_product
                             FOREIGN KEY (product_id)
                                 REFERENCES products(id)
);


CREATE TABLE payments (
                          id BIGSERIAL PRIMARY KEY,
                          created_at TIMESTAMP(6) NOT NULL,
                          updated_at TIMESTAMP(6) NOT NULL,
                          amount NUMERIC(15,2) NOT NULL,
                          status VARCHAR(20) NOT NULL,
                          gateway VARCHAR(50),
                          authority VARCHAR(200),
                          transaction_id VARCHAR(200),
                          order_id BIGINT NOT NULL,

                          CONSTRAINT uk_payment_order
                              UNIQUE (order_id),

                          CONSTRAINT fk_payment_order
                              FOREIGN KEY (order_id)
                                  REFERENCES orders(id)
);


CREATE TABLE coupons (
                         id BIGSERIAL PRIMARY KEY,
                         created_at TIMESTAMP(6) NOT NULL,
                         updated_at TIMESTAMP(6) NOT NULL,
                         code VARCHAR(50) NOT NULL,
                         discount_type VARCHAR(20) NOT NULL,
                         discount_value NUMERIC(15,2) NOT NULL,
                         minimum_order_amount NUMERIC(15,2),
                         maximum_discount_amount NUMERIC(15,2),
                         starts_at TIMESTAMP(6),
                         expires_at TIMESTAMP(6),
                         usage_limit INTEGER,
                         used_count INTEGER NOT NULL,
                         per_user_limit INTEGER NOT NULL,
                         active BOOLEAN NOT NULL,

                         CONSTRAINT uk_coupon_code
                             UNIQUE (code)
);


CREATE TABLE coupon_usages (
                               id BIGSERIAL PRIMARY KEY,
                               created_at TIMESTAMP(6) NOT NULL,
                               updated_at TIMESTAMP(6) NOT NULL,
                               coupon_id BIGINT NOT NULL,
                               user_id BIGINT NOT NULL,
                               order_id BIGINT NOT NULL,

                               CONSTRAINT uk_coupon_usage_order
                                   UNIQUE (order_id),

                               CONSTRAINT fk_coupon_usage_coupon
                                   FOREIGN KEY (coupon_id)
                                       REFERENCES coupons(id),

                               CONSTRAINT fk_coupon_usage_user
                                   FOREIGN KEY (user_id)
                                       REFERENCES users(id),

                               CONSTRAINT fk_coupon_usage_order
                                   FOREIGN KEY (order_id)
                                       REFERENCES orders(id)
);


CREATE TABLE inventory_movements (
                                     id BIGSERIAL PRIMARY KEY,
                                     created_at TIMESTAMP(6) NOT NULL,
                                     updated_at TIMESTAMP(6) NOT NULL,
                                     type VARCHAR(20) NOT NULL,
                                     quantity INTEGER NOT NULL,
                                     reason VARCHAR(500),
                                     variant_id BIGINT NOT NULL,

                                     CONSTRAINT fk_inventory_variant
                                         FOREIGN KEY (variant_id)
                                             REFERENCES product_variants(id)
);


CREATE TABLE notifications (
                               id BIGSERIAL PRIMARY KEY,
                               created_at TIMESTAMP(6) NOT NULL,
                               updated_at TIMESTAMP(6) NOT NULL,
                               title VARCHAR(200) NOT NULL,
                               message TEXT NOT NULL,
                               type VARCHAR(30) NOT NULL,
                               read BOOLEAN NOT NULL,
                               user_id BIGINT NOT NULL,

                               CONSTRAINT fk_notification_user
                                   FOREIGN KEY (user_id)
                                       REFERENCES users(id)
                                       ON DELETE CASCADE
);


CREATE TABLE chat_sessions (
                               id BIGSERIAL PRIMARY KEY,
                               created_at TIMESTAMP(6) NOT NULL,
                               updated_at TIMESTAMP(6) NOT NULL,
                               title VARCHAR(150),
                               user_id BIGINT NOT NULL,

                               CONSTRAINT fk_chat_session_user
                                   FOREIGN KEY (user_id)
                                       REFERENCES users(id)
                                       ON DELETE CASCADE
);


CREATE TABLE chat_messages (
                               id BIGSERIAL PRIMARY KEY,
                               created_at TIMESTAMP(6) NOT NULL,
                               updated_at TIMESTAMP(6) NOT NULL,
                               sender_type VARCHAR(10) NOT NULL,
                               content TEXT NOT NULL,
                               session_id BIGINT NOT NULL,

                               CONSTRAINT fk_chat_message_session
                                   FOREIGN KEY (session_id)
                                       REFERENCES chat_sessions(id)
                                       ON DELETE CASCADE
);


CREATE INDEX idx_products_category
    ON products(category_id);

CREATE INDEX idx_products_active
    ON products(active);

CREATE INDEX idx_products_featured
    ON products(featured);

CREATE INDEX idx_products_brand
    ON products(brand);

CREATE INDEX idx_products_color
    ON products(color);

CREATE INDEX idx_product_variants_product
    ON product_variants(product_id);

CREATE INDEX idx_orders_user
    ON orders(user_id);

CREATE INDEX idx_orders_status
    ON orders(status);

CREATE INDEX idx_order_items_order
    ON order_items(order_id);

CREATE INDEX idx_reviews_product
    ON reviews(product_id);

CREATE INDEX idx_notifications_user
    ON notifications(user_id);

CREATE INDEX idx_chat_messages_session
    ON chat_messages(session_id);

CREATE INDEX idx_inventory_variant
    ON inventory_movements(variant_id);
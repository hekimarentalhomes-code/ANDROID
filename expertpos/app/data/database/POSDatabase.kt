package com.expertpos.app.data.database

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import android.content.ContentValues
import android.database.Cursor
import android.util.Log

class POSDatabaseHelper(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {
   
    companion object {
        private const val DATABASE_NAME = "expert_pos_database"
        private const val DATABASE_VERSION = 1
       
        @Volatile
        private var INSTANCE: POSDatabaseHelper? = null
       
        fun getInstance(context: Context): POSDatabaseHelper {
            return INSTANCE ?: synchronized(this) {
                val instance = POSDatabaseHelper(context.applicationContext)
                INSTANCE = instance
                instance
            }
        }
    }

    // CREATE TABLE STATEMENTS
    private companion object {
        const val CREATE_CATEGORIES_TABLE = """
            CREATE TABLE `categories` (
              `category_id` INTEGER PRIMARY KEY AUTOINCREMENT,
              `description` TEXT DEFAULT NULL,
              `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
              `sys_no` INTEGER DEFAULT 281718,
              `category_name` TEXT NOT NULL
            )
        """.trimIndent()

        const val CREATE_CURRENCIES_TABLE = """
            CREATE TABLE `currencies` (
              `currency_id` INTEGER PRIMARY KEY AUTOINCREMENT,
              `currency_code` TEXT NOT NULL UNIQUE,
              `currency_name` TEXT NOT NULL,
              `exchange_rate` REAL NOT NULL,
              `is_default` INTEGER NOT NULL DEFAULT 0,
              `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
              `sys_no` INTEGER DEFAULT 281718
            )
        """.trimIndent()

        const val CREATE_CURRENCY_SETTINGS_TABLE = """
            CREATE TABLE `currency_settings` (
              `id` INTEGER PRIMARY KEY AUTOINCREMENT,
              `default_currency_code` TEXT NOT NULL,
              `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
              `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
              `sys_no` INTEGER DEFAULT 281718
            )
        """.trimIndent()

        const val CREATE_CUSTOMERS_TABLE = """
            CREATE TABLE `customers` (
              `customer_id` INTEGER PRIMARY KEY AUTOINCREMENT,
              `name` TEXT NOT NULL,
              `phone` TEXT DEFAULT NULL,
              `email` TEXT DEFAULT NULL,
              `address` TEXT DEFAULT NULL,
              `city` TEXT DEFAULT NULL,
              `country` TEXT DEFAULT NULL,
              `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
              `sys_no` INTEGER DEFAULT 281718
            )
        """.trimIndent()

        const val CREATE_LICENSES_TABLE = """
            CREATE TABLE `licenses` (
              `id` INTEGER PRIMARY KEY AUTOINCREMENT,
              `license_key` TEXT NOT NULL UNIQUE,
              `status` TEXT DEFAULT 'active' CHECK(status IN ('active', 'inactive')),
              `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP
            )
        """.trimIndent()

        const val CREATE_MEASUREMENTS_TABLE = """
            CREATE TABLE `measurements` (
              `measurement_id` INTEGER PRIMARY KEY AUTOINCREMENT,
              `measurement_name` TEXT NOT NULL,
              `abbreviation` TEXT NOT NULL,
              `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
              `sys_no` INTEGER DEFAULT 281718
            )
        """.trimIndent()

        const val CREATE_SUBSCRIPTION_PLANS_TABLE = """
            CREATE TABLE `subscription_plans` (
              `plan_id` INTEGER PRIMARY KEY AUTOINCREMENT,
              `plan_name` TEXT NOT NULL,
              `description` TEXT DEFAULT NULL,
              `price` REAL NOT NULL,
              `duration_days` INTEGER NOT NULL,
              `max_terminals` INTEGER NOT NULL DEFAULT 1,
              `features` TEXT DEFAULT NULL,
              `status` TEXT DEFAULT 'active' CHECK(status IN ('active', 'inactive')),
              `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
              `sys_no` INTEGER DEFAULT 281718
            )
        """.trimIndent()

        const val CREATE_SUPPLIERS_TABLE = """
            CREATE TABLE `suppliers` (
              `supplier_id` INTEGER PRIMARY KEY AUTOINCREMENT,
              `supplier_name` TEXT NOT NULL,
              `contact_person` TEXT DEFAULT NULL,
              `phone` TEXT DEFAULT NULL,
              `email` TEXT DEFAULT NULL,
              `address` TEXT DEFAULT NULL,
              `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
              `sys_no` INTEGER DEFAULT 281718
            )
        """.trimIndent()

        const val CREATE_TAX_SETTINGS_TABLE = """
            CREATE TABLE `tax_settings` (
              `tax_id` INTEGER PRIMARY KEY AUTOINCREMENT,
              `tax_name` TEXT NOT NULL,
              `tax_rate` REAL NOT NULL,
              `is_default` INTEGER NOT NULL DEFAULT 0,
              `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
              `sys_no` INTEGER DEFAULT 281718
            )
        """.trimIndent()

        const val CREATE_PRODUCTS_TABLE = """
            CREATE TABLE `products` (
              `product_id` INTEGER PRIMARY KEY AUTOINCREMENT,
              `product_name` TEXT NOT NULL,
              `category_id` INTEGER DEFAULT NULL,
              `buying_price` REAL NOT NULL,
              `selling_price` REAL NOT NULL,
              `date_created` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
              `stock` INTEGER NOT NULL DEFAULT 0,
              `barcode` TEXT DEFAULT NULL,
              `unit_of_measurement` TEXT DEFAULT NULL,
              `sys_no` INTEGER DEFAULT NULL,
              FOREIGN KEY (`category_id`) REFERENCES `categories` (`category_id`) ON DELETE SET NULL
            )
        """.trimIndent()

        const val CREATE_SHOPS_TABLE = """
            CREATE TABLE `shops` (
              `shop_id` INTEGER PRIMARY KEY AUTOINCREMENT,
              `shop_name` TEXT NOT NULL,
              `address` TEXT DEFAULT NULL,
              `phone` TEXT DEFAULT NULL,
              `email` TEXT DEFAULT NULL,
              `manager_id` INTEGER DEFAULT NULL,
              `status` TEXT NOT NULL DEFAULT 'active' CHECK(status IN ('active', 'inactive')),
              `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
              `sys_no` INTEGER DEFAULT 281718
            )
        """.trimIndent()

        const val CREATE_USERS_TABLE = """
            CREATE TABLE `users` (
              `user_id` INTEGER PRIMARY KEY AUTOINCREMENT,
              `username` TEXT NOT NULL UNIQUE,
              `full_name` TEXT DEFAULT NULL,
              `email` TEXT DEFAULT NULL,
              `phone` TEXT DEFAULT NULL,
              `password` TEXT NOT NULL,
              `role` TEXT NOT NULL DEFAULT 'cashier' CHECK(role IN ('admin', 'manager', 'supervisor', 'cashier', 'superadmin')),
              `status` TEXT NOT NULL DEFAULT 'active' CHECK(status IN ('active', 'inactive')),
              `shop_id` INTEGER DEFAULT NULL,
              `last_login` DATETIME DEFAULT NULL,
              `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
              `updated_at` DATETIME DEFAULT NULL,
              `sys_no` INTEGER NOT NULL,
              FOREIGN KEY (`shop_id`) REFERENCES `shops` (`shop_id`) ON DELETE SET NULL
            )
        """.trimIndent()

        const val CREATE_SALES_TABLE = """
            CREATE TABLE `sales` (
              `id` INTEGER PRIMARY KEY AUTOINCREMENT,
              `customer_id` INTEGER DEFAULT NULL,
              `shop_id` INTEGER DEFAULT NULL,
              `sales_person_id` INTEGER DEFAULT NULL,
              `product_id` INTEGER NOT NULL,
              `quantity` INTEGER NOT NULL,
              `price` REAL NOT NULL,
              `total` REAL GENERATED ALWAYS AS (quantity * price) VIRTUAL,
              `sale_date` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
              `status` TEXT NOT NULL DEFAULT 'pending' CHECK(status IN ('pending', 'paid', 'cancelled')),
              `currency_code` TEXT DEFAULT 'USD',
              `sys_no` INTEGER DEFAULT 281718,
              `discount_amount` TEXT NOT NULL DEFAULT '0',
              FOREIGN KEY (`customer_id`) REFERENCES `customers` (`customer_id`) ON DELETE SET NULL,
              FOREIGN KEY (`shop_id`) REFERENCES `shops` (`shop_id`) ON DELETE SET NULL,
              FOREIGN KEY (`sales_person_id`) REFERENCES `users` (`user_id`) ON DELETE SET NULL,
              FOREIGN KEY (`product_id`) REFERENCES `products` (`product_id`) ON DELETE CASCADE
            )
        """.trimIndent()

        const val CREATE_CUSTOMER_DEBTS_TABLE = """
            CREATE TABLE `customer_debts` (
              `debt_id` INTEGER PRIMARY KEY AUTOINCREMENT,
              `customer_id` INTEGER NOT NULL,
              `sale_id` INTEGER NOT NULL,
              `amount` REAL NOT NULL,
              `paid_amount` REAL NOT NULL DEFAULT 0.00,
              `due_date` DATE DEFAULT NULL,
              `status` TEXT NOT NULL DEFAULT 'pending' CHECK(status IN ('pending', 'partial', 'paid')),
              `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
              `sys_no` INTEGER DEFAULT 281718,
              FOREIGN KEY (`customer_id`) REFERENCES `customers` (`customer_id`) ON DELETE CASCADE,
              FOREIGN KEY (`sale_id`) REFERENCES `sales` (`id`) ON DELETE CASCADE
            )
        """.trimIndent()

        const val CREATE_PAYMENTS_TABLE = """
            CREATE TABLE `payments` (
              `payment_id` INTEGER PRIMARY KEY AUTOINCREMENT,
              `sale_id` INTEGER NOT NULL,
              `payment_method` TEXT NOT NULL CHECK(payment_method IN ('cash', 'visa', 'mpesa', 'bank_transfer')),
              `amount` REAL NOT NULL,
              `reference_number` TEXT DEFAULT NULL,
              `status` TEXT NOT NULL DEFAULT 'pending' CHECK(status IN ('pending', 'completed', 'failed')),
              `processed_by` INTEGER NOT NULL,
              `processed_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
              `sys_no` INTEGER DEFAULT 281718,
              FOREIGN KEY (`sale_id`) REFERENCES `sales` (`id`) ON DELETE CASCADE,
              FOREIGN KEY (`processed_by`) REFERENCES `users` (`user_id`) ON DELETE CASCADE
            )
        """.trimIndent()

        const val CREATE_RECEIPTS_TABLE = """
            CREATE TABLE `receipts` (
              `receipt_id` INTEGER PRIMARY KEY AUTOINCREMENT,
              `sale_id` INTEGER NOT NULL,
              `receipt_number` TEXT NOT NULL UNIQUE,
              `receipt_data` TEXT NOT NULL,
              `header_text` TEXT DEFAULT NULL,
              `footer_text` TEXT DEFAULT NULL,
              `show_logo` INTEGER DEFAULT 1,
              `receipt_width` INTEGER DEFAULT 300,
              `font_size` TEXT DEFAULT 'medium',
              `logo_path` TEXT DEFAULT NULL,
              `printed_at` DATETIME DEFAULT NULL,
              `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
              `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
              `sys_no` INTEGER DEFAULT 281718,
              FOREIGN KEY (`sale_id`) REFERENCES `sales` (`id`) ON DELETE CASCADE
            )
        """.trimIndent()

        const val CREATE_EXPENSES_TABLE = """
            CREATE TABLE `expenses` (
              `expense_id` INTEGER PRIMARY KEY AUTOINCREMENT,
              `expense_type` TEXT NOT NULL,
              `amount` REAL NOT NULL,
              `description` TEXT DEFAULT NULL,
              `expense_date` DATE NOT NULL,
              `shop_id` INTEGER DEFAULT NULL,
              `recorded_by` INTEGER NOT NULL,
              `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
              `sys_no` INTEGER DEFAULT 281718,
              FOREIGN KEY (`recorded_by`) REFERENCES `users` (`user_id`) ON DELETE CASCADE,
              FOREIGN KEY (`shop_id`) REFERENCES `shops` (`shop_id`) ON DELETE SET NULL
            )
        """.trimIndent()

        const val CREATE_MENU_ITEMS_TABLE = """
            CREATE TABLE `menu_items` (
              `id` INTEGER PRIMARY KEY AUTOINCREMENT,
              `parent_id` INTEGER DEFAULT NULL,
              `title` TEXT NOT NULL,
              `url` TEXT NOT NULL,
              `icon` TEXT DEFAULT NULL,
              `icon_color` TEXT DEFAULT NULL,
              `menu_order` INTEGER DEFAULT 0,
              `is_active` INTEGER DEFAULT 1,
              `permission_name` TEXT DEFAULT NULL,
              `required_roles` TEXT DEFAULT NULL,
              `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
              `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
              `sys_no` INTEGER DEFAULT 281718,
              FOREIGN KEY (`parent_id`) REFERENCES `menu_items` (`id`) ON DELETE CASCADE
            )
        """.trimIndent()

        const val CREATE_MULTICURRENCY_SALES_TABLE = """
            CREATE TABLE `multicurrency_sales` (
              `sale_id` INTEGER PRIMARY KEY,
              `base_currency_amount` REAL NOT NULL,
              `transaction_currency_code` TEXT NOT NULL,
              `transaction_amount` REAL NOT NULL,
              `exchange_rate` REAL NOT NULL,
              `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
              `sys_no` INTEGER DEFAULT 281718,
              FOREIGN KEY (`sale_id`) REFERENCES `sales` (`id`) ON DELETE CASCADE,
              FOREIGN KEY (`transaction_currency_code`) REFERENCES `currencies` (`currency_code`) ON DELETE CASCADE
            )
        """.trimIndent()

        const val CREATE_PRINTER_SETTINGS_TABLE = """
            CREATE TABLE `printer_settings` (
              `id` INTEGER PRIMARY KEY AUTOINCREMENT,
              `shop_id` INTEGER DEFAULT NULL,
              `user_id` INTEGER NOT NULL,
              `printer_name` TEXT NOT NULL,
              `printer_type` TEXT DEFAULT 'thermal' CHECK(printer_type IN ('thermal', 'normal', 'pdf')),
              `printer_ip` TEXT DEFAULT NULL,
              `printer_port` TEXT DEFAULT '9100',
              `paper_width` INTEGER DEFAULT 80,
              `auto_print` INTEGER DEFAULT 1,
              `print_logo` INTEGER DEFAULT 1,
              `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
              `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
              `sys_no` INTEGER DEFAULT NULL
            )
        """.trimIndent()

        const val CREATE_PRODUCT_MEASUREMENTS_TABLE = """
            CREATE TABLE `product_measurements` (
              `product_id` INTEGER NOT NULL,
              `measurement_id` INTEGER NOT NULL,
              `conversion_factor` REAL NOT NULL DEFAULT 1.0000,
              `sys_no` INTEGER DEFAULT 281718,
              PRIMARY KEY (`product_id`, `measurement_id`),
              FOREIGN KEY (`product_id`) REFERENCES `products` (`product_id`) ON DELETE CASCADE,
              FOREIGN KEY (`measurement_id`) REFERENCES `measurements` (`measurement_id`) ON DELETE CASCADE
            )
        """.trimIndent()

        const val CREATE_PRODUCT_SHOPS_TABLE = """
            CREATE TABLE `product_shops` (
              `id` INTEGER PRIMARY KEY AUTOINCREMENT,
              `product_id` INTEGER NOT NULL,
              `shop_id` INTEGER NOT NULL,
              `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
              `sys_no` INTEGER DEFAULT 281718,
              UNIQUE (`product_id`, `shop_id`),
              FOREIGN KEY (`product_id`) REFERENCES `products` (`product_id`) ON DELETE CASCADE,
              FOREIGN KEY (`shop_id`) REFERENCES `shops` (`shop_id`) ON DELETE CASCADE
            )
        """.trimIndent()

        const val CREATE_PRODUCT_WHOLESALE_PRICING_TABLE = """
            CREATE TABLE `product_wholesale_pricing` (
              `id` INTEGER PRIMARY KEY AUTOINCREMENT,
              `product_id` INTEGER NOT NULL,
              `min_quantity` INTEGER NOT NULL,
              `price` REAL NOT NULL,
              `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
              `sys_no` INTEGER DEFAULT 281718,
              FOREIGN KEY (`product_id`) REFERENCES `products` (`product_id`) ON DELETE CASCADE
            )
        """.trimIndent()

        const val CREATE_REPORTS_TABLE = """
            CREATE TABLE `reports` (
              `id` INTEGER PRIMARY KEY AUTOINCREMENT,
              `report_type` TEXT NOT NULL,
              `report_description` TEXT DEFAULT NULL,
              `report_date` DATE NOT NULL,
              `total_amount` REAL DEFAULT 0.00,
              `generated_by` INTEGER NOT NULL,
              `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
              `sys_no` INTEGER DEFAULT 281718
            )
        """.trimIndent()

        const val CREATE_SALE_ITEMS_TABLE = """
            CREATE TABLE `sale_items` (
              `id` INTEGER PRIMARY KEY AUTOINCREMENT,
              `sale_id` INTEGER NOT NULL,
              `product_id` INTEGER NOT NULL,
              `quantity` INTEGER NOT NULL,
              `price` REAL NOT NULL,
              `sys_no` INTEGER DEFAULT 281718,
              FOREIGN KEY (`sale_id`) REFERENCES `sales` (`id`) ON DELETE CASCADE
            )
        """.trimIndent()

        const val CREATE_SETTINGS_TABLE = """
            CREATE TABLE `settings` (
              `id` INTEGER PRIMARY KEY AUTOINCREMENT,
              `store_name` TEXT NOT NULL,
              `store_address` TEXT DEFAULT NULL,
              `store_phone` TEXT DEFAULT NULL,
              `store_email` TEXT DEFAULT NULL,
              `tax_rate` REAL DEFAULT 0.00,
              `currency_symbol` TEXT DEFAULT 'KES',
              `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
              `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
              `sys_no` INTEGER DEFAULT 281718
            )
        """.trimIndent()

        const val CREATE_TERMINALS_TABLE = """
            CREATE TABLE `terminals` (
              `terminal_id` INTEGER PRIMARY KEY AUTOINCREMENT,
              `terminal_name` TEXT NOT NULL,
              `shop_id` INTEGER NOT NULL,
              `status` TEXT NOT NULL DEFAULT 'active' CHECK(status IN ('active', 'inactive')),
              `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
              `sys_no` INTEGER DEFAULT 281718,
              FOREIGN KEY (`shop_id`) REFERENCES `shops` (`shop_id`) ON DELETE CASCADE
            )
        """.trimIndent()

        const val CREATE_SHIFTS_TABLE = """
            CREATE TABLE `shifts` (
              `shift_id` INTEGER PRIMARY KEY AUTOINCREMENT,
              `user_id` INTEGER NOT NULL,
              `terminal_id` INTEGER NOT NULL,
              `shop_id` INTEGER DEFAULT NULL,
              `start_time` DATETIME NOT NULL,
              `end_time` DATETIME DEFAULT NULL,
              `starting_cash` REAL NOT NULL DEFAULT 0.00,
              `ending_cash` REAL DEFAULT NULL,
              `total_sales` REAL DEFAULT 0.00,
              `total_expenses` REAL DEFAULT 0.00,
              `status` TEXT NOT NULL DEFAULT 'open' CHECK(status IN ('open', 'closed')),
              `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
              `sys_no` INTEGER DEFAULT 281718,
              FOREIGN KEY (`user_id`) REFERENCES `users` (`user_id`) ON DELETE CASCADE,
              FOREIGN KEY (`terminal_id`) REFERENCES `terminals` (`terminal_id`) ON DELETE CASCADE,
              FOREIGN KEY (`shop_id`) REFERENCES `shops` (`shop_id`) ON DELETE SET NULL
            )
        """.trimIndent()

        const val CREATE_SHIFT_EXPENSES_TABLE = """
            CREATE TABLE `shift_expenses` (
              `expense_id` INTEGER PRIMARY KEY AUTOINCREMENT,
              `shift_id` INTEGER NOT NULL,
              `amount` REAL NOT NULL,
              `description` TEXT DEFAULT NULL,
              `recorded_by` INTEGER NOT NULL,
              `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
              `shop_id` INTEGER NOT NULL,
              `sys_no` INTEGER DEFAULT 281718,
              FOREIGN KEY (`shift_id`) REFERENCES `shifts` (`shift_id`) ON DELETE CASCADE,
              FOREIGN KEY (`recorded_by`) REFERENCES `users` (`user_id`) ON DELETE CASCADE
            )
        """.trimIndent()

        const val CREATE_SHOP_STOCK_TABLE = """
            CREATE TABLE `shop_stock` (
              `shop_stock_id` INTEGER PRIMARY KEY AUTOINCREMENT,
              `product_id` INTEGER NOT NULL,
              `shop_id` INTEGER NOT NULL,
              `quantity` INTEGER NOT NULL DEFAULT 0,
              `last_updated` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
              `stock` INTEGER DEFAULT 0,
              `sys_no` INTEGER DEFAULT 281718,
              UNIQUE (`product_id`, `shop_id`),
              FOREIGN KEY (`product_id`) REFERENCES `products` (`product_id`) ON DELETE CASCADE,
              FOREIGN KEY (`shop_id`) REFERENCES `shops` (`shop_id`) ON DELETE CASCADE
            )
        """.trimIndent()

        const val CREATE_STOCK_TABLE = """
            CREATE TABLE `stock` (
              `stock_id` INTEGER PRIMARY KEY AUTOINCREMENT,
              `product_id` INTEGER NOT NULL,
              `quantity` INTEGER NOT NULL,
              `current_balance` INTEGER NOT NULL DEFAULT 0,
              `stock_date` DATETIME DEFAULT CURRENT_TIMESTAMP,
              `sys_no` INTEGER DEFAULT 281718,
              FOREIGN KEY (`product_id`) REFERENCES `products` (`product_id`) ON DELETE CASCADE
            )
        """.trimIndent()

        const val CREATE_STOCK_RECEIVING_TABLE = """
            CREATE TABLE `stock_receiving` (
              `receiving_id` INTEGER PRIMARY KEY AUTOINCREMENT,
              `product_id` INTEGER NOT NULL,
              `quantity` INTEGER NOT NULL,
              `supplier_id` INTEGER NOT NULL,
              `received_by` INTEGER NOT NULL,
              `received_date` DATETIME NOT NULL,
              `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
              `shop_id` TEXT DEFAULT NULL,
              `sys_no` INTEGER DEFAULT 281718,
              FOREIGN KEY (`product_id`) REFERENCES `products` (`product_id`) ON DELETE CASCADE,
              FOREIGN KEY (`supplier_id`) REFERENCES `suppliers` (`supplier_id`) ON DELETE CASCADE,
              FOREIGN KEY (`received_by`) REFERENCES `users` (`user_id`) ON DELETE CASCADE
            )
        """.trimIndent()

        const val CREATE_STOCK_TAKES_TABLE = """
            CREATE TABLE `stock_takes` (
              `stock_take_id` INTEGER PRIMARY KEY AUTOINCREMENT,
              `product_id` INTEGER NOT NULL,
              `expected_quantity` INTEGER NOT NULL,
              `counted_quantity` INTEGER NOT NULL,
              `difference` INTEGER GENERATED ALWAYS AS (counted_quantity - expected_quantity) VIRTUAL,
              `stock_take_date` DATE NOT NULL,
              `counted_by` INTEGER NOT NULL,
              `notes` TEXT DEFAULT NULL,
              `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
              `sys_no` INTEGER DEFAULT 281718,
              FOREIGN KEY (`product_id`) REFERENCES `products` (`product_id`) ON DELETE CASCADE,
              FOREIGN KEY (`counted_by`) REFERENCES `users` (`user_id`) ON DELETE CASCADE
            )
        """.trimIndent()

        const val CREATE_STOCK_TRANSFERS_TABLE = """
            CREATE TABLE `stock_transfers` (
              `transfer_id` INTEGER PRIMARY KEY AUTOINCREMENT,
              `product_id` INTEGER NOT NULL,
              `from_shop_id` INTEGER NOT NULL,
              `to_shop_id` INTEGER NOT NULL,
              `quantity` INTEGER NOT NULL,
              `transfer_date` DATETIME NOT NULL,
              `transferred_by` INTEGER NOT NULL,
              `status` TEXT NOT NULL DEFAULT 'pending' CHECK(status IN ('pending', 'completed', 'cancelled')),
              `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
              `sys_no` INTEGER DEFAULT 281718,
              FOREIGN KEY (`product_id`) REFERENCES `products` (`product_id`) ON DELETE CASCADE,
              FOREIGN KEY (`from_shop_id`) REFERENCES `shops` (`shop_id`) ON DELETE CASCADE,
              FOREIGN KEY (`to_shop_id`) REFERENCES `shops` (`shop_id`) ON DELETE CASCADE,
              FOREIGN KEY (`transferred_by`) REFERENCES `users` (`user_id`) ON DELETE CASCADE
            )
        """.trimIndent()

        const val CREATE_SUBSCRIPTIONS_TABLE = """
            CREATE TABLE `subscriptions` (
              `subscription_id` INTEGER PRIMARY KEY AUTOINCREMENT,
              `user_id` INTEGER NOT NULL,
              `plan_id` INTEGER DEFAULT NULL,
              `plan_name` TEXT NOT NULL,
              `amount` REAL NOT NULL,
              `start_date` DATE NOT NULL,
              `end_date` DATE NOT NULL,
              `terminal_limit` INTEGER NOT NULL DEFAULT 1,
              `active_terminals` INTEGER NOT NULL DEFAULT 0,
              `status` TEXT NOT NULL DEFAULT 'active' CHECK(status IN ('active', 'expired', 'cancelled')),
              `payment_method` TEXT DEFAULT NULL,
              `transaction_id` TEXT DEFAULT NULL,
              `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
              `sys_no` INTEGER DEFAULT 281718,
              FOREIGN KEY (`user_id`) REFERENCES `users` (`user_id`) ON DELETE CASCADE,
              FOREIGN KEY (`plan_id`) REFERENCES `subscription_plans` (`plan_id`)
            )
        """.trimIndent()

        const val CREATE_TERMINAL_SUBSCRIPTIONS_TABLE = """
            CREATE TABLE `terminal_subscriptions` (
              `terminal_sub_id` INTEGER PRIMARY KEY AUTOINCREMENT,
              `subscription_id` INTEGER NOT NULL,
              `terminal_id` INTEGER NOT NULL,
              `activation_date` DATE NOT NULL,
              `status` TEXT DEFAULT 'active' CHECK(status IN ('active', 'suspended', 'expired')),
              `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
              `sys_no` INTEGER DEFAULT 281718,
              FOREIGN KEY (`subscription_id`) REFERENCES `subscriptions` (`subscription_id`) ON DELETE CASCADE,
              FOREIGN KEY (`terminal_id`) REFERENCES `terminals` (`terminal_id`) ON DELETE CASCADE
            )
        """.trimIndent()

        const val CREATE_USER_PERMISSIONS_TABLE = """
            CREATE TABLE `user_permissions` (
              `permission_id` INTEGER PRIMARY KEY AUTOINCREMENT,
              `role` TEXT NOT NULL,
              `permission_name` TEXT NOT NULL,
              `has_permission` INTEGER NOT NULL DEFAULT 0,
              `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
              `sys_no` INTEGER DEFAULT 281718,
              UNIQUE (`role`, `permission_name`)
            )
        """.trimIndent()

        const val CREATE_USER_SPECIFIC_PERMISSIONS_TABLE = """
            CREATE TABLE `user_specific_permissions` (
              `id` INTEGER PRIMARY KEY AUTOINCREMENT,
              `user_id` INTEGER NOT NULL,
              `permission_id` INTEGER NOT NULL,
              `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
              `sys_no` INTEGER DEFAULT 281718,
              UNIQUE (`user_id`, `permission_id`)
            )
        """.trimIndent()

        const val CREATE_USER_SUBSCRIPTIONS_TABLE = """
            CREATE TABLE `user_subscriptions` (
              `subscription_id` INTEGER PRIMARY KEY AUTOINCREMENT,
              `user_id` INTEGER NOT NULL,
              `sys_no` INTEGER NOT NULL,
              `db_host` TEXT NOT NULL,
              `db_name` TEXT NOT NULL,
              `db_username` TEXT NOT NULL,
              `db_password` TEXT NOT NULL,
              `start_date` DATE NOT NULL,
              `end_date` DATE NOT NULL,
              `status` TEXT NOT NULL DEFAULT 'pending' CHECK(status IN ('active', 'expired', 'pending')),
              `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
              `updated_at` DATETIME DEFAULT NULL,
              FOREIGN KEY (`user_id`) REFERENCES `users` (`user_id`) ON DELETE CASCADE
            )
        """.trimIndent()
    }
   
    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL("""
            PRAGMA foreign_keys=OFF;
            BEGIN TRANSACTION;
        """.trimIndent())
       
        // Create all tables
        db.execSQL(CREATE_CATEGORIES_TABLE)
        db.execSQL(CREATE_CURRENCIES_TABLE)
        db.execSQL(CREATE_CURRENCY_SETTINGS_TABLE)
        db.execSQL(CREATE_CUSTOMERS_TABLE)
        db.execSQL(CREATE_LICENSES_TABLE)
        db.execSQL(CREATE_MEASUREMENTS_TABLE)
        db.execSQL(CREATE_SUBSCRIPTION_PLANS_TABLE)
        db.execSQL(CREATE_SUPPLIERS_TABLE)
        db.execSQL(CREATE_TAX_SETTINGS_TABLE)
        db.execSQL(CREATE_PRODUCTS_TABLE)
        db.execSQL(CREATE_SHOPS_TABLE)
        db.execSQL(CREATE_USERS_TABLE)
        db.execSQL(CREATE_SALES_TABLE)
        db.execSQL(CREATE_CUSTOMER_DEBTS_TABLE)
        db.execSQL(CREATE_PAYMENTS_TABLE)
        db.execSQL(CREATE_RECEIPTS_TABLE)
        db.execSQL(CREATE_EXPENSES_TABLE)
        db.execSQL(CREATE_MENU_ITEMS_TABLE)
        db.execSQL(CREATE_MULTICURRENCY_SALES_TABLE)
        db.execSQL(CREATE_PRINTER_SETTINGS_TABLE)
        db.execSQL(CREATE_PRODUCT_MEASUREMENTS_TABLE)
        db.execSQL(CREATE_PRODUCT_SHOPS_TABLE)
        db.execSQL(CREATE_PRODUCT_WHOLESALE_PRICING_TABLE)
        db.execSQL(CREATE_REPORTS_TABLE)
        db.execSQL(CREATE_SALE_ITEMS_TABLE)
        db.execSQL(CREATE_SETTINGS_TABLE)
        db.execSQL(CREATE_TERMINALS_TABLE)
        db.execSQL(CREATE_SHIFTS_TABLE)
        db.execSQL(CREATE_SHIFT_EXPENSES_TABLE)
        db.execSQL(CREATE_SHOP_STOCK_TABLE)
        db.execSQL(CREATE_STOCK_TABLE)
        db.execSQL(CREATE_STOCK_RECEIVING_TABLE)
        db.execSQL(CREATE_STOCK_TAKES_TABLE)
        db.execSQL(CREATE_STOCK_TRANSFERS_TABLE)
        db.execSQL(CREATE_SUBSCRIPTIONS_TABLE)
        db.execSQL(CREATE_TERMINAL_SUBSCRIPTIONS_TABLE)
        db.execSQL(CREATE_USER_PERMISSIONS_TABLE)
        db.execSQL(CREATE_USER_SPECIFIC_PERMISSIONS_TABLE)
        db.execSQL(CREATE_USER_SUBSCRIPTIONS_TABLE)
       
        // Insert initial data
        insertInitialData(db)
       
        // Create indexes
        createIndexes(db)
       
        db.execSQL("""
            DELETE FROM sqlite_sequence;
        """.trimIndent())
       
        // Insert sequence values
        db.execSQL("INSERT INTO sqlite_sequence VALUES('categories',27);")
        db.execSQL("INSERT INTO sqlite_sequence VALUES('currencies',7);")
        db.execSQL("INSERT INTO sqlite_sequence VALUES('currency_settings',1);")
        db.execSQL("INSERT INTO sqlite_sequence VALUES('customers',6);")
        db.execSQL("INSERT INTO sqlite_sequence VALUES('measurements',4);")
        db.execSQL("INSERT INTO sqlite_sequence VALUES('subscription_plans',3);")
        db.execSQL("INSERT INTO sqlite_sequence VALUES('suppliers',6);")
        db.execSQL("INSERT INTO sqlite_sequence VALUES('tax_settings',4);")
        db.execSQL("INSERT INTO sqlite_sequence VALUES('products',30);")
        db.execSQL("INSERT INTO sqlite_sequence VALUES('users',35);")
        db.execSQL("INSERT INTO sqlite_sequence VALUES('user_subscriptions',12);")
       
        db.execSQL("COMMIT;")
        db.execSQL("PRAGMA foreign_keys=ON;")
    }
   
    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS ${getAllTables().joinToString(",")}")
        onCreate(db)
    }
   
    private fun insertInitialData(db: SQLiteDatabase) {
        val insertStatements = listOf(
            // CATEGORIES
            "INSERT INTO categories VALUES(1,'Electronic devices and accessories','2025-08-20 07:00:00',281718,'Electronic devices and accessories');",
            "INSERT INTO categories VALUES(2,'Food items and household supplies','2025-08-20 07:00:00',281718,'Food items and household supplies');",
            "INSERT INTO categories VALUES(3,'Apparel and fashion items','2025-08-20 07:00:00',281718,'Apparel and fashion items');",
            "INSERT INTO categories VALUES(4,'Educational and recreational reading materials','2025-08-20 07:00:00',281718,'Educational and recreational reading materials');",
            "INSERT INTO categories VALUES(5,'Home appliances and kitchenware','2025-08-20 07:00:00',281718,'');",
            "INSERT INTO categories VALUES(6,'hh','2025-09-05 13:36:37',997926,'');",
            "INSERT INTO categories VALUES(13,'electrical','2025-09-12 15:45:06',840227,'');",
            "INSERT INTO categories VALUES(14,'all sizes','2025-09-12 15:45:53',840227,'');",
            "INSERT INTO categories VALUES(15,'Electric','2025-09-13 08:21:15',684412,'');",
            "INSERT INTO categories VALUES(17,'New','2025-09-16 15:28:34',321544,'');",
            "INSERT INTO categories VALUES(26,'djw','2025-10-08 13:11:46',842883,'electronics');",
            "INSERT INTO categories VALUES(27,'2','2025-10-08 13:12:16',842883,'john');",

            // CURRENCIES
            "INSERT INTO currencies VALUES(1,'KES','Kenyan Shilling',1.0,0,'2025-08-20 07:00:00',281718);",
            "INSERT INTO currencies VALUES(2,'USD','US Dollar',130.49999999999999999,1,'2025-08-20 07:00:00',281718);",
            "INSERT INTO currencies VALUES(3,'EUR','Euro',142.25,0,'2025-08-20 07:00:00',281718);",
            "INSERT INTO currencies VALUES(5,'NNN','gh',76.999999999999999998,1,'2025-09-05 14:49:13',997926);",
            "INSERT INTO currencies VALUES(7,'RAN','ran',129.99999999999999999,1,'2025-09-12 15:55:52',840227);",

            // CURRENCY_SETTINGS
            "INSERT INTO currency_settings VALUES(1,'USD','2025-08-28 08:09:43','2025-08-28 08:09:43',281718);",

            // CUSTOMERS
            "INSERT INTO customers VALUES(1,'James Mutua','+254711223344','james.mutua@email.com','123 Main Street','Nairobi','Kenya','2025-08-20 07:00:00',281718);",
            "INSERT INTO customers VALUES(2,'Sarah Akinyi','+254722334455','sarah.akinyi@email.com','456 Oak Avenue','Mombasa','Kenya','2025-08-20 07:00:00',281718);",
            "INSERT INTO customers VALUES(3,'Robert Omondi','+254733445566','robert.omondi@email.com','789 Pine Road','Kisumu','Kenya','2025-08-20 07:00:00',281718);",
            "INSERT INTO customers VALUES(4,'Grace Wanjiku','+254744556677','grace.wanjiku@email.com','321 Elm Street','Nakuru','Kenya','2025-08-20 07:00:00',281718);",
            "INSERT INTO customers VALUES(5,'Daniel Kamau','+254755667788','daniel.kamau@email.com','654 Maple Lane','Eldoret','Kenya','2025-08-20 07:00:00',281718);",
            "INSERT INTO customers VALUES(6,'john','9876543','s@g.v','123','gh','j','2025-09-05 11:50:38',997926);",

            // MEASUREMENTS
            "INSERT INTO measurements VALUES(1,'Piece','pcs','2025-08-20 07:00:00',281718);",
            "INSERT INTO measurements VALUES(2,'Kilogram','kg','2025-08-20 07:00:00',281718);",
            "INSERT INTO measurements VALUES(3,'Liter','L','2025-08-20 07:00:00',281718);",
            "INSERT INTO measurements VALUES(4,'Meter','m','2025-08-20 07:00:00',281718);",

            // SUBSCRIPTION_PLANS
            "INSERT INTO subscription_plans VALUES(1,'Basic','Basic plan for small businesses',50.0,30,2,'Basic features, 2 terminals, 30 days','active','2025-08-30 12:30:27',281718);",
            "INSERT INTO subscription_plans VALUES(2,'Standard','Standard plan for growing businesses',100.0,30,5,'Standard features, 5 terminals, 30 days','active','2025-08-30 12:30:27',281718);",
            "INSERT INTO subscription_plans VALUES(3,'Premium','Premium plan for large businesses',200.0,30,10,'All features, 10 terminals, 30 days','active','2025-08-30 12:30:27',281718);",

            // SUPPLIERS
            "INSERT INTO suppliers VALUES(2,'Food Suppliers Kenya','Mary Johnson','+254723456789','mary@foodsuppliers.co.ke','456 Food Avenue, Mombasa','2025-08-20 07:00:00',281718);",
            "INSERT INTO suppliers VALUES(3,'Fashion House Africa','David Kimani','+254734567890','david@fashionhouse.africa','789 Fashion Road, Kisumu','2025-08-20 07:00:00',281718);",
            "INSERT INTO suppliers VALUES(4,'Book World Kenya','Susan Wangari','+254745678901','susan@bookworld.co.ke','321 Book Lane, Nakuru','2025-08-20 07:00:00',281718);",
            "INSERT INTO suppliers VALUES(5,'Home Essentials Ltd','Michael Ochieng','+254756789012','michael@homeessentials.com','654 Home Boulevard, Eldoret','2025-08-20 07:00:00',281718);",
            "INSERT INTO suppliers VALUES(6,'jj','95847','437359834','s@g.c','359','2025-09-05 12:41:48',997926);",

            // TAX_SETTINGS
            "INSERT INTO tax_settings VALUES(1,'VAT',16.0,1,'2025-08-20 07:00:00',281718);",
            "INSERT INTO tax_settings VALUES(2,'Zero Rated',0.0,0,'2025-08-20 07:00:00',281718);",
            "INSERT INTO tax_settings VALUES(3,'Exempt',0.0,0,'2025-08-20 07:00:00',281718);",
            "INSERT INTO tax_settings VALUES(4,'kra',10.0,1,'2025-09-05 14:40:50',997926);",

            // PRODUCTS
            "INSERT INTO products VALUES(1,'Smartphone X',1,15000.0,22000.0,'2025-08-20 07:00:00',5,NULL,NULL,281718);",
            "INSERT INTO products VALUES(2,'Laptop Pro',1,45000.0,65000.0,'2025-08-20 07:00:00',15,NULL,NULL,281718);",
            "INSERT INTO products VALUES(3,'Wireless Earbuds',1,2500.0,4500.0,'2025-08-20 07:00:00',50,NULL,NULL,281718);",
            "INSERT INTO products VALUES(4,'Rice 5kg',2,600.0,850.0,'2025-08-20 07:00:00',100,NULL,NULL,281718);",
            "INSERT INTO products VALUES(5,'Cooking Oil 2L',2,350.0,500.0,'2025-08-20 07:00:00',1010,NULL,NULL,281718);",
            "INSERT INTO products VALUES(6,'Sugar 2kg',2,250.0,379.99999999999999999,'2025-08-20 07:00:00',120,NULL,NULL,281718);",
            "INSERT INTO products VALUES(7,'Men''s T-Shirt',3,800.0,1500.0,'2025-08-20 07:00:00',60,NULL,NULL,281718);",
            "INSERT INTO products VALUES(8,'Women''s Jeans',3,1200.0,2500.0,'2025-08-20 07:00:00',45,NULL,NULL,281718);",
            "INSERT INTO products VALUES(9,'Business Management Book',4,1200.0,2000.0,'2025-08-20 07:00:00',31,NULL,NULL,281718);",
            "INSERT INTO products VALUES(10,'Cooking Recipe Book',4,900.0,1600.0,'2025-08-20 07:00:00',25,NULL,NULL,281718);",
            "INSERT INTO products VALUES(11,'Non-Stick Frying Pan',5,1799.9999999999999999,3000.0,'2025-08-20 07:00:00',35,NULL,NULL,281718);",
            "INSERT INTO products VALUES(12,'Blender',5,2500.0,4199.9999999999999998,'2025-08-20 07:00:00',198,NULL,NULL,281718);",
            "INSERT INTO products VALUES(13,'maize',2,500.0,600.0,'2025-08-27 19:48:19',4,'7854','kg',281718);",
            "INSERT INTO products VALUES(14,'jojo',2,76.999999999999999998,90.0,'2025-08-30 08:31:55',62,'483','kg',281718);",
            "INSERT INTO products VALUES(16,'hjfd',1,674366.99999999999998,43676742.999999999999,'2025-09-01 10:01:47',43,'tyr','kg',281718);",
            "INSERT INTO products VALUES(17,'gffg',3,4344.9999999999999998,34567.0,'2025-09-05 09:03:35',6,'i7654','jk',281718);",
            "INSERT INTO products VALUES(18,'ugali',6,45.0,78.000000000000000001,'2025-09-05 13:37:22',5,'654','kg',997926);",
            "INSERT INTO products VALUES(19,'LED TV',13,200.0,240.0,'2025-09-12 15:47:32',10,'123456FR','PIECES',840227);",
            "INSERT INTO products VALUES(20,'Dell Laptop',15,50.0,150.0,'2025-09-13 08:23:12',500,'','',684412);",
            "INSERT INTO products VALUES(21,'HDMI CABLE',15,1.0,5.0,'2025-09-13 08:23:51',50,'','',684412);",
            "INSERT INTO products VALUES(22,'MIFI ROUTER',15,2.0,10.0,'2025-09-13 08:24:53',80,'','',684412);",
            "INSERT INTO products VALUES(23,'PRINTER ',15,15.0,100.0,'2025-09-13 08:31:50',500,'','',684412);",
            "INSERT INTO products VALUES(24,'Sugar ',17,5.0,25.0,'2025-09-16 15:29:18',80,'','',321544);",
            "INSERT INTO products VALUES(25,'Salt',17,2.0,3.0,'2025-09-16 15:39:09',50,'','',321544);",
            "INSERT INTO products VALUES(26,'Salt',17,2.0,3.0,'2025-09-16 15:40:47',50,'','',321544);",

            // USERS
            "INSERT INTO users VALUES(1,'admin','wafula','admin@possystem.com','+254700000001','$2y$10$jNVwyVXouapMrDNKpVlIAOnnZu.Ca/WD5KUGml6geLywhdz4efMtu','manager','active',NULL,'2025-08-21 08:15:00','2025-08-20 07:00:00','2025-09-05 08:42:09',281718);",
            "INSERT INTO users VALUES(2,'manager','Shop Manager','manager@possystem.com','+254700000002','$2y$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi','manager','active',NULL,'2025-08-21 07:30:00','2025-08-20 07:00:00','2025-09-05 08:42:09',281718);",
            "INSERT INTO users VALUES(3,'cashier1','John Doe','cashier1@possystem.com','+254700000003','$2y$10$4Y5/DGM5OXBfJZhTiZ8wUeh5J3lwfy8pLDB3hDTNFXafm.8vTgu1O','cashier','active',1,'2025-08-21 09:00:00','2025-08-20 07:00:00','2025-09-05 08:42:09',281718);",
            "INSERT INTO users VALUES(4,'supervisor','Jane Smith','sup@gmail.com','+254700000004','$2y$10$2KjgKjlIVjatK1aMwime7.U9LVGbmiOmXn7S5WYF41KeHpdIse3DS','supervisor','active',1,'2025-08-21 08:45:00','2025-08-20 07:00:00','2025-09-05 08:42:09',281718);",
            "INSERT INTO users VALUES(5,'simon','simon shaban','admin2@gmail.com','0797101745','$2y$10$Ie8y1YCB6weKbuCB9q43KuvkRqqDVCV2qd2EXriUUSy/30SkgBYpe','admin','active',NULL,NULL,'2025-08-27 14:05:55','2025-09-05 08:58:39',21);",
            "INSERT INTO users VALUES(6,'admin@mail.com','simon shabane','admin1@gmail.com','079876567','$2y$10$Ie8y1YCB6weKbuCB9q43KuvkRqqDVCV2qd2EXriUUSy/30SkgBYpe','admin','active',NULL,NULL,'2025-09-05 08:18:36','2025-09-05 08:49:13',281718);",
            "INSERT INTO users VALUES(8,'simon1','shilambila john','wafula@gmail.com','0757563475','$2y$10$wBi2ntXCXPE2/2s1qsEn8OBz6rQ0i.9PCzF7LMnwkdfVgB6byLJnK','admin','active',NULL,NULL,'2025-09-05 08:59:34','2025-09-05 09:00:10',997926);",
            "INSERT INTO users VALUES(10,'fd','gfc','gg@h.hg','9876543','$2y$10$ohyItePGBEoUzUOKiDjk/esMO05/4a2lUIvY4FEdhYYVEu8uor122','manager','active',NULL,NULL,'2025-09-05 13:28:45',NULL,997926);",
            "INSERT INTO users VALUES(11,'Tinashe','Tinashe Chakara','tcesc36@gmail.com','0774594762','$2y$10$yuXykN8KNHc/Qh2SLESik.jKrNRxrL.gXJEzX1A8bS9p0HioTvrUW','admin','active',NULL,NULL,'2025-09-05 18:22:24','2025-09-05 18:43:57',684412);",
            "INSERT INTO users VALUES(12,'T','Tinashe Zulu','hi-linkcontrols@gmail.com','0774594762','$2y$10$BVnhddblC5s8FTyg.cQiYexequhZ7T2KWE6nTynZhY4rNboj4O6he','admin','active',NULL,NULL,'2025-09-05 18:23:49','2025-09-05 18:44:04',816548);",
            "INSERT INTO users VALUES(13,'Superadmin','software vala','hellosoftwarevala@gmail.com','+918348838383','$2y$10$ZsuBLqd28qmci5lu0pv8eONP3zdqKHgU4NmW2QN167FIbWKYvM7kC','superadmin','active',NULL,NULL,'2025-09-05 20:24:28','2025-09-05 20:56:47',0);",
            "INSERT INTO users VALUES(14,'Cashier shop a','Cashier shop a','casshopa@gmail.com','07566774444','$2y$10$WIboZq9Atb9AmXRSHleQ.u/.FUbH794KZ0Wrj9v52bvmJ9ga96fnm','cashier','active',5,NULL,'2025-09-06 05:59:14',NULL,997926);",
            "INSERT INTO users VALUES(15,'Cash','Cash','cash@gmail.com','0000','$2y$10$oiD5ggAvhtZ569As9ZUlhOQSMn58708y7Aae31hRblG9n7d2opv52','cashier','active',7,NULL,'2025-09-06 17:54:21',NULL,684412);",
            "INSERT INTO users VALUES(16,'software-A','SOFTWARE COMPANY A','softwarecompany@gmail.com','9376767876556','$2y$10$NUdrCvTLq4sJ.EEDrlq6yuhbaMfSR3UnwNV5oa1hesPXOceTUGTOW','admin','active',NULL,NULL,'2025-09-12 15:21:27','2025-09-12 15:29:20',840227);",
            "INSERT INTO users VALUES(17,'manager 1','manager a','manager@gmail.com','9348755488734563','$2y$10$oVaeM9h.o/0sk4SGf4s8MOiN20i5N0uet.D8pS0mq37oFmOZfo5x.','manager','active',NULL,NULL,'2025-09-12 15:32:24',NULL,840227);",
            "INSERT INTO users VALUES(19,'supervisorjafar','supervisor jafar','supervisor@jafarshop.com','98765435678','$2y$10$3kq9RqXLYjAIZHFQeGNhj..N3F3HFLPwH372ZtySAxHInbkVJW1cO','supervisor','active',9,NULL,'2025-09-12 15:37:43',NULL,840227);",
            "INSERT INTO users VALUES(20,'cashier@jafarshop','cashier a','cashier@jafarshop.com','487657322378542','$2y$10$.Jt5Q48cKlxfuET9je.S5enldN.W/X6HCMcmdrcEO9Sp3Nm2bBwQu','cashier','active',9,NULL,'2025-09-12 15:38:57',NULL,840227);",
            "INSERT INTO users VALUES(21,'Lady','Lady','lady@gmail.com','0990','$2y$10$ZwzHms0Vc1r0Rq/jAFO7f.pHp4bj0FQuiTRqynNibzSXvQ/DqZ34C','cashier','active',7,NULL,'2025-09-13 08:14:37',NULL,684412);",
            "INSERT INTO users VALUES(22,'Septemberpos','September','septemberpos@gmail.com','0714972244','$2y$10$7Stg.1qar8.22Y7b5R7a4OocLRk3MP8KAZ69uLStR4wu8xBEov1yC','admin','active',NULL,NULL,'2025-09-16 15:22:00','2025-09-16 15:25:06',321544);",
            "INSERT INTO users VALUES(25,'Chipo','Chipo 1','chipo@gmail.com','0000','$2y$10$H6HiI8hKjlxpkoJfjh.1tuJPdiGESlTrfc.dv6D34L.VVFRToRqoa','cashier','active',11,NULL,'2025-09-16 15:33:07',NULL,321544);",
            "INSERT INTO users VALUES(26,'qwe','qwe','qwe@gmail.com','0721985566','$2y$10$IcLGzUy68OfL5c7HFrgEv.vrQZB4SfyXAj2byTSF0aqGZWi7HUwYG','admin','inactive',NULL,NULL,'2025-10-04 08:12:11',NULL,689610);",
            "INSERT INTO users VALUES(27,'Greg','Broker jerry','omarken65@gmail.com','0704931912','$2y$10$LPFaJMVMV7i1dHwvMdsJYuj/5QzBBGF/lEB5Meth8ZD8IzJQOhbgG','admin','inactive',NULL,NULL,'2025-10-04 08:15:29',NULL,598179);",
            "INSERT INTO users VALUES(28,'okello','Samuel Okello','samuelokello929@gmail.com','0741500075','$2y$10$HwbnTr2BXpQaRcMAKK.63uvp19HK7ZqT.dieh2sSsFOH.uDOWlfQm','admin','inactive',NULL,NULL,'2025-10-04 14:27:51',NULL,732099);",
            "INSERT INTO users VALUES(29,'wafula22@gmail.com','wafula','wafula22@gmail.com','0797101745','$2y$10$bye6Nny9RN4Rx9hRYCA.4eqpqzQpQg8Zxy7Pfw.3EjWPUgLV3Rswu','admin','active',NULL,NULL,'2025-10-07 13:54:25','2025-10-11 09:40:14',842883);",
            "INSERT INTO users VALUES(32,'manager178','manager 123','manager178@gmail.com','07988888888','$2y$10$HekBT10TJvm68W4wocgF9.e0qorAgqVDxO5Lsyv2BVm82VbRnPpb2','manager','active',NULL,NULL,'2025-10-07 14:24:53',NULL,842883);",
            "INSERT INTO users VALUES(33,'CASHIER','cashire1','cashier178@gmail.com','0660600606','$2y$10$N3lBwxvs8rtKVX290RUKp.huOfyFqGNSC3ALLvarTYtc6fe3E1aIa','cashier','active',12,NULL,'2025-10-07 14:26:56','2025-10-12 22:33:44',842883);",
            "INSERT INTO users VALUES(35,'johnah','jaonna','johnsup@gmail.com','0795994945','$2y$10$m230Y6DC3plelj4LBPHyteyOiQKC/3hKna/VmpfNx/pT0XVJfiHVO','supervisor','active',12,NULL,'2025-10-07 14:29:32',NULL,842883);",

            // USER_SUBSCRIPTIONS
            "INSERT INTO user_subscriptions VALUES(1,6,281718,'localhost','pos_system','root','','2025-09-05','2025-11-14','pending','2025-09-05 08:18:37','2025-09-16 15:27:11');",
            "INSERT INTO user_subscriptions VALUES(3,8,997926,'localhost','pos_system','root','','2025-09-05','2025-10-05','pending','2025-09-05 08:59:34',NULL);",
            "INSERT INTO user_subscriptions VALUES(4,11,684412,'localhost','pos_system','root','','2025-09-05','2025-10-05','pending','2025-09-05 18:22:24',NULL);",
            "INSERT INTO user_subscriptions VALUES(5,12,816548,'localhost','pos_system','root','','2025-09-05','2025-11-05','pending','2025-09-05 18:23:49','2025-09-05 21:07:20');",
            "INSERT INTO user_subscriptions VALUES(6,13,0,'localhost','pos_system','root','','2025-09-05','2025-11-28','active','2025-09-05 20:24:28','2025-09-16 15:26:43');",
            "INSERT INTO user_subscriptions VALUES(7,16,840227,'localhost','pos_system','root','','2025-09-12','2025-10-12','active','2025-09-12 15:21:27','2025-09-12 15:28:18');",
            "INSERT INTO user_subscriptions VALUES(8,22,321544,'localhost','pos_system','root','','2025-09-16','2025-10-16','pending','2025-09-16 15:22:00',NULL);",
            "INSERT INTO user_subscriptions VALUES(9,26,689610,'localhost','pos_system','root','','2025-10-04','2025-11-03','pending','2025-10-04 08:12:11',NULL);",
            "INSERT INTO user_subscriptions VALUES(10,27,598179,'localhost','pos_system','root','','2025-10-04','2025-11-03','pending','2025-10-04 08:15:29',NULL);",
            "INSERT INTO user_subscriptions VALUES(11,28,732099,'localhost','pos_system','root','','2025-10-04','2025-11-03','pending','2025-10-04 14:27:51',NULL);",
            "INSERT INTO user_subscriptions VALUES(12,29,842883,'localhost','pos_system','root','','2025-10-07','2025-11-06','pending','2025-10-07 13:54:25',NULL);"
        )
       
        insertStatements.forEach { statement ->
            try {
                db.execSQL(statement)
            } catch (e: Exception) {
                Log.e("POSDatabase", "Error inserting data: $statement", e)
            }
        }
    }
   
    private fun createIndexes(db: SQLiteDatabase) {
        db.execSQL("CREATE INDEX `idx_sales_customer_id` ON `sales` (`customer_id`);")
        db.execSQL("CREATE INDEX `idx_sales_shop_id` ON `sales` (`shop_id`);")
        db.execSQL("CREATE INDEX `idx_sales_product_id` ON `sales` (`product_id`);")
        db.execSQL("CREATE INDEX `idx_sales_date` ON `sales` (`sale_date`);")
        db.execSQL("CREATE INDEX `idx_products_category` ON `products` (`category_id`);")
        db.execSQL("CREATE INDEX `idx_users_username` ON `users` (`username`);")
        db.execSQL("CREATE INDEX `idx_users_email` ON `users` (`email`);")
        db.execSQL("CREATE INDEX `idx_customers_phone` ON `customers` (`phone`);")
    }
   
    private fun getAllTables(): List<String> {
        return listOf(
            "categories", "currencies", "currency_settings", "customers", "licenses",
            "measurements", "subscription_plans", "suppliers", "tax_settings", "products",
            "shops", "users", "sales", "customer_debts", "payments", "receipts", "expenses",
            "menu_items", "multicurrency_sales", "printer_settings", "product_measurements",
            "product_shops", "product_wholesale_pricing", "reports", "sale_items", "settings",
            "terminals", "shifts", "shift_expenses", "shop_stock", "stock", "stock_receiving",
            "stock_takes", "stock_transfers", "subscriptions", "terminal_subscriptions",
            "user_permissions", "user_specific_permissions", "user_subscriptions"
        )
    }
   
    // Helper method to get writable database
    fun getWritableDatabase(): SQLiteDatabase = writableDatabase
   
    // Helper method to get readable database
    fun getReadableDatabase(): SQLiteDatabase = readableDatabase
}
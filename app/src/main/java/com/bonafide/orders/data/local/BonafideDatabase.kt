package com.bonafide.orders.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.bonafide.orders.data.local.dao.BowlDao
import com.bonafide.orders.data.local.dao.MenuDao
import com.bonafide.orders.data.local.dao.OrderDao
import com.bonafide.orders.data.local.entity.BowlBatchEntity
import com.bonafide.orders.data.local.entity.MenuItemEntity
import com.bonafide.orders.data.local.entity.OrderEntity
import com.bonafide.orders.data.local.entity.OrderItemEntity

// NOTE: schema changed since Phase 1 (string batch ids, createdByName).
// Uninstall the Phase 1 build once before installing this one.
@Database(
    entities = [MenuItemEntity::class, OrderEntity::class, OrderItemEntity::class, BowlBatchEntity::class],
    version = 1,
    exportSchema = false,
)
abstract class BonafideDatabase : RoomDatabase() {
    abstract fun menuDao(): MenuDao
    abstract fun orderDao(): OrderDao
    abstract fun bowlDao(): BowlDao
}

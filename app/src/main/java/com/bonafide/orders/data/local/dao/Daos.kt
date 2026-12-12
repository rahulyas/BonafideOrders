package com.bonafide.orders.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.bonafide.orders.data.local.entity.BowlBatchEntity
import com.bonafide.orders.data.local.entity.MenuItemEntity
import com.bonafide.orders.data.local.entity.OrderEntity
import com.bonafide.orders.data.local.entity.OrderItemEntity
import com.bonafide.orders.data.local.entity.OrderWithItems
import com.bonafide.orders.domain.model.OrderStatus
import kotlinx.coroutines.flow.Flow

data class BatchUsageRow(val batchId: String, val bigUsed: Int, val smallUsed: Int)

/**
 * Bowls used by a batch = bowl items of non-cancelled orders created while the batch was open.
 * Cancelling an order therefore returns its bowls automatically.
 */
private const val USAGE_SELECT = """
SELECT b.id AS batchId,
  COALESCE(SUM(CASE WHEN oi.bowlSize = 'BIG' THEN oi.quantity END), 0) AS bigUsed,
  COALESCE(SUM(CASE WHEN oi.bowlSize = 'SMALL' THEN oi.quantity END), 0) AS smallUsed
FROM bowl_batches b
LEFT JOIN orders o ON o.createdAt >= b.createdAt
  AND (b.closedAt IS NULL OR o.createdAt < b.closedAt)
  AND o.status != 'CANCELLED'
LEFT JOIN order_items oi ON oi.orderId = o.id
"""

@Dao
interface MenuDao {
    @Query("SELECT * FROM menu_items ORDER BY id")
    fun observeAll(): Flow<List<MenuItemEntity>>

    @Query("SELECT COUNT(*) FROM menu_items")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<MenuItemEntity>)
}

@Dao
interface OrderDao {
    @Transaction
    @Query("SELECT * FROM orders ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<OrderWithItems>>

    @Transaction
    @Query("SELECT * FROM orders WHERE createdAt >= :from AND createdAt < :to ORDER BY createdAt DESC")
    fun observeBetween(from: Long, to: Long): Flow<List<OrderWithItems>>

    @Transaction
    @Query("SELECT * FROM orders WHERE id = :id")
    fun observe(id: String): Flow<OrderWithItems?>

    @Transaction
    @Query("SELECT * FROM orders WHERE id = :id")
    suspend fun get(id: String): OrderWithItems?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertOrder(order: OrderEntity)

    @Insert
    suspend fun insertItems(items: List<OrderItemEntity>)

    @Query("DELETE FROM order_items WHERE orderId = :orderId")
    suspend fun deleteItems(orderId: String)

    @Query("UPDATE orders SET status = :status, updatedAt = :now, isSynced = 0 WHERE id = :id")
    suspend fun updateStatus(id: String, status: OrderStatus, now: Long)

    @Query("SELECT COUNT(*) FROM orders WHERE createdAt >= :since")
    suspend fun countSince(since: Long): Int

    @Query("SELECT updatedAt FROM orders WHERE id = :id")
    suspend fun updatedAt(id: String): Long?

    @Query("SELECT * FROM orders WHERE isSynced = 0")
    suspend fun unsynced(): List<OrderEntity>

    @Query("SELECT * FROM order_items WHERE orderId = :orderId")
    suspend fun itemsFor(orderId: String): List<OrderItemEntity>

    /** Only marks synced if nothing changed while the upload was in flight. */
    @Query("UPDATE orders SET isSynced = 1 WHERE id = :id AND updatedAt = :updatedAt")
    suspend fun markSynced(id: String, updatedAt: Long)

    @Query("SELECT COUNT(*) FROM orders WHERE isSynced = 0")
    fun observeUnsyncedCount(): Flow<Int>
}

@Dao
interface BowlDao {
    @Query("SELECT * FROM bowl_batches WHERE closedAt IS NULL ORDER BY createdAt DESC LIMIT 1")
    suspend fun activeBatch(): BowlBatchEntity?

    @Query("SELECT * FROM bowl_batches ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<BowlBatchEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(batch: BowlBatchEntity)

    @Query("UPDATE bowl_batches SET closedAt = :now, updatedAt = :now, isSynced = 0 WHERE closedAt IS NULL")
    suspend fun closeActive(now: Long)

    @Query(USAGE_SELECT + " GROUP BY b.id")
    fun observeUsage(): Flow<List<BatchUsageRow>>

    @Query(USAGE_SELECT + " WHERE b.id = :id GROUP BY b.id")
    suspend fun usageFor(id: String): BatchUsageRow?

    @Query("SELECT updatedAt FROM bowl_batches WHERE id = :id")
    suspend fun updatedAt(id: String): Long?

    @Query("SELECT * FROM bowl_batches WHERE isSynced = 0")
    suspend fun unsynced(): List<BowlBatchEntity>

    @Query("UPDATE bowl_batches SET isSynced = 1 WHERE id = :id AND updatedAt = :updatedAt")
    suspend fun markSynced(id: String, updatedAt: Long)

    @Query("SELECT COUNT(*) FROM bowl_batches WHERE isSynced = 0")
    fun observeUnsyncedCount(): Flow<Int>
}

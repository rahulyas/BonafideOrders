package com.bonafide.orders.data.local.dao;

import android.database.Cursor;
import android.os.CancellationSignal;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.collection.ArrayMap;
import androidx.room.CoroutinesRoom;
import androidx.room.EntityInsertionAdapter;
import androidx.room.RoomDatabase;
import androidx.room.RoomSQLiteQuery;
import androidx.room.SharedSQLiteStatement;
import androidx.room.util.CursorUtil;
import androidx.room.util.DBUtil;
import androidx.room.util.RelationUtil;
import androidx.room.util.StringUtil;
import androidx.sqlite.db.SupportSQLiteStatement;
import com.bonafide.orders.data.local.entity.OrderEntity;
import com.bonafide.orders.data.local.entity.OrderItemEntity;
import com.bonafide.orders.data.local.entity.OrderWithItems;
import com.bonafide.orders.domain.model.BowlSize;
import com.bonafide.orders.domain.model.OrderStatus;
import java.lang.Class;
import java.lang.Exception;
import java.lang.IllegalArgumentException;
import java.lang.Integer;
import java.lang.Long;
import java.lang.Object;
import java.lang.Override;
import java.lang.String;
import java.lang.StringBuilder;
import java.lang.SuppressWarnings;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.concurrent.Callable;
import javax.annotation.processing.Generated;
import kotlin.Unit;
import kotlin.coroutines.Continuation;
import kotlinx.coroutines.flow.Flow;

@Generated("androidx.room.RoomProcessor")
@SuppressWarnings({"unchecked", "deprecation"})
public final class OrderDao_Impl implements OrderDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<OrderEntity> __insertionAdapterOfOrderEntity;

  private final EntityInsertionAdapter<OrderItemEntity> __insertionAdapterOfOrderItemEntity;

  private final SharedSQLiteStatement __preparedStmtOfDeleteItems;

  private final SharedSQLiteStatement __preparedStmtOfUpdateStatus;

  private final SharedSQLiteStatement __preparedStmtOfMarkSynced;

  public OrderDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfOrderEntity = new EntityInsertionAdapter<OrderEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `orders` (`id`,`orderNumber`,`customerName`,`status`,`createdBy`,`createdByName`,`createdAt`,`updatedAt`,`isSynced`) VALUES (?,?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final OrderEntity entity) {
        statement.bindString(1, entity.getId());
        statement.bindLong(2, entity.getOrderNumber());
        statement.bindString(3, entity.getCustomerName());
        statement.bindString(4, __OrderStatus_enumToString(entity.getStatus()));
        statement.bindString(5, entity.getCreatedBy());
        statement.bindString(6, entity.getCreatedByName());
        statement.bindLong(7, entity.getCreatedAt());
        statement.bindLong(8, entity.getUpdatedAt());
        final int _tmp = entity.isSynced() ? 1 : 0;
        statement.bindLong(9, _tmp);
      }
    };
    this.__insertionAdapterOfOrderItemEntity = new EntityInsertionAdapter<OrderItemEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR ABORT INTO `order_items` (`rowId`,`orderId`,`menuItemId`,`name`,`unitPrice`,`quantity`,`bowlSize`) VALUES (nullif(?, 0),?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final OrderItemEntity entity) {
        statement.bindLong(1, entity.getRowId());
        statement.bindString(2, entity.getOrderId());
        statement.bindLong(3, entity.getMenuItemId());
        statement.bindString(4, entity.getName());
        statement.bindLong(5, entity.getUnitPrice());
        statement.bindLong(6, entity.getQuantity());
        if (entity.getBowlSize() == null) {
          statement.bindNull(7);
        } else {
          statement.bindString(7, __BowlSize_enumToString(entity.getBowlSize()));
        }
      }
    };
    this.__preparedStmtOfDeleteItems = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM order_items WHERE orderId = ?";
        return _query;
      }
    };
    this.__preparedStmtOfUpdateStatus = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "UPDATE orders SET status = ?, updatedAt = ?, isSynced = 0 WHERE id = ?";
        return _query;
      }
    };
    this.__preparedStmtOfMarkSynced = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "UPDATE orders SET isSynced = 1 WHERE id = ? AND updatedAt = ?";
        return _query;
      }
    };
  }

  @Override
  public Object upsertOrder(final OrderEntity order, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfOrderEntity.insert(order);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object insertItems(final List<OrderItemEntity> items,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfOrderItemEntity.insert(items);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object deleteItems(final String orderId, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfDeleteItems.acquire();
        int _argIndex = 1;
        _stmt.bindString(_argIndex, orderId);
        try {
          __db.beginTransaction();
          try {
            _stmt.executeUpdateDelete();
            __db.setTransactionSuccessful();
            return Unit.INSTANCE;
          } finally {
            __db.endTransaction();
          }
        } finally {
          __preparedStmtOfDeleteItems.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object updateStatus(final String id, final OrderStatus status, final long now,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfUpdateStatus.acquire();
        int _argIndex = 1;
        _stmt.bindString(_argIndex, __OrderStatus_enumToString(status));
        _argIndex = 2;
        _stmt.bindLong(_argIndex, now);
        _argIndex = 3;
        _stmt.bindString(_argIndex, id);
        try {
          __db.beginTransaction();
          try {
            _stmt.executeUpdateDelete();
            __db.setTransactionSuccessful();
            return Unit.INSTANCE;
          } finally {
            __db.endTransaction();
          }
        } finally {
          __preparedStmtOfUpdateStatus.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object markSynced(final String id, final long updatedAt,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfMarkSynced.acquire();
        int _argIndex = 1;
        _stmt.bindString(_argIndex, id);
        _argIndex = 2;
        _stmt.bindLong(_argIndex, updatedAt);
        try {
          __db.beginTransaction();
          try {
            _stmt.executeUpdateDelete();
            __db.setTransactionSuccessful();
            return Unit.INSTANCE;
          } finally {
            __db.endTransaction();
          }
        } finally {
          __preparedStmtOfMarkSynced.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Flow<List<OrderWithItems>> observeAll() {
    final String _sql = "SELECT * FROM orders ORDER BY createdAt DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, true, new String[] {"order_items",
        "orders"}, new Callable<List<OrderWithItems>>() {
      @Override
      @NonNull
      public List<OrderWithItems> call() throws Exception {
        __db.beginTransaction();
        try {
          final Cursor _cursor = DBUtil.query(__db, _statement, true, null);
          try {
            final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
            final int _cursorIndexOfOrderNumber = CursorUtil.getColumnIndexOrThrow(_cursor, "orderNumber");
            final int _cursorIndexOfCustomerName = CursorUtil.getColumnIndexOrThrow(_cursor, "customerName");
            final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
            final int _cursorIndexOfCreatedBy = CursorUtil.getColumnIndexOrThrow(_cursor, "createdBy");
            final int _cursorIndexOfCreatedByName = CursorUtil.getColumnIndexOrThrow(_cursor, "createdByName");
            final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
            final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedAt");
            final int _cursorIndexOfIsSynced = CursorUtil.getColumnIndexOrThrow(_cursor, "isSynced");
            final ArrayMap<String, ArrayList<OrderItemEntity>> _collectionItems = new ArrayMap<String, ArrayList<OrderItemEntity>>();
            while (_cursor.moveToNext()) {
              final String _tmpKey;
              _tmpKey = _cursor.getString(_cursorIndexOfId);
              if (!_collectionItems.containsKey(_tmpKey)) {
                _collectionItems.put(_tmpKey, new ArrayList<OrderItemEntity>());
              }
            }
            _cursor.moveToPosition(-1);
            __fetchRelationshiporderItemsAscomBonafideOrdersDataLocalEntityOrderItemEntity(_collectionItems);
            final List<OrderWithItems> _result = new ArrayList<OrderWithItems>(_cursor.getCount());
            while (_cursor.moveToNext()) {
              final OrderWithItems _item;
              final OrderEntity _tmpOrder;
              final String _tmpId;
              _tmpId = _cursor.getString(_cursorIndexOfId);
              final int _tmpOrderNumber;
              _tmpOrderNumber = _cursor.getInt(_cursorIndexOfOrderNumber);
              final String _tmpCustomerName;
              _tmpCustomerName = _cursor.getString(_cursorIndexOfCustomerName);
              final OrderStatus _tmpStatus;
              _tmpStatus = __OrderStatus_stringToEnum(_cursor.getString(_cursorIndexOfStatus));
              final String _tmpCreatedBy;
              _tmpCreatedBy = _cursor.getString(_cursorIndexOfCreatedBy);
              final String _tmpCreatedByName;
              _tmpCreatedByName = _cursor.getString(_cursorIndexOfCreatedByName);
              final long _tmpCreatedAt;
              _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
              final long _tmpUpdatedAt;
              _tmpUpdatedAt = _cursor.getLong(_cursorIndexOfUpdatedAt);
              final boolean _tmpIsSynced;
              final int _tmp;
              _tmp = _cursor.getInt(_cursorIndexOfIsSynced);
              _tmpIsSynced = _tmp != 0;
              _tmpOrder = new OrderEntity(_tmpId,_tmpOrderNumber,_tmpCustomerName,_tmpStatus,_tmpCreatedBy,_tmpCreatedByName,_tmpCreatedAt,_tmpUpdatedAt,_tmpIsSynced);
              final ArrayList<OrderItemEntity> _tmpItemsCollection;
              final String _tmpKey_1;
              _tmpKey_1 = _cursor.getString(_cursorIndexOfId);
              _tmpItemsCollection = _collectionItems.get(_tmpKey_1);
              _item = new OrderWithItems(_tmpOrder,_tmpItemsCollection);
              _result.add(_item);
            }
            __db.setTransactionSuccessful();
            return _result;
          } finally {
            _cursor.close();
          }
        } finally {
          __db.endTransaction();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public Flow<List<OrderWithItems>> observeBetween(final long from, final long to) {
    final String _sql = "SELECT * FROM orders WHERE createdAt >= ? AND createdAt < ? ORDER BY createdAt DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 2);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, from);
    _argIndex = 2;
    _statement.bindLong(_argIndex, to);
    return CoroutinesRoom.createFlow(__db, true, new String[] {"order_items",
        "orders"}, new Callable<List<OrderWithItems>>() {
      @Override
      @NonNull
      public List<OrderWithItems> call() throws Exception {
        __db.beginTransaction();
        try {
          final Cursor _cursor = DBUtil.query(__db, _statement, true, null);
          try {
            final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
            final int _cursorIndexOfOrderNumber = CursorUtil.getColumnIndexOrThrow(_cursor, "orderNumber");
            final int _cursorIndexOfCustomerName = CursorUtil.getColumnIndexOrThrow(_cursor, "customerName");
            final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
            final int _cursorIndexOfCreatedBy = CursorUtil.getColumnIndexOrThrow(_cursor, "createdBy");
            final int _cursorIndexOfCreatedByName = CursorUtil.getColumnIndexOrThrow(_cursor, "createdByName");
            final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
            final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedAt");
            final int _cursorIndexOfIsSynced = CursorUtil.getColumnIndexOrThrow(_cursor, "isSynced");
            final ArrayMap<String, ArrayList<OrderItemEntity>> _collectionItems = new ArrayMap<String, ArrayList<OrderItemEntity>>();
            while (_cursor.moveToNext()) {
              final String _tmpKey;
              _tmpKey = _cursor.getString(_cursorIndexOfId);
              if (!_collectionItems.containsKey(_tmpKey)) {
                _collectionItems.put(_tmpKey, new ArrayList<OrderItemEntity>());
              }
            }
            _cursor.moveToPosition(-1);
            __fetchRelationshiporderItemsAscomBonafideOrdersDataLocalEntityOrderItemEntity(_collectionItems);
            final List<OrderWithItems> _result = new ArrayList<OrderWithItems>(_cursor.getCount());
            while (_cursor.moveToNext()) {
              final OrderWithItems _item;
              final OrderEntity _tmpOrder;
              final String _tmpId;
              _tmpId = _cursor.getString(_cursorIndexOfId);
              final int _tmpOrderNumber;
              _tmpOrderNumber = _cursor.getInt(_cursorIndexOfOrderNumber);
              final String _tmpCustomerName;
              _tmpCustomerName = _cursor.getString(_cursorIndexOfCustomerName);
              final OrderStatus _tmpStatus;
              _tmpStatus = __OrderStatus_stringToEnum(_cursor.getString(_cursorIndexOfStatus));
              final String _tmpCreatedBy;
              _tmpCreatedBy = _cursor.getString(_cursorIndexOfCreatedBy);
              final String _tmpCreatedByName;
              _tmpCreatedByName = _cursor.getString(_cursorIndexOfCreatedByName);
              final long _tmpCreatedAt;
              _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
              final long _tmpUpdatedAt;
              _tmpUpdatedAt = _cursor.getLong(_cursorIndexOfUpdatedAt);
              final boolean _tmpIsSynced;
              final int _tmp;
              _tmp = _cursor.getInt(_cursorIndexOfIsSynced);
              _tmpIsSynced = _tmp != 0;
              _tmpOrder = new OrderEntity(_tmpId,_tmpOrderNumber,_tmpCustomerName,_tmpStatus,_tmpCreatedBy,_tmpCreatedByName,_tmpCreatedAt,_tmpUpdatedAt,_tmpIsSynced);
              final ArrayList<OrderItemEntity> _tmpItemsCollection;
              final String _tmpKey_1;
              _tmpKey_1 = _cursor.getString(_cursorIndexOfId);
              _tmpItemsCollection = _collectionItems.get(_tmpKey_1);
              _item = new OrderWithItems(_tmpOrder,_tmpItemsCollection);
              _result.add(_item);
            }
            __db.setTransactionSuccessful();
            return _result;
          } finally {
            _cursor.close();
          }
        } finally {
          __db.endTransaction();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public Flow<OrderWithItems> observe(final String id) {
    final String _sql = "SELECT * FROM orders WHERE id = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, id);
    return CoroutinesRoom.createFlow(__db, true, new String[] {"order_items",
        "orders"}, new Callable<OrderWithItems>() {
      @Override
      @Nullable
      public OrderWithItems call() throws Exception {
        __db.beginTransaction();
        try {
          final Cursor _cursor = DBUtil.query(__db, _statement, true, null);
          try {
            final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
            final int _cursorIndexOfOrderNumber = CursorUtil.getColumnIndexOrThrow(_cursor, "orderNumber");
            final int _cursorIndexOfCustomerName = CursorUtil.getColumnIndexOrThrow(_cursor, "customerName");
            final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
            final int _cursorIndexOfCreatedBy = CursorUtil.getColumnIndexOrThrow(_cursor, "createdBy");
            final int _cursorIndexOfCreatedByName = CursorUtil.getColumnIndexOrThrow(_cursor, "createdByName");
            final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
            final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedAt");
            final int _cursorIndexOfIsSynced = CursorUtil.getColumnIndexOrThrow(_cursor, "isSynced");
            final ArrayMap<String, ArrayList<OrderItemEntity>> _collectionItems = new ArrayMap<String, ArrayList<OrderItemEntity>>();
            while (_cursor.moveToNext()) {
              final String _tmpKey;
              _tmpKey = _cursor.getString(_cursorIndexOfId);
              if (!_collectionItems.containsKey(_tmpKey)) {
                _collectionItems.put(_tmpKey, new ArrayList<OrderItemEntity>());
              }
            }
            _cursor.moveToPosition(-1);
            __fetchRelationshiporderItemsAscomBonafideOrdersDataLocalEntityOrderItemEntity(_collectionItems);
            final OrderWithItems _result;
            if (_cursor.moveToFirst()) {
              final OrderEntity _tmpOrder;
              final String _tmpId;
              _tmpId = _cursor.getString(_cursorIndexOfId);
              final int _tmpOrderNumber;
              _tmpOrderNumber = _cursor.getInt(_cursorIndexOfOrderNumber);
              final String _tmpCustomerName;
              _tmpCustomerName = _cursor.getString(_cursorIndexOfCustomerName);
              final OrderStatus _tmpStatus;
              _tmpStatus = __OrderStatus_stringToEnum(_cursor.getString(_cursorIndexOfStatus));
              final String _tmpCreatedBy;
              _tmpCreatedBy = _cursor.getString(_cursorIndexOfCreatedBy);
              final String _tmpCreatedByName;
              _tmpCreatedByName = _cursor.getString(_cursorIndexOfCreatedByName);
              final long _tmpCreatedAt;
              _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
              final long _tmpUpdatedAt;
              _tmpUpdatedAt = _cursor.getLong(_cursorIndexOfUpdatedAt);
              final boolean _tmpIsSynced;
              final int _tmp;
              _tmp = _cursor.getInt(_cursorIndexOfIsSynced);
              _tmpIsSynced = _tmp != 0;
              _tmpOrder = new OrderEntity(_tmpId,_tmpOrderNumber,_tmpCustomerName,_tmpStatus,_tmpCreatedBy,_tmpCreatedByName,_tmpCreatedAt,_tmpUpdatedAt,_tmpIsSynced);
              final ArrayList<OrderItemEntity> _tmpItemsCollection;
              final String _tmpKey_1;
              _tmpKey_1 = _cursor.getString(_cursorIndexOfId);
              _tmpItemsCollection = _collectionItems.get(_tmpKey_1);
              _result = new OrderWithItems(_tmpOrder,_tmpItemsCollection);
            } else {
              _result = null;
            }
            __db.setTransactionSuccessful();
            return _result;
          } finally {
            _cursor.close();
          }
        } finally {
          __db.endTransaction();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public Object get(final String id, final Continuation<? super OrderWithItems> $completion) {
    final String _sql = "SELECT * FROM orders WHERE id = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, id);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, true, _cancellationSignal, new Callable<OrderWithItems>() {
      @Override
      @Nullable
      public OrderWithItems call() throws Exception {
        __db.beginTransaction();
        try {
          final Cursor _cursor = DBUtil.query(__db, _statement, true, null);
          try {
            final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
            final int _cursorIndexOfOrderNumber = CursorUtil.getColumnIndexOrThrow(_cursor, "orderNumber");
            final int _cursorIndexOfCustomerName = CursorUtil.getColumnIndexOrThrow(_cursor, "customerName");
            final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
            final int _cursorIndexOfCreatedBy = CursorUtil.getColumnIndexOrThrow(_cursor, "createdBy");
            final int _cursorIndexOfCreatedByName = CursorUtil.getColumnIndexOrThrow(_cursor, "createdByName");
            final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
            final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedAt");
            final int _cursorIndexOfIsSynced = CursorUtil.getColumnIndexOrThrow(_cursor, "isSynced");
            final ArrayMap<String, ArrayList<OrderItemEntity>> _collectionItems = new ArrayMap<String, ArrayList<OrderItemEntity>>();
            while (_cursor.moveToNext()) {
              final String _tmpKey;
              _tmpKey = _cursor.getString(_cursorIndexOfId);
              if (!_collectionItems.containsKey(_tmpKey)) {
                _collectionItems.put(_tmpKey, new ArrayList<OrderItemEntity>());
              }
            }
            _cursor.moveToPosition(-1);
            __fetchRelationshiporderItemsAscomBonafideOrdersDataLocalEntityOrderItemEntity(_collectionItems);
            final OrderWithItems _result;
            if (_cursor.moveToFirst()) {
              final OrderEntity _tmpOrder;
              final String _tmpId;
              _tmpId = _cursor.getString(_cursorIndexOfId);
              final int _tmpOrderNumber;
              _tmpOrderNumber = _cursor.getInt(_cursorIndexOfOrderNumber);
              final String _tmpCustomerName;
              _tmpCustomerName = _cursor.getString(_cursorIndexOfCustomerName);
              final OrderStatus _tmpStatus;
              _tmpStatus = __OrderStatus_stringToEnum(_cursor.getString(_cursorIndexOfStatus));
              final String _tmpCreatedBy;
              _tmpCreatedBy = _cursor.getString(_cursorIndexOfCreatedBy);
              final String _tmpCreatedByName;
              _tmpCreatedByName = _cursor.getString(_cursorIndexOfCreatedByName);
              final long _tmpCreatedAt;
              _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
              final long _tmpUpdatedAt;
              _tmpUpdatedAt = _cursor.getLong(_cursorIndexOfUpdatedAt);
              final boolean _tmpIsSynced;
              final int _tmp;
              _tmp = _cursor.getInt(_cursorIndexOfIsSynced);
              _tmpIsSynced = _tmp != 0;
              _tmpOrder = new OrderEntity(_tmpId,_tmpOrderNumber,_tmpCustomerName,_tmpStatus,_tmpCreatedBy,_tmpCreatedByName,_tmpCreatedAt,_tmpUpdatedAt,_tmpIsSynced);
              final ArrayList<OrderItemEntity> _tmpItemsCollection;
              final String _tmpKey_1;
              _tmpKey_1 = _cursor.getString(_cursorIndexOfId);
              _tmpItemsCollection = _collectionItems.get(_tmpKey_1);
              _result = new OrderWithItems(_tmpOrder,_tmpItemsCollection);
            } else {
              _result = null;
            }
            __db.setTransactionSuccessful();
            return _result;
          } finally {
            _cursor.close();
            _statement.release();
          }
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object countSince(final long since, final Continuation<? super Integer> $completion) {
    final String _sql = "SELECT COUNT(*) FROM orders WHERE createdAt >= ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, since);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<Integer>() {
      @Override
      @NonNull
      public Integer call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final Integer _result;
          if (_cursor.moveToFirst()) {
            final int _tmp;
            _tmp = _cursor.getInt(0);
            _result = _tmp;
          } else {
            _result = 0;
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @Override
  public Object updatedAt(final String id, final Continuation<? super Long> $completion) {
    final String _sql = "SELECT updatedAt FROM orders WHERE id = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, id);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<Long>() {
      @Override
      @Nullable
      public Long call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final Long _result;
          if (_cursor.moveToFirst()) {
            if (_cursor.isNull(0)) {
              _result = null;
            } else {
              _result = _cursor.getLong(0);
            }
          } else {
            _result = null;
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @Override
  public Object unsynced(final Continuation<? super List<OrderEntity>> $completion) {
    final String _sql = "SELECT * FROM orders WHERE isSynced = 0";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<OrderEntity>>() {
      @Override
      @NonNull
      public List<OrderEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfOrderNumber = CursorUtil.getColumnIndexOrThrow(_cursor, "orderNumber");
          final int _cursorIndexOfCustomerName = CursorUtil.getColumnIndexOrThrow(_cursor, "customerName");
          final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
          final int _cursorIndexOfCreatedBy = CursorUtil.getColumnIndexOrThrow(_cursor, "createdBy");
          final int _cursorIndexOfCreatedByName = CursorUtil.getColumnIndexOrThrow(_cursor, "createdByName");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedAt");
          final int _cursorIndexOfIsSynced = CursorUtil.getColumnIndexOrThrow(_cursor, "isSynced");
          final List<OrderEntity> _result = new ArrayList<OrderEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final OrderEntity _item;
            final String _tmpId;
            _tmpId = _cursor.getString(_cursorIndexOfId);
            final int _tmpOrderNumber;
            _tmpOrderNumber = _cursor.getInt(_cursorIndexOfOrderNumber);
            final String _tmpCustomerName;
            _tmpCustomerName = _cursor.getString(_cursorIndexOfCustomerName);
            final OrderStatus _tmpStatus;
            _tmpStatus = __OrderStatus_stringToEnum(_cursor.getString(_cursorIndexOfStatus));
            final String _tmpCreatedBy;
            _tmpCreatedBy = _cursor.getString(_cursorIndexOfCreatedBy);
            final String _tmpCreatedByName;
            _tmpCreatedByName = _cursor.getString(_cursorIndexOfCreatedByName);
            final long _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            final long _tmpUpdatedAt;
            _tmpUpdatedAt = _cursor.getLong(_cursorIndexOfUpdatedAt);
            final boolean _tmpIsSynced;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsSynced);
            _tmpIsSynced = _tmp != 0;
            _item = new OrderEntity(_tmpId,_tmpOrderNumber,_tmpCustomerName,_tmpStatus,_tmpCreatedBy,_tmpCreatedByName,_tmpCreatedAt,_tmpUpdatedAt,_tmpIsSynced);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @Override
  public Object itemsFor(final String orderId,
      final Continuation<? super List<OrderItemEntity>> $completion) {
    final String _sql = "SELECT * FROM order_items WHERE orderId = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, orderId);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<OrderItemEntity>>() {
      @Override
      @NonNull
      public List<OrderItemEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfRowId = CursorUtil.getColumnIndexOrThrow(_cursor, "rowId");
          final int _cursorIndexOfOrderId = CursorUtil.getColumnIndexOrThrow(_cursor, "orderId");
          final int _cursorIndexOfMenuItemId = CursorUtil.getColumnIndexOrThrow(_cursor, "menuItemId");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfUnitPrice = CursorUtil.getColumnIndexOrThrow(_cursor, "unitPrice");
          final int _cursorIndexOfQuantity = CursorUtil.getColumnIndexOrThrow(_cursor, "quantity");
          final int _cursorIndexOfBowlSize = CursorUtil.getColumnIndexOrThrow(_cursor, "bowlSize");
          final List<OrderItemEntity> _result = new ArrayList<OrderItemEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final OrderItemEntity _item;
            final long _tmpRowId;
            _tmpRowId = _cursor.getLong(_cursorIndexOfRowId);
            final String _tmpOrderId;
            _tmpOrderId = _cursor.getString(_cursorIndexOfOrderId);
            final int _tmpMenuItemId;
            _tmpMenuItemId = _cursor.getInt(_cursorIndexOfMenuItemId);
            final String _tmpName;
            _tmpName = _cursor.getString(_cursorIndexOfName);
            final int _tmpUnitPrice;
            _tmpUnitPrice = _cursor.getInt(_cursorIndexOfUnitPrice);
            final int _tmpQuantity;
            _tmpQuantity = _cursor.getInt(_cursorIndexOfQuantity);
            final BowlSize _tmpBowlSize;
            if (_cursor.isNull(_cursorIndexOfBowlSize)) {
              _tmpBowlSize = null;
            } else {
              _tmpBowlSize = __BowlSize_stringToEnum(_cursor.getString(_cursorIndexOfBowlSize));
            }
            _item = new OrderItemEntity(_tmpRowId,_tmpOrderId,_tmpMenuItemId,_tmpName,_tmpUnitPrice,_tmpQuantity,_tmpBowlSize);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @Override
  public Flow<Integer> observeUnsyncedCount() {
    final String _sql = "SELECT COUNT(*) FROM orders WHERE isSynced = 0";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"orders"}, new Callable<Integer>() {
      @Override
      @NonNull
      public Integer call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final Integer _result;
          if (_cursor.moveToFirst()) {
            final int _tmp;
            _tmp = _cursor.getInt(0);
            _result = _tmp;
          } else {
            _result = 0;
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @NonNull
  public static List<Class<?>> getRequiredConverters() {
    return Collections.emptyList();
  }

  private String __OrderStatus_enumToString(@NonNull final OrderStatus _value) {
    switch (_value) {
      case PENDING: return "PENDING";
      case PROCESSING: return "PROCESSING";
      case COMPLETED: return "COMPLETED";
      case CANCELLED: return "CANCELLED";
      default: throw new IllegalArgumentException("Can't convert enum to string, unknown enum value: " + _value);
    }
  }

  private String __BowlSize_enumToString(@NonNull final BowlSize _value) {
    switch (_value) {
      case BIG: return "BIG";
      case SMALL: return "SMALL";
      default: throw new IllegalArgumentException("Can't convert enum to string, unknown enum value: " + _value);
    }
  }

  private BowlSize __BowlSize_stringToEnum(@NonNull final String _value) {
    switch (_value) {
      case "BIG": return BowlSize.BIG;
      case "SMALL": return BowlSize.SMALL;
      default: throw new IllegalArgumentException("Can't convert value to enum, unknown value: " + _value);
    }
  }

  private void __fetchRelationshiporderItemsAscomBonafideOrdersDataLocalEntityOrderItemEntity(
      @NonNull final ArrayMap<String, ArrayList<OrderItemEntity>> _map) {
    final Set<String> __mapKeySet = _map.keySet();
    if (__mapKeySet.isEmpty()) {
      return;
    }
    if (_map.size() > RoomDatabase.MAX_BIND_PARAMETER_CNT) {
      RelationUtil.recursiveFetchArrayMap(_map, true, (map) -> {
        __fetchRelationshiporderItemsAscomBonafideOrdersDataLocalEntityOrderItemEntity(map);
        return Unit.INSTANCE;
      });
      return;
    }
    final StringBuilder _stringBuilder = StringUtil.newStringBuilder();
    _stringBuilder.append("SELECT `rowId`,`orderId`,`menuItemId`,`name`,`unitPrice`,`quantity`,`bowlSize` FROM `order_items` WHERE `orderId` IN (");
    final int _inputSize = __mapKeySet.size();
    StringUtil.appendPlaceholders(_stringBuilder, _inputSize);
    _stringBuilder.append(")");
    final String _sql = _stringBuilder.toString();
    final int _argCount = 0 + _inputSize;
    final RoomSQLiteQuery _stmt = RoomSQLiteQuery.acquire(_sql, _argCount);
    int _argIndex = 1;
    for (String _item : __mapKeySet) {
      _stmt.bindString(_argIndex, _item);
      _argIndex++;
    }
    final Cursor _cursor = DBUtil.query(__db, _stmt, false, null);
    try {
      final int _itemKeyIndex = CursorUtil.getColumnIndex(_cursor, "orderId");
      if (_itemKeyIndex == -1) {
        return;
      }
      final int _cursorIndexOfRowId = 0;
      final int _cursorIndexOfOrderId = 1;
      final int _cursorIndexOfMenuItemId = 2;
      final int _cursorIndexOfName = 3;
      final int _cursorIndexOfUnitPrice = 4;
      final int _cursorIndexOfQuantity = 5;
      final int _cursorIndexOfBowlSize = 6;
      while (_cursor.moveToNext()) {
        final String _tmpKey;
        _tmpKey = _cursor.getString(_itemKeyIndex);
        final ArrayList<OrderItemEntity> _tmpRelation = _map.get(_tmpKey);
        if (_tmpRelation != null) {
          final OrderItemEntity _item_1;
          final long _tmpRowId;
          _tmpRowId = _cursor.getLong(_cursorIndexOfRowId);
          final String _tmpOrderId;
          _tmpOrderId = _cursor.getString(_cursorIndexOfOrderId);
          final int _tmpMenuItemId;
          _tmpMenuItemId = _cursor.getInt(_cursorIndexOfMenuItemId);
          final String _tmpName;
          _tmpName = _cursor.getString(_cursorIndexOfName);
          final int _tmpUnitPrice;
          _tmpUnitPrice = _cursor.getInt(_cursorIndexOfUnitPrice);
          final int _tmpQuantity;
          _tmpQuantity = _cursor.getInt(_cursorIndexOfQuantity);
          final BowlSize _tmpBowlSize;
          if (_cursor.isNull(_cursorIndexOfBowlSize)) {
            _tmpBowlSize = null;
          } else {
            _tmpBowlSize = __BowlSize_stringToEnum(_cursor.getString(_cursorIndexOfBowlSize));
          }
          _item_1 = new OrderItemEntity(_tmpRowId,_tmpOrderId,_tmpMenuItemId,_tmpName,_tmpUnitPrice,_tmpQuantity,_tmpBowlSize);
          _tmpRelation.add(_item_1);
        }
      }
    } finally {
      _cursor.close();
    }
  }

  private OrderStatus __OrderStatus_stringToEnum(@NonNull final String _value) {
    switch (_value) {
      case "PENDING": return OrderStatus.PENDING;
      case "PROCESSING": return OrderStatus.PROCESSING;
      case "COMPLETED": return OrderStatus.COMPLETED;
      case "CANCELLED": return OrderStatus.CANCELLED;
      default: throw new IllegalArgumentException("Can't convert value to enum, unknown value: " + _value);
    }
  }
}

package com.bonafide.orders.data.local.dao;

import android.database.Cursor;
import android.os.CancellationSignal;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.room.CoroutinesRoom;
import androidx.room.EntityInsertionAdapter;
import androidx.room.RoomDatabase;
import androidx.room.RoomSQLiteQuery;
import androidx.room.SharedSQLiteStatement;
import androidx.room.util.CursorUtil;
import androidx.room.util.DBUtil;
import androidx.sqlite.db.SupportSQLiteStatement;
import com.bonafide.orders.data.local.entity.BowlBatchEntity;
import java.lang.Class;
import java.lang.Exception;
import java.lang.Integer;
import java.lang.Long;
import java.lang.Object;
import java.lang.Override;
import java.lang.String;
import java.lang.SuppressWarnings;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.Callable;
import javax.annotation.processing.Generated;
import kotlin.Unit;
import kotlin.coroutines.Continuation;
import kotlinx.coroutines.flow.Flow;

@Generated("androidx.room.RoomProcessor")
@SuppressWarnings({"unchecked", "deprecation"})
public final class BowlDao_Impl implements BowlDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<BowlBatchEntity> __insertionAdapterOfBowlBatchEntity;

  private final SharedSQLiteStatement __preparedStmtOfCloseActive;

  private final SharedSQLiteStatement __preparedStmtOfMarkSynced;

  public BowlDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfBowlBatchEntity = new EntityInsertionAdapter<BowlBatchEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `bowl_batches` (`id`,`bigTotal`,`smallTotal`,`createdAt`,`closedAt`,`createdBy`,`updatedAt`,`isSynced`) VALUES (?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final BowlBatchEntity entity) {
        statement.bindString(1, entity.getId());
        statement.bindLong(2, entity.getBigTotal());
        statement.bindLong(3, entity.getSmallTotal());
        statement.bindLong(4, entity.getCreatedAt());
        if (entity.getClosedAt() == null) {
          statement.bindNull(5);
        } else {
          statement.bindLong(5, entity.getClosedAt());
        }
        statement.bindString(6, entity.getCreatedBy());
        statement.bindLong(7, entity.getUpdatedAt());
        final int _tmp = entity.isSynced() ? 1 : 0;
        statement.bindLong(8, _tmp);
      }
    };
    this.__preparedStmtOfCloseActive = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "UPDATE bowl_batches SET closedAt = ?, updatedAt = ?, isSynced = 0 WHERE closedAt IS NULL";
        return _query;
      }
    };
    this.__preparedStmtOfMarkSynced = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "UPDATE bowl_batches SET isSynced = 1 WHERE id = ? AND updatedAt = ?";
        return _query;
      }
    };
  }

  @Override
  public Object upsert(final BowlBatchEntity batch, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfBowlBatchEntity.insert(batch);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object closeActive(final long now, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfCloseActive.acquire();
        int _argIndex = 1;
        _stmt.bindLong(_argIndex, now);
        _argIndex = 2;
        _stmt.bindLong(_argIndex, now);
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
          __preparedStmtOfCloseActive.release(_stmt);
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
  public Object activeBatch(final Continuation<? super BowlBatchEntity> $completion) {
    final String _sql = "SELECT * FROM bowl_batches WHERE closedAt IS NULL ORDER BY createdAt DESC LIMIT 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<BowlBatchEntity>() {
      @Override
      @Nullable
      public BowlBatchEntity call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfBigTotal = CursorUtil.getColumnIndexOrThrow(_cursor, "bigTotal");
          final int _cursorIndexOfSmallTotal = CursorUtil.getColumnIndexOrThrow(_cursor, "smallTotal");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final int _cursorIndexOfClosedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "closedAt");
          final int _cursorIndexOfCreatedBy = CursorUtil.getColumnIndexOrThrow(_cursor, "createdBy");
          final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedAt");
          final int _cursorIndexOfIsSynced = CursorUtil.getColumnIndexOrThrow(_cursor, "isSynced");
          final BowlBatchEntity _result;
          if (_cursor.moveToFirst()) {
            final String _tmpId;
            _tmpId = _cursor.getString(_cursorIndexOfId);
            final int _tmpBigTotal;
            _tmpBigTotal = _cursor.getInt(_cursorIndexOfBigTotal);
            final int _tmpSmallTotal;
            _tmpSmallTotal = _cursor.getInt(_cursorIndexOfSmallTotal);
            final long _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            final Long _tmpClosedAt;
            if (_cursor.isNull(_cursorIndexOfClosedAt)) {
              _tmpClosedAt = null;
            } else {
              _tmpClosedAt = _cursor.getLong(_cursorIndexOfClosedAt);
            }
            final String _tmpCreatedBy;
            _tmpCreatedBy = _cursor.getString(_cursorIndexOfCreatedBy);
            final long _tmpUpdatedAt;
            _tmpUpdatedAt = _cursor.getLong(_cursorIndexOfUpdatedAt);
            final boolean _tmpIsSynced;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsSynced);
            _tmpIsSynced = _tmp != 0;
            _result = new BowlBatchEntity(_tmpId,_tmpBigTotal,_tmpSmallTotal,_tmpCreatedAt,_tmpClosedAt,_tmpCreatedBy,_tmpUpdatedAt,_tmpIsSynced);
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
  public Flow<List<BowlBatchEntity>> observeAll() {
    final String _sql = "SELECT * FROM bowl_batches ORDER BY createdAt DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"bowl_batches"}, new Callable<List<BowlBatchEntity>>() {
      @Override
      @NonNull
      public List<BowlBatchEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfBigTotal = CursorUtil.getColumnIndexOrThrow(_cursor, "bigTotal");
          final int _cursorIndexOfSmallTotal = CursorUtil.getColumnIndexOrThrow(_cursor, "smallTotal");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final int _cursorIndexOfClosedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "closedAt");
          final int _cursorIndexOfCreatedBy = CursorUtil.getColumnIndexOrThrow(_cursor, "createdBy");
          final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedAt");
          final int _cursorIndexOfIsSynced = CursorUtil.getColumnIndexOrThrow(_cursor, "isSynced");
          final List<BowlBatchEntity> _result = new ArrayList<BowlBatchEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final BowlBatchEntity _item;
            final String _tmpId;
            _tmpId = _cursor.getString(_cursorIndexOfId);
            final int _tmpBigTotal;
            _tmpBigTotal = _cursor.getInt(_cursorIndexOfBigTotal);
            final int _tmpSmallTotal;
            _tmpSmallTotal = _cursor.getInt(_cursorIndexOfSmallTotal);
            final long _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            final Long _tmpClosedAt;
            if (_cursor.isNull(_cursorIndexOfClosedAt)) {
              _tmpClosedAt = null;
            } else {
              _tmpClosedAt = _cursor.getLong(_cursorIndexOfClosedAt);
            }
            final String _tmpCreatedBy;
            _tmpCreatedBy = _cursor.getString(_cursorIndexOfCreatedBy);
            final long _tmpUpdatedAt;
            _tmpUpdatedAt = _cursor.getLong(_cursorIndexOfUpdatedAt);
            final boolean _tmpIsSynced;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsSynced);
            _tmpIsSynced = _tmp != 0;
            _item = new BowlBatchEntity(_tmpId,_tmpBigTotal,_tmpSmallTotal,_tmpCreatedAt,_tmpClosedAt,_tmpCreatedBy,_tmpUpdatedAt,_tmpIsSynced);
            _result.add(_item);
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

  @Override
  public Flow<List<BatchUsageRow>> observeUsage() {
    final String _sql = "\n"
            + "SELECT b.id AS batchId,\n"
            + "  COALESCE(SUM(CASE WHEN oi.bowlSize = 'BIG' THEN oi.quantity END), 0) AS bigUsed,\n"
            + "  COALESCE(SUM(CASE WHEN oi.bowlSize = 'SMALL' THEN oi.quantity END), 0) AS smallUsed\n"
            + "FROM bowl_batches b\n"
            + "LEFT JOIN orders o ON o.createdAt >= b.createdAt\n"
            + "  AND (b.closedAt IS NULL OR o.createdAt < b.closedAt)\n"
            + "  AND o.status != 'CANCELLED'\n"
            + "LEFT JOIN order_items oi ON oi.orderId = o.id\n"
            + " GROUP BY b.id";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"bowl_batches", "orders",
        "order_items"}, new Callable<List<BatchUsageRow>>() {
      @Override
      @NonNull
      public List<BatchUsageRow> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfBatchId = 0;
          final int _cursorIndexOfBigUsed = 1;
          final int _cursorIndexOfSmallUsed = 2;
          final List<BatchUsageRow> _result = new ArrayList<BatchUsageRow>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final BatchUsageRow _item;
            final String _tmpBatchId;
            _tmpBatchId = _cursor.getString(_cursorIndexOfBatchId);
            final int _tmpBigUsed;
            _tmpBigUsed = _cursor.getInt(_cursorIndexOfBigUsed);
            final int _tmpSmallUsed;
            _tmpSmallUsed = _cursor.getInt(_cursorIndexOfSmallUsed);
            _item = new BatchUsageRow(_tmpBatchId,_tmpBigUsed,_tmpSmallUsed);
            _result.add(_item);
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

  @Override
  public Object usageFor(final String id, final Continuation<? super BatchUsageRow> $completion) {
    final String _sql = "\n"
            + "SELECT b.id AS batchId,\n"
            + "  COALESCE(SUM(CASE WHEN oi.bowlSize = 'BIG' THEN oi.quantity END), 0) AS bigUsed,\n"
            + "  COALESCE(SUM(CASE WHEN oi.bowlSize = 'SMALL' THEN oi.quantity END), 0) AS smallUsed\n"
            + "FROM bowl_batches b\n"
            + "LEFT JOIN orders o ON o.createdAt >= b.createdAt\n"
            + "  AND (b.closedAt IS NULL OR o.createdAt < b.closedAt)\n"
            + "  AND o.status != 'CANCELLED'\n"
            + "LEFT JOIN order_items oi ON oi.orderId = o.id\n"
            + " WHERE b.id = ? GROUP BY b.id";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, id);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<BatchUsageRow>() {
      @Override
      @Nullable
      public BatchUsageRow call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfBatchId = 0;
          final int _cursorIndexOfBigUsed = 1;
          final int _cursorIndexOfSmallUsed = 2;
          final BatchUsageRow _result;
          if (_cursor.moveToFirst()) {
            final String _tmpBatchId;
            _tmpBatchId = _cursor.getString(_cursorIndexOfBatchId);
            final int _tmpBigUsed;
            _tmpBigUsed = _cursor.getInt(_cursorIndexOfBigUsed);
            final int _tmpSmallUsed;
            _tmpSmallUsed = _cursor.getInt(_cursorIndexOfSmallUsed);
            _result = new BatchUsageRow(_tmpBatchId,_tmpBigUsed,_tmpSmallUsed);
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
  public Object updatedAt(final String id, final Continuation<? super Long> $completion) {
    final String _sql = "SELECT updatedAt FROM bowl_batches WHERE id = ?";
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
  public Object unsynced(final Continuation<? super List<BowlBatchEntity>> $completion) {
    final String _sql = "SELECT * FROM bowl_batches WHERE isSynced = 0";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<BowlBatchEntity>>() {
      @Override
      @NonNull
      public List<BowlBatchEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfBigTotal = CursorUtil.getColumnIndexOrThrow(_cursor, "bigTotal");
          final int _cursorIndexOfSmallTotal = CursorUtil.getColumnIndexOrThrow(_cursor, "smallTotal");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final int _cursorIndexOfClosedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "closedAt");
          final int _cursorIndexOfCreatedBy = CursorUtil.getColumnIndexOrThrow(_cursor, "createdBy");
          final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedAt");
          final int _cursorIndexOfIsSynced = CursorUtil.getColumnIndexOrThrow(_cursor, "isSynced");
          final List<BowlBatchEntity> _result = new ArrayList<BowlBatchEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final BowlBatchEntity _item;
            final String _tmpId;
            _tmpId = _cursor.getString(_cursorIndexOfId);
            final int _tmpBigTotal;
            _tmpBigTotal = _cursor.getInt(_cursorIndexOfBigTotal);
            final int _tmpSmallTotal;
            _tmpSmallTotal = _cursor.getInt(_cursorIndexOfSmallTotal);
            final long _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            final Long _tmpClosedAt;
            if (_cursor.isNull(_cursorIndexOfClosedAt)) {
              _tmpClosedAt = null;
            } else {
              _tmpClosedAt = _cursor.getLong(_cursorIndexOfClosedAt);
            }
            final String _tmpCreatedBy;
            _tmpCreatedBy = _cursor.getString(_cursorIndexOfCreatedBy);
            final long _tmpUpdatedAt;
            _tmpUpdatedAt = _cursor.getLong(_cursorIndexOfUpdatedAt);
            final boolean _tmpIsSynced;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsSynced);
            _tmpIsSynced = _tmp != 0;
            _item = new BowlBatchEntity(_tmpId,_tmpBigTotal,_tmpSmallTotal,_tmpCreatedAt,_tmpClosedAt,_tmpCreatedBy,_tmpUpdatedAt,_tmpIsSynced);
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
    final String _sql = "SELECT COUNT(*) FROM bowl_batches WHERE isSynced = 0";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"bowl_batches"}, new Callable<Integer>() {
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
}

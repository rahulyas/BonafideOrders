package com.bonafide.orders.data.local.dao;

import android.database.Cursor;
import android.os.CancellationSignal;
import androidx.annotation.NonNull;
import androidx.room.CoroutinesRoom;
import androidx.room.EntityInsertionAdapter;
import androidx.room.RoomDatabase;
import androidx.room.RoomSQLiteQuery;
import androidx.room.util.CursorUtil;
import androidx.room.util.DBUtil;
import androidx.sqlite.db.SupportSQLiteStatement;
import com.bonafide.orders.data.local.entity.MenuItemEntity;
import com.bonafide.orders.domain.model.BowlSize;
import com.bonafide.orders.domain.model.MenuCategory;
import java.lang.Class;
import java.lang.Exception;
import java.lang.IllegalArgumentException;
import java.lang.Integer;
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
public final class MenuDao_Impl implements MenuDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<MenuItemEntity> __insertionAdapterOfMenuItemEntity;

  public MenuDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfMenuItemEntity = new EntityInsertionAdapter<MenuItemEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `menu_items` (`id`,`name`,`category`,`price`,`bowlSize`,`isAvailable`) VALUES (?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final MenuItemEntity entity) {
        statement.bindLong(1, entity.getId());
        statement.bindString(2, entity.getName());
        statement.bindString(3, __MenuCategory_enumToString(entity.getCategory()));
        statement.bindLong(4, entity.getPrice());
        if (entity.getBowlSize() == null) {
          statement.bindNull(5);
        } else {
          statement.bindString(5, __BowlSize_enumToString(entity.getBowlSize()));
        }
        final int _tmp = entity.isAvailable() ? 1 : 0;
        statement.bindLong(6, _tmp);
      }
    };
  }

  @Override
  public Object insertAll(final List<MenuItemEntity> items,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfMenuItemEntity.insert(items);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Flow<List<MenuItemEntity>> observeAll() {
    final String _sql = "SELECT * FROM menu_items ORDER BY id";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"menu_items"}, new Callable<List<MenuItemEntity>>() {
      @Override
      @NonNull
      public List<MenuItemEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfCategory = CursorUtil.getColumnIndexOrThrow(_cursor, "category");
          final int _cursorIndexOfPrice = CursorUtil.getColumnIndexOrThrow(_cursor, "price");
          final int _cursorIndexOfBowlSize = CursorUtil.getColumnIndexOrThrow(_cursor, "bowlSize");
          final int _cursorIndexOfIsAvailable = CursorUtil.getColumnIndexOrThrow(_cursor, "isAvailable");
          final List<MenuItemEntity> _result = new ArrayList<MenuItemEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final MenuItemEntity _item;
            final int _tmpId;
            _tmpId = _cursor.getInt(_cursorIndexOfId);
            final String _tmpName;
            _tmpName = _cursor.getString(_cursorIndexOfName);
            final MenuCategory _tmpCategory;
            _tmpCategory = __MenuCategory_stringToEnum(_cursor.getString(_cursorIndexOfCategory));
            final int _tmpPrice;
            _tmpPrice = _cursor.getInt(_cursorIndexOfPrice);
            final BowlSize _tmpBowlSize;
            if (_cursor.isNull(_cursorIndexOfBowlSize)) {
              _tmpBowlSize = null;
            } else {
              _tmpBowlSize = __BowlSize_stringToEnum(_cursor.getString(_cursorIndexOfBowlSize));
            }
            final boolean _tmpIsAvailable;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsAvailable);
            _tmpIsAvailable = _tmp != 0;
            _item = new MenuItemEntity(_tmpId,_tmpName,_tmpCategory,_tmpPrice,_tmpBowlSize,_tmpIsAvailable);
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
  public Object count(final Continuation<? super Integer> $completion) {
    final String _sql = "SELECT COUNT(*) FROM menu_items";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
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

  @NonNull
  public static List<Class<?>> getRequiredConverters() {
    return Collections.emptyList();
  }

  private String __MenuCategory_enumToString(@NonNull final MenuCategory _value) {
    switch (_value) {
      case MINI_STICK_WAFFLE: return "MINI_STICK_WAFFLE";
      case SPECIAL_BROWNIE: return "SPECIAL_BROWNIE";
      case SPECIAL_CAKE_BOWL: return "SPECIAL_CAKE_BOWL";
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

  private MenuCategory __MenuCategory_stringToEnum(@NonNull final String _value) {
    switch (_value) {
      case "MINI_STICK_WAFFLE": return MenuCategory.MINI_STICK_WAFFLE;
      case "SPECIAL_BROWNIE": return MenuCategory.SPECIAL_BROWNIE;
      case "SPECIAL_CAKE_BOWL": return MenuCategory.SPECIAL_CAKE_BOWL;
      default: throw new IllegalArgumentException("Can't convert value to enum, unknown value: " + _value);
    }
  }

  private BowlSize __BowlSize_stringToEnum(@NonNull final String _value) {
    switch (_value) {
      case "BIG": return BowlSize.BIG;
      case "SMALL": return BowlSize.SMALL;
      default: throw new IllegalArgumentException("Can't convert value to enum, unknown value: " + _value);
    }
  }
}

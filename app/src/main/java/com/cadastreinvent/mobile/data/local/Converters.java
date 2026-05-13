package com.cadastreinvent.mobile.data.local;

import androidx.room.TypeConverter;

import com.cadastreinvent.mobile.data.local.entities.ActionType;
import com.cadastreinvent.mobile.data.local.entities.SyncStatus;

public class Converters {

    @TypeConverter
    public static SyncStatus syncStatusFromString(String value) {
        return value == null ? null : SyncStatus.valueOf(value);
    }

    @TypeConverter
    public static String syncStatusToString(SyncStatus status) {
        return status == null ? null : status.name();
    }

    @TypeConverter
    public static ActionType actionTypeFromString(String value) {
        return value == null ? null : ActionType.valueOf(value);
    }

    @TypeConverter
    public static String actionTypeToString(ActionType type) {
        return type == null ? null : type.name();
    }
}
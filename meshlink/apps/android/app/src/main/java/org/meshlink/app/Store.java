package org.meshlink.app;

import android.content.Context;
import androidx.annotation.NonNull;
import androidx.room.*;
import java.util.List;

/** Access only from the controller's serial executor. No destructive migration. */
@Database(entities={Store.Message.class}, version=1, exportSchema=true)
public abstract class Store extends RoomDatabase {
    @Entity(tableName="messages", indices={@Index(value={"peer","created"}),@Index("state"),@Index("expires")})
    public static class Message {
        @PrimaryKey @NonNull public String id="";
        @NonNull public String peer="";
        @NonNull public String body="";
        @NonNull public String state="QUEUED";
        public boolean incoming;
        public long created, expires, retryAt;
        public int attempts;
    }
    @Dao public interface Messages {
        @Insert(onConflict=OnConflictStrategy.IGNORE) long insert(Message message);
        @Update void update(Message message);
        @Query("SELECT * FROM messages WHERE id=:id") Message find(String id);
        @Query("SELECT * FROM messages ORDER BY created DESC LIMIT 200") List<Message> recent();
        @Query("SELECT * FROM messages WHERE incoming=0 AND state IN ('QUEUED','RETRY_SCHEDULED','TRANSFERRING')") List<Message> pending();
        @Query("SELECT COUNT(*) FROM messages") int count();
    }
    public abstract Messages messages();
    public static Store open(Context context) {
        return Room.databaseBuilder(context, Store.class,"meshlink.db").build();
    }
}

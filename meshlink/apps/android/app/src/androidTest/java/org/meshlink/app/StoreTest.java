package org.meshlink.app;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;
import org.junit.Test;
import org.junit.runner.RunWith;
import static org.junit.Assert.*;

@RunWith(AndroidJUnit4.class)
public class StoreTest {
    @Test public void queueSurvivesDatabaseReopenAndSuppressesDuplicates() {
        android.content.Context context=InstrumentationRegistry.getInstrumentation().getTargetContext();
        String database="test-"+java.util.UUID.randomUUID()+".db";
        Store first=androidx.room.Room.databaseBuilder(context,Store.class,database).build();
        Store.Message m=new Store.Message();m.id="test-id";m.peer="recipient";m.body="fictional test";m.expires=Long.MAX_VALUE;
        first.messages().insert(m);first.close();
        Store second=androidx.room.Room.databaseBuilder(context,Store.class,database).build();
        try {assertEquals(m.body,second.messages().find(m.id).body);assertEquals(-1,second.messages().insert(m));assertEquals(1,second.messages().pending().size());}
        finally {second.close();context.deleteDatabase(database);}
    }
}

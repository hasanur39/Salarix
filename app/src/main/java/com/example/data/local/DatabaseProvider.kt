package com.example.data.local

import android.content.Context
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.data.security.CryptoEncoding
import com.example.data.security.DatabaseKeyManager
import net.zetetic.database.sqlcipher.SupportOpenHelperFactory

object DatabaseProvider {

    @Volatile
    private var instance: AppDatabase? = null

    fun getDatabase(context: Context): AppDatabase {
        return instance ?: synchronized(this) {
            instance ?: buildEncryptedDatabase(context.applicationContext).also {
                instance = it
            }
        }
    }

    private fun buildEncryptedDatabase(appContext: Context): AppDatabase {
        System.loadLibrary("sqlcipher")
        val keyManager = DatabaseKeyManager(appContext)
        val passphrase = keyManager.getOrCreatePassphrase()
        val factory = try {
            SupportOpenHelperFactory(passphrase.copyOf())
        } finally {
            CryptoEncoding.wipe(passphrase)
        }

        return Room.databaseBuilder(
            appContext,
            AppDatabase::class.java,
            AppDatabase.DATABASE_NAME
        )
            .openHelperFactory(factory)
            .addMigrations(AppDatabase.MIGRATION_1_2, AppDatabase.MIGRATION_2_3)
            .addCallback(object : RoomDatabase.Callback() {
                override fun onOpen(db: SupportSQLiteDatabase) {
                    super.onOpen(db)
                    db.execSQL("PRAGMA foreign_keys=ON;")
                    // In SQLCipher, PRAGMAs such as secure_delete return a result row;
                    // execSQL() throws SQLiteException on result-returning statements.
                    db.query("PRAGMA secure_delete=ON;").use { it.moveToFirst() }
                    db.query("PRAGMA temp_store=MEMORY;").use { it.moveToFirst() }
                    db.query("PRAGMA cipher_memory_security=ON;").use { it.moveToFirst() }
                }
            })
            .build()
    }
}

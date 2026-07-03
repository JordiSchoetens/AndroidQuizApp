package com.example.project_app_dev

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlin.text.insert


@Database(entities = [QuestionEntity::class, PrefetchedQuestionEntity::class], version = 2, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract val questionDatabaseDao: QuestionDatabaseDao
    abstract val prefetchedQuestionDatabaseDao: PrefetchedQuestionDatabaseDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context, scope: CoroutineScope): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "app_database"
                )
                    .fallbackToDestructiveMigration()
                    .addCallback(DatabaseCallback(scope))
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }

    //https://medium.com/@hrithik481/roomdb-in-android-with-kotlin-coroutines-bdb11ae37acb
    private class DatabaseCallback(private val scope: CoroutineScope) : RoomDatabase.Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)

            INSTANCE?.let { database ->
                scope.launch {
                    val dao = database.questionDatabaseDao
                    /*dao.insert(QuestionEntity(question = "What is 2 + 2?", answer = "4"))
                    dao.insert(QuestionEntity(question = "What color is the sky?", answer = "blue"))
                    dao.insert(QuestionEntity(question = "What is the capital of France?", answer = "Paris"))
                    dao.insert(QuestionEntity(question = "How many legs does a spider have?", answer = "8"))
                    dao.insert(QuestionEntity(question = "What is the largest planet in our solar system?", answer = "Jupiter"))
                    dao.insert(QuestionEntity(question = "Who wrote 'Romeo and Juliet'?", answer = "Shakespeare"))
                    dao.insert(QuestionEntity(question = "What is the boiling point of water in Celsius?", answer = "100"))*/
                }
            }
        }
    }
}
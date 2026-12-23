package com.recall.reminders.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface ReminderListDao {
    @Query("SELECT * FROM reminder_lists ORDER BY sortOrder ASC, id ASC")
    fun observeAllLists(): Flow<List<ReminderListEntity>>

    @Query("SELECT * FROM reminder_lists ORDER BY sortOrder ASC, id ASC")
    suspend fun getAllLists(): List<ReminderListEntity>

    @Query("SELECT * FROM reminder_lists WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): ReminderListEntity?

    @Query("SELECT * FROM reminder_lists WHERE isDefault = 1 LIMIT 1")
    suspend fun getDefaultList(): ReminderListEntity?

    @Query("SELECT COUNT(*) FROM reminder_lists")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(list: ReminderListEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(lists: List<ReminderListEntity>): List<Long>

    @Update
    suspend fun update(list: ReminderListEntity)

    @Delete
    suspend fun delete(list: ReminderListEntity)
}

@Dao
interface ReminderDao {
    @Transaction
    @Query("SELECT * FROM reminders ORDER BY isCompleted ASC, sortOrder ASC, dueAtMillis ASC, id DESC")
    fun observeAllWithSubtasks(): Flow<List<ReminderWithSubtasks>>

    @Transaction
    @Query("SELECT * FROM reminders ORDER BY id DESC")
    suspend fun getAllWithSubtasks(): List<ReminderWithSubtasks>

    @Transaction
    @Query("SELECT * FROM reminders WHERE id = :id LIMIT 1")
    suspend fun getByIdWithSubtasks(id: Long): ReminderWithSubtasks?

    @Query("SELECT * FROM reminders WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): ReminderEntity?

    @Query("SELECT * FROM reminders WHERE isCompleted = 0 AND (dueAtMillis IS NOT NULL OR snoozedUntilMillis IS NOT NULL)")
    suspend fun getPendingScheduled(): List<ReminderEntity>

    @Query("SELECT COUNT(*) FROM reminders")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(reminder: ReminderEntity): Long

    @Update
    suspend fun update(reminder: ReminderEntity)

    @Delete
    suspend fun delete(reminder: ReminderEntity)

    @Query("DELETE FROM reminders WHERE isCompleted = 1")
    suspend fun deleteAllCompleted()

    @Query("DELETE FROM reminders WHERE id = :id")
    suspend fun deleteById(id: Long)
}

@Dao
interface SubtaskDao {
    @Query("SELECT * FROM subtasks WHERE reminderId = :reminderId ORDER BY sortOrder ASC, id ASC")
    suspend fun getForReminder(reminderId: Long): List<SubtaskEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(subtask: SubtaskEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(subtasks: List<SubtaskEntity>)

    @Update
    suspend fun update(subtask: SubtaskEntity)

    @Delete
    suspend fun delete(subtask: SubtaskEntity)

    @Query("DELETE FROM subtasks WHERE reminderId = :reminderId")
    suspend fun deleteAllForReminder(reminderId: Long)
}

@Dao
interface ClientDao {
    @Query("SELECT * FROM clients ORDER BY isVip DESC, name ASC")
    fun observeAllClients(): Flow<List<ClientEntity>>

    @Query("SELECT * FROM clients ORDER BY isVip DESC, name ASC")
    suspend fun getAllClients(): List<ClientEntity>

    @Query("SELECT COUNT(*) FROM clients")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(client: ClientEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(clients: List<ClientEntity>)

    @Update
    suspend fun update(client: ClientEntity)

    @Delete
    suspend fun delete(client: ClientEntity)
}

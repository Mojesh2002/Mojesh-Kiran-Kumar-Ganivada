package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface WorkSyncDao {
    // Companies
    @Query("SELECT * FROM companies ORDER BY name ASC")
    fun getAllCompaniesFlow(): Flow<List<Company>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCompany(company: Company): Long

    @Query("SELECT * FROM companies WHERE id = :id")
    suspend fun getCompanyById(id: Int): Company?

    @Query("DELETE FROM companies WHERE id = :id")
    suspend fun deleteCompanyById(id: Int)

    // Colleagues
    @Query("SELECT * FROM colleagues ORDER BY name ASC")
    fun getAllColleaguesFlow(): Flow<List<Colleague>>

    @Query("SELECT * FROM colleagues WHERE companyId = :companyId ORDER BY name ASC")
    fun getColleaguesByCompanyFlow(companyId: Int): Flow<List<Colleague>>

    @Query("SELECT * FROM colleagues WHERE id = :id")
    suspend fun getColleagueById(id: Int): Colleague?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertColleague(colleague: Colleague): Long

    @Query("DELETE FROM colleagues WHERE id = :id")
    suspend fun deleteColleagueById(id: Int)

    // Messages
    @Query("SELECT * FROM messages WHERE colleagueId = :colleagueId ORDER BY timestamp ASC")
    fun getMessagesForColleagueFlow(colleagueId: Int): Flow<List<Message>>

    @Query("SELECT * FROM messages ORDER BY timestamp DESC")
    fun getAllMessagesFlow(): Flow<List<Message>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: Message): Long

    @Query("DELETE FROM messages WHERE colleagueId = :colleagueId")
    suspend fun clearChatHistory(colleagueId: Int)
}

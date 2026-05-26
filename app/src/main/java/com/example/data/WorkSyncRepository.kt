package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

class WorkSyncRepository(private val dao: WorkSyncDao) {

    val allCompanies: Flow<List<Company>> = dao.getAllCompaniesFlow()
    val allColleagues: Flow<List<Colleague>> = dao.getAllColleaguesFlow()
    val allMessages: Flow<List<Message>> = dao.getAllMessagesFlow()

    fun getColleaguesByCompany(companyId: Int): Flow<List<Colleague>> {
        return dao.getColleaguesByCompanyFlow(companyId)
    }

    fun getMessagesForColleague(colleagueId: Int): Flow<List<Message>> {
        return dao.getMessagesForColleagueFlow(colleagueId)
    }

    suspend fun getCompanyById(id: Int): Company? = dao.getCompanyById(id)
    suspend fun getColleagueById(id: Int): Colleague? = dao.getColleagueById(id)

    suspend fun insertCompany(company: Company): Long = dao.insertCompany(company)
    suspend fun deleteCompany(id: Int) = dao.deleteCompanyById(id)

    suspend fun insertColleague(colleague: Colleague): Long = dao.insertColleague(colleague)
    suspend fun deleteColleague(id: Int) = dao.deleteColleagueById(id)

    suspend fun insertMessage(message: Message): Long = dao.insertMessage(message)
    suspend fun clearChatHistory(colleagueId: Int) = dao.clearChatHistory(colleagueId)

    suspend fun seedMockDataIfEmpty() {
        val currentCompanies = dao.getAllCompaniesFlow().first()
        if (currentCompanies.isNotEmpty()) return

        // 1. DevOps Engineering
        val co1Id = dao.insertCompany(Company(
            name = "DevOps Engineering Pvt Ltd", 
            description = "High-velocity hosting, CI/CD pipelines, and cloud setup.",
            industry = "Software & IT"
        )).toInt()

        dao.insertColleague(Colleague(
            companyId = co1Id,
            name = "Sarah Jenkins",
            role = "Senior Cloud Architect",
            department = "Infrastructure",
            phoneNumber = "+1 (555) 0192",
            email = "sarah.j@devops.com",
            initials = "SJ",
            avatarColorIndex = 0,
            lastSeenStatus = "Online"
        ))

        dao.insertColleague(Colleague(
            companyId = co1Id,
            name = "Rajesh Kumar",
            role = "Senior SRE Advisor",
            department = "Operations & Quality",
            phoneNumber = "+1 (555) 0144",
            email = "raj.k@devops.com",
            initials = "RK",
            avatarColorIndex = 1,
            lastSeenStatus = "Last seen 5m ago"
        ))

        dao.insertColleague(Colleague(
            companyId = co1Id,
            name = "Mia Rodriguez",
            role = "Associate Deployment Officer",
            department = "Delivery",
            phoneNumber = "+1 (555) 0121",
            email = "mia.r@devops.com",
            initials = "MR",
            avatarColorIndex = 2,
            lastSeenStatus = "Online"
        ))

        // 2. Apex Petroleum Services
        val co2Id = dao.insertCompany(Company(
            name = "Apex Petroleum Services",
            description = "Exploration, site coordinators, and offshore safety.",
            industry = "Oil & Gas"
        )).toInt()

        dao.insertColleague(Colleague(
            companyId = co2Id,
            name = "Marcus Vance",
            role = "Principal Drilling Engineer",
            department = "Rig Operations",
            phoneNumber = "+1 (555) 0311",
            email = "marcus.v@apexpetro.com",
            initials = "MV",
            avatarColorIndex = 3,
            lastSeenStatus = "At Sea (Online)"
        ))

        dao.insertColleague(Colleague(
            companyId = co2Id,
            name = "Li Na",
            role = "Lead HSE Coordinator",
            department = "Health & Safety",
            phoneNumber = "+1 (555) 0377",
            email = "lina@apexpetro.com",
            initials = "LN",
            avatarColorIndex = 4,
            lastSeenStatus = "Away"
        ))

        // 3. Aerospace Construction Corp
        val co3Id = dao.insertCompany(Company(
            name = "Aerospace Construction Corp",
            description = "Structural engineering, hangars, and heavy runway site works.",
            industry = "Construction"
        )).toInt()

        dao.insertColleague(Colleague(
            companyId = co3Id,
            name = "David Vance",
            role = "Site Superintendent",
            department = "Field Production",
            phoneNumber = "+1 (555) 0233",
            email = "d.vance@aerospaceconst.com",
            initials = "DV",
            avatarColorIndex = 5,
            lastSeenStatus = "In Field (Offline)"
        ))

        dao.insertColleague(Colleague(
            companyId = co3Id,
            name = "Carlos Santana",
            role = "Lead Materials Analyst",
            department = "Structural Testing",
            phoneNumber = "+1 (555) 0255",
            email = "carlos.s@aerospaceconst.com",
            initials = "CS",
            avatarColorIndex = 0,
            lastSeenStatus = "Online"
        ))

        // Seed nice messages
        val collSarah = dao.getColleaguesByCompanyFlow(co1Id).first().firstOrNull()
        if (collSarah != null) {
            dao.insertMessage(Message(
                colleagueId = collSarah.id,
                companyId = co1Id,
                content = "Hey! Welcome to the DevOps Engineering Pvt Ltd directory workspace! Tap here to start chatting with me directly.",
                timestamp = System.currentTimeMillis() - 7200000,
                isFromMe = false
            ))
            dao.insertMessage(Message(
                colleagueId = collSarah.id,
                companyId = co1Id,
                content = "I saw your update on the AWS infrastructure setup. Excellent job!",
                timestamp = System.currentTimeMillis() - 3600000,
                isFromMe = false
            ))
        }

        val collMarcus = dao.getColleaguesByCompanyFlow(co2Id).first().firstOrNull()
        if (collMarcus != null) {
            dao.insertMessage(Message(
                colleagueId = collMarcus.id,
                companyId = co2Id,
                content = "Welcome onboard. Any updates from the offshore construction crew?",
                timestamp = System.currentTimeMillis() - 10800000,
                isFromMe = false
            ))
        }
    }
}

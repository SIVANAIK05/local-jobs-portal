package com.example.localworkconnect

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query

@Dao
interface JobDao {

    @Insert
    suspend fun insertJob(job: Job)

    @Query("SELECT * FROM jobs ORDER BY id DESC")
    suspend fun getAllJobs(): List<Job>

    @Query("SELECT * FROM jobs WHERE categorySkill LIKE '%' || :query || '%' OR location LIKE '%' || :query || '%' OR title LIKE '%' || :query || '%' ORDER BY id DESC")
    suspend fun searchJobs(query: String): List<Job>

    @Insert
    suspend fun insertApplication(application: JobApplication)

    @Query("SELECT * FROM job_applications WHERE jobId = :jobId ORDER BY id DESC")
    suspend fun getApplicationsForJob(jobId: Int): List<JobApplication>

    @Query("SELECT * FROM job_applications WHERE workerMobile = :mobile ORDER BY id DESC")
    suspend fun getApplicationsForWorker(mobile: String): List<JobApplication>

    @Query("SELECT * FROM job_applications ORDER BY id DESC")
    suspend fun getAllApplications(): List<JobApplication>

    @Query("SELECT * FROM jobs WHERE employerMobile = :mobile ORDER BY id DESC")
    suspend fun getJobsByEmployer(mobile: String): List<Job>

    @Query("SELECT COUNT(*) FROM job_applications WHERE jobId = :jobId")
    suspend fun countApplicationsForJob(jobId: Int): Int

    @Query("SELECT * FROM jobs WHERE id = :jobId LIMIT 1")
    suspend fun getJobById(jobId: Int): Job?
}

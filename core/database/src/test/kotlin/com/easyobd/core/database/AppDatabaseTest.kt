package com.easyobd.core.database

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.easyobd.core.database.dao.SessionDao
import com.easyobd.core.database.dao.VehicleDao
import com.easyobd.core.database.entity.SessionEntity
import com.easyobd.core.database.entity.VehicleEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

@RunWith(RobolectricTestRunner::class)
class AppDatabaseTest {

    private lateinit var db: AppDatabase
    private lateinit var vehicleDao: VehicleDao
    private lateinit var sessionDao: SessionDao

    @Before
    fun setUp() {
        db = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            AppDatabase::class.java
        ).build()
        vehicleDao = db.vehicleDao()
        sessionDao = db.sessionDao()
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun `insert and get vehicle by id`() = runTest {
        val vehicle = VehicleEntity(
            name = "E46 330ci",
            make = "BMW",
            model = "330ci",
            year = 2005,
            engineCode = "M54B30",
            profileId = "m54b30",
            createdAt = 1700000000000L
        )
        val id = vehicleDao.insert(vehicle)
        val loaded = vehicleDao.getById(id)

        assertNotNull(loaded)
        assertEquals("E46 330ci", loaded.name)
        assertEquals("M54B30", loaded.engineCode)
        assertEquals("m54b30", loaded.profileId)
    }

    @Test
    fun `list all vehicles`() = runTest {
        vehicleDao.insert(VehicleEntity(name = "E46", make = "BMW", model = "330ci", year = 2005, engineCode = "M54B30", profileId = "m54b30", createdAt = 1))
        vehicleDao.insert(VehicleEntity(name = "E92", make = "BMW", model = "335i", year = 2008, engineCode = "N54B30", profileId = "n54b30", createdAt = 2))

        val all = vehicleDao.getAll()
        assertEquals(2, all.size)
        assertEquals(listOf("E46", "E92"), all.map { it.name })
    }

    @Test
    fun `insert and get session by id`() = runTest {
        val vehicleId = vehicleDao.insert(VehicleEntity(name = "Test", make = "T", model = "T", year = 2000, engineCode = "T", profileId = "t", createdAt = 1))
        val session = SessionEntity(
            vehicleId = vehicleId,
            startedAt = 1700000000000L,
            endedAt = 1700000005000L,
            label = "WOT pull",
            sampleCount = 1500,
            channelSetJson = """["RPM","MAF","THROTTLE_POSITION"]"""
        )
        val id = sessionDao.insert(session)
        val loaded = sessionDao.getById(id)

        assertNotNull(loaded)
        assertEquals("WOT pull", loaded.label)
        assertEquals(vehicleId, loaded.vehicleId)
        assertEquals(1500, loaded.sampleCount)
    }

    @Test
    fun `list sessions for vehicle`() = runTest {
        val v1 = vehicleDao.insert(VehicleEntity(name = "V1", make = "T", model = "T", year = 2000, engineCode = "T", profileId = "t1", createdAt = 1))
        val v2 = vehicleDao.insert(VehicleEntity(name = "V2", make = "T", model = "T", year = 2000, engineCode = "T", profileId = "t2", createdAt = 1))
        sessionDao.insert(SessionEntity(vehicleId = v1, startedAt = 1000, label = "Session A", sampleCount = 500, channelSetJson = "[]"))
        sessionDao.insert(SessionEntity(vehicleId = v1, startedAt = 2000, label = "Session B", sampleCount = 300, channelSetJson = "[]"))
        sessionDao.insert(SessionEntity(vehicleId = v2, startedAt = 3000, label = "Session C", sampleCount = 100, channelSetJson = "[]"))

        val forVehicle1 = sessionDao.getByVehicleId(v1).first()
        assertEquals(2, forVehicle1.size)
        assertEquals(listOf("Session B", "Session A"), forVehicle1.map { it.label }) // newest first
    }

    @Test
    fun `delete session cascades`() = runTest {
        val vehicleId = vehicleDao.insert(VehicleEntity(name = "Test", make = "T", model = "T", year = 2000, engineCode = "T", profileId = "t", createdAt = 1))
        val id = sessionDao.insert(SessionEntity(vehicleId = vehicleId, startedAt = 1000, label = "To delete", sampleCount = 10, channelSetJson = "[]"))
        val before = sessionDao.getById(id)
        assertNotNull(before)

        sessionDao.deleteById(id)
        val after = sessionDao.getById(id)
        assertNull(after)
    }

    @Test
    fun `vehicle count and profile lookup`() = runTest {
        vehicleDao.insert(VehicleEntity(name = "Car A", make = "A", model = "A", year = 2000, engineCode = "A", profileId = "prof-a", createdAt = 1))
        vehicleDao.insert(VehicleEntity(name = "Car B", make = "B", model = "B", year = 2000, engineCode = "B", profileId = "prof-b", createdAt = 2))

        assertEquals(2, vehicleDao.count())

        val byProfile = vehicleDao.getByProfileId("prof-a")
        assertNotNull(byProfile)
        assertEquals("Car A", byProfile.name)

        val missing = vehicleDao.getByProfileId("prof-c")
        assertNull(missing)
    }
}

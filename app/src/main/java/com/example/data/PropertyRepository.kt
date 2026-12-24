package com.example.data

import kotlinx.coroutines.flow.Flow

class PropertyRepository(private val propertyDao: PropertyDao) {
    val allProperties: Flow<List<PropertyEntity>> = propertyDao.getAllProperties()

    suspend fun getById(id: Long): PropertyEntity? = propertyDao.getPropertyById(id)

    suspend fun insert(property: PropertyEntity): Long = propertyDao.insertProperty(property)

    suspend fun update(property: PropertyEntity) = propertyDao.updateProperty(property)

    suspend fun delete(property: PropertyEntity) = propertyDao.deleteProperty(property)

    suspend fun deleteById(id: Long) = propertyDao.deletePropertyById(id)
}
